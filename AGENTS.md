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
- Solar power (panel, array controller, recipes, game tests) and the hydrogen chain (fluid, tank, electrolyzer, generator, recipes, game tests) are complete for Fabric 1.20.1 and ported to the 1.21.1 Fabric + NeoForge branch. Further content and the next generation type (geothermal) are tracked in `TODO.md`.

## Branch and target matrix

| Branch | Minecraft | Loaders | Status |
|---|---|---|---|
| `main` | `1.20.1` | Fabric | Active, first target |
| `1.21.1` | `1.21.1` | Fabric + NeoForge | LTS, active port |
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

This branch (`1.21.1` = Fabric + NeoForge):

```powershell
.\gradlew.bat :fabric:build :neoforge:build
.\gradlew.bat :fabric:runGameTest
.\gradlew.bat :fabric:runClient
.\gradlew.bat :neoforge:runClient
.\gradlew.bat :neoforge:runServer
.\gradlew.bat --stop
```

The 1.20.1 `main` branch keeps the single-project commands (`build`, `runGameTest`, `runClient`, `runServer`).

## Repository layout

This branch is a shared-source multi-loader project. It uses plain Fabric Loom (remap) in `fabric/` and ModDevGradle 2 in `neoforge/`, with the shared Java and resource trees mounted as extra source dirs in both. Architectury Loom/API is not used; the loader boundary is the small `platform/Platform` and `platform/Registrar` SPI in common.

- `common/src/main/java/io/github/lzm222/mc/greenenergy/` - shared blocks, items, block entities, energy/fluid models, recipes glue. Must not import Fabric API, RebornEnergy, or NeoForge classes.
- `common/src/main/resources/` - shared assets and data in 1.21.1 layout (`recipe/`, `advancement/`, `loot_table/`, `tags/block/`).
- `fabric/` - Fabric entrypoint, RebornEnergy SIDED wrappers, Transfer API fluid wrappers, client fluid renderer, `fabric.mod.json`, and Fabric GameTests (`fabric/src/gametest`).
- `neoforge/` - NeoForge `@Mod` entrypoint, `RegisterEvent` registration, `IEnergyStorage`/`IFluidHandler` capabilities, custom `FluidType`, client extensions, `META-INF/neoforge.mods.toml`.
- `TODO.md` - roadmap and deferred work.

## Energy integration

- Common energy code uses `energy/EnergyNode` and `energy/SimpleEnergyBuffer`; machines only talk to `EnergyNode`.
- Fabric uses RebornEnergy: https://github.com/TechReborn/Energy
- RebornEnergy versions: `3.0.0` for 1.20.1, `4.1.0` for 1.21.1, `5.0.0` for 26.1+.
- RebornEnergy is embedded with jar-in-jar on Fabric only. Exclude Fabric API from the nested dependency and do not require players to install it separately.
- Fabric wraps `EnergyNode` in `FabricEnergyStorage` (a `SnapshotParticipant` implementing RebornEnergy `EnergyStorage`) and registers it with `EnergyStorage.SIDED.registerForBlockEntity(...)`.
- NeoForge uses Forge Energy (`IEnergyStorage` / capabilities) and must not depend on RebornEnergy. `NeoForgeEnergyStorage` wraps `EnergyNode` and is registered in `RegisterCapabilitiesEvent` with `Capabilities.EnergyStorage.BLOCK`.
- Energy output to neighbours goes through `Platform.pushEnergy(level, pos, node)` (Fabric: `EnergyStorageUtil.move`; NeoForge: capability `receiveEnergy` with a simulate pass).
- Keep loader-specific energy code out of `common`. Do not import `team.reborn.energy.*` in common or NeoForge code.
- Uncommitted RebornEnergy operations must roll back; `FabricEnergyStorage` snapshots the node amount and only calls `markChanged()` on final commit. Do not mutate storage amounts from the client.

## Energy readout

- Energy readout uses Jade's built-in universal providers instead of mod-specific code. On Fabric Jade shows `EnergyStorage.SIDED` amounts (unit `E`) when the `team_reborn_energy` mod id is loaded, which our jar-in-jar provides; on NeoForge it uses Forge Energy capabilities.
- Jade is optional: it is a dev-only `modLocalRuntime`/`localRuntime` dependency and a metadata recommendation. Never bundle it with `include` or require it in `depends`, and do not add a custom Jade plugin or in-mod readout item unless Jade's built-in view is insufficient.
- Jade queries storages with `direction == null`. Every storage provider must return the full view for a null side, or Jade shows nothing for that block.
- Jade's own tooltips are client-side and not covered by game tests; verify changes with `runClient`.
- Blocks with an energy buffer also expose a vanilla comparator signal (0-15) so redstone can read the fill level without Jade.

## Hydrogen chain

