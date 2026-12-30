package com.taczvr.forge.registries;

import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * Something this mod adds, there once {@link DeferredRegister#register()} ran.
 */
public final class RegistryObject<T> implements Supplier<T> {
    private final ResourceLocation id;
    private T value;

    RegistryObject(ResourceLocation id) {
        this.id = id;
    }

    void set(T value) {
        this.value = value;
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public boolean isPresent() {
        return this.value != null;
    }

    @Override
    public T get() {
        if (this.value == null) {
            throw new IllegalStateException(this.id + " isn't registered yet");
        }
        return this.value;
    }
}
