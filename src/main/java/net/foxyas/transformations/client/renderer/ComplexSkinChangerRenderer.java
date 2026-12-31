package net.foxyas.transformations.client.renderer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.transformations.api.TransformationRenderer;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.registry.BuiltinTransformationRenderers;
import net.minecraft.world.entity.player.PlayerSkin;

public record ComplexSkinChangerRenderer(PlayerSkin.Patch patch) implements TransformationRenderer {
    public static final MapCodec<ComplexSkinChangerRenderer> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            PlayerSkin.Patch.MAP_CODEC.forGetter(ComplexSkinChangerRenderer::patch)
    ).apply(instance, ComplexSkinChangerRenderer::new));

    @Override
    public TransformationRendererType<?> type() {
        return BuiltinTransformationRenderers.COMPLEX_SKIN_CHANGER.get();
    }
}