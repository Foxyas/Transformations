package net.foxyas.transformations.api.instance;

import java.util.List;

import net.foxyas.transformations.api.Transformation;

public record ServerTransformationInstance(List<Transformation> transformations) implements TransformationInstance {
    public ServerTransformationInstance {
        transformations = List.copyOf(transformations);
    }
}