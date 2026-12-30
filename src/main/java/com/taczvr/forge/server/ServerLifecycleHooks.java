package com.taczvr.forge.server;

import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

public final class ServerLifecycleHooks {
    @Nullable
    private static volatile MinecraftServer current;

    private ServerLifecycleHooks() {
    }

    /**
     * The running server, the integrated one in single player.
     */
    @Nullable
    public static MinecraftServer getCurrentServer() {
        return current;
    }

    public static void setCurrentServer(@Nullable MinecraftServer server) {
        current = server;
    }
}
