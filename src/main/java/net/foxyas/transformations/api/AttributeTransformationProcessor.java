package net.foxyas.transformations.api;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.foxyas.transformations.api.instance.TransformationInstance;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;

public final class AttributeTransformationProcessor {
    private AttributeTransformationProcessor() {}

    public static Map<Holder<Attribute>, Double> apply(
            LivingEntity entity,
            TransformationInstance previous,
            List<Transformation> transformations) {
        removeModifiers(entity, previous.transformations());
        previous.originalAttributeValues().forEach((attribute, value) -> {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance != null) {
                instance.setBaseValue(value);
            }
        });

        Map<Holder<Attribute>, Double> originalValues = new LinkedHashMap<>();
        for (Transformation transformation : transformations) {
            if (!(transformation instanceof AttributeTransformation attributeTransformation)) {
                continue;
            }

            for (AttributeBaseValue baseValue : attributeTransformation.baseValues()) {
                AttributeInstance instance = entity.getAttribute(baseValue.attribute());
                if (instance == null) {
                    continue;
                }
                originalValues.putIfAbsent(baseValue.attribute(), instance.getBaseValue());
                instance.setBaseValue(baseValue.value());
            }

            for (AttributeModifierData modifierData : attributeTransformation.modifiers()) {
                AttributeInstance instance = entity.getAttribute(modifierData.attribute());
                if (instance != null) {
                    instance.addOrUpdateTransientModifier(modifierData.toModifier());
                }
            }
        }
        return originalValues;
    }

    private static void removeModifiers(LivingEntity entity, List<Transformation> transformations) {
        for (Transformation transformation : transformations) {
            if (!(transformation instanceof AttributeTransformation attributeTransformation)) {
                continue;
            }
            for (AttributeModifierData modifierData : attributeTransformation.modifiers()) {
                AttributeInstance instance = entity.getAttribute(modifierData.attribute());
                if (instance != null) {
                    instance.removeModifier(modifierData.id());
                }
            }
        }
    }
}
