package net.foxyas.transformations.client.model.animate;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.Pose;
import org.jspecify.annotations.Nullable;

import java.util.*;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * A reusable animation controller for any Minecraft HumanoidModel and any
 * HumanoidRenderState subtype (AvatarRenderState, ZombieRenderState, etc.).
 * <p>
 * Run the vanilla model's setupAnim(state) first, then run this animator so
 * custom animators can modify the resulting model-part poses.
 */
public class HumanoidAnimator<S extends HumanoidRenderState, M extends HumanoidModel<S>> {

    /**
     * Small adapter for camera integrations. The animator itself no longer
     * depends on Changed's CameraExtender or on a particular camera event.
     */
    public interface CameraAccess {
        void translate(float x, float y, float z);

        void rotate(float pitch, float yaw, float roll);
    }

    @FunctionalInterface
    public interface Float3Consumer {
        void accept(float x, float y, float z);
    }

    public final M entityModel;

    public float hipOffset = -2.0f;
    public float torsoWidth = 5.0f;
    public float forwardOffset = 0.0f;
    public float torsoLength = 12.0f;
    public float armLength = 12.0f;
    public float legLength = 12.0f;
    public float legSpacing = 0.0f;

    /**
     * Vanilla values copied from the render state by setupVariables.
     */
    public HumanoidModel.ArmPose leftArmPose = HumanoidModel.ArmPose.EMPTY;
    public HumanoidModel.ArmPose rightArmPose = HumanoidModel.ArmPose.EMPTY;
    public boolean crouching;
    public boolean riding;
    public boolean young;
    public float attackTime;
    public float swimAmount;

    /**
     * Optional values not represented by every humanoid render state.
     */
    public float flyAmount;
    public float fallFlyingAmount;

    public float partialTicks;
    public float ageLerp;

    private final Map<Integer, Runnable> setupHandsRunnable = new TreeMap<>();
    private final EnumMap<AnimateStage, List<Animator<S, M>>> animators = new EnumMap<>(AnimateStage.class);
    private final EnumMap<AnimateStage, List<CameraAnimator<S, M>>> cameraAnimators = new EnumMap<>(AnimateStage.class);

    public HumanoidAnimator(M entityModel) {
        this.entityModel = Objects.requireNonNull(entityModel, "entityModel");

        Arrays.stream(AnimateStage.values()).forEach(stage -> animators.put(stage, new ArrayList<>()));
        Arrays.stream(AnimateStage.values()).forEach(stage -> cameraAnimators.put(stage, new ArrayList<>()));
    }

    public static <S extends HumanoidRenderState, M extends HumanoidModel<S>> HumanoidAnimator<S, M> of(M entityModel) {
        return new HumanoidAnimator<>(entityModel);
    }

    public float calculateTorsoPositionY() {
        return hipOffset + (12.0f - legLength) + (12.0f - torsoLength);
    }

    public float calculateLegPositionY() {
        return hipOffset + (12.0f - legLength) + 12.0f;
    }

    /**
     * Copies the values shared by vanilla's humanoid render states.
     * <p>
     * Values that are not common to every humanoid (reachOut, flyAmount and
     * grabState) remain configurable by the caller or by an INIT animator.
     */
    public void setupVariables(S state) {
        setupVariables(state, state.partialTick);
    }

