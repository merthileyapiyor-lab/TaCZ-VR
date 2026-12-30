package com.taczvr.content;

/**
 * Armor whose texture isn't in {@code minecraft:}. On Forge the item is asked for it, here
 * {@code mixin.fabric.HumanoidArmorLayerMixin} asks.
 */
public interface TexturedArmor {
    String getArmorTexture();
}
