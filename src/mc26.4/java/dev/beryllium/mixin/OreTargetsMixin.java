package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.FeatureCursor;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = OreFeature.class, priority = OptionalSite.FAST_PATH)
public abstract class OreTargetsMixin {
	// Only the JDK's immutable lists. Custom replacement lists retain their own iterator.
	@WrapOperation(method = "doPlace", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
	private Iterator<?> beryllium$targets(List<?> targets, Operation<Iterator<?>> original,
			@Share("targets") LocalRef<FeatureCursor> shared) {
		var cursor = shared.get();
		if (cursor == null || !cursor.matches(targets)) {
			if (!FeatureCursor.immutable(targets)) return original.call(targets);
			cursor = new FeatureCursor(targets);
			shared.set(cursor);
		}
		return cursor.rewind();
	}
}
