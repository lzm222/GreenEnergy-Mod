# GreenEnergy

Minecraft mod that adds green energy generation.

Machine-specific setup is recorded in `AGENTS.local.md` (gitignored). Read it when present for installed JDKs, proxy settings, shell commands, and wrapper download workarounds.

## Development phase

- The project is in an indev rapid-iteration phase. Breaking changes to APIs, block/item IDs, NBT, recipes, and save data are allowed without deprecation or migration.
- Use `mod_version` in `gradle.properties` as the source of truth: versions below `1.0.0` are indev, and `1.0.0` or later is stable.
- This phase ends automatically at `1.0.0`. From then on, treat public APIs, NBT, and save data as compatibility-sensitive: deprecate before breaking and provide migration where practical.

## Scope

- Supported generation types: solar, hydrogen, geothermal.
- Wind, hydro, and nuclear are explicitly out of scope for now. Do not add related blocks, items, recipes, or APIs unless the user explicitly asks for them.
- Solar power (panel, array controller, recipes, game tests) is complete for Fabric 1.20.1. The hydrogen chain (fluid, tank, electrolyzer, generator, recipes, game tests) is implemented for Fabric 1.20.1. Further content and the next generation type (geothermal) are tracked in `TODO.md`.

## Branch and target matrix

| Branch | Minecraft | Loaders | Status |
|---|---|---|---|
| `main` | `1.20.1` | Fabric | Active, first target |
| `1.21.1` | `1.21.1` | Fabric + NeoForge | LTS, created later |
| `26.1` | `26.1.2` | Fabric + NeoForge | Non-LTS, created later |

- The `26.1` branch must use Minecraft `26.1.2`. Architectury does not support `26.1` or `26.1.1`.
- Do not drop a target, change a Minecraft version, or promote a non-LTS target without explicit approval.
- Do not merge version branches into each other. Port code intentionally; registry, component, rendering, and networking APIs differ significantly.
- See `TODO.md` for the roadmap. Do not implement items outside the current milestone or project scope.

## Toolchain

| Branch | Gradle | Gradle JVM | Java compile target |
|---|---|---|---|
| `main` / `1.20.1` | `9.4.1` | JDK 21 | 17 |
| `1.21.1` | `9.2.1` | JDK 21 | 21 |
| `26.1` / `26.1.2` | `9.9.3` | JDK 25 | 25 |

- Use a JDK that satisfies the branch requirements. JDK 8 and 11 must not run Gradle.
- Always use the repository Gradle wrapper. Do not run the globally installed Gradle.
- Do not commit machine-specific JDK paths. Configure extra toolchains in user-level Gradle properties or the IDE instead.
- Check toolchain detection with the wrapper's `javaToolchains` task.
- Use the wrapper form for the current shell; see `AGENTS.local.md` for this machine's exact command.

## Commands

This branch (`main` = Fabric 1.20.1):

```powershell
.\gradlew.bat build
.\gradlew.bat runGameTest
.\gradlew.bat runClient
.\gradlew.bat runServer
.\gradlew.bat --stop
```

Future multi-loader branches:

```powershell
.\gradlew.bat :fabric:build :neoforge:build
.\gradlew.bat :fabric:runClient
.\gradlew.bat :neoforge:runClient
```

## Repository layout

Current `main` is a single Fabric project:

- `src/main/java/io/github/lzm222/mc/greenenergy/` - mod code
- `src/main/resources/` - `fabric.mod.json`, assets, data
- `TODO.md` - roadmap and deferred work

Future `1.21.1` and `26.1` branches use Architectury:

- `common/` - shared blocks, items, block entities, recipes, UI
- `fabric/` - Fabric entrypoint, RebornEnergy implementation
- `neoforge/` - NeoForge entrypoint, Forge Energy implementation

## Energy integration

