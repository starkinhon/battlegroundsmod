// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The bosses of the challenge menu and of the Modo X1, each in the pose Stark approved on 2026-12-28 (preview poses.js, same
// numbers): the key pose first, hands and feet on their mark, then the movement. Measures in pixels of the figure: foot 0,
// hip 12, shoulder 22, top 32. x- = its right (left of the screen), z+ = forward.
// The figure is Boneco's flat projection with arms that reach a point (and bend at the elbow for some), the 3D blades of the
// mod, and what stands behind and in front of each one. One instance per screen; fecha() with it.
public final class Poses {
    private static final float RAD = Mth.DEG_TO_RAD;
    // The parts of a pose. m = where the hand gets to, o = where the arm leaves from when not the shoulder (l = how much).
    private static final int RAIZ = 0, SOBE = 1, T = 2, C = 3, BD = 4, BE = 5, PD = 6, PE = 7, OD = 8, OE = 9, CD = 10, CE = 11, LOD = 12, LOE = 13, GY = 14, AV = 15;
    private static final String[] NOMES = {"raiz", "sobe", "t", "c", "bd", "be", "pd", "pe", "od", "oe", "cd", "ce", "lod", "loe", "gy", "av"};

    // A pose: one array for each of the parts above. Never changed after made.
    public record P(float[][] v) {
        // Turned this far by itself (degrees), on top of the figure's own yaw.
        public float giro() {
            return v[GY][0];
        }

        public P comGiro(float g) {
            float[][] n = v.clone();
            n[GY] = new float[] {g};
            return new P(n);
        }

        // With the trunk and the head turned like this (degrees).
        public P com(float[] tronco, float[] cabeca) {
            float[][] n = v.clone();
            n[T] = tronco;
            n[C] = cabeca;
            return new P(n);
        }

        // A breath: the trunk and the hands move a little.
        public P respira(float w) {
            float[][] n = v.clone();
            n[T] = mais(v[T], new float[] {w * 1.3f, 0, 0}, 1);
            n[BD] = mais(v[BD], new float[] {0, w * .4f, 0}, 1);
            n[BE] = mais(v[BE], new float[] {0, -w * .3f, 0}, 1);
            return new P(n);
        }
    }

    private static final P ZERO = new P(new float[][] {{0, 0, 0}, {0, 0, 0}, {0, 0, 0}, {0, 0, 0}, {-6.4f, 12, 1.4f}, {6.4f, 12, 1.4f}, {-2.2f, 0, .6f}, {2.2f, 0, -.6f},
            {0, 0, 0}, {0, 0, 0}, {-.6f, -.8f, -.3f}, {.6f, -.8f, -.3f}, {0}, {0}, {0}, {0}});

    // "t 5 -6 0, c 8 3 0": what is not named stays as in ZERO.
    public static P pose(String s) {
        float[][] v = ZERO.v.clone();
        for (String q : s.split(",")) {
            String[] w = q.trim().split(" +");
            float[] n = new float[w.length - 1];
            for (int i = 0; i < n.length; i++) {
                n[i] = Float.parseFloat(w[i + 1]);
            }
            int k = Arrays.asList(NOMES).indexOf(w[0]);
            v[k] = n;
            if (k == OD || k == OE) {
                v[k + LOD - OD] = new float[] {1};
            }
        }
        return new P(v);
    }

    private static final Map<String, P> CORPO = Map.ofEntries(
            // asleep on his side, in the air
            Map.entry("bills", pose("raiz 0 0 72, sobe 7 3 0, t 0 0 2, c 2 0 2, gy -26, bd -7 28.6 1.2, cd -.5 .2 1, be .6 14.6 4.8, ce 1 -.2 .5, pd -2.2 .2 .8, pe 1.6 1.4 5.4")),
            Map.entry("madara", pose("t 5 -6 0, c 8 3 0, av 1.8, bd 1.8 17 5.4, cd -1 -.7 .2, be -1.8 18.6 6.6, ce 1 -.7 .2, pd -4.2 .3 1.6, pe 4.2 .3 -1.2")),
            Map.entry("pain", pose("sobe 0 6 0, t 4 0 0, c -5 0 0, bd -15 23.6 2, be 15 23.6 2, pd -1.7 .2 -2, pe 2 0 1")),
            // the sign of the Unlimited Void
            Map.entry("gojo", pose("t 2 -6 0, c 2 5 3, bd -4.6 24.2 6.4, cd -.35 -1 .1, be 7.6 12.2 1.2, ce .5 0 -1, pd -2.4 0 1.4, pe 2.8 0 -1.2")),
            // the sign of the Malevolent Shrine
            Map.entry("sukuna", pose("t -3 0 0, c -3 0 0, av .6, bd -1.5 19.2 6.4, cd -1 -.45 .1, be 1.5 19.2 6.4, ce 1 -.45 .1, pd -4 .3 1, pe 4 .3 -1")),
            Map.entry("aizen", pose("t 4 8 3, c 8 -6 5, bd -4.2 31.2 4.2, be 6.4 12.6 2.6, pd -2.6 0 1.6, pe 3.8 0 -1.4, gy -46")),
            Map.entry("kokushibo", pose("sobe 0 -1.6 0, t -16 26 0, c 12 -22 0, bd 1.4 15 9.4, be 7.4 12.8 1.4, pd -5.6 1.6 5, pe 6.4 1.6 -4.6, gy -52")),
            // laughing, a hand grabbing the face
            Map.entry("shigaraki", pose("sobe 0 -.4 0, t 13 -6 8, c 8 4 8, bd -4.2 28.4 5, cd -1 -.7 .5, be 12.4 17.4 5, ce .5 -1 -.3, pd -4.8 .5 3, pe 4.8 .5 -1.6, gy -8")),
            Map.entry("joy_boy", pose("sobe 0 -2.6 0, t -34 0 0, c 42 0 0, bd -3.4 3.4 10.6, be 9.4 11 6.6, pd -9.4 2.6 1, pe 9.4 2.6 -1, gy -46")),
            Map.entry("barbanegra", pose("sobe 0 -.8 0, t 13 0 0, c 10 0 0, bd -14.4 25.4 3, be 14.4 22.4 4, pd -6 .8 1.6, pe 6 .8 1")),
            Map.entry("makima", pose("t 0 -14 0, c -3 12 5, bd -4.2 22.6 11, be 1.6 14.4 -4.2, pd -1.9 0 .8, pe 2.1 0 -.6, gy -40")),
            Map.entry("saitama", pose("t -3 14 0, c 2 -12 -4, bd -7.4 21 10.6, be 7.6 12.4 2, pd -2.2 0 0, pe 2.6 0 1.2")),
            Map.entry("gilgamesh", pose("t 5 0 0, c 9 0 0, bd 4.6 18.2 5, od -5.6 19.4 3.4, be -4.4 17 5.6, oe 5.8 17.4 3.6, pd -3.4 0 2, pe 3.4 0 -1")),
            // hands in the pockets (JwBolso's measures)
            Map.entry("jinwoo", pose("t 2 -4 0, c -5 3 0, bd -3.9 13.7 1.5, cd -.72 0 -.7, be 3.9 13.7 1.5, ce .72 0 -.7, pd -2.9 0 1, pe 2.9 0 -.4")));
    // the length of each half of the arm for who bends the elbow
    private static final Map<String, Float> COTOVELO = Map.of("bills", 5f, "madara", 5f, "gojo", 5f, "sukuna", 5f, "shigaraki", 5f, "jinwoo", 5.8f);
    private static final Map<String, Integer> DURA = Map.of("bills", 900, "sukuna", 300, "gojo", 340, "aizen", 520, "jinwoo", 420, "shigaraki", 260, "makima", 170,
            "gilgamesh", 340, "saitama", 260);
    private static final Set<String> LUTAM = Set.of("kokushibo", "joy_boy", "saitama", "shigaraki", "barbanegra");

