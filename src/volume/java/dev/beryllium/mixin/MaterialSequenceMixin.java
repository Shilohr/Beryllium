package dev.beryllium.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.beryllium.compat.OptionalSite;
import dev.beryllium.worldgen.MaterialSequences;
import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;
import net.minecraft.world.level.levelgen.material.rule.SequenceRule;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = SequenceRule.class, priority = OptionalSite.FAST_PATH)
public abstract class MaterialSequenceMixin {
	// The first return forwards a single child. Only the second has the finished array.
	@ModifyReturnValue(method = "compile", require = 0, expect = 0, allow = 1,
		at = @At(value = OptionalSite.AT, args = {"kind=RETURN", "count=2", "pick=1"}))
	private RuleEvaluator beryllium$sequence(RuleEvaluator original, @Local RuleEvaluator[] rules) {
		return MaterialSequences.specialize(original, rules);
	}
}
