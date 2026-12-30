package net.foxyas.transformations.renderer;

import com.mojang.serialization.MapCodec;

import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.datagen.registry.BuiltinTransformationRenderers;

public enum CustomRenderer implements TransformationRenderer {
    INSTANCE;

    public static final MapCodec<CustomRenderer> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.CUSTOM.get();
    }
}