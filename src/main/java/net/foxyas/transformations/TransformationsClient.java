package net.foxyas.transformations;

import java.util.Optional;

import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.registry.TransformationAttachments;
import net.foxyas.transformations.renderer.SkinChangerRenderer;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.PlayerSkin;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = Transformations.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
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
        Transformations.LOGGER.info("HELLO FROM CLIENT SETUP");
        Transformations.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    @SubscribeEvent
    static void registerRenderStateModifiers(RegisterRenderStateModifiersEvent event) {
        event.registerAvatarEntityModifier(new AvatarRenderStateModifier() {
            @Override
            public <T extends Avatar & ClientAvatarEntity> void accept(T avatar, AvatarRenderState renderState) {
                if (renderState.skin == null) {
                    return;
                }

                for (Transformation transformation : TransformationAttachments.remoteTransformations(avatar)) {
                    if (transformation.renderer() instanceof SkinChangerRenderer skinChanger) {
                        renderState.skin = renderState.skin.with(new PlayerSkin.Patch(
                                Optional.of(new ClientAsset.ResourceTexture(skinChanger.skin())),
                                Optional.empty(),
                                Optional.empty(),
                                skinChanger.modelType()));
                    }
                }
            }
        });
    }
}
