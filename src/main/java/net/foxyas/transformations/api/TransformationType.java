package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;

import net.foxyas.transformations.registry.TransformationRegistries;

public record TransformationType<T extends Transformation>(Codec<T> codec) {
    public static final Codec<Transformation> CODEC =
            TransformationRegistries.TRANSFORMATION_TYPE_REGISTRY
                    .byNameCodec()
                    .dispatch("type", Transformation::type, TransformationType::codec);
}