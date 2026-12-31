package net.foxyas.transformations.api.instance;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.foxyas.transformations.api.AttributeBaseValue;
import net.foxyas.transformations.api.Transformation;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;

public class TransformationInstance implements ValueIOSerializable {
    public static final String EXTRA_DATA_KEY = "data";

    public static final TransformationInstance EMPTY = new TransformationInstance(List.of());
    public static final MapCodec<TransformationInstance> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Transformation.CODEC.listOf().fieldOf("transformations").forGetter(TransformationInstance::transformations),
            AttributeBaseValue.CODEC.listOf()
                    .optionalFieldOf("original_attribute_values", List.of())
                    .forGetter(TransformationInstance::originalAttributeValuesAsList),
            CompoundTag.CODEC
                    .optionalFieldOf(EXTRA_DATA_KEY, new CompoundTag())
                    .forGetter(TransformationInstance::extraData)
    ).apply(instance, TransformationInstance::new));

    private final List<Transformation> transformations;
    private final Map<Holder<Attribute>, Double> originalAttributeValues;
    private final CompoundTag extraData;

    public TransformationInstance(List<Transformation> transformations) {
        this(transformations, Map.of(), new CompoundTag());
    }

    public TransformationInstance(List<Transformation> transformations, List<AttributeBaseValue> originalAttributeValues) {
        this(transformations, toMap(originalAttributeValues), new CompoundTag());
    }

    public TransformationInstance(
            List<Transformation> transformations,
            Map<Holder<Attribute>, Double> originalAttributeValues) {
        this(transformations, originalAttributeValues, new CompoundTag());
    }

    public TransformationInstance(
            List<Transformation> transformations,
            List<AttributeBaseValue> originalAttributeValues,
            CompoundTag extraData) {
        this(transformations, toMap(originalAttributeValues), extraData);
    }

    public TransformationInstance(
            List<Transformation> transformations,
            Map<Holder<Attribute>, Double> originalAttributeValues,
            CompoundTag extraData) {
        this.transformations = List.copyOf(transformations);
        this.originalAttributeValues = new LinkedHashMap<>(originalAttributeValues);
        this.extraData = extraData == null ? new CompoundTag() : extraData.copy();
    }

    public List<Transformation> transformations() {
        return transformations;
    }

    public Map<Holder<Attribute>, Double> originalAttributeValues() {
        return Map.copyOf(originalAttributeValues);
    }

    public CompoundTag extraData() {
        return extraData;
    }

    /** Replaces extra data from a {@link ValueInput} (for {@link ValueIOSerializable} / attachment reads). */
    public void readExtraData(ValueInput input) {
        clearExtraData();
        input.read(EXTRA_DATA_KEY, CompoundTag.CODEC).ifPresent(tag -> extraData.merge(tag.copy()));
    }

    /** Writes extra data into a {@link ValueOutput} (for {@link ValueIOSerializable} / attachment writes). */
    public void saveExtraData(ValueOutput output) {
        Objects.requireNonNull(output, "output");
        if (!extraData.isEmpty()) {
            output.store(EXTRA_DATA_KEY, CompoundTag.CODEC, extraData.copy());
        }
    }

    public void editExtraData(Consumer<CompoundTag> editor) {
        Objects.requireNonNull(editor, "editor").accept(extraData);
    }

    public void clearExtraData() {
        for (String key : List.copyOf(extraData.keySet())) {
            extraData.remove(key);
        }
    }

    @Override
    public void serialize(ValueOutput output) {
        output.store(CODEC, this);
    }

    @Override
    public void deserialize(ValueInput input) {
        input.read(CODEC).ifPresent(loaded -> {
            readExtraData(input);
            originalAttributeValues.clear();
            originalAttributeValues.putAll(loaded.originalAttributeValues);
        });
    }

    /** Called when this instance is applied to an entity. */
    public void onTransform(LivingEntity entity) {
        for (Transformation transformation : transformations) {
            transformation.onTransform(entity, this);
        }
    }

    /** Called when this instance is removed/cleared from an entity. */
    public void onUntransform(LivingEntity entity) {
        for (Transformation transformation : transformations) {
            transformation.onUntransform(entity, this);
        }
    }

    /** Optional per-tick hook for instance-scoped abilities or timers. */
    public void tick(LivingEntity entity) {
        for (Transformation transformation : transformations) {
            transformation.tick(entity, this);
        }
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