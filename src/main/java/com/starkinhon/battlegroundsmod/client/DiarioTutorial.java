// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.util.List;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.ui.Px;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

// The Diário's first-time tutorial (Stark 2026-12-02, idea from how DragonMineZ teaches, nothing copied; preview
// forja/tutoriais-dmz/v2 approved). The first time the Caminho tab opens in the progression, the night goes darker and
// an oval of light walks over five things, one at a time: the tabs, the masters, the current star, Ocultar missão and
// Os mais fortes. A ring of small stars turns around the light; the text floats in the sky with no box and a dotted
// line to the ring. Próximo (Enter / Space) goes on, Pular (Esc) ends it. Shown once per PC (FxConfig.markSeen).
final class DiarioTutorial {
    static final String ID = "diario";
    private static final String K = "screen.soulsbattlegrounds.tutorial.diario.";
    private static final int STEPS = 5;
    // the light starts after the Caminho has dealt itself in
    private static final float DELAY = 1.2f;
    private static final int[] RM = SoulPlate.ramp(44, 0.75f);
    private static final int WHITE = 0xFFFFFF;
    // the veil edge: smooth((q - 1) / .45) in 6 steps; BOUND[m] is the q where step m turns into step m + 1
    private static final float[] BOUND = new float[6];

    static {
        for (int m = 0; m < 6; m++) {
            float want = (m + 0.5f) / 6f, lo = 0, hi = 1;
            for (int it = 0; it < 30; it++) {
                float mid = (lo + hi) / 2;
                if (mid * mid * (3 - 2 * mid) < want) {
                    lo = mid;
                } else {
                    hi = mid;
                }
            }
            BOUND[m] = 1 + 0.45f * (lo + hi) / 2;
        }
    }

    private int i;
    private float t, k = 1, wait, out = -1;
    private float[] from, cur;
    private boolean started;
    private float[] next, skip;

    // Shows only in the progression (the Caminho is on only in the Souls world), with the hints on, once per PC.
    static DiarioTutorial maybe() {
        return PathClient.on() && FxConfig.hints() && !FxConfig.seen(ID) ? new DiarioTutorial() : null;
    }

    // Still taking the mouse and the keys (true from the first frame, so nothing under it reacts while it waits).
    boolean active() {
        return out < 0.3f;
    }