    public void setupVariables(S state, float partialTicks) {
        Objects.requireNonNull(state, "state");

        this.partialTicks = partialTicks;
        this.attackTime = state.swingAnimation;
        this.riding = state.isPassenger;
        this.young = state.isBaby;
        this.leftArmPose = state.leftArmPose;
        this.rightArmPose = state.rightArmPose;
        this.crouching = state.isCrouching;
        this.swimAmount = state.swimAmount;
        this.fallFlyingAmount = state.isFallFlying ? 1.0F : 0.0F;

        // These values are not available on every HumanoidRenderState.
        // Clear them each frame so one entity/model cannot leak values to another.
        this.flyAmount = 0.0F;

        // Keep the old slow idle interpolation, using the render state's age.
        float ageAdjusted = state.ageInTicks * 0.33333334F * 0.25F * 0.15F;
        float ageSin = Mth.sin(ageAdjusted * (float) Math.PI * 0.5F);
        float ageCos = Mth.cos(ageAdjusted * (float) Math.PI * 0.5F);
        this.ageLerp = Mth.lerp(
                1.0F - Mth.abs(Mth.positiveModulo(ageAdjusted, 2.0F) - 1.0F),
                ageSin * ageSin * ageSin * ageSin,
                1.0F - ageCos * ageCos * ageCos * ageCos
        );
    }

    public void resetVariables() {
        leftArmPose = HumanoidModel.ArmPose.EMPTY;
        rightArmPose = HumanoidModel.ArmPose.EMPTY;
        crouching = false;
        riding = false;
        young = false;
        attackTime = 0.0F;
        swimAmount = 0.0F;
        flyAmount = 0.0F;
        fallFlyingAmount = 0.0F;
        partialTicks = 0.0F;
        ageLerp = 0.0F;
    }

    /**
     * Gets the arm associated with the current swing. When there is no active
     * swing, this falls back to the entity's main arm.
     */
    public HumanoidArm getAttackArm(S state) {
        if (state.currentSwing != null && state.currentSwing.hand() == InteractionHand.OFF_HAND) {
            return state.mainArm.getOpposite();
        }
        return state.mainArm;
    }

    // ---------------------------------------------------------------------
    // Property model helpers
    // ---------------------------------------------------------------------

    /**
     * Applies INIT animator data from a property model to this animator.
     * Vanilla arm pose/crouch/swim values live in HumanoidRenderState now,
     * so use applyRenderStateProperties for those values.
     */
    public void applyPropertyModelLimbs(HumanoidModel<?> propertyModel) {
        for (Animator<S, M> animator : animators.get(AnimateStage.INIT)) {
            animator.copyFrom(propertyModel);
        }
    }

    public void applyPropertyModel(HumanoidModel<?> propertyModel) {
        applyPropertyModelLimbs(propertyModel);
    }

    public void applyRenderStateProperties(S state) {
        leftArmPose = state.leftArmPose;
        rightArmPose = state.rightArmPose;
        crouching = state.isCrouching;
        riding = state.isPassenger;
        young = state.isBaby;
        attackTime = state.swingAnimation;
        swimAmount = state.swimAmount;
    }

    /**
     * Writes custom INIT animator data and refreshes the standard humanoid
     * model-part initial poses. Works with any HumanoidModel implementation.
     */
    public void writePropertyModelHumanoid(HumanoidModel<?> propertyModel) {
        for (Animator<S, M> animator : animators.get(AnimateStage.INIT)) {
            animator.copyTo(propertyModel);
        }

        propertyModel.leftLeg.setInitialPose(propertyModel.leftLeg.storePose());
        propertyModel.rightLeg.setInitialPose(propertyModel.rightLeg.storePose());
        propertyModel.leftArm.setInitialPose(propertyModel.leftArm.storePose());
        propertyModel.rightArm.setInitialPose(propertyModel.rightArm.storePose());
        propertyModel.body.setInitialPose(propertyModel.body.storePose());
        propertyModel.head.setInitialPose(propertyModel.head.storePose());
        propertyModel.hat.setInitialPose(propertyModel.hat.storePose());
    }

