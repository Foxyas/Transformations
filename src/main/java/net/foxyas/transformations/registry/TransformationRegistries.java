package net.foxyas.transformations.registry;

import com.mojang.serialization.Codec;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.api.TransformationRendererType;
import net.foxyas.transformations.api.TransformationType;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;

public final class TransformationRegistries {
    public static final ResourceKey<Registry<TransformationType<?>>> TRANSFORMATION_TYPES =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Transformations.MODID, "transformation_type"));
    public static final ResourceKey<Registry<TransformationRendererType<?>>> TRANSFORMATION_RENDERER_TYPES =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Transformations.MODID, "transformation_renderer_type"));
    public static final ResourceKey<Registry<Transformation>> TRANSFORMATIONS =
            ResourceKey.createRegistryKey(Identifier.fromNamespaceAndPath(Transformations.MODID, "transformation"));

    public static final Registry<TransformationType<?>> TRANSFORMATION_TYPE_REGISTRY =
            new RegistryBuilder<>(TRANSFORMATION_TYPES).create();
    public static final Registry<TransformationRendererType<?>> TRANSFORMATION_RENDERER_TYPE_REGISTRY =
            new RegistryBuilder<>(TRANSFORMATION_RENDERER_TYPES).create();

    static final DeferredRegister<TransformationType<?>> TRANSFORMATION_TYPE_ENTRIES =
            DeferredRegister.create(TRANSFORMATION_TYPES, Transformations.MODID);
    static final DeferredRegister<TransformationRendererType<?>> TRANSFORMATION_RENDERER_TYPE_ENTRIES =
            DeferredRegister.create(TRANSFORMATION_RENDERER_TYPES, Transformations.MODID);

    private TransformationRegistries() {}

    static void register(IEventBus modEventBus) {
        modEventBus.addListener(TransformationRegistries::createRegistries);
        modEventBus.addListener(TransformationRegistries::registerDatapackRegistries);
        TRANSFORMATION_TYPE_ENTRIES.register(modEventBus);
        TRANSFORMATION_RENDERER_TYPE_ENTRIES.register(modEventBus);
    }

    private static void createRegistries(NewRegistryEvent event) {
        event.register(TRANSFORMATION_TYPE_REGISTRY);
        event.register(TRANSFORMATION_RENDERER_TYPE_REGISTRY);
    }

    private static void registerDatapackRegistries(NewDatapackRegistryEvent event) {
        Codec<Transformation> codec = Transformation.CODEC;
        event.worldRegistry(TRANSFORMATIONS, codec, codec);
    }
}