- Fabric uses RebornEnergy: https://github.com/TechReborn/Energy
- RebornEnergy versions: `3.0.0` for 1.20.1, `4.1.0` for 1.21.1, `5.0.0` for 26.1+.
- RebornEnergy is embedded with jar-in-jar. Exclude Fabric API from the nested dependency and do not require players to install it separately.
- NeoForge uses Forge Energy (`IEnergyStorage` / capabilities) and must not depend on RebornEnergy.
- Keep loader-specific energy code out of `common`. Do not import `team.reborn.energy.*` in NeoForge code.
- RebornEnergy `insert` / `extract` operations require a transaction commit. `SimpleEnergyStorage` must call `setChanged()` from `onFinalCommit()` when persistence is needed.
- Uncommitted RebornEnergy operations are rolled back. Do not mutate `SimpleEnergyStorage.amount` from the client.
- Register the storage with `EnergyStorage.SIDED.registerForBlockEntity(...)` and persist the stored amount in NBT.

## Energy readout

- Energy readout uses Jade's built-in universal providers instead of mod-specific code. Jade shows `EnergyStorage.SIDED` amounts (unit `E`) when the `team_reborn_energy` mod id is loaded, which our jar-in-jar provides.
- Jade is optional: it is a dev-only `modLocalRuntime` dependency and `recommends` entry. Never bundle it with `include` or move it into `depends`, and do not add a custom Jade plugin or in-mod readout item unless Jade's built-in view is insufficient.
- Jade queries `EnergyStorage.SIDED` and `FluidStorage.SIDED` with `direction == null`. Every storage provider must return the full view for a null side, or Jade shows nothing for that block.
- Jade's own tooltips are client-side and not covered by game tests; verify changes with `runClient`.
- Blocks with an energy buffer also expose a vanilla comparator signal (0-15) so redstone can read the fill level without Jade.

## Hydrogen chain

- Hydrogen is a fluid-only resource (`greenenergy:hydrogen`, Fabric Transfer API storage with `FluidConstants.BUCKET = 81000` droplets). It has no world block and never flows; the hydrogen bucket is a container for moving fluid and must not place hydrogen in the world.
- Fluid buffers use `FluidBuffer` (a `SingleFluidStorage` accepting one variant) and persist through its `writeToTag` / `readFromTag` helpers. External pipes use `FilteringStorage` views; machine internals use `addInternal` / `removeInternal`.
- Hydrogen tank: 8 buckets, hydrogen only.
- Electrolyzer: 1 bucket of water + 4000 E becomes 1 bucket of hydrogen over 100 ticks (40 E/t, 810 droplets/t). Internal tanks hold 1 bucket of water and 1 bucket of hydrogen; the energy buffer holds 4000 E and is insert-only. Exposed fluid view accepts water and extracts hydrogen, never the reverse.
- Hydrogen generator: 1 bucket of hydrogen becomes 3000 E over 100 ticks (30 E/t, 810 droplets/t). Internal tank holds 1 bucket and is insert-only; the energy buffer holds 10000 E and outputs up to 100 E/t. The electrolyzer to generator loop is deliberately lossy (25%); keep `GENERATION_PER_BUCKET < ENERGY_PER_BUCKET`.
- Fluid and energy `SIDED` providers ignore direction and must also return the full storage for `direction == null` (Jade). The electrolyzer exposes energy and fluid on all sides.
- Client-side rendering registers `FluidRenderHandlerRegistry` for hydrogen in `GreenEnergyClient`, backed by `assets/greenenergy/textures/block/hydrogen_still.png` and `hydrogen_flow.png` (block atlas sprites). Jade's fluid bar and future tank renderers depend on this; there is no in-world tank renderer yet.
- Bucket interaction goes through `BucketInteraction` / `FluidStorageUtil.interactWithFluidStorage` on the server; client-side prediction consumes the click for `BucketItem` in hand so bucket item use cannot place fluid into the world.
- Fabric Transfer API fluid classes are `@ApiStatus.Experimental`; expect changes when porting to 1.21.1+ and keep loader-specific storage in the Fabric module.

## Solar arrays

- Only a `greenenergy:solar_array_controller` creates an array. Panels without a controller keep their standalone behavior.
- Arrays stop at `64` panels. Extra panels remain standalone.
- The controller owns the shared energy pool and is the only block that outputs array energy.
- Managed panels store the controller position in NBT and skip standalone generation/output.
- Breaking the controller discards the array's stored energy.
- Blocked panels still count toward capacity and maximum output, but they do not generate.

## 1.20.1 build facts

