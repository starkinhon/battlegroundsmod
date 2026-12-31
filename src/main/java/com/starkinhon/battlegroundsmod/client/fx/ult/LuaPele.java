// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.system.MemoryUtil;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.SwordFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonForms;
import com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonForms.Basis;
import com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonForms.Frame;
import com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonForms.Moon;
import com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonForms.Ribbon;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

// Kokushibo's Moon Breathing as steel (forja/kokushibo-remake, the page Stark approved 2026-12-30): the 1st, 2nd, 3rd, 5th,
// 6th, 7th, 8th, 9th, 10th and 14th Forms. Where every cut and moon is comes from the forms' own script (MoonForms, the same
// the server cuts with); this is only how they look: thin blades with a crease and a white edge, sickle moons, the shards
// they throw, the dust, the light on the place and the hot faces of the blocks they open (Tinta).
//
// Made to weigh little. Where a cut passes goes to the card once, in a small float texture, and is only sent again if the
// cut really changes its shape: one that just turns says how far. One mesh draws all the blades of a form and another all
// its moons (fewer points far away). Where this can't run (low quality, shader packs) MoonSlashRenderer and
// MoonFormsRenderer keep the look they had; the 16th Form is always theirs.
public final class LuaPele {
    private static final int W = 132, CL = 128, MAX = 6;

    // What each form adds to its script, with the page's numbers (golpes/normais.js, golpes/despertar.js).
    // cuts, points along a cut, shards per cut; shakes {when, how much}; dust {when, x, y, z, how long, how wide, how tall};
    // light {how strong, when it opens, how long that takes, when it goes, how fast, reach}; hot blocks: reach, length ahead
    private record Jeito(int cortes, int fino, int lascas, double[][] treme, double[][] poeira, double[] luz, double raio, double frente) {
    }

    private static final Map<Integer, Jeito> JEITOS = Map.of(
            1, new Jeito(2, 150, 170, new double[][] {{.12, .05}, {.22, .22}}, new double[][] {{.2, 0, 0, 0, 1.5, 9.5, 1.5}}, new double[] {1, .08, .05, .3, 1.5, 6}, 12, 0),
            2, new Jeito(4, 150, 110, new double[][] {{.3, .12}, {.44, .14}, {.57, .2}}, new double[][] {{.3, 0, 0, 0, 1.4, 7.5, 1.3}}, new double[] {1, .1, .06, .7, 1.6, 6}, 9, 0),
            3, new Jeito(3, 170, 170, new double[][] {{.3, .2}, {.56, .26}}, new double[][] {{.34, 0, 0, 8, 1.6, 11, 1.8}}, new double[] {1.1, .1, .06, .7, 1.6, 8}, 19, 0),
            5, new Jeito(8, 150, 70, new double[][] {{.3, .14}, {.8, .1}, {1.3, .1}, {1.8, .1}, {2.3, .1}, {2.95, .2}},
                    new double[][] {{.3, 0, 0, 0, 1.6, 8.5, 1.6}, {2.9, 0, 0, 0, 1.6, 11, 1.4}}, new double[] {.8, .1, .2, 2.7, 1.1, 8}, 10, 0),
            6, new Jeito(36, 80, 34, new double[][] {{.12, .12}, {.22, .2}, {.4, .2}, {.6, .22}}, new double[][] {{.2, 0, 0, 5, 1.5, 9, 1.8}, {.45, -3, 0, 22, 1.7, 13, 2.2}},
                    new double[] {1.2, .06, .06, .7, 1.6, 14}, 14, 60),
            7, new Jeito(18, 130, 60, new double[][] {{.1, .12}, {.24, .24}, {.5, .22}, {.8, .22}}, new double[][] {{.12, 0, 0, 0, 1.4, 12, 1.8}, {.45, 0, 0, 20, 1.8, 17, 2.4}},
                    new double[] {1.2, .06, .06, .9, 1.6, 16}, 75, 0),
            8, new Jeito(3, 260, 330, new double[][] {{.2, .15}, {.34, .36}}, new double[][] {{.3, 0, 0, 14, 1.8, 20, 2.2}}, new double[] {1.3, .08, .06, .7, 1.4, 14}, 42, 0),
            9, new Jeito(28, 90, 44, new double[][] {{.3, .22}, {.48, .2}, {.66, .2}, {.84, .22}, {1.02, .24}}, new double[][] {{.3, 0, 0, 13, 1.6, 12, 2}, {.8, 2, 0, 28, 1.8, 16, 2.4}},
                    new double[] {1.2, .08, .06, 1.1, 1.4, 16}, 24, 80),
            10, new Jeito(11, 200, 60, new double[][] {{.2, .14}, {.42, .26}, {.72, .18}, {1.02, .18}, {1.32, .18}},
                    new double[][] {{.4, 0, 0, 12, 1.6, 13, 2}, {.9, 0, 0, 34, 1.8, 16, 2.4}}, new double[] {1.2, .08, .06, 1.4, 1.2, 18}, 24, 220),
            14, new Jeito(47, 90, 30, new double[][] {{.34, .22}, {.6, .2}, {.9, .22}, {1.25, .24}, {1.6, .26}, {2, .28}, {2.4, .32}},
                    new double[][] {{.3, 0, 0, 0, 1.6, 13, 2}, {1.2, 0, 0, 0, 2, 24, 2.4}, {2.3, 0, 0, 0, 2.2, 38, 3}}, new double[] {1.3, .08, .1, 2.8, .7, 18}, 48, 0));

