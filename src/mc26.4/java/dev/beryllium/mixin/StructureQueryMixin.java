package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.StructureHeights;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = ChunkGenerator.class, priority = OptionalSite.FAST_PATH)
public abstract class StructureQueryMixin {
	@WrapMethod(method = "getFirstFreeHeight")
	private int beryllium$baseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor bounds,
			RandomState state, Operation<Integer> original) {
		var queries = StructureHeights.current((ChunkGenerator) (Object) this, bounds, state);
		if (queries == null) return original.call(x, z, type, bounds, state);
		return queries.height(x, z, type, () -> original.call(x, z, type, bounds, state));
	}
}
