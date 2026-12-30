package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public record AttributeModifierData(
        Holder<Attribute> attribute,
        Identifier id,
        double amount,
        AttributeModifier.Operation operation) {
    public static final Codec<AttributeModifierData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Attribute.CODEC.fieldOf("attribute").forGetter(AttributeModifierData::attribute),
            Identifier.CODEC.fieldOf("id").forGetter(AttributeModifierData::id),
            Codec.DOUBLE.fieldOf("amount").forGetter(AttributeModifierData::amount),
            AttributeModifier.Operation.CODEC.fieldOf("operation").forGetter(AttributeModifierData::operation)
    ).apply(instance, AttributeModifierData::new));

    public AttributeModifier toModifier() {
        return new AttributeModifier(id, amount, operation);
    }
}
