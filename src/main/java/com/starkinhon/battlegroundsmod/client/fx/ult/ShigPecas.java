// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.DoubleSupplier;

import org.joml.Matrix4f;

import com.starkinhon.battlegroundsmod.client.fx.Warm;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// The pieces of Shigaraki's remake (forja/shigaraki-remake/site/golpes: carne.js, energia.js, poder.js, maos.js), with the page's
// own numbers: loose plates, puffs of dust, threads of air, embers, the ball of fire and its blast, tongues of fire, lightning,
// ice, the cord of the stolen power and his hands. Each one is a small mesh drawn once with one copy per plate, puff or thread;
// everything it does in time happens on the card, so it is sent once and never touched again. Who puts them together: ShigPele.
final class ShigPecas {
    static final double PI2 = Math.PI * 2;

    private ShigPecas() {
    }

    static float ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    // One thing to draw, alive between ini and fim (seconds of its scene).
    static class Peca {
        final String shader;
        final Mesh malha;
        final int copias, modo;
        final Vals v = new Vals();
        double ini = -1e9, fim = 1e9;
        boolean some;

        Peca(String shader, Mesh malha, int copias, int modo) {
            this.shader = shader;
            this.malha = malha;
            this.copias = copias;
            this.modo = modo;
        }

        void desenha(double t, Vals cena) {
            if (some || t <= ini || t >= fim) {
                return;
            }
            v.set("uK", (float) t);
            UltGl.mesh(shader, malha, copias, modo, cena, v);
        }

        void solta() {
            malha.free();
        }

        Peca vive(List<float[]> l, int hora, int dura) {
            ini = 1e9;
            fim = -1e9;
            for (float[] r : l) {
                ini = Math.min(ini, r[hora]);
                fim = Math.max(fim, r[hora] + r[dura]);
            }
            return this;
        }
    }

    private static float[] c(List<float[]> l, int de, int n) {
        return Tinta.coluna(l, de, n);
    }

    // ---------- plates ---------- {x, y, z, seed, vx, vy, vz, when, how long, size, how it falls}

    static final float[] SECO1 = {.42f, .385f, .38f}, SECO2 = {.80f, .755f, .715f}, TERRA1 = {.36f, .27f, .18f}, TERRA2 = {.66f, .54f, .36f};

    static float[] placa(Vec3 p, double vx, double vy, double vz, double t, double dura, double g, double cai) {
        return new float[] {(float) p.x, (float) p.y, (float) p.z, 0, (float) vx, (float) vy, (float) vz, (float) t, (float) dura, (float) g, (float) cai};
    }

    static Peca placas(List<float[]> l, int sem, float acende, float[] t1, float[] t2) {
        for (int i = 0; i < l.size(); i++) {
            l.get(i)[3] = ha(i * 1.71 + sem + 3);
        }
        Peca p = new Peca("shig_placa", UltGl.cube().each(3, 4, c(l, 0, 4)).each(5, 4, c(l, 4, 4)).each(4, 3, c(l, 8, 3)), l.size(), UltGl.SOLIDA);
        p.v.set("uAcende", acende).set("uT1", t1).set("uT2", t2);
        return p.vive(l, 7, 8);
    }

    // ---------- puffs of dust ---------- {x, y, z, seed, vx, vy, vz, when, how long, size}

    static final float[] POEIRA1 = {.80f, .735f, .655f}, POEIRA2 = {.575f, .515f, .475f};

    static float[] fumo(Vec3 p, double vx, double vy, double vz, double t, double dura, double R) {
        return new float[] {(float) p.x, (float) p.y, (float) p.z, 0, (float) vx, (float) vy, (float) vz, (float) t, (float) dura, (float) R};
    }

    static Peca fumos(List<float[]> l, int sem, float[] claro, float[] escuro) {
        for (int i = 0; i < l.size(); i++) {
            l.get(i)[3] = ha(i * 1.31 + sem + 7);
        }
        // the page's balls have 2,000 triangles each; this many hold the same outline
        int det = l.size() > 90 ? 4 : 6;
        Peca p = new Peca("shig_fumo", UltGl.ball(det, false).each(3, 4, c(l, 0, 4)).each(5, 4, c(l, 4, 4)).each(4, 2, c(l, 8, 2)), l.size(), UltGl.SOLIDA);
        p.v.set("uCl", claro).set("uEs", escuro);
        return p.vive(l, 7, 8);
    }

