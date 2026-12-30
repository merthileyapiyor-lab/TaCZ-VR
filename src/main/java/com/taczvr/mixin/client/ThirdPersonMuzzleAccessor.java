package com.taczvr.mixin.client;

import com.tacz.guns.client.particle.ThirdPersonMuzzleParticleManager;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/**
 * For the self-test: whose muzzle flash is burning.
 */
@Mixin(value = ThirdPersonMuzzleParticleManager.class, remap = false)
public interface ThirdPersonMuzzleAccessor {
    @Accessor("FLASH_EMITTERS")
    static Map<LivingEntity, ?> taczvr$getFlashEmitters() {
        throw new AssertionError();
    }
}
