package net.foxyas.transformations.api;

import com.mojang.serialization.Codec;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

import net.foxyas.transformations.api.instance.TransformationInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;

public abstract class Transformation {
    public static final Codec<Transformation> CODEC = TransformationType.CODEC;

    private Optional<Component> title = Optional.empty();
    private List<Component> descriptions = List.of();

    public abstract TransformationType<? extends Transformation> type();

    public abstract TransformationRenderer getRenderer();

    public final Optional<Component> getTitle() {
        return title;
    }

    public final List<Component> getDescriptions() {
        return descriptions;
    }

    public final void setTitle(Component title) {
        this.title = Optional.of(title);
    }

    public final void setDescriptions(List<Component> descriptions) {
        this.descriptions = List.copyOf(descriptions);
    }

    public final Component getTitle(Identifier id) {
        return title.filter(component -> !component.getString().isBlank())
                .orElseGet(() -> Component.translatable(getDescriptionId(id)));
    }

    /**
     * Adds the description lines, like {@code Item#appendHoverText}.
     * Override to add custom or dynamic lines; call super to keep the default ones.
     */
    public void appendDescription(Identifier id, Consumer<Component> builder) {
        List<Component> custom = descriptions.stream()
                .filter(component -> !component.getString().isBlank())
                .toList();

        if (custom.isEmpty()) {
            builder.accept(Component.translatable(getDescriptionId(id) + ".description"));
        } else {
            custom.forEach(builder);
        }
    }

    /** All description lines, including the ones added by subclasses. */
    public final List<Component> getDescriptionLines(Identifier id) {
        List<Component> lines = new ArrayList<>();
        appendDescription(id, lines::add);
        return List.copyOf(lines);
    }

    // Saved transformations are decoded copies, so compare them by content
    @Override
    public boolean equals(Object other) {
        return this == other || other != null && getClass() == other.getClass()
                && title.equals(((Transformation) other).title)
                && descriptions.equals(((Transformation) other).descriptions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), title, descriptions);
    }

    public static String getDescriptionId(Identifier id) {
        return "transformation." + id.getNamespace() + "." + id.getPath();
    }

    final TransformationMetadata metadata() {
        return new TransformationMetadata(title, descriptions);
    }

    final void setMetadata(TransformationMetadata metadata) {
        title = metadata.title();
        descriptions = metadata.descriptions();
    }

    /**
     * Called when this transformation is applied to an entity.
     */
    public void onTransform(LivingEntity entity, TransformationInstance instance) {
    }

    /**
     * Called when this transformation is removed from an entity.
     */
    public void onUntransform(LivingEntity entity, TransformationInstance instance) {
    }

    /**
     * Optional per-tick hook while this transformation is active on an entity.
     */
    public void tick(LivingEntity entity, TransformationInstance instance) {
    }
}