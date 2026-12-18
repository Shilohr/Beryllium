import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.zip.ZipFile;
import net.fabricmc.mappingio.MappingReader;
import net.fabricmc.mappingio.tree.MemoryMappingTree;
import net.fabricmc.tinyremapper.IMappingProvider;
import net.fabricmc.tinyremapper.OutputConsumerPath;
import net.fabricmc.tinyremapper.TinyRemapper;
import net.fabricmc.tinyremapper.extension.mixin.MixinExtension;

/** Join the two official-name columns, keeping Mojang class names on both sides. */
class LegacyRemap {
	public static void main(String[] args) throws Exception {
		var mojang = new MemoryMappingTree();
		MappingReader.read(Path.of(args[0]), mojang);
		var mcp = new MemoryMappingTree();
		try (var zip = new ZipFile(args[1]);
				var reader = new InputStreamReader(zip.getInputStream(zip.getEntry("config/joined.tsrg")), StandardCharsets.UTF_8)) {
			MappingReader.read(reader, mcp);
		}
		int named = mojang.getNamespaceId("named");
		int srg = mcp.getNamespaceId("srg");
		if (!mojang.getSrcNamespace().equals("official") || named < 0 || srg < 0) {
			throw new IllegalArgumentException("Expected 1.20.1 Mojang and MCP mappings");
		}
		IMappingProvider members = out -> {
			for (var cls : mojang.getClasses()) {
				var target = mcp.getClass(cls.getSrcName());
				String owner = cls.getName(named);
				if (target == null || owner == null) continue;
				for (var method : cls.getMethods()) {
					var mapped = target.getMethod(method.getSrcName(), method.getSrcDesc());
					// Record accessors share the f_ name of their backing field.
					if (mapped != null && method.getName(named) != null
							&& (mapped.getName(srg).startsWith("m_") || mapped.getName(srg).startsWith("f_"))) {
						out.acceptMethod(new IMappingProvider.Member(owner, method.getName(named), method.getDesc(named)), mapped.getName(srg));
					}
				}
				for (var field : cls.getFields()) {
					var mapped = target.getField(field.getSrcName(), null);
					if (mapped != null && field.getName(named) != null && mapped.getName(srg).startsWith("f_")) {
						out.acceptField(new IMappingProvider.Member(owner, field.getName(named), field.getDesc(named)), mapped.getName(srg));
					}
				}
			}
		};
		var remapper = TinyRemapper.newRemapper().withMappings(members).extension(new MixinExtension()).build();
		Path output = Files.createDirectories(Path.of(args[3]));
		try (var consumer = new OutputConsumerPath.Builder(output).build()) {
			remapper.readClassPath(Arrays.stream(args).skip(4).map(Path::of).toArray(Path[]::new));
			remapper.readInputs(Path.of(args[2]));
			remapper.apply(consumer);
		} finally {
			remapper.finish();
		}
	}
}
