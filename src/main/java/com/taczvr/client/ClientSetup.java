package com.taczvr.client;

import com.taczvr.TaczVR;
import com.taczvr.client.interact.AttachmentModule;
import com.taczvr.client.interact.BackDrawModule;
import com.taczvr.client.interact.HandoffModule;
import com.taczvr.client.interact.MagazineModule;
import com.taczvr.client.interact.NightVisionModule;
import com.taczvr.content.ModContent;
import com.taczvr.forge.client.FabricClientEvents;
import com.taczvr.forge.common.MinecraftForge;
import com.taczvr.vr.VrBackends;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

import java.util.List;

public final class ClientSetup implements ClientModInitializer {
    /**
     * Set once the VR mod asked for our grip modules.
     */
    public static volatile boolean modulesRegistered = false;

    @Override
    public void onInitializeClient() {
        MinecraftForge.EVENT_BUS.register(VrGunController.class);
        MinecraftForge.EVENT_BUS.register(VrGunRenderer.class);
        MinecraftForge.EVENT_BUS.register(RemoteGunEffects.class);
        MinecraftForge.EVENT_BUS.register(HitFeedback.class);
        MinecraftForge.EVENT_BUS.register(ClientAssist.class);
        MinecraftForge.EVENT_BUS.register(GameMenu.class);
        MinecraftForge.EVENT_BUS.register(GunEcho.class);
        MinecraftForge.EVENT_BUS.register(HighFive.class);
        MinecraftForge.EVENT_BUS.register(OffhandGun.class);
        MinecraftForge.EVENT_BUS.register(ScreenEffects.class);
        MinecraftForge.EVENT_BUS.register(BloodVision.class);
        MinecraftForge.EVENT_BUS.register(HandTools.class);
        MinecraftForge.EVENT_BUS.register(GrappleClient.class);
        MinecraftForge.EVENT_BUS.register(ClientKeys.class);
        MinecraftForge.EVENT_BUS.register(ShopScreen.class);
        MinecraftForge.EVENT_BUS.register(BulletWhiz.class);
        MinecraftForge.EVENT_BUS.register(LrTacticalVr.class);
        MinecraftForge.EVENT_BUS.register(LrMeleeVr.class);
        MinecraftForge.EVENT_BUS.register(AttachmentHint.class);
        MinecraftForge.EVENT_BUS.register(ReloadQuestion.class);
        FabricClientEvents.init();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> TaczVRCommands.register(dispatcher));
        EntityRendererRegistry.register(ModContent.GRENADE_ENTITY.get(), GrenadeRenderer::new);
        EntityRendererRegistry.register(ModContent.GRAPPLE_ENTITY.get(), GrappleClient.Renderer::new);
        GuiItemModels.register();
        ScreenEffects.registerOverlay();
        ClientKeys.registerKeys();
        VrBackends.initClient();
        // SelfTest drives Vivecraft directly, it can't even load without it
        if (VrBackends.isVivecraft()) {
            SelfTest.register();
        }
        try {
            VrBackends.client().registerGripModules(List.of(new HandoffModule(), new MagazineModule(), new AttachmentModule(), new NightVisionModule(), new BackDrawModule()));
        } catch (Throwable t) {
            TaczVR.LOGGER.error("Could not register VR interactions, hand-off and mounting attachments by hand won't work", t);
        }
    }
}
