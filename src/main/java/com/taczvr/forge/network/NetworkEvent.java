package com.taczvr.forge.network;

import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.Executor;

public final class NetworkEvent {
    private NetworkEvent() {
    }

    /**
     * What a message handler gets to know. Handlers run on the network thread, {@link #enqueueWork} goes to the game's.
     */
    public static final class Context {
        private final Executor gameThread;
        @Nullable
        private final ServerPlayer sender;

        public Context(Executor gameThread, @Nullable ServerPlayer sender) {
            this.gameThread = gameThread;
            this.sender = sender;
        }

        public void enqueueWork(Runnable work) {
            this.gameThread.execute(work);
        }

        /**
         * The player it came from, null on the client.
         */
        @Nullable
        public ServerPlayer getSender() {
            return this.sender;
        }

        /**
         * Fabric doesn't ask, it's here to keep the handlers the same as on Forge.
         */
        public void setPacketHandled(boolean handled) {
        }
    }
}
