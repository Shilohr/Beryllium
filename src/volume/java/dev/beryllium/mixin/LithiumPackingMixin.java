package dev.beryllium.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.chunk.LithiumPacking;
import dev.beryllium.compat.LithiumSite;
import net.minecraft.util.BitStorage;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainerRO.PackedData;
import net.minecraft.world.level.chunk.Strategy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PalettedContainer.class)
public abstract class LithiumPackingMixin<T> {
	@Shadow public abstract void release();

	// Only Lithium's mixed branch allocates this palette. If the user disables
	// its serializer there is no injection site and Minecraft owns the whole call.
	@Inject(method = "pack", cancellable = true, require = 0, expect = 0, allow = 1, at = @At(value = LithiumSite.AT, args = "kind=NEW",
		target = "net/caffeinemc/mods/lithium/common/world/chunk/LithiumHashPalette", remap = false))
	private void beryllium$packLocal(Strategy<T> strategy, CallbackInfoReturnable<PackedData<T>> ci,
			@Local Palette<T> palette, @Local BitStorage storage) {
		if (!LithiumPacking.supports(storage, palette, strategy)) return;
		// Lithium has already acquired the container. A cancelled call skips its release.
		try {
			ci.setReturnValue(LithiumPacking.pack((SimpleBitStorage) storage, palette, (StrategyAccessor) strategy));
		} finally {
			release();
		}
	}
}
