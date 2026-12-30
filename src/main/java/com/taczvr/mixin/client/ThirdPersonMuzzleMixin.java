package com.taczvr.mixin.client;

import com.tacz.guns.client.particle.ThirdPersonMuzzleParticleManager;
import com.taczvr.client.VrClient;
import net.minecraft.client.CameraType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * TaCZ leaves your own shots out here in first person, its first person gun flashes by itself. In VR that gun isn't
 * drawn, yours is in the world like everybody else's.
 */
@Mixin(value = ThirdPersonMuzzleParticleManager.class, remap = false)
public abstract class ThirdPersonMuzzleMixin {
    @Redirect(method = "onShoot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/CameraType;isFirstPerson()Z"))
    private static boolean taczvr$vrGunIsInTheWorld(CameraType type) {
        return type.isFirstPerson() && !VrClient.isVRActive();
    }
}
