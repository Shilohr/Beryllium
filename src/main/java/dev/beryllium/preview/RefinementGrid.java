package dev.beryllium.preview;

/** Exact sample reuse for aligned orbital grids. Vanadium links to this class by its original name. */
public final class RefinementGrid {
	static final int SIDE = 16;
	static final int NODES = SIDE + 1;

	private RefinementGrid() {}

	/**
	 * Fill a fresh row-major child grid from its parent and the siblings across its internal
	 * X and Z edges. Quadrant bits 0 and 1 select the high X and Z halves respectively.
	 * Pass null for unavailable grids or nodes. Each answer must carry its own dependencies;
	 * the caller owns snapshot identity, publication and invalidation.
	 */
	public static <T> void inherit(int quadrant, T[] child, T[] parent, T[] acrossX, T[] acrossZ) {
		if (quadrant < 0 || quadrant > 3 || child.length != NODES * NODES
				|| !valid(child, parent) || !valid(child, acrossX) || !valid(child, acrossZ)) {
			throw new IllegalArgumentException("Invalid refinement grids");
		}
		int dx = (quadrant & 1) * SIDE, dz = (quadrant >> 1) * SIDE;
		if (parent != null) {
			for (int z = 0; z <= SIDE; z += 2) {
				for (int x = 0; x <= SIDE; x += 2) {
					child[z * NODES + x] = parent[(dz + z) / 2 * NODES + (dx + x) / 2];
				}
			}
		}
		for (int i = 0; i <= SIDE; i++) {
			if (acrossX != null && acrossX[i * NODES + dx] != null) {
				child[i * NODES + SIDE - dx] = acrossX[i * NODES + dx];
			}
			if (acrossZ != null && acrossZ[dz * NODES + i] != null) {
				child[(SIDE - dz) * NODES + i] = acrossZ[dz * NODES + i];
			}
		}
	}

	private static boolean valid(Object[] child, Object[] source) {
		return source == null || source != child && source.length == child.length;
	}
}