    /**
     * Player-only overlay synchronization. Keep this separate from the
     * generic HumanoidModel path because sleeves, pants and jacket only exist
     * on PlayerModel.
     */
    public void writePropertyModel(PlayerModel propertyModel) {
        writePropertyModelHumanoid(propertyModel);

        copyPartPose(propertyModel.leftArm, propertyModel.leftSleeve);
        copyPartPose(propertyModel.rightArm, propertyModel.rightSleeve);
        copyPartPose(propertyModel.leftLeg, propertyModel.leftPants);
        copyPartPose(propertyModel.rightLeg, propertyModel.rightPants);
        copyPartPose(propertyModel.body, propertyModel.jacket);

        propertyModel.jacket.visible = propertyModel.body.visible;
        propertyModel.leftSleeve.visible = propertyModel.leftArm.visible;
        propertyModel.rightSleeve.visible = propertyModel.rightArm.visible;
        propertyModel.leftPants.visible = propertyModel.leftLeg.visible;
        propertyModel.rightPants.visible = propertyModel.rightLeg.visible;

        propertyModel.leftSleeve.setInitialPose(propertyModel.leftSleeve.storePose());
        propertyModel.rightSleeve.setInitialPose(propertyModel.rightSleeve.storePose());
        propertyModel.leftPants.setInitialPose(propertyModel.leftPants.storePose());
        propertyModel.rightPants.setInitialPose(propertyModel.rightPants.storePose());
        propertyModel.jacket.setInitialPose(propertyModel.jacket.storePose());
    }

    /**
     * Legacy convenience for equipment/property rendering. This changes the
     * visibility of the controller's model; it does not create a new model.
     * <p>
     * Newer Minecraft versions no longer expose HumanoidModel#setAllVisible,
     * so visibility is applied explicitly to the standard humanoid parts.
     */
    @Deprecated
    public HumanoidModel<S> getPropertyModel(@Nullable EquipmentSlot slot) {
        HumanoidModel<S> propertyModel = entityModel;
        setHumanoidPartsVisible(propertyModel, slot == null);

        if (propertyModel instanceof PlayerModel playerModel) {
            setPlayerOverlayPartsVisible(playerModel, slot == null);
        }

        if (slot == null) {
            return propertyModel;
        }

        switch (slot) {
            case HEAD -> {
                propertyModel.head.visible = true;
                propertyModel.hat.visible = true;
            }
            case CHEST -> {
                propertyModel.body.visible = true;
                propertyModel.leftArm.visible = true;
                propertyModel.rightArm.visible = true;
            }
            case LEGS -> {
                propertyModel.body.visible = true;
                propertyModel.leftLeg.visible = true;
                propertyModel.rightLeg.visible = true;
            }
            case FEET -> {
                propertyModel.leftLeg.visible = true;
                propertyModel.rightLeg.visible = true;
            }
            default -> {
                // No humanoid body parts correspond to this equipment slot.
            }
        }

        if (propertyModel instanceof PlayerModel playerModel) {
            switch (slot) {
                case HEAD -> {
                    // PlayerModel has no separate head overlay beyond the hat.
                }
                case CHEST -> {
                    playerModel.jacket.visible = true;
                    playerModel.leftSleeve.visible = true;
                    playerModel.rightSleeve.visible = true;
                }
                case LEGS -> {
                    playerModel.jacket.visible = true;
                    playerModel.leftPants.visible = true;
                    playerModel.rightPants.visible = true;
                }
                case FEET -> {
                    playerModel.leftPants.visible = true;
                    playerModel.rightPants.visible = true;
                }
                default -> {
                    // No player overlay corresponds to this equipment slot.
                }
            }
        }

        return propertyModel;
    }

    private static void setHumanoidPartsVisible(HumanoidModel<?> model, boolean visible) {
        model.head.visible = visible;
        model.hat.visible = visible;
        model.body.visible = visible;
        model.leftArm.visible = visible;
        model.rightArm.visible = visible;
        model.leftLeg.visible = visible;
        model.rightLeg.visible = visible;
    }

    private static void setPlayerOverlayPartsVisible(PlayerModel model, boolean visible) {
        model.jacket.visible = visible;
        model.leftSleeve.visible = visible;
        model.rightSleeve.visible = visible;
        model.leftPants.visible = visible;
        model.rightPants.visible = visible;
    }

