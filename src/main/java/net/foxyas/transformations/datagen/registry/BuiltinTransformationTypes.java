package net.foxyas.transformations.datagen.registry;

import net.foxyas.transformations.api.BasicTransformation;
import net.foxyas.transformations.api.TransformationType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class BuiltinTransformationTypes {
    public static final DeferredHolder<TransformationType<?>, TransformationType<BasicTransformation>> BASIC =
            TransformationTypes.register("basic", BasicTransformation.CODEC);

    private BuiltinTransformationTypes() {}

    public static void register() {}
}
