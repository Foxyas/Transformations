package net.foxyas.transformations.api;

import org.jspecify.annotations.Nullable;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.CompoundTag;
import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.instance.TransformationInstance;
import net.foxyas.transformations.registry.TransformationAttachments;
import net.foxyas.transformations.registry.TransformationRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@EventBusSubscriber(modid = Transformations.MODID)
public final class ProcessTransformation {
    private ProcessTransformation() {
    }

    /** Sets the transformations and keeps all the extra data. */
    public static void setTransformations(LivingEntity entity, Collection<Transformation> transformations) {
        setTransformations(entity, transformations, null);
    }

    /**
     * Sets the transformations, keeping only some keys of the previous extra data.
     *
     * @param keysToKeep {@code null} keeps everything, an empty collection keeps nothing
     */
    public static void setTransformations(
            LivingEntity entity,
            Collection<Transformation> transformations,
            @Nullable Collection<String> keysToKeep
    ) {
        List<Transformation> values = List.copyOf(transformations);
        TransformationInstance current = TransformationAttachments.getTransformationOf(entity);
        var originalValues = AttributeTransformationProcessor.apply(entity, current, values);
        CompoundTag extraData = keepKeys(current.extraData(), keysToKeep);
        setTransformationInstance(entity, new TransformationInstance(values, originalValues, extraData));
    }

    private static CompoundTag keepKeys(CompoundTag source, @Nullable Collection<String> keys) {
        if (keys == null) {
            return source.copy();
        }

        CompoundTag result = new CompoundTag();
        for (String key : keys) {
            Tag value = source.get(key);
            if (value != null) {
                result.put(key, value.copy());
            }
        }
        return result;
    }

    public static void setTransformationInstance(LivingEntity entity, TransformationInstance instance) {
        if (entity.level().isClientSide()) {
            return;
        }
        TransformationAttachments.setTransformationFor(entity, instance);
    }

    public static void transformEntity(LivingEntity entity, TransformationInstance instance) {
        setTransformationInstance(entity, instance);
    }

    public static void setFrom(LivingEntity entity, ResourceKey<Transformation> key) {
        Transformation transformation = getTransformationFrom(entity.level(), key)
                .orElseThrow(() -> new IllegalArgumentException("Unknown transformation: " + key.identifier()));
        setTransformations(entity, List.of(transformation));
    }

    public static Optional<Transformation> getTransformationFrom(Level level, ResourceKey<Transformation> key) {
        Registry<Transformation> registry = level.registryAccess()
                .lookupOrThrow(TransformationRegistries.TRANSFORMATIONS);
        return registry.getOptional(key);
    }

    public static List<Transformation> getTransformation(LivingEntity entity) {
        return TransformationAttachments.getTransformationOf(entity).transformations();
    }

    public static void addTransformation(LivingEntity entity, Transformation transformation) {
        List<Transformation> transformations = new ArrayList<>(getTransformation(entity));
        transformations.add(transformation);
        setTransformations(entity, transformations);
    }

    public static void addTransformationFrom(LivingEntity entity, ResourceKey<Transformation> key) {
        Transformation transformation = getTransformationFrom(entity.level(), key)
                .orElseThrow(() -> new IllegalArgumentException("Unknown transformation: " + key.identifier()));
        addTransformation(entity, transformation);
    }

    public static void removeTransformationOf(LivingEntity entity, Transformation transformation) {
        List<Transformation> transformations = new ArrayList<>(getTransformation(entity));
        transformations.remove(transformation);
        setTransformations(entity, transformations);
    }

    public static void clearTransformationOf(LivingEntity entity) {
        clearTransformationOf(entity, null);
    }

    public static void clearTransformationOf(LivingEntity entity, @Nullable Collection<String> keysToKeep) {
        setTransformations(entity, List.of(), keysToKeep);
    }

    public static void reapply(LivingEntity entity) {
        if (entity.level().isClientSide() || !entity.hasData(TransformationAttachments.TRANSFORMATIONS)) {
            return;
        }
        TransformationInstance current = TransformationAttachments.getTransformationOf(entity);
        var originalValues = AttributeTransformationProcessor.apply(
                entity, current, current.transformations());
        TransformationAttachments.setTransformationFor(
                entity, new TransformationInstance(current.transformations(), originalValues, current.extraData()));
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof LivingEntity entity && !event.getLevel().isClientSide()) {
            reapply(entity);
        }
    }
}
