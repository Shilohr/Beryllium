package dev.beryllium.compat;

import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.LoadingModList;
import org.spongepowered.asm.mixin.MixinEnvironment;

@Mod("beryllium")
public final class Platform {
	static final boolean FABRIC = false;

	static ModSet discover(Compatibility mode) {
		// ModList is populated only after Mixin selection. LoadingModList includes
		// the resolved Jar-in-Jar mods and is available before game classes load.
		ModSet mods = new ModSet(MixinEnvironment.getDefaultEnvironment().getSide() == MixinEnvironment.Side.CLIENT, mode);
		for (var mod : LoadingModList.get().getMods()) {
			String id = mod.getModId();
			String version = mod.getVersion().toString();
			mods.add(id, version);
			// FML also supports coremods and access transformers outside the mixin table.
			if (mode == Compatibility.STRICT && !id.equals("minecraft") && !id.equals("beryllium")) mods.transformer(id, version);
		}
		return mods;
	}
}
