package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.foxyas.transformations.datagen.registry.TransformationRegistries;

public record TransformationRendererType<T extends TransformationRenderer>(MapCodec<T> codec) {
    public static final Codec<TransformationRenderer> CODEC =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPE_REGISTRY
                    .byNameCodec()
                    .dispatch("type", TransformationRenderer::type, TransformationRendererType::codec);
}