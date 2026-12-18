package dev.beryllium.compat;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumSet;
import java.util.Set;
import java.util.StringJoiner;

enum Feature {
	KEYS("climateKeys", true),
	ORDER("climateOrder", true),
	BOUNDS("climateBounds", true),
	LAYOUT("climateLayout", true),
	LOOKUP("biomeLookup", true),
	AQUIFER("aquiferRanking", true),
	ZOOM("biomeZoom", true),
	ENUMERATION("biomeEnumeration", false),
	TRACKING("trackingDifference", false),
	CLAIMS("generationClaims", false),
	PACKING("packing", false),
	MIXED("mixedPacking", false);

	final String option;
	final boolean worldgen;

	Feature(String option, boolean worldgen) {
		this.option = option;
		this.worldgen = worldgen;
	}

	boolean allowed(boolean lithium, boolean qualified) {
		return qualified && (!lithium || (this != PACKING && this != MIXED));
	}

	private static Feature owner(String name) {
		switch (name) {
			case "dev.beryllium.mixin.ClimateTreeMixin":
			case "dev.beryllium.mixin.ClimateParameterListMixin": return KEYS;
			case "dev.beryllium.mixin.ClimateBoundsMixin": return BOUNDS;
			case "dev.beryllium.mixin.ClimateOrderMixin": return ORDER;
			case "dev.beryllium.mixin.ClimateLayoutMixin": return LAYOUT;
			case "dev.beryllium.mixin.BiomeFiddleMixin": return LOOKUP;
			case "dev.beryllium.mixin.AquiferRankingMixin": return AQUIFER;
			case "dev.beryllium.mixin.BiomeZoomMixin": return ZOOM;
			case "dev.beryllium.mixin.BiomeEnumerationMixin": return ENUMERATION;
			case "dev.beryllium.mixin.TrackingDifferenceMixin": return TRACKING;
			case "dev.beryllium.mixin.GenerationClaimMixin": return CLAIMS;
			case "dev.beryllium.mixin.StrategyAccessor":
			case "dev.beryllium.mixin.PalettedContainerMixin": return PACKING;
			case "dev.beryllium.mixin.MixedPaletteMixin": return MIXED;
			default: throw new IllegalArgumentException("Unclassified Beryllium mixin: " + name);
		}
	}

	private static final String NODE = "dev.beryllium.mixin.ClimateNodeAccessor";

	static boolean applies(Set<Feature> enabled, String name) {
		if (NODE.equals(name)) return enabled.contains(ORDER) || enabled.contains(BOUNDS);
		Feature feature = owner(name);
		return enabled.contains(feature) && (feature != MIXED || enabled.contains(PACKING));
	}

	// The packaged registration list is the source of truth, even on patch releases.
	private static final Set<Feature> AVAILABLE = load();

	static Set<Feature> available() {
		return AVAILABLE;
	}

	private static Set<Feature> load() {
		Set<Feature> features = EnumSet.noneOf(Feature.class);
		try (InputStreamReader reader = new InputStreamReader(
				Feature.class.getResourceAsStream("/beryllium.mixins.json"), StandardCharsets.UTF_8)) {
			JsonObject config = new Gson().fromJson(reader, JsonObject.class);
			for (JsonElement item : config.getAsJsonArray("mixins")) {
				String name = config.get("package").getAsString() + "." + item.getAsString();
				if (!NODE.equals(name)) features.add(owner(name));
			}
		} catch (IOException failure) {
			throw new IllegalStateException("Cannot read Beryllium registrations", failure);
		}
		return java.util.Collections.unmodifiableSet(features);
	}

	static String summary(Set<Feature> enabled, boolean worldgen) {
		StringJoiner skipped = new StringJoiner(", ");
		int total = 0, active = 0;
		for (Feature feature : AVAILABLE) {
			if (feature.worldgen != worldgen) continue;
			total++;
			if (enabled.contains(feature)) active++;
			else skipped.add(feature.option);
		}
		return active + "/" + total + " enabled" + (active == total ? "" : "; skipped: " + skipped);
	}
}
