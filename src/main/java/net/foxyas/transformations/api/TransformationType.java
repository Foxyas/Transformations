package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.foxyas.transformations.datagen.registry.TransformationRegistries;

public record TransformationType<T extends Transformation>(MapCodec<T> codec) {
    public static final Codec<Transformation> CODEC =
            TransformationRegistries.TRANSFORMATION_TYPE_REGISTRY
                    .byNameCodec()
                    .dispatch("type", Transformation::type, TransformationType::codec);
}