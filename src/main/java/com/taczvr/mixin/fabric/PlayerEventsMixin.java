package com.taczvr.mixin.fabric;

import com.taczvr.forge.common.MinecraftForge;
import com.taczvr.forge.event.entity.living.LivingAttackEvent;
import com.taczvr.forge.event.entity.living.LivingDamageEvent;
import com.taczvr.forge.event.entity.living.LivingHurtEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Forge's damage events for players, who have their own hurt and actuallyHurt.
 */
@Mixin(Player.class)
public abstract class PlayerEventsMixin {

    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void taczvr$attack(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (MinecraftForge.EVENT_BUS.post(new LivingAttackEvent((Player) (Object) this, source, amount))) {
            cir.setReturnValue(false);
        }
    }

    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float taczvr$hurt(float amount, DamageSource source) {
        Player self = (Player) (Object) this;
        if (self.isInvulnerableTo(source)) {
            return amount;
        }
        LivingHurtEvent event = new LivingHurtEvent(self, source, amount);
        return MinecraftForge.EVENT_BUS.post(event) ? 0.0F : event.getAmount();
    }

    // the 7th read of the amount is "if (amount != 0)", armor and absorption are off it by then
    @ModifyVariable(method = "actuallyHurt", at = @At(value = "LOAD", ordinal = 6), argsOnly = true, ordinal = 0)
    private float taczvr$damage(float amount, DamageSource source) {
        LivingDamageEvent event = new LivingDamageEvent((Player) (Object) this, source, amount);
        return MinecraftForge.EVENT_BUS.post(event) ? 0.0F : event.getAmount();
    }
}