    private static void copyPartPose(ModelPart source, ModelPart target) {
        target.loadPose(source.storePose());
        target.visible = source.visible;
        target.skipDraw = source.skipDraw;
    }

    // ---------------------------------------------------------------------
    // Animator execution
    // ---------------------------------------------------------------------

    public Stream<Animator<S, M>> getAnimators(AnimateStage stage) {
        return animators.get(stage).stream();
    }

    private void setupAnimStage(
            AnimateStage stage,
            S state,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        List<Animator<S, M>> animatorList = animators.get(stage);
        if (animatorList == null || animatorList.isEmpty()) {
            return;
        }

        animatorList.forEach(animator -> animator.setupAnim(
                state,
                limbSwing,
                limbSwingAmount,
                ageInTicks,
                netHeadYaw,
                headPitch
        ));
    }

    /**
     * Runs custom model animators. Call after entityModel.setupAnim(state).
     */
    public void setupAnim(
            S state,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        AnimateStage.ORDER.forEach(stage -> {
            if (stage.test(this, state)) {
                setupAnimStage(stage, state, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            }
        });
    }

    /**
     * Convenience overload using values already present in the render state.
     */
    public void setupAnim(S state) {
        float netHeadYaw = Mth.wrapDegrees(state.yRot - state.bodyRot);
        setupAnim(
                state,
                state.walkAnimationPos,
                state.walkAnimationSpeed,
                state.ageInTicks,
                netHeadYaw,
                state.xRot
        );
    }

    private void setupCameraAnimStage(
            AnimateStage stage,
            CameraAccess camera,
            S state,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        List<CameraAnimator<S, M>> animatorList = cameraAnimators.get(stage);
        if (animatorList == null || animatorList.isEmpty()) {
            return;
        }

        animatorList.forEach(animator -> animator.setupAnim(
                camera,
                state,
                limbSwing,
                limbSwingAmount,
                ageInTicks,
                netHeadYaw,
                headPitch
        ));
    }

    /**
     * Executes camera callbacks through a caller-provided adapter. The
     * adapter can be connected to whichever NeoForge camera hook is used.
     */
    public void setupCameraAnim(
            CameraAccess camera,
            S state,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            boolean viewBobEnabled
    ) {
        AnimateStage.ORDER.forEach(stage -> {
            if (!stage.test(this, state)) {
                return;
            }

            List<CameraAnimator<S, M>> stageAnimators = cameraAnimators.get(stage);
            if (stageAnimators == null) {
                return;
            }

            stageAnimators.forEach(animator -> {
                if (!animator.requiresViewBob() || viewBobEnabled) {
                    animator.setupAnim(
                            camera,
                            state,
                            limbSwing,
                            limbSwingAmount,
                            ageInTicks,
                            netHeadYaw,
                            headPitch
                    );
                }
            });
        });
    }

    // ---------------------------------------------------------------------
    // Fluent model configuration
    // ---------------------------------------------------------------------

    public HumanoidAnimator<S, M> forwardOffset(float value) {
        forwardOffset = value;
        return this;
    }

    public HumanoidAnimator<S, M> legLength(float value) {
        legLength = value;
        return this;
    }

    public HumanoidAnimator<S, M> legSpacing(float value) {
        legSpacing = value;
        return this;
    }

    public HumanoidAnimator<S, M> hipOffset(float value) {
        hipOffset = value;
        return this;
    }

    public HumanoidAnimator<S, M> armLength(float value) {
        armLength = value;
        return this;
    }

    public HumanoidAnimator<S, M> torsoLength(float value) {
        torsoLength = value;
        return this;
    }

    public HumanoidAnimator<S, M> torsoWidth(float value) {
        torsoWidth = value;
        return this;
    }

    public HumanoidAnimator<S, M> flyAmount(float value) {
        flyAmount = Math.clamp(value, 0.0F, 1.0F);
        return this;
    }

    public void copyProperties(HumanoidAnimator<?, ?> other) {
        hipOffset = other.hipOffset;
        torsoWidth = other.torsoWidth;
        forwardOffset = other.forwardOffset;
        torsoLength = other.torsoLength;
        armLength = other.armLength;
        legLength = other.legLength;
        legSpacing = other.legSpacing;
    }

    // ---------------------------------------------------------------------
    // Stage definitions
    // ---------------------------------------------------------------------

    public enum AnimateStage implements BiPredicate<HumanoidAnimator<?, ?>, HumanoidRenderState> {
        INIT,
        RIDE((animator, state) -> state.isPassenger),
        SLEEP((animator, state) -> state.pose == Pose.SLEEPING),
        ATTACK,
        CROUCH((animator, state) -> animator.crouching),
        STAND((animator, state) -> !animator.crouching),
        BOB,
        CREATIVE_FLY((animator, state) -> animator.flyAmount > 0.0F),
        FALL_FLY((animator, state) -> state.isFallFlying),
        SWIM((animator, state) -> animator.swimAmount > 0.0F || state.isVisuallySwimming),
        FINAL;

        public static final List<AnimateStage> ORDER = List.of(
                INIT,
                RIDE,
                SLEEP,
                ATTACK,
                CROUCH,
                STAND,
                BOB,
                CREATIVE_FLY,
                FALL_FLY,
                SWIM,
                FINAL
        );

        private final BiPredicate<HumanoidAnimator<?, ?>, HumanoidRenderState> predicate;

        AnimateStage() {
            this((animator, state) -> true);
        }

        AnimateStage(BiPredicate<HumanoidAnimator<?, ?>, HumanoidRenderState> predicate) {
            this.predicate = predicate;
        }

        @Override
        public boolean test(HumanoidAnimator<?, ?> animator, HumanoidRenderState state) {
            return predicate.test(animator, state);
        }
    }

    // ---------------------------------------------------------------------
    // Animator extension points
    // ---------------------------------------------------------------------

    public abstract static class Animator<S extends HumanoidRenderState, M extends HumanoidModel<S>> {
        protected HumanoidAnimator<S, M> core;

        public abstract AnimateStage preferredStage();

        public abstract void setupAnim(
                S state,
                float limbSwing,
                float limbSwingAmount,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        );

        /**
         * Copy custom animator data into a property model.
         */
        public void copyTo(HumanoidModel<?> humanoidModel) {
        }

        /**
         * Read custom animator data from a property model.
         */
        public void copyFrom(HumanoidModel<?> humanoidModel) {
        }

        protected float sinLerp(float sin, float a, float b) {
            return Mth.lerp(sin * 0.5F + 0.5F, a, b);
        }

//        protected static void positionRelative(
//                ModelPart origin,
//                float xRelative,
//                float yRelative,
//                float zRelative,
//                Float3Consumer componentConsumer
//        ) {
//            Matrix3f normal = new Matrix3f();
//            if (origin.xRot != 0.0F || origin.yRot != 0.0F || origin.zRot != 0.0F) {
//                normal.rotate(new Quaternionf().rotationZYX(origin.zRot, origin.yRot, origin.xRot));
//            }
//
//            Vector3f offset = normal.transform(xRelative, yRelative, zRelative, new Vector3f());
//            componentConsumer.accept(
//                    origin.x + offset.x,
//                    origin.y + offset.y,
//                    origin.z + offset.z
//            );
//        }
//
//        protected static void positionRelative(
//                PartPose origin,
//                float xRelative,
//                float yRelative,
//                float zRelative,
//                Float3Consumer componentConsumer
//        ) {
//            Matrix3f normal = new Matrix3f();
//            if (origin.xRot != 0.0F || origin.yRot != 0.0F || origin.zRot != 0.0F) {
//                normal.rotate(new Quaternionf().rotationZYX(origin.zRot, origin.yRot, origin.xRot));
//            }
//
//            Vector3f offset = normal.transform(xRelative, yRelative, zRelative, new Vector3f());
//            componentConsumer.accept(
//                    origin.x + offset.x,
//                    origin.y + offset.y,
//                    origin.z + offset.z
//            );
//        }
    }

    public abstract static class CameraAnimator<S extends HumanoidRenderState, M extends HumanoidModel<S>> {
        protected HumanoidAnimator<S, M> core;

        public abstract boolean requiresViewBob();

        public abstract AnimateStage preferredStage();

        public abstract void setupAnim(
                CameraAccess camera,
                S state,
                float limbSwing,
                float limbSwingAmount,
                float ageInTicks,
                float netHeadYaw,
                float headPitch
        );

        protected float sinLerp(float sin, float a, float b) {
            return Mth.lerp(sin * 0.5F + 0.5F, a, b);
        }
    }

    public HumanoidAnimator<S, M> addAnimator(Animator<S, M> animator) {
        return addAnimator(animator, animator.preferredStage());
    }

    public HumanoidAnimator<S, M> addAnimator(Animator<S, M> animator, AnimateStage stage) {
        Objects.requireNonNull(animator, "animator");
        Objects.requireNonNull(stage, "stage");
        animator.core = this;
        animators.computeIfAbsent(stage, ignored -> new ArrayList<>()).add(animator);
        return this;
    }

    public HumanoidAnimator<S, M> addCameraAnimator(CameraAnimator<S, M> animator) {
        return addCameraAnimator(animator, animator.preferredStage());
    }

    public HumanoidAnimator<S, M> addCameraAnimator(CameraAnimator<S, M> animator, AnimateStage stage) {
        Objects.requireNonNull(animator, "animator");
        Objects.requireNonNull(stage, "stage");
        animator.core = this;
        cameraAnimators.computeIfAbsent(stage, ignored -> new ArrayList<>()).add(animator);
        return this;
    }

    public HumanoidAnimator<S, M> addPreset(Consumer<HumanoidAnimator<S, M>> preset) {
        Objects.requireNonNull(preset, "preset").accept(this);
        return this;
    }

    // ---------------------------------------------------------------------
    // Hand positioning helpers
    // ---------------------------------------------------------------------

    public void setupHand() {
        setupHandsRunnable.values().forEach(Runnable::run);
    }

    public HumanoidAnimator<S, M> setupHandsOld(int level) {
        return setupHandsOld(level, entityModel.leftArm, entityModel.rightArm);
    }

    public HumanoidAnimator<S, M> setupHandsOld(int level, ModelPart leftArm, ModelPart rightArm) {
        setupHandsRunnable.put(level, () -> {
            rightArm.x += 3.0F;
            leftArm.x -= 3.0F;
            rightArm.z -= 1.0F;
            leftArm.z -= 1.0F;
        });
        return this;
    }

    public HumanoidAnimator<S, M> setupHands(int level) {
        return setupHands(level, entityModel.leftArm, entityModel.rightArm);
    }

    public HumanoidAnimator<S, M> setupHands(int level, ModelPart leftArm, ModelPart rightArm) {
        setupHandsRunnable.put(level, () -> {
            rightArm.x = -2.5F;
            leftArm.x = 2.5F;
            rightArm.y = 1.0F;
            leftArm.y = 1.0F;
            rightArm.z = 0.0F;
            leftArm.z = 0.0F;

            rightArm.xRot = 0.0F;
            rightArm.yRot = 0.0F;
            rightArm.zRot = 0.05F;
            leftArm.xRot = 0.0F;
            leftArm.yRot = 0.0F;
            leftArm.zRot = -0.05F;
        });
        return this;
    }

    public static float rotlerpRad(float lerp, float rotO, float rot) {
        float pi = (float) Math.PI;
        float difference = (rot - rotO) % (pi * 2.0F);
        if (difference < -pi) {
            difference += pi * 2.0F;
        }
        if (difference >= pi) {
            difference -= pi * 2.0F;
        }
        return rotO + lerp * difference;
    }
}
