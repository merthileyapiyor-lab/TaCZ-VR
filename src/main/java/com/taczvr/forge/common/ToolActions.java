package com.taczvr.forge.common;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.UseAnim;

import java.util.function.Predicate;

/**
 * Fabric has no tool actions. What counts as a shield there: a shield item, or one held up like a shield.
 */
public final class ToolActions {
    public static final Predicate<ItemStack> SHIELD_BLOCK =
            stack -> stack.getItem() instanceof ShieldItem || stack.getUseAnimation() == UseAnim.BLOCK;

    private ToolActions() {
    }
}
