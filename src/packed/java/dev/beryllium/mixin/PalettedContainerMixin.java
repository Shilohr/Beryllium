package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import dev.beryllium.chunk.PackMethod;
import dev.beryllium.compat.OptionalSite;
import net.minecraft.util.BitStorage;
import net.minecraft.util.ZeroBitStorage;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainer.Strategy;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/** Keep the original lock, palette mapping, record factory and finally block. */
@Mixin(value = PalettedContainer.class, priority = OptionalSite.FAST_PATH)
public abstract class PalettedContainerMixin {
	@Unique private static final String UNPACK = "Lnet/minecraft/util/BitStorage;unpack([I)V";

	@ModifyExpressionValue(method = PackMethod.NAME, require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, args = "kind=FIELD", ordinal = 0,
		target = "Lnet/minecraft/world/level/chunk/PalettedContainer$Data;storage:Lnet/minecraft/util/BitStorage;"))
	private BitStorage beryllium$rememberStorage(BitStorage storage, @Share("uniform") LocalBooleanRef uniform) {
		uniform.set(storage.getClass() == ZeroBitStorage.class && storage.getSize() > 0);
		return storage;
	}

	// swapPalette only calls its mapper once for a run of identical indices.
	// A single zero produces the same palette and both standard strategies then
	// serialize zero bits: there is no subsequent read of the section length.
	// Only shorten the array if the corresponding unpack hook can see its consumer.
	@WrapOperation(method = PackMethod.NAME, require = 0, expect = 0, allow = 1,
		slice = @Slice(to = @At(value = OptionalSite.AT, target = UNPACK)), at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/level/chunk/PalettedContainer$Strategy;size()I"))
	private int beryllium$packedLength(Strategy strategy, Operation<Integer> original,
			@Share("uniform") LocalBooleanRef uniform) {
		if (uniform.get() && (strategy == Strategy.SECTION_STATES || strategy == Strategy.SECTION_BIOMES)) return 1;
		return original.call(strategy);
	}

	@WrapOperation(method = PackMethod.NAME, require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, target = UNPACK))
	private void beryllium$unpack(BitStorage storage, int[] indices, Operation<Void> original) {
		if (indices.length == 1 && storage.getClass() == ZeroBitStorage.class) return;
		original.call(storage, indices);
	}
}
