package net.foxyas.transformations.client.renderer;

import com.mojang.serialization.MapCodec;

import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.registry.BuiltinTransformationRenderers;

public enum NoneRenderer implements TransformationRenderer {
    INSTANCE;

    public static final MapCodec<NoneRenderer> CODEC = MapCodec.unit(INSTANCE);

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.NONE.get();
    }
}