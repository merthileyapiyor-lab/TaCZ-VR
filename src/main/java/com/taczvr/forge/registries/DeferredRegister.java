package com.taczvr.forge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Collects things to add to a registry, {@link #register()} adds them.
 */
public final class DeferredRegister<T> {
    private final Registry<T> registry;
    private final String modId;
    private final List<Runnable> entries = new ArrayList<>();

    private DeferredRegister(Registry<T> registry, String modId) {
        this.registry = registry;
        this.modId = modId;
    }

    public static <T> DeferredRegister<T> create(ForgeRegistries.Wrapper<T> registry, String modId) {
        return create(registry.registry(), modId);
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String modId) {
        return new DeferredRegister<>(registry, modId);
    }

    public <I extends T> RegistryObject<I> register(String name, Supplier<? extends I> supplier) {
        RegistryObject<I> object = new RegistryObject<>(new ResourceLocation(this.modId, name));
        this.entries.add(() -> object.set(Registry.register(this.registry, object.getId(), supplier.get())));
        return object;
    }

    public void register() {
        this.entries.forEach(Runnable::run);
        this.entries.clear();
    }
}
