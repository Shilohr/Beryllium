package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import dev.beryllium.compat.AquiferSite;
import dev.beryllium.worldgen.AquiferRanking;
import net.minecraft.world.level.levelgen.Aquifer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Aquifer.NoiseBasedAquifer.class)
public abstract class AquiferRankingMixin {
	@Shadow @Final private long[] aquiferLocationCache;
	@Shadow @Final private int gridSizeX, gridSizeZ;
	@Shadow protected abstract int getIndex(int gridX, int gridY, int gridZ);

	// Capture the actual grid calculations. In 1.18 and 1.18.1 a dead local
	// from the lava branch makes ordinal capture of the grid coordinates unsafe.
	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 1,
		at = @At(value = AquiferSite.AT, target = AquiferSite.FLOOR_DIV, args = {"count=3", "part=gridX"}))
	private int beryllium$gridX(int ax, @Share("distances") LocalLongRef distances) {
		distances.set(ax);
		return ax;
	}

	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 1,
		at = @At(value = AquiferSite.AT, target = AquiferSite.FLOOR_DIV, args = {"count=3", "part=gridY"}))
	private int beryllium$gridY(int ay, @Share("centers") LocalLongRef centers) {
		centers.set(ay);
		return ay;
	}

	// Reuse the two grid locals as independent cursors: the distance pass
	// consumes three keys through 1.21.1 and four afterwards.
	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 1,
		at = @At(value = AquiferSite.AT, target = AquiferSite.FLOOR_DIV, args = "count=3"))
	private int beryllium$rank(int az, @Local(ordinal = 0) int x, @Local(ordinal = 1) int y,
			@Local(ordinal = 2) int z, @Share("base") LocalIntRef base,
			@Share("distances") LocalLongRef distances, @Share("centers") LocalLongRef centers) {
		int index = getIndex((int) distances.get(), (int) centers.get() - 1, az);
		base.set(index);
		long ranks = AquiferRanking.nearest(aquiferLocationCache, index,
			gridSizeX, gridSizeX * gridSizeZ, x, y, z);
		distances.set(ranks);
		centers.set(ranks);
		return az;
	}

	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 4,
		at = @At(value = AquiferSite.AT, target = AquiferSite.FLOOR_DIV, args = {"count=3", "part=distances"}))
	private int beryllium$distance(int original, @Share("distances") LocalLongRef distances) {
		long next = distances.get();
		if (next == AquiferRanking.FALLBACK) return original;
		distances.set(next >>> 16);
		return AquiferRanking.distance(next);
	}

	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 4,
		at = @At(value = AquiferSite.AT, target = AquiferSite.FLOOR_DIV, args = {"count=3", "part=centers"}))
	private long beryllium$position(long original, @Share("base") LocalIntRef base, @Share("centers") LocalLongRef centers) {
		long next = centers.get();
		if (next == AquiferRanking.FALLBACK) return original;
		centers.set(next >>> 16);
		return aquiferLocationCache[AquiferRanking.index(next, base.get(), gridSizeX, gridSizeX * gridSizeZ)];
	}

	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 1,
		at = @At(value = AquiferSite.AT, target = AquiferSite.FLOOR_DIV, args = {"count=3", "part=loop"}))
	private int beryllium$firstX(int start, @Share("centers") LocalLongRef centers) {
		return centers.get() == AquiferRanking.FALLBACK ? start : 2;
	}
}
