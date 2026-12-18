package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.SplineInputs;
import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(targets = "net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction$Sampler", priority = OptionalSite.FAST_PATH)
public abstract class SplineSamplerMixin {
	@Coerce
	@WrapOperation(method = "sampleValue", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT, args = "kind=NEW",
		target = "net/minecraft/world/level/levelgen/densityfunction/op/SplineFunction$PointSplineInput"))
	private Object beryllium$point(SamplerContext context, int x, int y, int z, int count, Operation<Object> create) {
		return SplineInputs.point(context, x, y, z, count, create);
	}

	@WrapOperation(method = "sampleValue", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/util/CubicSpline$Multipoint;sample(Lnet/minecraft/util/CubicSpline$Multipoint;Ljava/lang/Object;)F"))
	private float beryllium$evaluate(CubicSpline.Multipoint<?> sampler, Object input, Operation<Float> apply) {
		return SplineInputs.evaluate(sampler, input, apply);
	}

	@Coerce
	@WrapOperation(method = "sampleVolume", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT, args = "kind=NEW",
		target = "net/minecraft/world/level/levelgen/densityfunction/op/SplineFunction$BufferSplineInput"))
	private Object beryllium$volume(SamplerContext context, DensityVolume volume, int count, DensityBuffer output, Operation<Object> create) {
		return SplineInputs.volume(context, volume, count, output, create);
	}
}
