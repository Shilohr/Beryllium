package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import net.minecraft.world.level.biome.BiomeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BiomeManager.class, priority = OptionalSite.FAST_PATH)
public abstract class BiomeFiddleMixin {
	// The low ten bits are the nonnegative residue even when the shifted seed is negative.
	@WrapOperation(method = "getFiddle", require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, target = "Ljava/lang/Math;floorMod(JI)I"))
	private static int beryllium$residue(long bits, int divisor, Operation<Integer> original) {
		return divisor == 1024 ? (int) bits & 1023 : original.call(bits, divisor);
	}
}
