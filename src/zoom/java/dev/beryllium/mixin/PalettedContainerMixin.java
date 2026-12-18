package dev.beryllium.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.chunk.UniformSection;
import dev.beryllium.compat.OptionalSite;
import java.util.Arrays;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.util.BitStorage;
import net.minecraft.world.level.chunk.HashMapPalette;
import net.minecraft.world.level.chunk.LinearPalette;
import net.minecraft.world.level.chunk.Palette;
import net.minecraft.world.level.chunk.PalettedContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PalettedContainer.class, priority = OptionalSite.FAST_PATH)
public abstract class PalettedContainerMixin<T> {
	@Shadow protected BitStorage storage;
	@Shadow private Palette<T> palette;
	@Shadow private int bits;
	@Shadow public abstract void release();

	// The native writer has acquired the section and inserted the default value at
	// slot 0. Reuse that writer's palette and its exact NBT encoding callback.
	@Inject(method = "write(Lnet/minecraft/nbt/CompoundTag;Ljava/lang/String;Ljava/lang/String;)V",
		at = @At(value = OptionalSite.AT, args = "kind=INVOKE_ASSIGN", ordinal = 0,
			target = "Lnet/minecraft/world/level/chunk/HashMapPalette;idFor(Ljava/lang/Object;)I"),
		cancellable = true, require = 0, expect = 0, allow = 1)
	private void beryllium$uniform(CompoundTag tag, String names, String data, CallbackInfo ci,
			@Local HashMapPalette<T> output) {
		if (((Object) this).getClass() != PalettedContainer.class || bits != 4 || palette.getClass() != LinearPalette.class) return;
		int index = UniformSection.index(storage);
		if (index < 0) return;
		T value = palette.valueFor(index);
		if (value == null) return;
		int slot = output.idFor(value);
		ListTag entries = new ListTag();
		output.write(entries);
		tag.put(names, entries);
		long[] words = new long[256];
		if (slot == 1) Arrays.fill(words, 0x1111111111111111L);
		tag.putLongArray(data, words);
		// Cancellation returns before the normal unlock. Exceptions remain on
		// the game's existing handler path.
		release();
		ci.cancel();
	}
}
