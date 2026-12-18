package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.core.DensityScratch;
import dev.beryllium.worldgen.BiomeBuffers;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.NoiseBiomeResolver;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.PalettedContainerFactory;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChunkGenerator.class)
public abstract class BiomeFillMixin {
	// NoiseBiomeChunk synchronously consumes the resolver here. The later full-resolution
	// biome pass owns another resolver and must never see the six borrowed grids.
	@WrapMethod(method = "doCreateNoiseBiomes")
	private void beryllium$fill(Blender blender, RandomState state, ProtoChunk chunk, PalettedContainerFactory factory,
			Operation<Void> original, @Share("biomeBuffers") LocalRef<DensityScratch.Scope> shared) {
		BiomeBuffers.SCRATCH.run(scope -> {
			shared.set(scope);
			original.call(blender, state, chunk, factory);
		});
	}

	@WrapOperation(method = "doCreateNoiseBiomes", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/level/biome/BiomeSource;createResolverForChunk(Lnet/minecraft/world/level/biome/Climate$Sampler;IIIIII)Lnet/minecraft/world/level/biome/NoiseBiomeResolver;"))
	private NoiseBiomeResolver beryllium$createResolver(BiomeSource source, Climate.Sampler sampler,
			int x, int y, int z, int sizeX, int sizeY, int sizeZ, Operation<NoiseBiomeResolver> original,
			@Local(argsOnly = true) Blender blender, @Local(argsOnly = true) ProtoChunk chunk,
			@Share("biomeBuffers") LocalRef<DensityScratch.Scope> shared) {
		var scope = shared.get();
		if (BiomeBuffers.eligible((ChunkGenerator) (Object) this, blender, chunk, source, sampler, y, sizeX, sizeY, sizeZ)
				&& chunk.getNoiseBiomeChunk() == null && scope.tryAcquire()) {
			return BiomeBuffers.create(scope, () -> original.call(source, sampler, x, y, z, sizeX, sizeY, sizeZ));
		}
		return original.call(source, sampler, x, y, z, sizeX, sizeY, sizeZ);
	}
}
