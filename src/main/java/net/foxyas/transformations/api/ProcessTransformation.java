package net.foxyas.transformations.api;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.foxyas.transformations.api.instance.ClientTransformationInstance;
import net.foxyas.transformations.api.instance.RemoteTransformationInstance;
import net.foxyas.transformations.api.instance.ServerTransformationInstance;
import net.foxyas.transformations.registry.TransformationAttachments;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class ProcessTransformation {
    private ProcessTransformation() {}

    public static void set(LivingEntity entity, ServerTransformationInstance instance) {
        TransformationAttachments.setServerTransformations(entity, instance.transformations());
    }

    public static void set(LivingEntity entity, RemoteTransformationInstance instance) {
        TransformationAttachments.setRemoteTransformations(entity, instance.transformations());
    }

    public static void set(LivingEntity entity, ClientTransformationInstance instance) {
        TransformationAttachments.setClientTransformations(entity, instance.transformations());
    }

    public static void set(LivingEntity entity, Collection<Transformation> transformations) {
        set(entity, new ServerTransformationInstance(List.copyOf(transformations)));
    }

    public static void set(Player player, Collection<Transformation> transformations) {
        set((LivingEntity) player, transformations);
    }

    public static void add(LivingEntity entity, Transformation transformation) {
        List<Transformation> transformations = new ArrayList<>(
                TransformationAttachments.serverTransformations(entity));
        transformations.add(transformation);
        set(entity, transformations);
    }

    public static void add(Player player, Transformation transformation) {
        add((LivingEntity) player, transformation);
    }

    public static void remove(LivingEntity entity, Transformation transformation) {
        List<Transformation> transformations = new ArrayList<>(
                TransformationAttachments.serverTransformations(entity));
        transformations.remove(transformation);
        set(entity, transformations);
    }

    public static void remove(Player player, Transformation transformation) {
        remove((LivingEntity) player, transformation);
    }

    public static void clear(LivingEntity entity) {
        set(entity, List.of());
    }

    public static void clear(Player player) {
        clear((LivingEntity) player);
    }

    public static List<Transformation> getServer(LivingEntity entity) {
        return TransformationAttachments.serverTransformations(entity);
    }

    public static List<Transformation> getRemote(LivingEntity entity) {
        return TransformationAttachments.remoteTransformations(entity);
    }

    public static List<Transformation> getClient(LivingEntity entity) {
        return TransformationAttachments.clientTransformations(entity);
    }
}