- Fabric Loom plugin: `net.fabricmc.fabric-loom-remap` `1.16.3`
- Minecraft: `1.20.1`
- Fabric Loader: `0.20.1`
- Fabric API: `0.92.13+1.20.1`
- Mappings: official Mojang mappings via `loom.officialMojangMappings()`
- Do not use Yarn mappings. Official mappings keep ports to 1.21.1 and 26.1 cheaper.

## Tests

- `.\gradlew.bat runGameTest` runs the Fabric GameTests from `src/gametest` against a headless dedicated server. It exits non-zero on failure and writes a JUnit XML report to `build/gametest/greenenergy.xml`.
- The game test mod (`greenenergy-gametest`) is a separate source set, uses its own `run-gametest/` directory, and is never packaged into the release jar. For the behaviour it covers, the tests are the source of truth.
- Every game test class must also be listed in the `fabric-gametest` entrypoints of `src/gametest/resources/fabric.mod.json`; an unlisted class compiles but never runs.
- Not covered by tests: server shutdown and chunk unloading, client rendering and Jade tooltips, branch and toolchain rules, and the future NeoForge target.

## Known pitfalls

### Branch and version targets

- `26.1` is not the same target as `26.1.2`. Use `26.1.2` for Architectury.
- Minecraft 26.1+ is unobfuscated. Use no-remap Loom and do not add mappings or copy remap-specific configuration.
- Minecraft 1.20.1 and 1.21.1 still need remap Loom. Do not use the legacy `fabric-loom` plugin ID.
- Version branches diverge. Cherry-pick or port deliberately; a blind merge will carry incompatible registry and API changes.
- Minecraft 26.1 removed the need for mappings but not for loader metadata. Update `fabric.mod.json` / `neoforge.mods.toml` Java and Minecraft constraints.

### Dependencies and packaging

- Fabric API versions must match the Minecraft version exactly. Do not reuse a 1.20.1 dependency file on 1.21.1 or 26.1.
- RebornEnergy must be embedded only on Fabric. Exclude Fabric API from the nested jar to avoid duplicate mods.
- If RebornEnergy is already provided by another mod, a different nested version can conflict. Keep the embedded version pinned in `gradle.properties`.

### Toolchain and environment

- Gradle 9 requires Java 17 or newer to run. Use the per-branch Gradle JVM from the table.
- Do not use the globally installed Gradle 8.9 for these branches; the wrapper pins the tested version.
- Toolchains may not be auto-detected from non-standard install locations. Add paths in user-level Gradle configuration, never in the repository.
- Windows line endings can break wrapper scripts. Keep `.gitattributes` rules and do not rewrite `gradlew` with CRLF.
- Do not change the wrapper distribution URL without verifying that the new host is reachable from the build environment; this machine's mirror details are in `AGENTS.local.md`.
- Configuration cache is intentionally disabled in `gradle.properties`. The Fabric Loom / IntelliJ devlaunch injector uses an init script and `Task.project` at execution time. Do not re-enable it without testing the IntelliJ run configurations; if re-enabled, do not capture `project` inside `processResources` or `jar` execution closures.
- `modLocalRuntime` dependencies (Jade) resolve from the Modrinth maven repository (`https://api.modrinth.com/maven`, group `maven.modrinth`) and are pinned in `gradle.properties`. They stay out of the release jar.

### Saving and threading

- Never touch the `Level` from `BlockEntity.setRemoved()`. It runs while the chunk is unloading, and `Level.getBlockState(...)` can synchronously load that chunk again, deadlocking the server thread during shutdown (`ChunkMap.processUnloads` -> `ServerChunkCache.getChunk`). Detach neighbours from `Block#onRemove` instead, or let them self-heal on their own tick.
- Solar array scanning must use `ChunkSource.hasChunk(...)` for loaded-chunk checks; `LevelReader.hasChunkAt(...)` is deprecated on 1.20.1.

### Future NeoForge target

- NeoForge energy is not RebornEnergy. Use `IEnergyStorage` and capabilities, and convert units explicitly.
- ModDevGradle 2.x is required for the modern NeoForge/Gradle 9 toolchain. Do not copy the old `1.0.11` setup.
