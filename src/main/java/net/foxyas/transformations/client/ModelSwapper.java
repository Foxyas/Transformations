package net.foxyas.transformations.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.ProcessTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.client.model.PlayerWithTailModel;
import net.foxyas.transformations.client.model.TailModel;
import net.foxyas.transformations.renderer.CustomRenderer;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.jspecify.annotations.NonNull;

@EventBusSubscriber(modid = Transformations.MODID, value = Dist.CLIENT)
public final class ModelSwapper {
    public static final ContextKey<Identifier> MODEL_KEY = new ContextKey<>(
            Identifier.fromNamespaceAndPath(Transformations.MODID, "model"));
    public static final Map<Identifier, PlayerModel> MODELS = new HashMap<>();

    private ModelSwapper() {}

    @SubscribeEvent
    static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(TailModel.LAYER, TailModel::createBodyLayer);
        event.registerLayerDefinition(PlayerWithTailModel.LAYER, PlayerWithTailModel::createBodyLayer);
    }

    @SubscribeEvent
    static void createModels(EntityRenderersEvent.AddLayers event) {
        var context = event.getContext();
        MODELS.clear();
        MODELS.put(TailModel.ID, new TailModel(context.bakeLayer(TailModel.LAYER)));
    }

    @SubscribeEvent
    static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(@NonNull T avatar, @NonNull AvatarRenderState renderState) {
                for (Transformation transformation : ProcessTransformation.getTransformation(avatar)) {
                    if (transformation.getRenderer() instanceof CustomRenderer(Identifier model, Identifier texture)) {
                        renderState.setRenderData(MODEL_KEY, model);

                        renderState.skin = renderState.skin.with(new PlayerSkin.Patch(
                                Optional.of(new ClientAsset.ResourceTexture(texture)),
                                Optional.empty(),
                                Optional.empty(),
                                Optional.empty()));
                    }
                }
            }
        });
    }
}
