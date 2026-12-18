package dev.beryllium.compat;

import java.util.function.Function;

/** The 26.3 client versions checked together for the transformation-sensitive optimizations. */
public final class VoxyStack {
	static final String SODIUM = "0.9.3-beta.1+mc26.3";
	static final String FABRIC_API = "0.165.0+26.3";

	private VoxyStack() {}

	public static boolean matches(Function<String, String> version) {
		return "26.3".equals(version.apply("minecraft"))
			&& "0.2.20-beta".equals(version.apply("voxy"))
			&& SODIUM.equals(version.apply("sodium"))
			&& FABRIC_API.equals(version.apply("fabric-api"));
	}
}
