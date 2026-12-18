package dev.beryllium.mixin;

import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.PerlinBands;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.synth.GradientNoise;
import net.minecraft.world.level.levelgen.synth.PerlinNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PerlinNoise.class, priority = OptionalSite.FAST_PATH)
public abstract class PerlinBandsMixin extends GradientNoise {
	@Unique private volatile PerlinBands beryllium$bands;

	private PerlinBandsMixin(RandomSource random) { super(random); }

	@Inject(method = "addToVolume", at = @At(value = OptionalSite.AT, args = "kind=HEAD"),
		cancellable = true, require = 0, expect = 0, allow = 1)
	private void beryllium$addBands(DensityBuffer buffer, DensityVolume grid, double xz, double y, float amplitude, CallbackInfo info) {
		if (((Object) this).getClass() != PerlinNoise.class || !PerlinBands.accepts(buffer, grid, xz, y, amplitude)) return;
		var bands = beryllium$bands;
		if (bands == null) beryllium$bands = bands = new PerlinBands(perms, offsetX, offsetY, offsetZ, y, 0);
		bands.add(buffer, grid, xz, y, amplitude);
		info.cancel();
	}
}
