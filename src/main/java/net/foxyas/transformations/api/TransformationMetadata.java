package net.foxyas.transformations.api;

import java.util.Optional;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

record TransformationMetadata(Optional<Component> title, Optional<Component> description) {
    static final MapCodec<TransformationMetadata> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ComponentSerialization.CODEC.optionalFieldOf("title").forGetter(TransformationMetadata::title),
            ComponentSerialization.CODEC.optionalFieldOf("description").forGetter(TransformationMetadata::description)
    ).apply(instance, TransformationMetadata::new));
}
