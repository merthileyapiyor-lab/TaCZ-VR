package com.taczvr.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.client.model.BedrockGunModel;
import com.tacz.guns.client.model.functional.MuzzleFlashRender;
import com.tacz.guns.client.particle.ThirdPersonMuzzleParticleManager;
import com.tacz.guns.client.renderer.item.GunItemRendererWrapper;
import com.taczvr.mixin.client.ThirdPersonMuzzleAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Muzzle flash and smoke of guns held in VR. TaCZ for 1.21.1 draws them for a gun in third person by who holds it: it
 * notes the shot per entity, and whoever is {@code currentEntity} while a gun is drawn gets the flash at its muzzle.
 * A VR gun is drawn that way too, in the world, so it goes through the same.
 */
final class MuzzleFx {
    // TaCZ knows one gun per entity. A gun in the off-hand has a stand-in of its own, never added to the world
    private static final Map<UUID, LivingEntity> OFFHAND = new HashMap<>();
    // for the self-test: flashes that started at a gun we drew, and the last one per shooter
    static int flashes = 0;
    private static final Map<LivingEntity, Object> LAST_FLASH = new WeakHashMap<>();

    private MuzzleFx() {
    }

    /**
     * Around drawing a player's gun: its flash belongs to them.
     */
    static void begin(LivingEntity shooter) {
        ThirdPersonMuzzleParticleManager.currentEntity = shooter;
    }

    /**
     * The gun is drawn, with the pose stack still at the model: flash and smoke go to its muzzle.
     */
    static void atMuzzle(PoseStack poseStack, BedrockGunModel model) {
        GunItemRendererWrapper.captureThirdPersonMuzzle(poseStack, model);
        LivingEntity shooter = ThirdPersonMuzzleParticleManager.currentEntity;
        Object flash = ThirdPersonMuzzleAccessor.taczvr$getFlashEmitters().get(shooter);
        if (flash != null && LAST_FLASH.put(shooter, flash) != flash) {
            flashes++;
        }
    }

    static void end() {
        ThirdPersonMuzzleParticleManager.currentEntity = null;
    }

    static LivingEntity offhandOf(Player player) {
        LivingEntity stand = OFFHAND.get(player.getUUID());
        if (stand == null || stand.level() != player.level()) {
            stand = new ArmorStand(player.level(), player.getX(), player.getY(), player.getZ());
            OFFHAND.put(player.getUUID(), stand);
        }
        return stand;
    }

    /**
     * An off-hand gun was fired, which TaCZ doesn't know about.
     */
    static void offhandShot(Player player) {
        if (Minecraft.getInstance().level == null) {
            return;
        }
        ItemStack gun = player.getOffhandItem();
        LivingEntity stand = offhandOf(player);
        ThirdPersonMuzzleParticleManager.onShoot(stand, gun);
        MuzzleFlashRender.onEntityShoot(stand);
    }

    static void clear() {
        OFFHAND.clear();
    }
}
