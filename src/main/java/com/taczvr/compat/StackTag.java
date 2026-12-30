package com.taczvr.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * An item's own NBT tag, which lives in the custom data component since Minecraft 1.20.5 (TaCZ and LesRaisins keep
 * their gun and knife data there too).
 */
public final class StackTag {
    private StackTag() {
    }

    /**
     * A copy of the tag, or null without one.
     */
    @Nullable
    public static CompoundTag get(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? null : data.copyTag();
    }

    /**
     * Changes the tag, making one first if needed.
     */
    public static void update(ItemStack stack, Consumer<CompoundTag> change) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, change);
    }

    public static boolean getBoolean(ItemStack stack, String key) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.contains(key) && data.copyTag().getBoolean(key);
    }
}
