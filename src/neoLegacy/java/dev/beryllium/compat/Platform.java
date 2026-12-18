package dev.beryllium.compat;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;

/** The 1.20.1 NeoForge release still uses the original FML package and forge ID. */
@Mod("beryllium")
public final class Platform {
	static final boolean FABRIC = false;

	static ModSet discover(Compatibility mode) {
		ModSet mods = new ModSet(FMLLoader.getDist().isClient(), mode);
		for (var mod : FMLLoader.getLoadingModList().getMods()) {
			String id = mod.getModId();
			String version = mod.getVersion().toString();
			mods.add(id, version);
			if (mode == Compatibility.STRICT && !id.equals("minecraft") && !id.equals("beryllium")) mods.transformer(id, version);
		}
		return mods;
	}
}