    void draw(PathTab path, float dt) {
        if (!started) {
            wait += dt;
            if (wait < DELAY) {
                return;
            }
            started = true;
            blip(false);
        }
        t += dt;
        float[] tgt = path.spot(i);
        if (cur == null) {
            cur = tgt.clone();
            from = tgt.clone();
        }
        k = Math.min(1, k + dt / 0.38f);
        float e = eio(k);
        for (int j = 0; j < 4; j++) {
            cur[j] = from[j] + (tgt[j] - from[j]) * e;
        }
        float a = smooth(t / 0.3f);
        if (out >= 0) {
            out += dt;
            a = 1 - smooth(out / 0.3f);
            if (a <= 0) {
                return;
            }
        }
        float cx = cur[0], cy = cur[1], rx = cur[2], ry = cur[3];
        veil(cx, cy, rx, ry, a);

        // the ring of small stars turning around the light, and four stars on the points
        float arr = e >= 1 ? 1 : 0.4f, tm = Px.time;
        int n = Math.max(14, Math.round((rx + ry) / 3));
        for (int j = 0; j < n; j++) {
            double an = tm * 0.35 + j * 6.283 / n;
            float tw = 0.35f + 0.45f * (0.5f + 0.5f * (float) Math.sin(tm * 3 + j * 1.7f));
            Px.P(Math.round(cx + Math.cos(an) * (rx + 3)), Math.round(cy + Math.sin(an) * (ry + 3)), RM[6], tw * a * arr);
        }
        float pulse = a * arr * (0.7f + 0.3f * (float) Math.sin(tm * 2.4f));
        PathTab.star(cx, cy - ry - 3, RM, pulse, true);
        PathTab.star(cx, cy + ry + 3, RM, pulse, true);
        PathTab.star(cx - rx - 3, cy, RM, pulse, true);
        PathTab.star(cx + rx + 3, cy, RM, pulse, true);

        // the text, loose in the sky: under the light if it fits, else over it; beside it when the target is small
        String title = I18n.get(K + (i + 1) + ".t"), body = I18n.get(K + (i + 1) + ".s");
        float bw = 168;
        List<String> lines = Px.wrap(body, bw, 7);
        float bh = 12 + lines.size() * 9 + 22;
        float bx, by, lx, ly, ex, ey;
        float ta = smooth((k - 0.55f) / 0.45f) * a;
        int gw = Px.GW, gh = Px.GH;
        if (rx < 30) {
            boolean right = cx + rx + 30 + bw < gw - 10;
            bx = right ? cx + rx + 30 : cx - rx - 30 - bw;
            by = Px.clamp(cy - bh / 2, 6, gh - bh - 6);
            lx = right ? bx - 6 : bx + bw + 6;
            ly = by + 6;
            ex = right ? cx + rx + 5 : cx - rx - 5;
            ey = cy;
        } else {
            by = cy + ry + 16;
            boolean below = true;
            if (by + bh > gh - 6) {
                by = cy - ry - 16 - bh;
                below = false;
            }
            by = Px.clamp(by, 6, gh - bh - 6);
            bx = Px.clamp(cx - bw / 2, 10, gw - bw - 10);
            lx = Px.clamp(cx, bx + 12, bx + bw - 12);
            ly = below ? by - 4 : by + bh + 2;
            ex = cx;
            ey = below ? cy + ry + 5 : cy - ry - 5;
        }
        bx = Math.round(bx);
        by = Math.round(by);
        // the dotted line from the text to the ring
        if (Math.hypot(lx - ex, ly - ey) > 6) {
            line(lx, ly, ex, ey, RM[5], 0.55f * ta, 3);
            PathTab.star(lx, ly, RM, ta, false);
        }
        // the count: five stars, this one lit
        for (int j = 0; j < STEPS; j++) {
            float sx = bx + bw - 6 - (STEPS - 1 - j) * 7, sy = by + 4;
            if (j == i) {
                PathTab.star(sx, sy, RM, ta, true);
            } else {
                Px.P(sx, sy, j < i ? RM[5] : Px.rgb(110, 104, 130), ta * 0.9f);
            }
        }
        // Próximo: a round seal like Ocultar missão's, with an arrow
        boolean last = i == STEPS - 1;
        String lb = I18n.get(last ? "screen.soulsbattlegrounds.tutorial.entendi" : "screen.soulsbattlegrounds.tutorial.proximo");
        int lw = Px.tw(lb, 8, true);
        float scx = bx + bw - lw - 14, scy = by + bh - 8;
        boolean hot = out < 0 && Px.over(scx - 8, scy - 8, lw + 24, 17);
        if (hot) {
            Px.glow(scx + lw / 2f + 6, scy, lw / 2f + 25, RM[4], 0.35f * ta);
        }
        for (int jy = -7; jy <= 7; jy++) {
            for (int ix = -7; ix <= 7; ix++) {
                double d = Math.hypot(ix, jy);
                if (d <= 7) {
                    Px.P(scx + ix, scy + jy, d > 5.9 ? (hot ? RM[6] : RM[5]) : d > 5 ? RM[3] : Px.mix(RM[0], RM[1], 0.4f), 0.95f * ta);
                }
            }
        }
        int ac = hot ? WHITE : RM[6];
        for (int ix = 0; ix < 4; ix++) {
            Px.P(scx - 2 + ix, scy, ac, ta);
        }
        Px.P(scx + 1, scy - 1, ac, ta);
        Px.P(scx + 1, scy + 1, ac, ta);
        Px.P(scx, scy - 2, ac, ta);
        Px.P(scx, scy + 2, ac, ta);

        Px.T(title, bx, by, WHITE, 10, true, -1, true, ta);
        for (int j = 0; j < lines.size(); j++) {
            Px.T(lines.get(j), bx, by + 14 + j * 9, 0xD6D2E2, 7, false, -1, true, ta);
        }
        Px.T(lb, scx + 11, scy - 4, hot ? WHITE : 0xECE6D6, 8, true, -1, true, ta);
        next = new float[] {scx - 8, scy - 8, lw + 24, 17};
        skip = null;
        if (!last) {
            String sk = I18n.get("screen.soulsbattlegrounds.tutorial.pular");
            int pw = Px.tw(sk, 7);
            float py = scy - 3;
            boolean ph = out < 0 && Px.over(bx - 3, py - 4, pw + 6, 14);
            Px.T(sk, bx, py, ph ? WHITE : 0x8C88A0, 7, false, -1, true, ta);
            skip = new float[] {bx - 3, py - 4, pw + 6, 14};
        }
    }

