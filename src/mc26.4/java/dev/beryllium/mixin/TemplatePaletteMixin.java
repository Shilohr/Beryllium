package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.beryllium.compat.OptionalSite;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = StructureTemplate.class, priority = OptionalSite.FAST_PATH)
public abstract class TemplatePaletteMixin {
	// The first and third lists share nearly all the records. Split one list's
	// worth of space between them, with a cap for large custom templates.
	// The middle list (block entities) is usually small and grows normally.
	@ModifyExpressionValue(method = "loadPalette", require = 0, expect = 0, allow = 2, at = {
		@At(value = OptionalSite.AT, args = {"kind=NEW", "count=3", "pick=0"}, target = "()Ljava/util/ArrayList;"),
		@At(value = OptionalSite.AT, args = {"kind=NEW", "count=3", "pick=2"}, target = "()Ljava/util/ArrayList;")
	})
	private ArrayList<?> beryllium$reserveGroup(ArrayList<?> group, HolderGetter<Block> lookup,
			ListTag palette, ListTag blocks) {
		if (group.getClass() == ArrayList.class && group.isEmpty()) {
			group.ensureCapacity(Math.min(blocks.size() / 2, 8192));
		}
		return group;
	}

	// All three groups are already sorted. Reserve once and let the original
	// addAll calls append full blocks, other blocks and block entities in order.
	@ModifyExpressionValue(method = "buildInfoList", require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, args = "kind=NEW", target = "()Ljava/util/ArrayList;"))
	private static ArrayList<?> beryllium$reserve(ArrayList<?> result, List<?> full, List<?> entities, List<?> other) {
		if (result.getClass() == ArrayList.class && result.isEmpty() && full.getClass() == ArrayList.class
				&& entities.getClass() == ArrayList.class && other.getClass() == ArrayList.class) {
			long total = (long) full.size() + entities.size() + other.size();
			if (total <= Integer.MAX_VALUE) result.ensureCapacity((int) total);
		}
		return result;
	}
}
