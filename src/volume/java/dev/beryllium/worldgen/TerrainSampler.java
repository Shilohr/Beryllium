package dev.beryllium.worldgen;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.PositionalRandomFactory;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityBufferPool;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;

/**
 * Synchronous, read-only base terrain for one Overworld revision. Capture on the server
 * thread. Retire the source before replacing the world or settings, and check the result's
 * revision before accepting it. No chunk, generator, level or RandomState is retained.
 */
public final class TerrainSampler implements AutoCloseable {
	public static final int MAX_POINTS = 289;
	public static final int MIN_Y = -64, HEIGHT = 384;

	public interface FluidSource {
		Aquifer.FluidPicker beryllium$fluidPicker();
	}

	public record Point(int x, int z) {
		public Point {
			if (x < -30_000_000 || x >= 30_000_000 || z < -30_000_000 || z >= 30_000_000) {
				throw new IllegalArgumentException("Position outside the world");
			}
		}

		// Minecraft sizes its aquifer grid and computes the upper fluid cutoff from
		// (block - 5) >> 4. A normal chunk can span four different scalar grids.
		long cell() {
			return ChunkPos.pack((x - 5) >> 4, (z - 5) >> 4);
		}
	}

	public enum Detail { HEIGHTS, COLUMNS }

	/** First-free WG heights. Blocks are bottom-up from MIN_Y, or empty for HEIGHTS.
	 * On 26.4 a null entry is the native NoiseColumn.SOLID marker, before material rules. */
	public record Column(int surfaceY, int oceanFloorY, List<BlockState> blocks) {
		public Column {
			blocks = TerrainEngine.snapshot(blocks);
		}
	}

	public record Result(long revision, List<Column> columns) {
		public Result {
			columns = List.copyOf(columns);
		}
	}

	private final long revision;
	private final DensitySampler density;
	private final BlockState solid;
	private final Aquifer.FluidPicker fluids;
	private final Aquifer.Config aquifer;
	private final PositionalRandomFactory random;
	private final IdentityHashMap<DensityFunction, DensitySampler> inputs = new IdentityHashMap<>(6);
	private volatile boolean closed;

	/** Unsupported sources decline the request; never fall back to loading a chunk. */
	public static Optional<TerrainSampler> capture(ServerLevel level, long revision) {
		if (level.getClass() != ServerLevel.class || !level.getServer().isSameThread()
				|| level.dimension() != Level.OVERWORLD || level.getMinY() != MIN_Y || level.getHeight() != HEIGHT) {
			return Optional.empty();
		}
		var source = level.getChunkSource();
		var generator = source.getGenerator();
		if (!(generator instanceof FluidSource access) || !(generator instanceof NoiseBasedChunkGenerator noise)
				|| generator.getBiomeSource().getClass() != MultiNoiseBiomeSource.class
				|| noise.generatorSettings().getClass() != Holder.Reference.class
				|| !noise.stable(NoiseGeneratorSettings.OVERWORLD)) return Optional.empty();

		var settings = noise.generatorSettings().value();
		if (level.registryAccess().lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(NoiseGeneratorSettings.OVERWORLD).value() != settings
				|| source.randomState().seed() != level.getSeed() || !supported(settings)) return Optional.empty();
		return Optional.of(new TerrainSampler(revision, settings, source.randomState(), access.beryllium$fluidPicker()));
	}

	static boolean supported(NoiseGeneratorSettings settings) {
		var size = settings.noiseSettings();
		return size.minY() == MIN_Y && size.height() == HEIGHT && settings.aquifers().isPresent()
			&& !settings.useLegacyRandomSource() && TerrainFunctions.builtIn(settings);
	}

	TerrainSampler(long revision, NoiseGeneratorSettings settings, RandomState state, Aquifer.FluidPicker fluids) {
		this.revision = revision;
		this.fluids = fluids;
		solid = TerrainEngine.solid(settings);
		aquifer = settings.aquifers().orElseThrow();
		random = state.getOrCreateRandomFactory(Identifier.withDefaultNamespace("aquifer"));
		// Resolve the same compiled functions as NoiseChunk before leaving the owning thread.
		// Only unbound samplers are shared. Each read owns its caches and mutable aquifers.
		for (var function : List.of(aquifer.barrierNoise(), aquifer.fluidLevelFloodednessNoise(),
				aquifer.fluidLevelSpreadNoise(), aquifer.lavaNoise(), aquifer.exclusion(), aquifer.surfaceLevel())) {
			inputs.put(function, state.getSampler(function));
		}
		density = state.getSampler(settings.noiseRouter().finalDensity());
	}

