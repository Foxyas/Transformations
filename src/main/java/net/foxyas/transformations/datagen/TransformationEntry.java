package net.foxyas.transformations.datagen;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

import net.foxyas.transformations.api.Transformation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;

/**
 * A Java-defined transformation entry with optional generated title and description metadata.
 */
public final class TransformationEntry implements Supplier<Transformation> {
    private final ResourceKey<Transformation> key;
    private final Supplier<? extends Transformation> factory;
    private final Optional<Component> title;
    private final List<Component> descriptions;

    private TransformationEntry(
            ResourceKey<Transformation> key,
            Supplier<? extends Transformation> factory,
            Optional<Component> title,
            List<Component> descriptions) {
        this.key = Objects.requireNonNull(key);
        this.factory = Objects.requireNonNull(factory);
        this.title = Objects.requireNonNull(title);
        this.descriptions = List.copyOf(descriptions);
    }

    public static Builder builder(
            ResourceKey<Transformation> key,
            Supplier<? extends Transformation> factory) {
        return new Builder(key, factory);
    }

    public ResourceKey<Transformation> key() {
        return key;
    }

    @Override
    public Transformation get() {
        Transformation transformation = Objects.requireNonNull(
                factory.get(), "Transformation factory returned null for " + key);
        title.ifPresent(transformation::setTitle);
        if (!descriptions.isEmpty()) {
            transformation.setDescriptions(descriptions);
        }
        return transformation;
    }

    public static final class Builder {
        private final ResourceKey<Transformation> key;
        private final Supplier<? extends Transformation> factory;
        private Optional<Component> title = Optional.empty();
        private final List<Component> descriptions = new ArrayList<>();

        private Builder(
                ResourceKey<Transformation> key,
                Supplier<? extends Transformation> factory) {
            this.key = Objects.requireNonNull(key);
            this.factory = Objects.requireNonNull(factory);
        }

        public Builder title(Component title) {
            this.title = Optional.of(Objects.requireNonNull(title));
            return this;
        }

        public Builder description(Component description) {
            descriptions.add(Objects.requireNonNull(description));
            return this;
        }

        public Builder descriptions(Collection<? extends Component> descriptions) {
            this.descriptions.clear();
            descriptions.forEach(description -> this.descriptions.add(Objects.requireNonNull(description)));
            return this;
        }

        public TransformationEntry build() {
            return new TransformationEntry(key, factory, title, descriptions);
        }
    }
}
