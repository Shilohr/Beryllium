package dev.beryllium.worldgen;

import net.minecraft.util.LinearCongruentialGenerator;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;

/** Reuse just the eight seed-derived displacements of a 4×4×4 biome cell. */
public final class BiomeZoom {
	private static final ThreadLocal<BiomeZoom> LOCAL = ThreadLocal.withInitial(BiomeZoom::new);
	private final double[] offsets = new double[24];
	private long seed;
	private int x = Integer.MIN_VALUE, y, z;

	private BiomeZoom() {}

	public static Biome lookup(long seed, int blockX, int blockY, int blockZ, BiomeManager.NoiseBiomeSource source) {
		int bx = blockX - 2, by = blockY - 2, bz = blockZ - 2;
		int x = bx >> 2, y = by >> 2, z = bz >> 2;
		BiomeZoom cell = LOCAL.get();
		if (cell.x != x || cell.y != y || cell.z != z || cell.seed != seed) cell.fill(seed, x, y, z);
		int corner = cell.closest((bx & 3) * 0.25, (by & 3) * 0.25, (bz & 3) * 0.25);
		// Resolve the biome every time. Even a nested lookup can now replace the entire cell.
		return source.getNoiseBiome(x + (corner >> 2), y + (corner >> 1 & 1), z + (corner & 1));
	}

	private void fill(long seed, int x, int y, int z) {
		for (int corner = 0; corner < 8; corner++) {
			int cx = x + (corner >> 2), cy = y + (corner >> 1 & 1), cz = z + (corner & 1);
			long state = seed;
			for (int pass = 0; pass < 2; pass++) {
				state = LinearCongruentialGenerator.next(state, cx);
				state = LinearCongruentialGenerator.next(state, cy);
				state = LinearCongruentialGenerator.next(state, cz);
			}
			offsets[corner] = displacement(state);
			state = LinearCongruentialGenerator.next(state, seed);
			offsets[corner + 8] = displacement(state);
			offsets[corner + 16] = displacement(LinearCongruentialGenerator.next(state, seed));
		}
		this.seed = seed;
		this.x = x;
		this.y = y;
		this.z = z;
	}

	private static double displacement(long state) {
		return (((state >>> 24) & 1023) / 1024.0 - 0.5) * 0.9;
	}

	private int closest(double dx, double dy, double dz) {
		int best = 0;
		double distance = Double.POSITIVE_INFINITY;
		for (int i = 0; i < 8; i++) {
			double x = (dx - (i >> 2)) + offsets[i];
			double y = (dy - (i >> 1 & 1)) + offsets[i + 8];
			double z = (dz - (i & 1)) + offsets[i + 16];
			// Native summation order and strict comparisons decide boundary ties.
			double candidate = z * z + y * y + x * x;
			if (candidate < distance) {
				best = i;
				distance = candidate;
			}
		}
		return best;
	}
}