	/** Snapshot the request before callbacks. Duplicates share an immutable result, in input order. */
	public Result sample(List<Point> request, Detail detail, BooleanSupplier cancelled) {
		Objects.requireNonNull(detail);
		if (request.size() > MAX_POINTS) throw new IllegalArgumentException("Batch too large");
		var points = List.copyOf(request);
		check(cancelled);
		var groups = new LinkedHashMap<Long, List<Point>>();
		for (var p : new LinkedHashSet<>(points)) {
			groups.computeIfAbsent(p.cell(), key -> new ArrayList<>()).add(p);
		}
		var results = new HashMap<Point, Column>();
		var arena = new Arena();
		for (var group : groups.values()) {
			check(cancelled);
			try {
				var volume = bounds(group);
				var context = SamplerContext.builder().useBufferArena(arena).enableCaches().build();
				var water = aquifer.create(fn -> inputs.get(fn).bind(context), random, volume, fluids);
				var sampler = density.bind(context);
				// At low coverage, share the aquifer but don't fill a mostly empty rectangle.
				if (volume.sizeX() * volume.sizeZ() > group.size() * 4) {
					for (var p : group) {
						check(cancelled);
						var single = new DensityVolume(1, HEIGHT, 1, p.x, MIN_Y, p.z);
						try (var buffer = sampler.sampleVolume(single)) {
							results.put(p, scan(p, detail, water, single, buffer));
						}
					}
				} else {
					try (var buffer = sampler.sampleVolume(volume)) {
						for (var p : group) {
							check(cancelled);
							results.put(p, scan(p, detail, water, volume, buffer));
						}
					}
				}
			} finally {
				arena.finishGroup();
			}
		}
		var ordered = new ArrayList<Column>(points.size());
		for (var point : points) ordered.add(results.get(point));
		check(cancelled);
		return new Result(revision, ordered);
	}

	private static DensityVolume bounds(List<Point> group) {
		int x = group.getFirst().x, z = group.getFirst().z, endX = x, endZ = z;
		for (var p : group) {
			x = Math.min(x, p.x);
			z = Math.min(z, p.z);
			endX = Math.max(endX, p.x);
			endZ = Math.max(endZ, p.z);
		}
		return new DensityVolume(endX - x + 1, HEIGHT, endZ - z + 1, x, MIN_Y, z);
	}

	private Column scan(Point p, Detail detail, Aquifer water, DensityVolume volume, DensityBuffer buffer) {
		int surface = MIN_Y, floor = MIN_Y;
		var blocks = detail == Detail.COLUMNS ? new BlockState[HEIGHT] : null;
		int x = p.x - volume.minBlockX(), z = p.z - volume.minBlockZ();
		for (int i = HEIGHT - 1; i >= 0; i--) {
			int y = MIN_Y + i;
			var block = water.computeSubstance(p.x, y, p.z, buffer.get(volume.indexUnchecked(x, i, z)));
			if (block == null) block = solid;
			if (surface == MIN_Y && TerrainEngine.surface(block)) surface = y + 1;
			if (floor == MIN_Y && TerrainEngine.floor(block)) floor = y + 1;
			if (blocks != null) blocks[i] = block;
			else if (surface != MIN_Y && floor != MIN_Y) break;
		}
		return new Column(surface, floor, blocks == null ? List.of() : Arrays.asList(blocks));
	}

	private void check(BooleanSupplier cancelled) {
		if (cancelled.getAsBoolean() || closed || Thread.currentThread().isInterrupted()) {
			throw new CancellationException("Terrain batch retired");
		}
	}

	@Override
	public void close() {
		closed = true;
	}

	/** Cache cells hold leases past sampleVolume. Return even those after the last read
	 * of a group, never to another job. Count capacity including idle buffers and padding. */
	static final class Arena extends DensityBufferPool {
		static final int MAX_FLOATS = 2 * 1024 * 1024;
		private final IdentityHashMap<ScopedDensityBuffer, Boolean> owned = new IdentityHashMap<>();
		private int capacity;

		Arena() {
			super(0);
		}

		@Override
		public ScopedDensityBuffer acquire(int size) {
			if (size < 0 || size > MAX_FLOATS - capacity) throw new IllegalStateException("Terrain scratch limit");
			var buffer = super.acquire(size);
			if (owned.put(buffer, true) == null) capacity += buffer.capacity();
			return buffer;
		}

		void finishGroup() {
			// Close is idempotent, including for temporaries already returned by Minecraft.
			for (var buffer : owned.keySet()) buffer.close();
			if (capacity > MAX_FLOATS / 2) {
				clear();
				owned.clear();
				capacity = 0;
			}
		}
	}
}
