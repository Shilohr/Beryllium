package dev.beryllium.worldgen;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.NoiseColumn;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.op.SliceFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.upscale.UpscaleFunction;

// NoiseChunk now emits solid markers, not a default BlockState. Surface materials
// are assigned later by ChunkTerrainBuilder, outside of base-column queries.
final class TerrainEngine {
	static final Class<?> UPSCALE = UpscaleFunction.class;

	static boolean writesDepth(DensitySampler input, String clamped) {
		// XzSampler writes one full Y column into the output's first slice,
		// then copies it to all other columns before AddSampler reads it.
		return input instanceof SliceFunction.XzSampler column && column.input().getClass().getName().equals(clamped);
	}

	static boolean supportsSolid(NoiseGeneratorSettings settings) {
		return true;
	}

	static BlockState solid(NoiseGeneratorSettings settings) {
		return NoiseColumn.SOLID;
	}

	static boolean surface(BlockState state) {
		return state != NoiseColumn.AIR;
	}

	static boolean floor(BlockState state) {
		return state == NoiseColumn.SOLID;
	}

	static List<BlockState> snapshot(List<BlockState> blocks) {
		return blocks.isEmpty() ? List.of() : Collections.unmodifiableList(new ArrayList<>(blocks));
	}
}
