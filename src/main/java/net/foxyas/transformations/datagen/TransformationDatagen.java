package net.foxyas.transformations.datagen;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.BasicTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.registry.TransformationRegistries;
import net.foxyas.transformations.renderer.NoneRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

public final class TransformationDatagen {
    private static final ResourceKey<Transformation> EXAMPLE =
            ResourceKey.create(
                    TransformationRegistries.TRANSFORMATIONS,
                    Identifier.fromNamespaceAndPath(Transformations.MODID, "example"));

    private TransformationDatagen() {}

    public static void gather(GatherDataRegistryEntriesEvent event) {
        event.add(TransformationRegistries.TRANSFORMATIONS, context ->
                context.register(EXAMPLE, new BasicTransformation(NoneRenderer.INSTANCE)));
    }
}
