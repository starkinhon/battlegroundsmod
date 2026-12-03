// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.ui.Canvas;
import com.starkinhon.battlegroundsmod.client.ui.Px;
import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

// The Caminho tab of the Diário (J), in the "constelação" look approved in the web preview "Caminho sem cara de IA"
// (Stark 2026-12-02: the old one, cards with a colored stripe, beads and a cream tab, looked like a generic UI). No boxes:
// each universe is a constellation of 7 stars rising from its master's face (Kame, Kakashi, Yaga) to the star at the top,
// Os mais fortes, where the three lines meet. The done steps are lit and joined; the current one pulses with a spark
// running up the line into it; the next ones are faint dots. Under each master: the universe, where the player is and
// what to do now. Clicking a master follows that path; "Ocultar missão" at the top right takes the path off the corner of
// the screen (it keeps counting). Os mais fortes is locked until the three are done, then Hashirama, Freeza em Poder Total
// and Toji take turns in its medallion. The layout is the preview's 480 x 270 grid, centered on the real one.
// Everything static (sky, medallions, faces) is painted once into textures and blitted.
final class PathTab {
    private static final int WHITE = 0xFFFFFF, DIM = 0x8C88A0, SOFT = 0xD6D2E2, GREY = 0xAAA6BE;
    private static final String K = "screen.soulsbattlegrounds.diario.";
    private static final String[] FACE = {"npc_mestre_kame", "npc_kakashi", "npc_yaga"};
    private static final String[] SHORT = {"db", "nr", "jj"};
    private static final String[] STRONGEST = {"hashirama", "freeza_total", "toji"};
    // Dragon Ball gold, Naruto chakra blue, Jujutsu violet (the preview's rampS); the last one red, locked grey
    private static final int[][] RM = {SoulPlate.ramp(40, 0.75f), SoulPlate.ramp(205, 0.62f), SoulPlate.ramp(276, 0.62f)};
    private static final int[] FIM = SoulPlate.ramp(4, 0.72f), GRAY = SoulPlate.ramp(240, 0.05f), TAB = SoulPlate.ramp(44, 0.75f);
    private static final int[] CX = {104, 240, 376};
    private static final int[][] DX = {{0, -14, -5, 11, 3, -12, -3}, {0, 12, 17, 7, -9, -15, -4}, {0, -11, 8, -7, 12, -8, 4}};
    private static final int[] YS = {174, 159, 144, 129, 114, 99, 84};
    private static final int MED_Y = 200, FIM_X = 240, FIM_Y = 34;
    private static final String[] EYE_OPEN = {"..###..", ".#...#.", "#..#..#", ".#...#.", "..###.."};
    private static final String[] EYE_SHUT = {".......", ".......", "#######", ".#.#.#.", "......."};

    private float t;
    private float ox, oy;
    private List<String> tip;
    private int[] tipRm;
    private float tipX, tipY;
    // a box the lines into the last star skip (its name and text)
    private float[] excl;

    // Starts the deal-in again (the tab was just opened).
    void reset() {
        t = 0;
    }

    private static String tr(String key, Object... args) {
        return I18n.get(K + key, args);
    }

