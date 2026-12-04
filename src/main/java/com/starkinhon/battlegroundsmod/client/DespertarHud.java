// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.ui.Px;
import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.Powers;
import com.starkinhon.battlegroundsmod.power.SoulSync;

import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

// The Sincronia's moments on the screen of the one they happen to (power/SoulSync.MOMENT_*), as the approved preview
// (forja/despertares v9, ui.js and rest.js):
// - a level: a toast in the interface's plate (the hotbar's and the skill column's: cut corners, the soul's seven shades,
//   lit edge, little stars, the glow breathing behind; no diagonal light bands nor grain on this one, Stark 2026-12-03),
//   the soul's icon in a glass slot, "Sincronia com X: nível N" and the book's key with the points gained. It drops in
//   from the top past its spot, snaps back, and leaves going up. 1 pixel of its grid = 1 GUI pixel.
// - a new soul: its name big in the middle of the screen in its color, "ALMA NOVA" under it.
// - the column (PowerHud): the skill just awakened lights up with a band of light (slotWake), and a skill that can be
//   awakened with the points in hand blinks its rim (ready).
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

    private static float easeOut(float x) {
        x = 1 - sat(x);
        return 1 - x * x * x;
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
        if (kind != SoulSync.MOMENT_LEVEL && kind != SoulSync.MOMENT_SOUL) {
            return;
        }
        Power p = Powers.get(power);
        if (p == null) {
            return;
        }
        RenderSystem.enableBlend();
        Px.begin(graphics, -1, -1);
        try {
            if (kind == SoulSync.MOMENT_LEVEL) {
                toast(p, t, 2.5f, 4.9f);
            } else {
                banner(p, t);
            }
        } finally {
            Px.g.flush();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            Px.end();
        }
    }

    // The name of a new soul: big, white with an edge and a glow in its color, "ALMA NOVA" under it; comes in shrinking
    // from 1.35x at 1.75 s, leaves fading from 4.3 s.
    private static void banner(Power p, float t) {
        if (t < 1.75f || t > 4.7f) {
            return;
        }
        float bk = ramp(t, 1.75f, 1.9f), bo = ramp(t, 4.3f, 4.7f);
        float op = Math.min(bk, 1 - bo);
        if (op <= 0.01f) {
            return;
        }
        int color = SoulColors.of(p);
        String name = p.name().getString().toUpperCase(Locale.ROOT);
        String sub = Component.translatable("despertar.soulsbattlegrounds.alma_nova").getString().toUpperCase(Locale.ROOT);
        float size = 37;
        float cx = Px.GW / 2f, top = Math.round(Px.GH * 0.30f);
        float scale = 1.35f - 0.35f * easeOut(bk);
        var pose = Px.g.pose();
        pose.pushPose();
        pose.translate(cx, top + size * 0.4f, 0);
        pose.scale(scale, scale, 1);
        pose.translate(-cx, -(top + size * 0.4f), 0);
        int w = Px.tw(name, size, true);
        // the glow behind (text-shadow 0 0 18px in its color), fitted to the letters' real ink: Px.T puts the capitals'
        // top at round(top + size * 0.12) and centers the whole advance, whose last column (the bold's gap) has no ink;
        // capitals are 7 font rows tall; plus the 1 px edge all around
        float fs = Px.fontScale(size);
        float gx = Math.round(cx - w / 2f) - 1, gy = Math.round(top + size * 0.12f) - 1;
        int gw = Math.round(w - fs) + 2, gh = Math.round(7 * fs) + 2;
        com.starkinhon.battlegroundsmod.client.SoulPlate.glow(gx, gy, gw, gh, 12, color, 0.55f * op);
        // the dark drop (0 3px #0b0b10), the edge in its color, the white letters
        Px.T(name, cx, top + 2, 0x0B0B10, size, true, 0, false, op);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                if (dx != 0 || dy != 0) {
                    Px.T(name, cx + dx, top + dy, color, size, true, 0, false, op);
                }
            }
        }
        Px.T(name, cx, top, 0xFFFFFF, size, true, 0, false, op);
        // "ALMA NOVA" spaced out (letter-spacing .2em)
        float sy = top + size * 0.78f + 4;
        int gap = 2;
        int sw = 0;
        for (int i = 0; i < sub.length(); i++) {
            sw += Px.tw(sub.substring(i, i + 1), 10) + gap;
        }
        float x = cx - (sw - gap) / 2f;
        for (int i = 0; i < sub.length(); i++) {
            String ch = sub.substring(i, i + 1);
            Px.T(ch, x, sy, 0xF3EFE9, 10, false, -1, true, op);
            x += Px.tw(ch, 10) + gap;
        }
        pose.popPose();
    }

    // The level's toast (ui.js showToast): t0 comes in, t1 leaves.
    private static void toast(Power p, float t, float t0, float t1) {
        if (t < t0 || t >= t1 + 0.35f) {
            return;
        }
        int[] R = SoulPlate.ramp(p.id());
        float e = t - t0, out = sat((t - t1) / 0.35f);
        int pad = 16, h = 30, cut = 3, tx = 31;
        String line1 = Component.translatable("despertar.soulsbattlegrounds.nivel", p.name().getString(), level).getString();
        String line2 = Component.translatable(points > 1 ? "despertar.soulsbattlegrounds.pontos" : "despertar.soulsbattlegrounds.ponto", points)
                .getString();
        String key = PowerHud.shortKey(Keybinds.SKILLS_MENU.getTranslatedKeyMessage().getString());
        int w1 = Px.tw(line1, 10), kw = Math.max(11, Px.tw(key, 10) + 4), w2 = kw + 3 + Px.tw(line2, 10);
        int w = Math.max(110, tx + Math.max(w1, w2) + 8);
        // drops in a step past its spot and snaps back; leaves going up
        float drop = e < 0.16f ? -1 + e / 0.16f * 1.12f : e < 0.26f ? 0.12f - (e - 0.16f) / 0.1f * 0.12f : 0;
        float op = sat(e / 0.1f) * (1 - out);
        if (op <= 0.01f) {
            return;
        }
        float land = e >= 0.16f ? sat(1 - (e - 0.16f) / 0.45f) : 0;
        int x0 = Math.round(Px.GW / 2f - (w + pad * 2) / 2f) + pad;
        int y0 = Math.round(Px.GH * 0.03f + drop * 14 - out * 10) + pad;
        Px.g.flush();
        RenderSystem.setShaderColor(1, 1, 1, op);
        // the glow behind: bursts at the landing, then breathes
        SoulPlate.glow(x0, y0, w, h, 11, R[4], Math.min(1, 0.42f + 0.12f * (float) Math.sin(t * 2.6f) + land * 0.5f));
        List<int[]> lit = SoulPlate.plate(x0, y0, w, h, cut, R, false);
        if (land > 0) {
            // the landing's flash over the plate and its lit edge
            Px.R(x0 + cut, y0 + 1, w - cut * 2, cut, R[6], land * 0.3f);
            Px.R(x0 + 1, y0 + cut + 1, w - 2, h - cut * 2 - 2, R[6], land * 0.3f);
            Px.R(x0 + cut, y0 + h - cut - 1, w - cut * 2, cut, R[6], land * 0.3f);
            for (int[] q : lit) {
                Px.P(q[0], q[1], 0xFFFFFF, land);
            }
        }
        // the soul's icon in the glass slot
        int sx = x0 + 5, sy = y0 + 5, ss = 20;
        SoulPlate.glass(sx, sy, ss, R);
        ResourceLocation icon = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/item/soul_" + p.id() + ".png");
        if (Minecraft.getInstance().getResourceManager().getResource(icon).isPresent()) {
            float ia = sat((e - 0.12f) / 0.2f);
            if (ia > 0.01f) {
                Px.g.flush();
                RenderSystem.setShaderColor(1, 1, 1, op * ia);
                Px.g.blit(icon, sx + 1, sy + 1, 0, 0, ss - 2, ss - 2, ss - 2, ss - 2);
                Px.g.flush();
                RenderSystem.setShaderColor(1, 1, 1, op);
            }
        } else {
            crystal(sx + 2, sy, R);
        }
        // the lines
        Px.T(line1, x0 + tx, y0 + 6, 0xFFFFFF, 10, false, -1, true, 1);
        keyChip(key, x0 + tx, y0 + 16, kw, R);
        Px.T(line2, x0 + tx + kw + 3, y0 + 18, R[5], 10, false, -1, true, 1);
        // little stars on the lit edge
        SoulPlate.twinkle(lit, t, 7, R, 6);
        Px.g.flush();
    }

    // The key on a small plate (PowerHud.keyChip, dark theme).
    private static void keyChip(String key, int x, int y, int w, int[] R) {
        int h = 11;
        Px.R(x + 1, y, w - 2, h, R[0], 1);
        Px.R(x, y + 1, w, h - 2, R[0], 1);
        Px.R(x + 1, y + 1, w - 2, h - 2, R[1], 1);
        Px.R(x + 1, y + 1, w - 2, 1, R[4], 1);
        Px.R(x + 1, y + 1, 1, h - 3, R[4], 1);
        Px.R(x + 2, y + 2, w - 4, h - 4, Px.mix(R[1], R[0], 0.4f), 1);
        Px.T(key, x + w / 2f, y + 2, R[6], 10, false, 0, false, 1);
    }

    // The soul's crystal when it has no icon: 2 GUI pixels per pixel of the drawing.
    private static final String[] CRY = {"...00...", "..0650..", ".066540.", ".065430.", ".065430.", ".065430.", ".054320.", "..0430..",
            "..0320..", "...00..."};

    private static void crystal(int x, int y, int[] R) {
        for (int j = 0; j < CRY.length; j++) {
            for (int i = 0; i < CRY[j].length(); i++) {
                char ch = CRY[j].charAt(i);
                if (ch != '.') {
                    Px.R(x + i * 2, y + j * 2, 2, 2, R[ch - '0'], 1);
                }
            }
        }
    }
}
