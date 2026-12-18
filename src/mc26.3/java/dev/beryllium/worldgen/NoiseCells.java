package dev.beryllium.worldgen;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;

/** Reuse each interpolated horizontal face as the bottom of the next cell in this fill. */
public final class NoiseCells {
	private NoiseCells() {}

	public static boolean tryFill(DensityBuffer output, DensityVolume volume, ScopedDensityBuffer samples, DensityVolume grid) {
		if (volume.sizeX() != 16 || volume.sizeZ() != 16 || volume.sizeY() != 384) return false;
		int height = grid.stepBlockY();
		if ((height != 4 && height != 8) || grid.stepBlockX() != 4 || grid.stepBlockZ() != 4
			|| grid.sizeX() != 5 || grid.sizeZ() != 5 || grid.sizeY() != 384 / height + 1
			|| grid.minBlockX() != volume.minBlockX() || grid.minBlockY() != volume.minBlockY() || grid.minBlockZ() != volume.minBlockZ()
			|| volume.stepBlockX() != 1 || volume.stepBlockY() != 1 || volume.stepBlockZ() != 1) return false;

		// Only plain storage allows changing the order of independent writes.
		if ((output.getClass() != ScopedDensityBuffer.class && output.getClass() != DensityBuffer.class)
			|| samples.getClass() != ScopedDensityBuffer.class || output == samples
			|| output.size() != volume.size() || samples.size() != grid.size()) return false;
		// Leave non-finite payloads and values near float overflow to the original loop.
		for (int i = 0; i < samples.size(); i++) {
			if (!(Math.abs(samples.get(i)) <= 0x1p120f)) return false;
		}
		fill(output, volume, samples, grid);
		return true;
	}

	private static void fill(DensityBuffer output, DensityVolume volume, DensityBuffer samples, DensityVolume grid) {
		int height = grid.stepBlockY();
		float inverse = 1.0f / height;
		int stride = volume.sizeY();
		for (int z = 0; z < volume.sizeZ(); z++) {
			float fraction = (z & 3) * 0.25f;
			for (int x = 0; x < volume.sizeX(); x += 4) {
				int near = grid.indexUnchecked(x / 4, 0, z / 4);
				int far = grid.indexUnchecked(x / 4, 0, z / 4 + 1);
				int at = volume.indexUnchecked(x, 0, z);
				float a = 0, b = 0, c = 0, d = 0;
				for (int y = 0; y < grid.sizeY(); y++) {
					float left = Mth.lerp(fraction, samples.get(near + y), samples.get(far + y));
					float right = Mth.lerp(fraction, samples.get(near + grid.sizeY() + y), samples.get(far + grid.sizeY() + y));
					float nextA = Mth.lerp(0.0f, left, right);
					float nextB = Mth.lerp(0.25f, left, right);
					float nextC = Mth.lerp(0.5f, left, right);
					float nextD = Mth.lerp(0.75f, left, right);
					if (y != 0) {
						write(output, at, height, inverse, a, nextA);
						write(output, at + stride, height, inverse, b, nextB);
						write(output, at + 2 * stride, height, inverse, c, nextC);
						write(output, at + 3 * stride, height, inverse, d, nextD);
						at += height;
					}
					a = nextA;
					b = nextB;
					c = nextC;
					d = nextD;
				}
			}
		}
	}

	private static void write(DensityBuffer output, int at, int height, float inverse, float bottom, float top) {
		// Keep the first addition (signed zero) and round after every step. The
		// accumulated endpoint is not interchangeable with the next face.
		float step = (top - bottom) * inverse;
		float value = bottom + step * 0.0f;
		for (int i = 0; i < height; i++) {
			output.set(at + i, value);
			value += step;
		}
	}
}
