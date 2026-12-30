// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.Arrays;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

// What every move of Saitama is made of (forja/saitama-remake/site/golpes/ar.js, approved 2026-12-30): he has no energy, so it
// is all squeezed air, steam, earth and his own fists. Pieces are written once and the graphics card moves them by the clock.
final class SaitamaPecas {
    private SaitamaPecas() {
    }

    // the page's random number of one thing
    static float ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    // The preview's own space (x to the side, y up from the ground, z forward) laid somewhere in the world.
    static final class Palco {
        private final Matrix4f m = new Matrix4f(), volta0 = new Matrix4f(), vista = new Matrix4f(), volta = new Matrix4f();
        private final Vector3f olho = new Vector3f(), luz = new Vector3f();
        private final UltAto ato;
        final float yaw;

        // the page's zero at that place, its z the way (dx, dz)
        Palco(UltAto ato, Vec3 zero, double dx, double dz) {
            this(ato, zero, new Vec3(dx, 0, dz), false);
        }

        // the same leaning with the way it goes (a fist thrown up or down)
        static Palco inclinado(UltAto ato, Vec3 zero, Vec3 dir) {
            return new Palco(ato, zero, dir, true);
        }

        private Palco(UltAto ato, Vec3 zero, Vec3 dir, boolean inclina) {
            this.ato = ato;
            double l = Math.hypot(dir.x, dir.z);
            yaw = l < 1.0e-4 ? 0 : (float) Math.atan2(dir.x, dir.z);
            Vector3f p = ato.rel(zero);
            m.translation(p.x, p.y, p.z).rotateY(yaw);
            if (inclina) {
                m.rotateX((float) -Math.atan2(dir.y, l));
            }
            volta0.set(m).invert();
        }

        // from the page to the act's anchor and back
        Vector3f no(float x, float y, float z) {
            return m.transformPosition(new Vector3f(x, y, z));
        }

        Vector3f rumo(float x, float y, float z) {
            return m.transformDirection(new Vector3f(x, y, z));
        }

        Vector3f local(Vec3 p) {
            return volta0.transformPosition(ato.rel(p));
        }

        Vec3 mundo(float x, float y, float z) {
            Vector3f p = no(x, y, z);
            return new Vec3(ato.ancora.x + p.x, ato.ancora.y + p.y, ato.ancora.z + p.z);
        }

        // the ground under a point of the page, in the page's own height
        float chao(float x, float z) {
            Vector3f p = no(x, 0, z);
            float y = UltCena.chao(ato.ancora, p.x, p.z, p.y) - p.y;
            return Math.abs(y) > 9 ? 0 : y;
        }

        // the camera and the light as the page's own space sees them
        Vals daqui(Vals own) {
            vista.set(ato.v.all("viewMatrix")).mul(m);
            volta.set(vista).invert();
            olho.set(volta.m30(), volta.m31(), volta.m32());
            float[] b = ato.v.all("uBola");
            volta0.transformPosition(luz.set(b[0], b[1], b[2]));
            return own.mat("viewMatrix", vista).set("uCam", olho.x, olho.y, olho.z).set("uBola", luz.x, luz.y, luz.z);
        }

        Vals volume(Vals own) {
            return daqui(own).mat("uIV", volta);
        }
    }

    // Many copies of one little shape, each with its own time; hidden outside of it.
    abstract static class Peca {
        final Vals u = new Vals();
        final Palco palco;
        final UltAto ato;
        float ini = 1.0e9f, fim = -1;
        int n;
        Mesh malha;
        private boolean suja;
        private int cabe;
        // what goes to the card, in the places UltGl keeps for it
        float[] a = new float[0], b = a, c = a, d = a;

        Peca(UltAto ato, Palco palco) {
            this.ato = ato;
            this.palco = palco;
        }

        int abre() {
            if (n * 4 >= a.length) {
                int q = Math.max(64, n * 8);
                a = Arrays.copyOf(a, q);
                b = Arrays.copyOf(b, q);
                c = Arrays.copyOf(c, q);
                d = Arrays.copyOf(d, q);
            }
            suja = true;
            return n++ * 4;
        }

        void vale(float t, float dura) {
            ini = Math.min(ini, t);
            fim = Math.max(fim, t + dura);
        }

        abstract Mesh forma();

        abstract void liga(Mesh m);

        abstract int[] lugares();

        // null = nothing to draw now
        Mesh pronta(float t) {
            if (n == 0 || t <= ini || t >= fim) {
                return null;
            }
            if (malha == null || cabe != a.length) {
                if (malha != null) {
                    malha.free();
                }
                malha = forma();
                liga(malha);
                cabe = a.length;
                suja = true;
            }
            if (suja) {
                for (int l : lugares()) {
                    malha.change(l, n * 4);
                }
                suja = false;
            }
            u.set("uK", t);
            return malha;
        }

