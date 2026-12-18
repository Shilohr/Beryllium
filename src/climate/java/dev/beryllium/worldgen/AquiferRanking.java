package dev.beryllium.worldgen;

import net.minecraft.core.BlockPos;

/** The nearest four cached aquifer centers, packed nearest first. Earlier engines use the first three. */
public final class AquiferRanking {
	public static final long FALLBACK = -1L;
	private static final int MAX_DISTANCE = 0xfff;

	private AquiferRanking() {}

	public static long nearest(long[] locations, int base, int width, int plane, int x, int y, int z) {
		int first = Integer.MAX_VALUE, second = first, third = first, fourth = first;
		for (int layer = 0; layer < 3; layer++) {
			int row = base + layer * plane;
			long p = locations[row], q = locations[row + 1];
			long r = locations[row + width], s = locations[row + width + 1];
			// Let the game populate missing centers in its original random order.
			if (p == Long.MAX_VALUE || q == Long.MAX_VALUE || r == Long.MAX_VALUE || s == Long.MAX_VALUE) return FALLBACK;
			int a = distanceSquared(p, x, y, z), b = distanceSquared(q, x, y, z);
			int c = distanceSquared(r, x, y, z), d = distanceSquared(s, x, y, z);
			if (((a | b | c | d) & ~MAX_DISTANCE) != 0) return FALLBACK;

			// Each key is distance:12, inverted (X:1, Y:2, Z:1). The game visits
			// X, Y, Z in that order and replaces an earlier center on equal distance.
			int order = 15 - 2 * layer;
			a = (a << 4) | order;
			b = (b << 4) | (order - 8);
			c = (c << 4) | (order - 1);
			d = (d << 4) | (order - 9);

			// Sort this plane in five comparisons.
			int lowAB = Math.min(a, b), highAB = Math.max(a, b);
			int lowCD = Math.min(c, d), highCD = Math.max(c, d);
			int middleA = Math.max(lowAB, lowCD), middleB = Math.min(highAB, highCD);
			// Pair the two sorted groups in opposite directions. The four smaller
			// keys form a bitonic sequence; two compare/exchange stages sort it.
			int m = Math.min(first, Math.max(highAB, highCD));
			int n = Math.min(second, Math.max(middleA, middleB));
			int o = Math.min(third, Math.min(middleA, middleB));
			int t = Math.min(fourth, Math.min(lowAB, lowCD));
			int lowMO = Math.min(m, o), lowNT = Math.min(n, t);
			int highMO = Math.max(m, o), highNT = Math.max(n, t);
			first = Math.min(lowMO, lowNT);
			second = Math.max(lowMO, lowNT);
			third = Math.min(highMO, highNT);
			fourth = Math.max(highMO, highNT);
		}
		// The four order fields are distinct, so no result can equal FALLBACK.
		return first | ((long) second << 16) | ((long) third << 32) | ((long) fourth << 48);
	}

	private static int distanceSquared(long position, int x, int y, int z) {
		int dx = BlockPos.getX(position) - x;
		int dy = BlockPos.getY(position) - y;
		int dz = BlockPos.getZ(position) - z;
		return dx * dx + dy * dy + dz * dz;
	}

	public static int distance(long rank) {
		return ((int) rank >>> 4) & MAX_DISTANCE;
	}

	public static int index(long rank, int base, int width, int plane) {
		int cell = ~(int) rank & 15;
		return base + (cell >> 3) + ((cell >> 1) & 3) * plane + (cell & 1) * width;
	}
}
