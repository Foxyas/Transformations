package net.foxyas.transformations.registry;

import java.util.ArrayList;
import java.util.List;

import net.foxyas.transformations.Transformations;
import net.foxyas.transformations.api.Transformation;
import net.foxyas.transformations.api.instance.ClientTransformationInstance;
import net.foxyas.transformations.api.instance.RemoteTransformationInstance;
import net.foxyas.transformations.api.instance.ServerTransformationInstance;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class TransformationAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Transformations.MODID);

    private static final StreamCodec<RegistryFriendlyByteBuf, Transformation> TRANSFORMATION_STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(Transformation.CODEC);
    private static final StreamCodec<RegistryFriendlyByteBuf, RemoteTransformationInstance> REMOTE_INSTANCE_STREAM_CODEC =
            ByteBufCodecs.collection(ArrayList::new, TRANSFORMATION_STREAM_CODEC)
                    .map(
                            transformations -> new RemoteTransformationInstance(transformations),
                            instance -> new ArrayList<>(instance.transformations()));

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ServerTransformationInstance>> SERVER =
            ATTACHMENT_TYPES.register("server_transformations",
                    () -> AttachmentType.builder(() -> ServerTransformationInstance.EMPTY)
                            .serialize(ServerTransformationInstance.CODEC)
                            .copyOnDeath()
                            .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<RemoteTransformationInstance>> REMOTE =
            ATTACHMENT_TYPES.register("remote_transformations",
                    () -> AttachmentType.builder(() -> RemoteTransformationInstance.EMPTY)
                            .sync(REMOTE_INSTANCE_STREAM_CODEC)
                            .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ClientTransformationInstance>> CLIENT =
            ATTACHMENT_TYPES.register("client_transformations",
                    () -> AttachmentType.builder(() -> ClientTransformationInstance.EMPTY)
                            .build());

    private TransformationAttachments() {}

    public static void register(IEventBus modEventBus) {
        ATTACHMENT_TYPES.register(modEventBus);
    }

    public static List<Transformation> serverTransformations(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(SERVER).transformations();
    }

    public static void setServerTransformations(
            net.minecraft.world.entity.LivingEntity entity,
            List<Transformation> transformations) {
        entity.setData(SERVER, new ServerTransformationInstance(transformations));
        entity.setData(REMOTE, new RemoteTransformationInstance(transformations));
    }

    public static List<Transformation> remoteTransformations(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(REMOTE).transformations();
    }

    public static void setRemoteTransformations(
            net.minecraft.world.entity.LivingEntity entity,
            List<Transformation> transformations) {
        entity.setData(REMOTE, new RemoteTransformationInstance(transformations));
    }

    public static List<Transformation> clientTransformations(net.minecraft.world.entity.LivingEntity entity) {
        return entity.getData(CLIENT).transformations();
    }

    public static void setClientTransformations(
            net.minecraft.world.entity.LivingEntity entity,
            List<Transformation> transformations) {
        entity.setData(CLIENT, new ClientTransformationInstance(transformations));
    }
}
