# Development guide

This is a NeoForge mod for Minecraft 26.4.1 using Java 25. When returning after a break, start with the source map in the root README, then use the sections below as the working reference.

## Source map

| Location | Responsibility |
| --- | --- |
| `api/` | Transformation base classes, transformation type/renderer codecs, and `ProcessTransformation` |
| `api/instance/` | Per-entity transformation state |
| `client/` | Client-only renderers, models, and animation |
| `command/` | `/transformation` commands |
| `datagen/` | Data providers, generated transformation entries, and language providers |
| `registry/` | Runtime `DeferredRegister`s, built-in transformation types/renderers, and attachments |
| `mixin/` | Hooks into Minecraft classes that do not expose the required extension point |
| `src/main/resources/` | Hand-authored resources and mod metadata |
| `src/generated/resources/` | Output from `runData`; treat these as generated files |

`Transformations` is intentionally only the mod entry point. Register runtime registries and attachments there; put game-event subscribers in their own classes with `@EventBusSubscriber` and `@SubscribeEvent` instead of manually attaching every listener to an event bus.

## How a transformation is represented

1. A datapack registry entry has a `ResourceKey<Transformation>`.
2. Its JSON `type` selects a registered `TransformationType` and therefore its dynamic `MapCodec`.
3. Optional `title` and `description` metadata are common to every transformation type. If omitted, the title uses `transformation.<namespace>.<path>` and the description uses that key plus `.description`.
4. A transformation's renderer is client-facing data. The client renderer reads it from `Transformation.getRenderer()` and decides how to render the entity.
5. `ProcessTransformation` sets, adds, removes, and reads transformations attached to a living entity. Keep gameplay changes on the server.

The built-in type `visual` contains a renderer. `visual_with_attributes` combines a renderer with attribute changes. `attributes` contains attribute changes without a visual renderer. Attribute base values are restored when the transformation is removed; transient modifiers are removed with it.

## Add a transformation type

Create a transformation class with a `MapCodec` that describes its own type-specific fields, and return its registered `TransformationType` from `type()`. Add that type to `BuiltinTransformationTypes` (or your own type registration class) using `TransformationTypes.register("id", YourTransformation.CODEC)`.

Keep common fields such as title and description out of the subtype codec: the dynamic transformation codec wraps every subtype codec with those fields.

## Add a renderer

Implement `TransformationRenderer`, define a `MapCodec` for the renderer data, register its type in `BuiltinTransformationRenderers` (or a corresponding renderer registration class), and handle it from client-only code. Do not reference client classes from common/server classes.

Use the existing client renderer and mixin implementations as examples. Prefer render-state modifiers and NeoForge render events when they provide the required hook; use a mixin only when no suitable event or extension point exists.

## Generate transformation entries from Java

`TransformationEntry` builds one transformation factory and its optional translation components. `DatapackRegistryBuilder` gathers entries for one datapack registry and exposes a vanilla `SingleRegistryBootstrap`.

```java
ResourceKey<Transformation> key = ResourceKey.create(
        TransformationRegistries.TRANSFORMATIONS,
        Identifier.fromNamespaceAndPath(MOD_ID, "example"));

var transformations = DatapackRegistryBuilder.<Transformation>create(
                TransformationRegistries.TRANSFORMATIONS)
        .add(key, TransformationEntry.builder(
                        key, () -> new VisualTransformation(myRenderer))
                .title(Component.translatable("transformation.examplemod.example"))
                .description(Component.translatable("transformation.examplemod.example.description"))
                .build())
        .build();

event.add(TransformationRegistries.TRANSFORMATIONS, transformations);
```

Factories should return a new instance each time. If title or descriptions are omitted, the fallback translation keys are used. Register those fallback keys from a language provider.

## Generate entries for multiple registries

`DatapackRegistrySetBuilder` groups ordinary vanilla `SingleRegistryBootstrap`s into a `MultiRegistryBootstrap`. Use this when related generated entries need multiple registry contexts or when you want to keep several registry bootstraps together:

```java
event.add(new DatapackRegistrySetBuilder()
        .add(TransformationRegistries.TRANSFORMATIONS, transformationsBootstrap)
        .add(Registries.CONFIGURED_FEATURE, context -> {
            // context.register(key, configuredFeature);
        }));
```

This remains NeoForge/Minecraft's datapack-registry pipeline; it does not create another runtime registry system. A custom datapack registry must first be declared during `NewDatapackRegistryEvent`. Static registries such as transformation types and renderer types are runtime registries and stay registered through `DeferredRegister` in `registry/`; do not try to generate their static entries as datapack JSON.

Register the data-generation event subscribers in `datagen/GatherData`. The transformation bootstrap is generated through `GatherDataRegistryEntriesEvent`; language/resource providers are registered with the matching `GatherDataEvent` side.

## Run and inspect datagen

Run:

```shell
./gradlew runData
```

Check `src/generated/resources/data/<namespace>/transformation/` for the generated transformation JSON and `src/generated/resources/assets/<namespace>/lang/` for language files. Keep example entries and their translations together in the datagen and language-provider code so they do not drift apart.

## Useful commands

```shell
./gradlew compileJava
./gradlew build
./gradlew runClient
./gradlew runData
```

For Windows, use `gradlew.bat` instead of `./gradlew`.
