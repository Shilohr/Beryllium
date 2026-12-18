package dev.beryllium.worldgen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.biome.Climate;

import static dev.beryllium.worldgen.ClimateOrder.AXES;

/** Local to one subtree. Materialize only the final span of each axis. */
public final class ClimateBounds {
	private final long[] extrema = new long[2 * AXES];

	public ClimateBounds(Climate.Parameter[] first) {
		for (int i = 0; i < AXES; i++) {
			extrema[i] = first[i].min();
			extrema[AXES + i] = first[i].max();
		}
	}

	public void include(Climate.Parameter[] child) {
		for (int i = 0; i < AXES; i++) {
			extrema[i] = Math.min(extrema[i], child[i].min());
			extrema[AXES + i] = Math.max(extrema[AXES + i], child[i].max());
		}
	}

	public List<Climate.Parameter> finish() {
		var result = new ArrayList<Climate.Parameter>(AXES);
		for (int i = 0; i < AXES; i++) {
			result.add(new Climate.Parameter(extrema[i], extrema[AXES + i]));
		}
		return result;
	}
}
