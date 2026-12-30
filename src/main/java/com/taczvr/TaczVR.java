package com.taczvr;

import com.mojang.logging.LogUtils;
import com.taczvr.forge.FabricEvents;
import com.taczvr.network.Net;
import com.taczvr.content.KnifeItem;
import com.taczvr.content.ModContent;
import com.taczvr.content.NightVisionItem;
import com.taczvr.server.RadioState;
import com.taczvr.server.Tactical;
import com.taczvr.server.GameManager;
import com.taczvr.server.MuzzleLight;
import com.taczvr.server.OffhandGunServer;
import com.taczvr.server.ServerAimStore;
import com.taczvr.server.ServerAssist;
import com.taczvr.server.ShieldBlock;
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import net.fabricmc.api.ModInitializer;
import com.taczvr.forge.common.MinecraftForge;
import net.minecraftforge.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Both sides' entry point, the client's own part is {@code client.ClientSetup}.
 */
public class TaczVR implements ModInitializer {
    public static final String MOD_ID = "taczvr";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        ForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.CLIENT, TaczVRConfig.CLIENT_SPEC);
        ForgeConfigRegistry.INSTANCE.register(MOD_ID, ModConfig.Type.COMMON, TaczVRConfig.COMMON_SPEC);
        com.taczvr.vr.VrBackends.init();

        ModContent.register();
        Net.register();
        MinecraftForge.EVENT_BUS.register(ServerAimStore.class);
        MinecraftForge.EVENT_BUS.register(ServerAssist.class);
        MinecraftForge.EVENT_BUS.register(ShieldBlock.class);
        MinecraftForge.EVENT_BUS.register(GameManager.class);
        MinecraftForge.EVENT_BUS.register(MuzzleLight.class);
        MinecraftForge.EVENT_BUS.register(OffhandGunServer.class);
        MinecraftForge.EVENT_BUS.register(Tactical.class);
        MinecraftForge.EVENT_BUS.register(KnifeItem.class);
        MinecraftForge.EVENT_BUS.register(NightVisionItem.class);
        MinecraftForge.EVENT_BUS.register(RadioState.class);
        MinecraftForge.EVENT_BUS.register(com.taczvr.content.GrappleEntity.class);
        FabricEvents.init();
    }
}
