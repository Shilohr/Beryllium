package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.ClimateKeys;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(Climate.ParameterList.class)
public abstract class ClimateParameterListMixin {
	@Unique private static final String DEFAULT = "findValueIndex(Lnet/minecraft/world/level/biome/Climate$TargetPoint;)Ljava/lang/Object;";
	@Unique private static final String INDEX = "Lnet/minecraft/world/level/biome/Climate$ParameterList;findValueIndex("
		+ "Lnet/minecraft/world/level/biome/Climate$TargetPoint;Lnet/minecraft/world/level/biome/Climate$DistanceMetric;)Ljava/lang/Object;";

	// Forward the actual point and metric. Another wrapper can observe, replace
	// or consume either without having to know about our scratch array.
	@WrapOperation(method = DEFAULT, require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT, target = INDEX))
	private Object beryllium$defaultSearch(Climate.ParameterList<?> list, Climate.TargetPoint point,
			@Coerce Object metric, Operation<Object> original) {
		return ClimateKeys.search(list, point, metric, original);
	}
}
