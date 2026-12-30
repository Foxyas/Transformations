package net.foxyas.transformations.api.instance;

import net.foxyas.transformations.api.Transformation;

import java.util.List;

public final class ClientTransformationInstance implements TransformationInstance {
    public static final ClientTransformationInstance EMPTY = new ClientTransformationInstance(List.of());

    private final List<Transformation> transformations;

    public ClientTransformationInstance(List<Transformation> transformations) {
        this.transformations = List.copyOf(transformations);
    }

    @Override
    public List<Transformation> transformations() {
        return transformations;
    }
}