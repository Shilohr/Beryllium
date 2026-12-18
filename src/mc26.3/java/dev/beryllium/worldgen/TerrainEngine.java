package dev.beryllium.worldgen;

import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.op.InterpolatedFunction;

final class TerrainEngine {
	static final Class<?> UPSCALE = InterpolatedFunction.class;

	static boolean writesDepth(DensitySampler input, String clamped) {
		return input.getClass().getName().equals(clamped);
	}

	static boolean supportsSolid(NoiseGeneratorSettings settings) {
		return settings.defaultBlock() == Blocks.STONE.defaultBlockState();
	}

	static BlockState solid(NoiseGeneratorSettings settings) {
		return settings.defaultBlock();
	}

	static boolean surface(BlockState state) {
		return Heightmap.Types.WORLD_SURFACE_WG.isOpaque().test(state);
	}

	static boolean floor(BlockState state) {
		return Heightmap.Types.OCEAN_FLOOR_WG.isOpaque().test(state);
	}

	static List<BlockState> snapshot(List<BlockState> blocks) {
		return List.copyOf(blocks);
	}
}
