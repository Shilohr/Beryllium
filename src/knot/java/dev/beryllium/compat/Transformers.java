package dev.beryllium.compat;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

/** Inspect declarations without loading another mod or invoking its plugin. */
final class Transformers {
	private static final Gson JSON = new Gson();

	static boolean declaredBy(Path descriptor) {
		if (descriptor == null) return true;
		try (Reader input = Files.newBufferedReader(descriptor)) {
			JsonObject json = JSON.fromJson(input, JsonObject.class);
			if (json.has("quilt_loader")) {
				return json.has("mixin") || json.has("access_widener") || json.has("experimental_chasm_transformers")
					|| json.has("experimental_quilt_loader_plugin") || preLaunch(json.getAsJsonObject("quilt_loader"));
			}
			return json.has("mixins") || json.has("classTweaker") || json.has("accessWidener") || preLaunch(json);
		} catch (IOException | RuntimeException failure) {
			return true;
		}
	}

	private static boolean preLaunch(JsonObject metadata) {
		if (!metadata.has("entrypoints")) return false;
		JsonObject entries = metadata.getAsJsonObject("entrypoints");
		return entries.has("preLaunch") || entries.has("pre_launch");
	}
}
