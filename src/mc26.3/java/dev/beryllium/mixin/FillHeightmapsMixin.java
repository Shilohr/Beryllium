package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.beryllium.chunk.FillHeightmaps;
import dev.beryllium.compat.OptionalSite;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NoiseBasedChunkGenerator.class, priority = OptionalSite.FAST_PATH)
public abstract class FillHeightmapsMixin {
	// Check freshness before either getOrCreateHeightmapUnprimed call.
	@Inject(method = "doFill", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT, args = "kind=HEAD"))
	private void beryllium$startHeightmaps(NoiseChunk noise, ChunkAccess chunk, CallbackInfo ci,
			@Share("heightmaps") LocalRef<FillHeightmaps> shared) {
		shared.set(FillHeightmaps.start(noise, chunk, ((ChunkHeightAccessor) chunk).beryllium$heightSource()));
	}

	// Track the maps themselves, not the order of the calls or the slots of the generator's locals.
	@WrapOperation(method = "doFill", require = 0, expect = 0, allow = 2, at = @At(value = OptionalSite.AT, args = "count=2",
		target = "Lnet/minecraft/world/level/levelgen/Heightmap;update(IIILnet/minecraft/world/level/block/state/BlockState;)Z"))
	private boolean beryllium$updateHeightmap(Heightmap map, int x, int y, int z, BlockState state,
			Operation<Boolean> original, @Share("heightmaps") LocalRef<FillHeightmaps> shared) {
		var fill = shared.get();
		return fill == null ? original.call(map, x, y, z, state) : fill.update(map, x, y, z, state, original);
	}
}
