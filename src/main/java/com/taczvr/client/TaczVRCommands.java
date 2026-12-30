package com.taczvr.client;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.taczvr.ConfigCommands;
import com.taczvr.TaczVRConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Locale;
import java.util.function.Supplier;

/**
 * Client commands to tune how the gun sits in the hand without leaving VR:
 * /taczvr scale 0.3, /taczvr grip 0 -0.01 0.03, /taczvr pitch 10, /taczvr aimline, /taczvr hands, /taczvr info,
 * /taczvr reset, /taczvr reload (by hand or automatic). /taczvr config lists and changes every client setting, /taczvr server the server's ({@link ConfigCommands}).
 */
public final class TaczVRCommands {
    private TaczVRCommands() {
    }

    private static final ConfigCommands.Replies<FabricClientCommandSource> REPLIES = new ConfigCommands.Replies<>() {
        @Override
        public void success(FabricClientCommandSource source, Supplier<Component> text, boolean tellOps) {
            source.sendFeedback(text.get());
        }

        @Override
        public void failure(FabricClientCommandSource source, Component text) {
            source.sendError(text);
        }
    };

    /**
     * {@code /taczvr server} is the server's command. Fabric only passes a command on to the server when the client's
     * own can't read it at all, one more word it doesn't know is an error. So that word is an argument here that can
     * never be read.
     */
    private static final ArgumentType<String> NOT_OURS = reader -> {
        throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherParseException().createWithContext(reader, "not a client command");
    };

    public static void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
        TaczVRConfig.Client cfg = TaczVRConfig.CLIENT;
        dispatcher.register(ClientCommandManager.literal("taczvr")
                .then(ClientCommandManager.literal("scale")
                        .then(ClientCommandManager.argument("value", DoubleArgumentType.doubleArg(0.02, 2.0))
                                .executes(ctx -> {
                                    set(cfg.gunScale, DoubleArgumentType.getDouble(ctx, "value"));
                                    return info(ctx);
                                })))
                .then(ClientCommandManager.literal("grip")
                        .then(ClientCommandManager.argument("x", DoubleArgumentType.doubleArg(-0.5, 0.5))
                                .then(ClientCommandManager.argument("y", DoubleArgumentType.doubleArg(-0.5, 0.5))
                                        .then(ClientCommandManager.argument("z", DoubleArgumentType.doubleArg(-0.5, 0.5))
                                                .executes(ctx -> {
                                                    set(cfg.gripOffsetX, DoubleArgumentType.getDouble(ctx, "x"));
                                                    set(cfg.gripOffsetY, DoubleArgumentType.getDouble(ctx, "y"));
                                                    set(cfg.gripOffsetZ, DoubleArgumentType.getDouble(ctx, "z"));
                                                    return info(ctx);
                                                })))))
                .then(ClientCommandManager.literal("pitch")
                        .then(ClientCommandManager.argument("degrees", DoubleArgumentType.doubleArg(-90.0, 90.0))
                                .executes(ctx -> {
                                    set(cfg.gripPitch, DoubleArgumentType.getDouble(ctx, "degrees"));
                                    return info(ctx);
                                })))
                .then(ClientCommandManager.literal("aimline")
                        .executes(ctx -> {
                            cfg.showAimLine.set(!cfg.showAimLine.get());
                            cfg.showAimLine.save();
                            return info(ctx);
                        }))
                .then(ClientCommandManager.literal("hands")
                        .executes(ctx -> {
                            // on the gun -> Vivecraft's -> none -> on the gun
                            if (cfg.hideHandsWithGun.get()) {
                                cfg.hideHandsWithGun.set(false);
                                cfg.handsOnGun.set(true);
                            } else if (cfg.handsOnGun.get()) {
                                cfg.handsOnGun.set(false);
                            } else {
                                cfg.hideHandsWithGun.set(true);
                            }
                            cfg.handsOnGun.save();
                            cfg.hideHandsWithGun.save();
                            return info(ctx);
                        }))
                .then(ClientCommandManager.literal("reload")
                        .executes(ctx -> {
                            ReloadQuestion.askAgain();
                            return 1;
                        }))
                .then(ClientCommandManager.literal("reset")
                        .executes(ctx -> {
                            reset(cfg.gunScale);
                            reset(cfg.gripOffsetX);
                            reset(cfg.gripOffsetY);
                            reset(cfg.gripOffsetZ);
                            reset(cfg.gripPitch);
                            return info(ctx);
                        }))
                .then(ConfigCommands.node("config", cfg, TaczVRConfig.CLIENT_SPEC, 0, REPLIES))
                .then(ClientCommandManager.argument("server", NOT_OURS))
                .then(ClientCommandManager.literal("info")
                        .executes(TaczVRCommands::info))
                .executes(TaczVRCommands::info));
    }

    private static void set(ForgeConfigSpec.DoubleValue value, double v) {
        value.set(v);
        value.save();
    }

    private static void reset(ForgeConfigSpec.DoubleValue value) {
        set(value, value.getDefault());
    }

    /**
     * Which hands you see while holding a gun: TaCZ VR's on the gun, Vivecraft's own, or none.
     */
    static String handsMode() {
        TaczVRConfig.Client cfg = TaczVRConfig.CLIENT;
        return cfg.hideHandsWithGun.get() ? "none" : cfg.handsOnGun.get() ? "on gun" : "vivecraft";
    }

    private static int info(CommandContext<FabricClientCommandSource> ctx) {
        TaczVRConfig.Client cfg = TaczVRConfig.CLIENT;
        String text = String.format(Locale.ROOT,
                "TACZ VR: scale=%.3f grip=(%.3f, %.3f, %.3f) pitch=%.1f aimline=%s hands=%s",
                cfg.gunScale.get(), cfg.gripOffsetX.get(), cfg.gripOffsetY.get(), cfg.gripOffsetZ.get(),
                cfg.gripPitch.get(), cfg.showAimLine.get() ? "on" : "off", handsMode());
        ctx.getSource().sendFeedback(Component.literal(text));
        return 1;
    }
}
