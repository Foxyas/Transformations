package net.foxyas.transformations.client.model.animate;

import com.mojang.serialization.Codec;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;
import java.util.function.Function;

public enum SpringType implements StringRepresentable{

    LIGHT_WEAK(0.8F, 0.6F),
    LIGHT_NORMAL(0.8F, 0.8F),
    LIGHT_STRONG(0.8F, 0.95F),

    MODERATE_WEAK(0.5F, 0.6F),
    MODERATE_NORMAL(0.5F, 0.8F),
    MODERATE_STRONG(0.5F, 0.95F),

    HEAVY_WEAK(0.2F, 0.6F),
    HEAVY_NORMAL(0.2F, 0.8F),
    HEAVY_STRONG(0.2F, 0.95F);

    // How much velocity affects the spring.
    private final float weight;

    private final float strength;
    private final float dampening;

    private static final float VELOCITY_DAMPENING = 0.95F;
    private static final float SPRING_DAMPENING = 0.85F;
    public static final Codec<SpringType> CODEC = StringRepresentable.fromEnum(SpringType::values);

    SpringType(float weight, float strength) {
        this(weight, strength, SPRING_DAMPENING);
    }

    SpringType(float weight, float strength, float dampening) {
        this.weight = weight;
        this.strength = strength;
        this.dampening = dampening;
    }

    public float simulateVelocity(
            float velocity,
            float deltaVelocity,
            float spring
    ) {
        velocity *= VELOCITY_DAMPENING;
        velocity += deltaVelocity;
        velocity = Math.clamp(velocity, -1.0F, 1.0F);
        velocity -= spring * strength;

        return velocity;
    }

    public float simulateSpring(float velocity, float spring) {
        spring += velocity * weight;
        spring *= dampening;

        return spring;
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    /**
     * Directions used to calculate the velocity affecting a spring.
     */
    public enum Direction implements Function<LivingEntity, Float>, StringRepresentable {

        VERTICAL(entity -> {
            float verticalVelocity = entity.onGround()
                    ? 0.0F
                    : (float) entity.getDeltaMovement().y;

            return verticalVelocity;
        }),

        FORWARDS(entity -> {
            float yaw = -entity.yBodyRot * Mth.DEG_TO_RAD;

            Vec3 facingDirection = new Vec3(
                    Mth.sin(yaw),
                    0.0D,
                    Mth.cos(yaw)
            );

            return (float) facingDirection.dot(entity.getDeltaMovement());
        });

        public static final Codec<Direction> CODEC = StringRepresentable.fromEnum(Direction::values);

        private final Function<LivingEntity, Float> velocityGetter;

        Direction(Function<LivingEntity, Float> velocityGetter) {
            this.velocityGetter = velocityGetter;
        }

        @Override
        public Float apply(LivingEntity entity) {
            return velocityGetter.apply(entity);
        }

        public float getVelocity(LivingEntity entity) {
            return apply(entity);
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    /**
     * Simulates an individual spring.
     */
    public static class Simulator {

        private float velocity = 0.0F;

        private float springO = 0.0F;
        private float spring = 0.0F;

        private final SpringType springType;

        public Simulator(SpringType springType) {
            this.springType = springType;
        }

        public float getSpring(float partialTicks) {
            return Mth.lerp(partialTicks, springO, spring);
        }

        public void tick(float deltaVelocity) {
            springO = spring;

            velocity = springType.simulateVelocity(
                    velocity,
                    deltaVelocity,
                    spring
            );

            spring = springType.simulateSpring(
                    velocity,
                    spring
            );
        }

        public void reset() {
            velocity = 0.0F;
            spring = 0.0F;
            springO = 0.0F;
        }

        public float getVelocity() {
            return velocity;
        }

        public float getCurrentSpring() {
            return spring;
        }
    }
}