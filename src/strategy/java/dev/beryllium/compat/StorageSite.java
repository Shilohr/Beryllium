package dev.beryllium.compat;

import java.util.ArrayList;
import java.util.Collection;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.spongepowered.asm.mixin.injection.points.BeforeNew;
import org.spongepowered.asm.mixin.injection.struct.InjectionPointData;

/** Match the same allocation for the packing slice and its compact-index consumer. */
public final class StorageSite extends OptionalSite {
	public static final String AT = "dev.beryllium.compat.StorageSite";
	// Loom remaps ordinary method references in custom @At points, but only
	// remaps constructor return-type syntax for the literal built-in "NEW".
	public static final String CONSTRUCTOR = "Lnet/minecraft/util/SimpleBitStorage;<init>(II[I)V";

	public StorageSite(InjectionPointData data) {
		super(data);
	}

	@Override
	public boolean find(String desc, InsnList instructions, Collection<AbstractInsnNode> matches) {
		var found = new ArrayList<AbstractInsnNode>(1);
		if (!super.find(desc, instructions, found)) return false;
		var constructor = (MethodInsnNode) found.getFirst();
		for (var node = constructor.getPrevious(); node != null; node = node.getPrevious()) {
			if (node.getOpcode() == Opcodes.NEW && node instanceof TypeInsnNode allocation
					&& allocation.desc.equals(constructor.owner)
					&& BeforeNew.findInitNodeFor(instructions, allocation, constructor.desc) == constructor) {
				matches.add(allocation);
				return true;
			}
		}
		return skip("storage allocation changed");
	}
}
