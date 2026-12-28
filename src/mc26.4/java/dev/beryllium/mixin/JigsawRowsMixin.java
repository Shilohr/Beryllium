package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.JigsawSpace;
import java.util.BitSet;
import net.minecraft.world.phys.shapes.BitSetDiscreteVoxelShape;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.DiscreteVoxelShape;
import net.minecraft.world.phys.shapes.IndexMerger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = BitSetDiscreteVoxelShape.class, priority = OptionalSite.FAST_PATH)
public abstract class JigsawRowsMixin {
	@Shadow @Final private BitSet storage;

	// Keep the game's coordinate merging, fresh output grid and final bounds calculation.
	@WrapOperation(method = "join", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/phys/shapes/IndexMerger;forMergedIndexes(Lnet/minecraft/world/phys/shapes/IndexMerger$IndexConsumer;)Z"))
	private static boolean beryllium$rows(IndexMerger x, IndexMerger.IndexConsumer cells, Operation<Boolean> merge,
			DiscreteVoxelShape first, DiscreteVoxelShape second, IndexMerger xs, IndexMerger y, IndexMerger z,
			BooleanOp op, @Local BitSetDiscreteVoxelShape result, @Local int[] bounds) {
		if (op == BooleanOp.ONLY_FIRST && x == xs && JigsawSpace.PLACING.isBound()
				&& first instanceof BitSetDiscreteVoxelShape grid && second instanceof BitSetDiscreteVoxelShape
				&& second.getXSize() == 1 && second.getYSize() == 1 && second.getZSize() == 1 && second.isFull(0, 0, 0)) {
			var rows = JigsawSpace.rows(grid, ((JigsawRowsMixin) (Object) grid).storage,
				result, ((JigsawRowsMixin) (Object) result).storage, bounds, y, z);
			if (rows != null) return merge.call(x, rows);
		}
		return merge.call(x, cells);
	}
}
