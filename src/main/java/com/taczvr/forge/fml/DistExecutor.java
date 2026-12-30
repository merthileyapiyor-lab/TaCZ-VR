package com.taczvr.forge.fml;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;

import java.util.function.Supplier;

public final class DistExecutor {
    private DistExecutor() {
    }

    /**
     * Runs it only on that kind of game. The double supplier keeps the other side from loading the classes inside.
     */
    public static void unsafeRunWhenOn(EnvType side, Supplier<Runnable> toRun) {
        if (FabricLoader.getInstance().getEnvironmentType() == side) {
            toRun.get().run();
        }
    }
}
