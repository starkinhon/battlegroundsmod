// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Malha;

// What Nanami's moves are made of (forja/nanami-remake/site/golpes/nanami.js, approved 2026-12-31). All of it is the Ratio
// Technique: a ruler in ten parts, seven of ink and three of gold light. His cloth is woven cloth, and the ground obeys the ruler.
final class NanamiPecas {
    // how the ruler leans on a body
    static final float ANG = -.38f;

    private NanamiPecas() {
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    static Vector3f mais(Vector3f p, Vector3f d, double k) {
        return new Vector3f(d).mul((float) k).add(p);
    }

    interface Forma {
        // u and v from 0 to 1
        Vector3f em(float u, float v);
    }

    static Mesh grade(int nu, int nv, Forma f) {
        float[] p = new float[(nu + 1) * (nv + 1) * 3];
        int[] ix = new int[nu * nv * 6];
        for (int i = 0, o = 0, q = 0; i <= nu; i++) {
            for (int j = 0; j <= nv; j++) {
                Vector3f x = f.em(i / (float) nu, j / (float) nv);
                p[o++] = x.x;
                p[o++] = x.y;
                p[o++] = x.z;
                if (i < nu && j < nv) {
                    int a = i * (nv + 1) + j;
                    for (int k : new int[] {a, a + nv + 1, a + 1, a + 1, a + nv + 1, a + nv + 2}) {
                        ix[q++] = k;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- the ruler ----------

    // The time of the measuring: the bar runs, the dot goes back and forth shorter each time and locks on the seven.
    // [how much is open, where the dot is (-1 = none), how locked]
    static float[] mede(float t, float de, float trava) {
        float q = t - de, d = trava - de, w = UltAto.cl((q - .14f) / (d - .14f), 0, 1), c = .7f + (1 - w) * .62f * (float) Math.cos(w * 9.5f + 2.2f) * (1 - w * .35f);
        return new float[] {UltAto.su(q / .28f), q < .1f ? -1 : UltAto.cl(c, .01f, .99f), UltAto.su((t - trava) / .12f)};
    }

    static final class Regua {
        private final Malha m;
        private final Vals u = new Vals();
        private final Matrix4f onde = new Matrix4f();
        private final float comp, e, h, ang, num, raio, sem;
        private final boolean chao;

        // On a body: comp long, for somebody of a person's height.
        Regua(float sem, float ang) {
            this(null, false, 0, 2, .052f, .19f, ang, .036f, sem);
        }

        // On the ground, straight along what is ahead or (raio) round him: each point of it lies on the ground that is there.
        Regua(AtoNanami a, float deLado, float meio, boolean atravessada, float raio, float comp, float e, float h, float ang, float num, float sem) {
            this(() -> {
                float alto = h * 2.6f + num * 12;
                int nu = raio > 0 ? 120 : 72, nv = raio > 0 ? 4 : 8;
                Mesh g = grade(nu, nv, (u, v) -> new Vector3f(u, v * 2 - 1, 0));
                float[] p = g.pontos(), w = new float[p.length];
                for (int i = 0; i < p.length; i += 3) {
                    float x = (p[i] - .5f) * (comp + h * 3), y = p[i + 1] * alto;
                    Vector3f q = raio > 0 ? a.piso(AtoGoku.sin(x / raio) * (raio + y), -(float) Math.cos(x / raio) * (raio + y), .035f)
                            : atravessada ? a.piso(deLado + x, meio - y, .035f) : a.piso(deLado + y, meio + x, .035f);
                    w[i] = q.x;
                    w[i + 1] = q.y;
                    w[i + 2] = q.z;
                }
                return g.data(4, 3, w);
            }, true, raio, comp, e, h, ang, num, sem);
        }

        private Regua(java.util.function.Supplier<Mesh> forma, boolean chao, float raio, float comp, float e, float h, float ang, float num, float sem) {
            m = new Malha(forma != null ? forma : () -> grade(1, 1, (u, v) -> new Vector3f(u, v * 2 - 1, 0)));
            this.chao = chao;
            this.raio = raio;
            this.comp = comp;
            this.e = e;
            this.h = h;
            this.ang = ang;
            this.num = num;
            this.sem = sem;
        }

        // On a body: its middle, turned to yaw, s times the size.
        Regua em(Vector3f p, float yaw, float s) {
            onde.translation(p).rotateYXZ(yaw, 0, ang).scale(s);
            return this;
        }

        void desenha(UltAto a, float abre, float cursor, float trava, float some) {
            if (abre > .002f && some < .999f) {
                a.desenha("nn_regua", m.da(), 0, UltGl.ALFA, u.set("uRg", comp, e, h, ang).set("uE", abre, cursor, trava, some).set("uJ", chao ? 1 : 0, raio, sem, num).mat("modelMatrix", onde));
            }
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- its ten pieces ----------

    static final class Cacos {
        final Lote l;

        Cacos(float grossos) {
            l = new Lote("nn_caco", UltGl.ALFA, 0, () -> grade(1, 1, (u, v) -> new Vector3f(u * 2.4f - 1.2f, v * 2.4f - 1.2f, 0)), 9, 4, 10, 4, 6, 4);
            l.u.set("uEs", grossos);
        }

        // eixo: along the ruler; n: the way of the blow, f how much it carries them
        void quebra(Sorte r, float t, Vector3f p, Vector3f eixo, float comp, Vector3f n, float f) {
            for (int k = 0; k < 10; k++) {
                boolean tres = k > 6;
                float vai = (tres ? 1 : -1) * (tres ? 3.4f : 2.2f) * (.6f + .9f * r.f()), leva = f * (.2f + r.f());
                Vector3f q = mais(p, eixo, ((k + .5f) / 10 - .5f) * comp), v = new Vector3f(eixo).mul(vai).add(new Vector3f(n).mul(leva)).add((r.f() - .5f) * 1.8f, 1.4f + 2.6f * r.f(), (r.f() - .5f) * 1.8f);
                float ini = t + .012f * Math.abs(k - 7), dura = .6f + .5f * r.f();
                l.mais(t, ini, dura, q.x, q.y, q.z, ini, v.x, v.y, v.z, dura, tres ? 1 : 0, r.f(), comp * (.040f + .030f * r.f()), (r.f() < .5f ? -1 : 1) * (3 + 7 * r.f()));
            }
        }
    }

    // ---------- the critical: a spindle of light ----------

    static final class Fendas {
        final Lote l = new Lote("nn_fenda", UltGl.ALFA, 0, Fendas::forma, 9, 4, 10, 4, 6, 4);
        private int k = 2;

        // the core and the halo round it
        private static Mesh forma() {
            Mesh a = Fogo.tubo(30, 9);
            float[] p = a.pontos(), q = Arrays.copyOf(p, p.length * 2);
            int[] i = a.faces(), j = Arrays.copyOf(i, i.length * 2);
            int n = p.length / 3;
            for (int o = 0; o < n; o++) {
                q[p.length + o * 3] = p[o * 3];
                q[p.length + o * 3 + 1] = p[o * 3 + 1];
                q[p.length + o * 3 + 2] = 1;
            }
            for (int o = 0; o < i.length; o++) {
                j[i.length + o] = i[o] + n;
            }
            return new Mesh(j).data(0, 3, q);
        }

        void abre(float t, Vector3f p, Vector3f d, float comp, float larg, float dura) {
            l.mais(t, t, dura, p.x, p.y, p.z, t, d.x, d.y, d.z, dura, comp, NarutoPecas.ha(k++) * 30, larg, 0);
        }
    }

    // ---------- the strokes of the blow ----------

    static final class Riscos {
        final Lote l = new Lote("nn_risco", UltGl.ALFA, 0, () -> grade(12, 4, (u, v) -> new Vector3f(u, v * 2 - 1, 0)), 9, 4, 10, 4, 6, 4, 7, 4);

        void joga(Sorte r, float t, Vector3f p, Vector3f n, float raio, float dura, int quantos, float plano) {
            joga(r, t, p, n, raio, dura, quantos, plano, .18f);
        }

        // n: the way out; quantos: of ten in ten; plano: how much they leave the disc
        void joga(Sorte r, float t, Vector3f p, Vector3f n, float raio, float dura, int quantos, float plano, float r0) {
            Vector3f x = (Math.abs(n.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(n).normalize(), y = new Vector3f(n).cross(x);
            double a0 = r.d() * 7;
            for (int i = 0; i < quantos; i++) {
                double a = a0 + (i + .75 * r.d()) / quantos * 2 * Math.PI;
                Vector3f d = new Vector3f(x).mul((float) Math.cos(a)).add(new Vector3f(y).mul((float) Math.sin(a))).add(new Vector3f(n).mul(plano * (r.f() * 1.6f - .5f))).normalize();
                boolean luz = i % 10 > 6;
                float m = .45f + .75f * (float) Math.pow(r.d(), 1.4), ini = t + .018f * r.f(), vida = dura * (.7f + .6f * r.f());
                Vector3f e = new Vector3f(n).add(new Vector3f(x).mul(r.f() - .5f)).add(new Vector3f(y).mul(r.f() - .5f));
                l.mais(t, ini, vida, p.x, p.y, p.z, ini, d.x, d.y, d.z, vida, luz ? 1 : 0, r.f() - .5f, raio * m * (luz ? 1.15f : 1), raio * (luz ? .035f + .02f * r.f() : .045f + .06f * r.f() * m), e.x, e.y, e.z,
                        r0 * raio * (.7f + .8f * r.f()));
            }
        }
    }

    // ---------- the cut ----------

    // Where the blade's tip and handle go in each cut, from the approved page (mod/rastros.js): centimetres from his feet, x to his
    // left, z ahead, twelve points from a tenth of a second before the blow to .035 after it.
    static final int[] Z = {-6, 217, -37, -48, 167, -54, -14, 217, -30, -57, 165, -39, -23, 216, -23, -65, 164, -23, -31, 216, -13, -71, 162, -5, -39, 215, -3, -75, 160, 12, -44, 212, 27, -65, 152, 49, -34, 206, 64, -41, 141, 83, -7, 196, 97, -7, 130, 105, 32,
            184, 114, 30, 117, 113, 58, 171, 110, 47, 105, 102, 78, 157, 97, 56, 94, 88, 93, 142, 78, 60, 83, 72};
    static final int[] UM = {-6, 217, -37, -48, 167, -55, -14, 217, -31, -57, 166, -40, -23, 217, -24, -65, 165, -24, -31, 217, -16, -71, 163, -8, -39, 217, -5, -75, 162, 9, -43, 214, 24, -64, 154, 46, -31, 208, 61, -38, 144, 79, -2, 199, 92, -2, 132, 101, 39,
            187, 107, 36, 120, 106, 64, 174, 101, 52, 107, 94, 83, 159, 86, 60, 96, 78, 96, 143, 66, 61, 85, 63};
    static final int[] DOIS = {82, 158, 10, 57, 96, 21, 78, 163, 19, 56, 99, 27, 73, 167, 29, 54, 103, 33, 66, 172, 38, 51, 107, 39, 58, 177, 46, 46, 110, 45, 39, 181, 72, 30, 114, 68, 3, 185, 86, -1, 118, 80, -39, 190, 79, -40, 122, 75, -76, 194, 52, -77, 127,
            50, -88, 196, 30, -89, 129, 29, -90, 198, 9, -93, 131, 9, -88, 200, -10, -92, 132, -11};
    static final int[] TRES = {3, 205, -58, -41, 180, -14, 2, 199, -64, -37, 181, -12, -1, 193, -69, -34, 182, -11, -7, 185, -74, -32, 182, -12, -16, 177, -78, -32, 181, -12, -29, 202, -31, -36, 175, 31, -32, 207, 35, -33, 152, 74, -24, 182, 98, -24, 115, 105, -7,
            134, 143, -15, 72, 116, -4, 122, 147, -15, 64, 114, -4, 118, 147, -16, 62, 112, -4, 114, 147, -16, 60, 110};
    static final int[] RESPOSTA = {-38, 211, -32, -69, 152, -28, -37, 212, -25, -70, 154, -19, -36, 213, -19, -71, 156, -10, -35, 213, -13, -72, 158, -1, -34, 213, -7, -73, 160, 7, -41, 211, 21, -65, 152, 44, -34, 206, 60, -42, 142, 80, -8, 197, 95, -8, 130, 104,
            32, 184, 114, 30, 117, 113, 58, 171, 110, 47, 105, 102, 78, 157, 97, 56, 94, 88, 93, 142, 78, 60, 83, 72};
    static final int[] VAI = {-18, 217, -41, -55, 162, -55, -20, 217, -34, -59, 163, -44, -22, 216, -28, -63, 163, -34, -23, 216, -23, -66, 164, -24, -25, 215, -18, -69, 164, -13, -38, 214, 8, -67, 156, 27, -36, 208, 50, -47, 145, 70, -11, 198, 91, -12, 132, 102,
            31, 185, 114, 29, 117, 113, 58, 171, 110, 47, 105, 102, 78, 157, 97, 56, 94, 88, 93, 142, 78, 60, 83, 72};
    static final int[] VEM = {56, 189, 3, 56, 122, 5, 55, 190, 10, 55, 123, 11, 52, 191, 17, 54, 123, 18, 49, 191, 24, 51, 124, 25, 45, 192, 31, 49, 125, 33, 35, 192, 58, 36, 125, 61, 6, 192, 79, 6, 125, 82, -35, 192, 83, -36, 124, 84, -76, 192, 65, -77, 124, 65,
            -88, 194, 42, -91, 126, 42, -91, 196, 19, -96, 129, 19, -86, 198, -3, -94, 131, -4};
    // tip and handle as he stands on guard
    static final float[] GUARDA = {.07f, 1.86f, .72f, .03f, 1.18f, .67f};

    // One of those points, k from 0 to 1 along the cut; o: 0 the tip, 3 the handle.
    static Vector3f ponto(int[] tab, float k, int o) {
        float x = UltAto.cl(k, 0, 1) * 11;
        int i = Math.min(10, (int) x);
        float f = x - i, f2 = f * f, f3 = f2 * f;
        float[] q = new float[3];
        for (int c = 0; c < 3; c++) {
            float a = tab[Math.max(0, i - 1) * 6 + o + c], b = tab[i * 6 + o + c], d = tab[(i + 1) * 6 + o + c], e = tab[Math.min(11, i + 2) * 6 + o + c];
            q[c] = .005f * (2 * b + (d - a) * f + (2 * a - 5 * b + 4 * d - e) * f2 + (3 * b - a - 3 * d + e) * f3);
        }
        return new Vector3f(q);
    }

    static final class Corte {
        private static final int NR = 36;
        private static final float ANTES = .10f, DEPOIS = .035f;
        private final Malha m = new Malha(() -> grade(80, 10, (u, v) -> new Vector3f(u, (float) Math.pow(v, 1.2), 0)));
        private final Vals u = new Vals();
        private final float[] p = new float[NR * 4], d = new float[NR * 4], q = new float[NR];
        private final int[] tab;
        private final float larg, fora, vida;
        // the moment of the blow, in the act's time
        private float bate = -1;
        private final float comp;

        // larg: how wide; fora: how far past the tip; ouro: how golden; tres: how lit its last three parts; arco: how bent
        Corte(int[] tab, float larg, float fora, float vida, float ouro, float tres, float sem, float arco) {
            this.tab = tab;
            this.larg = larg;
            this.fora = fora;
            this.vida = vida;
            float l = 0;
            Vector3f an = null;
            for (int i = 0; i <= 40; i++) {
                Vector3f a = ponto(tab, i / 40f, 0), b = ponto(tab, i / 40f, 3);
                a.add(new Vector3f(b).sub(a).normalize().mul(-fora));
                l += an == null ? 0 : an.distance(a);
                an = a;
            }
            comp = Math.max(1, l);
            u.set("uC", ouro, tres, sem, arco);
        }

        Corte em(float t) {
            bate = t;
            return this;
        }

        // The way the tip crosses the target, seen from the front (x to his left, y up).
        Vector3f rumo() {
            Vector3f a = ponto(tab, (ANTES + .02f) / .135f, 0).sub(ponto(tab, (ANTES - .03f) / .135f, 0));
            a.z = 0;
            return a.lengthSquared() < 1.0e-6f ? new Vector3f(-1, 0, 0) : a.normalize();
        }

        void desenha(AtoNanami a, float t) {
            float de = bate - ANTES, ate = bate + DEPOIS;
            if (bate < 0 || t <= de + .003f || t >= ate + vida) {
                return;
            }
            // his own eyes are inside the arc: only the edge of it goes by
            float h = Math.min(t, ate), l = com.starkinhon.battlegroundsmod.client.fx.FxAnchor.firstPersonSelf(a.quem) ? larg * .45f : larg;
            for (int i = 0; i < NR; i++) {
                float tt = h + (de - h) * i / (NR - 1), k = (tt - de) / (ate - de);
                Vector3f x = a.noCorpo(ponto(tab, k, 0), tt), e = a.noCorpo(ponto(tab, k, 3), tt).sub(x).normalize();
                x.add(new Vector3f(e).mul(-fora));
                SaitamaPecas.poe(p, i * 4, x.x, x.y, x.z, l * (float) Math.pow(Math.max(0, Math.sin(Math.PI * UltAto.cl(k * .86f + .10f, 0, 1))), .55));
                SaitamaPecas.poe(d, i * 4, e.x, e.y, e.z, UltAto.cl((t - tt) / vida, 0, 1));
                q[i] = k;
            }
            a.desenha("nn_corte", m.da(), 0, UltGl.ALFA, u.set("uP", p).set("uD", d).set("uQ", q).set("uL", comp));
        }

        void livra() {
            m.livra();
        }
    }

    // ---------- the crack ----------

    // One crack from a point (x to the left, z ahead, from where the move is), rumo its angle.
    record Racha(float x, float z, float rumo, float comp, float larg, int galhos, boolean ouro) {
    }

    interface Piso {
        Vector3f em(float x, float z);
    }

    static final class Rachas {
        private final Mesh m;
        private final Vals u = new Vals();
        private final float vel, esfria;
        private final boolean corta;
        private final List<float[]> pos = new ArrayList<>();
        private final List<Integer> ix = new ArrayList<>();
        private final Sorte r;
        private final float galho;
        private final Piso piso;

        Rachas(List<Racha> l, float vel, float esfria, boolean corta, int sem, float galho, Piso piso) {
            this(l, vel, esfria, corta, sem, galho, piso, false);
        }

        // corta: gone where the ground is no longer at that height; galho: how long its branches are; blocos: over broken ground, each
        // bit of it lies flat on the block under it
        Rachas(List<Racha> l, float vel, float esfria, boolean corta, int sem, float galho, Piso piso, boolean blocos) {
            this.vel = vel;
            this.esfria = esfria;
            this.corta = corta;
            this.galho = galho;
            this.piso = piso;
            r = new Sorte(sem);
            for (Racha q : l) {
                faz(q.x, q.z, q.rumo, q.comp, q.larg, 0, q.galhos, q.ouro, 0);
            }
            if (blocos) {
                deita();
            }
            int n = pos.size();
            float[] p = new float[n * 3], a = new float[n * 4], s = new float[n * 3];
            for (int i = 0; i < n; i++) {
                float[] o = pos.get(i);
                System.arraycopy(o, 0, p, i * 3, 3);
                System.arraycopy(o, 3, a, i * 4, 4);
                System.arraycopy(o, 7, s, i * 3, 3);
            }
            m = new Mesh(ix.stream().mapToInt(Integer::intValue).toArray()).data(0, 3, p).data(5, 4, a).data(3, 3, s);
        }

        private void deita() {
            List<float[]> antes = new ArrayList<>(pos);
            List<Integer> era = new ArrayList<>(ix);
            pos.clear();
            ix.clear();
            for (int i = 0; i < era.size(); i += 6) {
                float[] a = antes.get(era.get(i)), b = antes.get(era.get(i + 1)), c = antes.get(era.get(i + 2)), d = antes.get(era.get(i + 5));
                for (int j = 0; j < 4; j++) {
                    int v0 = pos.size(), ju = j & 1, jv = j >> 1;
                    float y = 0;
                    for (int k = -1; k < 4; k++) {
                        float u = (ju + (k < 0 ? .5f : k & 1)) / 2, v = (jv + (k < 0 ? .5f : k >> 1)) / 2;
                        float[] o = new float[a.length];
                        for (int q = 0; q < o.length; q++) {
                            o[q] = UltAto.mx(UltAto.mx(a[q], b[q], u), UltAto.mx(c[q], d[q], u), v);
                        }
                        if (k < 0) {
                            y = piso.em(o[10], o[11]).y;
                        } else {
                            o[1] = y;
                            pos.add(o);
                        }
                    }
                    ix.addAll(List.of(v0, v0 + 1, v0 + 2, v0 + 2, v0 + 1, v0 + 3));
                }
            }
        }

        private void faz(float x, float z, float rumo, float comp, float larg, float d0, int galhos, boolean ouro, int nivel) {
            int n = Math.max(4, Math.round(comp / (nivel > 0 ? .22f : .30f)));
            float[][] pt = new float[n + 1][];
            float x0 = x, z0 = z, des = 0;
            for (int i = 0; i <= n; i++) {
                pt[i] = new float[] {x, z};
                des = des * .35f + (r.f() - .5f) * (nivel > 0 ? 1.5f : 1.25f);
                float volta = nivel > 0 ? 0 : .5f * (float) ((x - x0) * Math.cos(rumo) - (z - z0) * Math.sin(rumo)), a = rumo + des - volta;
                x += AtoGoku.sin(a) * comp / n;
                z += (float) Math.cos(a) * comp / n;
            }
            int b0 = pos.size();
            for (int i = 0; i <= n; i++) {
                float[] q = pt[Math.min(n, i + 1)], w0 = pt[Math.max(0, i - 1)];
                float dx = q[0] - w0[0], dz = q[1] - w0[1], l = Math.max(1.0e-4f, (float) Math.hypot(dx, dz)), k = i / (float) n;
                float w = larg * (nivel > 0 ? (float) Math.pow(1 - k, .8) : (.7f + .6f * r.f()) * Math.min(1, (1 - k) * 5 + .12f)) * 4;
                for (int s = -1; s <= 1; s++) {
                    float lx = pt[i][0] - dz / l * s * w, lz = pt[i][1] + dx / l * s * w;
                    Vector3f o = piso.em(lx, lz);
                    pos.add(new float[] {o.x, o.y, o.z, d0 + comp * k, s, w, k, ouro ? 1 : 0, corta ? 1 : 0, nivel, lx, lz});
                }
                for (int e = 0; e < 2 && i < n; e++) {
                    int c = b0 + i * 3 + e;
                    ix.addAll(List.of(c, c + 3, c + 1, c + 1, c + 3, c + 4));
                }
            }
            for (int g = 0; g < galhos; g++) {
                int i = 1 + (int) ((n - 2) * (g + r.f()) / galhos), lado = r.f() < .5f ? -1 : 1;
                faz(pt[i][0], pt[i][1], rumo + lado * (.5f + .7f * r.f()), comp * (nivel > 0 ? .4f : galho) * (.35f + r.f()), larg * (.35f + .3f * r.f()), d0 + comp * i / n, nivel < 1 ? (int) (r.f() * 2.4f) : 0, ouro, nivel + 1);
            }
        }

        // q: since it began; fim: 1 whole, 0 gone
        void desenha(UltAto a, float q, float fim) {
            if (q > 0 && fim > .01f) {
                a.desenha("nn_racha", m, 0, UltGl.ALFA, u.set("uRc", q, vel, esfria, corta ? 1 : 0).set("uFim", fim));
            }
        }

        void livra() {
            m.free();
        }
    }

    // ---------- the skirt of dust ----------

    static final class Saia {
        private static final int NV = 9;
        private final Mesh m;
        private final Vals u = new Vals();
        private float ini = 1.0e9f, fim;
        private final float dura, alto, raio;

        // Each strip: points {x, y, z, out x, out z, when}.
        Saia(List<float[][]> faixas, float dura, float alto, float raio) {
            this.dura = dura;
            this.alto = alto;
            this.raio = raio;
            int n = 0, k = 0;
            for (float[][] f : faixas) {
                n += f.length;
                k += f.length - 1;
            }
            float[] pos = new float[n * (NV + 1) * 3], ap = new float[n * (NV + 1) * 4], av = new float[pos.length];
            int[] ix = new int[k * NV * 6];
            int o = 0, q = 0;
            for (float[][] f : faixas) {
                float l = o * .37f;
                for (int i = 0; i < f.length; i++) {
                    float[] p = f[i];
                    l += i == 0 ? 0 : (float) Math.hypot(p[0] - f[i - 1][0], p[2] - f[i - 1][2]);
                    ini = Math.min(ini, p[5]);
                    fim = Math.max(fim, p[5] + dura);
                    for (int j = 0; j <= NV; j++, o++) {
                        pos[o * 3 + 1] = j / (float) NV;
                        SaitamaPecas.poe(ap, o * 4, p[0], p[1], p[2], p[5]);
                        av[o * 3] = p[3];
                        av[o * 3 + 1] = p[4];
                        av[o * 3 + 2] = l;
                        if (i < f.length - 1 && j < NV) {
                            for (int c : new int[] {o, o + NV + 1, o + 1, o + 1, o + NV + 1, o + NV + 2}) {
                                ix[q++] = c;
                            }
                        }
                    }
                }
            }
            m = new Mesh(ix).data(0, 3, pos).data(3, 4, ap).data(4, 3, av);
        }

        void desenha(UltAto a, float t) {
            if (t > ini && t < fim) {
                a.desenha("nn_saia", m, 0, UltGl.ALFA, u.set("uPo", t, dura, alto, raio).set("uCp", .9f, .55f, .15f));
            }
        }

        void livra() {
            m.free();
        }
    }

    // ---------- cloth ----------

    enum Tecido {
        // the cleaver's wrap and his tie: colour, spots, how far apart, how few
        PANO(new float[] {.93f, .915f, .87f}, new float[] {.10f, .10f, .13f}, .075f, .42f), GRAVATA(new float[] {.86f, .74f, .30f}, new float[] {.16f, .12f, .06f}, .060f, .30f);

        private final float[] cor, pinta;
        private final float passo, raras;

        Tecido(float[] cor, float[] pinta, float passo, float raras) {
            this.cor = cor;
            this.pinta = pinta;
            this.passo = passo;
            this.raras = raras;
        }
    }

    interface Fio {
        // u along it: puts there its middle, its side and the way it faces
        void em(float u, Vector3f p, Vector3f lado, Vector3f n);
    }

    static final class Fita {
        private final int n;
        private final float[] p, no, at;
        private final Tecido tipo;
        private final Mesh m;
        private final Vals u = new Vals();
        private final Vector3f c = new Vector3f(), l = new Vector3f(), f = new Vector3f();

        Fita(Tecido tipo, int n) {
            this.tipo = tipo;
            this.n = n;
            p = new float[n * 6];
            no = new float[n * 6];
            at = new float[n * 4];
            int[] ix = new int[(n - 1) * 6];
            for (int i = 0, q = 0; i < n - 1; i++) {
                for (int k : new int[] {i * 2, i * 2 + 2, i * 2 + 1, i * 2 + 1, i * 2 + 2, i * 2 + 3}) {
                    ix[q++] = k;
                }
            }
            m = new Mesh(ix).data(0, 3, p).data(6, 3, no).data(4, 2, at);
        }

        // comp: how long the cloth is now; luz: how lit the place
        void desenha(UltAto a, Fio fio, float larg, float comp, float luz) {
            if (larg < .004f || comp < .01f) {
                return;
            }
            for (int i = 0; i < n; i++) {
                float v = i / (float) (n - 1);
                fio.em(v, c, l, f);
                l.mul(larg / 2);
                for (int s = 0; s < 2; s++) {
                    int o = i * 6 + s * 3, k = s * 2 - 1;
                    p[o] = c.x + l.x * k;
                    p[o + 1] = c.y + l.y * k;
                    p[o + 2] = c.z + l.z * k;
                    no[o] = f.x;
                    no[o + 1] = f.y;
                    no[o + 2] = f.z;
                    at[i * 4 + s * 2] = v * comp;
                    at[i * 4 + s * 2 + 1] = s;
                }
            }
            m.change(0, p.length);
            m.change(6, no.length);
            m.change(4, at.length);
            a.desenha("nn_pano", m, 0, UltGl.SOLIDA, u.set("uTe", larg, comp, tipo.passo, tipo.raras).set("uTc", tipo.cor).set("uTp", tipo.pinta).set("uLm", luz, luz, luz));
        }

        void livra() {
            m.free();
        }
    }

    // A strip of cloth in the wind, held by one end: sixty steps a second, four to each.
    static final class Pano {
        private static final int SUB = 4;
        private static final float PASSO = 1 / 60f;
        private final int n;
        private final float g;
        private final Vector3f[] p, q;
        private final Vector3f d = new Vector3f(), preso = new Vector3f(), antes = new Vector3f();
        private float feito = Float.NaN;

        Pano(int n, float g) {
            this.n = n;
            this.g = g;
            p = new Vector3f[n];
            q = new Vector3f[n];
        }

        // Up to t: the end it is held by is there now, comp long; piso: the ground under it.
        void anda(float t, Vector3f onde, float comp, float piso) {
            if (Float.isNaN(feito) || t - feito > .5f || onde.distance(preso) > 6) {
                for (int i = 0; i < n; i++) {
                    p[i] = new Vector3f(onde).add(.01f * i, -.02f * i, .01f * i);
                    q[i] = new Vector3f(p[i]);
                }
                feito = t - PASSO;
                preso.set(onde);
            }
            antes.set(preso);
            float de = feito, s = Math.max(comp, .02f) / (n - 1), h = PASSO / SUB, h2 = h * h;
            Vector3f an = new Vector3f();
            while (feito + h <= t) {
                feito += h;
                an.set(antes).lerp(onde, UltAto.cl((feito - de) / Math.max(1.0e-4f, t - de), 0, 1));
                for (int k = 1; k < n; k++) {
                    d.set(p[k]).sub(q[k]).mul(.985f);
                    if (d.lengthSquared() > .0256f) {
                        d.normalize(.16f);
                    }
                    float w = AtoGoku.sin(feito * 23 + k * .55) * .6f + AtoGoku.sin(feito * 37 - k * .9) * .4f, f = k / (float) n;
                    d.add(w * 14 * h2 * f, -g * h2, (float) Math.cos(feito * 19 + k * .7) * 9 * h2 * f);
                    q[k].set(p[k]);
                    p[k].add(d);
                }
                for (int it = 0; it < 12; it++) {
                    p[0].set(an);
                    for (int k = 0; k < n - 1; k++) {
                        d.set(p[k + 1]).sub(p[k]);
                        float l = Math.max(1.0e-6f, d.length()), f = (l - s) / l;
                        if (l < s * .6f) {
                            continue;
                        }
                        if (k == 0) {
                            p[1].sub(d.mul(f));
                        } else {
                            d.mul(f * .5f);
                            p[k].add(d);
                            p[k + 1].sub(d);
                        }
                    }
                    for (int k = 0; k < n - 2; k++) {
                        d.set(p[k + 2]).sub(p[k]);
                        float l = Math.max(1.0e-6f, d.length());
                        if (l < s * 1.75f) {
                            d.mul((s * 1.75f - l) / l * .12f);
                            p[k + 2].add(d);
                            if (k > 0) {
                                p[k].sub(d);
                            }
                        }
                    }
                    for (Vector3f x : p) {
                        x.y = Math.max(x.y, piso);
                    }
                }
            }
            preso.set(onde);
        }

        boolean ha() {
            return !Float.isNaN(feito);
        }

        // giro: how much it turns on itself down its length
        void em(float t, float giro, float u, Vector3f c, Vector3f l, Vector3f no) {
            float x = u * (n - 1);
            int a = Math.min((int) x, n - 2);
            float k = x - a, k2 = k * k, k3 = k2 * k;
            Vector3f p0 = p[Math.max(0, a - 1)], p1 = p[a], p2 = p[a + 1], p3 = p[Math.min(n - 1, a + 2)];
            c.set(suave(p0.x, p1.x, p2.x, p3.x, k, k2, k3), suave(p0.y, p1.y, p2.y, p3.y, k, k2, k3), suave(p0.z, p1.z, p2.z, p3.z, k, k2, k3));
            Vector3f e = new Vector3f(p2).sub(p1);
            if (e.lengthSquared() < 1.0e-9f) {
                e.set(0, -1, 0);
            }
            e.normalize();
            double an = u * 3.1 * giro + Math.sin(t * 5 + u * 4) * .5;
            l.set(e).cross((float) Math.cos(an), .35f, (float) Math.sin(an)).normalize();
            no.set(l).cross(e);
        }

        private static float suave(float a, float b, float c, float d, float k, float k2, float k3) {
            return .5f * (2 * b + (c - a) * k + (2 * a - 5 * b + 4 * c - d) * k2 + (3 * b - a - 3 * c + d) * k3);
        }
    }
}
