# Trident Compound

Libraries for Minecraft **26.3**, NeoForge **26.3.0.119** and Java **25**.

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

## Mod drops

Implement `IModDrop` and annotate the class with `@RegisterDrop(requiredMod = "fusion", clientOnly = true)` to load it only on clients with Fusion installed.

Create one `ModDrops` instance per mod. Call `load()` during construction, `commonSetup()` during common setup and `clientSetup()` during client setup.

## Mod drops

Implement `IModDrop` and annotate the class with `@RegisterDrop(requiredMod = "fusion", clientOnly = true)` to load it only on clients with Fusion installed.

Create one `ModDrops` instance per mod. Call `load()` during construction, `commonSetup()` during common setup and `clientSetup()` during client setup.

## License

Apache License 2.0. See [LICENSE](LICENSE).

## Composable UI

- [Getting started](https://github.com/TridentMC/Compound/wiki/Composable-UI)
- [Consumer API](https://github.com/TridentMC/Compound/wiki/Composable-UI-API)
- [Layout and custom elements](https://github.com/TridentMC/Compound/wiki/Composable-UI-Reference)
- [Migration from 1.x](https://github.com/TridentMC/Compound/wiki/Composable-UI-Migration)
