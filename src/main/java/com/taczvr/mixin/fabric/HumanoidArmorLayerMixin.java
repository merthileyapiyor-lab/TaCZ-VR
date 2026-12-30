package com.taczvr.mixin.fabric;

import com.taczvr.content.TexturedArmor;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The goggles' own armor texture: vanilla only looks in {@code minecraft:}, a material name with a namespace crashes it.
 */
@Mixin(HumanoidArmorLayer.class)
public abstract class HumanoidArmorLayerMixin {

    @Inject(method = "getArmorLocation", at = @At("HEAD"), cancellable = true)
    private void taczvr$ownTexture(ArmorItem item, boolean inner, String overlay, CallbackInfoReturnable<ResourceLocation> cir) {
        if (item instanceof TexturedArmor textured) {
            cir.setReturnValue(new ResourceLocation(textured.getArmorTexture()));
        }
    }
}
