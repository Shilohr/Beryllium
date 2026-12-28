package dev.beryllium.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.CavePlacement;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.FeaturePlacer;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FeaturePlacer.class, priority = OptionalSite.FAST_PATH)
public abstract class FeaturePlacementMixin {
	// After native context, feature and modifier resolution, before touching the placement stack.
	@Inject(method = "place(Lnet/minecraft/world/level/levelgen/placement/PlacedFeature;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;Z)Z",
		require = 0, expect = 0, allow = 1, cancellable = true, at = @At(value = OptionalSite.AT,
			args = "kind=INVOKE_ASSIGN", target = "Lnet/minecraft/world/level/levelgen/placement/PlacedFeature;placement()Ljava/util/List;"))
	private void beryllium$place(PlacedFeature feature, RandomSource random, BlockPos origin, boolean checkBiome,
			CallbackInfoReturnable<Boolean> cir, @Local PlacementContext context, @Local Feature target,
			@Local List<PlacementModifier> modifiers) {
		if (!checkBiome || SharedConstants.DEBUG_FEATURE_COUNT) return;
		Boolean placed = CavePlacement.tryPlace(context, target, modifiers, random, origin);
		if (placed != null) cir.setReturnValue(placed);
	}
}
