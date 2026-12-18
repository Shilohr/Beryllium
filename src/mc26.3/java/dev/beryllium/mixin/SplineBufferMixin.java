package dev.beryllium.mixin;

import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.SplineInputs;
import java.util.Arrays;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.densityfunction.ScopedDensityBuffer;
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
	@Shadow @Final private ScopedDensityBuffer[] buffers;
	@Shadow private int index;

	@Override
	public int beryllium$capacity() {
		return buffers.length;
	}

	@Override
	public void beryllium$reset(SamplerContext context, DensityVolume volume, DensityBuffer output) {
		this.context = context;
		this.volume = volume;
		index = 0;
	}

	@Override
	public void beryllium$clear() {
		context = null;
		volume = null;
		Arrays.fill(buffers, null);
	}

	// Leave close order and exception suppression to Minecraft. A failed close
	// never reaches this return, so that input cannot be borrowed again.
	@Inject(method = "close", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT, args = "kind=RETURN"))
	private void beryllium$closed(CallbackInfo ci) {
		SplineInputs.closed(this);
	}
}