    // gold, and the awakened lilac with its blue moons
    private static final float[][] CORTE = {
            {.11f, .045f, .02f, .62f, .24f, .05f, .96f, .58f, .17f, 1.0f, .86f, .50f, 1.05f, 1.02f, .90f},
            {.035f, .015f, .06f, .36f, .15f, .68f, .70f, .48f, .98f, .92f, .84f, 1.0f, 1.04f, 1.02f, 1.08f}};
    private static final float[][] LUA = {{.10f, .05f, .02f, .90f, .55f, .13f, 1.0f, .84f, .40f, 1.04f, 1.0f, .82f}, {.02f, .035f, .09f, .16f, .50f, .90f, .52f, .86f, 1.0f, .98f, 1.03f, 1.06f}};
    private static final float[][] LUZ = {{1, .56f, .20f}, {.82f, .70f, 1.3f}}; // the lilac is pale: the light pass tints, and a deep one would darken the grass
    private static final int[] CLARAO = {0xFFDB80, 0xEBD6FF};

    private static final class Golpe {
        final int forma, dono, cor;
        final MoonForms.Form roteiro;
        final Basis base;
        final double t0;
        final double[] face;
        final Jeito j;
        final Vals v = new Vals();
        // the texture and its copy here; whose points each row holds
        int fita;
        FloatBuffer dado;
        final double[][][] visto;
        // where its light is now (in the world) and how strong
        Vec3 luzEm;
        float luz;

        Golpe(int forma, int dono, MoonForms.Form roteiro, Basis base) {
            this.forma = forma;
            this.dono = dono;
            this.cor = MoonForms.awakened(forma) ? 1 : 0;
            this.roteiro = roteiro;
            this.base = base;
            this.t0 = Tinta.agora();
            this.face = MoonForms.facing(roteiro);
            this.j = JEITOS.get(forma);
            this.visto = new double[j.cortes + 1][][];
            v.set("uC", CORTE[cor]).set("uL", LUA[cor]);
        }

        void solta() {
            UltGl.larga(fita);
            fita = 0;
            if (dado != null) {
                MemoryUtil.memFree(dado);
                dado = null;
            }
        }
    }

    private static final List<Golpe> GOLPES = new ArrayList<>();

    private LuaPele() {
    }

    public static boolean on() {
        return UltCena.on();
    }

    public static boolean active() {
        return !GOLPES.isEmpty() || !BATIDAS.isEmpty();
    }

    public static void clear() {
        GOLPES.forEach(Golpe::solta);
        GOLPES.clear();
        BATIDAS.clear();
    }

    // Is this one of the forms drawn here, right now? (Then the old renderers leave it alone.)
    public static boolean desenha(int forma) {
        return on() && JEITOS.containsKey(forma);
    }

