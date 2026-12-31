package net.foxyas.transformations.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.foxyas.transformations.client.ModelSwapper;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Shadow
    protected EntityModel<?> model;

    @WrapMethod(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V")
    private void transformations$swapModel(LivingEntityRenderState state, PoseStack poseStack,
            SubmitNodeCollector collector, CameraRenderState camera, Operation<Void> original) {
        EntityModel<?> custom = null;
        if (state instanceof AvatarRenderState) {
            Identifier id = state.getRenderData(ModelSwapper.MODEL_KEY);
            if (id != null) custom = ModelSwapper.MODELS.get(id);
        }

        if (custom == null) {
            original.call(state, poseStack, collector, camera);
            return;
        }

        EntityModel<?> vanilla = model;
        model = custom;
        try {
            original.call(state, poseStack, collector, camera);
        } finally {
            model = vanilla;
        }
    }
}
