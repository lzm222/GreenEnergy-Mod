# GreenEnergy Roadmap

Current milestone: solar power and the hydrogen chain (fluid, tank, electrolyzer, generator) complete on Fabric 1.20.1 and ported to the 1.21.1 Fabric + NeoForge branch. Next: geothermal.

## Completed

- [x] Solar panel + block entity on Fabric 1.20.1
- [x] Solar array controller with horizontal arrays up to 64 panels
- [x] Solar panel and array controller recipes with recipe advancements
- [x] Game tests for solar generation (energy push, array shape, day/weather multipliers, sky light)
- [x] Hydrogen fluid, storage tank, electrolyzer, and hydrogen generator with recipes and recipe advancements
- [x] Game tests for hydrogen storage, electrolysis, and generation

## Planned content

- [ ] In-world fluid rendering for the hydrogen tank (block entity renderer)
- [ ] Geothermal probe / heat source detection
- [ ] Geothermal generator
- [ ] Solar panel tiers and upgrades
- [ ] Night-time or dimension-specific solar behavior, if designed
- [ ] Recipes, loot tables, tags, advancements
- [ ] Custom creative tab
- [ ] Config options
- [ ] Energy display / GUI
- [x] Jade tooltip for stored energy and fluid (Jade built-in providers)
- [ ] Optional TOP integration

## Ports and infrastructure

- [x] 1.21.1 Fabric + NeoForge branch (shared `common/` sources, Fabric Loom + ModDevGradle, Fabric GameTests ported; no Architectury API)
- [ ] NeoForge GameTests on the 1.21.1 branch
- [ ] 26.1.2 Architectury branch for Fabric + NeoForge
- [ ] Automated builds for each branch and loader
- [ ] Integration test for server shutdown and chunk unloading

## Not planned

These are out of scope unless the user explicitly changes the scope:

- Wind power
- Hydro power
- Nuclear power
