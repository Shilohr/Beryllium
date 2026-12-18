package dev.beryllium.mixin;

import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.ClimateBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.biome.Climate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.level.biome.Climate$RTree", priority = OptionalSite.FAST_PATH)
public abstract class ClimateBoundsMixin {
	@Inject(method = "buildParameterSpace(Ljava/util/List;)Ljava/util/List;", at = @At(value = OptionalSite.AT, args = "kind=HEAD"),
		cancellable = true, require = 0, expect = 0, allow = 1)
	private static void beryllium$climateBounds(List<ClimateNodeAccessor> nodes,
			CallbackInfoReturnable<List<Climate.Parameter>> result) {
		// Preserve the native empty-list exception, singleton range identities and custom list traversal.
		if (nodes.getClass() != ArrayList.class || nodes.size() < 2) return;
		var bounds = new ClimateBounds(nodes.get(0).beryllium$parameterSpace());
		for (int i = 1; i < nodes.size(); i++) {
			bounds.include(nodes.get(i).beryllium$parameterSpace());
		}
		result.setReturnValue(bounds.finish());
	}
}
