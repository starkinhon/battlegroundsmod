// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.command;

import java.util.List;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.combat.Cone;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.Tiers;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

// The power subcommands of /soul (see SoulCommand): escolher <poder> | limpar | carregar | semcooldown | despertar | hitbox | tier | livro
public final class PowerCommand {

    private PowerCommand() {
    }

    private static int setTier(CommandSourceStack source, ServerPlayer player, int tier) {
        player.getData(ModAttachments.POWER).tier = tier;
        Tiers.apply(player);
        player.setHealth(player.getMaxHealth());
        PowerLogic.sync(player);
        source.sendSuccess(() -> Component.translatable("message.soulsbattlegrounds.tier_set", player.getDisplayName(), tier, Tiers.name(tier)), true);
        return 1;
    }

    public static List<LiteralArgumentBuilder<CommandSourceStack>> subcommands() {
        return List.of(
                Commands.literal("escolher")
                        .then(Commands.argument("poder", StringArgumentType.word())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(Powers.all().stream().map(Power::id), builder))
                                .executes(context -> {
                                    ServerPlayer player = context.getSource().getPlayerOrException();
                                    Power power = Powers.get(StringArgumentType.getString(context, "poder"));
                                    if (power == null) {
                                        context.getSource().sendFailure(Component.translatable("message.soulsbattlegrounds.unknown_power"));
                                        return 0;
                                    }
                                    PowerLogic.select(player, power);
                                    return 1;
                                })),
                Commands.literal("limpar").executes(context -> {
                    PowerLogic.clear(context.getSource().getPlayerOrException());
                    return 1;
                }),
                // Fills the ult and clears cooldowns. Handy for recording.
                Commands.literal("carregar").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    PowerData data = player.getData(ModAttachments.POWER);
                    data.resetCombat();
                    data.ult = PowerData.MAX_ULT;
                    if (com.starkinhon.battlegroundsmod.power.powers.Sukuna.ID.equals(data.power)) {
                        com.starkinhon.battlegroundsmod.power.powers.sukuna.ModelBar.set(player, 1);
                    }
                    PowerLogic.sync(player);
                    return 1;
                }),
                // Toggles cooldowns and costs off for this player, to test and record moves back to back.
                // "semcooldown true|false" sets it instead (test scripts: a toggle flipped it back on mid-script).
                Commands.literal("semcooldown").executes(context -> noCooldown(context.getSource(), null))
                        .then(Commands.argument("ligado", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                                .executes(context -> noCooldown(context.getSource(),
                                        com.mojang.brigadier.arguments.BoolArgumentType.getBool(context, "ligado")))),
                // Jinwoo's Extraction, for test scripts: 0 as it falls, 1 always fails, 2 always works.
                Commands.literal("extracao").then(Commands.argument("modo", IntegerArgumentType.integer(0, 2)).executes(context -> {
                    com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.force(IntegerArgumentType.getInteger(context, "modo"));
                    return 1;
                })),
                // Awakened mode: skills switch to their stronger "despertado" values.
                Commands.literal("despertar").executes(context -> {
                    ServerPlayer player = context.getSource().getPlayerOrException();
                    PowerData data = player.getData(ModAttachments.POWER);
                    data.awakened = !data.awakened;
                    context.getSource().sendSuccess(() -> Component.translatable(data.awakened
                            ? "message.soulsbattlegrounds.awakened_on" : "message.soulsbattlegrounds.awakened_off"), false);
                    return 1;
                }),
                // Shows the hitboxes of cone moves as white particles.
                Commands.literal("hitbox").executes(context -> {
                    Cone.debug = !Cone.debug;
                    context.getSource().sendSuccess(() -> Component.translatable(Cone.debug
                            ? "message.soulsbattlegrounds.hitbox_on" : "message.soulsbattlegrounds.hitbox_off"), false);
                    return 1;
                }),
                // Power tier: /soul tier shows it, /soul tier <0-10> [jogador] sets it (0 Deus ... 10 Humano).
                Commands.literal("tier")
                        .executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            int tier = Tiers.of(player);
                            context.getSource().sendSuccess(() -> Component.translatable("message.soulsbattlegrounds.tier_is", tier, Tiers.name(tier)), false);
                            return 1;
                        })
                        .then(Commands.argument("tier", IntegerArgumentType.integer(Tiers.DEUS, Tiers.HUMANO))
                                .executes(context -> setTier(context.getSource(), context.getSource().getPlayerOrException(),
                                        IntegerArgumentType.getInteger(context, "tier")))
                                .then(Commands.argument("jogador", EntityArgument.player())
                                        .requires(source -> source.hasPermission(2))
                                        .executes(context -> setTier(context.getSource(), EntityArgument.getPlayer(context, "jogador"),
                                                IntegerArgumentType.getInteger(context, "tier"))))),
                Commands.literal("livro").executes(context -> {
                    context.getSource().getPlayerOrException().getInventory().add(new ItemStack(ModItems.POWER_BOOK.get()));
                    return 1;
                }));
    }

    private static int noCooldown(net.minecraft.commands.CommandSourceStack source, Boolean on)
            throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PowerData data = player.getData(ModAttachments.POWER);
        data.noCooldown = on != null ? on : !data.noCooldown;
        data.cooldowns = new int[PowerData.SLOT_COUNT];
        PowerLogic.sync(player);
        source.sendSuccess(() -> Component.translatable(data.noCooldown
                ? "message.soulsbattlegrounds.no_cooldown_on" : "message.soulsbattlegrounds.no_cooldown_off"), false);
        return 1;
    }
}
