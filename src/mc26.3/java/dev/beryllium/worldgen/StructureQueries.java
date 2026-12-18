package dev.beryllium.worldgen;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/** Exact, synchronous base-terrain reads for one weighted structure set at one chunk. */
public final class StructureQueries extends StructureHeights {
	private static final int MIN_Y = -64, DEPTH = 384;
	private static final int MAX_COLUMNS = 16;

	/** Keeps exactly the lifetime of Minecraft's local retry list, including early returns. */
	public static final class Candidates extends ArrayList<StructureSet.StructureSelectionEntry> {
		public final transient StructureQueries queries;

		public Candidates(int capacity, StructureQueries queries) {
			super(capacity);
			this.queries = queries;
		}
	}

	private Long2ObjectOpenHashMap<BlockState[]> columns;

	StructureQueries(NoiseBasedChunkGenerator generator, RandomState state, ChunkAccess chunk) {
		super(generator, state, chunk);
	}

	public static StructureQueries create(ChunkGenerator generator, RandomState state, ChunkAccess chunk,
			LevelHeightAccessor heightSource) {
		var noise = StructureInputs.generator(generator, state, chunk, heightSource);
		return noise == null ? null : new StructureQueries(noise, state, chunk);
	}

	// Nested generation can also run single-candidate sets that never enter attempt().
	public static <T> Consumer<T> isolate(Consumer<T> visit) {
		if (!ACTIVE.isBound()) return visit;
		return set -> ScopedValue.where(ACTIVE, null).run(() -> visit.accept(set));
	}

	public static boolean attempt(StructureQueries queries, StructureSet.StructureSelectionEntry entry,
			BooleanSupplier generate) {
		return StructureHeights.attempt(queries, entry.structure(), generate::getAsBoolean);
	}

	public static StructureQueries current(NoiseBasedChunkGenerator generator, LevelHeightAccessor bounds, RandomState state) {
		return StructureHeights.current(generator, bounds, state) instanceof StructureQueries queries ? queries : null;
	}

	public NoiseColumn column(int x, int z, Supplier<NoiseColumn> sample) {
		if (columns == null) columns = new Long2ObjectOpenHashMap<>(8);
		long key = ChunkPos.pack(x, z);
		var cached = columns.get(key);
		// NoiseColumn.setBlock mutates its array. Neither the original nor a returned copy
		// can be allowed to change what the next portal variant sees.
		if (cached != null && reusable()) return new NoiseColumn(MIN_Y, cached.clone());
		sampling = true;
		try {
			var column = sample.get();
			if (column != null && columns.size() < MAX_COLUMNS) {
				var snapshot = new BlockState[DEPTH];
				for (int i = 0; i < DEPTH; i++) snapshot[i] = column.getBlock(MIN_Y + i);
				columns.put(key, snapshot);
			}
			return column;
		} finally {
			sampling = false;
		}
	}
}
