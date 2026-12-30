package com.taczvr.client;

import com.taczvr.content.ModContent;
import com.taczvr.forge.registries.RegistryObject;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Our 3D items keep a flat picture in the inventory. Forge has a model loader for that (separate_transforms), here the
 * item's own model is the 3D one and {@code <item>_gui} is swapped in while drawing the GUI, by
 * {@code mixin.fabric.ItemRendererMixin}, the way vanilla does it for tridents.
 */
public final class GuiItemModels {
    private static final Map<Item, ResourceLocation> GUI = new HashMap<>();

    private GuiItemModels() {
    }

    static void register() {
        for (RegistryObject<Item> item : List.of(ModContent.GRENADE, ModContent.FLASHBANG, ModContent.SMOKE_GRENADE,
                ModContent.COMBAT_KNIFE, ModContent.MEDKIT, ModContent.GRAPPLING_HOOK, ModContent.RADIO)) {
            GUI.put(item.get(), item.getId().withPath(name -> "item/" + name + "_gui"));
        }
        ModelLoadingPlugin.register(context -> context.addModels(GUI.values()));
    }

    /**
     * @param model the item's own model
     * @return the one to draw there
     */
    public static BakedModel pick(ModelManager models, ItemStack stack, ItemDisplayContext context, BakedModel model) {
        ResourceLocation gui = context == ItemDisplayContext.GUI ? GUI.get(stack.getItem()) : null;
        BakedModel flat = gui == null ? null : models.getModel(gui);
        return flat == null ? model : flat;
    }
}
