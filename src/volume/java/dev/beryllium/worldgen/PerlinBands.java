package dev.beryllium.worldgen;

import net.minecraft.SharedConstants;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;
import net.minecraft.world.level.levelgen.synth.GradientNoise;

/** Per-octave data for the Overworld's 4 × 8 × 4 interpolation grid. */
public final class PerlinBands {
	private static final int WIDTH = 5, HEIGHT = 49, MIN_Y = -64, STEP_Y = 8;
	private final byte[] permutation;
	private final float[] gradients;
	private final double offsetX, offsetY, offsetZ, smear;
	private final Rows rows;

	public static boolean accepts(DensityBuffer buffer, DensityVolume grid, double xzScale, double yScale, float amplitude) {
		return grid.sizeY() == HEIGHT && grid.sizeX() == WIDTH && grid.sizeZ() == WIDTH
			&& grid.minBlockY() == MIN_Y && grid.stepBlockY() == STEP_Y && grid.stepBlockX() == 4 && grid.stepBlockZ() == 4
			&& (buffer.getClass() == DensityBuffer.class || buffer.getClass() == ScopedDensityBuffer.class)
			&& buffer.size() == grid.size() && !SharedConstants.DEBUG_ENABLE_FARLANDS
			&& Math.abs(xzScale) <= 65536 && Math.abs(yScale) <= 65536 && Float.isFinite(amplitude);
	}

	public PerlinBands(byte[] permutation, double offsetX, double offsetY, double offsetZ, double yScale, double smear) {
		this.permutation = permutation;
		this.offsetX = offsetX;
		this.offsetY = offsetY;
		this.offsetZ = offsetZ;
		this.smear = smear;
		gradients = Lattice.expand(permutation);
		rows = new Rows(offsetY, yScale, smear);
	}

	// Access the game's protected coordinate wrap and gradient table without constructing another generator.
	private abstract static class Lattice extends GradientNoise {
		private Lattice(RandomSource random) { super(random); }

		static double coordinate(double value) { return wrap(value); }

		static float[] expand(byte[] permutation) {
			// Duplicate the first vector so both Z faces are contiguous even at index 255.
			float[] result = new float[257 * 3];
			for (int i = 0; i <= 256; i++) {
				var gradient = GRADIENT[permutation[i & 255] & 15];
				result[i * 3] = gradient.x();
				result[i * 3 + 1] = gradient.y();
				result[i * 3 + 2] = gradient.z();
			}
			return result;
		}
	}

	/** All 25 columns see the same Y coordinates. Only the first scale is retained. */
	private static final class Rows {
		final double scale;
		final boolean singleRows;
		final int[] end = new int[HEIGHT], cell = new int[HEIGHT];
		final float[] delta = new float[HEIGHT], fade = new float[HEIGHT];

		Rows(double offset, double scale, double smear) {
			this.scale = scale;
			boolean single = true;
			int start = 0;
			for (int i = 0; i < HEIGHT; i++) {
				double raw = (MIN_Y + i * STEP_Y) * scale;
				double y = Lattice.coordinate(raw) + offset;
				cell[i] = Mth.floor(y);
				double fraction = y - cell[i];
				fade[i] = Mth.smoothstep((float) fraction);
				// Smearing shifts only the dot products. Keep the original float epsilon
				// promoted to double and round the difference, not its operands.
				if (smear != 0) {
					double limit = raw >= 0 && raw < fraction ? raw : fraction;
					fraction -= Mth.floor(limit / smear + 1.0e-7f) * smear;
				}
				delta[i] = (float) fraction;
				if (i > 0 && cell[i] != cell[i - 1]) start = i;
				if (start != i) single = false;
				end[start] = i + 1;
			}
			singleRows = single;
		}
	}

