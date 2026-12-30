package com.taczvr.forge;

import cn.sh1rocu.tacz.api.event.EntityJoinLevelEvent;
import cn.sh1rocu.tacz.api.event.PlayerEvent;
import cn.sh1rocu.tacz.api.event.PlayerTickEvent;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import com.tacz.guns.api.event.common.EntityKillByGunEvent;
import com.tacz.guns.api.event.common.GunFireEvent;
import com.tacz.guns.api.event.common.GunReloadEvent;
import com.taczvr.ConfigCommands;
import com.taczvr.forge.common.MinecraftForge;
import com.taczvr.forge.event.TickEvent;
import com.taczvr.forge.event.server.ServerStoppingEvent;
import com.taczvr.forge.server.ServerLifecycleHooks;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Passes Fabric's and TaCZ's callbacks on to {@link MinecraftForge#EVENT_BUS}, both sides' part. Damage and death come
 * from the mixins in {@code com.taczvr.mixin.fabric}.
 */
public final class FabricEvents {
    private FabricEvents() {
    }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(ServerLifecycleHooks::setCurrentServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> post(new ServerStoppingEvent(server)));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> ServerLifecycleHooks.setCurrentServer(null));
        ServerTickEvents.START_SERVER_TICK.register(server -> post(new TickEvent.ServerTickEvent(TickEvent.Phase.START)));
        ServerTickEvents.END_SERVER_TICK.register(server -> post(new TickEvent.ServerTickEvent(TickEvent.Phase.END)));
        ServerTickEvents.START_WORLD_TICK.register(level -> post(new TickEvent.LevelTickEvent(TickEvent.Phase.START, level)));
        ServerTickEvents.END_WORLD_TICK.register(level -> post(new TickEvent.LevelTickEvent(TickEvent.Phase.END, level)));
        PlayerTickEvent.START.register(event -> post(new TickEvent.PlayerTickEvent(TickEvent.Phase.START, event.getEntity())));
        PlayerTickEvent.END.register(event -> post(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, event.getEntity())));
        PlayerEvent.LOGGED_IN.register(FabricEvents::post);
        PlayerEvent.LOGGED_OUT.register(FabricEvents::post);
        EntityJoinLevelEvent.CALLBACK.register(FabricEvents::post);

        GunFireEvent.CALLBACK.register(FabricEvents::post);
        GunReloadEvent.CALLBACK.register(FabricEvents::post);
        EntityHurtByGunEvent.POST.register(FabricEvents::post);
        EntityKillByGunEvent.CALLBACK.register(FabricEvents::post);

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> ConfigCommands.registerServer(dispatcher));
    }

    static void post(Object event) {
        MinecraftForge.EVENT_BUS.post(event);
    }
}
