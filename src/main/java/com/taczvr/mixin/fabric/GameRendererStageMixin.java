package com.taczvr.mixin.fabric;

import com.mojang.blaze3d.vertex.PoseStack;
import com.taczvr.forge.client.event.RenderLevelStageEvent;
import com.taczvr.forge.common.MinecraftForge;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Forge's AFTER_LEVEL: right after LevelRenderer#renderLevel returned. Fabric's last world event is still inside it, a
 * shader pack hasn't put its picture together there.
 */
@Mixin(GameRenderer.class)
public abstract class GameRendererStageMixin {
    @Shadow
    @Final
    private Camera mainCamera;

    @Inject(method = "renderLevel", at = @At(value = "INVOKE", shift = At.Shift.AFTER,
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/vertex/PoseStack;FJZLnet/minecraft/client/Camera;Lnet/minecraft/client/renderer/GameRenderer;Lnet/minecraft/client/renderer/LightTexture;Lorg/joml/Matrix4f;)V"))
    private void taczvr$afterLevel(float partialTick, long nanos, PoseStack poseStack, CallbackInfo ci) {
        MinecraftForge.EVENT_BUS.post(new RenderLevelStageEvent(RenderLevelStageEvent.Stage.AFTER_LEVEL, poseStack, partialTick, this.mainCamera));
    }
}
