package com.taczvr.content;

import com.taczvr.compat.StackTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;

import java.util.List;

/**
 * Night vision goggles, worn as a helmet. On, they give night vision with a green picture. Switch them with the key
 * (N) or in VR by touching them with a hand and pressing grip.
 */
public class NightVisionItem extends ArmorItem {
    private static final String OFF = "Off";
    // refreshed before it gets short, night vision flickers in its last 10 seconds
    private static final int EFFECT_TICKS = 400;
    private static final int REFRESH_BELOW = 300;

    public NightVisionItem(Properties properties) {
        super(ModContent.NIGHT_VISION_MATERIAL, Type.HELMET, properties.durability(150));
    }

    public static boolean isOn(ItemStack stack) {
        return stack.getItem() instanceof NightVisionItem && !StackTag.getBoolean(stack, OFF);
    }

    /**
     * Flips the goggles on the player's head, if they wear some.
     */
    public static boolean toggle(ServerPlayer player) {
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (!(helmet.getItem() instanceof NightVisionItem)) {
            return false;
        }
        boolean on = !isOn(helmet);
        StackTag.update(helmet, tag -> tag.putBoolean(OFF, !on));
        player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(),
                on ? SoundEvents.BEACON_POWER_SELECT : SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.35F, 2.0F);
        updateEffect(player);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add((isOn(stack) ? Component.translatableWithFallback("item.taczvr.night_vision_goggles.on", "On")
                : Component.translatableWithFallback("item.taczvr.night_vision_goggles.off", "Off"))
                .withStyle(isOn(stack) ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatableWithFallback("item.taczvr.night_vision_goggles.tip", "Switch: B, in VR touch them and press grip")
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer,
                                            boolean innerModel) {
        return ResourceLocation.fromNamespaceAndPath("taczvr", "textures/models/armor/night_vision_layer_1.png");
    }

    /**
     * Blood vision goggles dropped onto these make dual vision goggles.
     */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player,
                                            SlotAccess access) {
        return DualVisionItem.combine(stack, other, slot, action, player, access);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 10 == 0) {
            updateEffect(player);
        }
    }

    private static void updateEffect(ServerPlayer player) {
        boolean on = isOn(player.getItemBySlot(EquipmentSlot.HEAD));
        MobEffectInstance current = player.getEffect(MobEffects.NIGHT_VISION);
        // ours is ambient and hidden, a potion's isn't
        boolean ours = current != null && current.isAmbient() && !current.isVisible();
        if (on && (current == null || ours && current.getDuration() < REFRESH_BELOW)) {
            player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, EFFECT_TICKS, 0, true, false, false));
        } else if (!on && ours) {
            player.removeEffect(MobEffects.NIGHT_VISION);
        }
    }
}
