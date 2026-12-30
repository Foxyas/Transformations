package net.foxyas.transformations.api;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import net.foxyas.transformations.api.instance.TransformationInstance;
import net.foxyas.transformations.registry.TransformationAttachments;
import net.foxyas.transformations.registry.TransformationRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public final class ProcessTransformation {
    private ProcessTransformation() {}

    public static void set(LivingEntity entity, TransformationInstance instance) {
        set(entity, instance.transformations());
    }

    public static void set(LivingEntity entity, Collection<Transformation> transformations) {
        List<Transformation> values = List.copyOf(transformations);
        if (entity.level().isClientSide()) {
            TransformationAttachments.setClientTransformations(entity, values);
        } else {
            TransformationAttachments.setServerTransformations(entity, values);
        }
    }

    public static void setFrom(LivingEntity entity, ResourceKey<Transformation> key) {
        Transformation transformation = getFrom(entity.level(), key)
                .orElseThrow(() -> new IllegalArgumentException("Unknown transformation: " + key.identifier()));
        set(entity, List.of(transformation));
    }

    public static Optional<Transformation> getFrom(Level level, ResourceKey<Transformation> key) {
        Registry<Transformation> registry = level.registryAccess()
                .lookupOrThrow(TransformationRegistries.TRANSFORMATIONS);
        return registry.getOptional(key);
    }

    public static List<Transformation> get(LivingEntity entity) {
        return entity.level().isClientSide()
                ? TransformationAttachments.clientTransformations(entity)
                : TransformationAttachments.serverTransformations(entity);
    }

    public static void add(LivingEntity entity, Transformation transformation) {
        List<Transformation> transformations = new ArrayList<>(get(entity));
        transformations.add(transformation);
        set(entity, transformations);
    }

    public static void addFrom(LivingEntity entity, ResourceKey<Transformation> key) {
        Transformation transformation = getFrom(entity.level(), key)
                .orElseThrow(() -> new IllegalArgumentException("Unknown transformation: " + key.identifier()));
        add(entity, transformation);
    }

    public static void remove(LivingEntity entity, Transformation transformation) {
        List<Transformation> transformations = new ArrayList<>(get(entity));
        transformations.remove(transformation);
        set(entity, transformations);
    }

    public static void clear(LivingEntity entity) {
        set(entity, List.of());
    }
}
