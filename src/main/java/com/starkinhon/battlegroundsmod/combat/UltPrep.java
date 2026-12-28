// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

// Nobody teleports to someone preparing an ult (Stark 2026-12-28, first asked for Gojo's Roxo, then for every ult): the
// free teleports (Ctrl twice, the bosses' and bots' shadow step and reappearing, the flight's Forte from behind) don't
// go to them, so an ult is stopped from range or by running in. Normal skills stay open to a teleport.
// Any ult started by PowerLogic.cast is being prepared while its caster is busy (PowerData.busyTicks). A move still busy
// after it goes off calls done when it does; one that is an ult on another key (the Roxo) calls begin itself.
public final class UltPrep {
    // The task of a move starts the tick after its key: until then it may not have made its caster busy yet.
    private static final int START_TICKS = 2;

    private UltPrep() {
    }

    public static void begin(LivingEntity caster) {
        hold(caster, START_TICKS);
    }

    // Preparing for ticks at least, for a move that doesn't make its caster busy meanwhile.
    public static void hold(LivingEntity caster, int ticks) {
        PowerData data = caster.getData(ModAttachments.POWER);
        data.ultPrep = true;
        data.ultPrepUntil = Math.max(data.ultPrepUntil, caster.level().getGameTime() + ticks);
    }

    // It went off (or was cut off): they can be teleported to again.
    public static void done(LivingEntity caster) {
        caster.getData(ModAttachments.POWER).endUltPrep();
    }

    // The cast answered false. Some moves do so though they started, to pay for themselves later (Naruto's Sage Mode, Miwa's
    // Lua Partida): those are busy or held it by now. Nothing started: over at once, or mashing V with no target would do.
    public static void refused(LivingEntity caster) {
        PowerData data = caster.getData(ModAttachments.POWER);
        if (data.busyTicks <= 0 && data.ultPrepUntil <= caster.level().getGameTime() + START_TICKS) {
            data.endUltPrep();
        }
    }

    // PowerLogic.tick: once it is over, being busy with another move doesn't count.
    public static void tick(LivingEntity caster, PowerData data) {
        if (data.ultPrep && data.busyTicks <= 0 && caster.level().getGameTime() >= data.ultPrepUntil) {
            data.endUltPrep();
        }
    }

    public static boolean preparing(LivingEntity who) {
        if (who == null || !who.isAlive()) {
            return false;
        }
        if (Fuga.charging(who)) {
            return true;
        }
        if (!who.hasData(ModAttachments.POWER)) {
            return false;
        }
        PowerData data = who.getData(ModAttachments.POWER);
        return data.ultPrep && (data.busyTicks > 0 || who.level().getGameTime() < data.ultPrepUntil);
    }

    // Whether who can't teleport to target now, saying why to a player.
    public static boolean blocks(LivingEntity who, LivingEntity target) {
        if (!preparing(target)) {
            return false;
        }
        if (who instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.teleport_ult"), true);
        }
        return true;
    }
}
