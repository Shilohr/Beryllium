package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.beryllium.chunk.PalettePacking;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.compat.StorageSite;
import net.minecraft.util.BitStorage;
import net.minecraft.util.SimpleBitStorage;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PaletteResize;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.Strategy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/** Keep one reencoding hook for both uniform and mixed sections. */
@Mixin(value = PalettedContainer.class, priority = OptionalSite.FAST_PATH)
public abstract class PalettedContainerMixin<T> {
	@Unique
	private static final int[] beryllium$noPackedIndices = new int[0];

	// A missing or ambiguous consumer collapses the slice to its start. Never
	// hand compact indices to an unknown replacement for the storage constructor.
	@WrapOperation(method = "pack", require = 0, expect = 0, allow = 1,
		slice = @Slice(to = @At(value = StorageSite.AT, target = StorageSite.CONSTRUCTOR)),
		at = @At(value = OptionalSite.AT, target = "Lnet/minecraft/world/level/chunk/PalettedContainer;reencodeContents(Lnet/minecraft/util/BitStorage;Lnet/minecraft/world/level/chunk/Palette;Lnet/minecraft/world/level/chunk/Palette;)[I")
	)
	private int[] beryllium$packUniform(
		BitStorage storage, Palette<T> source, Palette<T> target, Operation<int[]> original, Strategy<T> strategy,
		@Share(value = "translated", namespace = "beryllium") LocalRef<SimpleBitStorage> translated
	) {
		if (storage.getClass() == ZeroBitStorage.class && storage.getSize() > 0
			&& ((StrategyAccessor) strategy).beryllium$configurationForPaletteSize(1).bitsInStorage() == 0) {
			// pack owns the container lock and supplies a fresh palette. Every source index is zero.
			target.idFor(source.valueFor(0), PaletteResize.noResizeExpected());
			return beryllium$noPackedIndices;
		}
		if (this instanceof PalettePacking.Enabled && PalettePacking.supports(storage, source, target, strategy)) {
			translated.set((SimpleBitStorage) storage);
			return PalettePacking.translate((SimpleBitStorage) storage, source, target);
		}
		return original.call(storage, source, target);
	}
}
