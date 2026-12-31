
package net.foxyas.transformations.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.foxyas.transformations.api.ICustomRenderer;
import net.foxyas.transformations.api.ProcessTransformation;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.client.ModelSwapper;
import net.foxyas.transformations.client.renderer.CustomRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.resources.Identifier;

import com.mojang.blaze3d.vertex.PoseStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {

    @Unique
    private static PlayerModel transformations$getCustomModel() {
        var player = Minecraft.getInstance().player;

        if (player == null)
            return null;

        PlayerModel result = null;

        for (Transformation transformation : ProcessTransformation.getTransformation(player)) {
            if (transformation.getRenderer() instanceof ICustomRenderer customRenderer) {
                PlayerModel customModel = ModelSwapper.MODELS.get(customRenderer.model());

                if (customModel != null)
                    result = customModel;
            }
        }

        return result;
    }

    // --------------------------------------------------
    // Hand model lookup
    // --------------------------------------------------

    @WrapOperation(
            method = "submitHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;getModel()Lnet/minecraft/client/model/EntityModel;"
            )
    )
    private EntityModel<?> transformations$replaceHandModel(
            AvatarRenderer<?> instance,
            Operation<EntityModel<?>> original
    ) {
        PlayerModel model = transformations$getCustomModel();

        return model != null ? model : original.call(instance);
    }

    // --------------------------------------------------
    // Left arm
    // --------------------------------------------------

    @WrapOperation(
            method = "submitLeftHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;submitHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Lnet/minecraft/client/model/geom/ModelPart;Z)V"
            )
    )
    private void transformations$replaceLeftArm(
            AvatarRenderer<?> instance,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            Identifier skinTexture,
            ModelPart arm,
            boolean hasSleeve,
            Operation<Void> original
    ) {
        PlayerModel model = transformations$getCustomModel();

        original.call(
                instance,
                poseStack,
                submitNodeCollector,
                lightCoords,
                skinTexture,
                model != null ? model.leftArm : arm,
                hasSleeve
        );
    }

    // --------------------------------------------------
    // Right arm
    // --------------------------------------------------

    @WrapOperation(
            method = "submitRightHand",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/player/AvatarRenderer;submitHand(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;Lnet/minecraft/client/model/geom/ModelPart;Z)V"
            )
    )
    private void transformations$replaceRightArm(
            AvatarRenderer<?> instance,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            Identifier skinTexture,
            ModelPart arm,
            boolean hasSleeve,
            Operation<Void> original
    ) {
        PlayerModel model = transformations$getCustomModel();

        original.call(
                instance,
                poseStack,
                submitNodeCollector,
                lightCoords,
                skinTexture,
                model != null ? model.rightArm : arm,
                hasSleeve
        );
    }
}
