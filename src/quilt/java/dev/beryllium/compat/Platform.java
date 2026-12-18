package dev.beryllium.compat;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import org.quiltmc.loader.api.ModContainer;
import org.quiltmc.loader.api.ModMetadata;
import org.quiltmc.loader.api.QuiltLoader;

final class Platform {
	static final boolean FABRIC = false;

	static ModSet discover(Compatibility mode) {
		EnvType side = FabricLoader.getInstance().getEnvironmentType();
		ModSet mods = new ModSet(side == EnvType.CLIENT, mode);
		for (ModContainer mod : QuiltLoader.getAllMods()) {
			ModMetadata meta = mod.metadata();
			mods.add(meta.id(), meta.version().raw());
		}
		for (String id : new String[] {"lithium", "vanadium_worlds"}) {
			if (!mods.loaded(id) && QuiltLoader.getModContainer(id).isPresent()) mods.add(id, "alias");
		}
		if (mode == Compatibility.STRICT) collectTransformers(mods);
		return mods;
	}

	private static void collectTransformers(ModSet mods) {
		Map<Path, ModMetadata> roots = new HashMap<>();
		for (ModContainer mod : QuiltLoader.getAllMods()) {
			for (List<Path> path : mod.getSourcePaths()) {
				if (path.size() == 1) roots.put(path.get(0), mod.metadata());
			}
		}
		for (ModContainer mod : QuiltLoader.getAllMods()) {
			ModMetadata meta = mod.metadata();
			if (mod.getSourceType() == ModContainer.BasicSourceType.BUILTIN || "beryllium".equals(meta.id())) continue;
			String file = mod.getSourceType() == ModContainer.BasicSourceType.NORMAL_FABRIC ? "fabric.mod.json" : "quilt.mod.json";
			if (!Transformers.declaredBy(mod.getPath(file))) continue;
			// A deduplicated nested mod may come from several different hosts.
			List<List<Path>> paths = mod.getSourcePaths();
			if (paths.isEmpty()) mods.transformer(meta.id(), meta.version().raw());
			for (List<Path> path : paths) {
				ModMetadata host = path.isEmpty() ? meta : roots.getOrDefault(path.get(0), meta);
				mods.transformer(host.id(), host.version().raw());
			}
		}
	}
}
