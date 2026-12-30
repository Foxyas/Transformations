package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;

import java.util.Optional;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public abstract class Transformation {
    public static final Codec<Transformation> CODEC = TransformationType.CODEC;

    private Optional<Component> title = Optional.empty();
    private Optional<Component> description = Optional.empty();

    public abstract TransformationType<? extends Transformation> type();

    public abstract TransformationRenderer renderer();

    public final Optional<Component> title() {
        return title;
    }

    public final Optional<Component> description() {
        return description;
    }

    public final void setTitle(Component title) {
        this.title = Optional.of(title);
    }

    public final void setDescription(Component description) {
        this.description = Optional.of(description);
    }

    public final Component getTitle(Identifier id) {
        return title.filter(component -> !component.getString().isBlank())
                .orElseGet(() -> Component.translatable(getDescriptionId(id)));
    }

    public final Component getDescription(Identifier id) {
        return description.filter(component -> !component.getString().isBlank())
                .orElseGet(() -> Component.translatable(getDescriptionId(id) + ".description"));
    }

    public static String getDescriptionId(Identifier id) {
        return "transformation." + id.getNamespace() + "." + id.getPath();
    }

    final TransformationMetadata metadata() {
        return new TransformationMetadata(title, description);
    }

    final void setMetadata(TransformationMetadata metadata) {
        title = metadata.title();
        description = metadata.description();
    }
}