package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.ClimateKeys;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(targets = "net.minecraft.world.level.biome.Climate$RTree", priority = OptionalSite.FAST_PATH)
public abstract class ClimateTreeMixin {
	@WrapOperation(method = "search", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/level/biome/Climate$TargetPoint;toParameterArray()[J"))
	private long[] beryllium$searchKey(Climate.TargetPoint point, Operation<long[]> original,
			Climate.TargetPoint target, @Coerce Object metric) {
		long[] key = ClimateKeys.claim(point, metric);
		return key != null ? key : original.call(point);
	}
}
