package com.taczvr.mixin.client;

import com.taczvr.client.MagazineHandler;
import com.taczvr.client.VrClient;
import com.tacz.guns.client.input.ReloadKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TACZ's own AutoReload setting would take over from the hands of someone who reloads by hand in VR.
 */
@Mixin(value = ReloadKey.class, remap = false)
public abstract class ReloadKeyMixin {

    @Inject(method = "autoReload", at = @At("HEAD"), cancellable = true)
    private static void taczvr$byHand(PlayerTickEvent.Pre event, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null && VrClient.isVRActive() && MagazineHandler.byHandOnly(player, player.getMainHandItem())) {
            ci.cancel();
        }
    }
}
