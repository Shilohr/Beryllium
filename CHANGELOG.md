# Changelog

## 0.3.0

- Backport [biome lookup](docs/configuration.md#biome-lookup) and
  [aquifer ranking](docs/configuration.md#aquifer-ranking) to 1.18–26.2.
  Reuse matching climate index layouts from 1.18 and skip duplicate chunk
  tracking work from 1.20.2. Older [NeoForge](docs/compatibility.md#neoforge)
  loaders skip individual hooks their injection libraries cannot run.
- Choose optimizations independently by default. Adding another mod or
  updating a dependency no longer disables unrelated features. Use
  [`-Dberyllium.compatibility=strict`](docs/configuration.md#optional-mods)
  to restore the previous combination checks.
- Let other mods wrap the same operations, pass real coordinates through
  climate searches and skip optional hooks when their target is replaced.
- Match mixed packing to the Lithium serializer and side. Keep tracking,
  client skylight and compatible packing available alongside Vanadium.
- Enable selected world generation and chunk optimizations with
  [Vanadium on Fabric 26.3](docs/configuration.md#vanadium-world-generation).
  Vanadium retains control of planet generation and shutdown.
- Promote Fabric, Quilt and NeoForge builds to stable. See the
  [compatibility tables](docs/compatibility.md) for optional mod versions.
- Enable generation and chunk processing during [Chunky pregeneration](docs/compatibility.md#chunky)
  on Fabric and NeoForge through 26.4 and Quilt through 26.3. Keep the
  earlier Chunky 1.5.66 and Fabric API pairing on Fabric 26.3 servers.
- Reuse [Perlin noise calculations](docs/configuration.md#perlin-noise) across
  terrain columns and speed up common [material rules](docs/configuration.md#material-rules)
  on 26.3 and 26.4 during exploration and pregeneration.
- Speed up [biome lookup](docs/configuration.md#biome-lookup) and the search
  for [nearby aquifer centers](docs/configuration.md#aquifer-ranking) on
  26.3 and 26.4. Reuse shared gradient faces in Perlin noise.
- Enable generation and chunk processing with [Sodium 0.9.4, Lithium or both](docs/compatibility.md#sodium-and-lithium)
  alongside Entity Culling, FerriteCore and ImmediatelyFast, with or without
  Chunky. Support Lithium 0.26.6 on 26.3 and 0.27.0 on 26.4 with Chunky
  and FerriteCore on the listed dedicated servers.
- Speed up [mixed local palette packing](docs/configuration.md#palette-packing)
  on the listed dedicated servers and in single-player on 26.3 and NeoForge 26.4.
  Keep Lithium's palette order and serialization settings.
- Replace the previous Beryllium JAR with the one for your exact Minecraft
  version and loader. No save conversion is needed.
- Replace the mod icon with original artwork. Include the licenses
  for libraries bundled with MixinExtras on NeoForge 1.20.1.

## 0.3.0-alpha.2

- Add native Quilt builds for all 39 games and NeoForge builds for all
  24 releases from 1.20.1 through 26.4. Each filename now includes the
  loader, including Fabric builds.
- Adapt biome enumeration to early NeoForge versions and use SRG member
  names on 1.20.1. Keep MixinExtras bundled only on that NeoForge target.
- Add startup dependency checks for Entity Culling, FerriteCore and
  ImmediatelyFast. See [Quilt 26.4 dependency limits](docs/compatibility.md#quilt-264).
- Build with `-Ploader=fabric`, `-Ploader=quilt` or `-Ploader=neoforge`.
  Output moves to `build/<minecraft_version>/<loader>/libs/`.

## 0.3.0-alpha.1

- Build independent Fabric JARs for every stable Java Edition release from
  1.16.2 through 26.4. Use the file matching the exact Minecraft version.
- Reuse biome corner offsets and pack uniform sections directly in the
  1.16.2–1.17.1 save format. Adapt climate lookups, index construction,
  biome enumeration and palette packing to 1.18–1.21.11.
- Match climate construction to native tree fanout. Support the separate
  noise biome palette, terrain markers and structure retries in 26.4.
- Report only features present in the selected engine. See the
  [feature matrix](docs/configuration.md#game-versions).

## 0.2.0

For Minecraft 26.3, Fabric Loader 0.20.1+ and Java 25+.

### Changes since 0.1.0

- Reuse climate grids, search keys, spline inputs and exact terrain samples
  during world generation. Reduce work building biome search trees and
  checking structure placement.
- Extend uniform palette packing to supported mixed palettes. Reduce
  redundant biome, heightmap and chunk tracking work.
- Skip redundant generation claims and initial client skylight checks.
- Fix a shutdown race that could hang a world close.
- Report startup decisions, disabled features and compatibility fallbacks
  in the log. See [configuration](docs/configuration.md) for all 18 options.
- Add an exact sample reuse helper for Vanadium's orbital views. Beryllium
  works independently of Vanadium.

### Upgrading

Replace the old standalone JAR with `beryllium-0.2.0.jar` while the game
or server is stopped. No save conversion or client installation is required
on a Beryllium-only server. Lithium retains control of palette serialization.

## 0.1.0

- Initial standalone release with uniform palette packing.
