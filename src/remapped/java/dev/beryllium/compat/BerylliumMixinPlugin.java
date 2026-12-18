package dev.beryllium.compat;

import com.llamalad7.mixinextras.MixinExtrasBootstrap;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/** Remapped engines share a Java 8 startup path. Never resolve Minecraft classes here. */
public final class BerylliumMixinPlugin implements IMixinConfigPlugin {
	private static final Logger LOGGER = LogManager.getLogger("Beryllium");
	private Set<Feature> enabled;

	@Override
	public void onLoad(String mixinPackage) {
		Compatibility mode = Compatibility.configured(LOGGER::warn);
		LOGGER.info("Compatibility: {}", mode);
		enabled = select(Platform.discover(mode), MixinEnvironment.getCurrentEnvironment().getVersion(),
			MixinExtrasBootstrap.getVersion());
		LOGGER.info("World generation: {}", Feature.summary(enabled, true));
		LOGGER.info("Chunk processing: {}", Feature.summary(enabled, false));
	}

	static Set<Feature> select(ModSet mods, String mixin, String extras) {
		Set<Feature> enabled = EnumSet.noneOf(Feature.class);
		boolean lithium = mods.loaded("lithium");
		String fallback = mods.mode == Compatibility.STRICT ? mods.firstUnknown(host -> false) : null;
		if (fallback != null) LOGGER.info("Compatibility fallback: unqualified transformer {}.", fallback);
		if (lithium) LOGGER.info("Palette packing: deferred to Lithium settings");
		for (Feature feature : Feature.available()) {
			String key = "beryllium." + feature.option;
			String value = System.getProperty(key, "auto");
			if (value.equals("auto")) {
				if (feature.allowed(lithium, fallback == null)) enabled.add(feature);
			} else if (!value.equals("off")) {
				LOGGER.warn("Unknown {} value '{}'; expected auto or off. Disabling this feature.", key, value);
			}
		}
		if (!enabled.contains(Feature.PACKING)) enabled.remove(Feature.MIXED);
		// 0.8.5 rejects injectors on interfaces, including ChunkTrackingView.
		if (mixin.startsWith("0.8.5") && enabled.remove(Feature.TRACKING)) {
			LOGGER.info("Chunk tracking requires interface injectors; using Minecraft's traversal with Mixin {}", mixin);
		}
		// Pre-0.5 WrapOperation accepts @Coerce but omits the CHECKCAST back
		// to the private RTree.Node type, producing an unverifiable create().
		if ((extras.startsWith("0.3.") || extras.startsWith("0.4.")) && enabled.remove(Feature.LAYOUT)) {
			LOGGER.info("Climate layout requires return coercion; using Minecraft's builder with MixinExtras {}", extras);
		}
		return enabled;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		return Feature.applies(enabled, mixinClassName);
	}

	@Override public String getRefMapperConfig() { return null; }
	@Override public void acceptTargets(Set<String> mine, Set<String> others) {}
	@Override public List<String> getMixins() { return null; }
	@Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) {}
	@Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) {}
}
