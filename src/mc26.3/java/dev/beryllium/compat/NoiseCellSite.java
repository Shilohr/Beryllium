package dev.beryllium.compat;

import java.util.ArrayList;
import java.util.Collection;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.injection.struct.InjectionPointData;

/** The child must have filled the grid immediately before the Z loop. */
public final class NoiseCellSite extends OptionalSite {
	public static final String AT = "dev.beryllium.compat.NoiseCellSite";

	public NoiseCellSite(InjectionPointData data) {
		super(data);
	}

	@Override
	public boolean find(String desc, InsnList instructions, Collection<AbstractInsnNode> matches) {
		// A missing @Slice.from would restart a constant search at method entry.
		var sample = new ArrayList<AbstractInsnNode>(1);
		if (!super.find(desc, instructions, sample)) return false;
		var zero = next(sample.getFirst());
		if (zero == null || zero.getOpcode() != Opcodes.ICONST_0
				|| !(next(zero) instanceof VarInsnNode store) || store.getOpcode() != Opcodes.ISTORE
				|| !(next(store) instanceof VarInsnNode row) || row.getOpcode() != Opcodes.ILOAD || store.var != row.var
				|| !(next(row) instanceof VarInsnNode limit) || limit.getOpcode() != Opcodes.ILOAD
				|| next(limit) == null || next(limit).getOpcode() != Opcodes.IF_ICMPGE) {
			return skip("noise cell loop changed");
		}
		return matches.add(zero);
	}
}
