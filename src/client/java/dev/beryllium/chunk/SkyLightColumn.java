package dev.beryllium.chunk;

import java.util.function.BiPredicate;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

/** First downward light-blocking edge, expressed as the Y of the upper block. */
public final class SkyLightColumn {
	private SkyLightColumn() {}

	public static int scan(ChunkAccess chunk, int top, int x, int z, int belowWorld,
			BiPredicate<BlockState, BlockState> occluded) {
		BlockState air = Blocks.AIR.defaultBlockState();
		BlockState upper = air;
		for (int index = top; index >= 0; index--) {
			var section = chunk.getSection(index);
			if (section.hasOnlyAir()) {
				// Minecraft resets the edge here, even below a partial face.
				upper = air;
				continue;
			}
			for (int y = 15; y >= 0; y--) {
				BlockState lower = section.getBlockState(x, y, z);
				// Only the canonical air/air pair has two known empty faces.
				// Check both sides of all other edges, including section seams.
				if ((upper != air || lower != air) && occluded.test(upper, lower)) {
					return SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(index)) + y + 1;
				}
				upper = lower;
			}
		}
		return belowWorld;
	}
}
