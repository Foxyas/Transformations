package net.foxyas.transformations.datagen;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.AttributeBaseValue;
import net.foxyas.transformations.api.AttributeModifierData;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.api.VisualTransformation;
import net.foxyas.transformations.api.VisualWithAttributeTransformation;
import net.foxyas.transformations.registry.TransformationRegistries;
import net.foxyas.transformations.renderer.SkinChangerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

import java.util.List;

public final class TransformationsProvider {
    private static final Identifier EXAMPLE_ID =
            Identifier.fromNamespaceAndPath(Transformations.MODID, "skin_changer_example");
    private static final ResourceKey<Transformation> EXAMPLE =
            ResourceKey.create(TransformationRegistries.TRANSFORMATIONS, EXAMPLE_ID);

    private static final Identifier ATTRIBUTE_EXAMPLE_ID =
            Identifier.fromNamespaceAndPath(Transformations.MODID, "skin_changer_with_attributes_example");
    private static final ResourceKey<Transformation> ATTRIBUTE_EXAMPLE =
            ResourceKey.create(TransformationRegistries.TRANSFORMATIONS, ATTRIBUTE_EXAMPLE_ID);

    private static final SkinChangerRenderer EXAMPLE_RENDERER =
            new SkinChangerRenderer("transformations:entity/example_skin");

    private TransformationsProvider() {}

    public static void gather(GatherDataRegistryEntriesEvent event) {
        event.add(TransformationRegistries.TRANSFORMATIONS, context -> {
            VisualTransformation transformation = new VisualTransformation(EXAMPLE_RENDERER);
            transformation.setTitle(Component.translatable(Transformation.getDescriptionId(EXAMPLE_ID)));
            transformation.setDescriptions(List.of(Component.translatable(Transformation.getDescriptionId(EXAMPLE_ID) + ".description")));
            context.register(EXAMPLE, transformation);
        });

        event.add(TransformationRegistries.TRANSFORMATIONS, context -> {
            List<AttributeModifierData> modifiers = List.of(
                    new AttributeModifierData(
                            Attributes.MAX_HEALTH,
                            Identifier.fromNamespaceAndPath(Transformations.MODID, "example_max_health"),
                            4.0,
                            AttributeModifier.Operation.ADD_VALUE
                    )
            );
            List<AttributeBaseValue> baseValues = List.of(
                    new AttributeBaseValue(Attributes.MOVEMENT_SPEED, 0.12)
            );

            VisualWithAttributeTransformation transformation =
                    new VisualWithAttributeTransformation(EXAMPLE_RENDERER, modifiers, baseValues);
            transformation.setTitle(Component.translatable(Transformation.getDescriptionId(ATTRIBUTE_EXAMPLE_ID)));
            transformation.setDescriptions(List.of(
                    Component.translatable(Transformation.getDescriptionId(ATTRIBUTE_EXAMPLE_ID) + ".description")
            ));
            context.register(ATTRIBUTE_EXAMPLE, transformation);
        });
    }
}