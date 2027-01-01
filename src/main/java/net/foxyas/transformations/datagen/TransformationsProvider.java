package net.foxyas.transformations.datagen;

import java.util.List;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.AttributeBaseValue;
import net.foxyas.transformations.api.AttributeModifierData;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.api.VisualTransformation;
import net.foxyas.transformations.api.VisualWithAttributeTransformation;
import net.foxyas.transformations.client.model.animate.SpringType;
import net.foxyas.transformations.client.renderer.SkinChangerRenderer;
import net.foxyas.transformations.client.renderer.TailedRenderer;
import net.foxyas.transformations.registry.TransformationRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

public final class TransformationsProvider {
    private static final ResourceKey<Transformation> SKIN_EXAMPLE = key("skin_changer_example");
    private static final ResourceKey<Transformation> ATTRIBUTE_EXAMPLE = key("skin_changer_with_attributes_example");
    private static final ResourceKey<Transformation> PLAYER_MODEL_EXAMPLE = key("player_model_example");

    private TransformationsProvider() {}

    public static void gather(GatherDataRegistryEntriesEvent event) {
        event.add(new DatapackRegistrySetBuilder()
                .add(TransformationRegistries.TRANSFORMATIONS, createTransformations()));
    }

    private static SingleRegistryBootstrap<Transformation> createTransformations() {
        return DatapackRegistryBuilder.<Transformation>create(TransformationRegistries.TRANSFORMATIONS)
                .add(SKIN_EXAMPLE, TransformationEntry.builder(
                                SKIN_EXAMPLE,
                                () -> new VisualTransformation(new SkinChangerRenderer(
                                        id("entity/example_skin").toString())))
                        .title(title(SKIN_EXAMPLE))
                        .description(description(SKIN_EXAMPLE))
                        .build())
                .add(ATTRIBUTE_EXAMPLE, TransformationEntry.builder(
                                ATTRIBUTE_EXAMPLE,
                                () -> new VisualWithAttributeTransformation(
                                        new SkinChangerRenderer(id("entity/example_skin").toString()),
                                        List.of(modifier("attribute_example_max_health", Attributes.MAX_HEALTH, 4.0)),
                                        List.of(new AttributeBaseValue(Attributes.MOVEMENT_SPEED, 0.12))))
                        .title(title(ATTRIBUTE_EXAMPLE))
                        .description(description(ATTRIBUTE_EXAMPLE))
                        .build())
                .add(PLAYER_MODEL_EXAMPLE, TransformationEntry.builder(
                                PLAYER_MODEL_EXAMPLE,
                                () -> new VisualWithAttributeTransformation(
                                        new TailedRenderer(
                                                id("player_with_tail"),
                                                id("entity/example_skin_model"),
                                                List.of(new TailedRenderer.SpringConfig(
                                                        SpringType.LIGHT_WEAK,
                                                        SpringType.Direction.VERTICAL)),
                                                true,
                                                true),
                                        List.of(modifier("example_max_health", Attributes.MAX_HEALTH, 4.0)),
                                        List.of(new AttributeBaseValue(Attributes.MOVEMENT_SPEED, 0.12))))
                        .title(title(PLAYER_MODEL_EXAMPLE))
                        .description(description(PLAYER_MODEL_EXAMPLE))
                        .build())
                .build();
    }

    private static ResourceKey<Transformation> key(String path) {
        return ResourceKey.create(TransformationRegistries.TRANSFORMATIONS, id(path));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Transformations.MODID, path);
    }

    private static Component title(ResourceKey<Transformation> key) {
        return Component.translatable(Transformation.getDescriptionId(key.identifier()));
    }

    private static Component description(ResourceKey<Transformation> key) {
        return Component.translatable(Transformation.getDescriptionId(key.identifier()) + ".description");
    }

    private static AttributeModifierData modifier(
            String id,
            Holder<Attribute> attribute,
            double amount) {
        return new AttributeModifierData(
                attribute,
                Identifier.fromNamespaceAndPath(Transformations.MODID, id),
                amount,
                AttributeModifier.Operation.ADD_VALUE);
    }
}
