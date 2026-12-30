package net.foxyas.transformations.api.instance;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.api.Transformation;

public record RemoteTransformationInstance(List<Transformation> transformations) implements TransformationInstance {
    public static final RemoteTransformationInstance EMPTY = new RemoteTransformationInstance(List.of());
    public static final MapCodec<RemoteTransformationInstance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Transformation.CODEC.listOf().fieldOf("transformations").forGetter(RemoteTransformationInstance::transformations)
    ).apply(instance, RemoteTransformationInstance::new));

    public RemoteTransformationInstance {
        transformations = List.copyOf(transformations);
    }
}