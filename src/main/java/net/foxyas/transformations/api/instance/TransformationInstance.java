package net.foxyas.transformations.api.instance;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.api.Transformation;

public class TransformationInstance {
    public static final TransformationInstance EMPTY = new TransformationInstance(List.of());
    public static final MapCodec<TransformationInstance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Transformation.CODEC.listOf().fieldOf("transformations").forGetter(TransformationInstance::transformations)
    ).apply(instance, TransformationInstance::new));

    private final List<Transformation> transformations;

    public TransformationInstance(List<Transformation> transformations) {
        this.transformations = new ArrayList<>(transformations);
    }

    public List<Transformation> transformations() {
        return transformations;
    }
}