        void mudou() {
            suja = true;
        }

        // What had not been born yet never comes (every kind keeps its time in the last place of b).
        void cala(float t) {
            for (int i = 3; i < n * 4; i += 4) {
                if (b[i] > t) {
                    b[i] = 1.0e6f;
                }
            }
            suja = true;
        }

        void desenha(String shader, float t, int modo) {
            Mesh m = pronta(t);
            if (m != null) {
                ato.desenha(shader, m, n, modo, palco == null ? u : palco.daqui(u));
            }
        }

        void livra() {
            if (malha != null) {
                malha.free();
                malha = null;
            }
        }
    }

    static void poe(float[] v, int o, float x, float y, float z, float w) {
        v[o] = x;
        v[o + 1] = y;
        v[o + 2] = z;
        v[o + 3] = w;
    }

    static Mesh tubo(int nu, int nv) {
        float[] p = new float[(nu + 1) * (nv + 1) * 3];
        for (int i = 0, o = 0; i <= nu; i++) {
            for (int j = 0; j <= nv; j++, o += 3) {
                p[o] = i / (float) nu;
                p[o + 1] = (float) (j / (double) nv * 2 * Math.PI);
            }
        }
        return grade(p, nu, nv, 0);
    }

    // The triangles of a grid of (nu + 1) by (nv + 1) points; copias more grids after it.
    static Mesh grade(float[] p, int nu, int nv, int copias) {
        int[] ix = new int[nu * nv * 6 * (copias + 1)];
        for (int k = 0, o = 0; k <= copias; k++) {
            for (int i = 0; i < nu; i++) {
                for (int j = 0; j < nv; j++) {
                    int a = k * (nu + 1) * (nv + 1) + i * (nv + 1) + j;
                    ix[o++] = a;
                    ix[o++] = a + nv + 1;
                    ix[o++] = a + 1;
                    ix[o++] = a + 1;
                    ix[o++] = a + nv + 1;
                    ix[o++] = a + nv + 2;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- wisps of wind ----------

    static final class Sopros extends Peca {
        private final int lados;
        private final float sem;

        Sopros(UltAto ato, Palco palco, float sem, float forca, int lados) {
            super(ato, palco);
            this.sem = sem;
            this.lados = lados;
            u.set("uForca", forca).set("uSeg", 0, 0, 0);
        }

        // a curve a, m, b: g thick, comp how much of the way it fills; cor 0 steam, 1 earth
        void mais(Vector3f p0, Vector3f p1, Vector3f p2, float t, float dura, float comp, float g, float cor, float gira) {
            int i = n, o = abre();
            poe(a, o, p0.x, p0.y, p0.z, ha(i * 1.37 + sem));
            poe(b, o, p1.x, p1.y, p1.z, t);
            poe(c, o, p2.x, p2.y, p2.z, dura);
            poe(d, o, g, comp, cor, gira);
            vale(t, dura);
        }

        @Override
        Mesh forma() {
            return tubo(lados, 6);
        }

        @Override
        void liga(Mesh m) {
            m.each(6, 4, a).each(7, 4, b).each(8, 4, c).each(9, 4, d);
        }

        @Override
        int[] lugares() {
            return new int[] {6, 7, 8, 9};
        }

        void desenha(float t) {
            desenha("sa_sopro", t, UltGl.ALFA);
        }
    }

    // ---------- the snap of a blow ----------

    static final class Estalos extends Peca {
        private final Sorte r;

        Estalos(UltAto ato, Palco palco, int sem) {
            super(ato, palco);
            r = new Sorte(sem);
            u.set("uQue", 1.1f, .8f, .42f);
        }

        // q needles out of p, R long; eixo + plano squash them towards the plane across eixo
        void mais(Vector3f p, float t, float dura, float R, int q, Vector3f eixo, float plano) {
            for (int i = 0; i < q; i++) {
                double an = r.d() * 2 * Math.PI, y = r.d() * 2 - 1, w = Math.sqrt(1 - y * y);
                Vector3f e = new Vector3f((float) (Math.cos(an) * w), (float) y, (float) (Math.sin(an) * w));
                if (eixo != null) {
                    float f = e.dot(eixo) * plano;
                    e.sub(eixo.x * f, eixo.y * f, eixo.z * f).normalize();
                }
                float L = R * (.28f + .95f * (float) Math.pow(r.d(), 2.2));
                int o = abre();
                poe(a, o, p.x, p.y, p.z, r.f());
                poe(b, o, e.x, e.y, e.z, t + .02f * r.f());
                poe(c, o, dura * (.6f + .4f * r.f()), L, R * (.035f + .05f * r.f()), 0);
            }
            vale(t, dura + .02f);
        }

        @Override
        Mesh forma() {
            float[] p = new float[18];
            int[] ix = new int[15];
            p[16] = 1;
            for (int i = 0; i < 5; i++) {
                p[i * 3] = (float) Math.sin(i * 2 * Math.PI / 5);
                p[i * 3 + 2] = (float) Math.cos(i * 2 * Math.PI / 5);
                ix[i * 3] = i;
                ix[i * 3 + 1] = (i + 1) % 5;
                ix[i * 3 + 2] = 5;
            }
            return new Mesh(ix).data(0, 3, p);
        }

        @Override
        void liga(Mesh m) {
            m.each(6, 4, a).each(8, 4, b).each(9, 4, c);
        }

        @Override
        int[] lugares() {
            return new int[] {6, 8, 9};
        }

        void desenha(float t) {
            if (pronta(t) != null) {
                ato.solidas = true;
                desenha("sa_estalo", t, UltGl.SOLIDA);
            }
        }
    }

    // ---------- the ground's little stones ----------

    static final class Cacos extends Peca {
        private static final float[] CREME = {.47f, .33f, .22f};
        private final float sem;

        Cacos(UltAto ato, Palco palco, float sem) {
            super(ato, palco);
            this.sem = sem;
            u.set("uGr", 22);
        }

        // On medium quality a third of them stay out.
        static int quantos(int n) {
            return FxConfig.effectQuality() < 2 ? n / 2 : n;
        }

        // x, z in the page (or from the anchor when there is no page), y over the ground there; it takes that ground's colour.
        void mais(float x, float y, float z, Vector3f v, float t, float dura, float g) {
            float h = palco == null ? UltCena.chao(ato.ancora, x, z, 0) : palco.chao(x, z);
            solto(x, h + y, z, h, cor(x, h, z), v, t, dura, g);
        }

        // From that very height, of that colour, down to h.
        void solto(float x, float y, float z, float h, float[] cor, Vector3f v, float t, float dura, float g) {
            int i = n, o = abre();
            poe(a, o, x, y, z, ha(i * 2.11 + sem));
            poe(b, o, v.x, v.y, v.z, t);
            float br = .85f + .3f * ha(i * 3.3 + 1);
            poe(c, o, cor[0] * br, cor[1] * br, cor[2] * br, dura);
            poe(d, o, g, h, 0, 0);
            vale(t, dura);
        }

        // The ground has just been dug: they come to rest on what is left of it.
        void assenta() {
            for (int i = 0; i < n; i++) {
                float x = a[i * 4], z = a[i * 4 + 2], h = palco == null ? UltCena.chao(ato.ancora, x, z, d[i * 4 + 1]) : palco.chao(x, z);
                if (h < d[i * 4 + 1] && h > d[i * 4 + 1] - 6) {
                    d[i * 4 + 1] = h;
                }
            }
            mudou();
        }

        private float[] cor(float x, float y, float z) {
            ClientLevel level = Minecraft.getInstance().level;
            Vector3f p = palco == null ? new Vector3f(x, y, z) : palco.no(x, y, z);
            BlockPos q = BlockPos.containing(ato.ancora.x + p.x, ato.ancora.y + p.y - .5, ato.ancora.z + p.z);
            if (level == null || !level.isLoaded(q)) {
                return CREME;
            }
            // under the grass it is earth
            if (level.getBlockState(q).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK) && ha(n * 5.7 + 2) < .72f) {
                return CREME;
            }
            int k = level.getBlockState(q).getMapColor(level, q).col;
            return k == 0 ? CREME : new float[] {(k >> 16 & 255) / 300f, (k >> 8 & 255) / 300f, (k & 255) / 300f};
        }

        @Override
        Mesh forma() {
            float[] p = new float[72], m = new float[72];
            int[] ix = new int[36];
            for (int f = 0; f < 6; f++) {
                int e = f / 2, s = f % 2 == 0 ? 1 : -1;
                for (int k = 0; k < 4; k++) {
                    int o = (f * 4 + k) * 3;
                    p[o + e] = s * .5f;
                    p[o + (e + 1) % 3] = (k & 1) - .5f;
                    p[o + (e + 2) % 3] = (k >> 1) - .5f;
                    m[o + e] = s;
                }
                int[] q = {0, 1, 2, 2, 1, 3};
                for (int k = 0; k < 6; k++) {
                    ix[f * 6 + k] = f * 4 + q[k];
                }
            }
            return new Mesh(ix).data(0, 3, p).data(1, 3, m);
        }

        @Override
        void liga(Mesh m) {
            m.each(6, 4, a).each(8, 4, b).each(9, 4, c).each(10, 4, d);
        }

        @Override
        int[] lugares() {
            return new int[] {6, 8, 9, 10};
        }

        void desenha(float t) {
            if (pronta(t) != null) {
                ato.solidas = true;
                desenha("sa_lasca", t, UltGl.SOLIDA);
            }
        }
    }
}
