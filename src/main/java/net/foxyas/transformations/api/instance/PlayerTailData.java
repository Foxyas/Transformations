package net.foxyas.transformations.api.instance;

import net.foxyas.transformations.client.model.animate.SpringType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.EnumMap;
import java.util.Map;

public interface PlayerTailData {

    // Tail drag

    float transformations$getTailDragAmount();

    void transformations$setTailDragAmount(float amount);

    float transformations$getTailDragAmountO();

    void transformations$setTailDragAmountO(float amount);

    default float getTailDragAmount(float partialTicks) {
        return Mth.lerp(
                partialTicks,
                transformations$getTailDragAmountO(),
                transformations$getTailDragAmount()
        );
    }

    // Previous movement

    Vec3 transformations$getDeltaMovementOO();

    void transformations$setDeltaMovementOO(Vec3 movement);

    Vec3 transformations$getDeltaMovementO();

    void transformations$setDeltaMovementO(Vec3 movement);

    // Simulated springs

    Map<SpringType.Direction, EnumMap<SpringType, SpringType.Simulator>> transformations$getSimulatedSprings();

    default float getSimulatedSpring(
            SpringType type,
            SpringType.Direction direction,
            float partialTicks
    ) {
        var typeMap = transformations$getSimulatedSprings()
                .computeIfAbsent(
                        direction,
                        _ -> new EnumMap<>(SpringType.class)
                );

        return typeMap.computeIfAbsent(
                type,
                SpringType.Simulator::new
        ).getSpring(partialTicks);
    }
}