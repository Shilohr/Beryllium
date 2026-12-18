package dev.beryllium.worldgen;

import net.minecraft.util.Interval;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.generator.NoiseFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.SliceFunction;
import net.minecraft.world.level.levelgen.synth.Noise;
import net.minecraft.world.level.levelgen.synth.NoiseStack;

/** One last scalar evaluation per eligible channel, confined to one synchronous biome search. */
public final class SearchNoise implements Noise {
	private static final String PERLIN = NoiseStack.class.getName() + "$Perlin";

	private final Noise input;
	private long lastX, lastY, lastZ;
	private float value = Float.NaN;

	SearchNoise(Noise input) {
		this.input = input;
	}

	public static Climate.Sampler createSampler(RandomState state) {
		// Match BiomeSource.createCachingResolver. Decorate only these fresh
		// bindings, never the compiled samplers shared by RandomState.
		var context = SamplerContext.builder().enableCaches().build();
		var sampler = state.createClimateSampler(context);
		var temperature = reuse(sampler.temperature(), context);
		var humidity = reuse(sampler.humidity(), context);
		if (temperature == sampler.temperature() && humidity == sampler.humidity()) return sampler;
		return new Climate.Sampler(temperature, humidity, sampler.continentalness(),
			sampler.erosion(), sampler.depth(), sampler.weirdness());
	}

	static DensitySampler.Bound reuse(DensitySampler.Bound bound, SamplerContext context) {
		if (bound.context() != context || !(bound.sampler() instanceof SliceFunction.YSampler plane)
				|| !(plane.input() instanceof NoiseFunction.ShiftedXzSampler shifted)) return bound;
		// NoiseStack.Builder selects this private implementation only for exact
		// PerlinNoise layers. A general stack may contain arbitrary callbacks.
		var type = shifted.noise().getClass();
		if (type.getNestHost() != NoiseStack.class || !type.getName().equals(PERLIN)) return bound;
		var decorated = new NoiseFunction.ShiftedXzSampler(shifted.shiftX(), shifted.shiftZ(),
			new SearchNoise(shifted.noise()), shifted.xzScale(), shifted.yScale());
		return new SliceFunction.YSampler(decorated, plane.y()).bind(context);
	}

	@Override
	public float get(double x, double y, double z) {
		// Both shift samplers have already run, including their context cache updates.
		// Compare the actual noise inputs, not the column before shifting or scaling.
		long bx = Double.doubleToRawLongBits(x);
		long by = Double.doubleToRawLongBits(y);
		long bz = Double.doubleToRawLongBits(z);
		if (bx == lastX && by == lastY && bz == lastZ && !Float.isNaN(value)) return value;
		float result = input.get(x, y, z);
		lastX = bx;
		lastY = by;
		lastZ = bz;
		value = result;
		return result;
	}

	@Override
	public float get(double x, double z) {
		return input.get(x, z);
	}

	@Override
	public Interval range() {
		return input.range();
	}

	@Override
	public void addToVolume(DensityBuffer buffer, DensityVolume volume, double xzScale, double yScale, float amplitude) {
		input.addToVolume(buffer, volume, xzScale, yScale, amplitude);
	}
}
