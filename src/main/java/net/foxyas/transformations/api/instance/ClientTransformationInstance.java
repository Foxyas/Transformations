package net.foxyas.transformations.api.instance;

import java.util.List;

import net.foxyas.transformations.api.Transformation;

public record ClientTransformationInstance(List<Transformation> transformations) implements TransformationInstance {
    public static final ClientTransformationInstance EMPTY = new ClientTransformationInstance(List.of());

    public ClientTransformationInstance {
        transformations = List.copyOf(transformations);
    }
}