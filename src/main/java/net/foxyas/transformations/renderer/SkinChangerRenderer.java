package net.foxyas.transformations.renderer;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.registry.BuiltinTransformationRenderers;

public record SkinChangerRenderer(String skin, Optional<String> modelType) implements TransformationRenderer {
    public static final MapCodec<SkinChangerRenderer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.STRING.fieldOf("skin").forGetter(SkinChangerRenderer::skin),
            Codec.STRING.optionalFieldOf("modeltype").forGetter(SkinChangerRenderer::modelType)
    ).apply(instance, SkinChangerRenderer::new));

    public SkinChangerRenderer(String skin) {
        this(skin, Optional.empty());
    }

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.SKIN_CHANGER.get();
    }
}