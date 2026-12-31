package net.foxyas.transformations.client.model;

import net.foxyas.transformations.Transformations;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public class TailModel extends PlayerModel {
    public static final Identifier ID = Identifier.fromNamespaceAndPath(Transformations.MODID, "tail");
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(ID, "main");

    private final ModelPart tail;
    private final ModelPart tailTip;

    public TailModel(ModelPart root) {
        super(root, false);
        this.tail = root.getChild("body").getChild("tail");
        this.tailTip = tail.getChild("tip");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = PlayerModel.createMesh(CubeDeformation.NONE, false);

        // Child of the body, so it follows crouching and body rotation
        PartDefinition tail = mesh.getRoot().getChild("body").addOrReplaceChild("tail",
                CubeListBuilder.create().texOffs(56, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(0.0F, 10.0F, 2.0F));
        tail.addOrReplaceChild("tip",
                CubeListBuilder.create().texOffs(56, 32).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F),
                PartPose.offset(0.0F, 6.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        super.setupAnim(state);

        float idle = Mth.sin(state.ageInTicks * 0.1F);
        float walk = Mth.cos(state.walkAnimationPos * 0.6662F) * state.walkAnimationSpeed;

        tail.xRot = 0.8F + state.walkAnimationSpeed * 0.3F;
        tail.yRot = 0.0F;
        tail.zRot = idle * 0.15F + walk * 0.4F;
        tailTip.xRot = 0.4F;
        tailTip.zRot = idle * 0.2F;
    }
}
