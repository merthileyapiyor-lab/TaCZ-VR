package com.taczvr.content;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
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

import java.util.List;

/**
 * Blood vision goggles, worn as a helmet. While you hold your hand at the side of your head in VR (or hold the key),
 * every living thing nearby glows red through walls. The picture is drawn by {@code client.BloodVision}.
 */
public class BloodVisionItem extends ArmorItem {
    public BloodVisionItem(Properties properties) {
        super(ModContent.BLOOD_VISION_MATERIAL, Type.HELMET, properties.durability(150));
    }

    /**
     * Whether the player wears goggles with blood vision, these or the dual vision goggles.
     */
    public static boolean isWorn(Player player) {
        return player.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof BloodVisionItem || DualVisionItem.isWorn(player);
    }

    /**
     * Night vision goggles dropped onto these make dual vision goggles.
     */
    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, Slot slot, ClickAction action, Player player,
                                            SlotAccess access) {
        return DualVisionItem.combine(stack, other, slot, action, player, access);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatableWithFallback("item.taczvr.blood_vision_goggles.tip",
                "Hold: in VR your hand at the side of your head, or K").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer,
                                            boolean innerModel) {
        return ResourceLocation.fromNamespaceAndPath("taczvr", "textures/models/armor/blood_vision_layer_1.png");
    }
}
