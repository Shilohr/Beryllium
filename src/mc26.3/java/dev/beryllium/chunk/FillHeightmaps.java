package dev.beryllium.chunk;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseChunk;

/** Completion markers for the two fresh maps in one descending noise fill. */
public final class FillHeightmaps {
	private static final Class<?> FIXED_HEIGHT = LevelHeightAccessor.create(0, 16).getClass();
	private Heightmap first, second;
	private int firstColumn = -1, secondColumn = -1;
	private int firstY, secondY;

	private FillHeightmaps() {}

	public static FillHeightmaps start(NoiseChunk noise, ChunkAccess chunk, LevelHeightAccessor bounds) {
		// getMinY delegates to the height source on every packed read. Do not
		// elide those calls for a custom (possibly mutable) accessor.
		if (chunk.getClass() != ProtoChunk.class || noise.getClass() != NoiseChunk.class
				|| (bounds.getClass() != ServerLevel.class && bounds.getClass() != FIXED_HEIGHT)
				|| chunk.isUpgrading() || chunk.getBlendingData() != null
				|| chunk.hasPrimedHeightmap(Heightmap.Types.OCEAN_FLOOR_WG)
				|| chunk.hasPrimedHeightmap(Heightmap.Types.WORLD_SURFACE_WG)
				|| noise.aquifer().getClass() != Aquifer.NoiseBasedAquifer.class) return null;

		var volume = noise.volume();
		if (volume.sizeX() != 16 || volume.sizeZ() != 16 || volume.stepBlockY() != 1
				|| volume.minBlockY() != -64 || volume.sizeY() != 384
				|| bounds.getMinY() != -64 || bounds.getHeight() != 384) return null;
		for (var section : chunk.getSections()) {
			if (section == null || section.getClass() != LevelChunkSection.class
					|| section.getStates().getClass() != PalettedContainer.class) return null;
		}
		return new FillHeightmaps();
	}

	public boolean update(Heightmap map, int x, int y, int z, BlockState state, Operation<Boolean> original) {
		if (map.getClass() != Heightmap.class || (x | z) >>> 4 != 0) return original.call(map, x, y, z, state);
		// Only skip lower writes in a descending column. If a wrapper revisits a
		// higher position, forget the marker and let the full chain run again.
		int column = z * 16 + x;
		if (first == null) first = map;
		if (map == first) {
			if (firstColumn == column && y < firstY) return false;
			firstColumn = -1;
		} else {
			if (second == null) second = map;
			if (map != second) return original.call(map, x, y, z, state);
			if (secondColumn == column && y < secondY) return false;
			secondColumn = -1;
		}
		if (!original.call(map, x, y, z, state)) return false;
		// A successful call can also lower the map, or be handled by another mod.
		if (map.getFirstAvailable(x, z) != y + 1) return true;
		if (map == first) {
			firstColumn = column;
			firstY = y;
		} else {
			secondColumn = column;
			secondY = y;
		}
		return true;
	}
}
