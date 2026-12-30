package net.foxyas.transformations.api.instance;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.api.AttributeBaseValue;
import net.foxyas.transformations.api.Transformation;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;

public class TransformationInstance {
    public static final TransformationInstance EMPTY = new TransformationInstance(List.of());
    public static final MapCodec<TransformationInstance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Transformation.CODEC.listOf().fieldOf("transformations").forGetter(TransformationInstance::transformations),
            AttributeBaseValue.CODEC.listOf()
                    .optionalFieldOf("original_attribute_values", List.of())
                    .forGetter(TransformationInstance::originalAttributeValuesAsList)
    ).apply(instance, TransformationInstance::new));

    private final List<Transformation> transformations;
    private final Map<Holder<Attribute>, Double> originalAttributeValues;

    public TransformationInstance(List<Transformation> transformations) {
        this(transformations, Map.of());
    }

    public TransformationInstance(List<Transformation> transformations, List<AttributeBaseValue> originalAttributeValues) {
        this(transformations, toMap(originalAttributeValues));
    }

    public TransformationInstance(
            List<Transformation> transformations,
            Map<Holder<Attribute>, Double> originalAttributeValues) {
        this.transformations = new ArrayList<>(transformations);
        this.originalAttributeValues = new LinkedHashMap<>(originalAttributeValues);
    }

    public List<Transformation> transformations() {
        return transformations;
    }

    public Map<Holder<Attribute>, Double> originalAttributeValues() {
        return Map.copyOf(originalAttributeValues);
    }

    private List<AttributeBaseValue> originalAttributeValuesAsList() {
        return originalAttributeValues.entrySet().stream()
                .map(entry -> new AttributeBaseValue(entry.getKey(), entry.getValue()))
                .toList();
    }

    private static Map<Holder<Attribute>, Double> toMap(List<AttributeBaseValue> values) {
        Map<Holder<Attribute>, Double> result = new LinkedHashMap<>();
        values.forEach(value -> result.put(value.attribute(), value.value()));
        return result;
    }
}
