package net.foxyas.transformations.api.instance;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.api.Transformation;

public record ServerTransformationInstance(List<Transformation> transformations) implements TransformationInstance {
    public static final ServerTransformationInstance EMPTY = new ServerTransformationInstance(List.of());
    public static final MapCodec<ServerTransformationInstance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Transformation.CODEC.listOf().fieldOf("transformations").forGetter(ServerTransformationInstance::transformations)
    ).apply(instance, ServerTransformationInstance::new));

    public ServerTransformationInstance {
        transformations = List.copyOf(transformations);
    }
}