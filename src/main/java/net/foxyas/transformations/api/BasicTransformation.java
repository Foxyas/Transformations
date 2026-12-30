package net.foxyas.transformations.api;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.datagen.registry.BuiltinTransformationTypes;

public class BasicTransformation extends Transformation {
    public static final MapCodec<BasicTransformation> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TransformationRenderer.CODEC.fieldOf("renderer").forGetter(BasicTransformation::renderer)
    ).apply(instance, BasicTransformation::new));

    private final TransformationRenderer renderer;

    public BasicTransformation(TransformationRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public TransformationRenderer renderer() {
        return renderer;
    }

    @Override
    public TransformationType<?> type() {
        return BuiltinTransformationTypes.BASIC.get();
    }
}
