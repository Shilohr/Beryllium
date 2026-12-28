package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.structures.OceanMonumentPieces.MonumentBuilding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MonumentBuilding.class, priority = OptionalSite.FAST_PATH)
public abstract class MonumentWaterMixin {
	// The initial fill and the four sides of every perimeter ring are repeated
	// for each chunk. Transform the writable bounds back to piece coordinates.
	@WrapOperation(method = "postProcess", require = 0, expect = 0, allow = 5,
		at = @At(value = OptionalSite.AT, args = "count=5",
			target = "Lnet/minecraft/world/level/levelgen/structure/structures/OceanMonumentPieces$MonumentBuilding;generateWaterBox(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/levelgen/structure/BoundingBox;IIIIII)V"))
	private void beryllium$clipWater(MonumentBuilding piece, WorldGenLevel level, BoundingBox chunk,
			int x0, int y0, int z0, int x1, int y1, int z1, Operation<Void> fill) {
		Direction facing = piece.getOrientation();
		if (piece.getClass() == MonumentBuilding.class && facing != null && facing.getAxis().isHorizontal()) {
			BoundingBox box = piece.getBoundingBox();
			boolean swap = facing.getAxis() == Direction.Axis.X;
			int base = swap ? box.minZ() : box.minX();
			x0 = Math.max(x0, beryllium$delta(swap ? chunk.minZ() : chunk.minX(), base));
			x1 = Math.min(x1, beryllium$delta(swap ? chunk.maxZ() : chunk.maxX(), base));
			y0 = Math.max(y0, beryllium$delta(chunk.minY(), box.minY()));
			y1 = Math.min(y1, beryllium$delta(chunk.maxY(), box.minY()));
			int low = swap ? chunk.minX() : chunk.minZ();
			int high = swap ? chunk.maxX() : chunk.maxZ();
			if (facing == Direction.NORTH || facing == Direction.WEST) {
				int end = swap ? box.maxX() : box.maxZ();
				z0 = Math.max(z0, beryllium$delta(end, high));
				z1 = Math.min(z1, beryllium$delta(end, low));
			} else {
				int start = swap ? box.minX() : box.minZ();
				z0 = Math.max(z0, beryllium$delta(low, start));
				z1 = Math.min(z1, beryllium$delta(high, start));
			}
			if (x0 > x1 || y0 > y1 || z0 > z1) return;
		}
		fill.call(piece, level, chunk, x0, y0, z0, x1, y1, z1);
	}

	// A caller can supply an unbounded box instead of a single chunk.
	@Unique
	private static int beryllium$delta(int a, int b) {
		return Math.clamp((long) a - b, Integer.MIN_VALUE, Integer.MAX_VALUE);
	}
}