    // ---------- threads ---------- {ax, ay, az, seed, bx, by, bz, turn, when, how long, length, thickness}

    static float[] fio(Vec3 a, Vec3 b, double giro, double t, double dura, double comp, double g) {
        return new float[] {(float) a.x, (float) a.y, (float) a.z, 0, (float) b.x, (float) b.y, (float) b.z, (float) giro, (float) t, (float) dura, (float) comp, (float) g};
    }

    static Peca fios(List<float[]> l, int sem, int pal, boolean presa) {
        for (int i = 0; i < l.size(); i++) {
            l.get(i)[3] = ha(i * 1.37 + sem + 2);
        }
        Peca p = new Peca("shig_fio", tubo(26, 6).each(3, 4, c(l, 0, 4)).each(5, 4, c(l, 4, 4)).each(4, 4, c(l, 8, 4)), l.size(), UltGl.SOLIDA);
        p.v.set("uPal", pal).set("uPresa", presa ? 1 : 0).set("uFrio", 0).set("uAlvo", 0, 0, 0);
        return p.vive(l, 8, 9);
    }

    // ---------- embers ---------- {x, y, z, seed, vx, vy, vz, when, how long, size, drift}

    static Peca brasas(List<float[]> l, int sem, int pal, float sobe, boolean fica) {
        for (int i = 0; i < l.size(); i++) {
            l.get(i)[3] = ha(i * 2.11 + sem + 5);
        }
        Peca p = new Peca("shig_brasa", octaedro().each(3, 4, c(l, 0, 4)).each(5, 4, c(l, 4, 4)).each(4, 3, c(l, 8, 3)), l.size(), UltGl.SOLIDA);
        p.v.set("uPal", pal).set("uSobe", sobe).set("uFica", fica ? 1 : 0);
        return p.vive(l, 7, 8);
    }

    // ---------- the blast ---------- {x, y, z, when, size, how long, seed, 0, how flat}

    static Peca estouros(List<float[]> l, int pal, int det) {
        for (int i = 0; i < l.size(); i++) {
            if (l.get(i)[6] == 0) {
                l.get(i)[6] = ha(i + 3.3);
            }
        }
        Peca p = new Peca("shig_estouro", UltGl.ball(det, false).each(6, 4, c(l, 0, 4)).each(7, 4, c(l, 4, 4)).each(8, 1, c(l, 8, 1)), l.size(), UltGl.SOLIDA);
        p.v.set("uPal", pal);
        return p.vive(l, 3, 5);
    }

    static float[] estouro(Vec3 p, double t, double R, double dura, double sem) {
        return new float[] {(float) p.x, (float) p.y, (float) p.z, (float) t, (float) R, (float) dura, (float) sem, 0, 1};
    }

    // ---------- holes ---------- {x, y, z, when, size, how long, seed}

    static Peca furos(List<float[]> l) {
        Peca p = new Peca("shig_furo", UltGl.quad().molda(q -> {
            q[2] = q[1];
            q[1] = 0;
        }).each(3, 4, c(l, 0, 4)).each(5, 3, c(l, 4, 3)), l.size(), UltGl.SOLIDA);
        return p.vive(l, 3, 5);
    }

    // ---------- tongues of fire, one fire for everybody that burns ----------

    private static final Mesh[] FOGOS = new Mesh[4];