    // The 1st Form (MoonSlashRenderer.receive): his eyes and his look.
    public static void primeira(Vec3 olhos, Vec3 frente, int seed, int dono) {
        poe(new Golpe(1, dono, MoonForms.create(1, seed, false).drawn(), MoonForms.basis1(olhos, frente)));
    }

    // Any other (MoonFormsRenderer.receive).
    public static void forma(int forma, Vec3 pes, Vec3 frente, int seed, boolean cheia, int dono) {
        poe(new Golpe(forma, dono, MoonForms.create(forma, seed, cheia).drawn(), MoonForms.basis(forma, pes, frente)));
    }

    private static void poe(Golpe g) {
        GOLPES.add(g);
        while (GOLPES.size() > MAX) {
            GOLPES.remove(0).solta();
        }
        Vec3 meio = g.base.world(new double[] {0, 1, 0});
        for (double[] q : g.j.treme) {
            Tinta.depois(q[0], () -> Tinta.treme(meio, q[1], 8));
        }
        if (FxConfig.effectQuality() > 1) {
            for (double[] q : g.j.poeira) {
                Tinta.depois(q[0], () -> Tinta.anel(g.base.world(new double[] {q[1], q[2], q[3]}), q[4], q[5], q[6], g.dono));
            }
        }
        Vec3 reto = new Vec3(g.base.fwd().x, 0, g.base.fwd().z);
        Tinta.quente(meio, g.j.frente > 0 && reto.lengthSqr() > .01 ? reto.normalize() : null, g.j.raio, g.j.frente, 4, g.cor + 1, g.dono);
    }

    // ---------- a blow lands on someone ----------

    private record Batida(double t0, Vec3 p) {
    }

    private static final List<Batida> BATIDAS = new ArrayList<>();
    private static final double VISTA_BATIDA = 40;

    // The server says who was hit first (MOON_HIT). False when the last form near isn't one of these.
    public static boolean bate(Vec3 p) {
        Golpe g = GOLPES.isEmpty() || !on() ? null : GOLPES.get(GOLPES.size() - 1);
        if (g == null) {
            return false;
        }
        double t = Tinta.agora();
        if (t - g.t0 > g.roteiro.end) {
            return false;
        }
        var eu = Minecraft.getInstance().player;
        if (eu != null && eu.position().distanceTo(p) < VISTA_BATIDA) {
            ScreenFx.impactFrame(new int[] {1}, 1, 0xFFFFFF, p, 0);
            Tinta.depois(.05, () -> ScreenFx.flash(CLARAO[g.cor], .22f, 4));
            BATIDAS.add(new Batida(t, p));
            while (BATIDAS.size() > 3) {
                BATIDAS.remove(0);
            }
        }
        return true;
    }

    // ---------- the light on the ground and the bodies near (GokuFx.lightPass) ----------

    public record Luz(Vec3 pos, float[] cor, float forca, float alcance) {
    }

    public static Luz luz() {
        Golpe melhor = null;
        for (Golpe g : GOLPES) {
            if (g.luzEm != null && g.luz > 0 && (melhor == null || g.luz > melhor.luz)) {
                melhor = g;
            }
        }
        return melhor == null ? null : new Luz(melhor.luzEm, LUZ[melhor.cor], melhor.luz, (float) melhor.j.luz[5] * 1.9f);
    }

    static void luzes() {
        for (Golpe g : GOLPES) {
            if (g.luzEm != null && g.luz > 0) {
                Luzes.poe(g.luzEm, LUZ[g.cor], g.luz * 1.6f, (float) g.j.luz[5], g.dono);
            }
        }
    }

