package dev.beryllium.worldgen;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.structures.JigsawStructure;
import net.minecraft.world.level.levelgen.structure.structures.RuinedPortalStructure;

final class StructureInputs {
	static NoiseBasedChunkGenerator generator(ChunkGenerator generator, RandomState state, ChunkAccess chunk,
			LevelHeightAccessor heightSource) {
		// ProtoChunk delegates its bounds. A custom accessor could change them or observe calls.
		if (chunk.getClass() != ProtoChunk.class || heightSource.getClass() != ServerLevel.class
				|| !(generator instanceof NoiseBasedChunkGenerator noise)
				|| generator.getBiomeSource().getClass() != MultiNoiseBiomeSource.class
				|| noise.generatorSettings().getClass() != Holder.Reference.class
				|| !noise.stable(NoiseGeneratorSettings.OVERWORLD)) return null;
		var level = (ServerLevel) heightSource;
		var size = noise.generatorSettings().value().noiseSettings();
		if (level.dimension() != Level.OVERWORLD || level.getChunkSource().getGenerator() != generator
				|| level.getChunkSource().randomState() != state || size.minY() != TerrainSampler.MIN_Y || size.height() != TerrainSampler.HEIGHT
				|| chunk.getMinY() != TerrainSampler.MIN_Y || chunk.getHeight() != TerrainSampler.HEIGHT
				|| chunk.isUpgrading() || chunk.getBlendingData() != null) return null;
		return noise;
	}

	static boolean supported(Holder<Structure> holder) {
		if (holder.getClass() != Holder.Reference.class && holder.getClass() != Holder.Direct.class) return false;
		var type = holder.value().getClass();
		return type == JigsawStructure.class || type == RuinedPortalStructure.class;
	}
}
