package net.foxyas.transformations.api.instance;

import java.util.List;

import net.foxyas.transformations.api.Transformation;

public record RemoteTransformationInstance(List<Transformation> transformations) implements TransformationInstance {
    public RemoteTransformationInstance {
        transformations = List.copyOf(transformations);
    }
}