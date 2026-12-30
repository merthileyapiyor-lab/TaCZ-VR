package com.taczvr.compat;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.function.Supplier;

/**
 * NeoForge dropped Forge's DistExecutor. This is the one call of it the packets use: run something on the client only,
 * with the client classes inside the inner lambda so a dedicated server never loads them.
 */
public final class DistExecutor {
    private DistExecutor() {
    }

    public static void unsafeRunWhenOn(Dist dist, Supplier<Runnable> toRun) {
        if (FMLEnvironment.dist == dist) {
            toRun.get().run();
        }
    }
}
