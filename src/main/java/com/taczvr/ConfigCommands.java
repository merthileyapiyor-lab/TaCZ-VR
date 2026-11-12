package com.taczvr;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Settings from chat. {@code /taczvr config} is your own (client) settings, {@code /taczvr server} the server's:
 * everyone can look, ops can change them.
 * <pre>
 * /taczvr config                 every setting and its value
 * /taczvr config handRounds      one setting, with what it does
 * /taczvr config handRounds off  change it (saved to the config file)
 * </pre>
 */
public final class ConfigCommands {
    private ConfigCommands() {
    }

    /**
     * The server's half: {@code /taczvr server ...}. The client's own {@code /taczvr} doesn't know "server", so
     * Forge passes it on to the server.
     */
    public static void registerServer(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("taczvr")
                .then(node("server", TaczVRConfig.COMMON, TaczVRConfig.COMMON_SPEC, 2)));
    }

    /**
     * @param holder        the object whose public config value fields are the settings, named by their field
     * @param setPermission the permission level needed to change one
     */
    public static LiteralArgumentBuilder<CommandSourceStack> node(String literal, Object holder, ForgeConfigSpec spec,
                                                                  int setPermission) {
        Map<String, ForgeConfigSpec.ConfigValue<?>> options = options(holder);
        return Commands.literal(literal)
                .executes(ctx -> list(ctx, literal, options))
                .then(Commands.argument("setting", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(options.keySet(), builder))
                        .executes(ctx -> show(ctx, options, spec))
                        .then(Commands.argument("value", StringArgumentType.greedyString())
                                .executes(ctx -> set(ctx, options, spec, setPermission))));
    }

    private static Map<String, ForgeConfigSpec.ConfigValue<?>> options(Object holder) {
        Map<String, ForgeConfigSpec.ConfigValue<?>> options = new LinkedHashMap<>();
        for (Field field : holder.getClass().getFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && ForgeConfigSpec.ConfigValue.class.isAssignableFrom(field.getType())) {
                try {
                    options.put(field.getName(), (ForgeConfigSpec.ConfigValue<?>) field.get(holder));
                } catch (IllegalAccessException ignored) {
                    // public fields
                }
            }
        }
        return options;
    }

    private static int list(CommandContext<CommandSourceStack> ctx, String literal, Map<String, ForgeConfigSpec.ConfigValue<?>> options) {
        StringBuilder text = new StringBuilder("TaCZ VR " + literal + " settings:");
        options.forEach((key, value) -> text.append('\n').append(key).append(" = ").append(format(value.get())));
        ctx.getSource().sendSuccess(() -> Component.literal(text.toString()), false);
        return options.size();
    }

    private static int show(CommandContext<CommandSourceStack> ctx, Map<String, ForgeConfigSpec.ConfigValue<?>> options,
                            ForgeConfigSpec spec) {
        String key = StringArgumentType.getString(ctx, "setting");
        ForgeConfigSpec.ConfigValue<?> value = options.get(key);
        if (value == null) {
            ctx.getSource().sendFailure(Component.literal("No setting called " + key));
            return 0;
        }
        String comment = spec.getRaw(value.getPath()) instanceof ForgeConfigSpec.ValueSpec valueSpec && valueSpec.getComment() != null
                ? valueSpec.getComment().replace("\r", "") : "";
        ctx.getSource().sendSuccess(() -> Component.literal(key + " = " + format(value.get()) + " (default " + format(value.getDefault()) + ")")
                .append(comment.isEmpty() ? Component.empty() : Component.literal("\n" + comment).withStyle(ChatFormatting.GRAY)), false);
        return 1;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static int set(CommandContext<CommandSourceStack> ctx, Map<String, ForgeConfigSpec.ConfigValue<?>> options,
                           ForgeConfigSpec spec, int setPermission) {
        String key = StringArgumentType.getString(ctx, "setting");
        ForgeConfigSpec.ConfigValue value = options.get(key);
        if (value == null) {
            ctx.getSource().sendFailure(Component.literal("No setting called " + key));
            return 0;
        }
        if (!ctx.getSource().hasPermission(setPermission)) {
            ctx.getSource().sendFailure(Component.literal("Only ops can change the server's settings"));
            return 0;
        }
        String text = StringArgumentType.getString(ctx, "value").trim();
        Object parsed = parse(value.get(), text);
        if (parsed == null || !(spec.getRaw(value.getPath()) instanceof ForgeConfigSpec.ValueSpec valueSpec) || !valueSpec.test(parsed)) {
            ctx.getSource().sendFailure(Component.literal("\"" + text + "\" doesn't fit " + key + " (now " + format(value.get()) + ")"));
            return 0;
        }
        value.set(parsed);
        value.save();
        ctx.getSource().sendSuccess(() -> Component.literal(key + " = " + format(value.get())), true);
        return 1;
    }

    /**
     * The text as the kind of value the setting holds, or null if it isn't one. Lists are comma separated, "none" is empty.
     */
    private static Object parse(Object current, String text) {
        try {
            if (current instanceof Boolean) {
                return switch (text.toLowerCase(Locale.ROOT)) {
                    case "true", "on", "yes", "1" -> Boolean.TRUE;
                    case "false", "off", "no", "0" -> Boolean.FALSE;
                    default -> null;
                };
            }
            if (current instanceof Integer) {
                return Integer.parseInt(text);
            }
            if (current instanceof Double) {
                return Double.parseDouble(text);
            }
            if (current instanceof List<?>) {
                List<String> list = new ArrayList<>();
                if (!text.equalsIgnoreCase("none")) {
                    for (String part : text.split(",")) {
                        if (!part.isBlank()) {
                            list.add(part.trim());
                        }
                    }
                }
                return list;
            }
            return current instanceof String ? text : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String format(Object value) {
        if (value instanceof Boolean b) {
            return b ? "on" : "off";
        }
        if (value instanceof Double d) {
            return String.format(Locale.ROOT, "%.3f", d).replaceAll("0+$", "").replaceAll("\\.$", "");
        }
        if (value instanceof List<?> list) {
            return list.isEmpty() ? "none" : String.join(", ", list.stream().map(String::valueOf).toList());
        }
        return String.valueOf(value);
    }
}
