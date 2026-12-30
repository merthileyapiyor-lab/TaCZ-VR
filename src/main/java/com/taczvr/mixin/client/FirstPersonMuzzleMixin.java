package com.taczvr.mixin.client;

import com.tacz.guns.client.particle.MuzzleParticleManager;
import com.taczvr.client.VrClient;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The first person gun's flash waits until that gun is drawn. In VR it never is, so the shots would pile up and all go
 * off at once after leaving VR ({@link ThirdPersonMuzzleMixin} shows them instead).
 */
@Mixin(value = MuzzleParticleManager.class, remap = false)
public abstract class FirstPersonMuzzleMixin {
    @Inject(method = "onShoot", at = @At("HEAD"), cancellable = true)
    private static void taczvr$noFirstPersonFlash(ItemStack gunItem, CallbackInfo ci) {
        if (VrClient.isVRActive()) {
            ci.cancel();
        }
    }
}
