package dev.beryllium.worldgen;

import dev.beryllium.core.DensityScratch;
import java.util.function.Supplier;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.generator.GradientFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.BinaryFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.SliceFunction;

public final class BiomeBuffers {
	// Minecraft returns the SamplerContext's arena to RandomState before our outer
	// wrapper exits. Use an independent fixed-size arena so no other job can own it.
	public static final DensityScratch SCRATCH = new DensityScratch(4 * 96 * 4, 6, 16);
	private static final ScopedValue<DensityScratch.Scope> FACTORY = ScopedValue.newInstance();
	private static final String CLAMPED = GradientFunction.class.getName() + "$ClampedSampler";

	private BiomeBuffers() {}

	public static boolean eligible(ChunkGenerator generator, Blender blender, ChunkAccess chunk,
			BiomeSource source, Climate.Sampler sampler, int minY, int sizeX, int sizeY, int sizeZ) {
		if (sizeX != 4 || sizeY != 96 || sizeZ != 4 || minY != -16
			|| !(generator instanceof NoiseBasedChunkGenerator noise) || !noise.stable(NoiseGeneratorSettings.OVERWORLD)
			|| source.getClass() != MultiNoiseBiomeSource.class || blender != Blender.empty()
			|| chunk.getClass() != ProtoChunk.class || chunk.isUpgrading() || chunk.getBlendingData() != null
			|| chunk.getHeight() != 384 || chunk.getMinY() != -64 || chunk.getSections().length != 24) {
			return false;
		}
		for (var section : chunk.getSections()) {
			if (section == null || section.getClass() != LevelChunkSection.class
				|| section.getBiomes().getClass() != PalettedContainer.class) return false;
		}
		return completeWrites(sampler);
	}

	static boolean completeWrites(Climate.Sampler sampler) {
		// At 96 rows YSampler never forwards the output grid to its child. It samples
		// into a separate plane, then writes every Y range. AddSampler instead gives
		// the output to its left child, which must initialize it before the additions.
		var context = sampler.temperature().context();
		return context.getClass() == SamplerContext.class
			&& plane(sampler.temperature(), context) && plane(sampler.humidity(), context)
			&& plane(sampler.continentalness(), context) && plane(sampler.erosion(), context)
			&& plane(sampler.weirdness(), context) && sampler.depth().context() == context
			&& sampler.depth().sampler() instanceof BinaryFunction.AddSampler add
			&& TerrainEngine.writesDepth(add.left(), CLAMPED)
			&& add.right() instanceof SliceFunction.YSampler;
	}

	private static boolean plane(DensitySampler.Bound bound, SamplerContext context) {
		return bound.context() == context && bound.sampler() instanceof SliceFunction.YSampler;
	}

	public static <T> T create(DensityScratch.Scope scope, Supplier<T> factory) {
		return ScopedValue.where(FACTORY, scope).call(factory::get);
	}

	public static DensityBuffer next(int size) {
		// Structure generation also calls the factory, outside doCreateBiomes.
		return FACTORY.isBound() ? FACTORY.get().next(size) : null;
	}
}
