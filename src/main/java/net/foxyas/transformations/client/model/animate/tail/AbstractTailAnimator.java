package net.foxyas.transformations.client.model.animate.tail;

import net.foxyas.transformations.client.model.animate.HumanoidAnimator;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

import java.util.List;

public abstract class AbstractTailAnimator<
        S extends HumanoidRenderState,
        M extends HumanoidModel<S>
        > extends HumanoidAnimator.Animator<S, M> {

    public final ModelPart tail;
    public final List<ModelPart> tailJoints;

    protected AbstractTailAnimator(ModelPart tail, List<ModelPart> tailJoints) {
        this.tail = tail;
        this.tailJoints = List.copyOf(tailJoints);
    }
}