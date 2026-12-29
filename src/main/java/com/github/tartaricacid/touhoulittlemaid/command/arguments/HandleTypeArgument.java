package com.github.tartaricacid.touhoulittlemaid.command.arguments;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * The set/add/min keyword. Minecraft 26.4 has no registry for custom argument types any more, so this is a
 * vanilla word argument with suggestions, validated when the command runs.
 */
public final class HandleTypeArgument {
    public static final DynamicCommandExceptionType ERROR_INVALID_VALUE = new DynamicCommandExceptionType(
            (obj) -> Component.translatable("argument.touhou_little_maid.handle_type.invalid", obj));
    private static final List<String> HANDLE_TYPES = List.of("set", "add", "min");

    private HandleTypeArgument() {
    }

    public static RequiredArgumentBuilder<CommandSourceStack, String> argument(String name) {
        return Commands.argument(name, StringArgumentType.word()).suggests((context, builder) -> {
            String typed = builder.getRemainingLowerCase();
            HANDLE_TYPES.stream().filter(type -> type.startsWith(typed)).forEach(builder::suggest);
            return builder.buildFuture();
        });
    }

    public static String getType(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        String type = StringArgumentType.getString(context, name);
        if (!HANDLE_TYPES.contains(type)) {
            throw ERROR_INVALID_VALUE.create(type);
        }
        return type;
    }
}
