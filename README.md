# Beryllium

Beryllium is a lightweight Minecraft mod for single-player worlds and dedicated
servers. It reduces repeated work when Minecraft generates terrain, looks up
biomes and loads or saves chunks. It keeps Minecraft's terrain rules and save
format, so you can use it in an existing world.

**Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.**

## Supported Mod Loaders

Select a loader to find the minimum loader and Java versions, optional mod
downloads and known limitations for your Minecraft release.

| Mod loader | Minecraft Java Edition |
| --- | --- |
| [Fabric](docs/compatibility.md#fabric) | 1.16.2–26.4 |
| [Quilt](docs/compatibility.md#quilt) | 1.16.2–26.4 |
| [NeoForge](docs/compatibility.md#neoforge) | 1.20.1–26.4 |

Beryllium **0.3.0** has a separate JAR for each Minecraft version and loader.
[Available optimizations](docs/configuration.md#game-versions) vary by version.

## Installation

1. Install the loader for your Minecraft version.
2. Put the matching regular JAR in the `mods` folder of the instance or
   server. For example, on Quilt 1.21.1 use
   `beryllium-quilt-0.3.0+mc1.21.1.jar`. Leave the `-sources.jar`
   and the other loader builds out of `mods`.
3. Launch Minecraft or start the server. No configuration is needed.

Beryllium works on its own. Other mods may have their own dependencies.
Single-player also runs the server optimizations.

**Updating or removing:** Close the world or stop the server first. Replace
the previous standalone JAR to update, or remove it to uninstall. No world
conversion is needed. Check the installed version in `logs/latest.log`.

**Upgrading from 0.2.0 on Fabric 26.3?** That release supported only this
game and loader, so its filename listed just the mod version. Replace
`beryllium-0.2.0.jar` with `beryllium-fabric-0.3.0+mc26.3.jar`.

## What changes

- **All versions:** Reduces repeated biome work and the cost of saving
  uniform chunk sections.
- **1.18 and newer:** Speeds up [biome lookup](docs/configuration.md#biome-lookup)
  and [aquifer ranking](docs/configuration.md#aquifer-ranking), reuses the
  layout of matching climate indexes and skips redundant biome scans.
- **1.20.2 and newer:** Skips the shared interior of overlapping
  [chunk tracking views](docs/configuration.md#chunk-tracking) when players move.
  Some [older NeoForge builds](docs/compatibility.md#neoforge) use Minecraft's
  tracking or index builder.
- **26.x:** Reduces client skylight work and fixes a shutdown race. On 26.3
  and 26.4, reuses terrain and biome buffers, exact structure heights and
  [Perlin noise calculations](docs/configuration.md#perlin-noise), and speeds
  up common [material rules](docs/configuration.md#material-rules).

The effect depends on the world, hardware and other mods. These changes
do not guarantee a particular FPS or generation speed.

## Compatibility and troubleshooting

Beryllium selects optimizations independently by default. You can use Lithium
and FerriteCore together without adding Chunky. Two mods can also optimize
different methods of the same Minecraft class. On 26.3, for example, Lithium
caches the sea level while Beryllium speeds up heightmap updates in the same
terrain generator.

Install Entity Culling and ImmediatelyFast on the client only. FerriteCore
and [Chunky](docs/compatibility.md#chunky) also work on dedicated servers.
Quilt users should check the [1.17–1.18.1 connection fix](docs/compatibility.md#quilt-117-to-1181)
and [26.4 dependency limits](docs/compatibility.md#quilt-264).

On 26.3 and 26.4, see the [Sodium and Lithium combinations](docs/compatibility.md#sodium-and-lithium)
for single-player and dedicated servers. Beryllium can pack
[mixed local palettes](docs/configuration.md#palette-packing) inside Lithium's
serializer. Lithium handles uniform and global palettes and controls whether
its serializer runs.

[Vanadium](docs/configuration.md#vanadium-world-generation) controls planet
generation and shutdown. Beryllium can still optimize tracking, lighting and
packing. [Orbital sample reuse](docs/configuration.md#vanadium-orbital-samples)
works independently.

Check `logs/latest.log` for `Compatibility: AUTO` and the feature counts.
To isolate a problem, [disable one feature](docs/configuration.md) or use
`-Dberyllium.compatibility=strict` to restore the earlier combination checks.
If you [report a problem](https://github.com/Shilohr/Beryllium/issues), include
the game, loader and mod versions, what you did, and the relevant startup
and error lines from `logs/latest.log`.

## Building

Use JDK 25 and the Gradle wrapper (`gradlew.bat` on Windows). Each command
builds one target. The default is Fabric 26.4.

```sh
./gradlew -Pminecraft_version=26.4 -Ploader=fabric build
./gradlew -Pminecraft_version=1.16.2 -Ploader=quilt build
./gradlew -Pminecraft_version=1.20.1 -Ploader=neoforge build
```

Find the mod and source JARs in `build/<minecraft_version>/<loader>/libs/`.
Fabric and Quilt use intermediary names through 1.21.11 and unobfuscated
names on 26.x. NeoForge uses Mojang names from 1.20.2 onward. Its 1.20.1
build remaps members to SRG and bundles MixinExtras 0.5.5. That build includes
the [third-party licenses](src/neoLegacy/resources/META-INF/licenses) in
`META-INF/licenses/` in both the mod and source JARs.

[Changelog](CHANGELOG.md) · [License](LICENSE) · [Attribution](NOTICE)
