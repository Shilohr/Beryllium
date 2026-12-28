package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.FeatureCursor;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.world.level.levelgen.feature.GeodeFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = GeodeFeature.class, priority = OptionalSite.FAST_PATH)
public abstract class GeodePointsMixin {
	// Only the shell points are visited for every block in the volume. This
	// private list is complete before the scan and never changes during it.
	@WrapOperation(method = "place", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		args = {"count=3", "pick=0"}, target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
	private Iterator<?> beryllium$points(List<?> points, Operation<Iterator<?>> original,
			@Share("shell") LocalRef<FeatureCursor> shared) {
		var cursor = shared.get();
		if (cursor == null || !cursor.matches(points)) {
			if (points.getClass() != ArrayList.class) return original.call(points);
			cursor = new FeatureCursor(points);
			shared.set(cursor);
		}
		return cursor.rewind();
	}
}
