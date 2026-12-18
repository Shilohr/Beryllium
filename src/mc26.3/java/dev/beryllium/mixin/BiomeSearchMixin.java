package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.SearchNoise;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BiomeSource.class, priority = OptionalSite.FAST_PATH)
public abstract class BiomeSearchMixin {
	// Only this loop owns a private resolver and visits multiple heights per column.
	// Leave horizontal searches and resolvers handed out to callers alone.
	@WrapOperation(method = "findClosestBiome3d", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/level/biome/BiomeSource;createCachingResolver(Lnet/minecraft/world/level/levelgen/RandomState;)Lnet/minecraft/world/level/biome/BiomeResolver;"))
	private BiomeResolver beryllium$searchResolver(BiomeSource source, RandomState state, Operation<BiomeResolver> original) {
		if (source.getClass() != MultiNoiseBiomeSource.class) return original.call(source, state);
		return source.createResolver(SearchNoise.createSampler(state));
	}
}
