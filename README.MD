# Trident Compound

Libraries for developing Minecraft mods with NeoForge. Compound is a dependency, not a standalone mod.

This branch targets Minecraft **26.3**, NeoForge **26.3.0.103**, and Java **25**. Build from the repository root with `gradle :build :Molecule:build --max-workers=1 --no-parallel` (ModDevGradle 2.0.147). The library version is set in `properties.gradle`.

## Modules

Use `compound-all`, or select `compound-core`, `compound-drop`, `compound-config`, `compound-network`, and `compound-ui`.

```groovy
repositories {
    maven { url = 'https://repo.tridevmc.com/' }
}

dependencies {
    implementation "com.tridevmc.compound:compound-ui:${compoundVersion}"
}
```

Choose a version published for your Minecraft target. A branch version does not imply that its artifacts have been published. Include the required library modules in your mod's distribution; if shading and relocating, keep all Compound modules under the same relocated package.

For local snapshot consumers, run `gradle :publishToMavenLocal -PversionTag=-SNAPSHOT` and enable `mavenLocal()` in the consuming project.

Molecule is the demo mod in `Molecule/`. It depends on the root Compound project. Run it with `gradle :Molecule:runClient`. Its JAR is a local development artifact; Jenkins archives and publishes only Compound libraries.

Run `gradle test :Molecule:test --max-workers=1 --no-parallel` for headless interaction and layout checks. Visual tests save diagnostic PNGs under `Molecule/build/screenshots/`. They use Java2D and approximate fonts and textures; native Minecraft rendering still requires a separate graphics-backed test environment.

## Mod drops

Implement `IModDrop` and annotate the class with `@RegisterDrop(requiredMod = "fusion", clientOnly = true)` to load it only on clients with Fusion installed.

Create one `ModDrops` instance per mod. Call `load()` during construction, `commonSetup()` during common setup and `clientSetup()` during client setup.

## License

Apache License 2.0. See [LICENSE](LICENSE).

## Composable UI

Version 2.0.0 replaces the legacy UI API. Documentation lives in the [wiki](https://github.com/TridentMC/Compound/wiki/Composable-UI):

- [Getting started](https://github.com/TridentMC/Compound/wiki/Composable-UI)
- [Consumer API](https://github.com/TridentMC/Compound/wiki/Composable-UI-API)
- [Layout and custom elements](https://github.com/TridentMC/Compound/wiki/Composable-UI-Reference)
- [Migration from 1.x](https://github.com/TridentMC/Compound/wiki/Composable-UI-Migration)
