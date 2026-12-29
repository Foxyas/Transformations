package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;

public interface Transformation {
    Codec<Transformation> CODEC = TransformationType.CODEC;

    TransformationType<? extends Transformation> type();

    TransformationRenderer renderer();
}