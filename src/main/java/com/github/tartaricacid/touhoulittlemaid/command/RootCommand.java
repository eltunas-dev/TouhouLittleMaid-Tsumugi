package com.github.tartaricacid.touhoulittlemaid.command;

import net.fabricmc.fabric.api.permission.v1.PermissionPredicates;
import net.fabricmc.fabric.api.permission.v1.PermissionContext;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.server.permissions.PermissionCheck;
import com.github.tartaricacid.touhoulittlemaid.command.subcommand.*;
import com.github.tartaricacid.touhoulittlemaid.debug.command.MaidDebugCommand;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import java.util.function.Predicate;

public final class RootCommand {
    private static final String ROOT_NAME = "tlm";
    private static final Predicate<CommandSourceStack> GAME_MASTER =
            Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(ROOT_NAME)
                // 1.21.11: CommandSourceStack.hasPermission(int) 移除 → Commands.hasPermission(PermissionCheck)（LEVEL_GAMEMASTERS = 旧权限等级 2）
                .requires(gameMasterOr(RootCommand::isSingleplayerOwner));
        root.then(PackCommand.get().requires(GAME_MASTER));
        root.then(PowerCommand.get().requires(GAME_MASTER));
        root.then(MaidNumCommand.get().requires(GAME_MASTER));
        root.then(MaidDebugCommand.get().requires(GAME_MASTER));
        // 与 canEditSite/config 同款：单人档房主（关作弊）在界面里本就有完整 AI 管理权，
        // 命令层再卡 GAME_MASTER 就成了「界面能改、命令不能 reload」的半开门
        root.then(AIChatCommand.get()
                .requires(gameMasterOr(RootCommand::isSingleplayerOwner)));
        root.then(ConfigCommand.get()
                .requires(gameMasterOr(RootCommand::isSingleplayerOwner)));
        root.then(MaidCommand.get().requires(GAME_MASTER));
        root.then(BackupCommand.get().requires(GAME_MASTER));
        dispatcher.register(root);
    }

    /**
     * 26.4 rejects plain lambdas in {@code requires}; Fabric's predicate is the supported way to run a custom check.
     */
    private static Predicate<CommandSourceStack> gameMasterOr(Predicate<CommandSourceStack> other) {
        return PermissionPredicates.custom(context -> {
            CommandSourceStack source = context.get(PermissionContext.COMMAND_SOURCE_STACK);
            return source != null && (GAME_MASTER.test(source) || other.test(source));
        }, false);
    }

    private static boolean isSingleplayerOwner(CommandSourceStack source) {
        return source.getPlayer() != null
                && source.getServer().isSingleplayerOwner(source.getPlayer().nameAndId());
    }
}
