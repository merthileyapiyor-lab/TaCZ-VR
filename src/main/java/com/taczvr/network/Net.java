package com.taczvr.network;

import com.taczvr.TaczVR;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * This mod's packets. NeoForge replaced Forge's SimpleChannel with one payload type per packet; {@link Channel} wraps
 * that so the packets and everything sending them stay the same as in the Forge version.
 */
public final class Net {
    private static final String PROTOCOL = "13";

    public static final Channel CHANNEL = new Channel();

    private static final Map<Class<?>, CustomPacketPayload.Type<Payload<?>>> TYPES = new HashMap<>();

    /**
     * One of our packets on its way.
     */
    private record Payload<T>(CustomPacketPayload.Type<Payload<?>> type, T packet) implements CustomPacketPayload {
    }

    private Net() {
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(Net::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        // optional lets vanilla/unmodded peers join, the aim fix then simply falls back to the Vivecraft pose
        PayloadRegistrar registrar = event.registrar(PROTOCOL).optional();
        registerMessage(registrar, VrAimPacket.class, PacketFlow.SERVERBOUND, VrAimPacket::encode, VrAimPacket::decode, VrAimPacket::handle);
        registerMessage(registrar, HandoffPacket.class, PacketFlow.SERVERBOUND, HandoffPacket::encode, HandoffPacket::decode, HandoffPacket::handle);
        registerMessage(registrar, DetachAttachmentPacket.class, PacketFlow.SERVERBOUND, DetachAttachmentPacket::encode, DetachAttachmentPacket::decode, DetachAttachmentPacket::handle);
        registerMessage(registrar, VrMagazinePacket.class, PacketFlow.SERVERBOUND, VrMagazinePacket::encode, VrMagazinePacket::decode, VrMagazinePacket::handle);
        registerMessage(registrar, MagazineStatePacket.class, PacketFlow.SERVERBOUND, MagazineStatePacket::encode, MagazineStatePacket::decode, MagazineStatePacket::handle);
        registerMessage(registrar, RemoteMagazinePacket.class, PacketFlow.CLIENTBOUND, RemoteMagazinePacket::encode, RemoteMagazinePacket::decode, RemoteMagazinePacket::handle);
        registerMessage(registrar, AssistPacket.class, PacketFlow.SERVERBOUND, AssistPacket::encode, AssistPacket::decode, AssistPacket::handle);
        registerMessage(registrar, AssistAllowedPacket.class, PacketFlow.CLIENTBOUND, AssistAllowedPacket::encode, AssistAllowedPacket::decode, AssistAllowedPacket::handle);
        registerMessage(registrar, GameCommandPacket.class, PacketFlow.SERVERBOUND, GameCommandPacket::encode, GameCommandPacket::decode, GameCommandPacket::handle);
        registerMessage(registrar, HighFivePacket.class, PacketFlow.SERVERBOUND, HighFivePacket::encode, HighFivePacket::decode, HighFivePacket::handle);
        registerMessage(registrar, HighFiveFeltPacket.class, PacketFlow.CLIENTBOUND, HighFiveFeltPacket::encode, HighFiveFeltPacket::decode, HighFiveFeltPacket::handle);
        registerMessage(registrar, OffhandShootPacket.class, PacketFlow.SERVERBOUND, OffhandShootPacket::encode, OffhandShootPacket::decode, OffhandShootPacket::handle);
        registerMessage(registrar, OffhandReloadPacket.class, PacketFlow.SERVERBOUND, OffhandReloadPacket::encode, OffhandReloadPacket::decode, OffhandReloadPacket::handle);
        registerMessage(registrar, OffhandFiredPacket.class, PacketFlow.CLIENTBOUND, OffhandFiredPacket::encode, OffhandFiredPacket::decode, OffhandFiredPacket::handle);
        registerMessage(registrar, FlashPacket.class, PacketFlow.CLIENTBOUND, FlashPacket::encode, FlashPacket::decode, FlashPacket::handle);
        registerMessage(registrar, KnifeStabPacket.class, PacketFlow.SERVERBOUND, KnifeStabPacket::encode, KnifeStabPacket::decode, KnifeStabPacket::handle);
        registerMessage(registrar, MedkitPacket.class, PacketFlow.SERVERBOUND, MedkitPacket::encode, MedkitPacket::decode, MedkitPacket::handle);
        registerMessage(registrar, NvgTogglePacket.class, PacketFlow.SERVERBOUND, NvgTogglePacket::encode, NvgTogglePacket::decode, NvgTogglePacket::handle);
        registerMessage(registrar, ShopStatePacket.class, PacketFlow.CLIENTBOUND, ShopStatePacket::encode, ShopStatePacket::decode, ShopStatePacket::handle);
        registerMessage(registrar, ShopActionPacket.class, PacketFlow.SERVERBOUND, ShopActionPacket::encode, ShopActionPacket::decode, ShopActionPacket::handle);
        registerMessage(registrar, DownedPacket.class, PacketFlow.CLIENTBOUND, DownedPacket::encode, DownedPacket::decode, DownedPacket::handle);
        registerMessage(registrar, GrapplePacket.class, PacketFlow.CLIENTBOUND, GrapplePacket::encode, GrapplePacket::decode, GrapplePacket::handle);
        registerMessage(registrar, CarryHookPacket.class, PacketFlow.SERVERBOUND, CarryHookPacket::encode, CarryHookPacket::decode, CarryHookPacket::handle);
        registerMessage(registrar, ViewDistancePacket.class, PacketFlow.SERVERBOUND, ViewDistancePacket::encode, ViewDistancePacket::decode, ViewDistancePacket::handle);
        registerMessage(registrar, BackDrawPacket.class, PacketFlow.SERVERBOUND, BackDrawPacket::encode, BackDrawPacket::decode, BackDrawPacket::handle);
    }

    @SuppressWarnings("unchecked")
    private static <T> void registerMessage(PayloadRegistrar registrar, Class<T> packet, PacketFlow flow, BiConsumer<T, FriendlyByteBuf> encoder,
                                            Function<FriendlyByteBuf, T> decoder,
                                            BiConsumer<T, Supplier<NetworkEvent.Context>> handler) {
        CustomPacketPayload.Type<Payload<?>> type = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(TaczVR.MOD_ID, packet.getSimpleName().toLowerCase(Locale.ROOT)));
        TYPES.put(packet, type);
        StreamCodec<RegistryFriendlyByteBuf, Payload<?>> codec = StreamCodec.of(
                (buf, payload) -> encoder.accept((T) payload.packet(), buf), buf -> new Payload<>(type, decoder.apply(buf)));
        if (flow == PacketFlow.SERVERBOUND) {
            registrar.playToServer(type, codec, (payload, context) -> {
                NetworkEvent.Context ctx = new NetworkEvent.Context(context);
                handler.accept((T) payload.packet(), () -> ctx);
            });
        } else {
            registrar.playToClient(type, codec, (payload, context) -> {
                NetworkEvent.Context ctx = new NetworkEvent.Context(context);
                handler.accept((T) payload.packet(), () -> ctx);
            });
        }
    }

