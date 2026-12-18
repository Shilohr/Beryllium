package dev.beryllium.compat;

/** Startup facts for the unobfuscated 26.x engines. */
enum GameEngine {
	CELL(false, false),
	INTERPOLATED(true, true),
	UPSCALE(true, false);

	final boolean volumes;
	final boolean interpolated;

	GameEngine(boolean volumes, boolean interpolated) {
		this.volumes = volumes;
		this.interpolated = interpolated;
	}

	static GameEngine forMinecraft(String version) {
		return switch (version) {
			case "26.1", "26.1.1", "26.1.2", "26.2" -> CELL;
			case "26.3" -> INTERPOLATED;
			case "26.4" -> UPSCALE;
			default -> throw new IllegalArgumentException("Unsupported Minecraft version: " + version);
		};
	}

	boolean qualified(String host) {
		return switch (host) {
			case "fabricloader:0.20.1", "mixinextras:0.5.5" -> true;
			case "fabric-api:" + VoxyStack.FABRIC_API, "fabric-client-gametest-api-v1:6.0.11+131f8d475d",
				"sodium:" + VoxyStack.SODIUM, "lithium:0.26.2+mc26.3", "terralith:2.6.5",
				"lithostitched:2.0.8" -> this == INTERPOLATED;
			default -> false;
		};
	}
}
