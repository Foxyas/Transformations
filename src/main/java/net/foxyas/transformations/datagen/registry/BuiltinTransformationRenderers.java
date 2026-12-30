package net.foxyas.transformations.datagen.registry;

import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.renderer.CustomRenderer;
import net.foxyas.transformations.renderer.NoneRenderer;
import net.foxyas.transformations.renderer.SkinChangerRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class BuiltinTransformationRenderers {
    public static final DeferredHolder<TransformationRendererType<?>, TransformationRendererType<NoneRenderer>> NONE =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPE_ENTRIES.register(
                    "none", () -> new TransformationRendererType<>(NoneRenderer.CODEC));
    public static final DeferredHolder<TransformationRendererType<?>, TransformationRendererType<CustomRenderer>> CUSTOM =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPE_ENTRIES.register(
                    "custom", () -> new TransformationRendererType<>(CustomRenderer.CODEC));
    public static final DeferredHolder<TransformationRendererType<?>, TransformationRendererType<SkinChangerRenderer>> SKIN_CHANGER =
            TransformationRegistries.TRANSFORMATION_RENDERER_TYPE_ENTRIES.register(
                    "skin_changer", () -> new TransformationRendererType<>(SkinChangerRenderer.CODEC));

    private BuiltinTransformationRenderers() {}

    public static void register(IEventBus modEventBus) {
        TransformationRegistries.register(modEventBus);
        BuiltinTransformationTypes.register();
    }
}