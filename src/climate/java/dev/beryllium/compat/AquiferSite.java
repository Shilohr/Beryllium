package dev.beryllium.compat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.injection.struct.InjectionPointData;

/** Bypass the loop only when every distance and its corresponding center can be supplied. */
public final class AquiferSite extends OptionalSite {
	public static final String AT = "dev.beryllium.compat.AquiferSite";
	public static final String GRID_Z = "Lnet/minecraft/world/level/levelgen/Aquifer$NoiseBasedAquifer;gridZ(I)I";
	public static final String FLOOR_DIV = "Ljava/lang/Math;floorDiv(II)I";
	private final String part;

	public AquiferSite(InjectionPointData data) {
		super(data);
		part = data.get("part", "anchor");
	}

	@Override
	public boolean find(String desc, InsnList instructions, Collection<AbstractInsnNode> matches) {
		var grid = new ArrayList<AbstractInsnNode>(3);
		if (!super.find(desc, instructions, grid)) return false;
		var gridZ = grid.get(grid.size() - 1);
		// Each handler checks the same complete sequence before any injections run.
		var values = initializers(gridZ);
		if (values.isEmpty()) return skip("aquifer search changed");
		int size = values.size() / 2;
		switch (part) {
			case "gridX" -> matches.add(grid.get(0));
			case "gridY" -> matches.add(grid.get(1));
			case "anchor" -> matches.add(gridZ);
			case "distances" -> matches.addAll(values.subList(0, size));
			case "centers" -> matches.addAll(values.subList(size, 2 * size));
			case "loop" -> matches.add(values.get(2 * size));
			default -> throw new IllegalArgumentException("Unknown aquifer site: " + part);
		}
		return true;
	}

	static List<AbstractInsnNode> initializers(AbstractInsnNode gridZ) {
		var values = new ArrayList<AbstractInsnNode>(9);
		// Through 1.21.8 the last of three floorDiv calls precedes packed long
		// positions. Later engines call gridZ and keep four int cache indices.
		boolean packed = gridZ instanceof MethodInsnNode call && call.owner.equals("java/lang/Math");
		var store = next(gridZ);
		if (store == null || store.getOpcode() != Opcodes.ISTORE) return List.of();
		while (next(store) instanceof LdcInsnNode ldc && Integer.valueOf(Integer.MAX_VALUE).equals(ldc.cst)) {
			values.add(ldc);
			store = next(ldc);
			if (store == null || store.getOpcode() != Opcodes.ISTORE) return List.of();
		}
		int count = values.size();
		if (count != 4 && !(packed && count == 3)) return List.of();
		for (int i = 0; i <= count; i++) {
			boolean position = packed && i < count;
			var value = next(store);
			if (value == null || value.getOpcode() != (position ? Opcodes.LCONST_0 : Opcodes.ICONST_0)) return List.of();
			values.add(value);
			store = next(value);
			if (store == null || store.getOpcode() != (position ? Opcodes.LSTORE : Opcodes.ISTORE)) return List.of();
		}
		// Confirm the last zero starts the inclusive 0..1 loop, not a new local.
		if (!(next(store) instanceof VarInsnNode load) || load.getOpcode() != Opcodes.ILOAD
				|| load.var != ((VarInsnNode) store).var) return List.of();
		var limit = next(load);
		if (limit == null || limit.getOpcode() != Opcodes.ICONST_1) return List.of();
		if (!(next(limit) instanceof JumpInsnNode branch) || branch.getOpcode() != Opcodes.IF_ICMPGT) return List.of();
		return matchesSearch(branch, count) ? values : List.of();
	}

	// Check the work being bypassed, not just its initializers. The cold
	// cache path differs between engines and always runs in Minecraft.
	private static boolean matchesSearch(JumpInsnNode branch, int count) {
		int increments = 0, coordinates = 0, squares = 0, comparisons = 0;
		boolean ranking = false;
		for (var insn = branch.getNext(); insn != branch.label; insn = insn.getNext()) {
			if (insn == null) return false;
			if (insn.getOpcode() == Opcodes.LASTORE) ranking = true;
			if (!ranking) continue;
			if (insn instanceof MethodInsnNode call) {
				if (call.getOpcode() != Opcodes.INVOKESTATIC || !call.desc.equals("(J)I")) return false;
				coordinates++;
			}
			if (insn instanceof IincInsnNode step) {
				if (step.incr != 1) return false;
				increments++;
			}
			if (insn.getOpcode() == Opcodes.IMUL) squares++;
			// Each insertion uses '<' so a later equal center wins.
			if (insn.getOpcode() == Opcodes.IF_ICMPLT) comparisons++;
		}
		return increments == 3 && coordinates == 3 && squares == 3 && comparisons == count;
	}
}
