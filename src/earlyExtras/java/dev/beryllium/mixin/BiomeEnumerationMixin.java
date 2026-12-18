package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.chunk.BiomeEnumeration;
import dev.beryllium.compat.OptionalSite;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = PalettedContainer.class, priority = OptionalSite.FAST_PATH)
public abstract class BiomeEnumerationMixin<T> {
	// MixinExtras 0.3 predates @Cancellable. Leave getAll's local index set
	// empty when the same palette has already been visited in native order.
	@WrapOperation(method = "getAll", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/util/BitStorage;getAll(Ljava/util/function/IntConsumer;)V"))
	private void beryllium$visitBiomes(BitStorage storage, IntConsumer collect, Operation<Void> original,
			Consumer<T> visitor, @Local Palette<T> palette) {
		if (!BiomeEnumeration.tryVisit(storage, palette, visitor)) original.call(storage, collect);
	}
}
