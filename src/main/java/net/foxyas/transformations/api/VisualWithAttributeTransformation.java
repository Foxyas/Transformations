package net.foxyas.transformations.api;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.transformations.registry.BuiltinTransformationTypes;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Objects;

public class VisualWithAttributeTransformation extends AttributeTransformation implements IVisualTransformation {
    public static final MapCodec<VisualWithAttributeTransformation> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            TransformationRenderer.CODEC.fieldOf("renderer").forGetter(VisualWithAttributeTransformation::getRenderer),
            AttributeModifierData.CODEC.listOf()
                    .optionalFieldOf("modifiers", List.of())
                    .forGetter(VisualWithAttributeTransformation::modifiers),
            AttributeBaseValue.CODEC.listOf()
                    .optionalFieldOf("base_values", List.of())
                    .forGetter(VisualWithAttributeTransformation::baseValues)
    ).apply(instance, VisualWithAttributeTransformation::new));

    protected final TransformationRenderer renderer;

    public VisualWithAttributeTransformation(
            TransformationRenderer renderer,
            List<AttributeModifierData> modifiers,
            List<AttributeBaseValue> baseValues
    ) {
        super(modifiers, baseValues);
        this.renderer = renderer;
    }

    @Override
    public @NonNull TransformationRenderer getRenderer() {
        return this.renderer;
    }

    @Override
    public boolean equals(Object other) {
        return super.equals(other) && renderer.equals(((VisualWithAttributeTransformation) other).renderer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), renderer);
    }

    @Override
    public TransformationType<?> type() {
        return BuiltinTransformationTypes.VISUAL_WITH_ATTRIBUTES.get();
    }
}