    private static void ilumina(Golpe g, double t, Frame fr) {
        double[] q = g.j.luz, p;
        double f = q[0] * Tinta.su((t - q[1]) / q[2]) * (g.forma == 5 || g.forma == 14 ? 1 - Tinta.su((t - q[3]) * q[4]) : Math.exp(-Math.max(0, t - q[3]) * q[4]));
        switch (g.forma) {
            case 5 -> p = new double[] {2.5 * Math.sin(t * 9), 1.6, 2.5 * Math.cos(t * 9)};
            case 6 -> p = new double[] {0, 3, 4 + Math.min(1, t / .8) * 34};
            case 7 -> p = new double[] {0, 3, 3 + Math.min(1, t / .9) * 34};
            case 10 -> p = new double[] {0, 6, 6 + t * 36};
            case 14 -> p = new double[] {0, 5, 0};
            default -> {
                p = g.forma < 3 ? new double[] {0, 2.2, 3} : new double[] {0, g.forma == 9 ? 6 : 2.4, g.forma == 3 ? 8 : 18};
                for (Ribbon r : fr.ribbons()) {
                    if (r.head > 0 && r.head < 1) {
                        double[] o = r.p[Math.min(r.p.length - 1, (int) (r.head * (r.p.length - 1)))];
                        p = new double[] {o[0], o[1] + r.lift, o[2]};
                        break;
                    }
                }
            }
        }
        var level = Minecraft.getInstance().level;
        double noite = level == null ? 0 : 1 - UltCena.dia(level);
        // its last breath can't be seen, and a light on costs a pass over the whole screen
        g.luz = (float) Math.max(0, f * (g.cor == 1 ? .50 : .62) * (1 + .7 * noite) - .035);
        g.luzEm = g.luz <= 0 ? null : g.base.world(new double[] {p[0], p[1] + 1.2, p[2]});
    }

    // ---------- the cuts, into the texture ----------

    private static void ponto(FloatBuffer d, int o, double[] a, double[] b, double f) {
        d.put(o, (float) (a[0] + (b[0] - a[0]) * f)).put(o + 1, (float) (a[1] + (b[1] - a[1]) * f)).put(o + 2, (float) (a[2] + (b[2] - a[2]) * f));
    }

    private static void quatro(FloatBuffer d, int o, double a, double b, double c, double e) {
        d.put(o, (float) a).put(o + 1, (float) b).put(o + 2, (float) c).put(o + 3, (float) e);
    }

    // Row k: the points p of a cut and the way across it a. True if the row changed.
    private static boolean linha(Golpe g, int k, double[][] p, double[][] a) {
        if (g.visto[k] == p) {
            return false;
        }
        g.visto[k] = p;
        int o0 = k * 2 * W * 4, o1 = o0 + W * 4, n = p.length - 1;
        for (int i = 0; i < CL; i++) {
            double x = i / (double) (CL - 1) * n;
            int q = Math.min(n - 1, (int) x);
            ponto(g.dado, o0 + i * 4, p[q], p[q + 1], x - q);
            ponto(g.dado, o1 + i * 4, a[q], a[q + 1], x - q);
        }
        return true;
    }

    private static int cortes(Golpe g, double t, Frame fr) {
        int alt = g.visto.length * 2;
        if (g.dado == null) {
            g.dado = MemoryUtil.memCallocFloat(W * alt * 4);
            g.fita = UltGl.fita(W, alt);
        }
        int n = 0, de = 99, ate = -1;
        FloatBuffer d = g.dado;
        for (Ribbon r : fr.ribbons()) {
            if (n >= g.j.cortes) {
                break;
            }
            // 2: the old look's streak behind a blade; burnt to the end: nothing left to draw
            double cauda = Math.min(1, g.forma == 10 ? r.tail / .9 : r.tail);
            if (r.shape == 2 || cauda > .985) {
                continue;
            }
            if (linha(g, n, r.p, r.a)) {
                de = Math.min(de, n);
                ate = n;
            }
            double cal = r.shape == 3 ? 0 : Math.exp(-Math.max(0, t - r.t0 - r.sweep * .8) * 9), tinta = Math.max(0, (t - r.die + .34) / (r.burn * .75 + .34));
            int o = (n * 2 * W + CL) * 4;
            quatro(d, o, r.head * 1.04, cauda, r.hw, r.seed);
            quatro(d, o + 4, r.len, r.shape == 1 ? 1 : r.shape == 3 ? 2 : 0, cal, tinta);
            quatro(d, o + 8, r.t0, r.sweep, r.die, r.burn);
            quatro(d, o + 12, r.cx, r.cz, r.turn, 0);
            d.put(o + W * 4, (float) r.lift);
            n++;
        }
        if (espada(g, n, t)) {
            de = Math.min(de, n);
            ate = n;
            n++;
        }
        if (n > 0) {
            if (ate >= 0) {
                UltGl.fita(g.fita, W, 0, de * 2, W, (ate - de + 1) * 2, d);
            }
            UltGl.fita(g.fita, W, CL, 0, W - CL, n * 2, d);
        }
        return n;
    }

