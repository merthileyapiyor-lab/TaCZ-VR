package com.taczvr.content;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.Items;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;
import net.minecraft.sounds.SoundEvents;
import com.taczvr.TaczVR;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Things this mod adds to the game, all in its own creative tab.
 */
public final class ModContent {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, TaczVR.MOD_ID);
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, TaczVR.MOD_ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, TaczVR.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TaczVR.MOD_ID);

    // one armor point like any light helmet; the textures are <name>_layer_1.png
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> NIGHT_VISION_MATERIAL = MATERIALS.register("night_vision", () -> goggles("night_vision"));
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> BLOOD_VISION_MATERIAL = MATERIALS.register("blood_vision", () -> goggles("blood_vision"));

    public static final DeferredHolder<Item, Item> GRENADE = ITEMS.register("grenade",
            () -> new GrenadeItem(new Item.Properties().stacksTo(16), GrenadeItem.Kind.FRAG));
    public static final DeferredHolder<Item, Item> FLASHBANG = ITEMS.register("flashbang",
            () -> new GrenadeItem(new Item.Properties().stacksTo(16), GrenadeItem.Kind.FLASH));
    public static final DeferredHolder<Item, Item> SMOKE_GRENADE = ITEMS.register("smoke_grenade",
            () -> new GrenadeItem(new Item.Properties().stacksTo(16), GrenadeItem.Kind.SMOKE));
    public static final DeferredHolder<Item, Item> COMBAT_KNIFE = ITEMS.register("combat_knife",
            () -> new KnifeItem(Tiers.IRON, 2, -1.6F, new Item.Properties()));
    public static final DeferredHolder<Item, Item> MEDKIT = ITEMS.register("medkit", () -> new MedkitItem(new Item.Properties().stacksTo(8)));
    public static final DeferredHolder<Item, Item> NIGHT_VISION_GOGGLES = ITEMS.register("night_vision_goggles",
            () -> new NightVisionItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> BLOOD_VISION_GOGGLES = ITEMS.register("blood_vision_goggles",
            () -> new BloodVisionItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DUAL_VISION_GOGGLES = ITEMS.register("dual_vision_goggles",
            () -> new DualVisionItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> GRAPPLING_HOOK = ITEMS.register("grappling_hook",
            () -> new GrapplingHookItem(new Item.Properties().durability(128)));
    public static final DeferredHolder<Item, Item> RADIO = ITEMS.register("radio", () -> new RadioItem(new Item.Properties().stacksTo(1)));
    // only the tab's icon
    public static final DeferredHolder<Item, Item> LOGO = ITEMS.register("logo", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<EntityType<?>, EntityType<GrenadeEntity>> GRENADE_ENTITY = ENTITIES.register("grenade",
            () -> EntityType.Builder.<GrenadeEntity>of(GrenadeEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(2).build("grenade"));
    public static final DeferredHolder<EntityType<?>, EntityType<GrappleEntity>> GRAPPLE_ENTITY = ENTITIES.register("grapple",
            () -> EntityType.Builder.<GrappleEntity>of(GrappleEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(8).updateInterval(1).build("grapple"));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.taczvr"))
            .icon(() -> new ItemStack(LOGO.get()))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .displayItems((parameters, output) -> {
                output.accept(GRENADE.get());
                output.accept(FLASHBANG.get());
                output.accept(SMOKE_GRENADE.get());
                output.accept(COMBAT_KNIFE.get());
                output.accept(MEDKIT.get());
                output.accept(NIGHT_VISION_GOGGLES.get());
                output.accept(BLOOD_VISION_GOGGLES.get());
                output.accept(DUAL_VISION_GOGGLES.get());
                output.accept(GRAPPLING_HOOK.get());
                output.accept(RADIO.get());
            })
            .build());

    private ModContent() {
    }

    private static ArmorMaterial goggles(String name) {
        Map<ArmorItem.Type, Integer> defense = new EnumMap<>(ArmorItem.Type.class);
        for (ArmorItem.Type type : ArmorItem.Type.values()) {
            defense.put(type, 1);
        }
        return new ArmorMaterial(defense, 9, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(Items.IRON_INGOT),
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(TaczVR.MOD_ID, name))), 0.0F, 0.0F);
    }

    public static void register(IEventBus modBus) {
        MATERIALS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        TABS.register(modBus);
    }
}
