package dev.beryllium.mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReentrantBlockableEventLoop.class)
public abstract class ShutdownTaskMixin<R extends Runnable> extends BlockableEventLoop<R> {
	protected ShutdownTaskMixin(String name, boolean propagatesCrashes) {
		super(name, propagatesCrashes);
	}

	@Inject(method = "doRunTask(Ljava/lang/Runnable;)V", at = @At("HEAD"), cancellable = true)
	private void beryllium$runClosingWorkerTask(R task, CallbackInfo ci) {
		if ((Object) this instanceof MinecraftServer server && server.isStopped() && !server.isSameThread()) {
			// Shutdown submissions run inline on workers. Use the normal task runner
			// without racing the server thread's nesting counter and stranding its drain loop.
			super.doRunTask(task);
			ci.cancel();
		}
	}
}
