package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.BiomeCorners;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.CachedChunkBiomeResolver;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = CachedChunkBiomeResolver.class, priority = OptionalSite.FAST_PATH)
public abstract class BiomeCornersMixin {
	@Shadow @Final private int minQuartX, minQuartY, minQuartZ, ySize;
	@Shadow @Final private double[] fiddle;
	@Shadow @Final private Holder<Biome>[] noiseBiomes;

	@WrapOperation(method = "fillWithQuery", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/level/biome/CachedChunkBiomeResolver;getBiome(III)Lnet/minecraft/core/Holder;"))
	private Holder<Biome> beryllium$nearest(CachedChunkBiomeResolver resolver, int x, int y, int z,
			Operation<Holder<Biome>> original) {
		if (resolver != (Object) this || resolver.getClass() != CachedChunkBiomeResolver.class) {
			return original.call(resolver, x, y, z);
		}
		int ax = x - 2, ay = y - 2, az = z - 2;
		int dx = (ax >> 2) - minQuartX, dy = (ay >> 2) - minQuartY, dz = (az >> 2) - minQuartZ;
		if (dx < 0 || dx >= 5 || dz < 0 || dz >= 5 || dy < 0 || dy >= ySize - 1) {
			return original.call(resolver, x, y, z);
		}
		int base = (dx * 6 + dz) * ySize + dy;
		return noiseBiomes[BiomeCorners.nearest(fiddle, ySize, base, (ax & 3) * 0.25, (ay & 3) * 0.25, (az & 3) * 0.25)];
	}
}
