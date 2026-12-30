package com.taczvr;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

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
     * Where the answers go. Fabric's client commands have another kind of source than the server's.
     */
    public interface Replies<S> {
        void success(S source, Supplier<Component> text, boolean tellOps);

        void failure(S source, Component text);
    }

    private static final Replies<CommandSourceStack> SERVER_REPLIES = new Replies<>() {
        @Override
        public void success(CommandSourceStack source, Supplier<Component> text, boolean tellOps) {
            source.sendSuccess(text, tellOps);
        }

        @Override
        public void failure(CommandSourceStack source, Component text) {
            source.sendFailure(text);
        }
    };

    /**
     * The server's half: {@code /taczvr server ...}. The client's own {@code /taczvr} passes it on, see
     * {@code client.TaczVRCommands}.
     */
    public static void registerServer(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("taczvr")
                .then(node("server", TaczVRConfig.COMMON, TaczVRConfig.COMMON_SPEC, 2, SERVER_REPLIES)));
    }

    /**
     * @param holder        the object whose public config value fields are the settings, named by their field
     * @param setPermission the permission level needed to change one
     */
    public static <S extends SharedSuggestionProvider> LiteralArgumentBuilder<S> node(String literal, Object holder, ForgeConfigSpec spec,
                                                                                      int setPermission, Replies<S> replies) {
        Map<String, ForgeConfigSpec.ConfigValue<?>> options = options(holder);
        return LiteralArgumentBuilder.<S>literal(literal)
                .executes(ctx -> list(ctx, literal, options, replies))
                .then(RequiredArgumentBuilder.<S, String>argument("setting", StringArgumentType.word())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(options.keySet(), builder))
                        .executes(ctx -> show(ctx, options, spec, replies))
                        .then(RequiredArgumentBuilder.<S, String>argument("value", StringArgumentType.greedyString())
                                .executes(ctx -> set(ctx, options, spec, setPermission, replies))));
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

    private static <S> int list(CommandContext<S> ctx, String literal, Map<String, ForgeConfigSpec.ConfigValue<?>> options,
                                Replies<S> replies) {
        StringBuilder text = new StringBuilder("TaCZ VR " + literal + " settings:");
        options.forEach((key, value) -> text.append('\n').append(key).append(" = ").append(format(value.get())));
        replies.success(ctx.getSource(), () -> Component.literal(text.toString()), false);
        return options.size();
    }

    private static <S> int show(CommandContext<S> ctx, Map<String, ForgeConfigSpec.ConfigValue<?>> options,
                                ForgeConfigSpec spec, Replies<S> replies) {
        String key = StringArgumentType.getString(ctx, "setting");
        ForgeConfigSpec.ConfigValue<?> value = options.get(key);
        if (value == null) {
            replies.failure(ctx.getSource(), Component.literal("No setting called " + key));
            return 0;
        }
        String comment = spec.getRaw(value.getPath()) instanceof ForgeConfigSpec.ValueSpec valueSpec && valueSpec.getComment() != null
                ? valueSpec.getComment().replace("\r", "") : "";
        replies.success(ctx.getSource(), () -> Component.literal(key + " = " + format(value.get()) + " (default " + format(value.getDefault()) + ")")
                .append(comment.isEmpty() ? Component.empty() : Component.literal("\n" + comment).withStyle(ChatFormatting.GRAY)), false);
        return 1;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <S extends SharedSuggestionProvider> int set(CommandContext<S> ctx, Map<String, ForgeConfigSpec.ConfigValue<?>> options,
                                                                ForgeConfigSpec spec, int setPermission, Replies<S> replies) {
        String key = StringArgumentType.getString(ctx, "setting");
        ForgeConfigSpec.ConfigValue value = options.get(key);
        if (value == null) {
            replies.failure(ctx.getSource(), Component.literal("No setting called " + key));
            return 0;
        }
        if (!ctx.getSource().hasPermission(setPermission)) {
            replies.failure(ctx.getSource(), Component.literal("Only ops can change the server's settings"));
            return 0;
        }
        String text = StringArgumentType.getString(ctx, "value").trim();
        Object parsed = parse(value.get(), text);
        if (parsed == null || !(spec.getRaw(value.getPath()) instanceof ForgeConfigSpec.ValueSpec valueSpec) || !valueSpec.test(parsed)) {
            replies.failure(ctx.getSource(), Component.literal("\"" + text + "\" doesn't fit " + key + " (now " + format(value.get()) + ")"));
            return 0;
        }
        value.set(parsed);
        value.save();
        replies.success(ctx.getSource(), () -> Component.literal(key + " = " + format(value.get())), true);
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
