// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.command;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.CommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

// /soul: the one command for everything in the mod. /soul ajuda lists what the player can use; /poder still works as
// a shortcut to the same tree.
//
// Other parts of the mod add their own subcommands with addSubcommand, from the mod constructor (before commands
// are registered), e.g. SoulCommand.addSubcommand(BossCommand::boss) for /soul boss.
public final class SoulCommand {
    private static final List<Supplier<LiteralArgumentBuilder<CommandSourceStack>>> EXTRA = new ArrayList<>();
    // Test and debug tools (Stark 2026-11-30, before the CurseForge release): they only exist in the dev game
    // (gradlew runClient, the threads' test scripts), never in the jar players download.
    // skillcompleta is NOT here: Stark uses it in the real jar to record clips (2026-12-01). It still needs op/cheats.
    private static final Set<String> DEV_ONLY = Set.of("boss", "bando", "debugdano", "hitbox", "aereo", "despertar",
            "estrutura", "estruturadb", "bau", "falar", "korin", "missaoponto", "toji", "navefreeza", "santuario", "passagem",
            "desejo", "extracao");

    private SoulCommand() {
    }

    // build makes a fresh subcommand each time (commands are rebuilt on /reload). Give it its own .requires for
    // permissions: /soul itself is open to everyone.
    public static void addSubcommand(Supplier<LiteralArgumentBuilder<CommandSourceStack>> build) {
        EXTRA.add(build);
    }

    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("soul");
        root.then(Commands.literal("ajuda").executes(context -> help(dispatcher, context.getSource())));
        for (LiteralArgumentBuilder<CommandSourceStack> sub : PowerCommand.subcommands()) {
            if (allowed(sub)) {
                root.then(sub.requires(source -> source.hasPermission(2)));
            }
        }
        for (Supplier<LiteralArgumentBuilder<CommandSourceStack>> build : EXTRA) {
            LiteralArgumentBuilder<CommandSourceStack> sub = build.get();
            if (allowed(sub)) {
                root.then(sub);
            }
        }
        LiteralCommandNode<CommandSourceStack> node = dispatcher.register(root.executes(context -> help(dispatcher, context.getSource())));
        dispatcher.register(Commands.literal("poder").redirect(node));
    }

    private static boolean allowed(LiteralArgumentBuilder<CommandSourceStack> sub) {
        return !FMLEnvironment.production || !DEV_ONLY.contains(sub.getLiteral());
    }

    private static int help(CommandDispatcher<CommandSourceStack> dispatcher, CommandSourceStack source) {
        CommandNode<CommandSourceStack> node = dispatcher.getRoot().getChild("soul");
        source.sendSuccess(() -> Component.translatable("message.soulsbattlegrounds.soul_help"), false);
        Map<CommandNode<CommandSourceStack>, String> usage = dispatcher.getSmartUsage(node, source);
        for (String line : usage.values()) {
            source.sendSuccess(() -> Component.literal("  /soul " + line), false);
        }
        return usage.size();
    }
}