	public void add(DensityBuffer buffer, DensityVolume grid, double xzScale, double yScale, float amplitude) {
		Rows vertical = rows.scale == yScale ? rows : new Rows(offsetY, yScale, smear);
		for (int x = 0; x < WIDTH; x++) {
			double px = Lattice.coordinate(grid.blockX(x) * xzScale) + offsetX;
			int ix = Mth.floor(px);
			float dx = (float) (px - ix);
			int left = permutation[ix & 255] & 255;
			int right = permutation[(ix + 1) & 255] & 255;
			float fadeX = Mth.smoothstep(dx);
			for (int z = 0; z < WIDTH; z++) {
				double pz = Lattice.coordinate(grid.blockZ(z) * xzScale) + offsetZ;
				int iz = Mth.floor(pz);
				float dz = (float) (pz - iz);
				// 26.3 and 26.4 have opposite horizontal strides. Both are contiguous in Y.
				int base = grid.indexUnchecked(x, 0, z);
				float fadeZ = Mth.smoothstep(dz);
				if (vertical.singleRows) {
					singleRows(vertical, buffer, base, amplitude, left, right, iz, dx, dz, fadeX, fadeZ);
				} else {
					column(vertical, buffer, base, amplitude, left, right, iz, dx, dz, fadeX, fadeZ);
				}
			}
		}
	}

	private int vector(int xy, int z) {
		return ((permutation[xy & 255] + z) & 255) * 3;
	}

	private void column(Rows vertical, DensityBuffer buffer, int base, float amplitude, int left, int right, int z,
			float dx, float dz, float fadeX, float fadeZ) {
		float[] g = gradients;
		int upper = 0;
		float xa = 0, ya = 0, xb = 0, yb = 0, xe = 0, ye = 0, xf = 0, yf = 0;
		for (int start = 0; start < HEIGHT;) {
			int floor = vertical.cell[start], end = vertical.end[start];
			// Adjacent bands share a face. Reuse only the XZ sum and Y coefficient;
			// the (possibly smeared) Y displacement still belongs to each row.
			if (start == 0 || upper != floor) {
				int a = vector(left + floor, z), b = vector(right + floor, z);
				xa = g[a] * dx + g[a + 2] * dz;
				ya = g[a + 1];
				xb = g[b] * (dx - 1) + g[b + 2] * dz;
				yb = g[b + 1];
				xe = g[a + 3] * dx + g[a + 5] * (dz - 1);
				ye = g[a + 4];
				xf = g[b + 3] * (dx - 1) + g[b + 5] * (dz - 1);
				yf = g[b + 4];
			}
			int c = vector(left + floor + 1, z), d = vector(right + floor + 1, z);
			// The volume sampler adds X and Z before Y. The scalar sampler's order differs.
			float xc = g[c] * dx + g[c + 2] * dz, yc = g[c + 1];
			float xd = g[d] * (dx - 1) + g[d + 2] * dz, yd = g[d + 1];
			float xg = g[c + 3] * dx + g[c + 5] * (dz - 1), yg = g[c + 4];
			float xh = g[d + 3] * (dx - 1) + g[d + 5] * (dz - 1), yh = g[d + 4];
			for (int i = start; i < end; i++) {
				float y = vertical.delta[i], previous = y - 1;
				buffer.addTo(base + i, amplitude * Mth.lerp3(fadeX, vertical.fade[i], fadeZ,
					xa + ya * y, xb + yb * y, xc + yc * previous, xd + yd * previous,
					xe + ye * y, xf + yf * y, xg + yg * previous, xh + yh * previous));
			}
			upper = floor + 1;
			xa = xc; ya = yc;
			xb = xd; yb = yd;
			xe = xg; ye = yg;
			xf = xh; yf = yh;
			start = end;
		}
	}

	// High-frequency octaves with no repeated cell need only one counted loop.
	private void singleRows(Rows vertical, DensityBuffer buffer, int base, float amplitude, int left, int right, int z,
			float dx, float dz, float fadeX, float fadeZ) {
		float[] g = gradients;
		for (int i = 0; i < HEIGHT; i++) {
			int floor = vertical.cell[i];
			int a = vector(left + floor, z), b = vector(right + floor, z);
			int c = vector(left + floor + 1, z), d = vector(right + floor + 1, z);
			float y = vertical.delta[i], previous = y - 1;
			buffer.addTo(base + i, amplitude * Mth.lerp3(fadeX, vertical.fade[i], fadeZ,
				dot(g, a, dx, dz, y), dot(g, b, dx - 1, dz, y),
				dot(g, c, dx, dz, previous), dot(g, d, dx - 1, dz, previous),
				dot(g, a + 3, dx, dz - 1, y), dot(g, b + 3, dx - 1, dz - 1, y),
				dot(g, c + 3, dx, dz - 1, previous), dot(g, d + 3, dx - 1, dz - 1, previous)));
		}
	}

	private static float dot(float[] g, int index, float x, float z, float y) {
		return g[index] * x + g[index + 2] * z + g[index + 1] * y;
	}
}