    // Out of the pose and facing whoever is there.
    public static final P GUARDA = pose("sobe 0 -.5 0, t -6 -18 0, c 4 16 0, bd -3.4 21.4 8.6, be 4.6 20 9.4, pd -4.2 .5 -2.4, pe 4 .5 3");
    public static final P CALMO = pose("t 2 -8 0, c 3 8 0, bd -9.4 14.2 4, be 8.6 13.4 1, pd -3.2 0 1.6, pe 3.2 0 -1.6");
    public static final P SOBEM = pose("t -24 0 0, c 20 0 0, bd -9 14.5 9, be 9 14.5 9");

    // ---------------------------------------------------------------- arithmetic

    private static float lim(float v) {
        return Mth.clamp(v, 0, 1);
    }

    private static float vai(float t) {
        t = lim(t);
        return t * t * (3 - 2 * t);
    }

    private static float passa(float t, float k) {
        t = lim(t) - 1;
        return 1 + (k + 1) * t * t * t + k * t * t;
    }

    private static float sen(double v) {
        return (float) Math.sin(v);
    }

    private static float[] v(float x, float y, float z) {
        return new float[] {x, y, z};
    }

    private static float[] mais(float[] a, float[] b, float k) {
        return new float[] {a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k};
    }

    private static float len(float[] a) {
        float l = (float) Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        return l == 0 ? 1e-6f : l;
    }

    private static float[] uni(float[] a) {
        float l = len(a);
        return v(a[0] / l, a[1] / l, a[2] / l);
    }

