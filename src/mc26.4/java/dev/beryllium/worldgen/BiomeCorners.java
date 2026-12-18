package dev.beryllium.worldgen;

/** Select from the resolver's existing offsets in a mixed 4×4×4 cell. */
public final class BiomeCorners {
	private BiomeCorners() {}

	public static int nearest(double[] offsets, int height, int base, double x, double y, double z) {
		// Six Z rows per X and consecutive Y entries. Compare in X/Y/Z order so
		// the first equal corner wins, even though this isn't the array order.
		int nextZ = base + height, nextX = base + 6 * height, nextXZ = nextX + height;
		long a = distance(offsets, base, x, y, z);
		long b = distance(offsets, nextZ, x, y, z - 1);
		long c = distance(offsets, base + 1, x, y - 1, z);
		long d = distance(offsets, nextZ + 1, x, y - 1, z - 1);
		long e = distance(offsets, nextX, x - 1, y, z);
		long f = distance(offsets, nextXZ, x - 1, y, z - 1);
		long g = distance(offsets, nextX + 1, x - 1, y - 1, z);
		long h = distance(offsets, nextXZ + 1, x - 1, y - 1, z - 1);
		long ab = Math.min(a, b), cd = Math.min(c, d), ef = Math.min(e, f), gh = Math.min(g, h);
		int left = choose(ab, cd, choose(a, b, base, nextZ), choose(c, d, base, nextZ) + 1);
		int right = choose(ef, gh, choose(e, f, nextX, nextXZ), choose(g, h, nextX, nextXZ) + 1);
		return choose(Math.min(ab, cd), Math.min(ef, gh), left, right);
	}

	private static long distance(double[] offsets, int index, double x, double y, double z) {
		int pos = index * 3;
		x += offsets[pos];
		y += offsets[pos + 1];
		z += offsets[pos + 2];
		// These squared distances are finite and nonnegative. Their bits sort
		// in the same order, without quantizing or reassociating the sum.
		return Double.doubleToRawLongBits(x * x + y * y + z * z);
	}

	private static int choose(long a, long b, int left, int right) {
		return a <= b ? left : right;
	}
}
