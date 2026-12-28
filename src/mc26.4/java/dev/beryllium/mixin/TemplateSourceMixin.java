package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.JigsawRotations;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.loader.ResourceManagerTemplateSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ResourceManagerTemplateSource.class, priority = OptionalSite.FAST_PATH)
public abstract class TemplateSourceMixin {
	// Mark the resource that actually loaded. Generated files take precedence and
	// never come through this source. Replacements don't inherit the old cache.
	@ModifyReturnValue(method = "load(Lnet/minecraft/resources/Identifier;)Ljava/util/Optional;",
		at = @At(value = OptionalSite.AT, args = "kind=RETURN"), require = 0, expect = 0, allow = 1)
	private Optional<StructureTemplate> beryllium$template(Optional<StructureTemplate> loaded, Identifier id) {
		StructureTemplate template = loaded.orElse(null);
		if (template instanceof JigsawRotations.Owner owner && template.getClass() == StructureTemplate.class
				&& JigsawRotations.eligible(id)) owner.beryllium$enableRotations();
		return loaded;
	}
}
