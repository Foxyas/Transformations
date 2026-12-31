
package net.foxyas.transformations.datagen;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.*;
import net.foxyas.transformations.client.model.animate.SpringType;
import net.foxyas.transformations.registry.TransformationRegistries;
import net.foxyas.transformations.renderer.CustomRenderer;
import net.foxyas.transformations.renderer.SkinChangerRenderer;
import net.foxyas.transformations.renderer.TailedRenderer;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import org.jspecify.annotations.NonNull;

import java.util.*;
import java.util.function.Supplier;

//import net.minecraft.core.SingleRegistryBootstrap;

public final class TransformationsProvider implements SingleRegistryBootstrap<Transformation> {

    private static final Identifier EXAMPLE_ID =
            Identifier.fromNamespaceAndPath(Transformations.MODID, "skin_changer_example");

    private static final ResourceKey<Transformation> EXAMPLE =
            ResourceKey.create(TransformationRegistries.TRANSFORMATIONS, EXAMPLE_ID);

    private static final Identifier ATTRIBUTE_EXAMPLE_ID =
            Identifier.fromNamespaceAndPath(Transformations.MODID, "skin_changer_with_attributes_example");

    private static final Identifier PLAYER_MODEL_EXAMPLE_ID =
            Identifier.fromNamespaceAndPath(Transformations.MODID, "player_model_example");

    private static final ResourceKey<Transformation> ATTRIBUTE_EXAMPLE =
            ResourceKey.create(TransformationRegistries.TRANSFORMATIONS, ATTRIBUTE_EXAMPLE_ID);

    private static final ResourceKey<Transformation> PLAYER_MODEL_EXAMPLE =
            ResourceKey.create(TransformationRegistries.TRANSFORMATIONS, PLAYER_MODEL_EXAMPLE_ID);

    private static final SkinChangerRenderer EXAMPLE_RENDERER =
            new SkinChangerRenderer("transformations:entity/example_skin");

    private static final TailedRenderer EXAMPLE_MODEL_RENDERER =
            new TailedRenderer(Identifier.parse("transformations:player_with_tail"),
                    Identifier.parse("transformations:entity/example_skin_model"),
                    List.of(
                            new TailedRenderer.SpringConfig(SpringType.LIGHT_WEAK, SpringType.Direction.VERTICAL)
                    ),
                    true,
                    true
            );

    private final List<Entry> entries;

    private TransformationsProvider(List<Entry> entries) {
        this.entries = List.copyOf(entries);
    }

    // --------------------------------------------------
    // Provider
    // --------------------------------------------------

    @Override
    public void run(@NonNull BootstrapContext<Transformation> context) {
        for (Entry entry : entries) {
            context.register(entry.key, entry.create());
        }
    }

    // --------------------------------------------------
    // NeoForge registration
    // --------------------------------------------------

    public static void gather(GatherDataRegistryEntriesEvent event) {
        event.add(
                TransformationRegistries.TRANSFORMATIONS,
                createDefaultProvider()
        );
    }

    // --------------------------------------------------
    // Default transformations
    // --------------------------------------------------

