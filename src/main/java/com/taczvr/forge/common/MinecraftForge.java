package com.taczvr.forge.common;

import com.taczvr.forge.eventbus.api.IEventBus;

public final class MinecraftForge {
    /**
     * The game's events, fed by {@code com.taczvr.forge.FabricEvents} and this package's mixins.
     */
    public static final IEventBus EVENT_BUS = new IEventBus();

    private MinecraftForge() {
    }
}
