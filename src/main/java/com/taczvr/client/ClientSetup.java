package com.taczvr.client;

import com.taczvr.TaczVR;
import com.taczvr.client.interact.AttachmentModule;
import com.taczvr.client.interact.BackDrawModule;
import com.taczvr.client.interact.HandoffModule;
import com.taczvr.client.interact.MagazineModule;
import com.taczvr.client.interact.NightVisionModule;
import net.neoforged.bus.api.IEventBus;
import com.taczvr.content.ModContent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.common.NeoForge;
import com.taczvr.vr.VrBackends;

import java.util.List;

public final class ClientSetup {
    /**
     * Set once the VR mod asked for our grip modules.
     */
    public static volatile boolean modulesRegistered = false;

    private ClientSetup() {
    }

    public static void init(IEventBus modBus) {
        NeoForge.EVENT_BUS.register(VrGunController.class);
        NeoForge.EVENT_BUS.register(VrGunRenderer.class);
        NeoForge.EVENT_BUS.register(RemoteGunEffects.class);
        NeoForge.EVENT_BUS.register(HitFeedback.class);
        NeoForge.EVENT_BUS.register(ClientAssist.class);
        NeoForge.EVENT_BUS.register(GameMenu.class);
        NeoForge.EVENT_BUS.register(GunEcho.class);
        NeoForge.EVENT_BUS.register(HighFive.class);
        NeoForge.EVENT_BUS.register(OffhandGun.class);
        NeoForge.EVENT_BUS.register(ScreenEffects.class);
        NeoForge.EVENT_BUS.register(BloodVision.class);
        NeoForge.EVENT_BUS.register(HandTools.class);
        NeoForge.EVENT_BUS.register(GrappleClient.class);
        NeoForge.EVENT_BUS.register(ClientKeys.class);
        NeoForge.EVENT_BUS.register(ShopScreen.class);
        NeoForge.EVENT_BUS.register(BulletWhiz.class);
        NeoForge.EVENT_BUS.register(LrTacticalVr.class);
        NeoForge.EVENT_BUS.register(LrMeleeVr.class);
        NeoForge.EVENT_BUS.register(AttachmentHint.class);
        NeoForge.EVENT_BUS.register(ReloadQuestion.class);
        NeoForge.EVENT_BUS.addListener(TaczVRCommands::register);
        modBus.addListener(ClientSetup::onRegisterRenderers);
        modBus.addListener(ScreenEffects::onRegisterOverlays);
        modBus.addListener(ClientKeys::onRegisterKeys);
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

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModContent.GRENADE_ENTITY.get(), GrenadeRenderer::new);
        event.registerEntityRenderer(ModContent.GRAPPLE_ENTITY.get(), GrappleClient.Renderer::new);
    }
}
