package net.foxyas.transformations.registry;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.api.instance.TransformationInstance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public final class TransformationAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Transformations.MODID);

    private static final StreamCodec<RegistryFriendlyByteBuf, Transformation> TRANSFORMATION_STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(Transformation.CODEC);
    private static final StreamCodec<RegistryFriendlyByteBuf, TransformationInstance> INSTANCE_STREAM_CODEC =
            ByteBufCodecs.collection(ArrayList::new, TRANSFORMATION_STREAM_CODEC)
                    .map(
                            TransformationInstance::new,
                            instance -> new ArrayList<>(instance.transformations()));

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<TransformationInstance>> TRANSFORMATIONS =
            ATTACHMENT_TYPES.register("transformations",
                    () -> AttachmentType.builder(() -> new TransformationInstance(List.of()))
                            .serialize(TransformationInstance.CODEC)
                            .copyOnDeath()
                            .sync(INSTANCE_STREAM_CODEC)
                            .build());

    private TransformationAttachments() {}

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    public static TransformationInstance getTransformationOf(LivingEntity entity) {
        return entity.getData(TRANSFORMATIONS);
    }

    public static void setTransformationFor(LivingEntity entity, List<Transformation> transformations) {
        setTransformationFor(entity, new TransformationInstance(transformations));
    }

    public static void setTransformationFor(LivingEntity entity, TransformationInstance instance) {
        entity.setData(TRANSFORMATIONS, instance);
    }
}
