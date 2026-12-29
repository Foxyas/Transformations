package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;

import net.foxyas.transformations.registry.TransformationRegistries;

public record TransformationRendererType<T extends TransformationRenderer>(Codec<T> codec) {
    public static final Codec<TransformationRenderer> CODEC =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPE_REGISTRY
                    .byNameCodec()
                    .dispatch("type", TransformationRenderer::type, TransformationRendererType::codec);
}