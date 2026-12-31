package net.foxyas.transformations.client.model;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.client.model.animate.HumanoidAnimator;
import net.foxyas.transformations.client.model.animate.tail.CatTailInitAnimator;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class PlayerWithTailModel extends PlayerModel {
	public static final Identifier ID = Identifier.fromNamespaceAndPath(Transformations.MODID, "player_with_tail");

	public static final ModelLayerLocation LAYER = new ModelLayerLocation(
			Identifier.fromNamespaceAndPath(Transformations.MODID, "player_with_tail"),
			"main"
	);

	private final ModelPart tail;
	private final ModelPart tailPrimary;
	private final ModelPart tailSecondary;
	private final ModelPart tailTertiary;
	private final ModelPart tailQuaternary;
	private final HumanoidAnimator<AvatarRenderState, PlayerModel> animator;

	public PlayerWithTailModel(ModelPart root) {
		super(root, true); // slim == true
		this.tail = this.body.getChild("Tail");
		this.tailPrimary = this.tail.getChild("TailPrimary");
		this.tailSecondary = this.tailPrimary.getChild("TailSecondary");
		this.tailTertiary = this.tailSecondary.getChild("TailTertiary");
		this.tailQuaternary = this.tailTertiary.getChild("TailQuaternary");
		this.animator = HumanoidAnimator.of((PlayerModel) this)
				.addAnimator(new CatTailInitAnimator<>(this.tail, List.of(tailPrimary, tailSecondary, tailTertiary, tailQuaternary)));
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshDefinition = PlayerModel.createMesh(CubeDeformation.NONE, true);
		PartDefinition root = meshDefinition.getRoot();

		PartDefinition body = root.getChild("body");

		PartDefinition tail = body.addOrReplaceChild(
				"Tail",
				CubeListBuilder.create(),
				PartPose.offset(0.0F, 10.0F, 0.0F)
		);

		PartDefinition tailPrimary = tail.addOrReplaceChild(
				"TailPrimary",
				CubeListBuilder.create(),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1309F, 0.0F, 0.0F)
		);

		tailPrimary.addOrReplaceChild(
				"Base_r1",
				CubeListBuilder.create()
						.texOffs(70, 2)
						.addBox(-2.0F, 0.75F, -1.5F, 4.0F, 5.0F, 4.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 1.0908F, 0.0F, 0.0F)
		);

		PartDefinition tailSecondary = tailPrimary.addOrReplaceChild(
				"TailSecondary",
				CubeListBuilder.create(),
				PartPose.offset(0.0F, 1.25F, 4.5F)
		);

		tailSecondary.addOrReplaceChild(
				"Base_r2",
				CubeListBuilder.create()
						.texOffs(66, 11)
						.addBox(-2.5F, -0.45F, -2.5F, 5.0F, 6.0F, 5.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 1.3526F, 0.0F, 0.0F)
		);

		PartDefinition tailTertiary = tailSecondary.addOrReplaceChild(
				"TailTertiary",
				CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.75F, 4.5F)
		);

		tailTertiary.addOrReplaceChild(
				"Base_r3",
				CubeListBuilder.create()
						.texOffs(66, 22)
						.addBox(-2.5F, 4.55F, -3.3F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -0.25F, -4.5F, 1.5272F, 0.0F, 0.0F)
		);

		PartDefinition tailQuaternary = tailTertiary.addOrReplaceChild(
				"TailQuaternary",
				CubeListBuilder.create(),
				PartPose.offset(0.0F, 1.0F, 7.5F)
		);

		tailQuaternary.addOrReplaceChild(
				"Base_r4",
				CubeListBuilder.create()
						.texOffs(70, 35)
						.addBox(-2.0F, 5.5F, -3.8F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.15F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -5.5F, 1.7017F, 0.0F, 0.0F)
		);

		return LayerDefinition.create(meshDefinition, 96, 96);
	}

	public HumanoidAnimator<AvatarRenderState, PlayerModel> getAnimator() {
		return animator;
	}

	@Override
	public void setupAnim(@NonNull AvatarRenderState state) {
		super.setupAnim(state);
		this.animator.setupAnim(state);
//		resetTailPose();
//
//		float time = state.ageInTicks * 0.08F;
//		float sway = (float) Math.sin(time) * 0.06F;
//		this.tailPrimary.yRot += sway;
//		this.tailSecondary.yRot += sway * 1.15F;
//		this.tailTertiary.yRot += sway * 1.3F;
//		this.tailQuaternary.yRot += sway * 1.45F;
	}

	private void resetTailPose() {
		this.tail.resetPose();
		this.tailPrimary.resetPose();
		this.tailSecondary.resetPose();
		this.tailTertiary.resetPose();
		this.tailQuaternary.resetPose();
	}
}