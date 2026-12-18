package dev.beryllium.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import net.minecraft.world.level.biome.Climate;

/** Rebuild one recurring climate index from the new leaves, never from a previous registry. */
public final class ClimateLayouts {
	private static final int AXES = ClimateOrder.AXES;
	private static final int MIN_LEAVES = 1024;
	private static final int MAX_LEAVES = 8192;

	// Preorder: a negative child count opens a branch, a nonnegative index selects an input leaf.
	// Both arrays are private and immutable after publication. A concurrent miss can only evict a plan.
	private record Plan(long[] ranges, short[] shape) {}
	private volatile Plan last;

	private final Class<?> subtree;
	private final int expectedFanout;
	private final MethodHandle parameters;
	private final MethodHandle children;
	private final MethodHandle constructor;

	// Node and SubTree are private to RTree. Link once with RTree's own access, without widening either.
	private ClimateLayouts(MethodHandles.Lookup lookup, int expectedFanout) throws ReflectiveOperationException {
		this.expectedFanout = expectedFanout;
		// Intermediary and SRG change the names. Only the branch has a Node[]
		// and extends a sibling nested class. Require an unambiguous match.
		var tree = lookup.lookupClass();
		Class<?> branch = null;
		for (var type : tree.getDeclaredClasses()) {
			var parent = type.getSuperclass();
			if (parent == null || parent.getDeclaringClass() != tree) continue;
			if (Arrays.stream(type.getDeclaredFields()).noneMatch(f -> f.getType() == parent.arrayType())) continue;
			if (branch != null) throw new NoSuchFieldException("Ambiguous climate branch");
			branch = type;
		}
		if (branch == null) throw new NoSuchFieldException("Missing climate branch");
		subtree = branch;
		var node = subtree.getSuperclass();
		parameters = lookup.unreflectGetter(field(node, Climate.Parameter[].class))
			.asType(MethodType.methodType(Climate.Parameter[].class, Object.class));
		children = lookup.unreflectGetter(field(subtree, node.arrayType()))
			.asType(MethodType.methodType(Object[].class, Object.class));
		constructor = lookup.findConstructor(subtree, MethodType.methodType(void.class, List.class))
			.asType(MethodType.methodType(Object.class, List.class));
	}

	private static Field field(Class<?> owner, Class<?> type) throws NoSuchFieldException {
		Field found = null;
		for (var candidate : owner.getDeclaredFields()) {
			if (candidate.getType() != type || Modifier.isStatic(candidate.getModifiers())) continue;
			if (found != null) throw new NoSuchFieldException("Ambiguous " + type);
			found = candidate;
		}
		if (found == null) throw new NoSuchFieldException("Missing " + type);
		return found;
	}

	public static ClimateLayouts link(MethodHandles.Lookup lookup, int expectedFanout) {
		try {
			return new ClimateLayouts(lookup, expectedFanout);
		} catch (ReflectiveOperationException error) {
			System.getLogger("Beryllium").log(System.Logger.Level.WARNING,
				"Climate layout unavailable; using normal index construction", error);
			return null;
		}
	}

	public Object build(int dimensions, List<?> leaves, int fanout, Operation<Object> original) throws Throwable {
		if (dimensions != AXES || fanout != expectedFanout || leaves.getClass() != ArrayList.class
				|| leaves.size() < MIN_LEAVES || leaves.size() > MAX_LEAVES) {
			return original.call(dimensions, leaves, fanout);
		}
		var plan = last;
		if (plan != null && matches(leaves, plan.ranges)) return replay(leaves, plan.shape);

		// The normal build sorts the private leaf list in place. Remember its *original* positions.
		Object[] input = leaves.toArray();
		Object root = original.call(dimensions, leaves, fanout);
		remember(input, root);
		return root;
	}

	// Every split, cost and tie depends only on these ordered intervals and the fixed fanout.
	// The value carried by a leaf is not part of the comparison.
	private boolean matches(List<?> leaves, long[] ranges) throws Throwable {
		if (ranges.length != 2 * AXES * leaves.size()) return false;
		int position = 0;
		for (int i = 0; i < leaves.size(); i++) {
			var bounds = (Climate.Parameter[]) parameters.invokeExact(leaves.get(i));
			if (bounds.length != AXES) return false;
			for (var range : bounds) {
				if (range.min() != ranges[position++] || range.max() != ranges[position++]) return false;
			}
		}
		return true;
	}

	private void remember(Object[] input, Object root) throws Throwable {
		var positions = new IdentityHashMap<Object, Integer>(input.length);
		long[] ranges = new long[2 * AXES * input.length];
		int position = 0;
		for (int i = 0; i < input.length; i++) {
			if (positions.put(input[i], i) != null) return;
			var bounds = (Climate.Parameter[]) parameters.invokeExact(input[i]);
			if (bounds.length != AXES) return;
			for (var range : bounds) {
				ranges[position++] = range.min();
				ranges[position++] = range.max();
			}
		}

		// With at least two children per branch there are fewer branches than leaves.
		short[] shape = new short[2 * input.length];
		int length = encode(root, positions, shape, 0);
		if (length > 0 && positions.isEmpty()) last = new Plan(ranges, Arrays.copyOf(shape, length));
	}

	private int encode(Object node, IdentityHashMap<Object, Integer> positions, short[] shape, int at) throws Throwable {
		if (at == shape.length) return -1;
		Integer index = positions.remove(node);
		if (index != null) {
			shape[at] = index.shortValue();
			return at + 1;
		}
		if (!subtree.isInstance(node)) return -1;
		var group = (Object[]) children.invokeExact(node);
		if (group.length < 2 || group.length > expectedFanout) return -1;
		shape[at++] = (short) -group.length;
		for (Object child : group) {
			at = encode(child, positions, shape, at);
			if (at < 0) return -1;
		}
		return at;
	}

	private Object replay(List<?> leaves, short[] shape) throws Throwable {
		return new Cursor().read(leaves, shape);
	}

	private final class Cursor {
		private int position;

		Object read(List<?> leaves, short[] shape) throws Throwable {
			int code = shape[position++];
			if (code >= 0) return leaves.get(code);
			List<Object> group = new ArrayList<>(-code);
			for (int i = 0; i < -code; i++) group.add(read(leaves, shape));
			// Minecraft derives fresh bounds and child arrays from this build's nodes.
			return constructor.invokeExact(group);
		}
	}
}
