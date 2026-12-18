package dev.beryllium.worldgen;

import net.minecraft.world.level.biome.Climate;

/** Compare the seven cyclic keys of a climate tree node without nested comparator dispatch. */
public final class ClimateOrder {
	public static final int AXES = 7;

	private ClimateOrder() {}

	public static int compare(Climate.Parameter[] left, Climate.Parameter[] right, int firstAxis, boolean absolute) {
		int axis = firstAxis;
		for (int remaining = AXES; remaining > 0; remaining--) {
			long a = midpoint(left[axis]);
			long b = midpoint(right[axis]);
			int order = absolute ? Long.compare(Math.abs(a), Math.abs(b)) : Long.compare(a, b);
			if (order != 0) return order;
			if (++axis == AXES) axis = 0;
		}
		// The input order of ties affects the tree and therefore subsequent biome searches.
		return 0;
	}

	private static long midpoint(Climate.Parameter range) {
		// Match Minecraft's signed overflow and truncation toward zero, including negative odd sums.
		return (range.min() + range.max()) / 2;
	}
}
