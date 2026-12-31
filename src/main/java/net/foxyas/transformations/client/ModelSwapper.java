package net.foxyas.transformations.client;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.ICustomRenderer;
import net.foxyas.transformations.api.ProcessTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.api.instance.PlayerTailData;
import net.foxyas.transformations.client.model.PlayerWithTailModel;
import net.foxyas.transformations.client.model.TailModel;
import net.foxyas.transformations.client.model.animate.SpringType;
import net.foxyas.transformations.client.renderer.CustomRenderer;
import net.foxyas.transformations.client.renderer.TailedRenderer;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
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

    /** Render-state copies of the values stored on Player by PlayerTailDataMixin. */
    public static final ContextKey<Float> TAIL_DRAG_AMOUNT_KEY = new ContextKey<>(
            Identifier.fromNamespaceAndPath(Transformations.MODID, "tail_drag_amount"));

    public static final ContextKey<Float> TAIL_VERTICAL_SPRING_KEY = new ContextKey<>(
            Identifier.fromNamespaceAndPath(Transformations.MODID, "tail_vertical_spring"));

    /** Preserves the old fall-flying speed scaling used by CatTailInitAnimator. */
    public static final ContextKey<Float> TAIL_FLYING_SCALE_KEY = new ContextKey<>(
            Identifier.fromNamespaceAndPath(Transformations.MODID, "tail_flying_scale"));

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
        MODELS.put(PlayerWithTailModel.ID, new PlayerWithTailModel(context.bakeLayer(PlayerWithTailModel.LAYER)));
    }

    @SubscribeEvent
    static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(
                    @NonNull T avatar,
                    @NonNull AvatarRenderState renderState
            ) {
                // Always write defaults because render-state instances can be reused.
                renderState.setRenderData(TAIL_DRAG_AMOUNT_KEY, 0.0F);
                renderState.setRenderData(TAIL_VERTICAL_SPRING_KEY, 0.0F);
                renderState.setRenderData(TAIL_FLYING_SCALE_KEY, 1.0F);

                // Snapshot Player-owned animation data into the render state.
                PlayerTailData tailData = (avatar instanceof Player player && player instanceof PlayerTailData data)
                        ? data
                        : null;
                float partialTicks = renderState.partialTick;

                float flyingScale = 1.0F;
                if (avatar instanceof Player player && player.getFallFlyingTicks() > 4) {
                    flyingScale = (float) player.getDeltaMovement().lengthSqr();
                    flyingScale /= 0.2F;
                    flyingScale *= flyingScale * flyingScale;
                }
                renderState.setRenderData(TAIL_FLYING_SCALE_KEY, flyingScale);

                float dragAmount = 0.0F;
                float verticalSpring = 0.0F;

                for (Transformation transformation : ProcessTransformation.getTransformation(avatar)) {
                    if (transformation.getRenderer() instanceof ICustomRenderer renderer) {
                        renderState.setRenderData(MODEL_KEY, renderer.model());

                        renderState.skin = renderState.skin.with(new PlayerSkin.Patch(
                                Optional.of(new ClientAsset.ResourceTexture(renderer.texture())),
                                Optional.empty(),
                                Optional.empty(),
                                Optional.empty()));

                        if (renderer instanceof TailedRenderer tailed && tailData != null) {
                            if (tailed.applyDrag()) {
                                dragAmount = tailData.getTailDragAmount(partialTicks);
                            }
                            if (!tailed.applyFlyingScale()) {
                                renderState.setRenderData(TAIL_FLYING_SCALE_KEY, 1.0F);
                            }
                            for (TailedRenderer.SpringConfig config : tailed.springs()) {
                                float value = tailData.getSimulatedSpring(
                                        config.springType(),
                                        config.direction(),
                                        partialTicks
                                );
                                if (config.direction() == SpringType.Direction.VERTICAL) {
                                    verticalSpring = value;
                                }
                            }
                        }
                    }
                }

                renderState.setRenderData(TAIL_DRAG_AMOUNT_KEY, dragAmount);
                renderState.setRenderData(TAIL_VERTICAL_SPRING_KEY, verticalSpring);
            }
        });
    }
}
