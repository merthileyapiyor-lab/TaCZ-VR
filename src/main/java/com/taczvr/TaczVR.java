package com.taczvr;

import com.mojang.logging.LogUtils;
import com.taczvr.client.ClientSetup;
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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

@Mod(TaczVR.MOD_ID)
public class TaczVR {
    public static final String MOD_ID = "taczvr";
    public static final Logger LOGGER = LogUtils.getLogger();

    public TaczVR(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, TaczVRConfig.CLIENT_SPEC);
        container.registerConfig(ModConfig.Type.COMMON, TaczVRConfig.COMMON_SPEC);
        com.taczvr.vr.VrBackends.init();

        ModContent.register(modBus);
        Net.register(modBus);
        NeoForge.EVENT_BUS.register(ServerAimStore.class);
        NeoForge.EVENT_BUS.register(ServerAssist.class);
        NeoForge.EVENT_BUS.register(ShieldBlock.class);
        NeoForge.EVENT_BUS.register(GameManager.class);
        NeoForge.EVENT_BUS.register(MuzzleLight.class);
        NeoForge.EVENT_BUS.register(OffhandGunServer.class);
        NeoForge.EVENT_BUS.register(Tactical.class);
        NeoForge.EVENT_BUS.register(KnifeItem.class);
        NeoForge.EVENT_BUS.register(NightVisionItem.class);
        NeoForge.EVENT_BUS.register(RadioState.class);
        NeoForge.EVENT_BUS.register(com.taczvr.content.GrappleEntity.class);
        NeoForge.EVENT_BUS.addListener(ConfigCommands::registerServer);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(modBus);
        }
    }
}
