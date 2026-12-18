package dev.beryllium.mixin;

import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.SplineInputs;
import java.util.Arrays;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.world.level.levelgen.densityfunction.op.SplineFunction$BufferSplineInput")
public abstract class SplineBufferMixin implements SplineInputs.Volume {
	@Shadow @Final @Mutable private SamplerContext context;
	@Shadow @Final @Mutable private DensityVolume volume;
	@Shadow @Final private DensityBuffer[] buffers;
	@Shadow @Final @Mutable private DensityBuffer outputBuffer;
	@Shadow private boolean usedOutputBuffer;
	@Shadow private int index;

	@Override
	public int beryllium$capacity() {
		return buffers.length;
	}

	@Override
	public void beryllium$reset(SamplerContext context, DensityVolume volume, DensityBuffer output) {
		this.context = context;
		this.volume = volume;
		outputBuffer = output;
		usedOutputBuffer = false;
		index = 0;
	}

	@Override
	public void beryllium$clear() {
		context = null;
		volume = null;
		outputBuffer = null;
		Arrays.fill(buffers, null);
	}

	// The first coordinate borrows the caller's output. Only Minecraft's close knows
	// which other buffers it owns; never release or retain the caller's buffer.
	@Inject(method = "close", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT, args = "kind=RETURN"))
	private void beryllium$closed(CallbackInfo ci) {
		SplineInputs.closed(this);
	}
}
