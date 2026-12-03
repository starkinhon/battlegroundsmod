// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starkinhon.battlegroundsmod.boss.SoulBossAI;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

// /soul boss debug: shows what every boss is thinking on the action bar (ops only).
public final class BossCommand {
    private BossCommand() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> boss() {
        return Commands.literal("boss")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("debug").executes(context -> {
                    SoulBossAI.debug = !SoulBossAI.debug;
                    context.getSource().sendSuccess(() -> Component.translatable(SoulBossAI.debug
                            ? "message.soulsbattlegrounds.boss_debug_on" : "message.soulsbattlegrounds.boss_debug_off"), false);
                    return 1;
                }));
    }
}
