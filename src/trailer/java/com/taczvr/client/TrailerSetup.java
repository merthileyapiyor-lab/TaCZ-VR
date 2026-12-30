package com.taczvr.client;

import com.taczvr.TaczVR;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Only in the dev client with {@code -Ptrailer=<out.mp4>}: records {@link Trailer}.
 */
@EventBusSubscriber(value = Dist.CLIENT, modid = TaczVR.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class TrailerSetup {
    private TrailerSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (System.getProperty("taczvr.trailer") != null) {
            NeoForge.EVENT_BUS.register(Trailer.class);
        }
    }
}
