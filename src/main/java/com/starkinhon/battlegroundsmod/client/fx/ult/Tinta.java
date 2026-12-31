// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Sukuna's ink (forja/sukuna-remake, the page Stark approved 2026-12-29): everything his cuts are drawn with. The blade
// (golpes/lamina.js), the strokes (golpes/riscos.js), the dust a cut throws and the dust that opens in a ring, the blade he
// alone sees in his hand while he chants (golpes/canto.js), and the faces a cut has just opened in the blocks, white hot.
// Shapes are made once and shared; each thing is a function of the seconds since it was born. The renderers of his moves
// (SukunaCutsRenderer, DismantleRenderer, ClivarRenderer, CravadaRenderer) say what is born and when; where this can't run
// (low quality, shader packs) they keep the look they had.
public final class Tinta {
    private static final double UM = 1.0 / 20;

    private Tinta() {
    }

    public static boolean on() {
        return UltCena.on();
    }

    // Seconds of the effects' clock.
    public static double agora() {
        return (ScreenFx.now() + Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false)) * UM;
    }

    // ---------- the numbers the page uses ----------

    public static double ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return s - Math.floor(s);
    }

    static double cl(double x) {
        return Math.max(0, Math.min(1, x));
    }

    static double su(double x) {
        x = cl(x);
        return x * x * (3 - 2 * x);
    }

    static double eo(double x, double p) {
        return 1 - Math.pow(1 - cl(x), p);
    }

    static double mx(double a, double b, double k) {
        return a + (b - a) * k;
    }

    private static Vals v3(Vals v, String nome, Vec3 p) {
        return v.set(nome, (float) p.x, (float) p.y, (float) p.z);
    }

    // ---------- the blade ----------

    // How a blade is cut: border (blocks), width, thickness and grain of its shape, how far its chips fly, from how near its
    // trail thins out, and whether it is a straight line (the grid's).
    public record Jeito(double borda, double larg, double esp, double freq, double solta, double perto, boolean reta) {
        public static final Jeito Z = new Jeito(.062, 1, .062, 1, 1, 1, false);
        public static final Jeito TAPA = new Jeito(.03, 1.15, .075, .7, .55, .3, false);
        public static final Jeito FORTE = new Jeito(.055, 1, .075, .9, 1, .3, false);
        public static final Jeito MUNDO = new Jeito(.5, .17, .0105, 4, 1, 9, false);

        // The Z's, thinner and with finer bristles as the chant makes it bigger (up to the page's two giant ones).
        public static Jeito z(double S) {
            double k = cl((S - 3.6) / 5.5);
            return k <= 0 ? Z : new Jeito(mx(.062, .12, k), mx(1, .8, k), mx(.062, .05, k), mx(1, 1.6, k), mx(1, 3, k), mx(1, 2, k), false);
        }
    }

    private static final class Lamina {
        final double t0, S, vel, alc;
        final float sem;
        final Vec3 o, d, a, n;
        final Jeito j;
        final boolean mundo;
        // the grid: this line's own offset from the grid's middle, the grid's middle over the hand, the distance it grows in
        Vec3 desvio, centro;
        double cresce;
        final Vals v = new Vals(), casca = new Vals();

        Lamina(double t0, Vec3 o, Vec3 d, Vec3 a, double S, double vel, double alc, float sem, Jeito j, boolean mundo) {
            this.t0 = t0;
            this.o = o;
            this.d = d;
            this.a = a;
            this.n = a.cross(d).normalize();
            this.S = S;
            this.vel = vel;
            this.alc = alc;
            this.sem = sem;
            this.j = j;
            this.mundo = mundo;
            forma(a, d, j);
        }

        void forma(Vec3 a, Vec3 d, Jeito j) {
            v3(v3(v3(v, "uA", a), "uD", d), "uN", a.cross(d).normalize());
            v.set("uSem", sem).set("uEsp", (float) j.esp).set("uLarg", (float) j.larg).set("uReto", j.reta ? 1 : 0).set("uFreq", (float) j.freq)
                    .set("uPerto", (float) j.perto).set("uForca", (float) (1.2 * j.solta)).set("uLinha", 0).set("uAb", 1).set("uVe", 0, 0, 0);
        }

        double fim() {
            return alc / vel + (mundo || desvio != null ? .5 : 1.2);
        }
    }

    private static final List<Lamina> LAMINAS = new ArrayList<>();
    private static final Map<String, Mesh> FORMAS = new HashMap<>();
    private static int conta;

    // A thrown blade: o where it leaves, d the way it flies, a the way its tips point; S its unit (the tips are 1.077 of it
    // from the middle); vel blocks a second; alc how far it goes before it falls apart.
    public static void lamina(Vec3 o, Vec3 d, Vec3 a, double S, double vel, double alc, float sem, Jeito j, boolean mundo) {
        LAMINAS.add(new Lamina(agora(), o, d, a, S, vel, alc, sem, j, mundo));
        while (LAMINAS.size() > 120) {
            LAMINAS.remove(0);
        }
        areas(o, d, a, S, vel, alc, mundo);
    }

    // The crouched World Cutting Slash (golpes/canto.js, "grade"): eighteen straight blades crossed, laid out as the server
    // cuts them (WorldSlash.waffle). acima: the hand's height over his feet.
    public static void grade(Vec3 o, Vec3 d, Vec3 r, Vec3 up, double lado, double acima, double vel, double alc, float sem) {
        double sc = lado / 110, t = agora();
        Vec3 centro = up.scale(56 * sc - acima);
        for (int de = 0; de < 2; de++) {
            for (int k = 0; k < 9; k++) {
                double u = (k + .5) / 9 - .5, em, inc, lar, se;
                if (de == 0) {
                    em = (u * 110 + (ha(k * 3.1 + sem) - .5) * 3.2) * sc;
                    inc = (ha(k * 5.7 + sem) - .5) * .05;
                    lar = .4 + .35 * ha(k * 7.3 + sem);
                    se = k * 2.7 + 1 + sem;
                } else {
                    em = Math.max(k == 0 ? 1.2 - 56 : -99, u * 110 + (ha(k * 4.3 + 1 + sem) - .5) * 3.2) * sc;
                    inc = (ha(k * 6.1 + 2 + sem) - .5) * .05;
                    lar = .4 + .35 * ha(k * 8.9 + 3 + sem);
                    se = k * 3.1 + 40 + sem;
                }
                Vec3 a = (de == 0 ? up.add(r.scale(inc)) : r.add(up.scale(inc))).normalize();
                Lamina l = new Lamina(t, o, d, a, 67 * sc, vel, alc, (float) se, new Jeito(.1 + .08 * lar, .07 + .05 * lar, .009, 3.2, 1, 7, true), false);
                l.desvio = (de == 0 ? r : up).scale(em);
                l.centro = centro;
                l.cresce = 34 * sc;
                LAMINAS.add(l);
            }
        }
        AREAS.add(new Area(t, t + alc / vel + 1.5, o, d, null, lado, alc, 0, 0, sukuna()));
    }

    private static void desenha(Lamina l, double t, Vec3 cam, Vals c) {
        double q = t - l.t0;
        if (q < 0 || q > l.fim()) {
            return;
        }
        double F = l.alc / l.vel, d = q - F;
        Vals v = l.v;
        olho(v, l.o, cam);
        boolean lasca = false, lamina = true, rastro = true;
        double borda = l.j.borda;
        if (l.desvio != null) {
            double f = Math.min(l.alc, q * l.vel), g = Math.max(.012, Math.min(1, Math.pow(Math.max(f, .05) / l.cresce, .75)));
            Vec3 m = l.centro.scale(g).add(l.d.scale(f * g)).add(l.desvio.scale(g));
            v3(v, "uM", m).set("uS", (float) (l.S * g)).set("uK", (float) (q * .8)).set("uCal", (float) (1 - su((q - .03) / .08))).set("uSome", (float) cl(d / .45));
            borda *= g;
            v.set("uLen", (float) (Math.min(9, f) / (l.S * g))).set("uFa", (float) cl(d / .35));
        } else if (l.mundo) {
            double f = Math.min(l.alc, l.vel * q), g = Math.max(.012, Math.min(1, Math.pow(Math.max(f, .05) / (.306 * l.S), .75)));
            v3(v, "uM", l.d.scale(f * g - .56 * l.S * g)).set("uS", (float) (l.S * g)).set("uK", (float) (q * .6)).set("uCal", (float) (1 - su((q - .02) / .07)))
                    .set("uSome", (float) cl(d / .4));
            borda *= .12 + .88 * g;
            v.set("uLen", (float) (Math.min(1.3 * l.S, f) / (l.S * g))).set("uFa", (float) cl(d / .35));
        } else {
            double g = .55 + .45 * eo(q / .0375, 5), av = d < 0 ? l.vel * q : l.alc + l.vel * .11 * (1 - Math.exp(-d / .11)), S = l.S * g;
            v3(v, "uM", l.d.scale(av - .35 * l.S)).set("uS", (float) S).set("uK", (float) q).set("uCal", (float) (1 - su((q - .02) / .06)))
                    .set("uSome", (float) (d < 0 ? 0 : cl(d / .34)));
            double L = Math.min(6.75 * l.S / 1.75, l.vel * q + .3) / S;
            v.set("uLen", (float) (L * (d < 0 ? 1 : 1 - .35 * su(d / .3)))).set("uFa", (float) (d < 0 ? 0 : cl(d / .3)));
            lamina = d < .34;
            rastro = d < .3;
            lasca = d > 0;
            if (lasca) {
                v3(v, "uVe", l.d.scale(l.vel * .05)).set("uIda", (float) d);
            }
            if (d < 0) {
                dobra(l.o.add(l.d.scale(l.vel * q)), S * 1.1, .16, 2, q);
            }
        }
        // far off, half the mesh draws the same picture
        boolean leve = l.j.reta || l.S < 40 && l.o.add(l.d.scale(l.vel * q)).distanceToSqr(cam) > 45 * 45;
        pecas(l, v, borda, lamina, rastro, lasca, leve, c);
    }

    private static void pecas(Lamina l, Vals v, double borda, boolean lamina, boolean rastro, boolean lasca, boolean leve, Vals c) {
        Mesh foice = leve ? forma("foiceL") : forma("foice");
        if (lamina) {
            v.set("uBorda", (float) borda);
            UltGl.mesh("sukuna_lamina", foice, 0, UltGl.CONTORNO, c, v);
            v.set("uBorda", 0);
            UltGl.mesh("sukuna_lamina", foice, 0, UltGl.SOLIDA, c, v);
        }
        if (lasca) {
            UltGl.mesh("sukuna_lasca", lascas(l.S < 1.5 ? 26 : l.S < 5 ? 56 : 90, (int) (Math.abs(l.sem) * 13) % 6), 0, UltGl.SOLIDA, c, v);
        }
        if (rastro) {
            UltGl.mesh("sukuna_rastro", leve ? forma("rastroL") : forma("rastro"), 0, UltGl.ALFA, c, v);
        }
    }

    // ---------- the blade in his hand while he chants: only his own player sees it ----------

    private static final double[] TAM = {.38, .54, .72};
    private static final double ROL = .42;
    private static final double[] palavra = {-1, -1, -1};
    private static int palavras;
    private static double gesto, pronto, solta;
    private static boolean agachado;
    private static final Lamina[] MAO = {mao(3.3f), mao(7.4f)};

    private static Lamina mao(float sem) {
        return new Lamina(0, Vec3.ZERO, new Vec3(0, 0, 1), new Vec3(0, 1, 0), 1, 1, 1, sem, new Jeito(.018, 1, .07, 1, 1.25, .3, false), false);
    }

    // The server's word to him alone (Desmantelar.sente): 0 to 2 a word of the chant, 3 the gesture, 4 it is ready, 5 he lets
    // go standing, 6 crouched, 7 it was broken.
    public static void canto(int etapa) {
        double t = agora();
        Entity eu = Minecraft.getInstance().player;
        if (etapa <= 2) {
            if (etapa == 0) {
                palavras = 0;
            }
            palavra[etapa] = t;
            palavras = etapa + 1;
            gesto = pronto = solta = 0;
            if (eu != null) {
                treme(eu.position(), .012 + .01 * etapa, 9);
            }
        } else if (etapa == 3) {
            gesto = t;
        } else if (etapa == 4) {
            pronto = t;
        } else if (etapa <= 6) {
            solta = t;
            agachado = etapa == 6;
        } else {
            palavras = 0;
        }
    }

    private static boolean segurando() {
        return palavras > 0;
    }

    private static void naMao(double t, Vec3 cam, Vals c) {
        Minecraft mc = Minecraft.getInstance();
        Entity eu = mc.player;
        if (eu == null || !eu.isAlive() || t - palavra[palavras - 1] > 20) {
            palavras = 0;
            return;
        }
        boolean mundo = gesto > 0;
        double sai = mundo ? .3 : .15, f = solta > 0 ? su((t - solta) / (mundo ? .28 : .13)) : 0;
        if (solta > 0 && t - solta > sai) {
            palavras = 0;
            return;
        }
        int k = palavras - 1;
        double q = t - palavra[k], S = mx(k > 0 ? TAM[k - 1] : 0, TAM[k], eo(q / .16, 4)) * (1 + .25 * Math.exp(-q * 9) * Math.sin(Math.min(q * 22, 3.14))),
                cal = Math.exp(-q * 11), ch = 1 - cl(q / .34), abre = k == 2 ? eo(q / .22, 4) : 0;
        float parcial = mc.getTimer().getGameTimeDeltaPartialTick(false);
        double corpo = eu.getBbHeight() / 1.8 * (eu.isCrouching() ? 1.2 : 1);
        Vec3 frente = Vec3.directionFromRotation(0, eu.getViewYRot(parcial)), esq = new Vec3(frente.z, 0, -frente.x), pes = eu.getPosition(parcial);
        Vec3 rumo = esq.scale(-.12).add(0, .1, 0).add(frente).normalize(), n0 = new Vec3(0, 1, 0).cross(rumo).normalize(), a0 = rumo.cross(n0).normalize();
        Vec3 mao = pes.add(esq.scale(-.44 * corpo)).add(0, (1.62 + .02 * Math.sin(t * 3)) * corpo, 0).add(frente.scale((.8 - .33 * f) * corpo));
        double g = mundo ? su((t - gesto) / .9) : 0, pr = pronto > 0 ? t - pronto : -1;
        double bri = !mundo ? 0 : pr > 0 ? .25 + .75 * Math.exp(-pr * 6) : .35 * g * (.5 + .5 * Math.sin(t * 26));
        boolean grade = eu.isCrouching() || agachado && solta > 0;
        for (int i = 0; i < 2; i++) {
            if (i == 1 && (abre <= 0 || mundo && !grade && g > .97)) {
                continue;
            }
            double an = !mundo ? (i == 0 ? ROL : -ROL) : grade ? (i == 0 ? mx(ROL, 0, g) : mx(-ROL, 1.5708, g)) : (i == 0 ? ROL : -ROL) * (1 - g);
            an *= abre;
            Lamina l = MAO[i];
            Vec3 a = a0.scale(Math.cos(an)).add(n0.scale(Math.sin(an)));
            l.forma(a, rumo, l.j);
            double s = S * (1 + (grade ? .5 : 1.1) * g + .5 * f) * corpo;
            Vals v = l.v;
            olho(v, mao, cam);
            v3(v, "uM", rumo.scale(.72 * s)).set("uS", (float) s).set("uK", (float) (t % 600)).set("uCal", (float) Math.max(cal, Math.max(bri, f))).set("uSome", 0)
                    .set("uLen", (float) (.85 + .12 * Math.sin(t * 5 + l.sem))).set("uFa", .1f).set("uIda", (float) (.02 + .42 * ch));
            pecas(l, v, .018, true, true, ch > 0, false, c);
        }
        if (q < .25) {
            dobra(mao, .8 + .5 * k, .16 * (1 - q / .25), 0, q);
        }
        if (pr > 0 && pr < .3) {
            dobra(mao, 2.6, .3 * (1 - pr / .3), 0, pr);
        }
    }

    // ---------- the strokes ----------

    // One stroke of ink: c its middle, d along it, n the side it bows and opens to (null: its own), L its length, g half its
    // width, t when it is drawn (seconds of agora), dura how long it lasts before it opens, curva how much it bows, luz 1 = all
    // white, clara when it flashes white again (0 = never).
    // dono: whose it is, to take it back when the move is cut off (0: no one's).
    public record Risco(Vec3 c, Vec3 d, Vec3 n, double L, double g, double t, double dura, double curva, float luz, double clara, int dono) {
        double fim() {
            return t + dura + .55;
        }
    }

    private static final class Riscos {
        static final int MAX = 700;
        final List<Risco> vivos = new ArrayList<>();
        final int ns, nc;
        Mesh corpo, farpa;
        final float[][] dado = {new float[MAX * 3], new float[MAX * 3], new float[MAX * 3], new float[MAX * 4], new float[MAX * 4]};
        Vec3 ancora = Vec3.ZERO;
        double epoca;
        boolean sujo;
        final Vals v = new Vals();
        final Vals borda = new Vals();

        Riscos(int ns, int nc) {
            this.ns = ns;
            this.nc = nc;
        }

        void poe(Risco r) {
            if (vivos.isEmpty()) {
                ancora = r.c;
                epoca = agora() - 1;
            }
            if (vivos.size() < MAX) {
                vivos.add(r);
                sujo = true;
            }
        }

        void enche() {
            int i = 0;
            for (Risco r : vivos) {
                Vec3 d = r.d, n = r.n;
                double sem = 1.3 + ha(r.L * 3.7 + r.g * 91 + r.c.x * .37 + r.c.z * .73) * 97;
                if (n == null) {
                    n = new Vec3(ha(sem) - .5, ha(sem * 3.1) - .5, ha(sem * 7.3) - .5);
                }
                n = n.subtract(d.scale(n.dot(d)));
                n = n.lengthSqr() < 1e-4 ? new Vec3(d.y, d.z, -d.x) : n;
                n = n.subtract(d.scale(n.dot(d))).normalize();
                float[][] o = dado;
                Vec3 c = r.c.subtract(ancora);
                tres(o[0], i, c);
                tres(o[1], i, d);
                tres(o[2], i, n);
                quatro(o[3], i, r.L, r.g, r.t - epoca, sem);
                quatro(o[4], i, r.curva, r.dura, r.luz, r.clara <= 0 ? 0 : r.clara - epoca);
                i++;
            }
            if (corpo == null) {
                corpo = instancias(grade(ns, nc, (a, b) -> new float[] {(float) (a * 2 - 1), (float) (b * Math.PI * 2), 0}));
                farpa = instancias(farpas(7, 77));
            }
            for (int k = 0; k < 5; k++) {
                corpo.change(6 + k, i * (k < 3 ? 3 : 4));
                farpa.change(6 + k, i * (k < 3 ? 3 : 4));
            }
            sujo = false;
        }

        private Mesh instancias(Mesh m) {
            for (int k = 0; k < 5; k++) {
                m.each(6 + k, k < 3 ? 3 : 4, dado[k]);
            }
            return m;
        }

        void desenha(double t, Vec3 cam, Vals c) {
            if (vivos.removeIf(r -> t > r.fim() || t < r.t - 60)) {
                sujo = true;
            }
            if (vivos.isEmpty()) {
                return;
            }
            if (sujo) {
                enche();
            }
            int n = vivos.size();
            olho(v, ancora, cam);
            v.set("uK", (float) (t - epoca)).set("uBorda", .3f);
            UltGl.mesh("sukuna_risco", corpo, n, UltGl.CONTORNO, c, v);
            v.set("uBorda", 0);
            UltGl.mesh("sukuna_risco", corpo, n, UltGl.SOLIDA, c, v);
            UltGl.mesh("sukuna_farpa", farpa, n, UltGl.SOLIDA, c, v);
        }
    }

    // few and near: a fine mesh; the many of a web: a light one
    private static final Riscos FINOS = new Riscos(34, 8), LEVES = new Riscos(15, 5);

    private static void tres(float[] o, int i, Vec3 p) {
        o[i * 3] = (float) p.x;
        o[i * 3 + 1] = (float) p.y;
        o[i * 3 + 2] = (float) p.z;
    }

    private static void quatro(float[] o, int i, double a, double b, double c, double d) {
        o[i * 4] = (float) a;
        o[i * 4 + 1] = (float) b;
        o[i * 4 + 2] = (float) c;
        o[i * 4 + 3] = (float) d;
    }

    public static void risco(Risco r, boolean leve) {
        (leve ? LEVES : FINOS).poe(r);
    }

    // Whoever these belonged to was cut off.
    public static void apaga(java.util.function.Predicate<Risco> quais) {
        FINOS.sujo |= FINOS.vivos.removeIf(quais);
        LEVES.sujo |= LEVES.vivos.removeIf(quais);
    }

    // ---------- the dust ----------

    // rumo null = it opens in a ring round de; else it is thrown to both sides of a cut that runs from de along rumo.
    private record Poeira(double t0, double dura, Vec3 de, Vec3 rumo, double abre, double E, double fim, double vel, double ini, float[] piso, float luz, int dono) {
    }

    private static final List<Poeira> POEIRAS = new ArrayList<>();
    private static TextureTarget fumaca;

    // How lit the air is there: the dust has no light of its own.
    static float luz(Vec3 p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return 1;
        }
        int l = LevelRenderer.getLightColor(level, BlockPos.containing(p.x, p.y + 1, p.z));
        // the moon lights too: with only the floor of .16 the dust turned black smoke at night
        float ceu = (l >> 20 & 15) / 15f * (.35f + .65f * UltCena.dia(level)), bloco = (l >> 4 & 15) / 15f;
        return Mth.clamp(.16f + .84f * Math.max(ceu, bloco * .8f), 0, 1);
    }

    // The ground under a point, or -999 when there is none near.
    static double piso(Vec3 p, double sobe, double desce) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return -999;
        }
        var h = mc.level.clip(new ClipContext(p.add(0, sobe, 0), p.add(0, -desce, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
        return h.getType() == HitResult.Type.MISS ? -999 : h.getLocation().y;
    }

    public static void anel(Vec3 c, double dura, double abre, double E) {
        anel(c, dura, abre, E, SEM);
    }

    // of nobody in particular: it stops at nobody's smoke
    private static final int SEM = -2;

    static void anel(Vec3 c, double dura, double abre, double E, int dono) {
        double y = piso(c, 1, 3);
        if (y > -998) {
            POEIRAS.add(new Poeira(agora(), dura, new Vec3(c.x, y, c.z), null, abre, E, 0, 0, 0, null, luz(c), dono));
        }
    }

    public static void poeira(Vec3 o, Vec3 d, double meia, double dura, double E, double fim, double vel, double ini) {
        Vec3 r = new Vec3(d.x, 0, d.z);
        if (r.lengthSqr() < .8) {
            return;
        }
        r = r.normalize();
        double t = agora();
        // the rajada's cuts leave together: one dust for all of them
        for (Poeira p : POEIRAS) {
            if (p.rumo != null && t - p.t0 < .25 && p.de.distanceToSqr(o) < 9 && p.rumo.dot(r) > .95) {
                return;
            }
        }
        Vec3 de = o.subtract(r.scale(1.1));
        float[] piso = new float[17];
        boolean algum = false;
        for (int i = 0; i < 17; i++) {
            double y = piso(de.add(r.scale(ini + (fim - ini) * i / 16)), 2, 3.2);
            algum |= y > -998;
            piso[i] = y < -998 ? -999 : (float) (y - de.y);
        }
        if (algum) {
            POEIRAS.add(new Poeira(t, dura, de, r, meia, E, fim, vel, ini, piso, luz(o), SEM));
        }
    }

    // More cuts from the same burst: the dust they share is this wide.
    public static void alarga(Vec3 o, double meia) {
        double t = agora();
        for (int i = 0; i < POEIRAS.size(); i++) {
            Poeira p = POEIRAS.get(i);
            if (p.rumo != null && t - p.t0 < .15 && p.abre < meia && p.de.distanceToSqr(o) < 16) {
                Vec3 r = p.rumo, lado = new Vec3(-r.z, 0, r.x);
                Vec3 de = p.de.add(lado.scale(o.subtract(p.de).dot(lado)));
                POEIRAS.set(i, new Poeira(p.t0, p.dura, de, r, meia, p.E, p.fim, p.vel, p.ini, p.piso, p.luz, p.dono));
            }
        }
    }

    private static void poeiras(double t, Vec3 cam, Vals c) {
        POEIRAS.removeIf(p -> t - p.t0 > p.dura || t < p.t0 - 60);
        if (POEIRAS.isEmpty()) {
            return;
        }
        FxPost.refreshDepth();
        if (FxPost.sceneDepth() == 0) {
            return;
        }
        // the newest three: more than that is only fog
        for (int i = Math.max(0, POEIRAS.size() - 3); i < POEIRAS.size(); i++) {
            Poeira p = POEIRAS.get(i);
            double q = t - p.t0;
            if (q <= 0) {
                continue;
            }
            Vals v = new Vals();
            olho(v, p.de, cam);
            v.set("uPassos", 14).set("uPiso", -40).set("uCinza", cinza);
            String shader;
            if (p.rumo == null) {
                double R = .3 + p.abre * (1 - Math.exp(-q * 5 / Math.sqrt(p.dura)));
                v.set("uPo", 0, 0, (float) R, (float) q).set("uPq", (float) p.E, (float) p.abre, (float) p.dura, 0).set("uVS", 0, .6f, 0, (float) (R + 3 * p.E));
                shader = "vol_anel";
            } else {
                double z = 1.1 + q * p.vel, zz = Math.min(z, p.fim);
                float lo = 99, hi = -99;
                for (float y : p.piso) {
                    if (y > -900) {
                        lo = Math.min(lo, y);
                        hi = Math.max(hi, y);
                    }
                }
                Vec3 m = p.rumo.scale((zz + p.ini) / 2);
                v.set("uPo", 0, (float) p.abre, (float) z, (float) q).set("uPq", (float) p.E, (float) p.fim, (float) p.vel, (float) p.ini)
                        .set("uPl", (float) p.rumo.z, (float) -p.rumo.x, (float) p.rumo.x, (float) p.rumo.z).set("uOr", 0, 0, 0).set("uPi", p.piso).set("uPy", lo, hi)
                        .set("uVS", (float) m.x, (lo + hi) / 2 + .6f, (float) m.z, (float) (Math.max(zz - p.ini, 1) / 2 + 3 * p.E + p.abre + (hi - lo) / 2));
                shader = "vol_corte";
            }
            volume(shader, c, v, p.luz, p.dono);
        }
    }

    // How grey the world is right now (MakimaPele): the dust greys with it.
    static float cinza;

    // A cloud into the finished world: marched small, laid over. v says where it is (uVS) and how it is seen; luz: how lit.
    // It stops at the smoke of anybody but dono.
    static void volume(String shader, Vals c, Vals v, float luz, int dono) {
        RenderTarget tela = Minecraft.getInstance().getMainRenderTarget();
        int w = Math.max(2, tela.width / 3), h = Math.max(2, tela.height / 3), prof = FxPost.sceneDepth();
        float[] onde = UltCena.quadro(junta(c, v));
        if (prof == 0 || onde != null && onde[2] <= onde[0]) {
            return;
        }
        fumaca = UltGl.fit(fumaca, w, h, false);
        fumaca.setClearColor(0, 0, 0, 0);
        fumaca.clear(Minecraft.ON_OSX);
        fumaca.bindWrite(true);
        UltCena.recorta(onde, w, h, 1);
        UltGl.texture("uProf", prof);
        UltCena.afunda(dono);
        UltGl.screen(shader, c, v, false);
        UltGl.solta();
        tela.bindWrite(true);
        UltCena.recorta(onde, tela.width, tela.height, 4);
        UltGl.texture("uE", fumaca.getColorTextureId());
        UltGl.screen("mistura", c, new Vals().set("uGan", luz), true);
        RenderSystem.disableScissor();
    }

    // ---------- the faces a cut has just opened: white hot, cooling (the page's uAceso) ----------

    // Where blocks that vanish were cut by him. a null: anywhere within S of the line; else only in the blade's own plane.
    private record Area(double t0, double fim, Vec3 o, Vec3 d, Vec3 n, double S, double alc, double meia, int cor, int dono) {
        boolean tem(double t, Vec3 p) {
            if (t < t0 - .2 || t > fim) {
                return false;
            }
            Vec3 r = p.subtract(o);
            if (d == null) {
                return r.lengthSqr() < S * S;
            }
            double al = r.dot(d);
            if (al < -4 || al > alc + 6) {
                return false;
            }
            return n == null ? r.subtract(d.scale(al)).lengthSqr() < S * S * 2 : Math.abs(r.dot(n)) < meia && r.subtract(d.scale(al)).lengthSqr() < S * S;
        }
    }

    private record Vaga(BlockPos pos, double t, int cor, int dono) {
    }

    private static final int FACES = 6000;
    private static final double ESFRIA = 3.2;
    private static final List<Area> AREAS = new ArrayList<>();
    private static final ArrayDeque<Vaga> VAGAS = new ArrayDeque<>();
    private static Mesh brasas;
    private static final float[] fPos = new float[FACES * 12], fLado = new float[FACES * 12], fHora = new float[FACES * 8];
    private static int faces, proxima;
    private static Vec3 fAncora = Vec3.ZERO;
    private static double fEpoca, fUltima = -99;
    // whose the newest of them are (they are drawn all at once)
    private static int fDono;

    private static int sukuna() {
        return UltCena.donoDe(AtoAberta.class, AtoFlecha.class, AtoFlechaDivina.class);
    }

    private static void areas(Vec3 o, Vec3 d, Vec3 a, double S, double vel, double alc, boolean mundo) {
        double t = agora();
        AREAS.add(new Area(t, t + alc / vel + (mundo ? 3 : .8), o, d, a.cross(d).normalize(), S * 1.15 + 1, alc, mundo ? 2.4 : 1.9, 0, sukuna()));
    }

    // The same for Madara's Susanoo: the stone it opens is born gold.
    static void ouro(Vec3 o, Vec3 d, Vec3 a, double S, double vel, double alc, int dono) {
        double t = agora();
        AREAS.add(new Area(t, t + alc / vel + .8, o, d, a.cross(d).normalize(), S * 1.15 + 1, alc, 2.4, 3, dono));
    }

    // Blocks that vanish within r of c in the next seconds are his cuts' too.
    public static void corta(Vec3 c, double r, double segundos) {
        double t = agora();
        AREAS.add(new Area(t, t + segundos, c, null, null, r, 0, 0, 0, sukuna()));
    }

    // The same for someone else's cuts, in their colour (corte_brasa: 1 the moon's gold, 2 the awakened moon's lilac, 3 Madara's gold): within r
    // of c, or of the line that runs alc blocks from c along d.
    static void quente(Vec3 c, Vec3 d, double r, double alc, double segundos, int cor, int dono) {
        double t = agora();
        AREAS.add(new Area(t, t + segundos, c, d, null, r / (d == null ? 1 : 1.414), alc, 0, cor, dono));
    }

    // A block changed (ClientLevelCutMixin): is it one he cut?
    public static void sumiu(ClientLevel level, BlockPos pos, BlockState agoraE) {
        if (AREAS.isEmpty() || agoraE.canOcclude() || VAGAS.size() > 9000) {
            return;
        }
        double t = agora();
        Vec3 p = Vec3.atCenterOf(pos);
        var player = Minecraft.getInstance().player;
        if (player == null || player.distanceToSqr(p) > 96 * 96 || !level.getBlockState(pos).canOcclude()) {
            return;
        }
        for (Area a : AREAS) {
            if (a.tem(t, p)) {
                VAGAS.add(new Vaga(pos.immutable(), t, a.cor, a.dono));
                return;
            }
        }
    }

    private static void abre(ClientLevel level, double t) {
        if (VAGAS.isEmpty()) {
            return;
        }
        if (faces == 0 || t - fUltima > ESFRIA) {
            faces = proxima = 0;
            fAncora = Vec3.atLowerCornerOf(VAGAS.peek().pos);
            fEpoca = t - 1;
        }
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        boolean novas = false;
        for (int i = 0; i < 2500 && !VAGAS.isEmpty(); i++) {
            // a moment later, when its neighbours that go with it are gone too
            if (t - VAGAS.peek().t < .06) {
                break;
            }
            Vaga g = VAGAS.poll();
            if (level.getBlockState(g.pos).canOcclude()) {
                continue;
            }
            for (Direction d : Direction.values()) {
                m.setWithOffset(g.pos, d);
                if (!level.getBlockState(m).canOcclude()) {
                    continue;
                }
                // the face of the neighbour that looks into the hole
                double cx = g.pos.getX() + .5 + d.getStepX() * .5 - fAncora.x, cy = g.pos.getY() + .5 + d.getStepY() * .5 - fAncora.y, cz = g.pos.getZ() + .5 + d.getStepZ() * .5 - fAncora.z;
                double ux = d.getStepX() == 0 ? .5 : 0, uz = d.getStepX() == 0 ? 0 : .5, vy = d.getStepY() == 0 ? .5 : 0, vz = d.getStepY() == 0 ? 0 : .5;
                int o = proxima * 12;
                for (int k = 0; k < 4; k++) {
                    int su = k == 0 || k == 3 ? -1 : 1, sv = k < 2 ? -1 : 1;
                    fPos[o + k * 3] = (float) (cx + ux * su);
                    fPos[o + k * 3 + 1] = (float) (cy + vy * sv);
                    fPos[o + k * 3 + 2] = (float) (cz + uz * su + vz * sv);
                    fLado[o + k * 3] = -d.getStepX();
                    fLado[o + k * 3 + 1] = -d.getStepY();
                    fLado[o + k * 3 + 2] = -d.getStepZ();
                    fHora[(proxima * 4 + k) * 2] = (float) (g.t - fEpoca);
                    fHora[(proxima * 4 + k) * 2 + 1] = g.cor;
                }
                fDono = g.dono;
                proxima = (proxima + 1) % FACES;
                faces = Math.min(FACES, faces + 1);
                novas = true;
            }
        }
        if (novas) {
            fUltima = t;
            if (brasas == null) {
                int[] ix = new int[FACES * 6];
                for (int i = 0; i < FACES; i++) {
                    int b = i * 4, q = i * 6;
                    ix[q] = b;
                    ix[q + 1] = b + 1;
                    ix[q + 2] = ix[q + 3] = b + 2;
                    ix[q + 4] = b + 3;
                    ix[q + 5] = b;
                }
                brasas = new Mesh(ix).data(0, 3, fPos).data(3, 3, fLado).data(4, 2, fHora);
            }
            brasas.change(0, faces * 12);
            brasas.change(3, faces * 12);
            brasas.change(4, faces * 8);
            brasas.usa = faces * 6;
        }
    }

    private static final Vals BRASA = new Vals();

    private static void brasas(double t, Vec3 cam, Vals c) {
        AREAS.removeIf(a -> t > a.fim || t < a.t0 - 60);
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            abre(level, t);
        }
        if (faces == 0) {
            return;
        }
        if (t - fUltima > ESFRIA || t < fUltima - 60) {
            faces = proxima = 0;
            return;
        }
        olho(BRASA, fAncora, cam);
        BRASA.set("uK", (float) (t - fEpoca));
        UltCena.afunda(fDono);
        UltGl.mesh("corte_brasa", brasas, 0, UltGl.ALFA, c, BRASA);
    }

    // ---------- the screen ----------

    static void dobra(Vec3 p, double raio, double forca, int modo, double idade) {
        ScreenFx.holdWarp(p, (float) raio, (float) forca, modo, new Vec3(0, 1, 0), (float) idade);
    }

    private record Baque(double t0, Vec3 p, double raio, double forca, double dura) {
    }

    private static final List<Baque> BAQUES = new ArrayList<>();

    // The air rings where a cut goes into someone. quadros: 0 none, 1 one white frame, 2 white then black, 3 two
    // white then black. k, solta: the page's
    // camera shake (its size in blocks and how fast it dies).
    public static void baque(Vec3 p, double raio, double forca, int quadros, double k, double solta) {
        BAQUES.add(new Baque(agora(), p, raio, forca, raio > 6.5 ? .5 : raio > 4 ? .35 : .22));
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        if (quadros > 0 && cam.distanceToSqr(p) < 40 * 40) {
            ScreenFx.impactFrame(quadros == 1 ? new int[] {0} : quadros == 2 ? new int[] {0, 2} : new int[] {0, 0, 2}, 1, 0xFFFFFF, p, 0);
        }
        treme(p, k, solta);
    }

    public static void treme(Vec3 p, double k, double solta) {
        double d = Math.sqrt(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p)), perto = 1 - su((d - 12) / 50);
        if (k * perto > .002) {
            com.starkinhon.battlegroundsmod.client.ScreenShake.start((float) (k * 4.2 * perto), (int) Math.max(3, Math.round(56 / solta)));
        }
    }

    private record Hora(double t, Runnable faz) {
    }

    private static final List<Hora> AGENDA = new ArrayList<>();

    // Something of a move that comes a moment later (seconds).
    public static void depois(double segundos, Runnable faz) {
        AGENDA.add(new Hora(agora() + segundos, faz));
    }

    // The World Cutting Slash opens the clouds too (Fresta).
    public static void fresta(Vec3 o, Vec3 d, double vel) {
        Fresta.abre(o, d, vel);
    }

    // ---------- the frame ----------

    public static boolean active() {
        return !LAMINAS.isEmpty() || !FINOS.vivos.isEmpty() || !LEVES.vivos.isEmpty() || !POEIRAS.isEmpty() || !BAQUES.isEmpty() || segurando() || faces > 0 || !VAGAS.isEmpty()
                || !AREAS.isEmpty() || !AGENDA.isEmpty();
    }

    public static void clear() {
        LAMINAS.clear();
        FINOS.vivos.clear();
        LEVES.vivos.clear();
        POEIRAS.clear();
        BAQUES.clear();
        AREAS.clear();
        VAGAS.clear();
        AGENDA.clear();
        Fresta.clear();
        faces = proxima = palavras = 0;
    }

    // Positions of one thing are kept near where it was born: the eye and the view as seen from there.
    private static final Matrix4f VISTA = new Matrix4f(), PROJ = new Matrix4f();

    // What every piece of this frame shares: the lens and the clock.
    static Vals prepara(double t) {
        VISTA.set(RenderSystem.getModelViewMatrix());
        PROJ.set(RenderSystem.getProjectionMatrix());
        return new Vals().mat("projectionMatrix", PROJ).mat("uIP", new Matrix4f(PROJ).invert()).set("uT", (float) (t % 1800));
    }

    static void olho(Vals v, Vec3 ancora, Vec3 cam) {
        float x = (float) (cam.x - ancora.x), y = (float) (cam.y - ancora.y), z = (float) (cam.z - ancora.z);
        Matrix4f m = new Matrix4f(VISTA).translate(-x, -y, -z);
        v.set("uCam", x, y, z).mat("viewMatrix", m).mat("uIV", new Matrix4f(m).invert());
    }

    private static Vals junta(Vals c, Vals v) {
        return new Vals().set("uVS", v.all("uVS")).set("viewMatrix", v.all("viewMatrix")).set("projectionMatrix", c.all("projectionMatrix"));
    }

    // FxWorld, at the end of the level, with the model view set to the camera's turn.
    public static void render(Vec3 cam) {
        if (!active()) {
            return;
        }
        double t = agora();
        for (Hora h : List.copyOf(AGENDA)) {
            if (t >= h.t) {
                AGENDA.remove(h);
                h.faz.run();
            }
        }
        if (!on() || UltCena.coberto()) {
            LAMINAS.removeIf(l -> t - l.t0 > l.fim());
            FINOS.vivos.removeIf(r -> t > r.fim());
            LEVES.vivos.removeIf(r -> t > r.fim());
            POEIRAS.clear();
            BAQUES.clear();
            VAGAS.clear();
            faces = 0;
            if (!on()) {
                return;
            }
        }
        Vals c = prepara(t);
        UltGl.begin();
        try {
            brasas(t, cam, c);
            UltCena.afunda(sukuna());
            for (Iterator<Lamina> it = LAMINAS.iterator(); it.hasNext();) {
                Lamina l = it.next();
                if (t - l.t0 > l.fim() || t < l.t0 - 60) {
                    it.remove();
                } else {
                    desenha(l, t, cam, c);
                }
            }
            FINOS.desenha(t, cam, c);
            LEVES.desenha(t, cam, c);
            if (segurando()) {
                naMao(t, cam, c);
            }
            poeiras(t, cam, c);
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.error("Sukuna's ink failed to draw", e);
            clear();
            UltGl.falhou();
        } finally {
            UltGl.end();
        }
        BAQUES.removeIf(b -> t - b.t0 > b.dura || t < b.t0 - 60);
        for (Baque b : BAQUES) {
            double q = t - b.t0;
            dobra(b.p, b.raio, b.forca * .6 * (1 - q / b.dura), 0, q);
        }
    }

    // ---------- the shapes ----------

    interface Ponto {
        float[] em(double a, double b);
    }

    static Mesh grade(int ns, int nc, Ponto f) {
        float[] p = new float[(ns + 1) * (nc + 1) * 3];
        int[] ix = new int[ns * nc * 6];
        int q = 0, L = nc + 1;
        for (int i = 0; i <= ns; i++) {
            for (int j = 0; j <= nc; j++) {
                System.arraycopy(f.em(i / (double) ns, j / (double) nc), 0, p, (i * L + j) * 3, 3);
            }
        }
        for (int i = 0; i < ns; i++) {
            for (int j = 0; j < nc; j++) {
                int a = i * L + j;
                for (int x : new int[] {a, a + L, a + 1, a + 1, a + L, a + L + 1}) {
                    ix[q++] = x;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static Mesh forma(String nome) {
        return FORMAS.computeIfAbsent(nome, k -> switch (k) {
            case "foice" -> grade(96, 14, (a, b) -> {
                double s = a * 2 - 1;
                return new float[] {(float) (s * (1.35 - .35 * Math.abs(s))), (float) (b * Math.PI * 2), 0};
            });
            case "foiceL" -> grade(44, 6, (a, b) -> new float[] {(float) (a * 2 - 1), (float) (b * Math.PI * 2), 0});
            // two sheets in one: the second half of the rows is the other side
            case "rastro" -> grade(81, 24, (a, b) -> {
                int i = (int) Math.round(a * 81);
                return new float[] {i <= 40 ? i / 20f - 1 : (i - 41) / 20f - 1, (float) b, i <= 40 ? -1 : 1};
            });
            default -> grade(32, 9, (a, b) -> new float[] {(float) (a * 2 - 1), (float) b, 1});
        });
    }

    // The blade's chips: each its own shape, moment and spin (attributes per point).
    private static Mesh lascas(int n, int qual) {
        return FORMAS.computeIfAbsent("lasca" + n + "/" + qual, k -> cacos(n, 700 + qual * 41, 3));
    }

    private static Mesh farpas(int n, int semente) {
        return cacos(n, semente, 0);
    }

    // seg 3: with the second set of numbers (aB), as golpes/lamina.js; 0: as golpes/riscos.js.
    private static Mesh cacos(int n, int semente, int seg) {
        Sorte r = new Sorte(semente);
        List<float[]> p = new ArrayList<>();
        List<Integer> ix = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int lados = seg == 3 ? 3 + (int) (r.d() * 3) : 3 + i % 3, o = p.size();
            float a0, a1, a2, a3;
            if (seg == 3) {
                a0 = r.f() * 2 - 1;
                a1 = (float) Math.pow(r.d(), .7);
            } else {
                a0 = r.f();
                a1 = r.f();
            }
            a2 = r.f();
            a3 = r.f();
            float[] b = seg == 3 ? new float[] {r.f(), r.f(), r.f(), r.f()} : new float[4];
            double g0 = r.d() * 6.28;
            p.add(new float[] {0, 0, 0, a0, a1, a2, a3, 1, 0, b[0], b[1], b[2], b[3]});
            for (int j = 0; j < lados; j++) {
                double g = g0 + (j + (r.d() - .5) * .7) / lados * 6.283, R = .55 + .75 * r.d();
                p.add(new float[] {(float) (Math.cos(g) * R), (float) (Math.sin(g) * R), 0, a0, a1, a2, a3, 0, 0, b[0], b[1], b[2], b[3]});
            }
            for (int j = 0; j < lados; j++) {
                ix.add(o);
                ix.add(o + 1 + j);
                ix.add(o + 1 + (j + 1) % lados);
            }
        }
        Mesh m = new Mesh(ix.stream().mapToInt(Integer::intValue).toArray()).data(0, 3, coluna(p, 0, 3)).data(3, 4, coluna(p, 3, 4)).data(4, 2, coluna(p, 7, 2));
        return seg == 3 ? m.data(5, 4, coluna(p, 9, 4)) : m;
    }

    static float[] coluna(List<float[]> p, int de, int n) {
        float[] o = new float[p.size() * n];
        for (int i = 0; i < p.size(); i++) {
            System.arraycopy(p.get(i), de, o, i * n, n);
        }
        return o;
    }
}
