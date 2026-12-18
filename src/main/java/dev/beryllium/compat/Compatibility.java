package dev.beryllium.compat;

import java.util.function.Consumer;

/** Read once, before loader discovery. Only strict mode needs a transformer inventory. */
enum Compatibility {
	AUTO, STRICT;

	static Compatibility configured(Consumer<String> warn) {
		String value = System.getProperty("beryllium.compatibility", "auto");
		switch (value) {
			case "auto": return AUTO;
			case "strict": return STRICT;
			default:
				warn.accept("Unknown beryllium.compatibility value '" + value + "'; expected auto or strict. Using strict.");
				return STRICT;
		}
	}
}
