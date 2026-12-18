package dev.beryllium.worldgen;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/** One idle input of each kind per thread. Never publish an input while it is in use. */
public final class SplineInputs {
	private static final int LIMIT = 4;
	private static final ThreadLocal<SplineInputs> LOCAL = ThreadLocal.withInitial(SplineInputs::new);

	// The input types are private to SplineFunction. Keep their coordinate and buffer logic intact.
	public interface Point {
		int beryllium$capacity();
		void beryllium$reset(SamplerContext context, int x, int y, int z);
		void beryllium$clear();
	}

	public interface Volume {
		int beryllium$capacity();
		void beryllium$reset(SamplerContext context, DensityVolume volume, DensityBuffer output);
		void beryllium$clear();
	}

	private Point point;
	private Volume volume;

	private SplineInputs() {}

	private static boolean retain(int capacity) {
		return capacity > 0 && capacity <= LIMIT;
	}

	public static Object point(SamplerContext context, int x, int y, int z, int count, Operation<Object> create) {
		var local = LOCAL.get();
		var input = local.point;
		if (input == null || count < 1 || count > input.beryllium$capacity()) {
			return create.call(context, x, y, z, count);
		}
		local.point = null;
		input.beryllium$reset(context, x, y, z);
		return input;
	}

	// The sealed spline tree reads the private input synchronously. A custom
	// coordinate sampler receives only the context and position, never the input.
	public static float evaluate(Object sampler, Object input, Operation<Float> apply) {
		if (!(input instanceof Point point)) return apply.call(sampler, input);
		try {
			return apply.call(sampler, input);
		} finally {
			if (retain(point.beryllium$capacity())) {
				point.beryllium$clear();
				LOCAL.get().point = point;
			}
		}
	}

	public static Object volume(SamplerContext context, DensityVolume volume, int count, Operation<Object> create) {
		return volume(context, volume, count, null, create);
	}

	public static Object volume(SamplerContext context, DensityVolume volume, int count, DensityBuffer output, Operation<Object> create) {
		var local = LOCAL.get();
		var input = local.volume;
		if (input == null || count < 1 || count > input.beryllium$capacity()) {
			return output == null ? create.call(context, volume, count) : create.call(context, volume, count, output);
		}
		local.volume = null;
		input.beryllium$reset(context, volume, output);
		return input;
	}

	/** Called only after Minecraft closed the last buffer. */
	public static void closed(Volume input) {
		if (retain(input.beryllium$capacity())) {
			input.beryllium$clear();
			LOCAL.get().volume = input;
		}
	}
}
