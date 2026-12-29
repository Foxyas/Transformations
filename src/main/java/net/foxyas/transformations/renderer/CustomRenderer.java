package net.foxyas.transformations.renderer;

import com.mojang.serialization.Codec;

import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.registry.BuiltinTransformationRenderers;

public enum CustomRenderer implements TransformationRenderer {
    INSTANCE;

    public static final Codec<CustomRenderer> CODEC = Codec.unit(INSTANCE);

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.CUSTOM.get();
    }
}