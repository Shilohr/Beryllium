package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.StructureQueries;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = NoiseBasedChunkGenerator.class, priority = OptionalSite.FAST_PATH)
public abstract class StructureQueryMixin {
	@WrapMethod(method = "getBaseHeight")
	private int beryllium$baseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor bounds,
			RandomState state, Operation<Integer> original) {
		var queries = StructureQueries.current((NoiseBasedChunkGenerator) (Object) this, bounds, state);
		if (queries == null) return original.call(x, z, type, bounds, state);
		return queries.height(x, z, type, () -> original.call(x, z, type, bounds, state));
	}

	@WrapMethod(method = "getBaseColumn")
	private NoiseColumn beryllium$baseColumn(int x, int z, LevelHeightAccessor bounds,
			RandomState state, Operation<NoiseColumn> original) {
		var queries = StructureQueries.current((NoiseBasedChunkGenerator) (Object) this, bounds, state);
		if (queries == null) return original.call(x, z, bounds, state);
		return queries.column(x, z, () -> original.call(x, z, bounds, state));
	}
}
