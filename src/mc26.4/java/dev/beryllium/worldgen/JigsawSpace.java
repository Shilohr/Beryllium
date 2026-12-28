package dev.beryllium.worldgen;

import java.util.BitSet;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.IndexMerger;

/** Subtract a single box from a jigsaw's free space, one run of Z cells at a time. */
public final class JigsawSpace {
	public static final ScopedValue<Boolean> PLACING = ScopedValue.newInstance();

	private final int[] boundary;
	private int previous = -1;
	private int length;
	private int cutStart = -1;
	private int cutEnd;
	private int scanStart, runStart, runEnd;

	private JigsawSpace(int depth) {
		boundary = new int[depth + 1];
	}

	// Use the active merger's indices, including its decisions about coincident
	// coordinates. Each input cell must map to one or more consecutive cells.
	private boolean map(int source, int box, int result) {
		if (result != length || source < 0 || source >= boundary.length - 1) return false;
		if (source != previous) {
			if (source != previous + 1) return false;
			boundary[source] = result;
			previous = source;
		}
		if (box == 0) {
			if (cutStart < 0) cutStart = result;
			else if (cutEnd != result) return false;
			cutEnd = result + 1;
		}
		length++;
		return true;
	}

	public static IndexMerger.IndexConsumer rows(BitSetDiscreteVoxelShape first, BitSet source,
			BitSetDiscreteVoxelShape result, BitSet output, int[] bounds, IndexMerger y, IndexMerger z) {
		int depth = first.getZSize();
		// Amortize setup over a substantial grid and cap the temporary boundary table.
		if (depth < 8 || depth > 1024 || source.length() < 1024 || !fits(first) || !fits(result)) return null;
		JigsawSpace space = new JigsawSpace(depth);
		if (!z.forMergedIndexes(space::map) || space.previous != depth - 1
				|| space.length != result.getZSize() || space.cutStart < 0) return null;
		space.boundary[depth] = space.length;

		return (x1, x2, x) -> {
			if (x1 < 0 || x1 >= first.getXSize()) return true;
			return y.forMergedIndexes((y1, y2, row) -> {
				if (y1 < 0 || y1 >= first.getYSize()) return true;
				int from = (x1 * first.getYSize() + y1) * depth;
				int to = (x * result.getYSize() + row) * space.length;
				if (space.copy(source, from, from + depth, output, to, bounds, x2 == 0 && y2 == 0)) {
					bounds[0] = Math.min(bounds[0], x);
					bounds[1] = Math.min(bounds[1], row);
					bounds[3] = Math.max(bounds[3], x);
					bounds[4] = Math.max(bounds[4], row);
				}
				return true;
			});
		};
	}

	private static boolean fits(BitSetDiscreteVoxelShape grid) {
		return grid.getZSize() > 0 && (long) grid.getXSize() * grid.getYSize() <= Integer.MAX_VALUE / grid.getZSize();
	}

	private boolean copy(BitSet source, int start, int end, BitSet output, int target, int[] bounds, boolean cut) {
		boolean filled = false;
		int cursor = start;
		while (cursor < end) {
			// A single run can span many rows. Scan it once, even for an entirely
			// full grid. A split X or Y cell can also revisit an earlier row.
			if (cursor < scanStart || cursor >= runEnd) {
				scanStart = cursor;
				runStart = source.nextSetBit(cursor);
				if (runStart < 0) {
					runEnd = 0;
					break;
				}
				runEnd = source.nextClearBit(runStart);
			}
			if (runStart >= end) break;
			int lo = boundary[Math.max(cursor, runStart) - start];
			cursor = Math.min(runEnd, end);
			int hi = boundary[cursor - start];
			if (!cut || hi <= cutStart || lo >= cutEnd) {
				fill(output, target, bounds, lo, hi);
				filled = true;
			} else {
				if (lo < cutStart) fill(output, target, bounds, lo, cutStart);
				if (hi > cutEnd) fill(output, target, bounds, cutEnd, hi);
				filled |= lo < cutStart || hi > cutEnd;
			}
		}
		return filled;
	}

	private static void fill(BitSet output, int target, int[] bounds, int lo, int hi) {
		output.set(target + lo, target + hi);
		bounds[2] = Math.min(bounds[2], lo);
		bounds[5] = Math.max(bounds[5], hi - 1);
	}
}
