package net.foxyas.transformations.api;

public interface IVisualTransformation {

    default TransformationRenderer renderer()  {
        return this instanceof Transformation transformation ? transformation.getRenderer() : null;
    };
}
