package dev.beryllium.compat;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

final class Platform {
	static final boolean FABRIC = true;

	static ModSet discover(Compatibility mode) {
		FabricLoader loader = FabricLoader.getInstance();
		ModSet mods = new ModSet(loader.getEnvironmentType() == EnvType.CLIENT, mode);
		for (ModContainer mod : loader.getAllMods()) {
			String id = mod.getMetadata().getId();
			mods.add(id, mod.getMetadata().getVersion().getFriendlyString());
			if (mode != Compatibility.STRICT) continue;
			if ("builtin".equals(mod.getMetadata().getType()) || "beryllium".equals(id)) continue;
			ModContainer root = mod;
			while (root.getContainingMod().isPresent()) root = root.getContainingMod().get();
			if ("voxy".equals(id) || Transformers.declaredBy(mod.findPath("fabric.mod.json").orElse(null))) {
				if ("voxy".equals(root.getMetadata().getId()) && root != mod) root = mod;
				mods.transformer(root.getMetadata().getId(), root.getMetadata().getVersion().getFriendlyString());
			}
		}
		// A provided ID can own a method, but cannot attest to a particular implementation.
		for (String id : new String[] {"lithium", "vanadium_worlds"}) {
			if (!mods.loaded(id) && loader.getModContainer(id).isPresent()) mods.add(id, "alias");
		}
		return mods;
	}

}
