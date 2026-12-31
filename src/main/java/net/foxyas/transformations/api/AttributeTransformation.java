package net.foxyas.transformations.api;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.foxyas.transformations.client.renderer.NoneRenderer;
import net.foxyas.transformations.registry.BuiltinTransformationTypes;

import java.util.List;
import java.util.Objects;

public class AttributeTransformation extends Transformation {
    public static final MapCodec<AttributeTransformation> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            AttributeModifierData.CODEC.listOf()
                    .optionalFieldOf("modifiers", List.of())
                    .forGetter(AttributeTransformation::modifiers),
            AttributeBaseValue.CODEC.listOf()
                    .optionalFieldOf("base_values", List.of())
                    .forGetter(AttributeTransformation::baseValues)
    ).apply(instance, AttributeTransformation::new));

    protected final List<AttributeModifierData> modifiers;
    protected final List<AttributeBaseValue> baseValues;

    public AttributeTransformation(List<AttributeModifierData> modifiers, List<AttributeBaseValue> baseValues) {
        this.modifiers = List.copyOf(modifiers);
        this.baseValues = List.copyOf(baseValues);
    }

    public List<AttributeModifierData> modifiers() {
        return modifiers;
    }

    public List<AttributeBaseValue> baseValues() {
        return baseValues;
    }

    @Override
    public TransformationRenderer getRenderer() {
        return NoneRenderer.INSTANCE;
    }

    @Override
    public boolean equals(Object other) {
        return super.equals(other) && modifiers.equals(((AttributeTransformation) other).modifiers)
                && baseValues.equals(((AttributeTransformation) other).baseValues);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), modifiers, baseValues);
    }

    @Override
    public TransformationType<?> type() {
        return BuiltinTransformationTypes.ATTRIBUTES.get();
    }
}
