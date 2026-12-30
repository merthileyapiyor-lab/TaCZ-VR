package com.taczvr.forge.client;

import cn.sh1rocu.tacz.api.event.InputEvent;
import cn.sh1rocu.tacz.api.event.RenderPlayerEvent;
import com.taczvr.forge.client.event.ClientPlayerNetworkEvent;
import com.taczvr.forge.client.event.RenderGuiEvent;
import com.taczvr.forge.client.event.RenderLevelStageEvent;
import com.taczvr.forge.client.event.ScreenEvent;
import com.taczvr.forge.common.MinecraftForge;
import com.taczvr.forge.event.TickEvent;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;

/**
 * Passes Fabric's and TaCZ's client callbacks on to {@link MinecraftForge#EVENT_BUS}. Name tags and the end of the level
 * come from the mixins in {@code com.taczvr.mixin.fabric}.
 */
public final class FabricClientEvents {
    private FabricClientEvents() {
    }

    public static void init() {
        ClientTickEvents.START_CLIENT_TICK.register(mc -> post(new TickEvent.ClientTickEvent(TickEvent.Phase.START)));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> post(new TickEvent.ClientTickEvent(TickEvent.Phase.END)));
        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> post(new ScreenEvent.Init.Post(screen)));
        HudRenderCallback.EVENT.register((graphics, partialTick) -> post(new RenderGuiEvent.Post(graphics, partialTick)));
        WorldRenderEvents.AFTER_ENTITIES.register(context -> stage(RenderLevelStageEvent.Stage.AFTER_ENTITIES, context));
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> stage(RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS, context));
        // it can come from the network thread
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> mc.execute(() -> post(new ClientPlayerNetworkEvent.LoggingOut())));
        InputEvent.InteractionKeyMappingTriggered.EVENT.register(FabricClientEvents::post);
        RenderPlayerEvent.PRE.register(FabricClientEvents::post);
    }

    private static void stage(RenderLevelStageEvent.Stage stage, WorldRenderContext context) {
        post(new RenderLevelStageEvent(stage, context.matrixStack(), context.tickDelta(), context.camera()));
    }

    private static void post(Object event) {
        MinecraftForge.EVENT_BUS.post(event);
    }
}