    /**
     * Sends the packets. Unlike NeoForge's own PacketDistributor it quietly skips whoever doesn't have this mod, the way
     * Forge's channel did.
     */
    public static final class Channel {
        private Channel() {
        }

        private static Payload<?> wrap(Object packet) {
            CustomPacketPayload.Type<Payload<?>> type = TYPES.get(packet.getClass());
            if (type == null) {
                throw new IllegalArgumentException("Not one of our packets: " + packet.getClass());
            }
            return new Payload<>(type, packet);
        }

        private static boolean accepts(Connection connection, CustomPacketPayload payload) {
            // a fake player's connection has no channel behind it
            return connection != null && connection.channel() != null
                    && NetworkRegistry.hasChannel(connection, ConnectionProtocol.PLAY, payload.type().id());
        }

        /**
         * Whether the other side has this mod.
         */
        public boolean isRemotePresent(Connection connection) {
            if (connection == null || connection.channel() == null) {
                return false;
            }
            for (CustomPacketPayload.Type<Payload<?>> type : TYPES.values()) {
                if (NetworkRegistry.hasChannel(connection, ConnectionProtocol.PLAY, type.id())) {
                    return true;
                }
            }
            return false;
        }

        public void sendToServer(Object packet) {
            ToServer.send(wrap(packet));
        }

        public void sendTo(ServerPlayer player, Object packet) {
            Payload<?> payload = wrap(packet);
            if (player.connection != null && accepts(player.connection.getConnection(), payload)) {
                PacketDistributor.sendToPlayer(player, payload);
            }
        }

        /**
         * To everyone who sees the entity, not to the player it is.
         */
        public void sendTracking(Entity entity, Object packet) {
            if (entity.level() instanceof ServerLevel level) {
                for (ServerPlayer player : level.getChunkSource().chunkMap.getPlayers(entity.chunkPosition(), false)) {
                    if (player != entity) {
                        sendTo(player, packet);
                    }
                }
            }
        }

        public void sendAll(Object packet) {
            if (ServerLifecycleHooks.getCurrentServer() != null) {
                for (ServerPlayer player : ServerLifecycleHooks.getCurrentServer().getPlayerList().getPlayers()) {
                    sendTo(player, packet);
                }
            }
        }
    }

    // on its own, so a dedicated server never loads the client class
    private static final class ToServer {
        static void send(Payload<?> payload) {
            var listener = Minecraft.getInstance().getConnection();
            if (listener != null && Channel.accepts(listener.getConnection(), payload)) {
                PacketDistributor.sendToServer(payload);
            }
        }
    }
}
