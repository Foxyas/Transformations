package net.foxyas.transformations.mixin;

import net.foxyas.transformations.api.instance.PlayerTailData;
import net.foxyas.transformations.client.model.animate.SpringType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Mixin(Player.class)
public abstract class PlayerTailDataMixin extends Avatar implements PlayerTailData {

    @Unique
    private float transformations$tailDragAmount = 0.0F;

    @Unique
    private float transformations$tailDragAmountO = 0.0F;

    @Unique
    private Vec3 transformations$deltaMovementOO = Vec3.ZERO;

    @Unique
    private Vec3 transformations$deltaMovementO = Vec3.ZERO;

    @Unique
    private final Map<SpringType.Direction, EnumMap<SpringType, SpringType.Simulator>> transformations$simulatedSprings = new HashMap<>();

    protected PlayerTailDataMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    // --------------------------------------------------
    // Tail drag
    // --------------------------------------------------

    @Override
    public float transformations$getTailDragAmount() {
        return transformations$tailDragAmount;
    }

    @Override
    public void transformations$setTailDragAmount(float amount) {
        transformations$tailDragAmount = amount;
    }

    @Override
    public float transformations$getTailDragAmountO() {
        return transformations$tailDragAmountO;
    }

    @Override
    public void transformations$setTailDragAmountO(float amount) {
        transformations$tailDragAmountO = amount;
    }

    // --------------------------------------------------
    // Movement history
    // --------------------------------------------------

    @Override
    public Vec3 transformations$getDeltaMovementOO() {
        return transformations$deltaMovementOO;
    }

    @Override
    public void transformations$setDeltaMovementOO(Vec3 movement) {
        transformations$deltaMovementOO = movement;
    }

    @Override
    public Vec3 transformations$getDeltaMovementO() {
        return transformations$deltaMovementO;
    }

    @Override
    public void transformations$setDeltaMovementO(Vec3 movement) {
        transformations$deltaMovementO = movement;
    }

    // --------------------------------------------------
    // Simulated springs
    // --------------------------------------------------

    @Override
    public Map<SpringType.Direction, EnumMap<SpringType, SpringType.Simulator>> transformations$getSimulatedSprings() {
        return transformations$simulatedSprings;
    }

    // --------------------------------------------------
    // Tick history
    // --------------------------------------------------

    @Inject(
            method = "tick",
            at = @At("HEAD")
    )
    private void transformations$updateTailHistory(CallbackInfo ci) {
        Player player = (Player) (Object) this;

        transformations$tailDragAmountO = transformations$tailDragAmount;

        transformations$tailDragAmount *= 0.75F;
        transformations$tailDragAmount -= (float) (Math.toRadians(Mth.wrapDegrees(this.yBodyRot - this.yBodyRotO)) * 0.35F);
        transformations$tailDragAmount = Math.clamp(this.transformations$tailDragAmount, -1.1F, 1.1F);

        transformations$deltaMovementOO = transformations$deltaMovementO;
        transformations$deltaMovementO = player.getDeltaMovement();

        transformations$simulatedSprings.forEach((direction, map) -> {
            final float deltaVelocity = direction.apply(this);
            map.forEach((springType, simulator) -> {
                simulator.tick(deltaVelocity);
            });
        });
    }
}