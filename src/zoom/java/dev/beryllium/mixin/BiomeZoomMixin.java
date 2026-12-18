package dev.beryllium.mixin;

import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.BiomeZoom;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.FuzzyOffsetBiomeZoomer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FuzzyOffsetBiomeZoomer.class, priority = OptionalSite.FAST_PATH)
public abstract class BiomeZoomMixin {
	@Inject(method = "getBiome", at = @At(value = OptionalSite.AT, args = "kind=HEAD"),
		cancellable = true, require = 0, expect = 0, allow = 1)
	private void beryllium$zoom(long seed, int x, int y, int z, BiomeManager.NoiseBiomeSource source,
			CallbackInfoReturnable<Biome> result) {
		result.setReturnValue(BiomeZoom.lookup(seed, x, y, z, source));
	}
}
