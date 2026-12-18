package dev.beryllium.chunk;

import net.minecraft.core.IdMapper;
import net.minecraft.world.level.chunk.Strategy;

final class PaletteStrategies {
	private static final Class<?> BLOCKS = Strategy.createForBlockStates(new IdMapper<>()).getClass();
	static final Class<?> QUART = Strategy.createForBiomes(new IdMapper<>()).getClass();

	static boolean full(Strategy<?> strategy) {
		return strategy.getClass() == BLOCKS;
	}
}
