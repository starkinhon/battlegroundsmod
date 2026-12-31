// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

// Miwa's pieces (forja/miwa-remake/site/golpes/mw.js, approved whole 2026-12-31). One idea: still water. Her circle is a mirror of water
// with its rim lit, light leaks from the scabbard's mouth, a cut is a hair and only opens once the blade is back.
final class MiwaPecas {
    static final float PI = (float) Math.PI;

    private interface Ponto {
        void em(float i, float j, float[] p);
    }

    private static Mesh chapa, volta, lua, fio, corte, vaza, luzB, espada;

    private MiwaPecas() {
    }

    private static Mesh plano(int nu, int nv, Ponto f) {
        float[] p = new float[(nu + 1) * (nv + 1) * 3], q = new float[3];
        int[] ix = new int[nu * nv * 6];
        int o = 0, k = 0;
        for (int i = 0; i <= nu; i++) {
            for (int j = 0; j <= nv; j++) {
                f.em(i / (float) nu, j / (float) nv, q);
                System.arraycopy(q, 0, p, o, 3);
                o += 3;
                if (i < nu && j < nv) {
                    int a = i * (nv + 1) + j;
                    for (int x : new int[] {a, a + nv + 1, a + 1, a + 1, a + nv + 1, a + nv + 2}) {
                        ix[k++] = x;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static void bota(float[] p, float x, float y, float z) {
        p[0] = x;
        p[1] = y;
        p[2] = z;
    }

    private static Mesh faixa() {
        return plano(24, 8, (i, j, p) -> bota(p, i * 2 - 1, j * 2 - 1, 0));
    }

    // x to the right, y up and z out of these three, at a place
    private static Matrix4f base(Vector3f x, Vector3f y, Vector3f z, Vector3f p) {
        return new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, p.x, p.y, p.z, 1);
    }

    // ---------- the circle ----------

    static final class Circulo {
        private final Vals u = new Vals();
        private final float[] ondas = new float[24];
        private int n;
        private boolean on;

        Circulo(float sem) {
            u.set("uS", sem).set("uO", ondas);
        }

        void apaga() {
            on = false;
        }

        // agua: how much of it is there; beira: how strong the rim; some: how far gone; fora: how much darker the ground outside; alto, vel:
        // the flames of the rim
        Circulo em(float t, Vector3f c, float r, float agua, float beira, float some, float fora, float alto, float vel) {
            on = r > .05f && some < .999f;
            u.set("uK", t).set("uC", c.x, c.y, c.z, r).set("uM", agua, beira, some, fora).set("uH", alto * (1 - some), vel, beira * (1 - some), 0).set("uL", 1, 0, 0, 0).set("uLd", 1, 0);
            java.util.Arrays.fill(ondas, 0);
            n = 0;
            return this;
        }

        // the ring somebody's step leaves: where, since when, how strong
        Circulo onda(float x, float z, float idade, float forca) {
            if (n < 6 && idade > 0 && idade < 4) {
                ondas[n * 4] = x;
                ondas[n * 4 + 1] = z;
                ondas[n * 4 + 2] = idade;
                ondas[n++ * 4 + 3] = forca;
            }
            return this;
        }

        void lua(float raio, float forca, float escorrega, float vao, float x, float z) {
            u.set("uL", raio, forca, escorrega, vao).set("uLd", x, z);
        }

        void agua(UltAto a) {
            if (on) {
                if (chapa == null) {
                    chapa = plano(1, 1, (i, j, p) -> bota(p, i * 2 - 1, 0, j * 2 - 1));
                }
                a.desenha("mw_agua", chapa, 0, UltGl.ALFA, u);
            }
        }

        void beirada(UltAto a) {
            if (on) {
                if (volta == null) {
                    volta = plano(420, 9, (i, j, p) -> bota(p, i, j, 0));
                }
                a.desenha("mw_beirada", volta, 0, UltGl.ALFA, u);
            }
        }
    }

    // ---------- the draw ----------

    static final class Talho {
        private final Vals u = new Vals();
        private final float t0, gira, dura, sem;

        // f: the middle of the sweep; n: what it turns round; lado: which way
        Talho(Vector3f c, Vector3f f, Vector3f n, float r, float arco, float larg, float t0, float gira, float dura, int lado, float sem) {
            this.t0 = t0;
            this.gira = gira;
            this.dura = dura;
            this.sem = sem;
            Vector3f m = new Vector3f(n).normalize(), x = new Vector3f(f).fma(-f.dot(m), m).normalize(), z = new Vector3f(x).cross(m);
            u.mat("modelMatrix", base(x, m, z, c)).set("uTa", r, arco, larg, lado);
        }

        boolean foi(float t) {
            return t > t0 + gira + dura;
        }

        void desenha(UltAto a, float t) {
            float q = t - t0;
            if (q <= 0 || q >= gira + dura) {
                return;
            }
            if (lua == null) {
                // both faces of the wedge
                Mesh m = plano(180, 9, (i, j, p) -> bota(p, i, (float) Math.pow(j, 1.5), 1));
                float[] p = m.pontos(), dois = java.util.Arrays.copyOf(p, p.length * 2);
                int[] f = m.faces(), g = java.util.Arrays.copyOf(f, f.length * 2);
                for (int i = 0; i < p.length; i++) {
                    dois[p.length + i] = i % 3 == 2 ? -1 : p[i];
                }
                for (int i = 0; i < f.length; i++) {
                    g[f.length + i] = f[i] + p.length / 3;
                }
                lua = new Mesh(g).data(0, 3, dois);
            }
            float k = UltAto.cl(q / gira, 0, 1);
            a.desenha("mw_talho", lua, 0, UltGl.ALFA, u.set("uK", t).set("uTb", 1 - (1 - k) * (1 - k), UltAto.cl((q - gira) / dura, 0, 1), sem, 0));
        }
    }

    // ---------- the thread in the air ----------

    static final class Linha {
        private final Vals u = new Vals();
        private final float t0, corre, dura;

        Linha(Vector3f de, Vector3f ate, float t0, float corre, float dura) {
            this.t0 = t0;
            this.corre = corre;
            this.dura = dura;
            u.set("uA", de.x, de.y, de.z).set("uB", ate.x, ate.y, ate.z);
        }

        void desenha(UltAto a, float t, boolean halo) {
            float q = t - t0;
            if (q <= 0 || q >= corre + dura) {
                return;
            }
            if (fio == null) {
                fio = plano(90, 7, (i, j, p) -> bota(p, i, j * 2 * PI, 0));
            }
            a.desenha("mw_fio", fio, 0, UltGl.ALFA, u.set("uK", t).set("uG", halo ? 1 : 0)
                    .set("uF", UltAto.cl(q / corre, 0, 1) * 1.03f, UltAto.cl((q - corre) / dura, 0, 1), UltAto.exp(-Math.max(0, q - corre) * 9), 0));
        }
    }

    // ---------- the wake on the ground ----------

    static final class Esteira {
        private final Vals u = new Vals();
        private final float t0, fim;

        // corte: it leaves a slit
        Esteira(Vector3f de, Vector3f ate, float t0, float vel, float dura, boolean corte) {
            this.t0 = t0;
            fim = t0 + (corte ? 2.65f : dura + .3f);
            u.set("uA", de.x, de.y, de.z).set("uB", ate.x, ate.y, ate.z).set("uE", t0, vel, dura, corte ? 1 : 0).set("uLg", 2.3f);
        }

        void desenha(UltAto a, float t) {
            if (t > t0 && t < fim) {
                if (chapa == null) {
                    chapa = plano(1, 1, (i, j, p) -> bota(p, i * 2 - 1, 0, j * 2 - 1));
                }
                a.desenha("mw_esteira", chapa, 0, UltGl.ALFA, u.set("uK", t));
            }
        }
    }

    // ---------- the cut on a body ----------

    static final class Corte {
        final int quem;
        final float t0;
        float abre = 1.0e6f, fim = 1.0e6f;
        private final float ang, alt, l, grande, sem;
        private final int lado;
        private final Vals u = new Vals();
        // where it sat the last time it could be seen
        final Vector3f p = new Vector3f(), ao = new Vector3f(1, 0, 0), fora = new Vector3f(0, 0, 1);
        private float s = 1;

        // ang: its slant; alt: pixels under the neck; lado: 1 on the front, -1 on the back; l, grande: how long and how wide it opens
        Corte(int quem, float t0, float ang, float alt, int lado, float l, float grande, float sem) {
            this.quem = quem;
            this.t0 = t0;
            this.ang = ang;
            this.alt = alt;
            this.lado = lado;
            this.l = l;
            this.grande = grande;
            this.sem = sem;
        }

        Corte abre(float quando, float dura) {
            abre = quando;
            fim = quando + dura;
            return this;
        }

        // On the chest as it stands this frame.
        boolean acha(AtoMiwa a) {
            LivingEntity e = AtoSasuke.vivo(quem);
            if (e == null) {
                return false;
            }
            s = UltAto.cl(e.getBbWidth() / .6f, .7f, 4);
            Olhos.querCorpo(quem);
            Matrix4f m = Olhos.tronco(a, quem);
            Vector3f cima;
            if (m != null) {
                p.set(m.transformPosition(new Vector3f(0, alt / 16, 0)));
                cima = m.transformDirection(new Vector3f(0, -1, 0)).normalize();
                fora.set(m.transformDirection(new Vector3f(0, 0, -lado))).normalize();
            } else {
                float y = (float) Math.toRadians(net.minecraft.util.Mth.rotLerp(UltCena.parcial(), e.yBodyRotO, e.yBodyRot));
                p.set(a.rel(e.getPosition(UltCena.parcial()))).add(0, e.getBbHeight() * (.782f - alt * .0326f), 0);
                cima = new Vector3f(0, 1, 0);
                fora.set((float) -Math.sin(y) * lado, 0, (float) Math.cos(y) * lado);
            }
            ao.set(cima).cross(fora).mul((float) Math.cos(ang)).fma((float) Math.sin(ang), cima).normalize();
            return true;
        }

        void desenha(AtoMiwa a, float t) {
            if (t <= t0 || t >= fim || !acha(a)) {
                return;
            }
            if (corte == null) {
                corte = faixa();
                vaza = plano(18, 8, (i, j, p) -> bota(p, i * 2 - 1, j, 0));
            }
            float q = t - abre, g = grande, c = l * (q > 0 ? 1 + .35f * (1 - UltAto.exp(-q * 14)) : 1), e = .17f, forte = q > 0 ? UltAto.exp(-q * 3.4f) : 0;
            float al = q > 0 ? (.35f + .65f * forte) * (1 - UltAto.su((q - .15f) / (.55f * g))) : 0, h = (1 + .55f * g) * (q > 0 ? 1 - UltAto.exp(-q * 18) : 0);
            u.set("uK", t).set("uW", q > 0 ? g * (1 - UltAto.exp(-q * 16)) * UltAto.mx(1, .45f, UltAto.su((q - .15f) / .8f)) : 0, UltAto.su((t - (fim - .5f)) / .5f),
                    q > 0 ? UltAto.exp(-q * 7) : .12f * UltAto.exp(-(t - t0) * 6), sem).set("uX", UltAto.cl((t - t0) / .05f, 0, 1) * 1.05f, al, 0, 0);
            Matrix4f m = base(ao, new Vector3f(fora).cross(ao).normalize(), fora, p).scale(s);
            if (q > 0 && al > .01f) {
                for (int i = 0; i < 2; i++) {
                    a.desenha("mw_vaza", vaza, 0, UltGl.ALFA, u.mat("modelMatrix", new Matrix4f(m).translate(0, 0, i == 0 ? e * .5f : -e * .5f).rotateX(i == 0 ? PI / 2 : -PI / 2).scale(c * .62f, Math.max(h * (i == 0 ? 1 : .6f), .01f), 1)));
                }
            }
            a.desenha("mw_corte", corte, 0, UltGl.ALFA, u.mat("modelMatrix", new Matrix4f(m).translate(0, 0, e).scale(c, 1, 1)));
            a.desenha("mw_corte", corte, 0, UltGl.ALFA, u.mat("modelMatrix", new Matrix4f(m).translate(0, 0, -e).scale(c * .9f, 1, 1)));
        }
    }

    // ---------- the scabbard's light, and the one on the blade ----------

    // e: the way the blade points; f: how strong; ab: the window is open
    static void bainha(UltAto a, float t, Vector3f p, Vector3f e, float f, float ab) {
        if (f <= .02f) {
            return;
        }
        if (luzB == null) {
            luzB = plano(1, 1, (i, j, q) -> bota(q, i * 2 - 1, j * 2 - 1, 0));
        }
        Vector3f d = new Vector3f(e).normalize(), c = a.rel(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()).sub(p), x = new Vector3f(d).cross(c);
        if (x.lengthSquared() < 1.0e-6f) {
            return;
        }
        x.normalize();
        Vector3f n = new Vector3f(x).cross(d);
        float s = .95f * (1 + 1.1f * ab);
        a.desenha("mw_bainha", luzB, 0, UltGl.ALFA, new Vals().set("uK", t).set("uBa", f, 1, 1, 0).mat("modelMatrix", base(x, d, n, new Vector3f(p).fma(.10f, n)).scale(s, s * .62f, s)));
        a.desenha("mw_bainha", luzB, 0, UltGl.ALFA, new Vals().set("uK", t).set("uBa", f * .85f, .75f, 5, 0).mat("modelMatrix", base(x, new Vector3f(d).cross(x), d, p).scale(s * .8f)));
    }

    // Over the sword the game drew. forca: how lit; ate: how far along the blade (blocks of the sculpture).
    static void lamina(UltAto a, float t, Matrix4f m, float forca, float ate) {
        if (m == null || forca <= .01f) {
            return;
        }
        if (espada == null) {
            float[] d = com.starkinhon.battlegroundsmod.client.outfit.MiwaSwordRenderer.malha();
            if (d == null) {
                return;
            }
            int n = d.length / 8;
            float[] p = new float[n * 3];
            int[] ix = new int[n];
            for (int i = 0; i < n; i++) {
                System.arraycopy(d, i * 8, p, i * 3, 3);
                ix[i] = i;
            }
            espada = new Mesh(ix).data(0, 3, p);
        }
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-.2f, -14);
        a.desenha("mw_lamina", espada, 0, UltGl.ALFA, new Vals().set("uK", t).set("uQ", forca, ate).mat("modelMatrix", m));
        RenderSystem.polygonOffset(0, 0);
        RenderSystem.disablePolygonOffset();
    }

    // ---------- drops ----------

    static final class Gotas {
        final Lote l = new Lote("mw_gota", UltGl.SOLIDA, 0, () -> plano(7, 6, (i, j, p) -> bota(p, i, j * 2 * PI, 0)), 9, 4, 10, 4, 6, 3);
        final Sorte r;

        Gotas(int sem, float chao) {
            r = new Sorte(sem);
            chao(chao);
        }

        void chao(float y) {
            l.u.set("uGc", y);
        }

        void uma(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float cai) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, g, cai, r.f());
        }

        // Along a cut, to both sides of it.
        void respingo(float agora, Corte c, float t, int n, float f) {
            for (int i = AtoGoku.n(n); i > 0; i--) {
                float s = r.f() * 2 - 1;
                Vector3f v = new Vector3f(c.ao).mul(s * f * .7f + (r.f() - .5f) * 2).fma((r.f() < .75f ? 1 : -.7f) * f * (.25f + .9f * r.f()), c.fora).add(0, 1.6f * r.f(), 0);
                float d = r.f(), g = r.f();
                uma(agora, new Vector3f(c.p).fma(s * .55f * c.s, c.ao), v, t + .03f * r.f(), .22f + .5f * d * d, .007f + .016f * g * g, 7);
            }
        }
    }
}
