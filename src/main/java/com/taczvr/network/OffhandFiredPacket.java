package com.taczvr.network;

import com.taczvr.client.RemoteGunEffects;
import net.minecraft.network.FriendlyByteBuf;
import net.fabricmc.api.EnvType;
import com.taczvr.forge.fml.DistExecutor;
import com.taczvr.forge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server to client: this player fired their off-hand gun, show its muzzle flash.
 */
public record OffhandFiredPacket(int entityId) {
    public static void encode(OffhandFiredPacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.entityId);
    }

    public static OffhandFiredPacket decode(FriendlyByteBuf buf) {
        return new OffhandFiredPacket(buf.readVarInt());
    }

    public static void handle(OffhandFiredPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(EnvType.CLIENT, () -> () -> RemoteGunEffects.offhandFired(msg.entityId)));
        ctx.setPacketHandled(true);
    }
}
