package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.server.level.GenerationChunkHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GenerationChunkHolder.class, priority = OptionalSite.FAST_PATH)
public abstract class GenerationClaimMixin {
	@WrapOperation(method = "acquireStatusBump", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Ljava/util/concurrent/atomic/AtomicReference;compareAndExchange(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
	private Object beryllium$claimStatus(AtomicReference<Object> started, Object expected, Object target,
			Operation<Object> exchange) {
		// A mismatch needs only the volatile witness of a failed exchange. Only
		// the original atomic operation can grant a claim, even after a match.
		Object observed = started.get();
		return observed == expected ? exchange.call(started, expected, target) : observed;
	}
}
