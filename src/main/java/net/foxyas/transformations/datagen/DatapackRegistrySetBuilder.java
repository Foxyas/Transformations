package net.foxyas.transformations.datagen;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.resources.ResourceKey;

/**
 * Groups vanilla datapack registry bootstraps so related Java entries can be generated together.
 */
public final class DatapackRegistrySetBuilder implements MultiRegistryBootstrap {
    private final Map<ResourceKey<? extends Registry<?>>, RegistryBootstrap> registries = new LinkedHashMap<>();

    public <T> DatapackRegistrySetBuilder add(
            ResourceKey<? extends Registry<T>> registryKey,
            SingleRegistryBootstrap<T> bootstrap) {
        Objects.requireNonNull(registryKey);
        Objects.requireNonNull(bootstrap);
        if (registries.putIfAbsent(registryKey, getter -> bootstrap.run(getter.get(registryKey))) != null) {
            throw new IllegalStateException("Duplicate datapack registry bootstrap: " + registryKey);
        }
        return this;
    }

    public <T> DatapackRegistrySetBuilder add(DatapackRegistryBuilder<T> builder) {
        return add(builder.registryKey(), builder.build());
    }

    @Override
    public Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
        return Set.copyOf(registries.keySet());
    }

    @Override
    public void run(BootstrapGetter getter) {
        registries.values().forEach(bootstrap -> bootstrap.run(getter));
    }

    @FunctionalInterface
    private interface RegistryBootstrap {
        void run(BootstrapGetter getter);
    }
}
