package dev.beryllium.worldgen;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;

/** Only scalar heights are reusable across both engines. A 26.4 NoiseColumn also
 * owns fluid update flags and surface gradients and must stay with its caller. */
public class StructureHeights {
	static final ScopedValue<StructureHeights> ACTIVE = ScopedValue.newInstance();
	private static final int MAX_HEIGHTS = 512;
	private final Thread owner = Thread.currentThread();
	private final NoiseBasedChunkGenerator generator;
	private final NoiseGeneratorSettings settings;
	private final RandomState state;
	private final ChunkAccess chunk;
	private Long2IntOpenHashMap surface, floor;
	private Boolean reusable;
	boolean sampling;

	StructureHeights(NoiseBasedChunkGenerator generator, RandomState state, ChunkAccess chunk) {
		this.generator = generator;
		this.settings = generator.generatorSettings().value();
		this.state = state;
		this.chunk = chunk;
	}

	public static StructureHeights create(ChunkGenerator generator, RandomState state, ChunkAccess chunk,
			LevelHeightAccessor heightSource) {
		var noise = StructureInputs.generator(generator, state, chunk, heightSource);
		return noise == null ? null : new StructureHeights(noise, state, chunk);
	}

	public static <T> T attempt(StructureHeights queries, Holder<Structure> structure, Supplier<T> generate) {
		if (queries != null && !StructureInputs.supported(structure)) queries = null;
		// Mask an enclosing binding even when a nested candidate does not qualify.
		if (queries == null && !ACTIVE.isBound()) return generate.get();
		return ScopedValue.where(ACTIVE, queries).call(generate::get);
	}

	public static StructureHeights current(ChunkGenerator generator, LevelHeightAccessor bounds, RandomState state) {
		if (!ACTIVE.isBound()) return null;
		var queries = ACTIVE.get();
		return queries != null && queries.owner == Thread.currentThread() && !queries.sampling
			&& queries.generator == generator && queries.chunk == bounds && queries.state == state
			&& queries.settings == queries.generator.generatorSettings().value() && queries.reusable != Boolean.FALSE ? queries : null;
	}

	// Most candidates never ask twice. Inspect the density graph only on the first potential hit.
	final boolean reusable() {
		if (reusable == null) reusable = TerrainFunctions.builtIn(settings);
		return reusable;
	}

	public int height(int x, int z, Heightmap.Types type, IntSupplier sample) {
		Long2IntOpenHashMap heights;
		if (type == Heightmap.Types.WORLD_SURFACE_WG) {
			if (surface == null) surface = new Long2IntOpenHashMap(8);
			heights = surface;
		} else if (type == Heightmap.Types.OCEAN_FLOOR_WG) {
			if (floor == null) floor = new Long2IntOpenHashMap(8);
			heights = floor;
		} else return sample.getAsInt();

		long key = ChunkPos.pack(x, z);
		int cached = heights.getOrDefault(key, Integer.MIN_VALUE);
		if (cached != Integer.MIN_VALUE && reusable()) return cached;
		sampling = true;
		try {
			int height = sample.getAsInt();
			if (heights.size() < MAX_HEIGHTS) heights.put(key, height);
			return height;
		} finally {
			sampling = false;
		}
	}
}
