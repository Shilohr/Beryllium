package dev.beryllium.mixin;

import dev.beryllium.worldgen.SplineInputs;
import java.util.Arrays;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(targets = "net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction$PointSplineInput")
public abstract class SplinePointMixin implements SplineInputs.Point {
	@Shadow @Final @Mutable private SamplerContext context;
	@Shadow @Final @Mutable private int blockX;
	@Shadow @Final @Mutable private int blockY;
	@Shadow @Final @Mutable private int blockZ;
	@Shadow @Final private float[] cachedValues;

	@Override
	public int beryllium$capacity() {
		return cachedValues.length;
	}

	@Override
	public void beryllium$reset(SamplerContext context, int x, int y, int z) {
		this.context = context;
		blockX = x;
		blockY = y;
		blockZ = z;
		Arrays.fill(cachedValues, Float.NaN);
	}

	@Override
	public void beryllium$clear() {
		context = null;
	}
}
