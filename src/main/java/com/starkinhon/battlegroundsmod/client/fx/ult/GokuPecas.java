// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.client.fx.Aura;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// What Goku's moves are made of (forja/goku-remake/site/golpes/raio.js, estouro.js and ki.js, approved 2026-12-30): ki that is
// light, white in its heart and fading into its colour, never a painted skin.
final class GokuPecas {
    static final int AZUL = 0, VERMELHO = 1, GENKI = 2;

    private GokuPecas() {
    }

    // the page's random number of one thing
    static float ha(double n) {
        double s = Math.sin(n * 91.7 + 47.3) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    static Mesh fita(int n) {
        float[] p = new float[(n + 1) * 6];
        int[] ix = new int[n * 6];
        for (int i = 0, q = 0; i <= n; i++) {
            p[i * 6] = p[i * 6 + 3] = i / (float) n;
            p[i * 6 + 2] = -1;
            p[i * 6 + 5] = 1;
            if (i < n) {
                for (int k : new int[] {i * 2, i * 2 + 1, i * 2 + 2, i * 2 + 2, i * 2 + 1, i * 2 + 3}) {
                    ix[q++] = k;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- one of each: the beam, the light in a ball, the glass ball, the wave ----------

    // The box round the beam: its two ends closed to a point.
    private static Mesh tubo() {
        Mesh m = Fogo.tubo(10, 24);
        return m.molda(q -> {
            int i = Math.round(q[0] * 10);
            q[0] = i == 0 ? 0 : i == 10 ? 1 : (i - 1) / 8f * .998f + .001f;
        });
    }

    static final class Raio {
        private Mesh m;
        private final Vals u = new Vals();

        Raio(int pal, float luz, boolean tranca) {
            u.set("uPal", pal).set("uH", luz).set("uTr", tranca ? 1 : 0);
        }

        // from a to b; r its thickness; it shows between de and ate (blocks from a); boca: how thin it starts
        void desenha(UltAto a, float t, Vector3f de, Vector3f para, float r, float ini, float fim, float boca, float forca) {
            if (r <= .004f || fim - ini <= .02f || forca <= .01f || de.distanceSquared(para) < 1.0e-4f) {
                return;
            }
            if (m == null) {
                m = tubo();
            }
            a.desenha("gk_raio", m, 0, UltGl.ALFA, u.set("uA", de.x, de.y, de.z).set("uB", para.x, para.y, para.z).set("uF", r, ini, fim, boca).set("uK", t).set("uFo", forca));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // vidro: the Mini Genki Dama's glass; if not, plain light
    static final class Bola {
        private final boolean vidro;
        private Mesh m;
        private final Vals u = new Vals();

        Bola(int pal, float luz, float sopro) {
            vidro = false;
            u.set("uPal", pal).set("uH", luz).set("uPu", sopro).set("uDi", 0, 0, 1);
        }

        Bola(int pal, float luz, float forca, boolean vidro) {
            this.vidro = vidro;
            u.set("uPal", pal).set("uH", luz).set("uFo", forca).set("uEst", 1).set("uSo", 0).set("uOn", 0);
        }

        void rumo(Vector3f d) {
            u.set("uDi", d.x, d.y, d.z);
        }

        void desenha(UltAto a, float t, Vector3f p, float r, float some) {
            if (r <= .004f || some >= 1) {
                return;
            }
            if (m == null) {
                m = UltGl.sphere(24, 16);
            }
            u.set("uO", p.x, p.y, p.z, r).set("uK", t);
            if (!vidro) {
                u.set("uFo", 1 - some);
            }
            a.desenha(vidro ? "gk_bola" : "gk_luz", m, 0, UltGl.ALFA, u);
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // The wave ahead of a blow, hollow inside.
    static final class Crista {
        private Mesh m;
        private final Vals u = new Vals();

        Crista(int pal) {
            u.set("uPal", pal).set("uOco", 1);
        }

        void desenha(UltAto a, float t, Vector3f c, Vector3f d, float r, float some) {
            if (r <= .01f || some >= 1) {
                return;
            }
            if (m == null) {
                m = Fogo.tubo(36, 72);
            }
            a.desenha("gk_crista", m, 0, UltGl.SOLIDA, u.set("uC", c.x, c.y, c.z).set("uD", d.x, d.y, d.z).set("uR2", r, some).set("uK", t));
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }

    // ---------- the beam coming apart ----------

    static Lote jatos(int pal) {
        return new Lote("gk_jato", UltGl.ALFA, pal, () -> fita(44), 3, 4, 5, 4, 4, 4, 7, 2);
    }

    // Where each jet comes down, for the ground there.
    interface Chao {
        float em(float x, float z);
    }

    // Jets round c: most follow the way of the beam (rx, rz), few go back. roda: all round
    static void parte(Lote l, Sorte r, int n, Vector3f c, float b, float rx, float rz, float t, float dura, float g, boolean roda, Chao chao) {
        for (int i = 0; i < n; i++) {
            double a = ((i + .75 * r.d()) / n * 2 - 1) * (roda ? 3.14 : 2.75), fr = roda ? .8 : .55 + .45 * Math.cos(a * .5), al = r.d(), d = b * (1.5 + 1.5 * r.d()) * fr * (1.25 - .45 * al),
                    h = b * (.35 + 2.7 * al * al + .4 * r.d()), s = Math.sin(a), k = Math.cos(a), to = (r.d() - .5) * b * .9;
            Vector3f p = vira(s * .3, .3 * r.d(), k * .3, rx, rz).add(c), m = vira(s * d * .62 + k * to, h, k * d * .62 - s * to, rx, rz).add(c), f = vira(s * d, 0, k * d, rx, rz).add(c);
            f.y = chao.em(f.x, f.z);
            float ini = t + .05f * r.f(), vida = dura * (.75f + .5f * r.f()), gr = g * (.45f + .85f * r.f());
            l.mais(t, ini, vida, p.x, p.y, p.z, ini, m.x, m.y, m.z, vida, f.x, f.y, f.z, gr, ha(i + 3) * 40, p.distance(m) + m.distance(f));
        }
    }

    // The page's +z turned to where the blow goes.
    static Vector3f vira(double x, double y, double z, float rx, float rz) {
        return v3(x * rz + z * rx, y, -x * rx + z * rz);
    }

    // ---------- the snap of a blow ----------

    static final class Farpas {
        final Lote l;
        private int k;

        Farpas(int pal) {
            l = new Lote("gk_farpa", UltGl.SOLIDA, pal, () -> Fogo.tubo(9, 5), 3, 4, 5, 4, 4, 3);
        }

        // e: the axis of the blow; chato 0 a ball, 1 a disc against it; vai: how much it pulls ahead
        void mais(Sorte r, float agora, int n, Vector3f p, Vector3f e, float t, float comp, float g, float chato, float vai, float dura, float ang, float arco) {
            Vector3f x = (Math.abs(e.y) > .93f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(e).normalize(), y = new Vector3f(e).cross(x);
            for (int i = 0; i < n; i++) {
                double a = ang + (i + .7 * r.d()) / n * arco, z = vai + (r.d() - .5) * 2 * (1 - chato);
                Vector3f d = new Vector3f(x).mul((float) Math.cos(a)).add(new Vector3f(y).mul((float) Math.sin(a))).add(new Vector3f(e).mul((float) z)).normalize();
                float gr = (float) Math.pow(r.d(), 2.2), ini = t + .015f * r.f(), vida = dura * (.7f + .6f * r.f());
                l.mais(agora, ini, vida, p.x, p.y, p.z, ini, d.x, d.y, d.z, vida, comp * (.35f + .95f * gr), g * (.5f + .8f * gr), ha(k++));
            }
        }
    }

    // ---------- dust ----------

    static final class Poeira {
        final Lote l;
        private final float sem;
        private int k;

        Poeira(float sem) {
            this(sem, 18, 12);
        }

        // rounder, for puffs that go by the eye
        Poeira(float sem, int volta, int alto) {
            this.sem = sem;
            l = new Lote("gk_poeira", UltGl.ALFA, 0, () -> UltGl.sphere(volta, alto), 3, 4, 5, 4, 4, 4);
            l.u.set("uSobe", .4f).set("uFreio", 2.6f).set("uCl", .84f, .77f, .68f).set("uEs", .46f, .39f, .33f).set("uAl", .9f).set("uAce", 1);
        }

        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float r, float piso) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, r, ha(k++ * 1.93 + sem + .7), .9f, piso);
        }

        // Puffs leaving a ring round c: raio how far out they start, forca how fast, vy up, leque < 0 all round (else a fan
        // round the angle rumo, 0 = +z)
        void leva(Sorte r, float agora, int n, Vector3f c, float t, float espalha, float raio, boolean aro, float forca, float vy, float dura, float tam, float leque, float rumo, float folga) {
            for (int i = 0; i < n; i++) {
                double a = leque >= 0 ? rumo + (r.d() - .5) * leque : i * 2.39996 + r.d(), q = raio * (aro ? .8 + .3 * r.d() : Math.sqrt(r.d())), f = forca * (.4 + .8 * r.d()), s = Math.sin(a), k = Math.cos(a);
                um(agora, v3(c.x + s * q, c.y + .1 + .3 * r.d(), c.z + k * q), v3(s * f, vy * r.d(), k * f), t + espalha * r.f(), dura * (.6f + .7f * r.f()), tam * (.55f + .8f * r.f()), c.y + folga);
            }
        }

        void roda(Sorte r, float agora, int n, Vector3f c, float t, float espalha, float raio, float forca, float vy, float dura, float tam) {
            leva(r, agora, n, c, t, espalha, raio, true, forca, vy, dura, tam, -1, 0, .05f);
        }
    }

    // ---------- drops of ki ----------

    static final class Gotas {
        final Lote l;
        private int k;

        Gotas(int pal) {
            l = new Lote("gk_gota", UltGl.SOLIDA, pal, () -> Fogo.tubo(7, 6), 3, 4, 5, 4, 4, 3);
        }

        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float g, float peso) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, peso, dura, g, ha(k++ + 9));
        }
    }

    // ---------- the tongue of fire the Kaioken leaves behind ----------

    static final class Rastros {
        final Lote l;
        private int k;

        Rastros() {
            l = new Lote("gk_rastro", UltGl.SOLIDA, VERMELHO, () -> Fogo.tubo(40, 18), 3, 4, 6, 4, 5, 4, 4, 2);
        }

        void um(float agora, Vector3f a, Vector3f m, Vector3f b, float t, float vai, float dura, float g) {
            l.mais(agora, t, dura, a.x, a.y, a.z, t, m.x, m.y, m.z, vai, b.x, b.y, b.z, dura, g, ha(k++ + 3) * 20);
        }
    }

    // ---------- the ground's energy turning its way up ----------

    static final class Espiral {
        final Lote l;
        private int k;

        Espiral() {
            l = new Lote("gk_espiral", UltGl.SOLIDA, GENKI, () -> Fogo.tubo(34, 6), 3, 4, 5, 4);
        }

        void um(float agora, float ang, float raio, float voltas, float t, float dura, float g) {
            l.mais(agora, t, dura, ang, raio, voltas, ha(k++ + 4), t, dura, g, 0);
        }

        void desenha(UltAto a, float t, Vector3f c, Vector3f alvo) {
            l.u.set("uC", c.x, c.y, c.z).set("uAlvo", alvo.x, alvo.y, alvo.z);
            l.desenha(a, t);
        }
    }

    // ---------- his body as it stood ----------

    // A copy of the body and its skin, to be drawn as strips or as the red image he leaves behind.
    static final class Corpo {
        private final List<float[]> l = new ArrayList<>();
        private final Vec3 onde;
        private final float yaw, luz;
        private final int pele;
        private Mesh m;
        private boolean cantos;

        private Corpo(LivingEntity e, float partial) {
            onde = e.getPosition(partial);
            yaw = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot);
            pele = Olhos.pele(e);
            net.minecraft.core.BlockPos b = net.minecraft.core.BlockPos.containing(e.getX(), e.getY() + 1, e.getZ());
            float ceu = Math.max(0, e.level().getBrightness(LightLayer.SKY, b) - e.level().getSkyDarken()), bloco = e.level().getBrightness(LightLayer.BLOCK, b);
            luz = .3f + .7f * Math.max(ceu, bloco) / 15;
        }

        // Every corner of it, four to a face: place (from his feet), way out, picture.
        List<float[]> pontos() {
            return l;
        }

        // Him as he is right now, drawn on nothing. null = there is no body to copy.
        static Corpo de(LivingEntity e) {
            float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            Corpo c = new Corpo(e, partial);
            Vec3 rel = c.onde.subtract(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition());
            Aura.copia(e, rel, partial, new VertexConsumer() {
                @Override
                public VertexConsumer addVertex(float x, float y, float z) {
                    c.l.add(new float[] {x - (float) rel.x, y - (float) rel.y, z - (float) rel.z, 0, 1, 0, 0, 0});
                    return this;
                }

                @Override
                public VertexConsumer setColor(int r, int g, int b, int a) {
                    return this;
                }

                @Override
                public VertexConsumer setUv(float u, float v) {
                    float[] q = c.l.get(c.l.size() - 1);
                    q[6] = u;
                    q[7] = v;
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
                    float[] q = c.l.get(c.l.size() - 1);
                    q[3] = x;
                    q[4] = y;
                    q[5] = z;
                    return this;
                }
            });
            return c.l.size() < 4 ? null : c;
        }

        private Mesh malha() {
            if (m == null) {
                int n = l.size() / 4 * 4;
                float[] p = new float[n * 3], q = new float[n * 3], t = new float[n * 2];
                int[] ix = new int[n / 4 * 6];
                for (int i = 0; i < n; i++) {
                    System.arraycopy(l.get(i), 0, p, i * 3, 3);
                    System.arraycopy(l.get(i), 3, q, i * 3, 3);
                    System.arraycopy(l.get(i), 6, t, i * 2, 2);
                }
                for (int i = 0; i < n / 4; i++) {
                    System.arraycopy(new int[] {i * 4, i * 4 + 1, i * 4 + 2, i * 4, i * 4 + 2, i * 4 + 3}, 0, ix, i * 6, 6);
                }
                m = new Mesh(ix).data(0, 3, p).data(1, 3, q).data(2, 2, t);
            }
            return m;
        }

        // Ice over it (Rukia): each corner of the body also says which way is out of it, so the ice has a thickness.
        void gelo(UltAto a, Vals u) {
            Mesh q = malha();
            if (!cantos) {
                cantos = true;
                int n = l.size() / 4 * 4;
                float[] c = new float[n * 3];
                // a box is 24 corners in a row, three of them at each of its points: the way out is the three faces' ways together
                for (int i = 0; i < n; i++) {
                    float[] p = l.get(i);
                    for (int j = i / 24 * 24; j < Math.min(n, i / 24 * 24 + 24); j++) {
                        float[] o = l.get(j);
                        if (Math.abs(o[0] - p[0]) + Math.abs(o[1] - p[1]) + Math.abs(o[2] - p[2]) < 1.0e-3f) {
                            c[i * 3] += o[3];
                            c[i * 3 + 1] += o[4];
                            c[i * 3 + 2] += o[5];
                        }
                    }
                }
                q.data(3, 3, c);
            }
            a.desenha("rk_estatua", q, 0, UltGl.VEU, u.mat("modelMatrix", new Matrix4f().translation(a.rel(onde))));
        }

        // The body gone white with the cold, from the feet up: k how far.
        void branco(UltAto a, float k) {
            UltGl.texture("uSkin", pele);
            a.desenha("rk_branco", malha(), 0, UltGl.COLA, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uBranco", k));
        }

        // Him in another shader, wherever m puts him (the points are from his feet).
        void outro(UltAto a, String shader, int modo, Matrix4f m, Vals own) {
            UltGl.texture("uSkin", pele);
            a.desenha(shader, malha(), 0, modo, own.mat("modelMatrix", m));
        }

        Vec3 onde() {
            return onde;
        }

        // which way his body faced, in degrees
        float vira() {
            return yaw;
        }

        // The red image: k 0 whole, 1 gone.
        void fantasma(UltAto a, float k) {
            if (k <= 0 || k >= 1) {
                return;
            }
            UltGl.texture("uSkin", pele);
            Vector3f p = a.rel(onde);
            a.desenha("gk_fantasma", malha(), 0, UltGl.SOLIDA, new Vals().set("uPal", VERMELHO).mat("modelMatrix", new Matrix4f().translation(p)).set("uFm", k));
        }

        // The blue image Vegeta leaves on his way, that goes in little blocks: k 0 whole, 1 gone.
        void copia(UltAto a, float k) {
            if (k >= 1) {
                return;
            }
            UltGl.texture("uSkin", pele);
            a.desenha("vg_fantasma", malha(), 0, UltGl.SOLIDA, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uVida", k));
        }

        // The body in thin strips that slide away: k 0 whole, 1 gone; lado: which way.
        void tiras(UltAto a, float k, Vector3f lado, float abre) {
            if (k <= .001f || k >= .999f) {
                return;
            }
            UltGl.texture("uSkin", pele);
            Vector3f p = a.rel(onde);
            a.desenha("gk_tira", malha(), 30, UltGl.SOLIDA, new Vals().set("uPal", AZUL).mat("modelMatrix", new Matrix4f().translation(p)).set("uTi", k, 0, abre, 30)
                    .set("uBa", p.x, p.y, p.z).set("uLd", lado.x, lado.y, lado.z).set("uLm", luz));
        }

        // Erased in a clash: dark (tinta) and with holes growing in it (vida 0 whole, 1 gone).
        void desfaz(UltAto a, float vida, float tinta) {
            UltGl.texture("uSkin", pele);
            a.desenha("cl_corpo", malha(), 0, UltGl.SOLIDA, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uVida", vida).set("uTinta", tinta));
        }

        // A scratched silhouette over the very body the game drew (Kuririn's Taiyoken): k how much of it.
        void silhueta(UltAto a, float k) {
            if (k <= .003f) {
                return;
            }
            UltGl.texture("uSkin", pele);
            Vector3f p = a.rel(onde);
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-.2f, -14);
            a.desenha("kr_silhueta", malha(), 0, UltGl.ALFA, new Vals().set("uC", p.x, p.y, p.z).set("uSil", k));
            RenderSystem.polygonOffset(0, 0);
            RenderSystem.disablePolygonOffset();
        }

        // The soul of Itadori's B: the same body made of light. des: how far out of him it is; fo: how strong; onda: how much it
        // ripples; puxa: which way its threads are pulled; miolo: how solid its middle is.
        void alma(UltAto a, float t, Vector3f des, float fo, float onda, Vector3f puxa, float miolo) {
            if (fo > .01f) {
                UltGl.texture("uSkin", pele);
                a.desenha("it_alma", malha(), 0, UltGl.VEU, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uK", t).set("uDz", des.x, des.y, des.z).set("uFo", fo).set("uOd", onda)
                        .set("uPuxa", puxa.x, puxa.y, puxa.z).set("uMi", miolo));
            }
        }

        // Itadori's veins under the skin: bat how far from the heart the beat has gone, bracos only the arms.
        void veias(UltAto a, float bat, float fo, boolean bracos) {
            if (fo <= .01f) {
                return;
            }
            Mesh m = malha();
            if (!parado) {
                parado = true;
                m.data(3, 3, repouso());
            }
            UltGl.texture("uSkin", pele);
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-.2f, -14);
            a.desenha("it_veia", m, 0, UltGl.ALFA, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uBat", bat).set("uFo", fo).set("uSoMao", bracos ? 1 : 0));
            RenderSystem.polygonOffset(0, 0);
            RenderSystem.disablePolygonOffset();
        }

        // where each box of a player's skin starts on it, its size, and the corner of the body it stands on (pixels, x to the left)
        private static final int[][] CAIXAS = {{0, 0, 8, 8, 8, -4, 32, -4}, {32, 0, 8, 8, 8, -4, 32, -4}, {16, 16, 8, 12, 4, -4, 24, -2}, {16, 32, 8, 12, 4, -4, 24, -2}, {40, 16, 4, 12, 4, -8, 24, -2}, {40, 32, 4, 12, 4, -8, 24, -2},
                {32, 48, 4, 12, 4, 4, 24, -2}, {48, 48, 4, 12, 4, 4, 24, -2}, {0, 16, 4, 12, 4, -4, 12, -2}, {0, 32, 4, 12, 4, -4, 12, -2}, {16, 48, 4, 12, 4, 0, 12, -2}, {0, 48, 4, 12, 4, 0, 12, -2}};
        private boolean parado;

        // What point of the body standing still each corner is, read from its place on the skin.
        private float[] repouso() {
            float[] r = new float[l.size() / 4 * 12];
            for (int i = 0; i < r.length / 12; i++) {
                float mu = 0, mv = 0;
                for (int k = 0; k < 4; k++) {
                    mu += l.get(i * 4 + k)[6] * 16;
                    mv += l.get(i * 4 + k)[7] * 16;
                }
                int[] c = CAIXAS[2];
                for (int[] x : CAIXAS) {
                    c = mu > x[0] && mu < x[0] + 2 * (x[2] + x[4]) && mv > x[1] && mv < x[1] + x[3] + x[4] ? x : c;
                }
                for (int k = 0; k < 4; k++) {
                    float u = l.get(i * 4 + k)[6] * 64 - c[0], v = l.get(i * 4 + k)[7] * 64 - c[1], w = c[2], p = c[4], x, y, z;
                    if (mv - c[1] < p) {
                        // top and bottom
                        boolean cima = mu - c[0] < p + w;
                        x = u - p - (cima ? 0 : w);
                        y = cima ? 0 : c[3];
                        z = v;
                    } else {
                        y = v - p;
                        x = u < p ? 0 : u < p + w ? u - p : u < 2 * p + w ? w : 2 * w + 2 * p - u;
                        z = u < p ? u : u < p + w ? p : u < 2 * p + w ? 2 * p + w - u : 0;
                    }
                    int o = (i * 4 + k) * 3;
                    r[o] = (c[5] + x) * .0586f;
                    r[o + 1] = (c[6] - y) * .0586f;
                    r[o + 2] = (c[7] + z) * .0586f;
                }
            }
            return r;
        }

        // The copy the Sharingan leaves (Sasuke), moved by desloca: k 0 whole, 1 gone, torn from corte on.
        void vulto(UltAto a, float k, float forte, Vector3f corte, Vector3f desloca) {
            if (k <= 0 || k >= 1) {
                return;
            }
            UltGl.texture("uSkin", pele);
            a.desenha("sk_vulto", malha(), 0, UltGl.VEU, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde).add(desloca))).set("uVida", k).set("uForte", forte)
                    .set("uCorte", corte.x, corte.y, corte.z).set("uCorA", .34f, .015f, .03f).set("uCorB", 1.25f, .10f, .12f));
        }

        // Current running over the skin; so: only round this point (x, y, z, radius), 0 = all of him.
        void corrente(UltAto a, float t, float k, float gor, float... so) {
            if (k > .01f) {
                UltGl.texture("uSkin", pele);
                a.desenha("sk_corrente", malha(), 0, UltGl.ALFA, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uGor", gor).set("uForte", k).set("uK", t)
                        .set("uSo", so.length == 4 ? so : new float[4]));
            }
        }

        // Veins of light that run under the skin (Inumaki's Explode): k how much of it.
        void veias(UltAto a, float t, float k, int pal) {
            if (k > .01f) {
                UltGl.texture("uSkin", pele);
                a.desenha("inu_veia", malha(), 0, UltGl.ALFA, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uFo", k).set("uK", t).set("uPal", pal));
            }
        }

        // Miwa's image in the water: q since it was hit, how strong the ripple, how far gone.
        void agua(UltAto a, float q, float onda, float some) {
            UltGl.texture("uSkin", pele);
            a.desenha("mw_reflexo", malha(), 0, UltGl.VEU, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uRf", q, onda, 0, some));
        }

        // The thin red line round whoever the Sharingan read.
        void marca(UltAto a, float t, float k) {
            if (k > .01f) {
                UltGl.texture("uSkin", pele);
                a.desenha("sk_marca", malha(), 0, UltGl.ALFA, new Vals().mat("modelMatrix", new Matrix4f().translation(a.rel(onde))).set("uGor", .028f).set("uForte", k).set("uK", t));
            }
        }

        // A line of light round him: the same body a little bigger, only what sticks out behind it.
        void borda(UltAto a, float grossa, float... cor) {
            Vector3f p = a.rel(onde);
            a.desenha("km_borda", malha(), 0, UltGl.FUNDO, new Vals().mat("modelMatrix", new Matrix4f().translation(p)).set("uG", grossa).set("uCor", cor));
        }

        // The same body by any shader that takes its skin and modelMatrix: longe, how far from him (null = on him); cola, over the very
        // faces the game drew.
        void veste(UltAto a, String shader, int modo, Vector3f longe, boolean cola, Vals u) {
            UltGl.texture("uSkin", pele);
            Vector3f p = a.rel(onde);
            if (longe != null) {
                p.add(longe);
            }
            if (cola) {
                RenderSystem.enablePolygonOffset();
                RenderSystem.polygonOffset(-.2f, -14);
            }
            a.desenha(shader, malha(), 0, modo, u.mat("modelMatrix", new Matrix4f().translation(p)));
            if (cola) {
                RenderSystem.polygonOffset(0, 0);
                RenderSystem.disablePolygonOffset();
            }
        }

        float yaw() {
            return yaw;
        }

        void livra() {
            if (m != null) {
                m.free();
                m = null;
            }
        }
    }
}
