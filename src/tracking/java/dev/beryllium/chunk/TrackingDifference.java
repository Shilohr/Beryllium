package dev.beryllium.chunk;

import java.util.function.Consumer;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ChunkTrackingView.Positioned;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/** Ordered differences of two intersecting player views. No per-player state. */
public final class TrackingDifference {
	private static final int[][] RADII = createRadii();

	private TrackingDifference() {}

	// At each absolute X offset, contains(x,z) is true for a single symmetric Z interval.
	// Use Minecraft's strict, margin-inclusive predicate; the radius never grows as X increases.
	private static int[][] createRadii() {
		int[][] radii = new int[ChunkMap.MAX_VIEW_DISTANCE + 1][];
		for (int d = ChunkMap.MIN_VIEW_DISTANCE; d < radii.length; d++) {
			int[] row = radii[d] = new int[d + 2];
			int z = d + 1;
			for (int x = 0; x < row.length; x++) {
				while (z > 0 && !ChunkTrackingView.isWithinDistance(0, 0, d, x, z, true)) z--;
				row[x] = z;
			}
		}
		return radii;
	}

	private static boolean supported(Positioned view, int x, int z) {
		// Stay inside ordinary world coordinates so the interval endpoints cannot wrap.
		return view.viewDistance() >= ChunkMap.MIN_VIEW_DISTANCE && view.viewDistance() <= ChunkMap.MAX_VIEW_DISTANCE
			&& Math.abs((long) x) <= Level.MAX_LEVEL_SIZE / 16 && Math.abs((long) z) <= Level.MAX_LEVEL_SIZE / 16;
	}

	/** Called only after Minecraft's squareIntersects test. Decline before invoking either consumer. */
	public static boolean tryIntersecting(Positioned from, Positioned to, Consumer<ChunkPos> added, Consumer<ChunkPos> removed) {
		int ax = TrackingCenter.x(from.center()), az = TrackingCenter.z(from.center());
		int bx = TrackingCenter.x(to.center()), bz = TrackingCenter.z(to.center());
		if (!supported(from, ax, az) || !supported(to, bx, bz)) return false;
		int reach = from.viewDistance() + to.viewDistance() + 2;
		if (Math.abs(ax - bx) > reach || Math.abs(az - bz) > reach) return false;
		int[] oldRadii = RADII[from.viewDistance()], newRadii = RADII[to.viewDistance()];
		int minX = Math.min(ax - from.viewDistance(), bx - to.viewDistance()) - 1;
		int maxX = Math.max(ax + from.viewDistance(), bx + to.viewDistance()) + 1;
		for (int x = minX; x <= maxX; x++) {
			int dx = Math.abs(x - ax), nextDx = Math.abs(x - bx);
			if (dx >= oldRadii.length) {
				emit(added, x, bz - newRadii[nextDx], bz + newRadii[nextDx]);
			} else if (nextDx >= newRadii.length) {
				emit(removed, x, az - oldRadii[dx], az + oldRadii[dx]);
			} else {
				int oldMin = az - oldRadii[dx], oldMax = az + oldRadii[dx];
				int newMin = bz - newRadii[nextDx], newMax = bz + newRadii[nextDx];
				// Lower fringe first, then upper. Clip each to its own interval even when
				// the two squares intersect but their Z intervals at this X are disjoint.
				if (oldMin < newMin) emit(removed, x, oldMin, Math.min(oldMax, newMin - 1));
				if (newMin < oldMin) emit(added, x, newMin, Math.min(newMax, oldMin - 1));
				if (oldMax > newMax) emit(removed, x, Math.max(oldMin, newMax + 1), oldMax);
				if (newMax > oldMax) emit(added, x, Math.max(newMin, oldMax + 1), newMax);
			}
		}
		return true;
	}

	private static void emit(Consumer<ChunkPos> visitor, int x, int minZ, int maxZ) {
		for (int z = minZ; z <= maxZ; z++) visitor.accept(new ChunkPos(x, z));
	}
}
