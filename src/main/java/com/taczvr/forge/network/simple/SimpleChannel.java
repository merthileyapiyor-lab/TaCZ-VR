package com.taczvr.forge.network.simple;

import com.taczvr.TaczVR;
import com.taczvr.forge.network.NetworkDirection;
import com.taczvr.forge.network.NetworkEvent;
import com.taczvr.forge.network.PacketDistributor;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * All of this mod's messages over one Fabric channel: a byte says which message, then its content. The protocol
 * version is part of the channel's id, so another version of the mod counts as not having it, like a game without the
 * mod. Nothing is sent to a side that doesn't have the channel.
 */
public final class SimpleChannel {
    private record Message<M>(int id, Class<M> type, BiConsumer<M, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, M> decoder,
                              BiConsumer<M, Supplier<NetworkEvent.Context>> handler, NetworkDirection direction) {
        void receive(FriendlyByteBuf buf, NetworkEvent.Context context) {
            M message = this.decoder.apply(buf);
            this.handler.accept(message, () -> context);
        }
    }

    private final ResourceLocation id;
    private final Map<Integer, Message<?>> byId = new HashMap<>();
    private final Map<Class<?>, Message<?>> byType = new HashMap<>();

    public SimpleChannel(ResourceLocation name, String protocol) {
        this.id = name.withSuffix("/" + protocol);
    }

    public ResourceLocation id() {
        return this.id;
    }

    public <M> void registerMessage(int id, Class<M> type, BiConsumer<M, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, M> decoder,
                                    BiConsumer<M, Supplier<NetworkEvent.Context>> handler, Optional<NetworkDirection> direction) {
        Message<M> message = new Message<>(id, type, encoder, decoder, handler, direction.orElseThrow());
        if (this.byId.put(id, message) != null || this.byType.put(type, message) != null) {
            throw new IllegalArgumentException("Message " + id + " (" + type + ") is there twice");
        }
    }

    /**
     * Starts listening, once every message is registered.
     */
    public void open() {
        ServerPlayNetworking.registerGlobalReceiver(this.id, (server, player, handler, buf, responseSender) ->
                receive(buf, NetworkDirection.PLAY_TO_SERVER, server, player));
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            ClientSide.listen(this);
        }
    }

    void receive(FriendlyByteBuf buf, NetworkDirection direction, Executor gameThread, @Nullable ServerPlayer sender) {
        int id = buf.readUnsignedByte();
        Message<?> message = this.byId.get(id);
        if (message == null || message.direction() != direction) {
            TaczVR.LOGGER.warn("Ignored a message this side doesn't take: {}", id);
            return;
        }
        message.receive(buf, new NetworkEvent.Context(gameThread, sender));
    }

    @SuppressWarnings("unchecked")
    private <M> FriendlyByteBuf write(M content, NetworkDirection direction) {
        Message<M> message = (Message<M>) this.byType.get(content.getClass());
        if (message == null || message.direction() != direction) {
            throw new IllegalArgumentException(content.getClass() + " isn't a message for " + direction);
        }
        FriendlyByteBuf buf = PacketByteBufs.create();
        buf.writeByte(message.id());
        message.encoder().accept(content, buf);
        return buf;
    }

    /**
     * Whether the game at the other end of the connection has this mod.
     */
    public boolean isRemotePresent(Connection connection) {
        if (connection.getPacketListener() instanceof ServerGamePacketListenerImpl server) {
            return ServerPlayNetworking.canSend(server, this.id);
        }
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT && ClientSide.canSend(this);
    }

    public void sendToServer(Object message) {
        if (ClientSide.canSend(this)) {
            ClientSide.send(this, write(message, NetworkDirection.PLAY_TO_SERVER));
        }
    }

    public void send(PacketDistributor.PacketTarget target, Object message) {
        for (ServerPlayer player : target.players().get()) {
            if (player.connection != null && ServerPlayNetworking.canSend(player, this.id)) {
                ServerPlayNetworking.send(player, this.id, write(message, NetworkDirection.PLAY_TO_CLIENT));
            }
        }
    }

    /**
     * Its own class: a dedicated server never loads it.
     */
    private static final class ClientSide {
        static void listen(SimpleChannel channel) {
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.registerGlobalReceiver(channel.id,
                    (client, handler, buf, responseSender) -> channel.receive(buf, NetworkDirection.PLAY_TO_CLIENT, client, null));
        }

        static boolean canSend(SimpleChannel channel) {
            return net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.canSend(channel.id);
        }

        static void send(SimpleChannel channel, FriendlyByteBuf buf) {
            net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(channel.id, buf);
        }
    }
}
