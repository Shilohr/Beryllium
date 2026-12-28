package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.ChamberRotations;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.JigsawBlockInfo;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = StructureTemplate.class, priority = OptionalSite.FAST_PATH)
public abstract class ChamberTemplateMixin implements ChamberRotations.Owner {
	@Shadow @Final private List<StructureTemplate.Palette> palettes;
	@Unique private ChamberRotations beryllium$rotations;

	@Override
	public void beryllium$enableRotations() {
		if (palettes.size() == 1) beryllium$rotations = new ChamberRotations();
	}

	@Unique
	private boolean beryllium$atOrigin(BlockPos pos, Rotation rotation, StructurePlaceSettings settings) {
		return beryllium$rotations != null && pos == BlockPos.ZERO && palettes.size() == 1
			&& settings.getClass() == StructurePlaceSettings.class && settings.getRotation() == rotation
			&& settings.getMirror() == Mirror.NONE && settings.getRotationPivot() == BlockPos.ZERO;
	}

	// The selected palette memoizes an unmodifiable list. Check that exact list
	// after selection, so even a reload into the same template cannot reuse old data.
	@Inject(method = "getJigsaws", require = 0, expect = 0, allow = 1, cancellable = true,
		at = @At(value = OptionalSite.AT, args = "kind=INVOKE_ASSIGN",
			target = "Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplate$Palette;jigsaws()Ljava/util/List;"))
	private void beryllium$copy(BlockPos pos, Rotation rotation, CallbackInfoReturnable<List<JigsawBlockInfo>> cir,
			@Local StructurePlaceSettings settings, @Local(ordinal = 0) List<JigsawBlockInfo> palette) {
		if (!beryllium$atOrigin(pos, rotation, settings)) return;
		var copy = beryllium$rotations.copy(rotation, palette);
		if (copy != null) cir.setReturnValue(copy);
	}

	@ModifyReturnValue(method = "getJigsaws", require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, args = {"kind=RETURN", "count=2", "pick=1"}))
	private List<JigsawBlockInfo> beryllium$remember(List<JigsawBlockInfo> result, BlockPos pos, Rotation rotation,
			@Local StructurePlaceSettings settings, @Local(ordinal = 0) List<JigsawBlockInfo> palette) {
		if (beryllium$atOrigin(pos, rotation, settings)) beryllium$rotations.remember(rotation, palette, result);
		return result;
	}
}
