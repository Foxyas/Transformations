package net.foxyas.transformations;

import net.foxyas.transformations.api.ProcessTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.client.renderer.ComplexSkinChangerRenderer;
import net.foxyas.transformations.client.renderer.SkinChangerRenderer;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

@Mod(value = Transformations.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = Transformations.MODID, value = Dist.CLIENT)
public class TransformationsClient {
    public TransformationsClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
//        Transformations.LOGGER.info("HELLO FROM CLIENT SETUP");
//        Transformations.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    @SubscribeEvent
    static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(@NonNull T avatar, @NonNull AvatarRenderState renderState) {
                if (renderState.skin == null) {
                    return;
                }

                for (Transformation transformation : ProcessTransformation.getTransformation(avatar)) {
                    if (transformation.getRenderer() instanceof SkinChangerRenderer(Identifier skin, Optional<PlayerModelType> modelType)) {
                        renderState.skin = renderState.skin.with(new PlayerSkin.Patch(
                                Optional.of(new ClientAsset.ResourceTexture(skin)),
                                Optional.empty(),
                                Optional.empty(),
                                modelType));
                    } else if (transformation.getRenderer() instanceof ComplexSkinChangerRenderer(PlayerSkin.Patch patch)) {
                        renderState.skin = renderState.skin.with(patch);
                    }
                }
            }
        });
    }
}
