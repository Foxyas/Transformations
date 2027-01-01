package net.foxyas.transformations.datagen;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.resources.ResourceKey;

/**
 * Collects Java-defined entries for one datapack registry and exposes them as a vanilla bootstrap.
 */
public final class DatapackRegistryBuilder<T> {
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final Map<ResourceKey<T>, Supplier<? extends T>> entries = new LinkedHashMap<>();

    private DatapackRegistryBuilder(ResourceKey<? extends Registry<T>> registryKey) {
        this.registryKey = Objects.requireNonNull(registryKey);
    }

    public static <T> DatapackRegistryBuilder<T> create(ResourceKey<? extends Registry<T>> registryKey) {
        return new DatapackRegistryBuilder<>(registryKey);
    }

    public DatapackRegistryBuilder<T> add(ResourceKey<T> key, Supplier<? extends T> factory) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(factory);
        if (!key.isFor(registryKey)) {
            throw new IllegalArgumentException(key + " does not belong to datapack registry " + registryKey);
        }
        if (entries.putIfAbsent(key, factory) != null) {
            throw new IllegalStateException("Duplicate datapack registry key: " + key);
        }
        return this;
    }

    public DatapackRegistryBuilder<T> add(ResourceKey<T> key, T value) {
        Objects.requireNonNull(value);
        return add(key, () -> value);
    }

    public ResourceKey<? extends Registry<T>> registryKey() {
        return registryKey;
    }

    public SingleRegistryBootstrap<T> build() {
        Map<ResourceKey<T>, Supplier<? extends T>> entriesCopy =
                Collections.unmodifiableMap(new LinkedHashMap<>(entries));
        return context -> entriesCopy.forEach((key, factory) -> context.register(
                key,
                Objects.requireNonNull(factory.get(), "Datapack registry factory returned null for " + key)));
    }
}
