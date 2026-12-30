package net.foxyas.transformations.renderer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.registry.BuiltinTransformationRenderers;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;

import java.util.Locale;
import java.util.Optional;

public record SkinChangerRenderer(Identifier skin, Optional<PlayerModelType> modelType) implements TransformationRenderer {
    public static final MapCodec<SkinChangerRenderer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Identifier.CODEC.fieldOf("skin").forGetter(SkinChangerRenderer::skin),
            PlayerModelType.CODEC.optionalFieldOf("modeltype").forGetter(SkinChangerRenderer::modelType)
    ).apply(instance, SkinChangerRenderer::new));

    public SkinChangerRenderer(String skin) {
        this(Identifier.parse(skin), Optional.empty());
    }

    public SkinChangerRenderer(String skin, String modelType) {
        this(Identifier.parse(skin), Optional.of(parseModelType(modelType)));
    }

    private static PlayerModelType parseModelType(String modelType) {
        return switch (modelType.toLowerCase(Locale.ROOT)) {
            case "slim" -> PlayerModelType.SLIM;
            case "wide" -> PlayerModelType.WIDE;
            default -> throw new IllegalArgumentException("Unknown player model type: " + modelType);
        };
    }

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.SKIN_CHANGER.get();
    }
}