- Hydrogen is a fluid-only resource (`greenenergy:hydrogen`). It has no world block and never flows; the hydrogen bucket is a container for moving fluid and must not place hydrogen in the world. `HydrogenFluid`/bucket classes are loader-specific because NeoForge fluids require a `FluidType`.
- Common fluid unit is Fabric droplets (`FluidUnits.BUCKET = 81000`). NeoForge works in millibuckets: `NeoForgeFluidHandler` converts 81 droplets per mB at the capability boundary (1000 mB per bucket). Do not import Fabric `FluidConstants` in common.
- `fluid/FluidBuffer` is a loader-independent single-fluid buffer persisted with `writeToTag`/`readFromTag` (fluid id string + amount). Block entities implement `FluidHolder` and return `FluidPort(buffer, canInsert, canExtract)` entries; machine internals use `insert`/`extract`/`addInternal`/`removeInternal`.
- Hydrogen tank: 8 buckets, hydrogen only, insert and extract allowed.
- Electrolyzer: 1 bucket of water + 4000 E becomes 1 bucket of hydrogen over 100 ticks (40 E/t, 810 droplets/t). Internal tanks hold 1 bucket of water and 1 bucket of hydrogen; the energy buffer holds 4000 E and is insert-only. Ports accept water insertion and hydrogen extraction, never the reverse.
- Hydrogen generator: 1 bucket of hydrogen becomes 3000 E over 100 ticks (30 E/t, 810 droplets/t). Internal tank holds 1 bucket and is insert-only; the energy buffer holds 10000 E and outputs up to 100 E/t. The electrolyzer to generator loop is deliberately lossy (25%); keep `GENERATION_PER_BUCKET < ENERGY_PER_BUCKET`.
- Storage providers ignore direction and must also return the full storage for `direction == null` (Jade). The electrolyzer exposes energy and fluid on all sides.
- Bucket interaction goes through `BucketInteraction` and `Platform.useFluidContainer`: Fabric calls `FluidStorageUtil.interactWithFluidStorage` on a Transfer API view; NeoForge handles buckets directly against `FluidHolder` ports. Client-side prediction consumes the click for `BucketItem` in hand so bucket item use cannot place fluid into the world.
- Client-side rendering: Fabric registers `FluidRenderHandlerRegistry` with `SimpleFluidRenderHandler`; NeoForge registers `IClientFluidTypeExtensions` in `RegisterClientExtensionsEvent` with the `greenenergy:block/hydrogen_still` / `hydrogen_flow` sprites. Jade's fluid bar and future tank renderers depend on this; there is no in-world tank renderer yet.
- Fabric Transfer API fluid classes are `@ApiStatus.Experimental`; loader-specific storage stays in `fabric/` or `neoforge/`.

## Solar arrays

- Only a `greenenergy:solar_array_controller` creates an array. Panels without a controller keep their standalone behavior.
- Arrays stop at `64` panels. Extra panels remain standalone.
- The controller owns the shared energy pool and is the only block that outputs array energy.
- Managed panels store the controller position in NBT and skip standalone generation/output.
- Breaking the controller discards the array's stored energy.
- Blocked panels still count toward capacity and maximum output, but they do not generate.

## 1.21.1 build facts

- Minecraft: `1.21.1`
- Fabric module: `net.fabricmc.fabric-loom-remap` `1.15.2`, Fabric Loader `0.20.1`, Fabric API `0.116.15+1.21.1`, RebornEnergy `4.1.0` (jar-in-jar)
- NeoForge module: ModDevGradle `2.0.142`, NeoForge `21.1.242`
- Mappings: official Mojang mappings via `loom.officialMojangMappings()` (Loom hashes the mappings itself; NeoForge uses official mappings too). Do not use Yarn mappings.
- Java compile target: 21.

## Tests

- `.\gradlew.bat :fabric:runGameTest` runs the Fabric GameTests from `fabric/src/gametest` against a headless dedicated server. It exits non-zero on failure and writes a JUnit XML report to `fabric/build/gametest/greenenergy.xml`.
- The game test mod (`greenenergy-gametest`) is a separate source set, uses `fabric/run-gametest/`, and is never packaged into the release jar. For the behaviour it covers, the tests are the source of truth (including recipe, advancement, and loot table loading and 1.21.1 data pack layout).
- Every game test class must also be listed in the `fabric-gametest` entrypoints of `fabric/src/gametest/resources/fabric.mod.json`; an unlisted class compiles but never runs.
- NeoForge has no GameTests on this branch yet; its verification is `:neoforge:build` plus a `:neoforge:runServer` smoke boot (mod loads and registers content).
- Not covered by tests: server shutdown and chunk unloading, client rendering and Jade tooltips, NeoForge runtime behaviour beyond boot, branch and toolchain rules.

## Known pitfalls

### 1.21.1 API and data changes

