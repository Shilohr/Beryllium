package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.chunk.SkyLightColumn;
import dev.beryllium.compat.OptionalSite;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ChunkSkyLightSources.class, priority = OptionalSite.FAST_PATH)
public abstract class ClientSkyLightMixin {
	@Shadow @Final private int minY;

	@Shadow
	private static boolean isEdgeOccluded(BlockState upper, BlockState lower) {
		throw new AssertionError();
	}

	// Keep fillFrom's empty-chunk shortcut, clamp and packed writes. The integrated
	// server shares this class with the client, but must use Minecraft's scan.
	@WrapOperation(method = "fillFrom", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/level/lighting/ChunkSkyLightSources;findLowestSourceY(Lnet/minecraft/world/level/chunk/ChunkAccess;III)I"))
	private int beryllium$clientColumn(ChunkSkyLightSources self, ChunkAccess chunk, int top, int x, int z,
			Operation<Integer> original) {
		if (self != (Object) this || self.getClass() != ChunkSkyLightSources.class || chunk.getClass() != LevelChunk.class
				|| ((LevelChunk) chunk).getLevel().getClass() != ClientLevel.class) {
			return original.call(self, chunk, top, x, z);
		}
		return SkyLightColumn.scan(chunk, top, x, z, minY, ClientSkyLightMixin::isEdgeOccluded);
	}
}
