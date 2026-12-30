package com.taczvr.network;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;

/**
 * The bits of Forge's NetworkEvent the packets use, on top of NeoForge's payload context, so the packets stay the same
 * as in the Forge version.
 */
public final class NetworkEvent {
    private NetworkEvent() {
    }

    public static final class Context {
        private final IPayloadContext context;

        Context(IPayloadContext context) {
            this.context = context;
        }

        /**
         * The player who sent it, null on the client.
         */
        @Nullable
        public ServerPlayer getSender() {
            return this.context.flow().isServerbound() && this.context.player() instanceof ServerPlayer player ? player : null;
        }

        public void enqueueWork(Runnable work) {
            this.context.enqueueWork(work);
        }

        public void setPacketHandled(boolean handled) {
            // NeoForge has no such mark
        }
    }
}