    // The veil: dark in pixel steps, an oval hole with a soft edge. Drawn as runs per row (no texture, no per-pixel fill).
    private static void veil(float cx, float cy, float rx, float ry, float a) {
        int c = Px.rgb(3, 3, 10);
        float full = 0.88f * a;
        int gw = Px.GW, gh = Px.GH;
        float edge = BOUND[5];
        int y0 = Math.max(0, (int) Math.floor(cy - ry * edge)), y1 = Math.min(gh, (int) Math.ceil(cy + ry * edge));
        if (y0 > 0) {
            Px.R(0, 0, gw, y0, c, full);
        }
        if (y1 < gh) {
            Px.R(0, y1, gw, gh - y1, c, full);
        }
        int[] left = new int[7], right = new int[7];
        for (int y = y0; y < y1; y++) {
            float dy = Math.abs((y + 0.5f - cy) / ry);
            // left[m] / right[m]: where q drops under BOUND[m] (m = 0..5); left[6] = 0, right[6] = gw
            for (int m = 0; m < 6; m++) {
                float b = BOUND[m];
                float h = b > dy ? rx * (float) Math.sqrt(b * b - dy * dy) : 0;
                left[m] = Math.round(cx - h);
                right[m] = Math.round(cx + h);
            }
            // level n (1..6) is between BOUND[n-1] and BOUND[n]
            for (int n = 1; n <= 6; n++) {
                int lo = n == 6 ? 0 : left[n], hi = left[n - 1];
                int lo2 = right[n - 1], hi2 = n == 6 ? gw : right[n];
                float al = full * n / 6f;
                if (hi > lo) {
                    Px.R(lo, y, hi - lo, 1, c, al);
                }
                if (hi2 > lo2) {
                    Px.R(lo2, y, hi2 - lo2, 1, c, al);
                }
            }
        }
    }

    // A click while it shows: Próximo, Pular, or nothing (it eats the click so nothing under it reacts).
    boolean click(float gx, float gy) {
        if (!active()) {
            return false;
        }
        if (started && out < 0) {
            if (in(next, gx, gy)) {
                next();
            } else if (in(skip, gx, gy)) {
                end(true);
            }
        }
        return true;
    }

    // Enter / Space go on, Esc ends it; every other key is eaten too (the Diário key would close the screen under it).
    boolean key(int keyCode) {
        if (!active()) {
            return false;
        }
        if (started && out < 0) {
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER || keyCode == GLFW.GLFW_KEY_SPACE) {
                next();
            } else if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                end(true);
            }
        }
        return true;
    }

    // Closing the Diário before it ends: it already counts as seen.
    void closed() {
        if (started) {
            FxConfig.markSeen(ID);
        }
    }

    private void next() {
        if (i >= STEPS - 1) {
            end(false);
            return;
        }
        blip(false);
        from = cur.clone();
        i++;
        k = 0;
    }

    private void end(boolean skipped) {
        blip(skipped);
        out = 0;
        FxConfig.markSeen(ID);
    }

    private static boolean in(float[] r, float x, float y) {
        return r != null && x >= r[0] && y >= r[1] && x < r[0] + r[2] && y < r[1] + r[3];
    }

    private static void blip(boolean low) {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL.value(), low ? 0.75f : 1.5f, 0.35f));
    }

    private static float smooth(float x) {
        x = Px.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static float eio(float x) {
        x = Px.clamp(x, 0, 1);
        return x < 0.5f ? 4 * x * x * x : 1 - (float) Math.pow(-2 * x + 2, 3) / 2;
    }

    // A dotted line (every dot-th pixel).
    static void line(float fx0, float fy0, float fx1, float fy1, int rgb, float a, int dot) {
        int x0 = Math.round(fx0), y0 = Math.round(fy0), x1 = Math.round(fx1), y1 = Math.round(fy1);
        int dx = Math.abs(x1 - x0), dy = -Math.abs(y1 - y0), sx = x0 < x1 ? 1 : -1, sy = y0 < y1 ? 1 : -1, e = dx + dy;
        for (int n = 0; n < 800; n++) {
            if (dot <= 0 || n % dot == 0) {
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
}
