package net.foxyas.transformations.datagen.registry;

import com.mojang.serialization.MapCodec;

import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.api.TransformationType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class TransformationTypes {
    private TransformationTypes() {}

    public static <T extends Transformation> DeferredHolder<TransformationType<?>, TransformationType<T>> register(
            String name, MapCodec<T> codec) {
        return TransformationRegistries.TRANSFORMATION_TYPE_ENTRIES.register(name, () -> new TransformationType<>(codec));
    }
}