    // The trail of his sword in the same steel: where the blade's last part went in the last instants.
    private static boolean espada(Golpe g, int k, double t) {
        if (t > 3) {
            return false;
        }
        Vec3[][] s = SwordFx.passou(g.dono, 2.6, 20);
        if (s == null) {
            return false;
        }
        double[][] p = new double[s.length][], a = new double[s.length][];
        double L = 0;
        for (int i = 0; i < s.length; i++) {
            p[i] = g.base.local(s[i][0]);
            a[i] = new double[] {s[i][1].dot(g.base.left()), s[i][1].dot(g.base.up()), s[i][1].dot(g.base.fwd())};
            L += i == 0 ? 0 : s[i][0].distanceTo(s[i - 1][0]);
        }
        if (L < 1.7) {
            return false;
        }
        linha(g, k, p, a);
        int o = (k * 2 * W + CL) * 4;
        quatro(g.dado, o, 1.04, 0, .30 * Tinta.su((L - 1.7) / 2), 7.3);
        quatro(g.dado, o + 4, L / 4.5, 0, .15, 0);
        quatro(g.dado, o + 8, t - .05, .05, 99, 1);
        quatro(g.dado, o + 12, 0, 0, 0, 0);
        g.dado.put(o + W * 4, 0);
        return true;
    }

    // Is this one's sword leaving that trail now? (Then its smoke stays out.)
    public static boolean espada(int dono) {
        if (GOLPES.isEmpty() || !on()) {
            return false;
        }
        double t = Tinta.agora();
        for (Golpe g : GOLPES) {
            if (g.dono == dono && t - g.t0 < 3) {
                return true;
            }
        }
        return false;
    }

    // ---------- the moons ----------

    private static final int LUAS = 700;

    // One mesh and the moons drawn with it this frame.
    private static final class Luas {
        final float[][] a = {new float[LUAS * 4], new float[LUAS * 4], new float[LUAS * 4]};
        final Mesh malha;
        int n;

        Luas(int pontos) {
            malha = Tinta.grade(pontos, 4, (u, b) -> new float[] {(float) (u * 2 - 1), (float) (b * Math.PI * 2), 0});
            for (int i = 0; i < 3; i++) {
                malha.each(6 + i, 4, a[i]);
            }
        }

        void desenha(Vals c, Vals v) {
            if (n > 0) {
                for (int i = 0; i < 3; i++) {
                    malha.change(6 + i, n * 4);
                }
                UltGl.mesh("lua_foice", malha, n, UltGl.CONTORNO, c, v);
            }
            n = 0;
        }
    }

    private static Luas perto, longe, fundo;
    // each moon's own tilt and sway, by its index
    private static final Map<Integer, float[]> TOMBOS = new HashMap<>();
    private static final Matrix3f M3 = new Matrix3f();
    private static final Quaternionf Q = new Quaternionf();

