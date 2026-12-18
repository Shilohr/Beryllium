package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalLongRef;
import dev.beryllium.compat.AquiferSite;
import dev.beryllium.worldgen.AquiferRanking;
import net.minecraft.world.level.levelgen.Aquifer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Aquifer.NoiseBasedAquifer.class)
public abstract class AquiferRankingMixin {
	@Shadow @Final private long[] aquiferLocationCache;
	@Shadow @Final private int gridSizeX, gridSizeZ;
	@Shadow protected abstract int getIndex(int gridX, int gridY, int gridZ);

	// This is the last anchor calculation, after the early fluid and density exits.
	// The first three ints are cached context coordinates through 26.2 and arguments
	// afterwards. Never sample the context again: its getters may be stateful.
	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 1,
		at = @At(value = AquiferSite.AT, target = AquiferSite.GRID_Z))
	private int beryllium$rank(int az, @Local(ordinal = 0) int x, @Local(ordinal = 1) int y,
			@Local(ordinal = 2) int z, @Local(ordinal = 3) int ax,
			@Local(ordinal = 4) int ay, @Share("ranks") LocalLongRef ranks) {
		ranks.set(beryllium$nearest(x, y, z, ax, ay, az));
		return az;
	}

	@Unique
	private long beryllium$nearest(int x, int y, int z, int ax, int ay, int az) {
		return AquiferRanking.nearest(aquiferLocationCache, getIndex(ax, ay - 1, az), gridSizeX, gridSizeX * gridSizeZ, x, y, z);
	}

	// Vanilla initializes four distances in order, then four indices. Four rotations
	// restore the first key for the second pass. FALLBACK survives any rotation.
	@Unique
	private static long beryllium$take(LocalLongRef ranks) {
		long next = ranks.get();
		ranks.set(Long.rotateRight(next, 16));
		return next;
	}

	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 4,
		at = @At(value = AquiferSite.AT, target = AquiferSite.GRID_Z, args = "part=distances"))
	private int beryllium$distance(int original, @Share("ranks") LocalLongRef ranks) {
		long next = beryllium$take(ranks);
		return next == AquiferRanking.FALLBACK ? original : AquiferRanking.distance(next);
	}

	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 4,
		at = @At(value = AquiferSite.AT, target = AquiferSite.GRID_Z, args = "part=centers"))
	private int beryllium$index(int original, @Local(ordinal = 3) int ax, @Local(ordinal = 4) int ay,
			@Local(ordinal = 5) int az, @Share("ranks") LocalLongRef ranks) {
		long next = beryllium$take(ranks);
		return next == AquiferRanking.FALLBACK ? original : beryllium$decode(next, ax, ay, az);
	}

	@Unique
	private int beryllium$decode(long next, int ax, int ay, int az) {
		return AquiferRanking.index(next, getIndex(ax, ay - 1, az), gridSizeX, gridSizeX * gridSizeZ);
	}

	// The fifth zero initializes the outer X loop (0..1). Skip only that search;
	// Minecraft still performs every pressure, fluid and update decision.
	@ModifyExpressionValue(method = "computeSubstance", require = 0, expect = 0, allow = 1,
		at = @At(value = AquiferSite.AT, target = AquiferSite.GRID_Z, args = "part=loop"))
	private int beryllium$firstX(int start, @Share("ranks") LocalLongRef ranks) {
		return ranks.get() == AquiferRanking.FALLBACK ? start : 2;
	}
}
