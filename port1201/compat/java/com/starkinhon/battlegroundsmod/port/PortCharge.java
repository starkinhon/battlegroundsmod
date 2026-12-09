package com.starkinhon.battlegroundsmod.port;

import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.power.PowerLogic;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;

import java.util.Map;
import java.util.WeakHashMap;

// Port 1.20.1: as técnicas que deixam o personagem PARADO carregando (Fuga do Sukuna, Roxo do Gojo) não abrem mais a
// luta (Stark, 2026-12-09: o Sukuna parava pra carregar o Fuga no começo e apanhava pra cacete do Sukuna do JJC; o Gojo
// abria carregando o Roxo). Os mobs dos outros mods são rápidos e não deixam ninguém carregar em paz.
// - Nunca nos primeiros OPENING ticks da luta.
// - Só sem estar apanhando (nenhum golpe recebido nos últimos QUIET ticks) e com o alvo longe (FAR blocos) ou
//   atordoado. Alvo atordoado libera sempre (fora a abertura).
// - Se apanhar BREAK_HITS vezes enquanto carrega, a carga quebra (a recarga já gasta fica: não tenta de novo na hora).
// Vale pros combos que terminam na carga também (SoulBossAI, PORT_EDITS).
public final class PortCharge {
    // bossId -> técnica de carga longa e quanto tempo ele fica parado nela (ticks)
    private static final Map<String, Map<String, Integer>> LONG = Map.of(
            "sukuna", Map.of("fuga", 240),
            "gojo", Map.of("roxo", 120));
    private static final int OPENING = 20 * 20;
    private static final int QUIET = 60;
    private static final double FAR = 16;
    private static final int BREAK_HITS = 2;
    // sem alvo por esse tempo = luta nova
    private static final int NEW_FIGHT = 20 * 10;

    private static final class State {
        long fightStart = -1;
        long lastSeen = -1;
        long lastHit = -100000;
        long chargingUntil = -1;
        int hits;
    }

    private static final Map<SoulBoss, State> STATES = new WeakHashMap<>();

    private PortCharge() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(PortCharge::onDamage);
    }

    private static State state(SoulBoss boss) {
        return STATES.computeIfAbsent(boss, b -> new State());
    }

    public static boolean isLong(SoulBoss boss, String skill) {
        Map<String, Integer> m = LONG.get(boss.bossId());
        return m != null && m.containsKey(skill);
    }

    public static boolean comboHasLong(SoulBoss boss, java.util.List<String> steps) {
        for (String step : steps) {
            if (isLong(boss, step)) {
                return true;
            }
        }
        return false;
    }

    // Combo com carga longa que ainda não pode.
    public static boolean comboBlocked(SoulBoss boss, java.util.List<String> steps, LivingEntity target, double distance,
            boolean stunned) {
        for (String step : steps) {
            if (isLong(boss, step) && !allowed(boss, step, target, distance, stunned)) {
                return true;
            }
        }
        return false;
    }

    // Chamado a cada decisão com alvo: marca o começo da luta.
    public static void seen(SoulBoss boss) {
        State s = state(boss);
        long now = boss.level().getGameTime();
        if (s.fightStart < 0 || now - s.lastSeen > NEW_FIGHT) {
            s.fightStart = now;
        }
        s.lastSeen = now;
    }

    // Pode começar a carga agora?
    public static boolean allowed(SoulBoss boss, String skill, LivingEntity target, double distance, boolean stunned) {
        if (!isLong(boss, skill)) {
            return true;
        }
        seen(boss);
        State s = state(boss);
        long now = boss.level().getGameTime();
        if (now - s.fightStart < OPENING) {
            return false;
        }
        if (stunned) {
            return true;
        }
        return now - s.lastHit >= QUIET && distance >= FAR;
    }

    // A carga começou (SoulBossAI.begin).
    public static void started(SoulBoss boss, String skill) {
        Map<String, Integer> m = LONG.get(boss.bossId());
        Integer ticks = m == null ? null : m.get(skill);
        if (ticks != null) {
            State s = state(boss);
            s.chargingUntil = boss.level().getGameTime() + ticks;
            s.hits = 0;
        }
    }

    private static void onDamage(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof SoulBoss boss) || boss.level().isClientSide || event.getAmount() <= 0) {
            return;
        }
        State s = state(boss);
        long now = boss.level().getGameTime();
        s.lastHit = now;
        if (now < s.chargingUntil && ++s.hits >= BREAK_HITS) {
            s.chargingUntil = -1;
            s.hits = 0;
            PowerLogic.interrupt(boss);
        }
    }
}
