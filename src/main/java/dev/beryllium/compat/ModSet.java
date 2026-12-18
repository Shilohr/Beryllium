package dev.beryllium.compat;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.function.Predicate;

/** Early loader snapshot. No game classes, mod instances or class loaders are retained. */
final class ModSet {
	final boolean client;
	final Compatibility mode;
	private final Map<String, String> versions = new HashMap<>();
	private final Set<String> transformers = new LinkedHashSet<>();
	private final Properties checked;

	ModSet(boolean client, Compatibility mode) {
		this(client, mode, target());
	}

	ModSet(boolean client, Compatibility mode, Properties checked) {
		this.client = client;
		this.mode = mode;
		this.checked = checked;
	}

	private static Properties target() {
		Properties checked = new Properties();
		try (InputStream in = ModSet.class.getResourceAsStream("/beryllium.properties")) {
			if (in == null) throw new IllegalStateException("Missing Beryllium target");
			checked.load(in);
			return checked;
		} catch (IOException failure) {
			throw new IllegalStateException("Cannot read Beryllium target", failure);
		}
	}

	void add(String id, String version) {
		versions.put(id, version);
	}

	boolean loaded(String id) {
		return versions.containsKey(id);
	}

	String version(String id) {
		return versions.getOrDefault(id, "missing");
	}

	void transformer(String id, String version) {
		if (mode == Compatibility.STRICT && !version.equals(checked.getProperty("checked." + id))) {
			transformers.add(id + ":" + version);
		}
	}

	// Only the branch inside Lithium's serializer depends on its locals and lock
	// protocol. Match the serializer for this target and side, not its neighbors.
	boolean supportsLithiumPacking() {
		if (!loaded("lithium")) return false;
		if (mode == Compatibility.STRICT) return lithiumPackingProfile();
		String versions = checked.getProperty(client ? "packing.client" : "packing.server", "");
		return !versions.isEmpty() && Arrays.asList(versions.split(",")).contains(version("lithium"));
	}

	// The exact historical profiles below are for strict-mode troubleshooting.
	private String profile(boolean packing) {
		String profile = (loaded("entityculling") ? "E" : "") + (loaded("ferritecore") ? "F" : "")
			+ (loaded("immediatelyfast") ? "I" : "");
		if (loaded("chunky")) {
			// The previous Chunky release has its own API pin and qualified combinations.
			// Keep the whole profile together rather than accepting either version of each mod.
			String previous = checked.getProperty("checked.P", "");
			profile = (previous.startsWith("chunky:" + version("chunky") + ",") ? "P" : "C") + profile;
		}
		// Standalone generation uses the engine's host checks (including Voxy).
		// Once a profile applies, every additional mod must be part of that exact profile.
		if (profile.isEmpty() && !packing) return profile;
		if (loaded("sodium")) profile += "S";
		if (loaded("lithium")) {
			String current = checked.getProperty("checked.N", "");
			profile += current.startsWith("lithium:" + version("lithium") + ",") ? "N" : "L";
		}
		return profile;
	}

	String firstUnknown(Predicate<String> trusted) {
		// Strict mode requires an exact combination, not just individual matches.
		String profile = profile(false);
		if (!profile.isEmpty()) return checkProfile(profile);
		for (String host : transformers) {
			if (!trusted.test(host)) return host;
		}
		return null;
	}

	boolean lithiumPackingProfile() {
		if (!loaded("lithium")) return false;
		String profile = profile(true);
		// Single-player packing has its own serializer profile.
		if (client && !approved("clientPacking", profile)) return false;
		return checkProfile(profile) == null;
	}

	private boolean approved(String side, String profile) {
		return Arrays.asList(checked.getProperty("checked." + side, "").split(",")).contains(profile);
	}

	private String checkProfile(String profile) {
		String side = client ? "client" : "server";
		if (!approved(side, profile)) {
			Set<String> present = new LinkedHashSet<>();
			for (String id : new String[] {"chunky", "entityculling", "ferritecore", "immediatelyfast", "sodium", "lithium"}) {
				if (loaded(id)) present.add(id + ":" + version(id));
			}
			return side + " combination " + String.join(", ", present);
		}
		Set<String> hosts = new LinkedHashSet<>();
		for (char code : profile.toCharArray()) {
			for (String host : checked.getProperty("checked." + code).split(",")) {
				int colon = host.indexOf(':');
				String id = host.substring(0, colon);
				if (!host.substring(colon + 1).equals(version(id))) return id + ":" + version(id);
				hosts.add(host);
			}
		}
		for (String host : transformers) {
			if (!hosts.contains(host)) return host;
		}
		return null;
	}
}
