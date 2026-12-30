package net.foxyas.transformations.api;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.datagen.registry.BuiltinTransformationTypes;

public record BasicTransformation(TransformationRenderer renderer) implements Transformation {
    public static final MapCodec<BasicTransformation> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TransformationRenderer.CODEC.fieldOf("renderer").forGetter(BasicTransformation::renderer)
    ).apply(instance, BasicTransformation::new));

    @Override
    public TransformationType<?> type() {
        return BuiltinTransformationTypes.BASIC.get();
    }
}