    // raio: 0 around a body, 1 to 3 the blast's rings
    static void linguas(int raio, double t, double x, double y, double z, double tam, double forca, Vals cena) {
        if (forca <= .01) {
            return;
        }
        int n = raio == 0 ? 60 : 46;
        if (FOGOS[raio] == null) {
            Sorte r = new Sorte(61 + raio * 7);
            double R0 = new double[] {.30, 1.2, 2.2, 3}[raio];
            List<float[]> l = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                double a = r.d() * PI2, h = Math.pow(r.d(), .8) * 1.65, R = R0 * (h > 1.4 ? .8 : 1) * (.9 + .3 * r.d());
                l.add(new float[] {(float) (Math.cos(a) * R * 1.2), (float) h, (float) (Math.sin(a) * R * .85), r.f(), .05f + .075f * r.f(), .32f + .5f * r.f(), 1.1f + .9f * r.f(), 0});
            }
            FOGOS[raio] = tubo(9, 7).each(3, 4, c(l, 0, 4)).each(5, 4, c(l, 4, 4));
        }
        UltGl.mesh("shig_lingua", FOGOS[raio], n, UltGl.SOLIDA, cena,
                new Vals().set("uK", (float) (t % 600)).set("uForca", (float) forca).set("uTam", (float) tam).set("uAlvo", (float) x, (float) y, (float) z).set("uPal", 7));
    }

    // ---------- ice ---------- {x, y, z, seed, dx, dy, dz, height, radius, when, until, how it floats}

    static float[] cristal(Vec3 p, double dx, double dy, double dz, double h, double r, double t, double sai, double boia) {
        return new float[] {(float) p.x, (float) p.y, (float) p.z, 0, (float) dx, (float) dy, (float) dz, (float) h, (float) r, (float) t, (float) sai, (float) boia};
    }

    static Peca cristais(List<float[]> l, int sem, boolean vidro) {
        for (int i = 0; i < l.size(); i++) {
            l.get(i)[3] = ha(i * 1.93 + sem + 1);
        }
        double[][] A = {{.55, 0}, {1, .10}, {.86, .66}, {0, 1}};
        List<float[]> p = new ArrayList<>();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) {
                float[] a = canto(A[i], j), b = canto(A[i + 1], j), e = canto(A[i], j + 1), d = canto(A[i + 1], j + 1);
                java.util.Collections.addAll(p, a, b, e, e, b, d);
            }
        }
        int[] ix = new int[p.size()];
        for (int i = 0; i < ix.length; i++) {
            ix[i] = i;
        }
        Peca q = new Peca("shig_cristal", new Mesh(ix).data(0, 3, c(p, 0, 3)).each(3, 4, c(l, 0, 4)).each(5, 4, c(l, 4, 4)).each(4, 4, c(l, 8, 4)), l.size(),
                vidro ? UltGl.ALFA : UltGl.SOLIDA);
        q.v.set("uGiro", 0).set("uForca", 9).set("uAlvo", 0, 0, 0).set("uAlfa", vidro ? 1 : 0).set("uPal", 9);
        return q;
    }

    private static float[] canto(double[] a, int j) {
        double g = j / 6.0 * PI2;
        return new float[] {(float) (Math.cos(g) * a[0]), (float) a[1], (float) (Math.sin(g) * a[0])};
    }

    private static Peca geada;

    // The ice somebody with it wears (one for everybody).
    static void auraGelo(double t, double x, double y, double z, double forca, Vals cena) {
        if (forca <= .01) {
            return;
        }
        if (geada == null) {
            Sorte r = new Sorte(23);
            List<float[]> l = new ArrayList<>();
            for (int i = 0; i < 16; i++) {
                double a = i / 16.0 * PI2 + r.d() * .3, R = .42 + .16 * r.d();
                l.add(cristal(new Vec3(Math.cos(a) * R, 0, Math.sin(a) * R), Math.cos(a) * .5, 1, Math.sin(a) * .5, .22 + .34 * r.d(), .05 + .05 * r.d(), -9, 1e6, 0));
            }
            for (int i = 0; i < 26; i++) {
                double a = r.d() * PI2, h = .5 + 1.35 * r.d(), R = .46 + .24 * r.d();
                l.add(cristal(new Vec3(Math.cos(a) * R, h, Math.sin(a) * R), (r.d() - .5) * .8, 1, (r.d() - .5) * .8, .10 + .20 * r.d(), .022 + .035 * r.d(), -9, 1e6, .05));
            }
            geada = cristais(l, 40, false);
        }
        geada.v.set("uForca", (float) forca).set("uGiro", (float) (t * .5 % PI2)).set("uAlvo", (float) x, (float) y, (float) z);
        geada.desenha(t % 600, cena);
    }

    // ---------- lightning ----------

    record Traco(Vec3[] pts, double g, boolean cheio) {
    }

    // Broken lines, sent again only when their shape changes (twelve times a second).
    static final class Raios {
        private static final int N = 1100;
        private final float[] p = new float[N * 12], a = new float[N * 12], s = new float[N * 12], x = new float[N * 12];
        private final Mesh malha;
        private int cheios;

        Raios() {
            int[] ix = new int[N * 6];
            for (int i = 0; i < N; i++) {
                int b = i * 4, q = i * 6;
                ix[q] = b;
                ix[q + 1] = b + 1;
                ix[q + 2] = b + 2;
                ix[q + 3] = b + 1;
                ix[q + 4] = b + 3;
                ix[q + 5] = b + 2;
            }
            malha = new Mesh(ix).data(0, 3, p).data(3, 3, a).data(4, 3, s).data(5, 3, x);
        }

        void muda(List<Traco> l) {
            int q = 0;
            for (Traco f : l) {
                int n = f.pts.length;
                for (int i = 0; i < n - 1 && q < N; i++, q++) {
                    ponto(f, i, q * 4);
                    ponto(f, i + 1, q * 4 + 2);
                }
            }
            cheios = q;
            malha.usa = q * 6;
            for (int loc : new int[] {0, 3, 4, 5}) {
                malha.change(loc, q * 12);
            }
        }

        private void ponto(Traco f, int i, int em) {
            int n = f.pts.length;
            double u = i / (double) (n - 1), g = f.g * (f.cheio ? 1 - .35 * u : Math.pow(Math.max(Math.sin(Math.PI * Math.min(1, u * .8 + .2)), 0), .7)) * (i == n - 1 || !f.cheio && i == 0 ? 0 : 1);
            Vec3 P0 = f.pts[Math.max(0, i - 1)], P1 = f.pts[i], P2 = f.pts[Math.min(n - 1, i + 1)];
            for (int j = 0; j < 2; j++) {
                int k = (em + j) * 3;
                poe(p, k, P1.x, P1.y, P1.z);
                poe(a, k, P0.x, P0.y, P0.z);
                poe(s, k, P2.x, P2.y, P2.z);
                poe(x, k, j == 1 ? 1 : -1, g, u);
            }
        }

        void desenha(Vals cena) {
            if (cheios > 0) {
                UltGl.mesh("shig_raio", malha, 0, UltGl.SOLIDA, cena, new Vals().set("uPal", 8));
            }
        }

        void solta() {
            malha.free();
        }
    }

    private static void poe(float[] o, int k, double x, double y, double z) {
        o[k] = (float) x;
        o[k + 1] = (float) y;
        o[k + 2] = (float) z;
    }

    static Vec3[] zig(Sorte r, Vec3 a, Vec3 b, int n, double amp) {
        Vec3 d = b.subtract(a), x = new Vec3(0, 1, 0).cross(d);
        double L = d.length();
        x = x.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : x.normalize();
        Vec3 y = d.cross(x).normalize();
        Vec3[] o = new Vec3[n + 1];
        for (int i = 0; i <= n; i++) {
            boolean meio = i > 0 && i < n;
            double u = Tinta.cl((i + (meio ? (r.d() - .5) * .7 : 0)) / n), k = meio ? amp * L * Math.pow(Math.sin(Math.PI * u), .6) : 0;
            o[i] = a.add(d.scale(u)).add(x.scale((r.d() - .5) * 2 * k)).add(y.scale((r.d() - .5) * 2 * k));
        }
        return o;
    }

    // Sparks held on a body: a few at a time, always somewhere new. larg, alt: how it compares with a person.
    static void faiscas(List<Traco> l, double t, Vec3 p, double larg, double alt, double f, int n, int sem) {
        Sorte r = new Sorte((int) Math.floor(t * 12) * 131 + sem * 977 + 5);
        for (int i = 0; i < n; i++) {
            double q = r.d();
            Vec3 a = pele(r), d = new Vec3(r.d() - .5, r.d() - .4, r.d() - .5).normalize().scale(.25 + .5 * r.d());
            double g = .018 + .03 * r.d() * r.d();
            if (q > f) {
                continue;
            }
            a = new Vec3(a.x * 1.12 * larg, a.y * 1.12 * alt - .1, a.z * 1.12 * larg).add(p);
            Vec3[] pts = zig(r, a, a.add(d), 5, .22);
            l.add(new Traco(pts, g, false));
            if (r.d() < .4) {
                l.add(new Traco(zig(r, pts[2], pts[2].add(new Vec3(r.d() - .5, r.d() - .5, r.d() - .5).scale(.5)), 3, .2), g * .6, false));
            }
        }
    }

    private static final double[][] CAIXAS = {{0, 1.64, 0, .25, .25, .25, 1.6}, {0, 1.05, 0, .24, .36, .13, 2}, {-.35, 1.05, 0, .11, .36, .12, 1}, {.35, 1.05, 0, .11, .36, .12, 1},
            {-.12, .35, 0, .12, .35, .12, 1.1}, {.12, .35, 0, .12, .35, .12, 1.1}};

    // A point drawn on the skin of somebody standing at the origin.
    static Vec3 pele(Sorte r) {
        double k = r.d() * 7.8;
        int i = 0;
        while (i < 5 && (k -= CAIXAS[i][6]) > 0) {
            i++;
        }
        double[] c = CAIXAS[i], q = new double[3];
        int f = (int) Math.floor(r.d() * 6);
        q[0] = r.d() * 2 - 1;
        q[1] = r.d() * 2 - 1;
        q[2] = r.d() * 2 - 1;
        q[f % 3] = f > 2 ? 1 : -1;
        return new Vec3(c[0] + q[0] * c[3], c[1] + q[1] * c[4], c[2] + q[2] * c[5]);
    }

    static Vec3 un(Sorte r) {
        double a = r.d() * PI2, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return new Vec3(Math.cos(a) * q, y, Math.sin(a) * q);
    }

    // ---------- the cord ----------

    private static Mesh cordao;

    static void cordao(double t, Vec3 a, Vec3 b, double abre, double fecha, int pal, Vals cena) {
        if (abre <= .01 || fecha >= .99) {
            return;
        }
        if (cordao == null) {
            Sorte r = new Sorte(97);
            float[] l = new float[32];
            for (int i = 0; i < 8; i++) {
                l[i * 4] = (float) (i / 8.0 * 6.283 + r.d());
                l[i * 4 + 1] = i < 3 ? .05f + .03f * r.f() : .11f + .10f * r.f();
                l[i * 4 + 2] = i < 3 ? .055f + .02f * r.f() : .014f + .018f * r.f();
                l[i * 4 + 3] = r.f();
            }
            cordao = tubo(70, 7).each(3, 4, l);
        }
        UltGl.mesh("shig_cordao", cordao, 8, UltGl.SOLIDA, cena, new Vals().set("uK", (float) (t % 600)).set("uAbre", (float) abre).set("uFecha", (float) fecha)
                .set("uDuro", pal == 8 ? 1 : 0).set("uIn", (float) a.x, (float) a.y, (float) a.z).set("uFi", (float) b.x, (float) b.y, (float) b.z).set("uPal", pal));
    }

    // ---------- the ball of fire ----------

    private static Mesh bola, cauda;
    private static final float[] BO = new float[4], BD = new float[4], BS = new float[4];

    static void bola(Vec3 p, double raio, Vec3 dir, double comp, double gira, double calor, Vals cena) {
        if (raio < .01) {
            return;
        }
        if (bola == null) {
            bola = UltGl.ball(5, false).molda(q -> {
                q[0] *= 1.03f;
                q[1] *= 1.03f;
                q[2] *= 1.03f;
            }).each(6, 4, BO).each(7, 4, BD).each(8, 4, BS);
            cauda = tubo(26, 12).each(6, 4, BO).each(7, 4, BD).each(8, 4, BS);
        }
        poe(BO, 0, p.x, p.y, p.z);
        BO[3] = (float) raio;
        poe(BD, 0, dir.x, dir.y, dir.z);
        BD[3] = (float) comp;
        poe(BS, 0, .37, gira, calor);
        BS[3] = 1;
        for (Mesh m : new Mesh[] {bola, cauda}) {
            m.change(6, 4);
            m.change(7, 4);
            m.change(8, 4);
        }
        Vals v = new Vals().set("uPal", 7).set("uCau", .15f, .94f).set("uEst", 0).set("uFora", 1.7f).set("uDentro", 0);
        UltGl.mesh("shig_cauda", cauda, 1, UltGl.SOLIDA, cena, v);
        UltGl.mesh("shig_bola", bola, 1, UltGl.ALFA, cena, v);
    }

    // ---------- his hands ---------- X to the side, Y the back of it, Z to the fingers

    static final class Forma {
        private float[] pos = new float[1 << 11], nrm = new float[1 << 11], q = new float[1 << 12];
        private int[] idx = new int[1 << 13];
        int nv, ni;

        private void vert(double x, double y, double z, double nx, double ny, double nz, double a, double b, double c, double d) {
            if (nv * 4 + 4 > q.length) {
                pos = java.util.Arrays.copyOf(pos, pos.length * 2);
                nrm = java.util.Arrays.copyOf(nrm, nrm.length * 2);
                q = java.util.Arrays.copyOf(q, q.length * 2);
            }
            if (nv * 3 + 3 > pos.length) {
                pos = java.util.Arrays.copyOf(pos, pos.length * 2);
                nrm = java.util.Arrays.copyOf(nrm, nrm.length * 2);
            }
            poe(pos, nv * 3, x, y, z);
            poe(nrm, nv * 3, nx, ny, nz);
            poe(q, nv * 4, a, b, c);
            q[nv * 4 + 3] = (float) d;
            nv++;
        }

        private void tri(int a, int b, int c) {
            if (ni + 3 > idx.length) {
                idx = java.util.Arrays.copyOf(idx, idx.length * 2);
            }
            idx[ni++] = a;
            idx[ni++] = b;
            idx[ni++] = c;
        }

        float[] pos() {
            return java.util.Arrays.copyOf(pos, nv * 3);
        }

        float[] nrm() {
            return java.util.Arrays.copyOf(nrm, nv * 3);
        }

        float[] q() {
            return java.util.Arrays.copyOf(q, nv * 4);
        }

        int[] idx() {
            return java.util.Arrays.copyOf(idx, ni);
        }
    }

    // braco: how long the forearm is; fecha: how closed the fingers are (null = drawn); det 1 far, 2 near
    record Jeito(int det, double braco, double longo, Double fecha) {
        static final Jeito LONGE = new Jeito(1, 1, 1, null);
    }

    private static void varre(Forma o, List<Vec3> pts, double[] us, double[] rx, double[] ry, Vec3 ref, int n, DoubleSupplier r, int tipo) {
        int base = o.nv, N = pts.size();
        for (int i = 0; i < N; i++) {
            Vec3 tg = pts.get(Math.min(i + 1, N - 1)).subtract(pts.get(Math.max(i - 1, 0))).normalize(), sd = ref.subtract(tg.scale(ref.dot(tg))).normalize(), up = tg.cross(sd), p = pts.get(i);
            for (int a = 0; a < n; a++) {
                double an = a / (double) n * PI2 + (r.getAsDouble() - .5) * .12, c = Math.cos(an), s = Math.sin(an), j = 1 + (r.getAsDouble() - .5) * .07;
                Vec3 v = p.add(sd.scale(c * rx[i] * j)).add(up.scale(s * ry[i] * j)), m = sd.scale(c * ry[i]).add(up.scale(s * rx[i])).normalize();
                o.vert(v.x, v.y, v.z, m.x, m.y, m.z, us[i], s, c, tipo);
            }
        }
        for (int i = 0; i < N - 1; i++) {
            for (int a = 0; a < n; a++) {
                int b = (a + 1) % n, p0 = base + i * n + a, p1 = base + i * n + b, p2 = p0 + n, p3 = p1 + n;
                o.tri(p0, p1, p2);
                o.tri(p1, p3, p2);
            }
        }
        int e = N - 1, k = o.nv;
        Vec3 tg = pts.get(e).subtract(pts.get(e - 1)).normalize(), v = pts.get(e).add(tg.scale(Math.min(rx[e], ry[e]) * .8));
        o.vert(v.x, v.y, v.z, tg.x, tg.y, tg.z, 1.03, .4, 0, tipo);
        for (int a = 0; a < n; a++) {
            o.tri(base + e * n + (a + 1) % n, k, base + e * n + a);
        }
    }

    private interface Rumo {
        Vec3 em(int s);
    }

    private static Vec3 giro(double y, double q) {
        return new Vec3(Math.sin(y) * Math.cos(q), -Math.sin(q), Math.cos(y) * Math.cos(q));
    }

    private static void dedo(Forma o, Vec3 p0, Rumo dir, double comp, double rad, Vec3 ref, double[] segs, int det, DoubleSupplier r) {
        int k = det > 1 ? 4 : 2, n = 3 * k + 1, q = 1;
        List<Vec3> pts = new ArrayList<>();
        double[] us = new double[n], rx = new double[n], ry = new double[n];
        pts.add(p0);
        rx[0] = rad * 1.12;
        ry[0] = rad;
        Vec3 p = p0, ant = dir.em(0);
        double s0 = 0;
        for (int s = 0; s < 3; s++) {
            Vec3 d = dir.em(s);
            double len = segs[s] * comp;
            for (int i = 1; i <= k; i++, q++) {
                double u = i / (double) k;
                Vec3 dd = det > 1 ? ant.lerp(d, Math.min(1, u * 1.6 + .2)).normalize() : d;
                p = p.add(dd.scale(len / k));
                pts.add(p);
                us[q] = s0 + segs[s] * u;
                double jun = u > .99 && s < 2 ? 1.10 : .90, tap = 1 - (s + u) * .055, ponta = s == 2 && u > .99 ? .74 : 1;
                rx[q] = rad * jun * tap * ponta * (s == 2 && u < .99 ? 1.06 : 1);
                ry[q] = rad * jun * .88 * tap * ponta;
            }
            s0 += segs[s];
            ant = d;
        }
        varre(o, pts, us, rx, ry, ref, det > 1 ? 9 : 6, r, 1);
    }

    static Forma mao(Sorte dado, Jeito j) {
        DoubleSupplier r = dado::d;
        Forma o = new Forma();
        int det = j.det;
        double L = .40 + r.getAsDouble() * .08, W = L * (.86 + r.getAsDouble() * .2), G = L * (.29 + r.getAsDouble() * .08), osso = .92 + r.getAsDouble() * .36, longo = j.longo * (.95 + r.getAsDouble() * .4);
        double fe = j.fecha != null ? j.fecha : Math.pow(r.getAsDouble(), 1.4) * 1.45, abre = .25 + r.getAsDouble() * 1.05, F = L * (1 + r.getAsDouble() * 2.2) * j.braco, bX = (r.getAsDouble() - .5) * F * .3,
                bY = (r.getAsDouble() - .5) * F * .26;
        double[] zs = det > 1 ? new double[] {-F, -F * .8, -F * .6, -F * .4, -F * .2, -.04, L * .16, L * .36, L * .58, L * .78, L * .94} : new double[] {-F, -F * .62, -F * .28, -.02, L * .32, L * .72, L * .95};
        double aW = W * (.33 + r.getAsDouble() * .08), wW = W * (.31 + r.getAsDouble() * .05);
        List<Vec3> pts = new ArrayList<>();
        double[] us = new double[zs.length], rx = new double[zs.length], ry = new double[zs.length];
        for (int i = 0; i < zs.length; i++) {
            double z = zs[i], k = Tinta.cl((z + F) / F), b = z < 0 ? Math.sin(k * Math.PI) : 0;
            pts.add(new Vec3(bX * b, bY * b, z));
            us[i] = (z + F) / (F + L);
            if (z < 0) {
                rx[i] = aW * (1 + .22 * Math.sin(k * Math.PI)) * (1 - k) + wW * k;
                ry[i] = aW * .82 * (1 + .2 * Math.sin(k * Math.PI)) * (1 - k) + wW * .74 * k;
            } else {
                double q = z / L;
                rx[i] = W * (.33 + .20 * Tinta.su(q * 2.2) - .03 * q);
                ry[i] = G * (.62 - .10 * q);
            }
        }
        varre(o, pts, us, rx, ry, new Vec3(1, 0, 0), det > 1 ? 14 : 8, r, 0);
        double[] rel = {.93 + (r.getAsDouble() - .5) * .1, 1, .94 + (r.getAsDouble() - .5) * .1, .72 + (r.getAsDouble() - .5) * .12};
        for (int f = 0; f < 4; f++) {
            double fx = W * (.36 - f * .24) * (.97 + r.getAsDouble() * .06), yaw = fx / W * .45 * abre + (r.getAsDouble() - .5) * .16, c = Math.max(-.15, Math.min(1.7, fe + (r.getAsDouble() - .5) * .5));
            double[] an = {c * (.35 + r.getAsDouble() * .25), c * (.6 + r.getAsDouble() * .3), c * (.45 + r.getAsDouble() * .3)};
            double pt0 = (r.getAsDouble() - .6) * .22;
            dedo(o, new Vec3(fx, .01, L * .90 - Math.abs(fx) * .22), s -> {
                double q = pt0;
                for (int i = 0; i <= s; i++) {
                    q += an[i];
                }
                return giro(yaw, q);
            }, rel[f] * L * 1.04 * longo * (.93 + r.getAsDouble() * .14), G * .42 * (1 - f * .06) * osso, new Vec3(1, 0, 0), new double[] {.45, .31, .24}, det, r);
        }
        double cT = Math.max(0, Math.min(1.4, fe * .8 + (r.getAsDouble() - .5) * .5)), y0 = .75 + r.getAsDouble() * .5, pi0 = .25 + r.getAsDouble() * .2;
        dedo(o, new Vec3(W * .40, -.02, L * .16), s -> giro(y0 - cT * .55 * (s + 1), pi0 + cT * .32 * (s + 1)), L * (.95 + r.getAsDouble() * .25) * longo, G * .48 * osso, new Vec3(.3, 1, 0),
                new double[] {.42, .32, .26}, det, r);
        if (r.getAsDouble() < .5) {
            for (int i = 0; i < o.nv; i++) {
                o.pos[i * 3] *= -1;
                o.nrm[i * 3] *= -1;
            }
            for (int i = 0; i < o.ni; i += 3) {
                int a = o.idx[i + 1];
                o.idx[i + 1] = o.idx[i + 2];
                o.idx[i + 2] = a;
            }
        }
        return o;
    }

    // The hands he makes come out of the ground: some open and closed pairs, each made once. garra: the long ones that hold.
    private static final Mesh[] CORRE = new Mesh[7], GARRA = new Mesh[8];

    // Somebody with this soul is around (Warm).
    static void aquece() {
        for (int k = 0; k < CORRE.length + GARRA.length; k++) {
            boolean garra = k >= CORRE.length;
            int i = garra ? k - CORRE.length : k;
            Mesh[] de = garra ? GARRA : CORRE;
            CompletableFuture<Mesh> f = CompletableFuture.supplyAsync(() -> par(garra, i), net.minecraft.Util.backgroundExecutor());
            Warm.add(() -> {
                if (de[i] == null) {
                    if (!f.isDone()) {
                        return false;
                    }
                    de[i] = f.join();
                }
                de[i].sobe();
                return true;
            });
        }
    }

    private static Mesh par(boolean garra, int i) {
        int s = (garra ? 9100 : 12400) + i * 733;
        Forma a = mao(new Sorte(s), garra ? new Jeito(2, 2.7, 1.12, -.05) : new Jeito(2, 1.1, 1.15, .1)), b = mao(new Sorte(s), garra ? new Jeito(2, 2.7, 1.12, 1.15 + .3 * ha(i)) : new Jeito(2, 1.1, 1.15, 1.35));
        return new Mesh(a.idx()).data(0, 3, a.pos()).data(1, 3, a.nrm()).data(3, 4, a.q()).data(4, 3, b.pos()).data(5, 3, b.nrm());
    }

    static void mao(boolean garra, int qual, Matrix4f lugar, double fecha, double dis, Vals cena) {
        Mesh[] de = garra ? GARRA : CORRE;
        int i = Math.floorMod(qual, de.length);
        if (de[i] == null) {
            de[i] = par(garra, i);
        }
        UltGl.mesh("shig_mao", de[i], 0, UltGl.SOLIDA, cena, new Vals().mat("modelMatrix", lugar).set("uSem", ha(qual * 3.7 + 1)).set("uFecha", (float) fecha).set("uDobra", garra ? 1.15f : .35f)
                .set("uDis", (float) dis));
    }

    // ---------- shapes ----------

    // A tube along x (0 to 1), y the angle: what each shader bends its own way.
    static Mesh tubo(int ns, int nc) {
        return Tinta.grade(ns, nc, (a, b) -> new float[] {(float) a, (float) (b * PI2), 0});
    }

    private static Mesh octaedro() {
        return new Mesh(new int[] {0, 2, 4, 0, 4, 3, 0, 3, 5, 0, 5, 2, 1, 2, 5, 1, 5, 3, 1, 3, 4, 1, 4, 2}).data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1);
    }
}
