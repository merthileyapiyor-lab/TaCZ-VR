package com.taczvr.forge.registries;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * The vanilla registries under Forge's names.
 */
public final class ForgeRegistries {
    public record Wrapper<T>(Registry<T> registry) {
        @Nullable
        public ResourceLocation getKey(T value) {
            return this.registry.getKey(value);
        }

        /**
         * The thing with that id, for items air if there is none.
         */
        @Nullable
        public T getValue(ResourceLocation id) {
            return this.registry.get(id);
        }
    }

    public static final Wrapper<Item> ITEMS = new Wrapper<>(BuiltInRegistries.ITEM);
    public static final Wrapper<EntityType<?>> ENTITY_TYPES = new Wrapper<>(BuiltInRegistries.ENTITY_TYPE);

    private ForgeRegistries() {
    }
}
