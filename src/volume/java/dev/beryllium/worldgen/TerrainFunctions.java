package dev.beryllium.worldgen;

import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.util.CubicSpline;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunctions;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.generator.ConstantFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.GradientFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.NoiseFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.ShiftNoiseFunction;
import net.minecraft.world.level.levelgen.densityfunction.generator.SimpleDensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.BinaryFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.BlendDensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.CacheFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.ClampFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.FindTopSurfaceFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.IntervalSelectFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.LerpFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.PowFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.RangeChoiceFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.RoundFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.SliceFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction;
import net.minecraft.world.level.levelgen.densityfunction.op.UnaryFunction;
import net.minecraft.world.level.levelgen.synth.BlendedNoise;

/** Inspect the inputs of getBaseColumn without compiling or sampling any of them. */
final class TerrainFunctions implements DfRewriteRule {
	private static final Set<Class<?>> STANDARD = Set.of(
		BlendedNoise.class, SimpleDensityFunction.class, ConstantFunction.class, GradientFunction.class,
		BinaryFunction.class, BlendDensityFunction.class, CacheFunction.class, ClampFunction.class,
		FindTopSurfaceFunction.class, TerrainEngine.UPSCALE, IntervalSelectFunction.class,
		LerpFunction.class, PowFunction.class, RangeChoiceFunction.class, RoundFunction.class,
		SliceFunction.class, UnaryFunction.class
	);
	private final IdentityHashMap<Object, Boolean> seen = new IdentityHashMap<>();
	private boolean supported = true;
	private int depth;

	static boolean builtIn(NoiseGeneratorSettings settings) {
		if (!TerrainEngine.supportsSolid(settings)
				|| settings.defaultFluid() != Blocks.WATER.defaultBlockState()) return false;
		var check = new TerrainFunctions();
		check.rewrite(settings.noiseRouter().finalDensity());
		settings.aquifers().ifPresent(config -> {
			check.rewrite(config.barrierNoise());
			check.rewrite(config.fluidLevelFloodednessNoise());
			check.rewrite(config.fluidLevelSpreadNoise());
			check.rewrite(config.lavaNoise());
			check.rewrite(config.exclusion());
			check.rewrite(config.surfaceLevel());
		});
		return check.supported;
	}

	// A known settings key can still refer to modded inputs. Don't even invoke
	// rewriteChildren, mapCoordinates or value on an unknown implementation.
	private static boolean standard(Holder<?> holder) {
		return holder.getClass() == Holder.Reference.class || holder.getClass() == Holder.Direct.class;
	}

	private boolean enter(Object node) {
		if (!supported || seen.put(node, true) != null) return false;
		if (depth >= 128 || seen.size() > 4096) supported = false;
		return supported;
	}

	@Override
	public DensityFunction rewrite(DensityFunction function) {
		if (!enter(function)) return function;
		depth++;
		if (function instanceof SplineFunction spline) {
			visit(spline.spline());
		} else if (function instanceof DensityFunctions.HolderHolder ref) {
			if (standard(ref.function())) rewrite(ref.function().value());
			else supported = false;
		} else if (STANDARD.contains(function.getClass())
				|| function instanceof NoiseFunction noise && standard(noise.noise())
				|| (function instanceof ShiftNoiseFunction.ShiftA || function instanceof ShiftNoiseFunction.ShiftB
					|| function instanceof ShiftNoiseFunction.Shift) && standard(((ShiftNoiseFunction) function).offsetNoise())) {
			function.rewriteChildren(this);
		} else supported = false;
		depth--;
		return function;
	}

	private void visit(CubicSpline<?> spline) {
		if (spline instanceof CubicSpline.Constant<?> || !enter(spline)) return;
		if (spline instanceof CubicSpline.Multipoint<?> points
				&& points.coordinate() instanceof SplineFunction.Coordinate coordinate) {
			depth++;
			rewrite(coordinate.function());
			for (var child : points.values()) visit(child);
			depth--;
		} else supported = false;
	}
}
