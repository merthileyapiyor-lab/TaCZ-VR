package com.taczvr.forge.network;

import com.taczvr.forge.server.ServerLifecycleHooks;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Collection;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Which players a message goes to.
 */
public final class PacketDistributor<T> {
    public static final PacketDistributor<ServerPlayer> PLAYER = new PacketDistributor<>(List::of);
    /**
     * Everyone who has the entity in view, not the entity itself.
     */
    public static final PacketDistributor<Entity> TRACKING_ENTITY = new PacketDistributor<>(PlayerLookup::tracking);
    public static final PacketDistributor<Void> ALL = new PacketDistributor<>(nothing -> {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server == null ? List.of() : PlayerLookup.all(server);
    });

    public record PacketTarget(Supplier<Collection<ServerPlayer>> players) {
    }

    private final Function<T, Collection<ServerPlayer>> players;

    private PacketDistributor(Function<T, Collection<ServerPlayer>> players) {
        this.players = players;
    }

    public PacketTarget with(Supplier<? extends T> target) {
        return new PacketTarget(() -> this.players.apply(target.get()));
    }

    public PacketTarget noArg() {
        return new PacketTarget(() -> this.players.apply(null));
    }
}
