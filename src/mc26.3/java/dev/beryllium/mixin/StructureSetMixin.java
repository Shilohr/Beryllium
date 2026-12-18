package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.StructureQueries;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value = ChunkGenerator.class, priority = OptionalSite.FAST_PATH)
public abstract class StructureSetMixin {
	@ModifyArg(method = "createStructures", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Ljava/util/List;forEach(Ljava/util/function/Consumer;)V"))
	private Consumer<Holder<StructureSet>> beryllium$isolateNested(Consumer<Holder<StructureSet>> visit) {
		return StructureQueries.isolate(visit);
	}

	// Only weighted sets that pass placement allocate this private working list.
	// A shared local at lambda entry would allocate even for every rejected set.
	@WrapOperation(method = "lambda$createStructures$0", require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, args = "kind=NEW", target = "(I)Ljava/util/ArrayList;"))
	private ArrayList<StructureSet.StructureSelectionEntry> beryllium$candidates(int capacity,
			Operation<ArrayList<StructureSet.StructureSelectionEntry>> original,
			@Local(argsOnly = true) ChunkAccess chunk, @Local(argsOnly = true) RandomState state,
			@Local(argsOnly = true) ResourceKey<Level> dimension) {
		var queries = dimension == Level.OVERWORLD
			? StructureQueries.create((ChunkGenerator) (Object) this, state, chunk, ((ChunkHeightAccessor) chunk).beryllium$heightSource())
			: null;
		return queries == null ? original.call(capacity) : new StructureQueries.Candidates(capacity, queries);
	}

	// Only the second call in 26.3 is in the weighted retry loop.
	@WrapOperation(method = "lambda$createStructures$0", require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, args = {"count=2", "pick=1"},
		target = "Lnet/minecraft/world/level/chunk/ChunkGenerator;tryGenerateStructure(Lnet/minecraft/world/level/levelgen/structure/StructureSet$StructureSelectionEntry;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;JLnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/ChunkPos;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/world/level/biome/Climate$Sampler;)Z"))
	private boolean beryllium$tryCandidate(ChunkGenerator generator, StructureSet.StructureSelectionEntry entry,
			StructureManager manager, RegistryAccess registries, RandomState state, StructureTemplateManager templates,
			long seed, ChunkAccess chunk, ChunkPos pos, ResourceKey<Level> dimension, Climate.Sampler climate,
			Operation<Boolean> original, @Local ArrayList<StructureSet.StructureSelectionEntry> options) {
		var queries = options instanceof StructureQueries.Candidates candidates ? candidates.queries : null;
		return StructureQueries.attempt(queries, entry, () -> original.call(generator, entry, manager,
			registries, state, templates, seed, chunk, pos, dimension, climate));
	}
}
