package dev.beryllium.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.ClimateOrder;
import java.util.Comparator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(targets = "net.minecraft.world.level.biome.Climate$RTree", priority = OptionalSite.FAST_PATH)
public abstract class ClimateOrderMixin {
	// Replace only the comparator. The sort must preserve the input order of ties.
	@ModifyArg(method = "sort(Ljava/util/List;IIZ)V", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"))
	private static Comparator<ClimateNodeAccessor> beryllium$climateOrder(Comparator<ClimateNodeAccessor> original,
			@Local(argsOnly = true, ordinal = 0) int dimensions, @Local(argsOnly = true, ordinal = 1) int firstAxis,
			@Local(argsOnly = true) boolean absolute) {
		if (dimensions != ClimateOrder.AXES || firstAxis < 0 || firstAxis >= dimensions) return original;
		return (a, b) -> ClimateOrder.compare(a.beryllium$parameterSpace(), b.beryllium$parameterSpace(), firstAxis, absolute);
	}
}
