// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.animal.luta;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.animal.db.DbCreature;
import com.starkinhon.battlegroundsmod.power.Progression;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Every fight going on with the remade mobs (Luta): starts them, ticks them, pays at the end.
public final class Lutas {
    private static final List<Luta> LUTAS = new ArrayList<>();
    private static int proxima;
    // how far apart two of the same band can be and still join the same fight
    private static final double BANDO = 26, SOLTOS = 11;
    private static final int MAX = 10;

    private Lutas() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent e) -> Motor.prepara());
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> {
            LUTAS.clear();
            com.starkinhon.battlegroundsmod.universe.Bandos.esquece();
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> tick());
    }

    private static void tick() {
        if (LUTAS.isEmpty()) {
            return;
        }
        for (Luta l : new ArrayList<>(LUTAS)) {
            if (!l.acabou) {
                l.tick();
            }
        }
        LUTAS.removeIf(l -> l.acabou);
    }

    // This one saw (or was hit by) someone: its band fights them.
    public static void comeca(DbCreature e, LivingEntity alvo) {
        if (e.luta != null || !e.isAlive() || alvo == null || !alvo.isAlive() || !(e.level() instanceof ServerLevel level) || !Motor.pronto()) {
            return;
        }
        List<DbCreature> bando = new ArrayList<>();
        bando.add(e);
        for (DbCreature o : level.getEntitiesOfClass(DbCreature.class, e.getBoundingBox().inflate(BANDO, 12, BANDO), o -> o != e && o.novo() && o.isAlive()
                && o.luta == null && junto(e, o))) {
            if (bando.size() < MAX) {
                bando.add(o);
            }
        }
        if (e.grupo() == 0) {
            int g = level.random.nextInt(Integer.MAX_VALUE - 1) + 1;
            for (DbCreature o : bando) {
                o.grupo(g);
            }
        }
        LUTAS.add(new Luta(++proxima, bando, alvo));
    }

    private static boolean junto(DbCreature e, DbCreature o) {
        if (e.grupo() != 0 || o.grupo() != 0) {
            return e.grupo() == o.grupo();
        }
        return o.distanceToSqr(e) < SOLTOS * SOLTOS && o.getType() == e.getType() && o.alfa() == e.alfa();
    }

    // How much of this blow goes in, as the fight sees it.
    public static float apanha(DbCreature e, DamageSource source, float dano) {
        return e.luta == null ? dano : e.luta.luta.apanha(e.luta, source, dano);
    }

    public static void morreu(DbCreature e) {
        if (e.luta != null) {
            e.luta.luta.morreu(e.luta);
        }
    }

    // A player's click, whether it lands or not.
    public static void clicou(LivingEntity quem) {
        if (!LUTAS.isEmpty()) {
            Luta.clicou(LUTAS, quem);
        }
    }

    public static int quantas() {
        return LUTAS.size();
    }

    // The band is over: whoever fought it takes what the ones that ran were worth, and one more for the band itself (two for an
    // alpha). Each of the fallen already paid like any enemy.
    static void venceu(Luta l) {
        if (l.doMundo) {
            com.starkinhon.battlegroundsmod.universe.Bandos.limpou(l.level, l.ultimoLugar);
        }
        for (ServerPlayer p : l.gente()) {
            Progression.bando(p, l.tier, l.fugiram + (l.alfa() ? 2 : 1), l.ultimoLugar);
        }
    }
}
