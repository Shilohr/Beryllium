package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.ClimateLayouts;
import java.lang.invoke.MethodHandles;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(targets = "net.minecraft.world.level.biome.Climate$RTree", priority = OptionalSite.FAST_PATH)
public abstract class ClimateLayoutMixin {
	// These engines hardcode fanout (ten through 1.19.2, then six). The bound
	// only validates recorded shapes: Minecraft always picks the actual groups.
	@Unique private static final int BERYLLIUM_MAX_CHILDREN = 10;
	@Unique private static final ClimateLayouts beryllium$layouts = ClimateLayouts.link(MethodHandles.lookup(), BERYLLIUM_MAX_CHILDREN);

	@Coerce
	@WrapOperation(method = "create(Ljava/util/List;)Lnet/minecraft/world/level/biome/Climate$RTree;", require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, target = "Lnet/minecraft/world/level/biome/Climate$RTree;build(ILjava/util/List;)Lnet/minecraft/world/level/biome/Climate$RTree$Node;"))
	private static Object beryllium$climateLayout(int dimensions, List<?> leaves, Operation<Object> original) throws Throwable {
		if (beryllium$layouts == null) return original.call(dimensions, leaves);
		return beryllium$layouts.build(dimensions, leaves, BERYLLIUM_MAX_CHILDREN, args -> original.call(args[0], args[1]));
	}
}
