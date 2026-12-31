package net.foxyas.transformations.client.renderer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.transformations.api.ICustomRenderer;
import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.registry.BuiltinTransformationRenderers;
import net.minecraft.resources.Identifier;

import java.util.Objects;

public class CustomRenderer implements TransformationRenderer, ICustomRenderer {
    public static final MapCodec<CustomRenderer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("model").forGetter(CustomRenderer::model),
            Identifier.CODEC.fieldOf("texture").forGetter(CustomRenderer::texture)
    ).apply(instance, CustomRenderer::new));

    protected final Identifier model;
    protected final Identifier texture;

    public CustomRenderer(Identifier model, Identifier texture) {
        this.model = Objects.requireNonNull(model, "model");
        this.texture = Objects.requireNonNull(texture, "texture");
    }

    public Identifier model() {
        return model;
    }

    public Identifier texture() {
        return texture;
    }

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.CUSTOM.get();
    }
}