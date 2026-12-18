package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.BiomeBuffers;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MultiNoiseBiomeSource.class, priority = OptionalSite.FAST_PATH)
public abstract class BiomeBufferMixin {
	@WrapOperation(method = "createResolverForChunk", require = 0, expect = 0, allow = 6,
		at = @At(value = OptionalSite.AT, args = "count=6",
		target = "Lnet/minecraft/world/level/levelgen/densityfunction/DensityBuffer;createUnpooled(I)Lnet/minecraft/world/level/levelgen/densityfunction/DensityBuffer;"))
	private DensityBuffer beryllium$biomeBuffer(int size, Operation<DensityBuffer> original) {
		var buffer = BiomeBuffers.next(size);
		return buffer != null ? buffer : original.call(size);
	}
}
