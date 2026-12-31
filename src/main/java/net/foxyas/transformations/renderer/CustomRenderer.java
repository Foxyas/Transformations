package net.foxyas.transformations.renderer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.registry.BuiltinTransformationRenderers;
import net.minecraft.resources.Identifier;

public record CustomRenderer(Identifier model, Identifier texture) implements TransformationRenderer {
    public static final MapCodec<CustomRenderer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("model").forGetter(CustomRenderer::model),
            Identifier.CODEC.fieldOf("texture").forGetter(CustomRenderer::texture)
    ).apply(instance, CustomRenderer::new));

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.CUSTOM.get();
    }
}
