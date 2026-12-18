package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.chunk.BiomeEnumeration;
import dev.beryllium.compat.OptionalSite;
import java.util.function.Consumer;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PalettedContainer.class, priority = OptionalSite.FAST_PATH)
public abstract class BiomeEnumerationMixin<T> {
	// Use the palette and storage already read by getAll. Other callers of BitStorage.getAll
	// (notably count) need the full sequence, and forEachInPalette includes unused slots.
	@ModifyExpressionValue(method = "getAll", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT, args = "kind=FIELD",
		target = "Lnet/minecraft/world/level/chunk/PalettedContainer$Data;storage:Lnet/minecraft/util/BitStorage;"))
	private BitStorage beryllium$visitBiomes(BitStorage storage, Consumer<T> visitor,
			@Local Palette<T> palette, @Cancellable CallbackInfo ci) {
		if (BiomeEnumeration.tryVisit(storage, palette, visitor)) ci.cancel();
		return storage;
	}
}