    private static void luas(Golpe g, double t, Frame fr, double[] olho, Vals c) {
        if (perto == null) {
            perto = new Luas(26);
            longe = new Luas(12);
            fundo = new Luas(8);
        }
        for (Moon m : fr.moons()) {
            double diss = m.diss();
            if (diss >= 1 || m.r() <= .01) {
                continue;
            }
            double[] p = m.p();
            double r = m.r() * (1 - .85 * Math.max(0, diss - .35)), dx = p[0] - olho[0], dy = p[1] - olho[1], dz = p[2] - olho[2];
            double tam = r / Math.sqrt(dx * dx + dy * dy + dz * dz + .01);
            Luas em = tam > .045 ? perto : tam > .010 ? longe : fundo;
            // smaller than a dot on the screen
            if (tam < .0012 || em.n >= LUAS) {
                continue;
            }
            float[] h = TOMBOS.computeIfAbsent(m.idx(), k -> {
                Sorte s = new Sorte(977 + k * 13);
                return new float[] {s.f() - .5f, s.f() - .5f, s.f() - .5f, s.f() * 6.28f, .5f + s.f() * .6f};
            });
            // facing whoever stands in the middle, each with its own tilt and a slow sway
            double nx = g.face != null ? g.face[0] : p[0] * .16, ny = g.face != null ? g.face[1] : .30, nz = g.face != null ? g.face[2] : p[2] * .16 + .12;
            double l = 1 / Math.sqrt(nx * nx + ny * ny + nz * nz + 1e-9);
            nx = nx * l + h[0] * 1.25 + .12 * Math.sin(t * h[4] + h[3]);
            ny = ny * l + h[1] * 1.1 + .12 * Math.cos(t * h[4] * .8 + h[3]);
            nz = nz * l + h[2] * 1.25;
            l = 1 / Math.sqrt(nx * nx + ny * ny + nz * nz + 1e-9);
            nx *= l;
            ny *= l;
            nz *= l;
            double xx = nz, xz = -nx, q = xx * xx + xz * xz;
            if (q < .02) {
                xx = 1;
                xz = 0;
            } else {
                q = 1 / Math.sqrt(q);
                xx *= q;
                xz *= q;
            }
            double yx = ny * xz, yy = nz * xx - nx * xz, yz = -ny * xx, co = Math.cos(m.rot()), si = Math.sin(m.rot());
            M3.set((float) (xx * co + yx * si), (float) (yy * si), (float) (xz * co + yz * si), (float) (yx * co - xx * si), (float) (yy * co), (float) (yz * co - xz * si), (float) nx,
                    (float) ny, (float) nz);
            Q.setFromNormalized(M3);
            int o = em.n++ * 4;
            quatro(em.a[0], o, p[0], p[1], p[2], r);
            quatro(em.a[1], o, Q.x, Q.y, Q.z, Q.w);
            quatro(em.a[2], o, m.thin(), m.cut(), diss, h[3]);
        }
        perto.desenha(c, g.v);
        longe.desenha(c, g.v);
        fundo.desenha(c, g.v);
    }

    private static void quatro(float[] d, int o, double a, double b, double c, double e) {
        d[o] = (float) a;
        d[o + 1] = (float) b;
        d[o + 2] = (float) c;
        d[o + 3] = (float) e;
    }

    // ---------- the shapes ----------

    private static final Map<Integer, Mesh> LAMINAS = new HashMap<>(), LASCAS = new HashMap<>();
    // the most triangles one shard has
    private static final Map<Integer, int[]> ATE = new HashMap<>();

    private static Mesh lamina(int ns, int nc) {
        return LAMINAS.computeIfAbsent(ns * 16 + nc, k -> Tinta.grade(ns, nc, (a, b) -> new float[] {(float) a, (float) (b * Math.PI * 2), 0}));
    }

    // The page's shards (Pele.fazLascas): each its own shape, place and moment. Which cut it belongs to goes in aA.x.
    private static Mesh lascas(Golpe g, int cortes) {
        Mesh m = LASCAS.get(g.forma);
        if (m == null) {
            Sorte r = new Sorte(311);
            List<float[]> p = new ArrayList<>();
            List<Integer> ix = new ArrayList<>();
            int linhas = g.visto.length;
            int[] ate = new int[linhas + 1];
            for (int y = 0; y < linhas; y++) {
                for (int i = 0; i < g.j.lascas; i++) {
                    float[] a = {y, r.f(), i % 5 < 3 ? 1 : 0, r.f(), r.f(), r.f(), r.f(), r.f()};
                    int o = p.size(), lados = 3 + (int) (r.d() * 3);
                    double g0 = r.d() * 6.28;
                    p.add(new float[] {0, 0, 0, a[0], a[1], a[2], a[3], a[4], a[5], a[6], a[7], 1, 0});
                    for (int j = 0; j < lados; j++) {
                        double q = g0 + (j + (r.d() - .5) * .7) / lados * 6.283, R = .5 + .8 * r.d();
                        p.add(new float[] {(float) (Math.cos(q) * R), (float) (Math.sin(q) * R * .8), 0, a[0], a[1], a[2], a[3], a[4], a[5], a[6], a[7], 0, 0});
                    }
                    for (int j = 0; j < lados; j++) {
                        ix.add(o);
                        ix.add(o + 1 + j);
                        ix.add(o + 1 + (j + 1) % lados);
                    }
                }
                ate[y + 1] = ix.size();
            }
            m = new Mesh(ix.stream().mapToInt(Integer::intValue).toArray()).data(0, 3, Tinta.coluna(p, 0, 3)).data(3, 4, Tinta.coluna(p, 3, 4)).data(5, 4, Tinta.coluna(p, 7, 4))
                    .data(4, 2, Tinta.coluna(p, 11, 2));
            LASCAS.put(g.forma, m);
            ATE.put(g.forma, ate);
        }
        m.usa = ATE.get(g.forma)[cortes];
        return m;
    }

