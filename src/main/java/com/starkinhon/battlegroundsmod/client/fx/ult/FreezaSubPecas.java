// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.client.fx.Aura;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// What the moves of the SubAlma Freeza are made of (forja/freeza-sub-remake/site/golpes/freeza-pele.js, 2026-12-30): smooth, cold
// ki that never burns, it SHATTERS. His Supernova is another matter: the skin of a sun.
final class FreezaSubPecas {
    static final int ROSA = 0, ROXO = 1, SOL = 2;
    // a floor nothing gets to: for what bursts up in the air
    static final float SEM_CHAO = -999;

    private FreezaSubPecas() {
    }

    static Vector3f mais(Vector3f p, Vector3f d, float k) {
        return new Vector3f(d).mul(k).add(p);
    }

    // ---------- needles ----------

    static final class Agulhas {
        final Lote l;
        private int k;

        Agulhas(int pal) {
            l = new Lote("fs_agulha", UltGl.SOLIDA, pal, () -> Fogo.tubo(10, 5), 3, 4, 5, 4, 4, 4, 7, 2);
        }

        void uma(float agora, Vector3f p, Vector3f d, float comp, float w, float t, float dura, float vai, float dobra) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, d.x, d.y, d.z, comp, w, dura, vai, FreezaPecas.ha(k++ * 1.7), dobra, 0);
        }

        // Out of a point (or of a ball of this size), all round or most of them along rumo.
        void ouri(Sorte r, float agora, int n, Vector3f p, Vector3f rumo, float quanto, float comp, float w, float t, float espalha, float dura, float vai, float dobra, float bola) {
            for (int i = 0; i < n; i++) {
                Vector3f d = FreezaPecas.solto(r);
                if (rumo != null) {
                    d.add(new Vector3f(rumo).mul(quanto)).normalize();
                }
                float g = (float) Math.pow(r.d(), 1.6);
                uma(agora, mais(p, d, bola * .5f), d, comp * (.35f + g), w * (.45f + .8f * r.f()), t + espalha * r.f(), dura * (.55f + .6f * r.f()), vai * (.7f + .6f * r.f()), (r.f() - .5f) * dobra);
            }
        }
    }

    // ---------- the shell that cracks ----------

    static final class Cascas {
        final Lote l;

        // placas: how many cells the ball is cut into
        Cascas(int placas, float sem) {
            l = new Lote("fs_casca", UltGl.ALFA, ROSA, () -> casca(placas, sem), 9, 4, 10, 4);
        }

        void uma(float agora, Vector3f p, float raio, float t, float abre, float dura, float voa) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, raio, dura, abre, voa);
        }
    }

    // Every plate is a true cell of the ball (Voronoi): none has another's size or cut.
    private static Mesh casca(int n, float sem) {
        Vector3f[] s = new Vector3f[n];
        for (int i = 0; i < n; i++) {
            double y = FreezaPecas.ha(i * 3.17 + sem) * 2 - 1, a = FreezaPecas.ha(i * 5.71 + sem * 2.3) * 6.2832, q = Math.sqrt(1 - y * y);
            s[i] = FreezaPecas.v3(Math.cos(a) * q, y, Math.sin(a) * q);
        }
        List<Vector3f> pos = new ArrayList<>(), meio = new ArrayList<>(), dado = new ArrayList<>(), beira = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Vector3f x = new Vector3f(s[i].y + .3f, -s[i].x + .2f, s[i].x - s[i].z).cross(s[i]).normalize(), y = new Vector3f(s[i]).cross(x);
            List<Vector3f> po = new ArrayList<>();
            for (int[] c : new int[][] {{-9, -9}, {9, -9}, {9, 9}, {-9, 9}}) {
                po.add(mais(mais(s[i], x, c[0]), y, c[1]));
            }
            for (int o = 0; o < n && po.size() >= 3; o++) {
                if (o == i) {
                    continue;
                }
                Vector3f nm = new Vector3f(s[i]).sub(s[o]);
                List<Vector3f> novo = new ArrayList<>();
                for (int j = 0; j < po.size(); j++) {
                    Vector3f a = po.get(j), b = po.get((j + 1) % po.size());
                    float da = a.dot(nm), db = b.dot(nm);
                    if (da >= 0) {
                        novo.add(a);
                    }
                    if (da * db < 0) {
                        novo.add(new Vector3f(a).lerp(b, da / (da - db)));
                    }
                }
                po = novo;
            }
            if (po.size() < 3) {
                continue;
            }
            Vector3f c = new Vector3f(), dados = new Vector3f(FreezaPecas.ha(i * 1.31 + sem), FreezaPecas.ha(i * 2.17 + sem), FreezaPecas.ha(i * 3.71 + sem));
            for (Vector3f q : po) {
                c.add(q.normalize());
            }
            c.normalize();
            for (int j = 0; j < po.size(); j++) {
                Vector3f a = po.get(j), b = po.get((j + 1) % po.size());
                for (int k = 0; k < 3; k++) {
                    float u0 = k / 3f, u1 = (k + 1) / 3f;
                    Object[][] pts = {{a, u0}, {a, u1}, {b, u1}, {a, u0}, {b, u1}, {b, u0}};
                    for (int q = 0; q < (k == 0 ? 3 : 6); q++) {
                        float u = (Float) pts[q][1];
                        pos.add(new Vector3f(c).lerp((Vector3f) pts[q][0], u).normalize());
                        meio.add(c);
                        dado.add(dados);
                        beira.add(new Vector3f(1 - u, 1, 1));
                    }
                }
            }
        }
        int[] ix = new int[pos.size()];
        Arrays.setAll(ix, i -> i);
        return new Mesh(ix).data(0, 3, chapa(pos)).data(4, 3, chapa(meio)).data(5, 3, chapa(dado)).data(6, 3, chapa(beira));
    }

    private static float[] chapa(List<Vector3f> l) {
        float[] f = new float[l.size() * 3];
        for (int i = 0; i < l.size(); i++) {
            f[i * 3] = l.get(i).x;
            f[i * 3 + 1] = l.get(i).y;
            f[i * 3 + 2] = l.get(i).z;
        }
        return f;
    }

    // ---------- smoke ----------

    static final class Fumo {
        static final float[][] ROXA = {{.80f, .70f, .84f}, {.30f, .20f, .38f}}, TERRA = {{.86f, .72f, .54f}, {.46f, .34f, .26f}}, CINZA = {{.60f, .52f, .56f}, {.17f, .11f, .14f}};
        final Lote l;
        private int k;

        Fumo(int pal, float[][] tom, float acende, float alfa, float sobe, float freio) {
            l = new Lote("fs_fumo", UltGl.ALFA, pal, () -> UltGl.sphere(20, 13), 3, 4, 5, 4, 4, 4);
            l.u.set("uSobe", sobe).set("uFreio", freio).set("uCl", tom[0]).set("uEs", tom[1]).set("uAl", alfa).set("uAce", acende);
        }

        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float raio, float cresce, float piso) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, raio, FreezaPecas.ha(k++ * 1.93 + .7), cresce, piso);
        }

        // Off the ground: raio how far out they start, forca how fast, leque < 0 all round (else a fan round rumo, 0 = +z).
        void roda(Sorte r, float agora, int n, Vector3f c, float t, float espalha, float raio, float forca, float vy, float dura, float tam, float leque, float rumo) {
            for (int i = 0; i < n; i++) {
                double a = leque >= 0 ? rumo + (r.d() - .5) * leque : i * 2.39996 + r.d(), q = raio * Math.sqrt(r.d()), f = forca * (.4 + .8 * r.d()), s = Math.sin(a), c0 = Math.cos(a);
                um(agora, FreezaPecas.v3(c.x + s * q, c.y + .1 + .3 * r.d(), c.z + c0 * q), FreezaPecas.v3(s * f, vy * r.d(), c0 * f), t + espalha * r.f(), dura * (.6f + .7f * r.f()), tam * (.55f + .8f * r.f()), .9f, c.y + .05f);
            }
        }

        // A tangle in the air. gomos: how many lumps it gathers in (0 = even)
        void novelo(Sorte r, float agora, int n, Vector3f c, float raio, float forca, float t, float espalha, float dura, float tam, int gomos, Vector3f leva) {
            Vector3f[] g = new Vector3f[gomos];
            for (int i = 0; i < gomos; i++) {
                g[i] = FreezaPecas.solto(r).mul(.5f + .9f * r.f());
            }
            for (int i = 0; i < n; i++) {
                Vector3f d = FreezaPecas.solto(r);
                if (gomos > 0) {
                    d.mul(.55f).add(g[Math.min(gomos - 1, (int) (r.d() * gomos))]);
                }
                Vector3f p = mais(c, d, raio * (float) Math.cbrt(r.d())), v = d.mul(forca * (.3f + .9f * r.f()));
                if (leva != null) {
                    v.add(new Vector3f(leva).mul(r.f()));
                }
                um(agora, p, v, t + espalha * r.f(), dura * (.6f + .7f * r.f()), tam * (.5f + .9f * r.f()), .9f, SEM_CHAO);
            }
        }
    }

    // ---------- sparks ----------

    static final class Centelhas {
        final Lote l;

        Centelhas(int pal) {
            l = new Lote("fs_centelha", UltGl.SOLIDA, pal, () -> new Mesh(new int[] {0, 2, 4, 2, 1, 4, 1, 3, 4, 3, 0, 4, 2, 0, 5, 1, 2, 5, 3, 1, 5, 0, 3, 5}).data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1), 3, 4, 5, 4, 4, 4);
        }

        void uma(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float freio, float cai, float piso) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, g, freio, cai, piso);
        }

        void salta(Sorte r, float agora, int n, Vector3f p, float v, Vector3f rumo, float quanto, float t, float espalha, float dura, float g, float freio, float cai, float piso) {
            for (int i = 0; i < n; i++) {
                Vector3f d = FreezaPecas.solto(r).mul(v * (.3f + r.f()));
                if (rumo != null) {
                    d.add(new Vector3f(rumo).mul(quanto * (.3f + r.f())));
                }
                uma(agora, p, d, t + espalha * r.f(), dura * (.5f + r.f()), g * (.4f + .9f * r.f()), freio, cai, piso);
            }
        }
    }

    // ---------- the Death Beam ----------

    static final class Raios {
        final Lote l = new Lote("fs_raio", UltGl.ALFA, ROSA, () -> Fogo.tubo(120, 7), 3, 4, 5, 4, 4, 4);

        void um(float agora, Vector3f a, Vector3f b, float t, float dura, float w, float sem) {
            for (int veu = 0; veu < 2; veu++) {
                l.mais(agora, t, dura, a.x, a.y, a.z, t, b.x, b.y, b.z, w, dura, 0, sem, veu);
            }
        }
    }

    // ---------- one of each ----------

    abstract static class Uma {
        Mesh m;

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    static final class Bola extends Uma {
        private final float halo;
        private final Vals dentro = new Vals().set("uPal", ROSA).set("uPu", 1).set("uHal", 1), fora = new Vals().set("uPal", ROSA).set("uPu", 1);

        Bola(float halo) {
            this.halo = halo;
            fora.set("uHal", halo);
        }

        void desenha(UltAto a, Vector3f p, float r, float calor) {
            if (r <= .004f) {
                return;
            }
            if (m == null) {
                m = UltGl.sphere(28, 18);
            }
            Matrix4f lugar = UltAto.lugar(p, r);
            a.desenha("fs_bola", m, 0, UltGl.ALFA, fora.mat("modelMatrix", lugar));
            a.desenha("fs_bola", m, 0, UltGl.SOLIDA, dentro.mat("modelMatrix", lugar).set("uCal", calor));
        }
    }

    static final class Disco extends Uma {
        private final Vals u = new Vals().set("uPal", ROSA);

        private static Mesh forma() {
            int A = 216, R = 14, o = 0, q = 0;
            float[] p = new float[2 * (R + 1) * (A + 1) * 3];
            int[] ix = new int[2 * R * A * 6];
            for (int l = 1, b = 0; l >= -1; l -= 2, b += (R + 1) * (A + 1)) {
                for (int i = 0; i <= R; i++) {
                    for (int j = 0; j <= A; j++) {
                        p[o++] = (float) Math.pow(i / (double) R, .8);
                        p[o++] = (float) (j / (double) A * Math.PI * 2 * .99999);
                        p[o++] = l;
                        if (i < R && j < A) {
                            int k = b + i * (A + 1) + j;
                            for (int x : new int[] {k, k + A + 1, k + 1, k + 1, k + A + 1, k + A + 2}) {
                                ix[q++] = x;
                            }
                        }
                    }
                }
            }
            return new Mesh(ix).data(0, 3, p);
        }

        void desenha(UltAto a, Vector3f p, float r, float giro, Quaternionf deita, float calor) {
            if (r <= .01f) {
                return;
            }
            if (m == null) {
                m = forma();
            }
            a.desenha("fs_disco", m, 0, UltGl.ALFA, u.mat("modelMatrix", new Matrix4f().translation(p).rotate(deita).scale(r)).set("uGi", giro).set("uCal", calor));
        }
    }

    // What follows a way already gone: thick ahead and a needle behind.
    static final class Rastro extends Uma {
        private static final int N = 44;
        private final float[] p = new float[(N + 1) * 9 * 3];
        private final Vals u = new Vals().set("uPal", ROSA).set("uH", .74f);

        void desenha(UltAto a, List<Vector3f> pts, float larg, float alto, float corta) {
            if (pts.size() < 2 || corta >= 1) {
                return;
            }
            if (m == null) {
                m = Fogo.tubo(N, 8);
                float[] g = m.pontos(), uv = new float[g.length / 3 * 2];
                for (int i = 0; i < g.length / 3; i++) {
                    uv[i * 2] = g[i * 3];
                    uv[i * 2 + 1] = g[i * 3 + 1];
                }
                m.data(0, 3, p).data(2, 2, uv);
            }
            Vector3f d = new Vector3f(), x = new Vector3f(), y = new Vector3f();
            for (int i = 0, k = 0; i <= N; i++) {
                float s = i / (float) N, q = s * (pts.size() - 1);
                int j = Math.min(pts.size() - 2, (int) q);
                Vector3f c = new Vector3f(pts.get(j)).lerp(pts.get(j + 1), q - j);
                d.set(pts.get(j)).sub(pts.get(j + 1));
                if (d.lengthSquared() < 1.0e-8f) {
                    d.set(0, 0, 1);
                }
                d.normalize();
                x.set(0, 1, 0).cross(d);
                if (x.lengthSquared() < 1.0e-6f) {
                    x.set(1, 0, 0);
                }
                x.normalize();
                y.set(d).cross(x);
                float w = (float) Math.pow(1 - s, .7);
                for (int o = 0; o <= 8; o++) {
                    float t = (float) (o / 8.0 * Math.PI * 2), h = (float) Math.cos(t) * larg * w, e = (float) Math.sin(t) * alto * w;
                    p[k++] = c.x + x.x * h + y.x * e;
                    p[k++] = c.y + x.y * h + y.y * e;
                    p[k++] = c.z + x.z * h + y.z * e;
                }
            }
            m.change(0, p.length);
            a.desenha("fs_rastro", m, 0, UltGl.ALFA, u.set("uCo", corta));
        }
    }

    // ---------- the telekinesis ----------

    // The body as it is posed now, every frame, with the middle of each of its boxes: its rim trembles in purple tongues, and at
    // the end light cracks it from inside.
    static final class Contorno extends Uma {
        private static final int CAIXA = 24;
        private float[] p = new float[CAIXA * 3 * 24], c = new float[p.length], b = new float[p.length];
        private final Vals rim = new Vals().set("uPal", ROXO).set("uGr", .091f).set("uDen", -1), racha = new Vals().set("uPal", ROXO).set("uGr", .007f);
        private int n, faces;
        private Vector3f pontoDe;

        // braco: only the right arm. False = there is nothing of it to draw.
        boolean pega(UltAto a, LivingEntity e, boolean braco) {
            n = 0;
            if (e == null || e.isInvisible() || !e.isAlive() && braco) {
                return false;
            }
            float partial = UltCena.parcial();
            pontoDe = null;
            if (braco) {
                Matrix4f m = HandTrack.held(e, true, partial);
                if (m == null) {
                    return false;
                }
                // the middle of the arm (its box runs 12 px down from the shoulder)
                pontoDe = m.transformPosition(new Vector3f(-1 / 16f, -4 / 16f, 0)).add(a.rel(e.getPosition(partial)));
            }
            Vec3 onde = e.getPosition(partial), rel = onde.subtract(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
            Vector3f base = a.rel(onde).sub((float) rel.x, (float) rel.y, (float) rel.z);
            Aura.copia(e, rel, partial, new VertexConsumer() {
                @Override
                public VertexConsumer addVertex(float x, float y, float z) {
                    if (n * 3 + 3 > p.length) {
                        p = Arrays.copyOf(p, p.length * 2);
                    }
                    p[n * 3] = x + base.x;
                    p[n * 3 + 1] = y + base.y;
                    p[n * 3 + 2] = z + base.z;
                    n++;
                    return this;
                }

                @Override
                public VertexConsumer setColor(int r, int g, int l, int k) {
                    return this;
                }

                @Override
                public VertexConsumer setUv(float u, float v) {
                    return this;
                }

                @Override
                public VertexConsumer setUv1(int u, int v) {
                    return this;
                }

                @Override
                public VertexConsumer setUv2(int u, int v) {
                    return this;
                }

                @Override
                public VertexConsumer setNormal(float x, float y, float z) {
                    return this;
                }
            });
            caixas();
            return n > 0;
        }

        private void caixas() {
            if (c.length < p.length) {
                c = new float[p.length];
                b = new float[p.length];
                livra();
            }
            int fica = 0;
            Vector3f x = new Vector3f(), y = new Vector3f(), z = new Vector3f(), d = new Vector3f();
            for (int q = 0; q + CAIXA <= n; q += CAIXA) {
                float mx = 0, my = 0, mz = 0;
                for (int i = q; i < q + CAIXA; i++) {
                    mx += p[i * 3] / CAIXA;
                    my += p[i * 3 + 1] / CAIXA;
                    mz += p[i * 3 + 2] / CAIXA;
                }
                if (pontoDe != null && pontoDe.distanceSquared(mx, my, mz) > .045f) {
                    continue;
                }
                // the box's own axes, so that what is drawn on it turns with it
                ponto(x, q + 1).sub(p[q * 3], p[q * 3 + 1], p[q * 3 + 2]);
                ponto(y, q + 3).sub(p[q * 3], p[q * 3 + 1], p[q * 3 + 2]);
                float lx = Math.max(1.0e-4f, x.length()), ly = Math.max(1.0e-4f, y.length());
                x.div(lx);
                y.div(ly);
                z.set(x).cross(y);
                for (int i = 0; i < CAIXA; i++) {
                    int o = (q + i) * 3, para = (fica + i) * 3;
                    d.set(p[o] - mx, p[o + 1] - my, p[o + 2] - mz);
                    b[para] = d.dot(x) + q * .37f;
                    b[para + 1] = d.dot(y) + q * .11f;
                    b[para + 2] = d.dot(z);
                    p[para] = p[o];
                    p[para + 1] = p[o + 1];
                    p[para + 2] = p[o + 2];
                    c[para] = mx;
                    c[para + 1] = my;
                    c[para + 2] = mz;
                }
                fica += CAIXA;
            }
            n = fica;
        }

        private Vector3f ponto(Vector3f v, int i) {
            return v.set(p[i * 3], p[i * 3 + 1], p[i * 3 + 2]);
        }

        // f: how strong the rim is; den: how cracked with light (0 = not)
        void desenha(UltAto a, float f, float den) {
            if (n == 0 || f <= .01f && den <= .01f) {
                return;
            }
            int cabe = p.length / 3;
            if (m == null || faces < cabe / 4) {
                livra();
                faces = cabe / 4;
                int[] ix = new int[faces * 6];
                for (int i = 0; i < faces; i++) {
                    System.arraycopy(new int[] {i * 4, i * 4 + 1, i * 4 + 2, i * 4, i * 4 + 2, i * 4 + 3}, 0, ix, i * 6, 6);
                }
                m = new Mesh(ix);
            }
            m.data(0, 3, p).data(4, 3, c).data(5, 3, b);
            m.change(0, n * 3);
            m.change(4, n * 3);
            m.change(5, n * 3);
            m.usa = n / 4 * 6;
            if (f > .01f) {
                a.desenha("fs_contorno", m, 0, UltGl.ALFA, rim.set("uF", f));
            }
            if (den > .01f) {
                a.desenha("fs_contorno", m, 0, UltGl.ALFA, racha.set("uDen", den));
            }
        }
    }

    // Small bolts that take another way every tick.
    static final class Raiozinhos extends Uma {
        private static final int MAX = 14, PASSOS = 6, POR = PASSOS * 18;
        private final float[] p = new float[MAX * POR * 3], h = new float[MAX * POR];
        private final Vals u = new Vals().set("uPal", ROXO);
        private int n;

        void zera() {
            n = 0;
        }

        // From p: tk the tick, i which one, comp how long, w how thick.
        void torto(Vector3f de, int tk, int i, float comp, float w, float calor) {
            if ((n + 1) * POR > h.length) {
                return;
            }
            Vector3f[] pts = new Vector3f[PASSOS + 1];
            pts[0] = new Vector3f(de);
            Vector3f d = FreezaPecas.v3(ha(tk * 3.1 + i), ha(tk * 5.7 + i * 2.3), ha(tk * 7.9 + i * 4.1)).normalize();
            for (int j = 0; j < PASSOS; j++) {
                pts[j + 1] = mais(pts[j], d, comp / PASSOS).add(FreezaPecas.v3(ha(tk + i * 9 + j), ha(tk * 2 + i * 7 + j), ha(tk * 3 + i * 5 + j)).mul(comp * .42f));
            }
            Vector3f[][] s = new Vector3f[PASSOS + 1][3];
            for (int j = 0; j <= PASSOS; j++) {
                d.set(pts[Math.min(j + 1, PASSOS)]).sub(pts[Math.max(j - 1, 0)]).normalize();
                Vector3f x = new Vector3f(d.y + .3f, -d.x + .2f, d.x - d.z).cross(d).normalize(), y = new Vector3f(d).cross(x);
                float q = w * (float) Math.sin(Math.PI * (j + .35) / (PASSOS + .7));
                for (int k = 0; k < 3; k++) {
                    s[j][k] = mais(mais(pts[j], x, (float) Math.cos(k * 2.094) * q), y, (float) Math.sin(k * 2.094) * q);
                }
            }
            int o = n * POR;
            for (int j = 0; j < PASSOS; j++) {
                for (int k = 0; k < 3; k++) {
                    Vector3f a = s[j][k], b = s[j][(k + 1) % 3], c = s[j + 1][k], e = s[j + 1][(k + 1) % 3];
                    for (Vector3f v : new Vector3f[] {a, c, b, b, c, e}) {
                        p[o * 3] = v.x;
                        p[o * 3 + 1] = v.y;
                        p[o * 3 + 2] = v.z;
                        h[o++] = calor;
                    }
                }
            }
            n++;
        }

        private static double ha(double x) {
            return FreezaPecas.ha(x) - .5;
        }

        void desenha(UltAto a) {
            if (n == 0) {
                return;
            }
            if (m == null) {
                int[] ix = new int[h.length];
                Arrays.setAll(ix, i -> i);
                m = new Mesh(ix).data(0, 3, p).data(5, 1, h);
            }
            m.change(0, n * POR * 3);
            m.change(5, n * POR);
            m.usa = n * POR;
            a.desenha("fs_faisca", m, 0, UltGl.SOLIDA, u);
        }
    }

    // ---------- the sun ----------

    static final class Astro extends Uma {
        private final boolean domo;
        private final Vals u = new Vals().set("uPal", SOL), halo = new Vals().set("uPal", SOL).set("uHal", 1).set("uOnd", 0);

        // grao: how fine its points are; onda: how much its edge boils
        Astro(boolean domo, float grao, float onda) {
            this.domo = domo;
            u.set("uDo", domo ? 1 : 0).set("uGrao", grao).set("uOnd", onda).set("uHal", 0);
            halo.set("uGrao", grao);
        }

        private static Mesh meia(int w, int h) {
            float[] p = new float[(w + 1) * (h + 1) * 3];
            int[] ix = new int[w * h * 6];
            int o = 0, q = 0;
            for (int j = 0; j <= h; j++) {
                for (int i = 0; i <= w; i++) {
                    double a = i / (double) w * Math.PI * 2, b = j / (double) h * Math.PI * .5;
                    p[o++] = (float) (-Math.cos(a) * Math.sin(b));
                    p[o++] = (float) Math.cos(b);
                    p[o++] = (float) (Math.sin(a) * Math.sin(b));
                    if (i < w && j < h) {
                        int k = j * (w + 1) + i, e = k + w + 1;
                        for (int x : new int[] {k, e, k + 1, e, e + 1, k + 1}) {
                            ix[q++] = x;
                        }
                    }
                }
            }
            return new Mesh(ix).data(0, 3, p);
        }

        // frio: how much of it is crust; rasga: how torn from the top; dentro: the eye is in it
        void desenha(UltAto a, Vector3f p, float r, float alto, float giro, float calor, float frio, float rasga, boolean dentro) {
            if (r <= .01f) {
                return;
            }
            if (m == null) {
                m = domo ? meia(120, 40) : UltGl.sphere(72, 40);
            }
            if (!domo) {
                a.desenha("fs_sol", m, 0, UltGl.ALFA, halo.mat("modelMatrix", UltAto.lugar(p, r * 1.42f)).set("uGi", giro));
            }
            // still whole, its far side is behind the near one: not drawn at all
            a.desenha("fs_sol", m, 0, dentro || rasga > 0 ? UltGl.SOLIDA : UltGl.CONTORNO, u.mat("modelMatrix", new Matrix4f().translation(p).scale(r, alto, r)).set("uGi", giro).set("uCal", calor).set("uFrio", frio).set("uRas", rasga));
        }
    }

    // Arcs of fire: out of a point of the skin, up, round and back into another.
    static final class Arcos {
        final Lote l = new Lote("fs_arco", UltGl.SOLIDA, SOL, () -> Fogo.tubo(34, 7), 3, 4, 5, 4, 4, 4);
        private int k;

        // vao: how far apart its feet are; meio: only on the upper half
        void um(Sorte r, float agora, float vao, boolean meio, float alt, float w, float t, float dura) {
            double a = r.d() * 6.28, y = meio ? .12 + .8 * r.d() : r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
            Vector3f d0 = FreezaPecas.v3(Math.cos(a) * q, y, Math.sin(a) * q), d1 = mais(d0, FreezaPecas.solto(r), vao);
            if (meio) {
                d1.y = Math.max(d1.y, .08f);
            }
            d1.normalize();
            l.mais(agora, t, dura, d0.x, d0.y, d0.z, alt, d1.x, d1.y, d1.z, w, t, dura, FreezaPecas.ha(k++ * 3.3), 0);
        }

        void desenha(UltAto a, float t, Vector3f c, float r, float alto, float frio) {
            if (r > .02f) {
                l.u.set("uCe", c.x, c.y, c.z).set("uEx", r, alto, r).set("uFr", frio);
                l.desenha(a, t);
            }
        }
    }
}