    private static float[] vz(float[] a, float[] b) {
        return v(a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]);
    }

    private static float[] mix3(float[] a, float[] b, float t) {
        float[] o = new float[a.length];
        for (int i = 0; i < o.length; i++) {
            o[i] = a[i] + (b[i] - a[i]) * t;
        }
        return o;
    }

    private static float[] rx(float[] q, float a) {
        float c = (float) Math.cos(a), s = sen(a);
        return v(q[0], q[1] * c + q[2] * s, -q[1] * s + q[2] * c);
    }

    private static float[] ry(float[] q, float a) {
        float c = (float) Math.cos(a), s = sen(a);
        return v(q[0] * c + q[2] * s, q[1], -q[0] * s + q[2] * c);
    }

    private static float[] rz(float[] q, float a) {
        float c = (float) Math.cos(a), s = sen(a);
        return v(q[0] * c - q[1] * s, q[0] * s + q[1] * c, q[2]);
    }

    private static float[] gira(float[] q, float[] r) {
        return rz(ry(rx(q, r[0] * RAD), r[1] * RAD), r[2] * RAD);
    }

    public static P mistura(P a, P b, float t) {
        if (t <= 0) {
            return a;
        }
        float[][] o = new float[a.v.length][];
        for (int i = 0; i < o.length; i++) {
            o[i] = mix3(a.v[i], b.v[i], t);
        }
        return new P(o);
    }

    private static float batida(float t, float p) {
        float q = t % p / p;
        return q < .12f ? q / .12f : q < .3f ? 1 - (q - .12f) / .18f : 0;
    }

    // ---------------------------------------------------------------- the pose of each one

    // Has a pose of their own (the divine souls); the others stand as in the Livro das Almas.
    public static boolean tem(String id) {
        return CORPO.containsKey(id);
    }

    public static P corpo(String id) {
        return CORPO.get(id);
    }

    // t = the screen's clock in ms, bt = ms since they arrived, luta 0..1 = into the guard. Neutral before arriving; hits the
    // pose, goes past it and settles; then a breath that is only theirs.
    public static P poseDe(String id, float t, float bt, float luta) {
        P k = CORPO.get(id);
        float e = bt < 0 ? 0 : bt / DURA.getOrDefault(id, 240);
        P p = e <= 0 ? ZERO : e < 1 ? mistura(ZERO, k, id.equals("jinwoo") || id.equals("bills") ? vai(e) : passa(e, 2.4f)) : k;
        float[][] o = p.v.clone();
        float s = lim(e - 1), w = sen(t / 900), w2 = sen(t / 900 + 1);
        switch (id) {
            case "bills" -> {
                float r = sen(t / 1300);
                on(o, SOBE, s, 0, r * 1.5f, 0);
                on(o, T, s, r * 1.6f, 0, 0);
                on(o, BE, s, 0, 0, r * .7f);
                on(o, PE, s, 0, 0, r * .8f);
            }
            case "madara" -> {
                on(o, T, s, w * .8f, 0, 0);
                on(o, BD, s, 0, w * .3f, 0);
                on(o, BE, s, 0, w * .3f, 0);
            }
            case "pain" -> {
                on(o, SOBE, s, 0, w * 1.3f, 0);
                on(o, BD, s, 0, w2 * .6f, 0);
                on(o, BE, s, 0, w2 * .6f, 0);
                on(o, PD, s, 0, 0, w * .8f);
            }
            case "gojo" -> {
                on(o, BD, s, 0, w * .4f, 0);
                on(o, C, s, w2 * .8f, 0, 0);
                on(o, BE, s, 0, w2 * .25f, 0);
            }
            case "sukuna" -> {
                on(o, T, s, w * .7f, 0, 0);
                on(o, BD, s, 0, w * .35f, 0);
                on(o, BE, s, 0, w * .35f, 0);
            }
            case "aizen" -> {
                // a hand through the hair
                float q = vai(batida(t, 5200));
                on(o, BD, s, 0, q * .8f, -q * 2.6f);
                on(o, C, s, q * 4, 0, 0);
            }
            case "kokushibo" -> {
                on(o, T, s, w * 1.4f, 0, 0);
                on(o, SOBE, s, 0, w * .25f, 0);
                on(o, PD, s, 0, -w * .25f, 0);
                on(o, PE, s, 0, -w * .25f, 0);
            }
            case "shigaraki" -> {
                // shakes with laughter, in waves
                float f = .35f + .65f * Math.max(0, sen(t / 700)), h = sen(t / 42) * f;
                on(o, SOBE, s, 0, h * .35f, 0);
                on(o, T, s, h * 2.2f + w * 1.5f, 0, 0);
                on(o, C, s, h * 3.4f, 0, w * 2);
                on(o, BE, s, 0, h * .7f, 0);
            }
            case "joy_boy" -> {
                // the drum
                float b = batida(t, 620);
                on(o, SOBE, s, 0, -b * .9f, 0);
                on(o, PD, s, 0, b * .9f, 0);
                on(o, PE, s, 0, b * .9f, 0);
                on(o, BD, s, 0, b * .9f, 0);
                on(o, C, s, b * 4, 0, 0);
                on(o, T, s, -b * 2, 0, 0);
            }
            case "barbanegra" -> {
                float r = t % 3200 < 1300 ? sen(t / 55) : 0;
                on(o, T, s, r * 1.6f, 0, 0);
                on(o, C, s, r * 2.6f, 0, 0);
                on(o, BD, s, 0, w, 0);
                on(o, BE, s, 0, -w, 0);
            }
            case "makima" -> {
                // "bang": the arm kicks back
                float q = bt - 170, b = q > 0 && q < 420 ? (1 - q / 420) * (1 - q / 420) : 0;
                o[BD] = mais(o[BD], v(0, b * 5, -b * 2), 1);
                on(o, C, s, 0, 0, w * .6f);
            }
            case "saitama" -> {
                float q = batida(t + 2600, 3200);
                on(o, T, s, 0, q * 13, 0);
                on(o, BD, s, q * 1.4f, 0, q * 1.6f);
            }
            case "gilgamesh" -> {
                on(o, T, s, w * .9f, 0, 0);
                on(o, C, s, w2 * .8f, 0, 0);
            }
            case "jinwoo" -> {
                on(o, T, s, w * .6f, 0, 0);
                on(o, C, s, w2 * .7f, 0, 0);
            }
            default -> {
            }
        }
        p = new P(o);
        return luta > 0 ? mistura(p, LUTAM.contains(id) ? GUARDA : CALMO, vai(luta * 1.2f)) : p;
    }

    private static void on(float[][] o, int k, float s, float x, float y, float z) {
        o[k] = mais(o[k], v(x, y, z), s);
    }

    // ---------------------------------------------------------------- what each one holds

    // Where a thing is measured from.
    private enum Base {
        CORPO, CABECA
    }

    // A plain box from a to b, l x p thick.
    private record Caixa(float[] a, float[] b, float l, float p, int cor, float z) {
    }

    // A mesh of the mod: em = where the point of it called "pega" stays, ponta = where the blade points, fio = the edge's side.
    private record Malha(String m, float[] em, float[] ponta, float[] fio, float pega, float k, float z) {
    }

    // On the face: closed eyelid, lit eye. x, y, width, height, color, lit.
    private record Risco(float x, float y, float l, float h, int cor, boolean luz) {
    }

    private static final Map<String, List<Risco>> ROSTO = Map.of(
            "bills", List.of(new Risco(-2, 28, 2.3f, 2.3f, 0x9B73B0, false), new Risco(2, 28, 2.3f, 2.3f, 0x9B73B0, false), new Risco(-2.1f, 27.2f, 2.7f, .8f, 0x2C1838, false),
                    new Risco(2.1f, 27.2f, 2.7f, .8f, 0x2C1838, false), new Risco(-3.4f, 27.8f, .7f, .9f, 0x2C1838, false), new Risco(3.4f, 27.8f, .7f, .9f, 0x2C1838, false),
                    new Risco(0, 25.2f, 1.5f, .6f, 0x543264, false)),
            "jinwoo", List.of(new Risco(-2, 25.5f, 2, .9f, 0x78C8FF, true), new Risco(2, 25.5f, 2, .9f, 0x78C8FF, true), new Risco(-1.6f, 25.5f, .9f, .9f, 0xEBFAFF, true),
                    new Risco(1.6f, 25.5f, .9f, .9f, 0xEBFAFF, true)));

    private static void coisas(String id, P p, float s, List<Caixa> cx, List<Malha> ms) {
        if (s <= .02f) {
            return;
        }
        boolean gesto = s > .55f;
        float[] d = p.v[BD], e = p.v[BE];
        switch (id) {
            case "bills" -> {
                cx.add(new Caixa(v(-9.2f, 21.6f, .4f), v(-9.2f, 34, .4f), 3.6f, 9, 0xEEE6F6, -9));
                cx.add(new Caixa(v(-9.2f, 20.6f, .4f), v(-9.2f, 21.6f, .4f), 2.4f, 7.4f, 0xC4AA3C, -9));
                cx.add(new Caixa(v(-9.2f, 34, .4f), v(-9.2f, 35, .4f), 2.4f, 7.4f, 0xC4AA3C, -9));
            }
            case "kokushibo" -> {
                float[] u = uni(v(13.4f, -5.6f, -28));
                ms.add(new Malha("koku", d, u, v(0, -1, 0), -3.6f, 1, 3));
                ms.add(new Malha("saya", mais(d, u, 12.6f), u, v(0, -1, 0), 0, 1, -2));
            }
            case "aizen" -> ms.add(new Malha("aizen", e, uni(v(.13f, -.42f, -.86f)), v(0, -1, -.3f), -2.2f, 1.15f, 3));
            case "gojo" -> {
                if (gesto) {
                    float x = d[0], y = d[1], z = d[2];
                    int c = 0xF6DED6;
                    cx.add(new Caixa(v(x - .9f, y + .2f, z + .5f), v(x + .55f, y + 4.5f, z + .7f), 1.05f, 1, c, 4));
                    cx.add(new Caixa(v(x + .7f, y + .2f, z + 1.1f), v(x - .5f, y + 4.1f, z + 1.6f), 1.05f, 1, c, 5));
                    cx.add(new Caixa(v(x + .9f, y - .6f, z + 1.4f), v(x + 1.5f, y + .9f, z + 1.5f), 1, 1, c, 4));
                }
            }
            case "sukuna" -> {
                if (gesto) {
                    int c = 0xF6CCAA;
                    float y = d[1], z = d[2];
                    for (int l = -1; l < 2; l += 2) {
                        cx.add(new Caixa(v(l * 1.5f, y + .8f, z + 1.3f), v(l * .55f, y + 4.9f, z + 1.6f), 1, 1, c, 4));
                        cx.add(new Caixa(v(l * 1.9f, y + .2f, z + 2.1f), v(l * .55f, y + 3.6f, z + 2.5f), 1, 1, c, 5));
                        cx.add(new Caixa(v(l * 2.2f, y - .9f, z + 2.2f), v(l * -.9f, y - .5f + l * .45f, z + 2.7f), 1, 1, c, 5));
                        cx.add(new Caixa(v(l * 2.1f, y + .4f, z + 2.2f), v(l * -.7f, y + .7f + l * .45f, z + 2.8f), 1, 1, c, 5));
                    }
                }
            }
            case "saitama" -> {
                cx.add(new Caixa(v(7.8f, 2.4f, 2.6f), v(7.8f, 9.6f, 2.6f), 7.4f, 4.4f, 0xF0F0EC, 2));
                cx.add(new Caixa(v(7.8f, 9.6f, 2.6f), v(7.8f, 12.4f, 2.4f), 2.2f, 1.6f, 0xDEDED8, 2));
                cx.add(new Caixa(v(9.6f, 9, 3), v(12, 17.4f, 3.4f), 1.3f, 1.3f, 0x60B048, 1));
                cx.add(new Caixa(v(9.2f, 8.6f, 3), v(9.9f, 11, 3.1f), 1.5f, 1.5f, 0xECF0D6, 1));
            }
            default -> {
            }
        }
    }

    // Triangles: 9 corners in hundredths and a color.
    private record Peca(float[][] t, int[] cor, float y0) {
    }

    private static volatile Map<String, Peca> pecas;

    // The file is read ahead, away from the render thread (fx/Warm): the first figure on a screen stopped the game for it.
    public static void aquece() {
        pecas();
    }

    private static Map<String, Peca> pecas() {
        if (pecas == null) {
            Map<String, Peca> m = new HashMap<>();
            try (InputStream in = Poses.class.getResourceAsStream("/assets/" + BattlegroundsMod.MODID + "/poses/pecas.json")) {
                JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (Map.Entry<String, JsonElement> e : o.entrySet()) {
                    JsonArray ts = e.getValue().getAsJsonObject().getAsJsonArray("t");
                    float[][] t = new float[ts.size()][9];
                    int[] cor = new int[ts.size()];
                    for (int i = 0; i < t.length; i++) {
                        JsonArray a = ts.get(i).getAsJsonArray(), c = a.get(9).getAsJsonArray();
                        for (int k = 0; k < 9; k++) {
                            t[i][k] = a.get(k).getAsFloat() / 100;
                        }
                        cor[i] = c.get(0).getAsInt() << 16 | c.get(1).getAsInt() << 8 | c.get(2).getAsInt();
                    }
                    m.put(e.getKey(), new Peca(t, cor, e.getValue().getAsJsonObject().get("y0").getAsFloat()));
                }
            } catch (Exception e) {
                BattlegroundsMod.LOGGER.error("poses/pecas.json", e);
            }
            pecas = m;
            return m;
        }
        return pecas;
    }

    // ---------------------------------------------------------------- the figure

    private interface Leva {
        float[] a(float[] v);
    }

    // Where a piece is in the picture: its origin and what one unit of each of its axes becomes.
    private record Eixos(float[] o, float[] x, float[] y, float[] z) {
        static Eixos de(Leva m) {
            float[] o = m.a(v(0, 0, 0));
            return new Eixos(o, mais(m.a(v(1, 0, 0)), o, -1), mais(m.a(v(0, 1, 0)), o, -1), mais(m.a(v(0, 0, 1)), o, -1));
        }

        float[] dir(float[] q) {
            return v(x[0] * q[0] + y[0] * q[1] + z[0] * q[2], x[1] * q[0] + y[1] * q[1] + z[1] * q[2], x[2] * q[0] + y[2] * q[1] + z[2] * q[2]);
        }

        float[] em(float[] q) {
            return mais(o, dir(q), 1);
        }
    }

    // A piece to paint. t = its size, c = its middle, uv and fora = its skin and the layer over it (null = plain color),
    // lin = the half of a bent arm (-1 = whole).
    private record Item(float prof, Eixos e, float[] t, float[] c, int[] uv, int[] fora, float inf, int lin, int cor, boolean luz, Peca malha) {
    }

    private static Item liso(Eixos e, float l, float h, float p, int cor, boolean luz, float prof) {
        return new Item(prof, e, new float[] {l, h, p}, v(0, 0, 0), null, null, 0, -1, cor, luz, null);
    }

    // The axes of a limb from "de" to "ate", its front towards "frente".
    private static float[][] membro(float[] de, float[] ate, float[] frente) {
        float[] cima = uni(mais(de, ate, -1)), lado = vz(cima, frente);
        if (len(lado) < .05f) {
            lado = vz(cima, v(0, 1, .01f));
        }
        lado = uni(lado);
        return new float[][] {lado, cima, vz(lado, cima)};
    }

    private static float[] soma(float[] c0, float[][] ex, float[] q) {
        return mais(mais(mais(c0, ex[0], q[0]), ex[1], q[1]), ex[2], q[2]);
    }

    private static final float[] Q = {0, 12, 0};

    // The body standing on (X, Y), esc units per pixel of the figure. coisa 0..1 = what they hold, rosto = the drawn face.
    // Gives back where the two hands ended (right x y, left x y).
    public static float[] boneco(Pincel p, String id, ResourceLocation pele, boolean slim, float X, float Y, float esc, float yaw, P pose, float coisa, float rosto) {
        float[][] P = pose.v;
        float ya = (yaw + P[GY][0]) * RAD, pit = -5 * RAD;
        Leva vista = q -> rx(ry(q, ya), pit);
        Leva corpo = q -> mais(mais(gira(mais(q, Q, -1), P[RAIZ]), Q, 1), P[SOBE], 1);
        Leva tronco = q -> mais(gira(mais(q, Q, -1), P[T]), Q, 1);
        List<Item> lista = new ArrayList<>();
        float w = slim ? 3 : 4;
        Float cot = COTOVELO.get(id);

        class Monta {
            void peca(float[] t, int[] uv, int[] fora, float inf, int lin, float[] c0, float[][] ex, float[] cent, float bias) {
                Eixos e = Eixos.de(q -> vista.a(corpo.a(soma(c0, ex, q))));
                lista.add(new Item(e.em(cent)[2] + bias, e, t, cent, uv, fora, inf, lin, 0, false, null));
            }
        }
        Monta m = new Monta();
        // legs
        for (int l = -1; l < 2; l += 2) {
            float[] alvo = P[l < 0 ? PD : PE], q = v(l * 2, 12, 0);
            m.peca(new float[] {4, 12, 4}, l < 0 ? new int[] {0, 16} : new int[] {16, 48}, l < 0 ? new int[] {0, 32} : new int[] {0, 48}, .27f, -1,
                    mais(alvo, uni(mais(alvo, q, -1)), -12), membro(q, alvo, v(0, 0, 1)), v(0, -6, 0), 0);
        }
        // trunk and head
        float[][] base = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}, et = new float[3][], ec = new float[3][];
        for (int i = 0; i < 3; i++) {
            et[i] = gira(base[i], P[T]);
            ec[i] = gira(gira(base[i], P[C]), P[T]);
        }
        m.peca(new float[] {8, 12, 4}, new int[] {16, 16}, new int[] {16, 32}, .27f, -1, Q, et, v(0, 6, 0), 0);
        // arms
        for (int l = -1; l < 2; l += 2) {
            boolean d = l < 0;
            int[] uv = d ? new int[] {40, 16} : new int[] {32, 48}, fora = d ? new int[] {40, 32} : new int[] {48, 48};
            if (cot != null) {
                float le = cot;
                float[] om = tronco.a(v(l * (4 + w / 2), 21.8f, P[AV][0])), mao = P[d ? BD : BE];
                if (id.equals("shigaraki")) {
                    mao = tronco.a(mao);
                }
                float[] dv = mais(mao, om, -1), u = uni(dv), n = P[d ? CD : CE];
                float c = Math.min(len(dv), le * 2 - .05f);
                n = uni(mais(n, u, -(n[0] * u[0] + n[1] * u[1] + n[2] * u[2])));
                float[] ct = mais(mais(om, u, c / 2), n, (float) Math.sqrt(Math.max(0, le * le - c * c / 4))), fim = mais(om, u, c), fr = v(-n[0], -n[1], -n[2]);
                m.peca(new float[] {w, 8, 4}, uv, fora, .27f, 0, om, membro(om, ct, fr), v(0, -2, 0), .5f);
                m.peca(new float[] {w, 6, 4}, uv, fora, .27f, 6, ct, membro(ct, fim, fr), v(0, -2, 0), .9f);
            } else {
                float[] alvo = P[d ? BD : BE], om = tronco.a(v(l * (4 + w / 2), 22, 0));
                float lo = P[d ? LOD : LOE][0];
                float[] o0 = mais(v(om[0] * (1 - lo), om[1] * (1 - lo), om[2] * (1 - lo)), P[d ? OD : OE], lo), di = uni(mais(alvo, o0, -1));
                float est = id.equals("joy_boy") ? Math.max(1, len(mais(alvo, o0, -1)) / 10) : 1;
                float[] piv = est > 1 ? o0 : mais(alvo, di, -10);
                float k = Math.min(1, lo + .999f * lim(1 - (len(mais(piv, om, -1)) - 2) / 2));
                float[] pv = mais(om, mais(piv, om, -1), k);
                float[][] ex = membro(o0, alvo, gira(v(0, 0, 1), P[T]));
                ex[1] = v(ex[1][0] * est, ex[1][1] * est, ex[1][2] * est);
                m.peca(new float[] {w, 12, 4}, uv, fora, .27f, -1, pv, ex, v(0, -4, 0), .6f);
            }
        }
        m.peca(new float[] {8, 8, 8}, new int[] {0, 0}, new int[] {32, 0}, .5f, -1, tronco.a(v(0, 24, 0)), ec, v(0, 4, 0), 1);

        float[] pesc = {0, 24, 0};
        Leva cab = q -> vista.a(corpo.a(tronco.a(mais(gira(mais(q, pesc, -1), P[C]), pesc, 1))));
        Leva noCorpo = q -> vista.a(corpo.a(q));
        List<Caixa> cx = new ArrayList<>();
        List<Malha> ms = new ArrayList<>();
        coisas(id, pose, coisa, cx, ms);
        for (Caixa c : cx) {
            float[] cima = uni(mais(c.b, c.a, -1)), lado = uni(vz(cima, Math.abs(cima[2]) > .9f ? v(0, 1, 0) : v(0, 0, 1))), fr = vz(lado, cima), me = mix3(c.a, c.b, .5f);
            Eixos e = Eixos.de(q -> noCorpo.a(soma(me, new float[][] {lado, cima, fr}, q)));
            lista.add(liso(e, c.l, len(mais(c.b, c.a, -1)), c.p, c.cor, false, e.o[2] + c.z));
        }
        for (Malha q : ms) {
            Peca pc = pecas().get(q.m);
            if (pc == null) {
                continue;
            }
            float[] y = q.ponta, z = uni(vz(q.fio, y)), x = vz(y, z);
            Eixos e = Eixos.de(u -> noCorpo.a(soma(q.em, new float[][] {x, y, z}, v(u[0] * q.k, (u[1] - q.pega) * q.k, u[2] * q.k))));
            lista.add(new Item(noCorpo.a(q.em)[2] + q.z, e, null, null, null, null, 0, -1, 0, false, pc));
        }
        if (id.equals("jinwoo") && coisa > .02f) {
            // the coat over the hands in the pockets
            for (int l = -1; l < 2; l += 2) {
                int s = l;
                Eixos e = Eixos.de(q -> noCorpo.a(tronco.a(mais(rz(ry(rx(q, .1f), s * .24f), s * .28f), v(s * 3.4f, 13.8f, 2.1f), 1))));
                float[] cent = {0, -1.6f, 0};
                lista.add(new Item(e.em(cent)[2] + 4, e, new float[] {4, 4, 2}, cent, l < 0 ? new int[] {2, 18} : new int[] {18, 50}, l < 0 ? new int[] {2, 34} : new int[] {2, 50},
                        .27f, -1, 0, false, null));
            }
        }
        if (rosto > .5f) {
            int k = 0;
            for (Risco r : ROSTO.getOrDefault(id, List.of())) {
                float[] c0 = {r.x, r.y, 4.6f + k * .03f};
                Eixos e = Eixos.de(q -> cab.a(mais(c0, q, 1)));
                if (e.z[2] > 0) {
                    lista.add(liso(e, r.l, r.h, .1f, r.cor, r.luz, cab.a(v(0, 28, 0))[2] + 1.05f + k * .001f));
                }
                k++;
            }
        }
        lista.sort((a, b) -> Float.compare(a.prof, b.prof));

        List<Pincel.Ponta> pontas = new ArrayList<>();
        for (Item it : lista) {
            if (it.malha != null) {
                p.imagens(pele, pontas);
                pontas.clear();
                malha(p, it.malha, it.e, X, Y, esc);
            } else if (it.uv == null) {
                p.imagens(pele, pontas);
                pontas.clear();
                caixa(p, null, it, null, 0, X, Y, esc);
            } else {
                caixa(p, pontas, it, it.uv, 0, X, Y, esc);
                caixa(p, pontas, it, it.fora, it.inf, X, Y, esc);
            }
        }
        p.imagens(pele, pontas);

        float[] maos = new float[4];
        for (int l = -1; l < 2; l += 2) {
            float[] om = tronco.a(v(l * 6, 22, 0)), alvo = P[l < 0 ? BD : BE], h = noCorpo.a(mais(alvo, uni(mais(alvo, om, -1)), 4));
            maos[l + 1] = X + h[0] * esc;
            maos[l + 2] = Y - h[1] * esc;
        }
        return maos;
    }

    private static float claro(float[] n) {
        return lim(.62f + n[1] * .34f + n[2] * .3f - n[0] * .12f);
    }

    private static float degrau(float l, float a, float b, float c, float d, float e) {
        return l > .93f ? a : l > .82f ? b : l > .7f ? c : l > .55f ? d : e;
    }

    private static final int NOITE = 0x0E0816;

    // The faces of a box that look at us: into pontas with a skin, straight to the brush in a plain color.
    private static void caixa(Pincel p, List<Pincel.Ponta> pontas, Item it, int[] uv, float inf, float X, float Y, float esc) {
        float w = it.t[0], h = it.t[1], d = it.t[2], W = w / 2 + inf, H = h / 2 + inf, K = d / 2 + inf;
        float u = uv == null ? 0 : uv[0], t = uv == null ? 0 : uv[1];
        float[][][] f = {
                {{-W, H, K}, {2 * W, 0, 0}, {0, -2 * H, 0}, {0, 0, 1}, {u + d, t + d, w, h}},
                {{-W, H, -K}, {0, 0, 2 * K}, {0, -2 * H, 0}, {-1, 0, 0}, {u, t + d, d, h}},
                {{W, H, K}, {0, 0, -2 * K}, {0, -2 * H, 0}, {1, 0, 0}, {u + d + w, t + d, d, h}},
                {{W, H, -K}, {-2 * W, 0, 0}, {0, -2 * H, 0}, {0, 0, -1}, {u + 2 * d + w, t + d, w, h}},
                {{-W, H, -K}, {2 * W, 0, 0}, {0, 0, 2 * K}, {0, 1, 0}, {u + d, t, w, d}},
                {{-W, -H, -K}, {2 * W, 0, 0}, {0, 0, 2 * K}, {0, -1, 0}, {u + d + w, t, w, d}}};
        for (int i = 0; i < 6; i++) {
            float[][] c = f[i];
            float[] n = uni(it.e.dir(c[3]));
            if (n[2] <= .01f) {
                continue;
            }
            float l = claro(n);
            float[] a = it.e.em(mais(c[0], it.c, 1)), e = it.e.dir(c[1]), g = it.e.dir(c[2]);
            float x = X + a[0] * esc, y = Y - a[1] * esc, ex = e[0] * esc, ey = -e[1] * esc, fx = g[0] * esc, fy = -g[1] * esc;
            if (uv == null) {
                int cor = Pincel.cor(it.luz ? it.cor : Pincel.mist(NOITE, it.cor, degrau(l, 1, .9f, .78f, .66f, .5f)), 1);
                p.quatro(new float[] {x, y, x + fx, y + fy, x + ex + fx, y + ey + fy, x + ex, y + ey}, cor, cor, cor, cor);
                continue;
            }
            float su = c[4][0], sv = c[4][1], sw = c[4][2], sh = c[4][3];
            if (it.lin >= 0) {
                if (i >= 4) {
                    su = u + d;
                    sv = t + d + (it.lin > 0 ? 11 : 0);
                    sh = 1;
                } else {
                    sv += it.lin;
                }
            }
            int cor = Pincel.cor(Pincel.mist(0, 0xFFFFFF, degrau(l, 1, .9f, .78f, .66f, .5f)), 1);
            // a hair past its edges, so no seam shows between two faces
            float m = .03f / sw, k = .03f / sh, x0 = x - ex * m - fx * k, y0 = y - ey * m - fy * k;
            ex *= 1 + 2 * m;
            ey *= 1 + 2 * m;
            fx *= 1 + 2 * k;
            fy *= 1 + 2 * k;
            float u0 = su / 64, v0 = sv / 64, u1 = (su + sw) / 64, v1 = (sv + sh) / 64;
            pontas.add(new Pincel.Ponta(x0, y0, u0, v0, cor));
            pontas.add(new Pincel.Ponta(x0 + fx, y0 + fy, u0, v1, cor));
            pontas.add(new Pincel.Ponta(x0 + ex + fx, y0 + ey + fy, u1, v1, cor));
            pontas.add(new Pincel.Ponta(x0 + ex, y0 + ey, u1, v0, cor));
        }
    }

    private static void malha(Pincel p, Peca m, Eixos e, float X, float Y, float esc) {
        int n = m.t.length;
        float[][] q = new float[n][];
        Integer[] ordem = new Integer[n];
        for (int i = 0; i < n; i++) {
            float[] t = m.t[i], a = e.em(v(t[0], t[1], t[2])), b = e.em(v(t[3], t[4], t[5])), c = e.em(v(t[6], t[7], t[8])), z = uni(vz(mais(b, a, -1), mais(c, a, -1)));
            if (z[2] < 0) {
                z = v(-z[0], -z[1], -z[2]);
            }
            q[i] = new float[] {a[2] + b[2] + c[2], X + a[0] * esc, Y - a[1] * esc, X + b[0] * esc, Y - b[1] * esc, X + c[0] * esc, Y - c[1] * esc, claro(z)};
            ordem[i] = i;
        }
        Arrays.sort(ordem, (a, b) -> Float.compare(q[a][0], q[b][0]));
        for (int i : ordem) {
            float[] t = q[i];
            int c = Pincel.cor(Pincel.mist(NOITE, m.cor[i], degrau(t[7], 1, .92f, .82f, .7f, .55f)), 1);
            p.quatro(new float[] {t[1], t[2], t[3], t[4], t[5], t[6], t[5], t[6]}, c, c, c, c);
        }
    }

    // ---------------------------------------------------------------- drawn pixel by pixel, from the mod's own shaders

    private static double hs(double x, double y) {
        double s = Math.sin(x * 127.1 + y * 311.7) * 43758.5453;
        return s - Math.floor(s);
    }

    private static double vn(double x, double y) {
        double i = Math.floor(x), j = Math.floor(y), a = x - i, b = y - j;
        a = a * a * (3 - 2 * a);
        b = b * b * (3 - 2 * b);
        double s = hs(i, j), t = hs(i, j + 1);
        s += (hs(i + 1, j) - s) * a;
        t += (hs(i + 1, j + 1) - t) * a;
        return s + (t - s) * b;
    }

    private static double fbm(double x, double y) {
        double a = .5, s = 0;
        for (int n = 0; n < 3; n++) {
            s += a * vn(x, y);
            x = x * 2.03 + 7.1;
            y = y * 2.03 + 7.1;
            a *= .5;
        }
        return s * 1.1;
    }

    private static double ss(double a, double b, double x) {
        x = Mth.clamp((x - a) / (b - a), 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static int tom(double r, double g, double b) {
        return Mth.clamp((int) r, 0, 255) << 16 | Mth.clamp((int) g, 0, 255) << 8 | Mth.clamp((int) b, 0, 255);
    }

    private interface Ponto {
        // argb of the pixel (i, j), with x and y from -1 to 1
        int em(double x, double y, int i, int j);
    }

    private static final class Quadro {
        Tela tela;
        float t = -1e9f;
    }

    private final Pincel p;
    private final Map<String, Quadro> quadros = new HashMap<>();

    public Poses(Pincel p) {
        this.p = p;
    }

    public void fecha() {
        quadros.values().forEach(q -> q.tela.fecha());
        quadros.clear();
    }

    // The picture of this name, painted again at most every 45 ms (once, with cada < 0).
    private ResourceLocation pixels(String nome, int w, int h, float t, float cada, Ponto f) {
        Quadro q = quadros.computeIfAbsent(nome, k -> new Quadro());
        boolean nova = q.tela == null;
        if (nova) {
            q.tela = new Tela("pose_" + nome, w, h);
        }
        if (nova || cada >= 0 && (t - q.t >= cada || t < q.t)) {
            q.t = t;
            for (int j = 0; j < h; j++) {
                for (int i = 0; i < w; i++) {
                    int c = f.em((i + .5) / w * 2 - 1, (j + .5) / h * 2 - 1, i, j);
                    q.tela.p(i, j, c & 0xFFFFFF, c >>> 24);
                }
            }
            p.solta();
            q.tela.tex.upload();
        }
        return q.tela.id;
    }

    private void bota(ResourceLocation im, float x, float y, float w, float h, float a) {
        p.imagem(im, x - w / 2, y - h / 2, w, h, a);
    }

    private static ResourceLocation ilhas(String n) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/gui/ilhas/" + n + ".png");
    }

    // A picture that is stretched, without steps between its pixels.
    public static ResourceLocation lisa(String n) {
        ResourceLocation id = ilhas(n);
        Minecraft.getInstance().getTextureManager().getTexture(id).setFilter(true, false);
        return id;
    }

    // The miniature of an arena, 780 x 690 with the feet at y 400: what stays behind whoever is on it, or in front.
    public static ResourceLocation ilha(String id, boolean frente) {
        return ilhas(id + (frente ? "_f" : "_a"));
    }

    // Blackbeard's darkness (souls_bn.fsh): black smoke coming apart in big dots, pulled in.
    private void escuridao(float x, float y, float R, float e, float t) {
        double T = t / 1000;
        ResourceLocation im = pixels("esc", 72, 72, t, 45, (a, b, i, j) -> {
            double r = Math.hypot(a, b);
            if (r > 1) {
                return 0;
            }
            double an = Math.atan2(b, a) + r * 2.6 - T * .9, n = fbm(Math.cos(an) * r * 3 + 5 + T * .3, Math.sin(an) * r * 3 + 9), de = ss(1, .3, r + (n - .5) * .9);
            if (de < .02) {
                return 0;
            }
            double f = Math.hypot(i % 3 - 1, j % 3 - 1);
            boolean so = de > .5 + .3 * (fbm(a * 3 + 7, b * 3 - T) - .2);
            if (!so && f > Math.sqrt(de) * 1.75) {
                return 0;
            }
            double nu = ss(.35, .8, fbm(a * 2.2 + T * .15 + 3, b * 2.2 - T * .1) * .7 + fbm(a * 5 - T * .25, b * 5 + 3) * .3);
            int c = tom(4 + nu * 26, 3 + nu * 22, 6 + nu * 34);
            // the core: pure black with an ember edge
            double q = r / .46;
            if (q < 1) {
                double m = fbm(an * 1.3 + T * .8, b * 3 - T * 1.3), bo = ss(.62, 1, q + (m - .5) * .3);
                c = bo > .35 && hs(i + Math.floor(T * 9), j) > .86 ? 0xF08228 : tom(bo * 70, bo * 34, bo * 22);
            }
            return 0xFF000000 | c;
        });
        bota(im, x, y, R * 2 * e, R * 2 * e, 1);
    }

    private static double dist(double x, double y, double[] a, double[] b) {
        double dx = b[0] - a[0], dy = b[1] - a[1], k = Mth.clamp(((x - a[0]) * dx + (y - a[1]) * dy) / (dx * dx + dy * dy + 1e-9), 0, 1);
        return Math.hypot(x - a[0] - dx * k, y - a[1] - dy * k);
    }

    // The cracked air of the Gura Gura.
    private ResourceLocation racha() {
        if (quadros.containsKey("racha")) {
            return pixels("racha", 96, 96, 0, -1, null);
        }
        double h = 48;
        double[][][] rs = new double[13][6][];
        List<double[][]> tracos = new ArrayList<>();
        for (int i = 0; i < 13; i++) {
            double a = (i + (hs(i, 3) - .5) * .6) / 13 * Math.PI * 2, l = (.6 + .4 * hs(i + 31, 3)) * h;
            rs[i][0] = new double[] {h, h};
            for (int q = 1; q <= 5; q++) {
                double aa = a + (hs(i, q) - .5) * .3;
                rs[i][q] = new double[] {h + Math.cos(aa) * l * q / 5, h + Math.sin(aa) * l * q / 5};
                tracos.add(new double[][] {rs[i][q - 1], rs[i][q]});
            }
        }
        for (int k = 1; k < 4; k++) {
            for (int i = 0; i < 13; i++) {
                if (hs(i + k * 17, 6) >= .35) {
                    tracos.add(new double[][] {rs[i][k], rs[(i + 1) % 13][k]});
                }
            }
        }
        return pixels("racha", 96, 96, 0, -1, (x, y, i, j) -> {
            double d = 99;
            for (double[][] q : tracos) {
                d = Math.min(d, dist(i + .5, j + .5, q[0], q[1]));
            }
            return d < .7 ? 0xFFFFFFFF : d < 1.3 ? 0xCCB4E8FF : d < 2.5 ? 0x5978CDFF : 0;
        });
    }

    private void tremor(float x, float y, float R, float e, float t) {
        double T = t / 1000;
        float pu = batida(t, 1500);
        bota(racha(), x, y, R * 2.9f * e * (1 + pu * .06f), R * 2.9f * e * (1 + pu * .06f), .35f + .6f * pu);
        ResourceLocation im = pixels("bolha", 44, 44, t, 45, (a, c, i, j) -> {
            double r = Math.hypot(a, c);
            if (r > 1) {
                return 0;
            }
            double f = 1 - Math.sqrt(1 - r * r), al = Math.pow(f, 1.7) * .95 + .2 + .12 * fbm(a * 2 + T, c * 2 - T * .6), br = ss(.24, .1, Math.hypot(a + .4, c + .45));
            double k = Mth.clamp(Math.pow(f, 2.4) + br, 0, 1);
            return (int) (Mth.clamp(al + br * .7, 0, 1) * 255) << 24 | tom(150 + 105 * k, 214 + 41 * k, 242 + 13 * k);
        });
        bota(im, x, y, R * 2 * e, R * 2 * e, 1);
        for (int k = 0; k < 9; k++) {
            float v = (float) ((T * .7 + hs(k, 1)) % 1), an = (float) hs(k, 2) * Mth.TWO_PI, rr = R * (1 + v * 1.5f) * e, l = 1 + (float) hs(k, 4) * 2 * (1 - v);
            p.caixa(k % 3 != 0 ? 0xD2F0FF : 0xFFFFFF, x + Mth.cos(an) * rr, y + Mth.sin(an) * rr + v * v * 6, l, l * (k % 2 != 0 ? 1.6f : .7f), (1 - v) * .95f);
        }
    }

    // ---------------------------------------------------------------- around the boss

    // In front of them: the darkness and the quake of Blackbeard, the sleep of Beerus. maos = what boneco() gave back.
    public void frente(String id, int[] r, float X, float Y, float esc, float f, float[] maos, float t) {
        if (f <= .02f) {
            return;
        }
        if (id.equals("barbanegra")) {
            escuridao(maos[0], maos[1], 9.5f * esc, passa(f, 1.6f), t);
            tremor(maos[2], maos[3], 5.4f * esc, passa(f, 1.6f), t);
        } else if (id.equals("bills")) {
            int claro = Pincel.mist(r[6], 0xFFFFFF, .6f);
            int[][] z = {{0, 0, 5}, {3, 1, 1}, {2, 2, 1}, {1, 3, 1}, {0, 4, 5}};
            for (int k = 0; k < 3; k++) {
                float v = (t / 3600 + k / 3f) % 1, g = .8f + v * 1.5f, al = lim(v * 6) * lim((1 - v) * 3) * f;
                float px = Math.max(1, Math.round(g * esc / 3.4f)), x = X - (13 + v * 7 + sen(v * 7 + k) * 2.4f) * esc, y = Y - (24 + v * 17) * esc;
                for (int o = 1; o >= 0; o--) {
                    for (int[] q : z) {
                        p.caixa(o == 1 ? Pincel.TINTA : claro, x + q[0] * px - o * px * .5f, y + q[1] * px - o * px * .5f, (q[2] + o) * px, (1 + o) * px, al);
                    }
                }
            }
        }
    }

    // The soldiers of the Jinwoo: row of the sheet, frames, size; then where each one stands, how big and how tall.
    private record Sombra(int l, int n, float b, float dx, float dy, float z, float alto) {
    }

    private static final Sombra[] SOLDADOS = {new Sombra(5, 20, 1.85f, -21, 15, .32f, 1), new Sombra(4, 20, 1.5f, 23, 17, .34f, .76f), new Sombra(2, 20, 1.5f, -31, 9, .36f, .92f),
            new Sombra(3, 20, 1.4f, 34, 9, .4f, .76f), new Sombra(0, 20, 1.05f, -18.5f, 1, .5f, .88f), new Sombra(1, 22, 1.05f, 19.5f, 1, .48f, .86f)};
    private static final float SW = 5544, SH = 1728;
    private static final float[][] LAMINAS = {{-24, 30}, {24, 33}, {-31, 17}, {31, 19}, {-17, 43}, {18, 45}};
    private static final Object[][] BRILHO = {{12f, 0xFFB428, .18f}, {8.6f, 0xFFC846, .4f}, {5.6f, 0xFFDE6E, 1f}, {3f, 0xFFFFFF, 1f}};

    // Behind them: the shrine of the Sukuna, the void of the Gojo, the shadows of the Jinwoo, the gates of the Gilgamesh.
    // f 0..1 = how much of it already came.
    public void atras(String id, int[] r, float X, float Y, float esc, float f, float t) {
        if (f <= .02f) {
            return;
        }
        switch (id) {
            case "sukuna" -> santuario(X, Y, esc, f, t);
            case "gojo" -> vazio(X, Y, esc, f, t);
            case "jinwoo" -> sombras(r, X, Y, esc, f, t);
            case "gilgamesh" -> portoes(r, X, Y, esc, f, t);
            default -> {
            }
        }
    }

    private void santuario(float X, float Y, float esc, float f, float t) {
        float w = 48 * esc, h = w * 405 / 473, e = vai(lim(f * 1.15f)), b = Y - 8 * esc, tr = e < 1 ? sen(t * .09) * 1.2f : 0;
        p.imagem(lisa("santuario"), X - w / 2 + tr, b - h * e, w, h * e, 0, 0, 1, e, 0xFFFFFF, 1);
        if (e < 1) {
            for (int k = 0; k < 26; k++) {
                float v = (float) hs(k, Math.floor(t / 90));
                p.caixa(k % 2 != 0 ? 0x3C1418 : 0x78322C, X + ((float) hs(k, 8) - .5f) * w, b - v * 9, 2 + v * 3, 2 + v * 3, (1 - e) * .9f);
            }
        }
    }

    private void vazio(float X, float Y, float esc, float f, float t) {
        double T = t / 1000;
        float R = 25 * esc, e = passa(lim(f * 1.2f), 1.3f);
        ResourceLocation im = pixels("vazio", 120, 120, t, 45, (a, b, x, y) -> {
            double r = Math.hypot(a, b);
            if (r > 1) {
                return 0;
            }
            double an = Math.atan2(b, a) + r * 3 - T * .5, n = fbm(Math.cos(an) * 3 + 8, Math.sin(an) * 3 + 8 + r * 2), bo = r - .7 + (n - .5) * .16;
            if (bo < 0) {
                double q = hs(x, y), pu = ss(-.16, 0, bo);
                if (q > .985) {
                    double w = 140 + (.5 + .5 * Math.sin(T * 3 + q * 900)) * 110;
                    return 0xFF000000 | tom(w, w, 255);
                }
                return 0xFF000000 | tom(4 + pu * 70, 6 + pu * 150, 18 + pu * 230);
            }
            double k = 1 - bo / .26, l = k * (.55 + n * .9);
            if (k <= 0 || l < .3 + .35 * ((x + y) % 2)) {
                return 0;
            }
            return l > .95 ? 0xFFFFFFFF : l > .7 ? 0xFF96DCFF : 0xCC3282FF;
        });
        bota(im, X, Y - 24 * esc, R * 2 * e, R * 2 * e, 1);
    }

    private void sombras(int[] r, float X, float Y, float esc, float f, float t) {
        int cl = Pincel.mist(r[6], 0xFFFFFF, .35f);
        double T = t / 1000;
        ResourceLocation im = pixels("portal", 84, 30, t, 45, (a, b, i, j) -> {
            double q = Math.hypot(a, b);
            if (q > 1) {
                return 0;
            }
            double an = Math.atan2(b, a) + q * 4 + T * 1.2, n = fbm(Math.cos(an) * 2.4 + 4, Math.sin(an) * 2.4 + 4), bo = q + (n - .5) * .34;
            if (bo > .96) {
                return 0;
            }
            return 0xFF000000 | (bo > .8 ? cl : bo > .68 ? r[5] : n > .56 && q > .25 ? r[3] : n > .47 ? r[1] : 0x040610);
        });
        ResourceLocation folha = lisa("sombras");
        for (int k = 0; k < SOLDADOS.length; k++) {
            Sombra s = SOLDADOS[k];
            float ab = passa(lim(f * 3 - k * .22f), 1.5f), e = vai(lim(f * 2.4f - .4f - k * .2f)), x = X + s.dx * esc, y = Y - s.dy * esc;
            float h = 68.9f * s.b * s.z * esc, w = h * .875f, pw = w * .62f * ab, ph = pw * .34f;
            if (ab <= 0) {
                continue;
            }
            bota(im, x, y, pw, ph, 1);
            if (e > 0) {
                int q = Mth.floor((t / 3696 + k * .37f) * s.n) % s.n;
                float tr = e < 1 ? sen(t * .08 + k) * 1.2f : 0;
                float sb = s.l == 5 ? (1 - e) * h * .9f - sen(t / 900) * 2 : (1 - e * s.alto - sen(t / 1300 + k * 2) * .012f) * h * .877f;
                // only what is already past the rim of the portal shows; the rest is still in the shadow
                float x0 = x - w / 2 + tr, y0 = y - h * .877f + sb, rx = pw * .42f, ry = ph * .38f, u0 = q * 252 / SW, du = 252 / SW, v0 = s.l * 288 / SH, dv = 288 / SH;
                List<Pincel.Ponta> l = new ArrayList<>();
                float fim = Math.min(y0 + h, y);
                if (fim > y0) {
                    faixa(l, x0, y0, x0 + w, fim, x0, y0, w, h, u0, v0, du, dv);
                }
                float passo = 1f / p.S;
                for (float d = Math.max(0, y0 - y); d < ry && y + d < y0 + h; d += passo) {
                    float m = rx * Mth.sqrt(Math.max(0, 1 - d * d / (ry * ry)));
                    faixa(l, Math.max(x0, x - m), y + d, Math.min(x0 + w, x + m), y + d + passo, x0, y0, w, h, u0, v0, du, dv);
                }
                p.imagens(folha, l);
            }
            // smoke off the rim
            for (int q = 0; q < 9; q++) {
                float v = (float) ((t / 1500 + hs(q, k)) % 1), an = (float) hs(q, k + 5) * Mth.TWO_PI;
                p.caixa(q % 3 != 0 ? r[1] : cl, x + Mth.cos(an) * pw * .44f, y + Mth.sin(an) * ph * .42f - v * 12 * s.z, 2.4f * (1 - v) + .6f, 2.4f * (1 - v) + .6f, (1 - v) * ab);
            }
        }
    }

    // The part (x0, y0, x1, y1) of a picture that would be at (X, Y, w, h).
    private static void faixa(List<Pincel.Ponta> l, float x0, float y0, float x1, float y1, float X, float Y, float w, float h, float u, float v, float du, float dv) {
        if (x1 <= x0) {
            return;
        }
        float a = u + (x0 - X) / w * du, b = u + (x1 - X) / w * du, c = v + (y0 - Y) / h * dv, d = v + (y1 - Y) / h * dv;
        l.add(new Pincel.Ponta(x0, y0, a, c, -1));
        l.add(new Pincel.Ponta(x0, y1, a, d, -1));
        l.add(new Pincel.Ponta(x1, y1, b, d, -1));
        l.add(new Pincel.Ponta(x1, y0, b, c, -1));
    }

    private void portoes(int[] r, float X, float Y, float esc, float f, float t) {
        int claro = Pincel.mist(r[6], 0xFFFFFF, .6f);
        for (int k = 0; k < LAMINAS.length; k++) {
            float e = passa(lim(f * 2.2f - k * .2f), 1.6f);
            if (e <= 0) {
                continue;
            }
            float x = X + LAMINAS[k][0] * esc, y = Y - LAMINAS[k][1] * esc + sen(t / 700 + k) * 1.2f, R = 9.5f * e * esc / 4;
            int R0 = Mth.ceil(R);
            for (int b = -R0; b <= R0; b++) {
                for (int a = -R0; a <= R0; a++) {
                    float q = (float) Math.hypot(a, b) / R;
                    if (q <= 1) {
                        float w = q * 2.4f - t / 900 + k * .3f;
                        w -= Mth.floor(w);
                        p.caixa(w < .2f ? claro : w < .55f ? r[5] : r[4], x + a, y + b, 1, 1);
                    }
                }
            }
            // a blade of light out of the pool of gold: white core, golden shell, a glow around it
            float sx = LAMINAS[k][0] < 0 ? 1 : -1, q = lim(f * 2.2f - k * .2f - .3f);
            int n = Math.round((30 + sen(t / 420 + k * 1.7) * 1.5f) * q);
            for (Object[] c : BRILHO) {
                float w = (float) c[0];
                for (int j = 0; j < n; j++) {
                    p.caixa((int) c[1], x + sx * j * .62f - Math.max(.8f, w * Math.min(1, (n - j) / 9f)) / 2, y + j, Math.max(.8f, w * Math.min(1, (n - j) / 9f)), 1.05f, (float) c[2]);
                }
            }
            for (int j = 0; j < 4; j++) {
                float v = (float) ((t / 900 + hs(j, k)) % 1);
                p.caixa(j % 2 != 0 ? 0xFFFFFF : 0xFFDC6E, x + sx * n * .62f * v + ((float) hs(j, k + 3) - .5f) * 8, y + n * v - 2, 1, 1, (1 - v) * q);
            }
        }
    }
}
