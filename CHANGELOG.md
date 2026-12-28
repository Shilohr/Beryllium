# Changelog

## Unreleased

- On Fabric for Minecraft 26.4, reuse connector rotations for village
  streets, ancient city walls and trial chamber rooms. Speed up free space
  updates during jigsaw placement and reduce temporary allocations when
  loading [structure templates](docs/configuration.md#structure-placement).
- On the same Fabric version, limit ocean monument water fills to writable
  blocks. Skip cave searches where the biome cannot support the feature
  and reduce allocations during [ore and geode placement](docs/configuration.md#feature-placement).

## 0.3.0

- Backport [biome lookup](docs/configuration.md#biome-lookup) and
  [aquifer ranking](docs/configuration.md#aquifer-ranking) to 1.18–26.2.
  Reuse matching climate index layouts from 1.18 and skip duplicate chunk
  tracking work from 1.20.2. Older [NeoForge](docs/compatibility.md#neoforge-limits)
  loaders skip individual hooks their injection libraries cannot run.
- Choose optimizations independently by default. Adding another mod or
  updating a dependency no longer disables unrelated features. Use
  [`-Dberyllium.compatibility=strict`](docs/configuration.md#compatibility-mode)
  to restore the previous combination checks.
- Let other mods wrap the same operations, pass real coordinates through
  climate searches and skip optional hooks when their target is replaced.
- Keep chunk tracking and client skylight independent of world generation
  and server shutdown.
- Promote Fabric, Quilt and NeoForge builds to stable.
  [Download the JAR for your Minecraft version and loader](docs/compatibility.md).
- Reuse [Perlin noise calculations](docs/configuration.md#perlin-noise) across
  terrain columns and speed up common [material rules](docs/configuration.md#material-rules)
  on 26.3 and 26.4 during exploration and pregeneration.
- Speed up [biome lookup](docs/configuration.md#biome-lookup) and the search
  for [nearby aquifer centers](docs/configuration.md#aquifer-ranking) on
  26.3 and 26.4. Reuse shared gradient faces in Perlin noise.
- Speed up [mixed local palette packing](docs/configuration.md#palette-packing)
  on 26.3 and 26.4 while preserving the active serializer's palette order.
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
- Check mod dependencies at startup.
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
- Add a helper for [reusing terrain samples](docs/configuration.md#orbital-samples)
  at matching coordinates in orbital views.

### Upgrading

Replace the old standalone JAR with `beryllium-0.2.0.jar` while the game
or server is stopped. No save conversion or client installation is required
on a Beryllium-only server.

## 0.1.0

- Initial standalone release with uniform palette packing.
