package dev.beryllium.chunk;

import net.minecraft.core.IdMapper;
import net.minecraft.world.level.chunk.Strategy;

// 26.4 stores both full-resolution biomes and a separate 4x4x4 noise grid.
final class PaletteStrategies {
	private static final Class<?> BLOCKS = Strategy.createForBlockStates(new IdMapper<>()).getClass();
	private static final Class<?> BIOMES = Strategy.createForBiomes(new IdMapper<>()).getClass();
	static final Class<?> QUART = Strategy.createForNoiseBiomes(new IdMapper<>()).getClass();

	static boolean full(Strategy<?> strategy) {
		return strategy.getClass() == BLOCKS || strategy.getClass() == BIOMES;
	}
}
