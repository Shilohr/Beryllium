package dev.beryllium.mixin;

import dev.beryllium.chunk.TrackingDifference;
import dev.beryllium.compat.OptionalSite;
import java.util.function.Consumer;
import net.minecraft.server.level.ChunkTrackingView;
import net.minecraft.server.level.ChunkTrackingView.Positioned;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ChunkTrackingView.class, priority = OptionalSite.FAST_PATH)
public interface TrackingDifferenceMixin {
	// The first bound is read only after equality, both type checks and squareIntersects.
	@Inject(method = "difference", cancellable = true, require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/server/level/ChunkTrackingView$Positioned;minX()I", args = {"count=2", "pick=0"}))
	private static void beryllium$visitChanges(ChunkTrackingView from, ChunkTrackingView to,
			Consumer<ChunkPos> added, Consumer<ChunkPos> removed, CallbackInfo ci) {
		if (from instanceof Positioned previous && to instanceof Positioned next
				&& TrackingDifference.tryIntersecting(previous, next, added, removed)) ci.cancel();
	}
}