    private static String quest(String key) {
        return I18n.get("quest.soulsbattlegrounds." + key);
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 0.6f));
    }

    private float x(float px) {
        return ox + px;
    }

    private float y(float py) {
        return oy + py;
    }

    void draw(float dt) {
        t += dt;
        ox = Math.round(Px.GW / 2f - 240);
        oy = Math.round(Px.clamp((Px.GH - 270) / 2f, -4, 60));
        tip = null;
        sky();
        boolean on = PathClient.on();
        for (int u = 0; u < 3; u++) {
            column(u, on);
        }
        strongest(on);
        if (!on) {
            float a = Px.easeOut((t - 0.6f) / 0.4f);
            Px.T(tr("caminho.vazio"), Px.GW / 2f, y(128), SOFT, 8, true, 0, true, a);
        }
        hideButton(on);
        if (tip != null) {
            int w = 0;
            for (int i = 0; i < tip.size(); i++) {
                w = Math.max(w, Px.tw(tip.get(i), 8, i == 0));
            }
            w += 10;
            int h = 6 + tip.size() * 10;
            float tx = Px.clamp(tipX - w / 2f, 4, Px.GW - w - 4), ty = Px.clamp(tipY - h, 4, Px.GH - h - 4);
            Px.g.pose().pushPose();
            Px.g.pose().translate(0, 0, 400);
            Px.R(tx, ty, w, h, tipRm[0], 0.95f);
            Px.R(tx, ty + h - 1, w, 1, tipRm[3], 0.9f);
            for (int i = 0; i < tip.size(); i++) {
                Px.T(tip.get(i), tx + 5, ty + 3 + i * 10, i == 0 ? tipRm[6] : 0xC8C8D8, 8, i == 0, -1, false, 1);
            }
            Px.g.pose().popPose();
        }
    }

    private void showTip(List<String> lines, int[] rm, float x, float y) {
        tip = lines;
        tipRm = rm;
        tipX = x;
        tipY = y;
    }

    // Where the Diário's first-time tutorial (DiarioTutorial) shines its light, as {cx, cy, rx, ry} on the grid:
    // 0 the tabs, 1 the three masters, 2 the current star of the followed path, 3 Ocultar missão, 4 Os mais fortes.
    float[] spot(int which) {
        switch (which) {
            case 0: {
                float r = tabsRight();
                return new float[] {(10 + r) / 2f, 14, (r - 10) / 2f + 8, 15};
            }
            case 1:
                return new float[] {x(240), y(204), 182, 24};
            case 2: {
                int u = Math.max(0, PathClient.UNIS.indexOf(PathClient.active));
                float[] s = star(u, Math.min(PathClient.step(u), PathClient.STEPS - 1));
                return new float[] {Math.round(s[0]), Math.round(s[1]), 15, 15};
            }
            case 3: {
                String lb = tr(offScreen() ? "caminho.mostrar_missao" : "caminho.ocultar_missao");
                int w = Px.tw(lb, 8, true);
                float sx = Px.GW - 14 - w - 11, x0 = sx - 8, bw = w + 23;
                return new float[] {x0 + bw / 2f, 14, bw / 2f + 8, 14};
            }
            default:
                return new float[] {x(FIM_X), y(FIM_Y + 10), 64, 28};
        }
    }

    // ---------------------------------------------------------------- the tabs (also over the map)

    // Two words at the top left, no box: the open one white, the other dim (lit under the mouse).
    static void tabs(boolean path, Runnable toPath, Runnable toMap) {
        float x = 14, y = 9;
        String[][] tabs = {{tr("caminho"), "p"}, {tr("mapa"), "m"}};
        for (String[] tb : tabs) {
            boolean isPath = tb[1].equals("p"), on = isPath == path;
            int w = Px.tw(tb[0], 10, true);
            boolean hot = !on && Px.over(x - 3, y - 3, w + 6, 16);
            Px.T(tb[0], x, y, on ? WHITE : hot ? 0xE6E2F0 : DIM, 10, true, -1, true, 1);
            Px.hit(x - 3, y - 3, w + 6, 16, on ? null : isPath ? toPath : toMap);
            x += w + 16;
        }
    }

    // Where the tabs end (the map keeps its pins out of there).
    static float tabsRight() {
        return 14 + Px.tw(tr("caminho"), 10, true) + 16 + Px.tw(tr("mapa"), 10, true) + 4;
    }

    // ---------------------------------------------------------------- the sky

    // The night: the game darkened, a nebula band going gold, blue and violet under the three paths, fixed stars, a
    // vignette (PathSky, painted at the screen's real resolution off the render thread, fading in when ready), and
    // some stars twinkling live.
    private static String skyKey;
    private static CompletableFuture<int[]> skyJob;
    private static long skyAt;

    private void sky() {
        float fade = Px.easeOut(t / 0.3f);
        Px.R(0, 0, Px.GW, Px.GH, Px.rgb(5, 6, 16), 0.86f * fade);
        int gw = Px.GW, gh = Px.GH;
        float c0 = x(CX[0]), c1 = x(CX[1]), c2 = x(CX[2]);
        // one real pixel per screen pixel, capped so a huge window does not paint a giant picture
        int k = Math.max(1, Math.min(Px.S, (int) Math.sqrt(4_500_000.0 / (gw * gh))));
        int w = gw * k, h = gh * k;
        String key = "sky|" + w + "|" + h + "|" + Math.round(c0);
        if (!key.equals(skyKey)) {
            if (skyKey != null) {
                drop(skyKey);
            }
            skyKey = key;
            skyAt = 0;
            float[] cx = {c0, c1, c2};
            skyJob = CompletableFuture.supplyAsync(() -> PathSky.paint(w, h, k, cx, RM), Util.backgroundExecutor());
        }
        CompletableFuture<int[]> job = skyJob;
        if (job.isDone() && !job.isCompletedExceptionally()) {
            long now = Util.getMillis();
            if (skyAt == 0) {
                skyAt = now;
            }
            float in = Px.clamp((now - skyAt) / 300f, 0, 1);
            tex(key, 0, 0, fade * in, gw, gh, () -> new Canvas(w, h, job.join()));
        }
        for (int i = 0; i < 26; i++) {
            float sx = Canvas.hash(i, 1, 91) * gw, sy = Canvas.hash(i, 2, 91) * gh;
            float s = (float) Math.sin(t * (0.6f + Canvas.hash(i, 3, 91)) * 2 + i * 1.7f);
            if (s > 0.4f) {
                star(sx, sy, RM[Math.min(2, (int) (sx / (gw / 3f)))], (s - 0.4f) / 0.6f * 0.7f * fade, false);
            }
        }
    }

    // ---------------------------------------------------------------- one path

    private float reveal(int u, int i) {
        return Px.clamp((t - 0.25f - u * 0.06f - i * 0.07f) / 0.25f, 0, 1);
    }

    private float[] star(int u, int i) {
        return new float[] {x(CX[u] + DX[u][i]), y(YS[i])};
    }

    private void column(int u, boolean on) {
        int[] rm = RM[u];
        String uni = PathClient.UNIS.get(u);
        int step = PathClient.step(u);
        boolean done = step >= PathClient.STEPS, act = uni.equals(PathClient.active);
        float dim = on ? (act || done ? 1 : 0.78f) : 0.45f;
        float cx = x(CX[u]), my = y(MED_Y);
        // the line from the medallion up to the first star, then between the stars
        float[] s0 = star(u, 0);
        lineGap(cx, my, s0[0], s0[1], 17, 4, rm[4], 0.45f * dim * reveal(u, 0), step > 0 ? 0 : 2);
        for (int i = 0; i < PathClient.STEPS - 1; i++) {
            float k = reveal(u, i + 1);
            float[] a = star(u, i), b = star(u, i + 1);
            if (i + 1 < step) {
                lineGap(a[0], a[1], b[0], b[1], 3, 3, rm[4], 0.75f * k * dim, 0);
            } else if (i + 1 == step) {
                lineGap(a[0], a[1], b[0], b[1], 3, 5, rm[4], 0.6f * k * dim, 0);
            } else {
                lineGap(a[0], a[1], b[0], b[1], 3, 3, rm[4], 0.45f * k * dim, 3);
            }
        }
        // a spark running up the lit part of the line, into the current star
        if (on && !done && step > 0 && t > 1) {
            List<float[]> segs = new ArrayList<>();
            segs.add(new float[] {cx, my - 17});
            for (int i = 0; i <= step; i++) {
                segs.add(star(u, i));
            }
            float per = 2.2f, p = (t % per) / per;
            int total = segs.size() - 1;
            float f = p * total;
            int si = Math.min(total - 1, (int) f);
            float q = f - si;
            float[] a = segs.get(si), b = segs.get(si + 1);
            float sx = a[0] + (b[0] - a[0]) * q, sy = a[1] + (b[1] - a[1]) * q;
            star(sx, sy, rm, dim * (1 - (float) Math.pow(p, 4)), false);
            Px.P(Math.round(sx - (b[0] - a[0]) * 0.08f), Math.round(sy - (b[1] - a[1]) * 0.08f), rm[5], 0.5f * dim);
        }
        // the stars
        for (int i = 0; i < PathClient.STEPS; i++) {
            float k = reveal(u, i);
            if (k <= 0) {
                continue;
            }
            float[] s = star(u, i);
            float sx = Math.round(s[0]), sy = Math.round(s[1]);
            boolean ok = i < step, now = on && i == step, hot = k >= 1 && Px.over(sx - 5, sy - 5, 11, 11);
            String id = "cam_" + SHORT[u] + (i + 1);
            if (ok) {
                float tw = 0.8f + 0.2f * (float) Math.sin(t * (1.2f + Canvas.hash(u, i, 3)) * 2 + i);
                if (hot) {
                    Px.glow(sx, sy, 12, rm[4], 0.45f);
                }
                star(sx, sy, rm, k * tw * dim, true);
            } else if (now) {
                float pu = 0.5f + 0.5f * (float) Math.sin(t * 3.2f);
                Px.glow(sx, sy, 15 + pu * 4, rm[4], (0.3f + 0.2f * pu) * k);
                int rays = 5 + Math.round(pu * 2);
                for (int r = 3; r <= rays; r++) {
                    float a = k * (1 - (r - 3) / 5f);
                    Px.P(sx + r, sy, rm[6], a);
                    Px.P(sx - r, sy, rm[6], a);
                    Px.P(sx, sy + r, rm[6], a);
                    Px.P(sx, sy - r, rm[6], a);
                }
                Px.P(sx + 1, sy + 1, rm[5], k * 0.7f);
                Px.P(sx - 1, sy - 1, rm[5], k * 0.7f);
                Px.P(sx + 1, sy - 1, rm[5], k * 0.7f);
                Px.P(sx - 1, sy + 1, rm[5], k * 0.7f);
                star(sx, sy, rm, k, true);
                aura(sx, sy, 8, rm, 8, 1.6f);
            } else {
                float tw = 0.75f + 0.25f * (float) Math.sin(t * (1 + Canvas.hash(u, i, 7)) * 1.6f + i * 2);
                Px.P(sx, sy, rm[6], 0.7f * k * dim * tw);
                Px.P(sx + 1, sy, rm[3], 0.7f * k * dim);
                Px.P(sx - 1, sy, rm[3], 0.7f * k * dim);
                Px.P(sx, sy + 1, rm[3], 0.7f * k * dim);
                Px.P(sx, sy - 1, rm[3], 0.7f * k * dim);
                if (hot) {
                    Px.glow(sx, sy, 9, rm[3], 0.35f);
                }
            }
            if (hot) {
                List<String> lines = new ArrayList<>();
                if (ok) {
                    lines.add(quest(id + ".titulo"));
                    lines.add(tr("caminho.feito"));
                } else if (now) {
                    lines.add(quest(id + ".titulo"));
                    lines.addAll(Px.wrap(quest(id), 150, 8));
                } else {
                    lines.add("???");
                    lines.add(on ? tr("caminho.passo", i + 1, PathClient.STEPS) : tr("caminho.comeca"));
                }
                showTip(lines, rm, sx, sy - 8);
            }
        }
        // the master's medallion: click to follow (not the one already followed, nor a finished one)
        float mk = Px.clamp((t - 0.05f - u * 0.08f) / 0.3f, 0, 1);
        boolean pickable = on && !done && !act;
        boolean mhot = mk >= 1 && pickable && Px.over(cx - 16, my - 16, 32, 32);
        if (act && !offScreen()) {
            Px.glow(cx, my, 32, rm[4], 0.22f + 0.06f * (float) Math.sin(t * 2));
        }
        medal(cx, my, 13, on ? rm : GRAY, mhot, mk * (on ? 1 : 0.7f));
        if (act && !offScreen() && !mhot) {
            aura(cx, my, 19, rm, 14, 0.7f);
        }
        face("textures/entity/" + FACE[u] + ".png", cx, my, 12, mk * (on ? (act || done ? 1 : 0.85f) : 0.45f));
        if (mhot) {
            showTip(List.of(tr("caminho.seguir"), tr("caminho.seguir_dica")), rm, cx, my - 22);
        }
        if (pickable) {
            Px.hit(cx - 16, my - 16, 32, 32, () -> {
                PacketDistributor.sendToServer(new ModPayloads.PathPick(uni));
                PathClient.active = uni;
                PathClient.hidden = false;
                click();
            });
        }
        // the caption: universe, where the player is, what to do now
        float ty = my + 20;
        Px.T(tr("caminho." + uni), cx, ty, on ? (act ? WHITE : rm[6]) : 0x9692AA, 9, true, 0, true, mk);
        ty += 11;
        if (!on) {
            return;
        }
        String st = done ? tr("caminho.completo") : act ? tr(offScreen() ? "caminho.oculto" : "caminho.seguindo")
                : tr("caminho.passo", step + 1, PathClient.STEPS);
        Px.T(st, cx, ty, done ? rm[5] : act ? (offScreen() ? DIM : rm[5]) : 0xA09CB4, 8, false, 0, false, mk);
        ty += 10;
        if (!done) {
            String id = "cam_" + SHORT[u] + (step + 1);
            Px.T(Px.fit(quest(id + ".titulo"), 128, 8), cx, ty, act ? WHITE : SOFT, 8, true, 0, true, mk);
            ty += 9;
            List<String> w = Px.wrap(quest(id), 124, 8);
            for (int k = 0; k < Math.min(2, w.size()); k++) {
                String l = k == 1 && w.size() > 2 ? Px.fit(w.get(1) + " " + w.get(2), 124, 8) : w.get(k);
                Px.T(l, cx, ty + k * 8, GREY, 8, false, 0, false, mk * (act ? 1 : 0.8f));
            }
        }
    }

    // ---------------------------------------------------------------- the last one

    private void strongest(boolean on) {
        int last = PathClient.last();
        float k = Px.clamp((t - 0.85f) / 0.35f, 0, 1);
        if (k <= 0) {
            return;
        }
        int[] rm = last > 0 ? FIM : GRAY;
        float fx = x(FIM_X), fy = y(FIM_Y);
        String nm = last > 0 ? quest("cam_fim.titulo") : tr("caminho.fim_fechado");
        List<String> sub = last == 0 ? List.of(tr("caminho.fim_dica")) : last == 2 ? List.of(tr("caminho.completo")) : Px.wrap(quest("cam_fim"), 210, 8);
        int bw = Px.tw(nm, 9, true);
        for (String l : sub) {
            bw = Math.max(bw, Px.tw(l, 8));
        }
        bw += 8;
        excl = new float[] {fx - bw / 2f, fy + 14, bw, 14 + sub.size() * 8 + 4};
        for (int u = 0; u < 3; u++) {
            float[] top = star(u, PathClient.STEPS - 1);
            boolean dn = PathClient.step(u) >= PathClient.STEPS;
            lineGap(top[0], top[1], fx, fy, 4, 15, dn ? RM[u][4] : Px.rgb(110, 104, 130), (dn ? 0.6f : 0.3f) * k, dn ? 0 : 3);
        }
        excl = null;
        boolean hot = Px.over(fx - 13, fy - 13, 26, 26);
        if (last == 1) {
            float pu = 0.5f + 0.5f * (float) Math.sin(t * 2.2f);
            Px.glow(fx, fy, 38 + pu * 5, rm[4], 0.3f + 0.1f * pu);
            for (int i = 0; i < 8; i++) {
                double an = i * Math.PI / 4 + t * 0.25;
                float len = 20 + (i % 2 == 1 ? 4 : 9) + pu * 3;
                for (int r = 16; r < len; r++) {
                    Px.P(Math.round(fx + Math.cos(an) * r), Math.round(fy + Math.sin(an) * r), rm[5], 0.5f * (1 - (r - 16) / (len - 16)) * k);
                }
            }
        } else if (last == 2) {
            Px.glow(fx, fy, 28, rm[4], 0.25f);
        }
        medal(fx, fy, 11, rm, hot && last > 0, k * (last > 0 ? 1 : 0.75f));
        if (last > 0) {
            // the three strongest take turns: Hashirama, Freeza em Poder Total, Toji (a crossfade with a flash)
            float per = 2.6f, ph = t / per, f = ph - (float) Math.floor(ph);
            int i = (int) Math.floor(ph) % 3;
            float xf = Px.clamp((f - 0.86f) / 0.14f, 0, 1);
            face("textures/entity/" + STRONGEST[i] + ".png", fx, fy, 10, k * (1 - xf));
            if (xf > 0) {
                face("textures/entity/" + STRONGEST[(i + 1) % 3] + ".png", fx, fy, 10, k * xf);
            }
            float fl = Math.max(0, 1 - Math.abs(f - 0.93f) / 0.07f);
            if (fl > 0) {
                disc(fx, fy, 10, WHITE, fl * 0.55f * k);
            }
        } else {
            String[] lock = {" ### ", "#   #", "#   #", "#####", "##.##", "#####"};
            for (int j = 0; j < lock.length; j++) {
                for (int i = 0; i < 5; i++) {
                    if (lock[j].charAt(i) == '#') {
                        Px.P(Math.round(fx) - 2 + i, Math.round(fy) - 3 + j, 0xAAA6BE, k);
                    }
                }
            }
        }
        Px.T(nm, fx, fy + 17, last > 0 ? WHITE : 0x9692AA, 9, true, 0, true, k);
        for (int n = 0; n < sub.size(); n++) {
            Px.T(sub.get(n), fx, fy + 28 + n * 8, last > 0 ? rm[5] : 0x9692AA, 8, false, 0, false, k);
        }
    }

    // ---------------------------------------------------------------- Ocultar missão

    // A small seal with an eye and the words, at the top right, lit in the followed path's color.
    private void hideButton(boolean on) {
        if (!on) {
            return;
        }
        int ui = Math.max(0, PathClient.UNIS.indexOf(PathClient.active));
        int[] rm = RM[ui];
        boolean hidden = offScreen();
        String lb = tr(hidden ? "caminho.mostrar_missao" : "caminho.ocultar_missao");
        int w = Px.tw(lb, 8, true);
        float bx = Px.GW - 14 - w, by = 10, sx = bx - 11, sy = by + 4;
        boolean hot = Px.over(sx - 8, by - 4, w + 23, 17);
        if (hot) {
            Px.glow(sx + w / 2f + 6, sy, w / 2f + 25, rm[4], 0.35f);
        }
        tex("seal|" + rm[3] + "|" + hot, sx - 7, sy - 7, 1, () -> {
            Canvas c = new Canvas(15, 15);
            for (int j = -7; j <= 7; j++) {
                for (int i = -7; i <= 7; i++) {
                    double d = Math.hypot(i, j);
                    if (d <= 7) {
                        c.P(7 + i, 7 + j, d > 5.9 ? (hot ? rm[6] : rm[5]) : d > 5 ? rm[3] : Px.mix(rm[0], rm[1], 0.4f), 0.95f);
                    }
                }
            }
            return c;
        });
        String[] eye = hidden ? EYE_SHUT : EYE_OPEN;
        for (int j = 0; j < eye.length; j++) {
            for (int i = 0; i < 7; i++) {
                if (eye[j].charAt(i) == '#') {
                    Px.P(Math.round(sx) - 3 + i, Math.round(sy) - 2 + j, hot ? WHITE : rm[6], 1);
                }
            }
        }
        Px.T(lb, bx, by, hot ? WHITE : hidden ? 0x9692AA : SOFT, 8, true, -1, true, 1);
        if (hot) {
            showTip(List.of(tr(hidden ? "caminho.volta_canto" : "caminho.sai_canto"), tr("caminho.conta")), rm, Px.GW - 60, by + 46);
        }
        Px.hit(sx - 8, by - 4, w + 23, 17, () -> {
            if (offScreen()) {
                // Mostrar missão brings the corner back whichever way it went off: this button, or holding J
                if (PathClient.hidden) {
                    PacketDistributor.sendToServer(new ModPayloads.PathTrack(true));
                    PathClient.hidden = false;
                }
                if (FxConfig.questHudHidden()) {
                    FxConfig.set(FxConfig.QUEST_HUD_HIDDEN, false);
                }
            } else {
                PacketDistributor.sendToServer(new ModPayloads.PathTrack(false));
                PathClient.hidden = true;
            }
            click();
        });
    }

    // The path is off the corner of the screen: taken off here (Ocultar missão) or the whole corner hidden by holding
    // the missions key (QuestHud, FxConfig.QUEST_HUD_HIDDEN). Either way the Diário says so and Mostrar missão undoes it
    // (Stark 2026-12-02: "Following" in the Diário and nothing in the corner).
    static boolean offScreen() {
        return PathClient.hidden || FxConfig.questHudHidden();
    }

    // ---------------------------------------------------------------- stars, lines, medallions

    // A star: a white core and a cross in the path's color, never a dark outline.
    static void star(float x, float y, int[] rm, float a, boolean big) {
        int xi = Math.round(x), yi = Math.round(y);
        Px.P(xi, yi, WHITE, a);
        Px.P(xi - 1, yi, rm[6], a * 0.8f);
        Px.P(xi + 1, yi, rm[6], a * 0.8f);
        Px.P(xi, yi - 1, rm[6], a * 0.8f);
        Px.P(xi, yi + 1, rm[6], a * 0.8f);
        if (big) {
            Px.P(xi + 2, yi, rm[5], a * 0.45f);
            Px.P(xi - 2, yi, rm[5], a * 0.45f);
            Px.P(xi, yi + 2, rm[5], a * 0.45f);
            Px.P(xi, yi - 2, rm[5], a * 0.45f);
        }
    }

    // Dots turning around a point.
    private void aura(float cx, float cy, float rr, int[] rm, int n, float speed) {
        for (int k = 0; k < n; k++) {
            double ang = t * speed + k * (6.28 / n);
            Px.P(cx + Math.round(Math.cos(ang) * rr), cy + Math.round(Math.sin(ang) * rr), rm[6], 0.5f + 0.5f * (float) Math.sin(t * 3 + k));
        }
    }

    // A round medallion: dark glass inside, a light ring, a dotted outer ring and four points (painted once).
    private void medal(float cx, float cy, int r, int[] rm, boolean hot, float a) {
        if (hot) {
            Px.glow(cx, cy, r * 2.5f, rm[4], 0.4f);
            aura(cx, cy, r + 6, rm, 12, 1.2f);
        }
        int o = r + 4, size = r * 2 + 9;
        tex("medal|" + r + "|" + rm[3], cx - r - 4, cy - r - 4, a, () -> {
            Canvas c = new Canvas(size, size);
            for (int j = -o; j <= o; j++) {
                for (int i = -o; i <= o; i++) {
                    double d = Math.hypot(i, j);
                    if (d <= r - 1) {
                        c.P(o + i, o + j, Px.mix(rm[0], rm[1], 0.5f), 0.88f);
                    } else if (d <= r + 0.4) {
                        c.P(o + i, o + j, rm[5]);
                    } else if (Math.abs(d - (r + 3)) < 0.5 && Math.floorMod(Math.round(Math.atan2(j, i) * 8), 2) == 0) {
                        c.P(o + i, o + j, rm[3], 0.8f);
                    }
                }
            }
            c.P(o, 0, rm[6]);
            c.P(o, 2 * o, rm[6]);
            c.P(0, o, rm[6]);
            c.P(2 * o, o, rm[6]);
            return c;
        });
    }

    // A filled pixel circle.
    private static void disc(float cx, float cy, int r, int rgb, float a) {
        int x = Math.round(cx), y = Math.round(cy);
        for (int j = -r; j < r; j++) {
            float dy = j + 0.5f;
            int hw = Math.round((float) Math.sqrt(Math.max(0, r * r - dy * dy)));
            Px.R(x - hw, y + j, hw * 2, 1, rgb, a);
        }
    }

    // A line with a gap at each end; dot > 0 draws every dot-th pixel.
    private void lineGap(float x0, float y0, float x1, float y1, float g0, float g1, int rgb, float a, int dot) {
        float d = (float) Math.hypot(x1 - x0, y1 - y0);
        if (d <= g0 + g1 || a <= 0.01f) {
            return;
        }
        float ux = (x1 - x0) / d, uy = (y1 - y0) / d;
        line(x0 + ux * g0, y0 + uy * g0, x1 - ux * g1, y1 - uy * g1, rgb, a, dot);
    }

    private void line(float fx0, float fy0, float fx1, float fy1, int rgb, float a, int dot) {
        int x0 = Math.round(fx0), y0 = Math.round(fy0), x1 = Math.round(fx1), y1 = Math.round(fy1);
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, e = dx + dy;
        for (int k = 0; k < 800; k++) {
            boolean skip = excl != null && x0 >= excl[0] && y0 >= excl[1] && x0 < excl[0] + excl[2] && y0 < excl[1] + excl[3];
            if ((dot <= 0 || k % dot == 0) && !skip) {
                Px.P(x0, y0, rgb, a);
            }
            if (x0 == x1 && y0 == y1) {
                break;
            }
            int e2 = 2 * e;
            if (e2 >= dy) {
                e += dy;
                x0 += sx;
            }
            if (e2 <= dx) {
                e += dx;
                y0 += sy;
            }
        }
    }

    // ---------------------------------------------------------------- textures

    private static final Map<String, ResourceLocation> TEX = new HashMap<>();
    private static final Map<String, int[]> TEX_SIZE = new HashMap<>();
    private static final Set<String> MISSING = new HashSet<>();
    private static int texNext;

    // Draws the picture painted by make at (x, y) with alpha a, painting it the first time; false when there is none.
    static boolean tex(String key, float x, float y, float a, Supplier<Canvas> make) {
        return tex(key, x, y, a, -1, -1, make);
    }

    // Same, stretched to dw x dh grid pixels (-1 = the picture's own size): a picture painted at the real screen
    // resolution drawn over the whole grid.
    static boolean tex(String key, float x, float y, float a, int dw, int dh, Supplier<Canvas> make) {
        if (MISSING.contains(key)) {
            return false;
        }
        ResourceLocation rl = TEX.get(key);
        if (rl == null) {
            Canvas c = make.get();
            if (c == null) {
                MISSING.add(key);
                return false;
            }
            rl = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "dyn/caminho_" + texNext++);
            Minecraft.getInstance().getTextureManager().register(rl, new DynamicTexture(c.image()));
            TEX.put(key, rl);
            TEX_SIZE.put(key, new int[] {c.w, c.h});
        }
        if (a <= 0.01f) {
            return true;
        }
        int[] s = TEX_SIZE.get(key);
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1, 1, 1, Math.min(1, a));
        if (dw < 0) {
            Px.g.blit(rl, Math.round(x), Math.round(y), 0, 0, s[0], s[1], s[0], s[1]);
        } else {
            Px.g.blit(rl, Math.round(x), Math.round(y), dw, dh, 0, 0, s[0], s[1], s[0], s[1]);
        }
        RenderSystem.setShaderColor(1, 1, 1, 1);
        return true;
    }

    // Frees a picture made by tex (the sky is big, and a new one is painted when the window changes size).
    private static void drop(String key) {
        ResourceLocation rl = TEX.remove(key);
        TEX_SIZE.remove(key);
        if (rl != null) {
            Minecraft.getInstance().getTextureManager().release(rl);
        }
    }

    // A skin's face (8 x 8 front + the hat layer) cut round, r = radius.
    private static void face(String path, float cx, float cy, int r, float a) {
        ResourceLocation src = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, path);
        int d = r * 2;
        tex("face|" + path + "|" + d, Math.round(cx) - r, Math.round(cy) - r, a, () -> round(src, d));
    }

    private static Canvas round(ResourceLocation src, int d) {
        var res = Minecraft.getInstance().getResourceManager().getResource(src);
        if (res.isEmpty()) {
            return null;
        }
        try (InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
            int iw = img.getWidth(), ih = img.getHeight();
            float k = iw / 64f;
            Canvas c = new Canvas(d, d);
            float r = d / 2f;
            for (int j = 0; j < d; j++) {
                for (int i = 0; i < d; i++) {
                    float dx = i + 0.5f - r, dy = j + 0.5f - r;
                    if (dx * dx + dy * dy > r * r) {
                        continue;
                    }
                    int sx = (int) ((8 + i * 8f / d) * k), sy = (int) ((8 + j * 8f / d) * k);
                    put(c, i, j, img.getPixelRGBA(Math.min(iw - 1, sx), Math.min(ih - 1, sy)));
                    put(c, i, j, img.getPixelRGBA(Math.min(iw - 1, sx + Math.round(32 * k)), Math.min(ih - 1, sy)));
                }
            }
            return c;
        } catch (Exception e) {
            return null;
        }
    }

    // NativeImage pixels are ABGR
    private static void put(Canvas c, int i, int j, int abgr) {
        float a = (abgr >>> 24) / 255f;
        if (a <= 0) {
            return;
        }
        c.P(i, j, (abgr & 0xFF) << 16 | (abgr >> 8 & 0xFF) << 8 | (abgr >> 16 & 0xFF), a);
    }
}
