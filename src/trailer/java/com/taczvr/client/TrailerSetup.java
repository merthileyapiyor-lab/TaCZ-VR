package com.taczvr.client;

import com.taczvr.TaczVR;
import net.fabricmc.api.EnvType;
import com.taczvr.forge.common.MinecraftForge;
import com.taczvr.forge.eventbus.api.SubscribeEvent;
import com.taczvr.forge.fml.common.Mod;
import com.taczvr.forge.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Only in the dev client with {@code -Ptrailer=<out.mp4>}: records {@link Trailer}.
 */
@Mod.EventBusSubscriber(value = EnvType.CLIENT, modid = TaczVR.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class TrailerSetup {
    private TrailerSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        if (System.getProperty("taczvr.trailer") != null) {
            MinecraftForge.EVENT_BUS.register(Trailer.class);
        }
    }
}
