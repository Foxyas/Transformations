package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;

public record AttributeBaseValue(Holder<Attribute> attribute, double value) {
    public static final Codec<AttributeBaseValue> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Attribute.CODEC.fieldOf("attribute").forGetter(AttributeBaseValue::attribute),
            Codec.DOUBLE.fieldOf("value").forGetter(AttributeBaseValue::value)
    ).apply(instance, AttributeBaseValue::new));
}
