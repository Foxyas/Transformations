package net.foxyas.transformations.registry;

import net.foxyas.transformations.api.AttributeTransformation;
import net.foxyas.transformations.api.TransformationType;
import net.foxyas.transformations.api.VisualTransformation;
import net.foxyas.transformations.api.VisualWithAttributeTransformation;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class BuiltinTransformationTypes {
    public static final DeferredHolder<TransformationType<?>, TransformationType<VisualTransformation>> VISUAL =
            TransformationTypes.register("visual", VisualTransformation.CODEC);
    public static final DeferredHolder<TransformationType<?>, TransformationType<VisualWithAttributeTransformation>> VISUAL_WITH_ATTRIBUTES =
            TransformationTypes.register("visual_with_attributes", VisualWithAttributeTransformation.CODEC);
    public static final DeferredHolder<TransformationType<?>, TransformationType<AttributeTransformation>> ATTRIBUTES =
            TransformationTypes.register("attributes", AttributeTransformation.CODEC);

    private BuiltinTransformationTypes() {}

    public static void register() {}
}
