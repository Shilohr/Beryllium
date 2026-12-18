package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.beryllium.chunk.PalettePacking;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.compat.StorageSite;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PalettedContainer.class, priority = OptionalSite.FAST_PATH)
public abstract class MixedPaletteMixin implements PalettePacking.Enabled {
	// Only the matching reencoding hook can supply the source for this call.
	@WrapOperation(method = "pack", require = 0, expect = 0, allow = 1,
		at = @At(value = StorageSite.AT, target = StorageSite.CONSTRUCTOR))
	private SimpleBitStorage beryllium$packTranslated(int bits, int size, int[] indices,
			Operation<SimpleBitStorage> original,
			@Share(value = "translated", namespace = "beryllium") LocalRef<SimpleBitStorage> translated) {
		var storage = translated.get();
		if (storage != null && size == storage.getSize() && indices.length == 1 << storage.getBits()) {
			return PalettePacking.pack(storage, indices, bits);
		}
		return original.call(bits, size, indices);
	}
}
