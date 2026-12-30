package net.foxyas.transformations.datagen.registry;

import com.mojang.serialization.MapCodec;

import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class TransformationRendererTypes {
    private TransformationRendererTypes() {}

    public static <T extends TransformationRenderer> DeferredHolder<TransformationRendererType<?>, TransformationRendererType<T>> register(
            String name, MapCodec<T> codec) {
        return TransformationRegistries.TRANSFORMATION_RENDERER_TYPE_ENTRIES.register(
                name, () -> new TransformationRendererType<>(codec));
    }
}
