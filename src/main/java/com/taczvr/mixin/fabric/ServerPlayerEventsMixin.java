package com.taczvr.mixin.fabric;

import com.taczvr.forge.common.MinecraftForge;
import com.taczvr.forge.event.entity.living.LivingDeathEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forge's death event for players on the server, their die() doesn't call LivingEntity's.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEventsMixin {

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void taczvr$die(DamageSource source, CallbackInfo ci) {
        if (MinecraftForge.EVENT_BUS.post(new LivingDeathEvent((ServerPlayer) (Object) this, source))) {
            ci.cancel();
        }
    }
}