- `BlockBehaviour.useItemOn(ItemStack, BlockState, Level, BlockPos, Player, InteractionHand, BlockHitResult)` returns `ItemInteractionResult`; `use(...)` no longer exists for item interactions. `hasAnalogOutputSignal`/`getAnalogOutputSignal`/`getRenderShape` are protected; our blocks widen them to public so tests can call them.
- `BaseEntityBlock` subclasses must implement `codec()` (`simpleCodec(MyBlock::new)`).
- Block entities use `saveAdditional(CompoundTag, HolderLookup.Provider)` / `loadAdditional(CompoundTag, HolderLookup.Provider)`. Tests use `saveWithoutMetadata(registries)` and `loadWithComponents(tag, registries)`.
- Data pack folders are singular: `data/<ns>/recipe/`, `advancement/`, `loot_table/`, `tags/block/`. Shaped recipe results use `{"id": "...", "count": 1}`.
- `ItemStack.isSameItemSameTags` is now `isSameItemSameComponents`. `ServerAdvancementManager.get(id)` replaces `getAdvancement(id)`, and loot tables are read through `server.reloadableRegistries().getLootTable(ResourceKey)`.
- `ResourceLocation` constructors are private; use `ResourceLocation.fromNamespaceAndPath` / `tryParse` (or `GreenEnergy.id(...)`).

### NeoForge registration and capabilities

- NeoForge keeps registries frozen during mod construction, and `Block`, `Item`, and `Fluid` constructors call `createIntrusiveHolder`. Never create or register these objects in the mod constructor. Create/register them inside `RegisterEvent` (all registries are unfrozen while that event fires) via `GreenEnergyNeoForge.onRegister`.
- `RegisterEvent.register(key, id, supplier)` silently ignores keys other than the event's own registry; dispatch by `event.getRegistryKey()`.
- Capabilities are registered in `RegisterCapabilitiesEvent` (`Capabilities.EnergyStorage.BLOCK`, `Capabilities.FluidHandler.BLOCK`). The capability adapter boundary converts energy unchanged (E) and fluids between 81 droplets and 1 mB.
- Custom fluids on NeoForge need a registered `FluidType` (`NeoForgeRegistries.FLUID_TYPES`) and an override of `Fluid.getFluidType()`. `@EventBusSubscriber.bus` is ignored and deprecated on 1.21.1; omit it and choose `Dist` with `value`.
- NeoForge's `BucketItem` has an extra `emptyContents(..., ItemStack)` overload; the hydrogen bucket overrides both to refuse placing fluid in the world.

### Dependencies and packaging

- Fabric API versions must match the Minecraft version exactly. Do not reuse a 1.20.1 dependency file on 1.21.1 or 26.1.
- RebornEnergy must be embedded only on Fabric. Exclude Fabric API from the nested jar to avoid duplicate mods.
- If RebornEnergy is already provided by another mod, a different nested version can conflict. Keep the embedded version pinned in `gradle.properties`.
- Fabric Loom `1.16.3` requires Gradle 9.4; this branch pins Gradle 9.2.1 and therefore uses Loom `1.15.2`. Do not bump Loom without bumping the wrapper (and the toolchain table).
- The 9.2.1 wrapper URL points at the Aliyun mirror because the Tencent 9.2.1 archive was invalid here; keep `validateDistributionUrl=false` only as on `main` and re-verify any mirror change.

### Toolchain and environment

- Gradle 9 requires Java 17 or newer to run. Use the per-branch Gradle JVM from the table.
- Do not use the globally installed Gradle 8.9 for these branches; the wrapper pins the tested version.
- Toolchains may not be auto-detected from non-standard install locations. Add paths in user-level Gradle configuration, never in the repository.
- Windows line endings can break wrapper scripts. Keep `.gitattributes` rules and do not rewrite `gradlew` with CRLF.
- Configuration cache is intentionally disabled in `gradle.properties`. The Fabric Loom / IntelliJ devlaunch injector uses an init script and `Task.project` at execution time. Do not re-enable it without testing the IntelliJ run configurations; if re-enabled, do not capture `project` inside `processResources` or `jar` execution closures.
- Optional display mods resolve from the Modrinth maven repository (`https://api.modrinth.com/maven`, group `maven.modrinth`) and are pinned in `gradle.properties`. They stay out of the release jars.

### Saving and threading

- Never touch the `Level` from `BlockEntity.setRemoved()`. It runs while the chunk is unloading, and `Level.getBlockState(...)` can synchronously load that chunk again, deadlocking the server thread during shutdown (`ChunkMap.processUnloads` -> `ServerChunkCache.getChunk`). Detach neighbours from `Block#onRemove` instead, or let them self-heal on their own tick.
- Solar array scanning must use `ChunkSource.hasChunk(...)` for loaded-chunk checks; `LevelReader.hasChunkAt(...)` is deprecated.