    private static TransformationsProvider createDefaultProvider() {
        return builder()

                .add(entry(
                        EXAMPLE,
                        () -> new VisualTransformation(EXAMPLE_RENDERER)
                )
                        .title(Component.translatable(
                                Transformation.getDescriptionId(EXAMPLE_ID)
                        ))
                        .description(Component.translatable(
                                Transformation.getDescriptionId(EXAMPLE_ID) + ".description"
                        ))
                        .build())

                .add(entry(
                        ATTRIBUTE_EXAMPLE,
                        () -> new VisualWithAttributeTransformation(
                                EXAMPLE_RENDERER,

                                List.of(
                                        new AttributeModifierData(
                                                Attributes.MAX_HEALTH,
                                                Identifier.fromNamespaceAndPath(
                                                        Transformations.MODID,
                                                        "example_max_health"
                                                ),
                                                4.0,
                                                AttributeModifier.Operation.ADD_VALUE
                                        )
                                ),

                                List.of(
                                        new AttributeBaseValue(
                                                Attributes.MOVEMENT_SPEED,
                                                0.12
                                        )
                                )
                        )
                )
                        .title(Component.translatable(
                                Transformation.getDescriptionId(ATTRIBUTE_EXAMPLE_ID)
                        ))
                        .description(Component.translatable(
                                Transformation.getDescriptionId(ATTRIBUTE_EXAMPLE_ID) + ".description"
                        ))
                        .build())
                .add(entry(
                        PLAYER_MODEL_EXAMPLE,
                        () -> new VisualWithAttributeTransformation(
                                EXAMPLE_MODEL_RENDERER,
                                List.of(
                                        new AttributeModifierData(
                                                Attributes.MAX_HEALTH,
                                                Identifier.fromNamespaceAndPath(
                                                        Transformations.MODID,
                                                        "example_max_health"
                                                ),
                                                4.0,
                                                AttributeModifier.Operation.ADD_VALUE
                                        )
                                ),

                                List.of(
                                        new AttributeBaseValue(
                                                Attributes.MOVEMENT_SPEED,
                                                0.12
                                        )
                                )
                        )
                )
                        .title(Component.translatable(
                                Transformation.getDescriptionId(PLAYER_MODEL_EXAMPLE_ID)
                        ))
                        .description(Component.translatable(
                                Transformation.getDescriptionId(PLAYER_MODEL_EXAMPLE_ID) + ".description"
                        ))
                        .build())

                .build();
    }

    // --------------------------------------------------
    // Provider Builder
    // --------------------------------------------------

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {

        private final List<Entry> entries = new ArrayList<>();

        private Builder() {
        }

        public Builder add(Entry entry) {
            entries.add(Objects.requireNonNull(entry));
            return this;
        }

        public TransformationsProvider build() {
            Set<ResourceKey<Transformation>> registeredKeys = new HashSet<>();

            for (Entry entry : entries) {
                if (!registeredKeys.add(entry.key)) {
                    throw new IllegalStateException(
                            "Duplicate transformation key: " + entry.key
                    );
                }
            }

            return new TransformationsProvider(entries);
        }
    }

    // --------------------------------------------------
    // Entry factory
    // --------------------------------------------------

    public static Entry.Builder entry(
            ResourceKey<Transformation> key,
            Supplier<? extends Transformation> factory
    ) {
        return Entry.builder(key, factory);
    }

    // --------------------------------------------------
    // Transformation Entry
    // --------------------------------------------------

    public static final class Entry {

        private final ResourceKey<Transformation> key;
        private final Supplier<? extends Transformation> factory;
        private final Component title;
        private final List<Component> descriptions;

        private Entry(
                ResourceKey<Transformation> key,
                Supplier<? extends Transformation> factory,
                Component title,
                List<Component> descriptions
        ) {
            this.key = Objects.requireNonNull(key);
            this.factory = Objects.requireNonNull(factory);
            this.title = Objects.requireNonNull(title);
            this.descriptions = List.copyOf(descriptions);
        }

        private Transformation create() {
            Transformation transformation = Objects.requireNonNull(
                    factory.get(),
                    "Transformation factory returned null: " + key
            );

            transformation.setTitle(title);
            transformation.setDescriptions(descriptions);

            return transformation;
        }

        public static Builder builder(
                ResourceKey<Transformation> key,
                Supplier<? extends Transformation> factory
        ) {
            return new Builder(key, factory);
        }

        // --------------------------------------------------
        // Entry Builder
        // --------------------------------------------------

        public static final class Builder {

            private final ResourceKey<Transformation> key;
            private final Supplier<? extends Transformation> factory;

            private Component title;
            private final List<Component> descriptions = new ArrayList<>();

            private Builder(
                    ResourceKey<Transformation> key,
                    Supplier<? extends Transformation> factory
            ) {
                this.key = Objects.requireNonNull(key);
                this.factory = Objects.requireNonNull(factory);
            }

            public Builder title(Component title) {
                this.title = Objects.requireNonNull(title);
                return this;
            }

            public Builder description(Component description) {
                descriptions.add(Objects.requireNonNull(description));
                return this;
            }

            public Builder descriptions(Collection<? extends Component> descriptions) {
                this.descriptions.clear();
                this.descriptions.addAll(descriptions);
                return this;
            }

            public Entry build() {
                return new Entry(
                        key,
                        factory,
                        title,
                        descriptions
                );
            }
        }
    }
}
