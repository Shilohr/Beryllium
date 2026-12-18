package dev.beryllium.mixin;

import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.PerlinBands;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import net.minecraft.world.level.levelgen.synth.SmearedPerlinNoise;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SmearedPerlinNoise.class, priority = OptionalSite.FAST_PATH)
public abstract class SmearedPerlinBandsMixin extends PerlinNoise {
	@Shadow @Final private double fudgeYScale;
	@Unique private volatile PerlinBands beryllium$smearedBands;

	private SmearedPerlinBandsMixin(RandomSource random) { super(random); }

	@Inject(method = "addToVolume", at = @At(value = OptionalSite.AT, args = "kind=HEAD"),
		cancellable = true, require = 0, expect = 0, allow = 1)
	private void beryllium$addSmearedBands(DensityBuffer buffer, DensityVolume grid, double xz, double y, float amplitude, CallbackInfo info) {
		if (((Object) this).getClass() != SmearedPerlinNoise.class || !(fudgeYScale > 0 && fudgeYScale <= 65536)
			|| !PerlinBands.accepts(buffer, grid, xz, y, amplitude)) return;
		var bands = beryllium$smearedBands;
		if (bands == null) beryllium$smearedBands = bands = new PerlinBands(perms, offsetX, offsetY, offsetZ, y, fudgeYScale);
		bands.add(buffer, grid, xz, y, amplitude);
		info.cancel();
	}
}
