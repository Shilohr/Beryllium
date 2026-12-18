package dev.beryllium.compat;

import java.util.Collection;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnList;
import org.spongepowered.asm.mixin.injection.struct.InjectionPointData;
import org.spongepowered.asm.mixin.transformer.MixinTargetContext;
import org.spongepowered.asm.mixin.transformer.meta.MixinMerged;
import org.spongepowered.asm.util.Annotations;

/** Only Lithium's own pack method grants us its lock and local palette. */
public final class LithiumSite extends OptionalSite {
	public static final String AT = "dev.beryllium.compat.LithiumSite";
	private static final String SERIALIZER = "net.caffeinemc.mods.lithium.mixin.chunk.serialization.PalettedContainerMixin";
	private final ClassNode container;

	public LithiumSite(InjectionPointData data) {
		super(data);
		container = data.getMixin() instanceof MixinTargetContext context ? context.getTargetClassNode() : null;
	}

	@Override
	public boolean checkPriority(int targetPriority, int mixinPriority) {
		// This hook expects an overwrite. Check who supplied it, regardless of priority.
		return true;
	}

	@Override
	public boolean find(String desc, InsnList instructions, Collection<AbstractInsnNode> matches) {
		if (container == null) return skip("unknown serializer");
		for (var method : container.methods) {
			if (method.instructions.getFirst() != instructions.getFirst()) continue;
			var merged = Annotations.getVisible(method, MixinMerged.class);
			if (merged == null) return false; // Lithium serialization disabled
			if (!SERIALIZER.equals(Annotations.getValue(merged, "mixin"))) return skip("serializer replaced");
			return super.find(desc, instructions, matches);
		}
		return skip("unknown serializer");
	}
}
