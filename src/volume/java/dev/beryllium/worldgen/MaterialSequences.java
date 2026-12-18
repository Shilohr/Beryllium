package dev.beryllium.worldgen;

import net.minecraft.world.level.levelgen.material.rule.RuleEvaluator;

/** Separate call sites let the JVM specialize each position in a common material sequence. */
public final class MaterialSequences {
	private MaterialSequences() {}

	public static RuleEvaluator specialize(RuleEvaluator original, RuleEvaluator[] rules) {
		// The Overworld's underground sequence has two or three children and the
		// root has five or six. Keep the compiled evaluators and their exact order.
		return switch (rules.length) {
			case 2 -> (x, y, z) -> {
				var state = rules[0].tryApply(x, y, z);
				return state != null ? state : rules[1].tryApply(x, y, z);
			};
			case 3 -> (x, y, z) -> {
				var state = rules[0].tryApply(x, y, z);
				if (state != null) return state;
				state = rules[1].tryApply(x, y, z);
				return state != null ? state : rules[2].tryApply(x, y, z);
			};
			case 5, 6 -> (x, y, z) -> {
				var state = rules[0].tryApply(x, y, z);
				if (state != null) return state;
				state = rules[1].tryApply(x, y, z);
				if (state != null) return state;
				state = rules[2].tryApply(x, y, z);
				if (state != null) return state;
				state = rules[3].tryApply(x, y, z);
				if (state != null) return state;
				state = rules[4].tryApply(x, y, z);
				return state != null || rules.length == 5 ? state : rules[5].tryApply(x, y, z);
			};
			default -> original;
		};
	}
}
