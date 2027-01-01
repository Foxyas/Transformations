# Transformations

NeoForge mod for Minecraft 26.4.1. The source targets Java 25.

## Quick links

- [Returning to development](docs/DEVELOPMENT.md) — project map, transformation lifecycle, renderer and registry guides, and datagen examples.
- [NeoForge documentation](https://docs.neoforged.net/)

## Build and data generation

Run `./gradlew build` to build the mod. On Windows, use `gradlew.bat build`.

Run `./gradlew runData` to generate resources. Generated files are written to `src/generated/resources`.

## Project layout

```text
src/main/java/net/foxyas/transformations/
  api/       Transformation types, renderers, instances, and processing
  client/    Client-only renderers, models, and animation
  command/   In-game transformation commands
  datagen/   Java-backed data providers and builders
  mixin/     Minecraft integration points
  registry/  Runtime registry declarations and built-in entries
```

Keep client-only Minecraft classes under `client/`. Runtime registries live under `registry/`; Java data providers and their builders live under `datagen/`.
