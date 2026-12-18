package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.compat.NoiseCellSite;
import dev.beryllium.worldgen.NoiseCells;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.level.levelgen.densityfunction.op.InterpolatedFunction$Sampler")
public abstract class NoiseCellMixin {
	// Skip the four rows only after filling them inside the same try-with-resources
	// scope. Minecraft owns the grid, sampler call and close.
	@ModifyExpressionValue(method = "sampleWithBlockStep", require = 0, expect = 0, allow = 1,
		at = @At(value = NoiseCellSite.AT, target = "Lnet/minecraft/world/level/levelgen/densityfunction/DensitySampler;sampleVolume("
			+ "Lnet/minecraft/world/level/levelgen/densityfunction/SamplerContext;Lnet/minecraft/world/level/levelgen/densityfunction/DensityBuffer;"
			+ "Lnet/minecraft/world/level/levelgen/densityfunction/DensityVolume;)V"))
	private int beryllium$firstRow(int start, SamplerContext context, DensityBuffer output, DensityVolume volume,
			@Local(ordinal = 1) DensityVolume grid, @Local ScopedDensityBuffer samples) {
		return NoiseCells.tryFill(output, volume, samples, grid) ? grid.sizeZ() - 1 : start;
	}
}
