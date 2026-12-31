package net.foxyas.transformations.api;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.transformations.registry.BuiltinTransformationTypes;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.Objects;

public class VisualTransformation extends Transformation implements IVisualTransformation {
    public static final MapCodec<VisualTransformation> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TransformationRenderer.CODEC.fieldOf("renderer").forGetter(VisualTransformation::getRenderer)
    ).apply(instance, VisualTransformation::new));

    private final TransformationRenderer renderer;

    public VisualTransformation(TransformationRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public @NonNull TransformationRenderer getRenderer() {
        return renderer;
    }

    @Override
    public boolean equals(Object other) {
        return super.equals(other) && renderer.equals(((VisualTransformation) other).renderer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), renderer);
    }

    @Override
    public TransformationType<?> type() {
        return BuiltinTransformationTypes.VISUAL.get();
    }
}
