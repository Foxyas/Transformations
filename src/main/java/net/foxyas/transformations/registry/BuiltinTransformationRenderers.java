package net.foxyas.transformations.registry;

import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.client.renderer.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class BuiltinTransformationRenderers {
    public static final DeferredHolder<TransformationRendererType<?>, TransformationRendererType<NoneRenderer>> NONE =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPES.register(
                    "none", () -> new TransformationRendererType<>(NoneRenderer.CODEC));

    public static final DeferredHolder<TransformationRendererType<?>, TransformationRendererType<TailedRenderer>> TAILED =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPES.register(
                    "custom_tailed", () -> new TransformationRendererType<>(TailedRenderer.CODEC));

    public static final DeferredHolder<TransformationRendererType<?>, TransformationRendererType<CustomRenderer>> CUSTOM =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPES.register(
                    "custom", () -> new TransformationRendererType<>(CustomRenderer.CODEC));

    public static final DeferredHolder<TransformationRendererType<?>, TransformationRendererType<SkinChangerRenderer>> SKIN_CHANGER =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPES.register(
                    "skin_changer", () -> new TransformationRendererType<>(SkinChangerRenderer.CODEC));

    public static final DeferredHolder<TransformationRendererType<?>, TransformationRendererType<ComplexSkinChangerRenderer>> COMPLEX_SKIN_CHANGER =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPES.register(
                    "skin_changer_advanced", () -> new TransformationRendererType<>(ComplexSkinChangerRenderer.CODEC));

    private BuiltinTransformationRenderers() {
    }

    public static void register(IEventBus modEventBus) {
        TransformationRegistries.register(modEventBus);
        BuiltinTransformationTypes.register();
    }
}