package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.datafixers.util.Pair;

import net.foxyas.transformations.datagen.registry.TransformationRegistries;

public record TransformationType<T extends Transformation>(MapCodec<T> payloadCodec) {
    public static final Codec<Transformation> CODEC =
            TransformationRegistries.TRANSFORMATION_TYPE_REGISTRY
                    .byNameCodec()
                    .dispatch("type", Transformation::type, TransformationType::codec);

    public MapCodec<T> codec() {
        return payloadCodec.dependent(
                TransformationMetadata.CODEC,
                transformation -> Pair.of(transformation.metadata(), TransformationMetadata.CODEC),
                (transformation, metadata) -> {
                    transformation.setMetadata(metadata);
                    return transformation;
                });
    }
}