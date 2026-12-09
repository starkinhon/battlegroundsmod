package com.starkinhon.battlegroundsmod.port;

import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.power.PowerLogic;

import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

// Port 1.20.1: as técnicas que deixam o personagem PARADO carregando (Fuga do Sukuna, Roxo do Gojo) não abrem mais a
// luta (Stark, 2026-12-09: o Sukuna parava pra carregar o Fuga no começo e apanhava pra cacete do Sukuna do JJC; o Gojo
// abria carregando o Roxo). Os mobs dos outros mods são rápidos e não deixam ninguém carregar em paz.
// - Nunca nos primeiros OPENING ticks da luta.
// - Só sem estar apanhando (nenhum golpe recebido nos últimos QUIET ticks) e com o alvo longe (FAR blocos) ou
//   atordoado. Alvo atordoado libera sempre (fora a abertura).
// - Se apanhar BREAK_HITS vezes enquanto carrega, a carga quebra (a recarga já gasta fica: não tenta de novo na hora).
// Vale pros combos que terminam na carga também (SoulBossAI, PORT_EDITS).
// Ult (domínio, Genki, Hellzone...) de qualquer um também não abre a luta: nada de ult nos primeiros OPENING ticks.
public final class PortCharge {
    // bossId -> técnicas de carga longa conhecidas (ele fica parado carregando). As outras o port aprende sozinho: a
    // técnica que deixa o personagem preso por LEARN ticks seguidos entra na lista (LEARNED) na hora.
    private static final Map<String, Set<String>> LONG = Map.ofEntries(
            Map.entry("sukuna", Set.of("fuga")),
            Map.entry("gojo", Set.of("roxo")),
            Map.entry("goku", Set.of("genki")),
            Map.entry("vegeta", Set.of("final_flash")),
            Map.entry("freeza", Set.of("death_ball")),
            Map.entry("freeza_total", Set.of("death_ball", "supernova")),
            Map.entry("freeza_divino", Set.of("supernova")),
            Map.entry("madara", Set.of("meteoro", "meteoro_duplo", "katon", "katon_gigante")),
            Map.entry("shigaraki", Set.of("tentaculos")),
            Map.entry("sasuke", Set.of("kirin")),
            Map.entry("piccolo", Set.of("makankosappo")),
            Map.entry("aizen", Set.of("raikoho")),
            Map.entry("pain", Set.of("vila", "lua")),
            Map.entry("makima", Set.of("ritual")),
            Map.entry("kame", Set.of("mafuba")),
            Map.entry("raditz", Set.of("double_sunday")));
    private static final Set<String> LEARNED = new HashSet<>();
    private static final int LEARN = 50;
    // Quanto tempo depois de começar uma carga os golpes recebidos ainda contam pra quebrar.
    private static final int CHARGE_WINDOW = 20 * 12;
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
        String move;
        long moveStart;
        int busyRun;
    }

    private static final Map<SoulBoss, State> STATES = new WeakHashMap<>();

    private PortCharge() {
    }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(PortCharge::onDamage);
        MinecraftForge.EVENT_BUS.addListener(PortCharge::onTick);
    }

    private static State state(SoulBoss boss) {
        return STATES.computeIfAbsent(boss, b -> new State());
    }

    public static boolean isLong(SoulBoss boss, String skill) {
        Set<String> m = LONG.get(boss.bossId());
        return m != null && m.contains(skill) || LEARNED.contains(boss.bossId() + ":" + skill);
    }

    private static boolean isUlt(SoulBoss boss, String skill) {
        try {
            var sk = boss.spec().skills().get(skill);
            return sk != null && "ult".equals(sk.tipo());
        } catch (RuntimeException e) {
            return false;
        }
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
            if ((isLong(boss, step) || isUlt(boss, step)) && !allowed(boss, step, target, distance, stunned)) {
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
        boolean ult = isUlt(boss, skill);
        if (!isLong(boss, skill) && !ult) {
            return true;
        }
        seen(boss);
        State s = state(boss);
        long now = boss.level().getGameTime();
        if (now - s.fightStart < OPENING) {
            return false;
        }
        if (!isLong(boss, skill)) {
            return true; // ult que não prende: só a abertura
        }
        if (stunned) {
            return true;
        }
        return now - s.lastHit >= QUIET && distance >= FAR;
    }

    // A carga começou (SoulBossAI.begin).
    public static void started(SoulBoss boss, String skill) {
        State s = state(boss);
        s.move = skill;
        s.moveStart = boss.level().getGameTime();
        s.busyRun = 0;
        if (isLong(boss, skill)) {
            s.chargingUntil = s.moveStart + CHARGE_WINDOW;
            s.hits = 0;
        }
    }

    // Só técnica de longe ou ult aprende (soco forte, barragem, agarrão e controles ficam de fora: prender o alvo é o
    // objetivo deles).
    private static boolean learnable(SoulBoss boss, String skill) {
        try {
            var sk = boss.spec().skills().get(skill);
            return sk != null && ("alcance".equals(sk.tipo()) || "ult".equals(sk.tipo()) || "livre".equals(sk.tipo()));
        } catch (RuntimeException e) {
            return false;
        }
    }

    // Aprende: a técnica que deixou o personagem preso LEARN ticks seguidos vira carga longa.
    private static void onTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof SoulBoss boss) || boss.level().isClientSide) {
            return;
        }
        State s = STATES.get(boss);
        if (s == null || s.move == null) {
            return;
        }
        boolean busy = boss.powerData().busyTicks > 0;
        long now = boss.level().getGameTime();
        if (!busy) {
            if (now - s.moveStart > 10) {
                s.move = null;
                s.chargingUntil = Math.min(s.chargingUntil, now);
            }
            return;
        }
        if (++s.busyRun >= LEARN && !isLong(boss, s.move) && learnable(boss, s.move)) {
            LEARNED.add(boss.bossId() + ":" + s.move);
            s.chargingUntil = now + CHARGE_WINDOW;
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
