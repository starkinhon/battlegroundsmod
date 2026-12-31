// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.client.x1.Beira;
import com.starkinhon.battlegroundsmod.client.x1.Elenco;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SoulSync;

import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;

// The Sincronia's moments on the screen of the one they happen to (power/SoulSync.MOMENT_*), painted by x1/Beira (preview
// despertar.js, approved by Stark 2026-12-31):
// - a level: a torn strip on top with the soul, "Sincronia com X", the new level and the points gained.
// - a new soul: the world is torn from side to side and the soul runs in and stops in its own pose.
// - the column (PowerHud): the skill just awakened lights up with a band of light (slotWake) and its name comes out of it, and
//   a skill that can be awakened with the points in hand blinks its rim (ready).
// The world's part (crystals, crowns, motes) is client/fx/DespertarFx.
public final class DespertarHud {
    private static int kind;
    private static String power = "";
    private static int level, slot, points;
    private static java.util.List<Integer> slots = java.util.List.of();
    // when the moment started, already in the preview's time (the level starts at 1.55 s or 2.45 s)
    private static long startMs;
    private static float t0;

    private DespertarHud() {
    }

    public static void start(ModPayloads.SoulMoment m, float startAt, java.util.List<Integer> awakened) {
        kind = m.kind();
        power = m.power();
        level = m.level();
        slot = m.slot();
        slots = java.util.List.copyOf(awakened);
        points = m.points();
        t0 = startAt;
        startMs = Util.getMillis();
    }

    public static void clear() {
        kind = 0;
    }

    // The moment's time in the preview's seconds.
    private static float time() {
        return t0 + (Util.getMillis() - startMs) / 1000f;
    }

    private static float sat(float x) {
        return Math.max(0, Math.min(1, x));
    }

    private static float ramp(float t, float a, float b) {
        return sat((t - a) / (b - a));
    }

    private static float smooth(float x) {
        x = sat(x);
        return x * x * (3 - 2 * x);
    }

    // ---------------------------------------------------------------- the column

    // For the skill column: {how lit the icon is (0 = still the padlock), the band of light 0..1 (0 or 1 = none)}, or
    // null when this slot has nothing going on.
    public static float[] slotWake(String powerId, int s) {
        if (kind == 0 || !(s == slot || slots.contains(s)) || !power.equals(powerId)) {
            return null;
        }
        float t = time();
        float a0, a1, w0, w1;
        if (kind == SoulSync.MOMENT_SOUL) {
            a0 = 1.95f;
            a1 = 2.4f;
            w0 = 1.9f;
            w1 = 2.6f;
        } else if (kind == SoulSync.MOMENT_SKILL) {
            a0 = 0.55f;
            a1 = 1.0f;
            w0 = 0.5f;
            w1 = 1.2f;
        } else if (kind == SoulSync.MOMENT_KIT) {
            a0 = 4.0f;
            a1 = 4.4f;
            w0 = 4.0f;
            w1 = 4.7f;
        } else {
            return null;
        }
        if (t >= Math.max(a1, w1)) {
            return null;
        }
        return new float[] {smooth(ramp(t, a0, a1)), ramp(t, w0, w1)};
    }

    // A locked skill the points in hand can awaken: its rim blinks (0..1), the preview's "ready".
    public static float ready(Power p, int s) {
        var player = Minecraft.getInstance().player;
        if (player == null || p == null || !SoulSync.canAwaken(player, p, s)) {
            return 0;
        }
        return 0.5f + 0.5f * (float) Math.sin(Util.getMillis() / 1000.0 * 7);
    }

    // ---------------------------------------------------------------- the screen

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        com.starkinhon.battlegroundsmod.client.fx.DespertarFx.flushHeld();
        Minecraft mc = Minecraft.getInstance();
        if (kind == 0 || mc.player == null || mc.options.hideGui) {
            return;
        }
        float t = time();
        if (t > 10) {
            // the column's light is over too
            kind = 0;
            return;
        }
        Power p = Powers.get(power);
        if (p == null) {
            return;
        }
        String id = Elenco.alma(p);
        if (kind == SoulSync.MOMENT_LEVEL && t >= 2.5f && t < 5.9f) {
            Beira.nivel(graphics, id, I18n.get("despertar.soulsbattlegrounds.sincronia", Alma.limpa(p.name().getString())), level, 10,
                    points <= 0 ? "" : I18n.get(points > 1 ? "despertar.soulsbattlegrounds.pontos" : "despertar.soulsbattlegrounds.ponto", points), tecla(), (t - 2.5f) * 1000);
        } else if (kind == SoulSync.MOMENT_SOUL && t >= 1.75f && t < 6.05f) {
            Beira.almaNova(graphics, id, I18n.get("despertar.soulsbattlegrounds.alma_nova"), I18n.get("despertar.soulsbattlegrounds.dica", tecla()), (t - 1.75f) * 1000);
        } else if (kind == SoulSync.MOMENT_SKILL && t < 3) {
            Beira.tecnica(graphics, id, slot, I18n.get("despertar.soulsbattlegrounds.tecnica"), t * 1000);
        }
    }

    // A level or a new soul is on the screen (or about to be).
    static boolean ocupa() {
        float t = time();
        return kind == SoulSync.MOMENT_LEVEL && t >= 2.2f && t < 5.9f || kind == SoulSync.MOMENT_SOUL && t >= 1.5f && t < 6.05f;
    }

    private static String tecla() {
        return PowerHud.shortKey(Keybinds.SKILLS_MENU.getTranslatedKeyMessage().getString());
    }
}
