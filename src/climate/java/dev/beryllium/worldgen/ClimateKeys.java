package dev.beryllium.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.biome.Climate;

/** One seven-long search key per calling thread. Never retain a caller's target, tree or leaf. */
public final class ClimateKeys {
	private static final ThreadLocal<ClimateKeys> LOCAL = ThreadLocal.withInitial(ClimateKeys::new);
	private final long[] key = new long[7];
	private Climate.TargetPoint target;
	private Object metric;
	private long uses;

	private ClimateKeys() {}

	private void fill(Climate.TargetPoint point) {
		key[0] = point.temperature();
		key[1] = point.humidity();
		key[2] = point.continentalness();
		key[3] = point.erosion();
		key[4] = point.depth();
		key[5] = point.weirdness();
		key[6] = 0L;
	}

	public static Object search(Climate.ParameterList<?> list, Climate.TargetPoint point, Object metric,
			Operation<Object> original) {
		var local = LOCAL.get();
		if (local.target != null) {
			// A nested search may even use the same point and metric.
			Object outer = local.metric;
			local.metric = null;
			try {
				return original.call(list, point, metric);
			} finally {
				local.metric = outer;
			}
		}
		if (list.getClass() != Climate.ParameterList.class) return original.call(list, point, metric);
		local.target = point;
		local.metric = metric;
		try {
			return original.call(list, point, metric);
		} finally {
			local.metric = null;
			local.target = null;
		}
	}

	public static long[] claim(Climate.TargetPoint point, Object metric) {
		var local = LOCAL.get();
		if (point == null || point != local.target || metric == null || metric != local.metric) return null;
		// Consume the binding once, but keep the array busy through the entire traversal.
		local.metric = null;
		local.fill(point);
		local.uses++;
		return local.key;
	}

	/** Successful borrows on this thread, for allocation diagnostics. */
	public static long uses() {
		return LOCAL.get().uses;
	}
}
