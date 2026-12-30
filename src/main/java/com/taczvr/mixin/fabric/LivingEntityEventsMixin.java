package com.taczvr.mixin.fabric;

import com.taczvr.forge.common.MinecraftForge;
import com.taczvr.forge.event.entity.living.LivingAttackEvent;
import com.taczvr.forge.event.entity.living.LivingDamageEvent;
import com.taczvr.forge.event.entity.living.LivingDeathEvent;
import com.taczvr.forge.event.entity.living.LivingHurtEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Forge's damage events at the places Forge has them. Players get theirs in {@link PlayerEventsMixin}, a server
 * player's death in {@link ServerPlayerEventsMixin}.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityEventsMixin {

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void taczvr$attack(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof Player) && MinecraftForge.EVENT_BUS.post(new LivingAttackEvent(self, source, amount))) {
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float taczvr$hurt(float amount, DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (self.isInvulnerableTo(source)) {
            return amount;
        }
        LivingHurtEvent event = new LivingHurtEvent(self, source, amount);
        return MinecraftForge.EVENT_BUS.post(event) ? 0.0F : event.getAmount();
    }

    // the 7th read of the amount is "if (amount != 0)", armor and absorption are off it by then
    @ModifyVariable(method = "actuallyHurt", at = @At(value = "LOAD", ordinal = 6), argsOnly = true, ordinal = 0)
    private float taczvr$damage(float amount, DamageSource source) {
        LivingDamageEvent event = new LivingDamageEvent((LivingEntity) (Object) this, source, amount);
        return MinecraftForge.EVENT_BUS.post(event) ? 0.0F : event.getAmount();
    }

    @Inject(method = "die", at = @At("HEAD"), cancellable = true)
    private void taczvr$die(DamageSource source, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!(self instanceof ServerPlayer) && MinecraftForge.EVENT_BUS.post(new LivingDeathEvent(self, source))) {
            ci.cancel();
        }
    }
}