    // ---------- the frame ----------

    // FxWorld, right before Tinta (whose dust goes over the blades), with the model view set to the camera's turn.
    public static void render(Vec3 cam) {
        if (!active()) {
            return;
        }
        double t = Tinta.agora();
        for (Iterator<Golpe> it = GOLPES.iterator(); it.hasNext();) {
            Golpe g = it.next();
            if (t - g.t0 > g.roteiro.end || t < g.t0 - 60) {
                g.solta();
                it.remove();
            }
        }
        BATIDAS.removeIf(b -> t - b.t0 > .35 || t < b.t0 - 60);
        if (!on()) {
            return;
        }
        for (Batida b : BATIDAS) {
            double k = (t - b.t0) / .35;
            Tinta.dobra(b.p, 7, .3 * (1 - k), 2, t - b.t0);
        }
        if (GOLPES.isEmpty()) {
            return;
        }
        Matrix4f vista = new Matrix4f(RenderSystem.getModelViewMatrix());
        Vals c = new Vals().mat("projectionMatrix", new Matrix4f(RenderSystem.getProjectionMatrix())).set("uT", (float) (t % 1800));
        UltGl.begin();
        try {
            for (Golpe g : GOLPES) {
                UltCena.afunda(g.dono);
                desenha(g, Math.max(0, t - g.t0), cam, vista, c);
            }
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Kokushibo's forms failed to draw", e);
            clear();
            UltGl.falhou();
        } finally {
            UltGl.end();
        }
    }

    private static void desenha(Golpe g, double t, Vec3 cam, Matrix4f vista, Vals c) {
        Frame fr = g.roteiro.frame(t);
        ilumina(g, t, fr);
        Basis b = g.base;
        double[] olho = b.local(cam);
        Vec3 o = b.origin().subtract(cam), l = b.left(), u = b.up(), f = b.fwd();
        // everything of a form is drawn in its own space, as on the page: him at the origin, facing +z
        Matrix4f m = new Matrix4f(vista).mul(new Matrix4f((float) l.x, (float) l.y, (float) l.z, 0, (float) u.x, (float) u.y, (float) u.z, 0, (float) f.x, (float) f.y, (float) f.z, 0,
                (float) o.x, (float) o.y, (float) o.z, 1));
        g.v.mat("viewMatrix", m).set("uCam", (float) olho[0], (float) olho[1], (float) olho[2]).set("uF", (float) t);
        int n = cortes(g, t, fr);
        if (n > 0) {
            UltGl.texture("uFita", g.fita);
            // many blades, or far ones: four sides are already the whole wedge (edge, crease, back), eight only round it
            boolean longe = o.lengthSqr() > 70 * 70 || FxConfig.effectQuality() < 2, muitas = g.j.cortes > 20 || g.forma == 10;
            UltGl.mesh("lua_lamina", lamina(longe || muitas ? g.j.fino * 2 / 3 : g.j.fino, longe || g.j.cortes > 8 ? 4 : 8), n, UltGl.SOLIDA, c, g.v);
            if (FxConfig.effectQuality() > 1 && o.lengthSqr() < 90 * 90) {
                UltGl.mesh("lua_lasca", lascas(g, n), 0, UltGl.SOLIDA, c, g.v);
            }
        }
        luas(g, t, fr, olho, c);
    }
}
