package net.foxyas.transformations.client.model.animate.tail;

import net.foxyas.transformations.client.ModelSwapper;
import net.foxyas.transformations.client.model.animate.HumanoidAnimator;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class CatTailInitAnimator<
        S extends AvatarRenderState,
        M extends HumanoidModel<S>
        > extends AbstractTailAnimator<S, M> {

    public static final float SWAY_RATE = 0.33333334F * 0.25F;
    public static final float SWAY_SCALE = 0.05F;

    public CatTailInitAnimator(ModelPart tail, List<ModelPart> tailJoints) {
        super(tail, tailJoints);
    }

    @Override
    public HumanoidAnimator.AnimateStage preferredStage() {
        return HumanoidAnimator.AnimateStage.INIT;
    }

    @Override
    public void setupAnim(
            @NonNull S state,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        // Copied from PlayerTailData into AvatarRenderState by ModelSwapper.
        float flyingScale = getRenderData(
                state,
                ModelSwapper.TAIL_FLYING_SCALE_KEY,
                1.0F
        );

        float tailDrag = getRenderData(
                state,
                ModelSwapper.TAIL_DRAG_AMOUNT_KEY,
                0.0F
        );

        float verticalDrag = getRenderData(
                state,
                ModelSwapper.TAIL_VERTICAL_SPRING_KEY,
                0.0F
        ) * 0.4F;

        tail.xRot = 0.0F;
        tail.zRot = 0.0F;

        float tailSway = SWAY_SCALE * Mth.cos(
                ageInTicks * SWAY_RATE + (Mth.PI / 3.0F) * 0.75F
        );

        float tailBalance = Mth.cos(limbSwing * 0.6662F)
                * 0.125F
                * limbSwingAmount
                / Math.max(1.0F, flyingScale);

        tail.yRot = Mth.lerp(limbSwingAmount, tailSway, tailBalance)
                + tailDrag * 0.75F;

        float offset = 0.0F;
        float rotation = Mth.DEG_TO_RAD * 35.0F;

        for (ModelPart joint : tailJoints) {
            joint.yRot = Mth.lerp(
                    limbSwingAmount,
                    SWAY_SCALE * Mth.cos(
                            ageInTicks * SWAY_RATE - (Mth.PI / 3.0F) * offset
                    ),
                    0.0F
            ) + tailDrag * 0.75F;

            joint.xRot = Mth.lerp(
                    limbSwingAmount,
                    rotation - verticalDrag * 0.2F,
                    -verticalDrag
            );

            offset += 0.75F;
            rotation *= 0.5F;
        }
    }

    private static float getRenderData(
            AvatarRenderState state,
            net.minecraft.util.context.ContextKey<Float> key,
            float fallback
    ) {
        Float value = state.getRenderData(key);
        return value != null ? value : fallback;
    }
}
