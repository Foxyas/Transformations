package net.foxyas.transformations.datagen;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.BasicTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.renderer.SkinChangerRenderer;
import net.foxyas.transformations.datagen.registry.TransformationRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

import java.util.List;

public final class TransformationDatagen {
    private static final Identifier EXAMPLE_ID =
            Identifier.fromNamespaceAndPath(Transformations.MODID, "skin_changer_example");
    private static final ResourceKey<Transformation> EXAMPLE =
            ResourceKey.create(TransformationRegistries.TRANSFORMATIONS, EXAMPLE_ID);

    private static final SkinChangerRenderer EXAMPLE_RENDERER =
            new SkinChangerRenderer("transformations:entity/example_skin");

    private TransformationDatagen() {}

    public static void gather(GatherDataRegistryEntriesEvent event) {
        event.add(TransformationRegistries.TRANSFORMATIONS, context -> {
            BasicTransformation transformation = new BasicTransformation(EXAMPLE_RENDERER);
            transformation.setTitle(Component.translatable(Transformation.getDescriptionId(EXAMPLE_ID)));
            transformation.setDescriptions(List.of(Component.translatable(Transformation.getDescriptionId(EXAMPLE_ID) + ".description")));
            context.register(EXAMPLE, transformation);
        });
    }
}
