package net.foxyas.transformations.api.instance;

import java.util.List;

import net.foxyas.transformations.api.Transformation;

public record ClientTransformationInstance(List<Transformation> transformations) implements TransformationInstance {
    public ClientTransformationInstance {
        transformations = List.copyOf(transformations);
    }
}