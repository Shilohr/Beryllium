package dev.beryllium.compat;

import dev.beryllium.compat.FeatureSelection.Decision;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Collects compatibility facts once before transformation, without loading Minecraft classes. */
public final class BerylliumMixinPlugin implements IMixinConfigPlugin {
	private static final Logger LOGGER = LoggerFactory.getLogger("Beryllium");
	private FeatureSelection selection;

	@Override
	public void onLoad(String mixinPackage) {
		var mode = Compatibility.configured(LOGGER::warn);
		LOGGER.info("Compatibility: {}", mode);
		var mods = Platform.discover(mode);
		this.selection = select(mods);
		report(selection, mods.client);
	}

	static FeatureSelection select(ModSet mods) {
		var engine = GameEngine.forMinecraft(mods.version("minecraft"));
		boolean lithium = mods.loaded("lithium");
		boolean vanadium = mods.loaded("vanadium_worlds");
		boolean strict = mods.mode == Compatibility.STRICT;
		String failure = strict ? strictFallback(mods, engine) : null;
		if (failure != null) LOGGER.info("Compatibility fallback: {}.", failure);

		// Vanadium changes resolver lifetimes, folded structure placement and terrain
		// queries. Other methods on those same generators still use the normal hooks.
		var standard = failure == null ? Decision.BERYLLIUM : Decision.UNQUALIFIED;
		var generator = vanadium ? Decision.VANADIUM : standard;
		// The strict Vanadium profile did not cover tracking, mixed packing or lighting.
		var ordinary = strict && vanadium ? Decision.UNQUALIFIED : standard;
		boolean pack = enabled("beryllium.packing");
		boolean mixed = enabled("beryllium.mixedPacking") && pack;
		boolean serializer = !lithium || (engine.volumes && mods.supportsLithiumPacking());
		return new FeatureSelection(
			FeatureSelection.selectPacking(lithium, pack),
			FeatureSelection.selectShutdown(vanadium, enabled("beryllium.shutdown")),
			option("biomeBuffers", engine.volumes, generator),
			option("climateKeys", true, standard),
			option("densityReuse", engine.volumes, standard),
			option("splineInputs", engine.volumes, standard),
			new FeatureSelection.Terrain(option("noiseCells", engine.interpolated, standard),
				option("perlinBands", engine.volumes, standard),
				option("materialSequences", engine.volumes, standard),
				option("biomeLookup", true, standard),
				option("aquiferRanking", true, standard)),
			option("structureQueries", engine.volumes, generator),
			option("featurePlacement", Platform.FABRIC && engine == GameEngine.UPSCALE, standard),
			option("terrainBatches", engine.volumes, generator),
			FeatureSelection.selectMixedPacking(lithium, mixed, serializer && ordinary == Decision.BERYLLIUM),
			option("biomeEnumeration", true, standard),
			option("trackingDifference", true, ordinary),
			option("fillHeightmaps", engine.interpolated, standard),
			option("generationClaims", true, standard),
			option("clientSkyLight", mods.client, ordinary),
			new FeatureSelection.ClimateIndex(option("climateOrder", true, standard),
				option("climateBounds", true, standard), option("climateLayout", true, standard))
		);
	}

	private static Decision option(String name, boolean available, Decision owner) {
		if (!available) return Decision.UNAVAILABLE;
		return enabled("beryllium." + name) ? owner : Decision.DISABLED;
	}

	private static String strictFallback(ModSet mods, GameEngine engine) {
		if (mods.loaded("vanadium_worlds")) {
			return VanadiumStack.matches(mods) ? null : "unverified Vanadium " + mods.version("vanadium_worlds") + " combination";
		}
		boolean voxy = Platform.FABRIC && mods.client && VoxyStack.matches(mods::version);
		if (mods.loaded("voxy") && !voxy) {
			return "unsupported Voxy combination (voxy " + mods.version("voxy") + ", sodium "
				+ mods.version("sodium") + ", fabric-api " + mods.version("fabric-api") + ")";
		}
		String unknown = mods.firstUnknown(host -> Platform.FABRIC && (engine.qualified(host)
			|| (voxy && host.equals("voxy:" + mods.version("voxy")))));
		return unknown == null ? null : "unrecognized transformer " + unknown;
	}

	private static void report(FeatureSelection features, boolean client) {
		var index = features.climateIndex();
		var terrain = features.terrain();
		LOGGER.info("World generation: {}", summary(Map.ofEntries(
			Map.entry("biomeBuffers", features.biomeBuffers()), Map.entry("climateKeys", features.climateKeys()),
			Map.entry("climateOrder", index.order()), Map.entry("climateBounds", index.bounds()),
			Map.entry("climateLayout", index.layout()), Map.entry("densityReuse", features.densityReuse()),
			Map.entry("splineInputs", features.splineInputs()), Map.entry("noiseCells", terrain.noiseCells()),
			Map.entry("perlinBands", terrain.perlinBands()), Map.entry("materialSequences", terrain.materialSequences()),
			Map.entry("biomeLookup", terrain.biomeLookup()), Map.entry("aquiferRanking", terrain.aquiferRanking()),
			Map.entry("structureQueries", features.structureQueries()),
			Map.entry("featurePlacement", features.featurePlacement()),
			Map.entry("terrainBatches", features.terrainBatches()))));
		LOGGER.info("Chunk processing: {}", summary(Map.of(
			"biomeEnumeration", features.biomeEnumeration(), "trackingDifference", features.trackingDifference(),
			"fillHeightmaps", features.fillHeightmaps(), "generationClaims", features.generationClaims())));
		if (features.mixedPacking() == Decision.LITHIUM_LOCAL) {
			LOGGER.info("Palette packing: Lithium; mixed packing: {}", features.mixedPacking().description);
		} else if (features.packing() == Decision.BERYLLIUM) {
			LOGGER.info("Palette packing: Beryllium; mixed packing: {}", features.mixedPacking().description);
		} else if (features.packing() == Decision.LITHIUM) {
			LOGGER.info("Palette packing: deferred to Lithium settings (both uniform and mixed); local hook: {}",
				features.mixedPacking().description);
		} else {
			LOGGER.info("Palette packing: {} (both uniform and mixed)", features.packing().description);
		}
		LOGGER.info("Shutdown task accounting: {}", features.shutdown().description);
		if (client) LOGGER.info("Client skylight scan: {}", features.clientSkyLight().description);
	}

	private static String summary(Map<String, Decision> features) {
		var result = new StringJoiner("; ");
		long enabled = features.values().stream().filter(d -> d == Decision.BERYLLIUM).count();
		long available = features.values().stream().filter(d -> d != Decision.UNAVAILABLE).count();
		result.add(enabled + "/" + available + " enabled");
		for (var reason : List.of(Decision.DISABLED, Decision.VANADIUM, Decision.UNQUALIFIED)) {
			var names = features.keySet().stream().filter(key -> features.get(key) == reason).sorted().toList();
			if (!names.isEmpty()) {
				result.add(reason.description + (names.size() == available ? "" : ": " + String.join(", ", names)));
			}
		}
		return result.toString();
	}

	private static boolean enabled(String key) {
		String value = System.getProperty(key, "auto");
		return switch (value) {
			case "auto" -> true;
			case "off" -> false;
			default -> {
				LOGGER.warn("Unknown {} value '{}'; expected auto or off. Disabling this Beryllium feature.", key, value);
				yield false;
			}
		};
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return this.selection.shouldApply(mixinClassName);
	}

	@Override public String getRefMapperConfig() { return null; }
	@Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}
	@Override public List<String> getMixins() { return null; }
	@Override public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
	@Override public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}
}
