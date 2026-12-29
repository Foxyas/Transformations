package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;

public interface TransformationRenderer {
    Codec<TransformationRenderer> CODEC = TransformationRendererType.CODEC;

    TransformationRendererType<? extends TransformationRenderer> type();
}