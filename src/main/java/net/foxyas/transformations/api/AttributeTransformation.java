package net.foxyas.transformations.api;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.datagen.registry.BuiltinTransformationTypes;
import net.foxyas.transformations.renderer.NoneRenderer;

public class AttributeTransformation extends Transformation {
    public static final MapCodec<AttributeTransformation> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            AttributeModifierData.CODEC.listOf()
                    .optionalFieldOf("modifiers", List.of())
                    .forGetter(AttributeTransformation::modifiers),
            AttributeBaseValue.CODEC.listOf()
                    .optionalFieldOf("base_values", List.of())
                    .forGetter(AttributeTransformation::baseValues)
    ).apply(instance, AttributeTransformation::new));

    private final List<AttributeModifierData> modifiers;
    private final List<AttributeBaseValue> baseValues;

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
    public TransformationRenderer renderer() {
        return NoneRenderer.INSTANCE;
    }

    @Override
    public TransformationType<?> type() {
        return BuiltinTransformationTypes.ATTRIBUTES.get();
    }
}
