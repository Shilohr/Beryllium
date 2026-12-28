package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.beryllium.compat.OptionalSite;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement$Placer", priority = OptionalSite.FAST_PATH)
public abstract class ChamberPlacementMixin {
	@Unique private static final ResourceKey<StructureTemplatePool> BERYLLIUM_HALLWAY =
		ResourceKey.create(Registries.TEMPLATE_POOL, Identifier.withDefaultNamespace("trial_chambers/hallway"));

	// Check the last condition of canAttach first. A null name is a wildcard.
	// A failed fit says nothing about a future fit, so never cache box checks.
	@WrapOperation(method = "tryPlacingChildren", require = 0, expect = 0, allow = 1, at = @At(value = OptionalSite.AT,
		target = "Lnet/minecraft/world/level/block/JigsawBlock;canAttach(Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$JigsawBlockInfo;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$JigsawBlockInfo;)Z"))
	private boolean beryllium$checkName(JigsawBlockInfo source, JigsawBlockInfo target, Operation<Boolean> attach) {
		if (source.pool() == BERYLLIUM_HALLWAY && target.name() != null && source.target() != null
				&& source.state().getBlock() == Blocks.JIGSAW && target.state().getBlock() == Blocks.JIGSAW
				&& !source.target().equals(target.name())) return false;
		return attach.call(source, target);
	}
}
