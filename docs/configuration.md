# Beryllium configuration

[Installation and updates](../README.md#installation) · [Changes](../CHANGELOG.md)

## Game versions

| Minecraft | Java | Optimizations in the standalone build |
| --- | --- | --- |
| 26.4 | 25 | Climate, palettes, tracking, claims, skylight, shutdown, biome grids and lookup, vertical searches, splines, Perlin noise, aquifer ranking, material rules, structure heights and terrain batches |
| 26.3 | 25 | All 22 options, including structure column snapshots, noise cells and incremental heightmaps |
| 26.1, 26.1.1, 26.1.2, 26.2 | 25 | Climate, biome lookup and enumeration, aquifer ranking, uniform and mixed packing, tracking, claims, skylight and shutdown |
| 1.21.9–1.21.11 | 21 | Climate, biome lookup and enumeration, aquifer ranking, uniform and mixed packing, tracking and generation claims |
| 1.21–1.21.8 | 21 | Climate, biome lookup and enumeration, aquifer ranking, uniform packing, tracking and generation claims |
| 1.20.5–1.20.6 | 21 | Climate, biome lookup and enumeration, aquifer ranking, uniform packing and tracking |
| 1.20.2–1.20.4 | 17 | Climate, biome lookup and enumeration, aquifer ranking, uniform packing and tracking |
| 1.18–1.20.1 | 17 | Climate, biome lookup and enumeration, aquifer ranking and uniform packing |
| 1.17–1.17.1 | 16 | Biome zoom and four-bit uniform packing |
| 1.16.2–1.16.5 | 8 | Biome zoom and four-bit uniform packing |

Climate includes keys, order, bounds and layout reuse. Some older
[NeoForge builds](compatibility.md#neoforge) skip layout reuse or tracking
depending on their MixinExtras and Mixin versions.

26.4 stores noise biomes and full-resolution biomes separately. Only the
noise pass borrows climate grids. Structure retries reuse scalar heights;
each request owns its column, including fluid flags and surface gradients.
The 26.3 interpolation and heightmap hooks require its particular fill order.
All ranges include the intermediate stable releases. The Java column gives
the game runtime; building any JAR from source requires JDK 25.
Fabric and Quilt target every row. NeoForge starts at 1.20.1. The
[loader tables](../README.md#supported-mod-loaders) list the required versions.

All available options default to `auto`. To isolate a problem, add one JVM argument
in the launcher's Java settings and restart. For example, to turn off the
client skylight scan, add `-Dberyllium.clientSkyLight=off`. On a dedicated
server put arguments before `-jar`:

```sh
java -Dberyllium.mixedPacking=off -jar fabric-server-launch.jar nogui
```

Remove the argument to restore automatic selection. Names and values are
case-sensitive. Feature switches accept `auto` and `off`. An unknown feature
value logs a warning and acts like `off`. The [compatibility mode](#optional-mods)
has its own two values, `auto` and `strict`.

## Reading the startup log

Search `logs/latest.log` for `Compatibility:` and `World generation:`.
The totals count features available on that game version. The standalone
defaults are 14/14 world generation and 4/4 chunk processing on 26.3, and
13/13 and 3/3 on 26.4. From 1.18 through 26.2 the generation count is 6/6,
or 5/6 with MixinExtras 0.3 or 0.4.
On 26.x, packing and shutdown have separate entries. Older builds count
packing under chunk processing.
Only a 26.x client reports skylight. The counts describe startup selection.
An optional hook can still be skipped as classes load, and individual chunks
use Minecraft's normal code when their inputs do not match.

- **Disabled by configuration** means an option was turned off. Older
  builds list inactive options under **skipped**. The log uses the names
  below, without the `beryllium.` prefix.
- **Skipping dev.beryllium.mixin.…** identifies an optional hook whose
  method was replaced or whose expected instructions were missing or ambiguous.
- **Compatibility fallback** on the local packing line means that Beryllium
  deferred to the installed serializer. In strict mode, a separate fallback
  line identifies the mod or combination that failed the startup checks.
- **Deferred to Lithium settings** covers both types of palette packing.
  If Lithium's serializer is off, Minecraft handles serialization.
- **Beryllium for local palettes** means the [mixed packing path](#palette-packing)
  is available inside Lithium's serializer.
- **Vanadium** identifies the work left to its generator or shutdown fix.

## Startup options

### Optional mods

**`-Dberyllium.compatibility=auto` (default)** selects each feature for the
game version, side and owner of the work. A new mod, a changed dependency
or another mod editing the same class does not disable unrelated features.
For example, Lithium can cache `getSeaLevel` while Beryllium optimizes
`doFill`, `getBaseColumn` and `getBaseHeight` in `NoiseBasedChunkGenerator`.
The [compatibility tables](compatibility.md) list optional mod versions. You
don't need to install every mod in a row.

**`-Dberyllium.compatibility=strict`** restores the previous startup checks
for troubleshooting. Strict mode checks transformer versions and complete
profiles separately on clients and dedicated servers. An unlisted combination
can disable generation and chunk hooks together. On 26.x, uniform packing
and shutdown still have separate owners. On older versions the fallback
also disables packing. An unknown mode logs a warning and selects `strict`.

Both modes respect individual `off` switches and the loader's dependency
requirements. Neither forces a disabled optimization to run.

Some optimizations require several changes to one method. For example,
Beryllium only supplies compact palette indices if the matching storage
constructor is present. If another mod replaces that constructor, Beryllium
leaves the indices alone. Biome enumeration in the same class can still run.

### Vanadium world generation

Install Beryllium and Vanadium as separate JARs. On **Fabric 26.3** with
default settings, expect **11/14** world generation and **4/4** chunk
processing options. Vanadium manages biome resolver lifetimes, structure
placement across seams, terrain queries and shutdown. Beryllium therefore
skips `biomeBuffers`, `structureQueries`, `terrainBatches` and its shutdown
fix. Tracking, client skylight, [packing](#palette-packing) and
[orbital sample reuse](#vanadium-orbital-samples) remain independent.

The **strict** Fabric 26.3 profile uses Vanadium `0.5.5+orbital.4`, Fabric
Loader `0.20.1`, MixinExtras `0.5.5` and Fabric API `0.165.0+26.3`. Clients
can add Sodium `0.9.3-beta.1+mc26.3` with or without Iris `1.11.7+mc26.3`.
This profile selects **11/14** and **3/4**, skipping `trackingDifference`,
`mixedPacking` and `clientSkyLight` as well.

### Palette packing

The default `-Dberyllium.packing=auto` enables the packing hook and any
accessor it requires. With Lithium installed, its settings determine whether
its serializer runs. Turning off Lithium's `mixin.chunk.serialization` leaves
Minecraft's serializer in place.

In `auto`, Beryllium matches the [Lithium serializer](compatibility.md#sodium-and-lithium)
to the game, loader and side. The mixed local palette hook depends on the
serializer's lock and local variables. If another mod replaces `pack`,
Beryllium skips that hook. Chunky, FerriteCore and Sodium are optional.

| Minecraft | Lithium | Dedicated server | Single-player |
| --- | --- | --- | --- |
| 26.3 | 0.26.6 | Fabric, Quilt, NeoForge | Fabric, Quilt, NeoForge |
| 26.3 | [0.26.2](https://modrinth.com/mod/lithium/version/xS0Q8LSi) | Fabric | — |
| 26.4 | 0.27.0 | Fabric, NeoForge | NeoForge |

Other versions and sides, including Fabric 26.4 in single-player, defer all
packing to Lithium. Lithium keeps uniform and global palettes. Beryllium preserves
Lithium's entry order and packed words. To return all packing to Lithium,
set `-Dberyllium.mixedPacking=off` and restart.

1.16.2–1.17.1 retain the default palette entry and the four-bit block
array even for empty sections. Beryllium checks the packed words directly
and writes a fresh array for uniform sections. On 1.18–1.21.8, a zero-bit
section needs only one index to build the on-disk palette. The game's own
serializer still chooses the disk width.

Without Lithium, `-Dberyllium.mixedPacking=auto` enables compact translation
for built-in local palettes on supported versions. Global palettes, custom
storage and custom strategies use Minecraft's reencoding. Set
`-Dberyllium.mixedPacking=off` to keep only the uniform optimization.

Use `-Dberyllium.packing=off` to disable Beryllium's packing hook and accessor.

### Biome zoom

On 1.16.2–1.17.1, `-Dberyllium.biomeZoom=auto` keeps the eight corner
displacements for the last biome cell on each thread. A different seed or
cell replaces them. Every lookup still asks the current source for a biome,
including when two worlds share a seed. Set `-Dberyllium.biomeZoom=off` to
use Minecraft's fuzzy zoom calculation.

### Biome enumeration

`-Dberyllium.biomeEnumeration=auto` (default) speeds up the biome scans used
during feature decoration. It visits only indices in use, in the order they
first appear, even when a section still contains an unused default biome.

This applies to built-in local biome storage on supported versions,
independently of palette packing. Global palettes and custom storage use
Minecraft's scan. Use `-Dberyllium.biomeEnumeration=off` to disable it.

### Chunk tracking

From 1.20.2, `-Dberyllium.trackingDifference=auto` skips the shared interior
when a player moves or changes view distance. For overlapping standard
views at distances 2–32, it visits changed chunks in Minecraft's original
order, using that version's distance test. Disjoint and custom views use
Minecraft's usual traversal, as do loaders with Mixin 0.8.5.

This option is independent of packing and world generation. Set
`-Dberyllium.trackingDifference=off` to disable it.

### Terrain heightmaps

`-Dberyllium.fillHeightmaps=auto` (default) skips redundant height checks
below the first matching block in each column during a descending noise
fill. Minecraft still finds the water surface and ocean floor independently.

This applies to fresh generation maps in standard 16×384×16 fills starting
at Y = −64. Partly initialized maps, custom height sources, blending, retrogen
and later block edits use Minecraft's updates. Use
`-Dberyllium.fillHeightmaps=off` to disable it independently.

### Client skylight

`-Dberyllium.clientSkyLight=auto` (default) speeds up the initial skylight
scan for standard client chunks. It skips face checks between two ordinary
air blocks and uses Minecraft's occlusion check everywhere else. Block edits
and server lighting use Minecraft's usual paths. Set
`-Dberyllium.clientSkyLight=off` to disable it independently.

### Generation claims

`-Dberyllium.generationClaims=auto` (default) checks a chunk's current
generation stage before attempting an atomic update. Overlapping requests
for stages already started can skip the failed update. Minecraft still
claims new work atomically and controls futures, tickets and cancellation.

Set `-Dberyllium.generationClaims=off` to disable it independently.

### Server shutdown

With `-Dberyllium.shutdown=auto` (default), worker callbacks that Minecraft
executes inline after marking the server stopped cannot corrupt the server
thread's nesting count. This prevents a race that can hang the final task
drain on world close. Normal server-thread nesting is preserved.

Beryllium defers to Vanadium's existing fix.
Use `-Dberyllium.shutdown=off` to disable Beryllium's fix.

### Biome generation

`-Dberyllium.biomeBuffers=auto` (default) reuses six climate grids during
standard Overworld biome fills. A fill holds its grids through the last
section read. Up to 16 fills can borrow at once (576 KiB of float storage).
Additional fills use ordinary allocation. No biome results are cached.

Reuse is limited to matching Minecraft 26.3 and 26.4 generator, sampler and chunk
paths. Structure queries, custom heights, blending and retrogen use ordinary
allocation. [Vanadium](#vanadium-world-generation) manages its own resolvers.

Use `-Dberyllium.biomeBuffers=off` to disable grid reuse.

### Biome lookup

`-Dberyllium.biomeLookup=auto` (default) speeds up the choice of biome at
a block. On 1.18–26.3, Beryllium reads the same ten seed bits Minecraft uses for
each corner offset. On 26.4, Minecraft already stores the offsets. Beryllium
compares pairs of corners when filling mixed cells, keeping the first corner
on equal distances. Minecraft still fills uniform cells directly.

Use `-Dberyllium.biomeLookup=off` to turn this off independently of grid reuse.

### Climate index construction

`-Dberyllium.climateOrder=auto` (default) compares the seven climate axes
in one loop when Minecraft builds its biome search tree. Ties keep their
original order and Minecraft builds a fresh index on reload.
Use `-Dberyllium.climateOrder=off` to disable this independently of lookups.

`-Dberyllium.climateBounds=auto` (default) computes each subtree's seven
ranges in local scratch space. Only the final ranges become objects.
Use `-Dberyllium.climateBounds=off` to disable this independently of sorting
and lookups.

`-Dberyllium.climateLayout=auto` (default) remembers the layout of one
large climate index. When every range matches in the same order, Minecraft
can rebuild the tree from the current biome entries without repeating the
sorts. A changed list goes through normal construction. The layout uses
less than 1 MiB and keeps no biome, tree or registry objects. MixinExtras
0.3 and 0.4 lack the return-type conversion this hook needs. The other
climate optimizations can still run. Use
`-Dberyllium.climateLayout=off` to disable only layout reuse.

### Climate lookups

`-Dberyllium.climateKeys=auto` (default) reuses one seven-long array per
thread for Minecraft's built-in climate search, including single positions
and structure queries. Minecraft still visits biomes in its original order
and uses its previous result to break ties.

Other mods see the original climate coordinates. Custom distance callbacks,
parameter-list subclasses and nested searches use ordinary allocation.
Use `-Dberyllium.climateKeys=off` to disable only key reuse.

### Vertical biome searches

`-Dberyllium.densityReuse=auto` (default) reuses the last temperature and
humidity noise samples within a 3D biome search such as `/locate biome`.
Each search owns at most two entries. Minecraft still computes both coordinate
shifts and visits every position in order. Only identical inputs to the
built-in Perlin stack qualify.

Horizontal searches and chunk generation use their usual samplers. Use
`-Dberyllium.densityReuse=off` to disable this optimization.

### Terrain splines

`-Dberyllium.splineInputs=auto` (default) reuses the temporary inputs for
terrain splines with one to four coordinates. Each thread keeps at most one
idle point input and one idle volume input. Nested calls use separate inputs.
Minecraft still evaluates coordinates on demand and closes its own buffers.
No world, sampler context or density buffer is kept between calls.

Use `-Dberyllium.splineInputs=off` to disable only spline input reuse.

### Perlin noise

`-Dberyllium.perlinBands=auto` (default) reuses vertical coordinates and
interpolation weights across the 25 columns of Minecraft's 5×49×5 terrain
grid. Each built-in Perlin or smeared Perlin sampler keeps its own gradient
lookup table and one set of vertical weights. Adjacent bands share the
gradient calculations on their common face. When every row starts a new
band, a single loop samples the rows. Both paths keep Minecraft's order
of operations and add each layer in order.

Other grid shapes and custom samplers use Minecraft's original code.
Use `-Dberyllium.perlinBands=off` to disable this optimization independently
of noise interpolation.

### Aquifer ranking

`-Dberyllium.aquiferRanking=auto` selects the nearest aquifer centers from
the twelve positions in Minecraft's cache. Minecraft uses three packed
positions on 1.18–1.21.1, four packed positions on 1.21.2–1.21.8 and four
cache indices from 1.21.9. The later center still wins a tie.

If a position is missing or a squared distance exceeds the supported range,
Minecraft runs the original search. If another mod changes how the search
initializes its distances or centers, Beryllium skips the whole shortcut.
Minecraft always creates the centers and decides fluid pressure, block
states and fluid updates.

Use `-Dberyllium.aquiferRanking=off` to disable only the faster search.

### Material rules

`-Dberyllium.materialSequences=auto` (default) speeds up the sequences of
two, three, five or six rules that Minecraft uses to choose terrain blocks.
It calls the same rules in order and stops at the first match. Other
sequence lengths use Minecraft's evaluator.
Use `-Dberyllium.materialSequences=off` to restore Minecraft's evaluator for
all sequences.

### Noise interpolation

`-Dberyllium.noiseCells=auto` (default) reuses the interpolated top of a noise
cell as the bottom of the next one in an aligned 16×384×16 fill. It supports
4×8×4 and 4×4×4 cells. Minecraft samples the original grid once, with the
current structure and blending inputs. No values are shared across requests.

Use `-Dberyllium.noiseCells=off` to disable only this optimization.

### Structure placement

`-Dberyllium.structureQueries=auto` (default) reuses exact terrain heights
and column snapshots while Minecraft tries weighted jigsaw or ruined-portal
candidates in one structure set. Each caller gets its own mutable column.
Biome checks, placement order and random draws still run normally.

Only standard Overworld generation with the matching server level and noise
state qualifies. Each set holds up to 512 heights per supported heightmap
and, on 26.3 only, 16 column snapshots. Nothing is saved between sets.
Use `-Dberyllium.structureQueries=off` to disable this optimization.

### Base terrain batches

`-Dberyllium.terrainBatches=auto` (default) makes a read-only sampler available
on qualified Overworld generators. It accepts up to 289 block positions and
returns both first-free worldgen heights, optionally with base block columns.
These heights precede surface decoration and player edits.

The sampler runs only on explicit request. It groups positions with the same
aquifer bounds and keeps scratch buffers private to the batch. It does not
request chunks, start workers or redirect ordinary generation. Use
`-Dberyllium.terrainBatches=off` to disable this capability.

## Vanadium orbital samples

On Fabric 26.3, Vanadium `0.5.5+orbital.4` builds and runs independently.
To enable sample reuse, install `beryllium-fabric-0.3.0+mc26.3.jar` in
the single-player instance or on the dedicated server. Players connecting
to that server only need the matching Vanadium version and its usual
dependencies. Removing Beryllium restores direct sampling on the next launch.

`RefinementGrid.inherit` reuses existing samples only where two grids share
the same coordinates. Vanadium manages the source revision, dependencies
and rendering. The helper never interpolates terrain or requests chunks.

See [NOTICE](../NOTICE) for the extracted code's provenance.
