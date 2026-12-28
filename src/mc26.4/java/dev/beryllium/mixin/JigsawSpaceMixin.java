package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.JigsawSpace;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer", priority = OptionalSite.FAST_PATH)
public abstract class JigsawSpaceMixin {
	// Scope the grid operation to the update after a piece has passed all fit checks.
	@WrapOperation(method = "tryPlacingChildren", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/phys/shapes/Shapes;joinUnoptimized(Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/world/phys/shapes/BooleanOp;)Lnet/minecraft/world/phys/shapes/VoxelShape;"))
	private VoxelShape beryllium$subtract(VoxelShape free, VoxelShape piece, BooleanOp op, Operation<VoxelShape> join) {
		return ScopedValue.where(JigsawSpace.PLACING, true).call(() -> join.call(free, piece, op));
	}
}
