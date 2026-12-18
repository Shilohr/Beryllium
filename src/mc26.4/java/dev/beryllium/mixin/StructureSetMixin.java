package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.StructureHeights;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(StructureSet.class)
public abstract class StructureSetMixin {
	// 26.4 moved the weighted retry loop into StructureSet. Wrap both call sites
	// so a nested single-candidate set also masks its caller's binding.
	@WrapOperation(method = "tryGenerateStartInChunk", require = 0, expect = 0, allow = 2,
		at = @At(value = OptionalSite.AT, args = "count=2",
		target = "Lnet/minecraft/world/level/levelgen/structure/StructureSet;tryGenerateStructure(Lnet/minecraft/core/Holder;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/core/HolderGetter$Provider;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;JLnet/minecraft/world/level/ChunkPos;Lnet/minecraft/world/level/LevelHeightAccessor;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/biome/Climate$Sampler;)Lnet/minecraft/world/level/levelgen/structure/StructureStart;"))
	private StructureStart beryllium$tryCandidate(Holder<Structure> structure, ChunkGenerator generator,
			HolderGetter.Provider registries, RandomState state, StructureTemplateManager templates, long seed,
			ChunkPos pos, LevelHeightAccessor bounds, ResourceKey<Level> dimension, Climate.Sampler climate,
			Operation<StructureStart> original, @Share("heights") LocalRef<StructureHeights> shared) {
		if (shared.get() == null && dimension == Level.OVERWORLD && bounds instanceof ProtoChunk chunk
				&& ((StructureSet) (Object) this).structures().size() > 1) {
			shared.set(StructureHeights.create(generator, state, chunk, ((ChunkHeightAccessor) chunk).beryllium$heightSource()));
		}
		return StructureHeights.attempt(shared.get(), structure, () -> original.call(structure, generator,
			registries, state, templates, seed, pos, bounds, dimension, climate));
	}
}
