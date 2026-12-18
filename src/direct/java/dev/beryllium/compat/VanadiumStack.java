package dev.beryllium.compat;

/** Fabric 26.3 generation profiles. Do not extend these with independently checked hosts. */
final class VanadiumStack {
	private static final String VANADIUM = "0.5.5+orbital.4";
	private static final String IRIS = "1.11.7+mc26.3";

	private VanadiumStack() {}

	static boolean matches(ModSet mods) {
		if (!Platform.FABRIC || !"26.3".equals(mods.version("minecraft"))
				|| !VANADIUM.equals(mods.version("vanadium_worlds"))
				|| !VoxyStack.FABRIC_API.equals(mods.version("fabric-api"))
				|| !"0.20.1".equals(mods.version("fabricloader"))
				|| !"0.5.5".equals(mods.version("mixinextras"))
				|| mods.loaded("lithium") || mods.loaded("voxy")) return false;

		// firstUnknown would otherwise switch to checking a different, prequalified profile.
		if (mods.loaded("chunky") || mods.loaded("entityculling") || mods.loaded("ferritecore")
				|| mods.loaded("immediatelyfast")) return false;

		boolean sodium = mods.loaded("sodium");
		boolean iris = mods.loaded("iris");
		if (sodium && (!mods.client || !VoxyStack.SODIUM.equals(mods.version("sodium")))) return false;
		if (iris && (!sodium || !IRIS.equals(mods.version("iris")))) return false;
		return mods.firstUnknown(host -> switch (host) {
			case "vanadium_worlds:" + VANADIUM, "fabric-api:" + VoxyStack.FABRIC_API -> true;
			case "sodium:" + VoxyStack.SODIUM -> sodium;
			case "iris:" + IRIS -> iris;
			default -> false;
		}) == null;
	}
}
