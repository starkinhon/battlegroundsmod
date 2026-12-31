// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.client.outfit.SodeNoShirayukiRenderer;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

// What Rukia's moves are made of (forja/rukia-remake/site/golpes/gelo.js, approved 2026-12-31): one ice for everything, in shells
// bent by their shader and in small loose pieces. The shapes are kept from one attack to the next.
final class RukiaPecas {
    // a pixel of a player's model
    static final float PX = .9375f / 16;
    private static final Map<String, Mesh> FORMAS = new HashMap<>();

    private RukiaPecas() {
    }

    private static Mesh forma(String nome, Supplier<Mesh> faz) {
        return FORMAS.computeIfAbsent(nome, k -> faz.get());
    }

    // One of its shells (u, angle, which layer), solid or seen through.
    static final class Peca {
        private final String shader;
        private final int nu, nv, nc, modo;
        final Vals u = new Vals();

        Peca(String shader, int nu, int nv, int nc, boolean solida) {
            this.shader = "rk_" + shader;
            this.nu = nu;
            this.nv = nv;
            this.nc = nc;
            modo = solida ? UltGl.SOLIDA : UltGl.DUAS;
        }

        void desenha(UltAto a, Espaco e) {
            if (e != null) {
                e.olha(a, u);
            }
            a.desenha(shader, forma(nu + "x" + nv + "x" + nc, () -> KamePecas.casca(nu, nv, nc)), 0, modo, u);
        }
    }

    static Peca fita() {
        return new Peca("fita", 150, 7, 2, false);
    }

    static Peca flor(int petalas) {
        Peca p = new Peca("flor", 18, 12, petalas, true);
        p.u.set("uN", petalas).set("uUp", 0, 1, 0);
        return p;
    }

    // A snow crystal of glass: where, which way it looks; f = radius, grown, turned, which one; quebra: it cracks.
    static final class Cristal {
        private final Vals u = new Vals();

        Cristal(float brilho) {
            u.set("uLu", brilho).set("uZ", 0);
        }

        void desenha(UltAto a, Espaco e, Vector3f p, Vector3f d, float raio, float cresceu, float giro, float qual, float quebra) {
            u.set("uP", p.x, p.y, p.z).set("uD", d.x, d.y, d.z).set("uF", raio, cresceu, giro, qual).set("uZ", quebra);
            if (e != null) {
                e.olha(a, u);
            }
            a.desenha("rk_cristal", forma("quadro", UltGl::quad), 0, UltGl.ALFA, u);
        }
    }

    // ---------- small loose pieces ----------

    static Lote cacos(float peso, float chato, float claro) {
        Lote l = new Lote("rk_caco", UltGl.SOLIDA, 0, () -> UltGl.ball(0, false), 3, 4, 5, 4, 4, 4);
        l.u.set("uG", peso).set("uAch", chato).set("uCla", claro);
        return l;
    }

    static Lote neve(float cai) {
        Lote l = new Lote("rk_neve", UltGl.SOLIDA, 0, RukiaPecas::floco, 3, 4, 5, 4, 4, 4);
        l.u.set("uCai", cai);
        return l;
    }

    static Lote bruma(float alto, float forca) {
        Lote l = new Lote("rk_bruma", UltGl.ALFA, 0, () -> UltGl.ball(3, false), 3, 4, 5, 4, 4, 3);
        l.u.set("uAlto", alto).set("uFo", forca);
        return l;
    }

    static Lote fagulhas(boolean ouro) {
        Lote l = new Lote("rk_fagulha", UltGl.SOLIDA, 0, RukiaPecas::losango, 3, 4, 5, 4, 4, 3);
        if (ouro) {
            l.u.set("uC1", 1.35f, 1.22f, .8f).set("uC2", 1.1f, .6f, .12f);
        } else {
            l.u.set("uC1", .95f, 1.2f, 1.35f).set("uC2", .05f, .25f, 1.1f);
        }
        return l;
    }

    // Flowers of frost and blades of ice.
    static Lote jardim() {
        return new Lote("rk_jardim", UltGl.SOLIDA, 0, RukiaPecas::moita, 3, 4, 5, 4);
    }

    private static Mesh floco() {
        float[] p = new float[21];
        int[] ix = new int[18];
        for (int i = 0; i < 6; i++) {
            p[3 + i * 3] = (float) Math.cos(i * Math.PI / 3);
            p[4 + i * 3] = (float) Math.sin(i * Math.PI / 3);
            ix[i * 3 + 1] = 1 + i;
            ix[i * 3 + 2] = 1 + (i + 1) % 6;
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static Mesh losango() {
        return new Mesh(new int[] {0, 2, 4, 2, 1, 4, 1, 3, 4, 3, 0, 4, 2, 0, 5, 1, 2, 5, 3, 1, 5, 0, 3, 5}).data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1);
    }

    private static Mesh moita() {
        float[] p = new float[7 * 18 * 3];
        int[] ix = new int[7 * 10 * 6];
        int o = 0, q = 0;
        for (int k = 0; k < 7; k++) {
            int b = o / 3;
            for (int i = 0; i <= 5; i++) {
                for (int j = 0; j <= 2; j++) {
                    p[o++] = i / 5f;
                    p[o++] = j - 1;
                    p[o++] = k;
                    if (i < 5 && j < 2) {
                        int a = b + i * 3 + j;
                        for (int n : new int[] {a, a + 3, a + 1, a + 1, a + 3, a + 4}) {
                            ix[q++] = n;
                        }
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- the frost on the ground ----------

    // Up to eight patches laid over the finished picture, on whatever stands there. It works for who draws straight on the
    // game's picture too, and for several attacks at once.
    static final class Geada {
        private static final int MAX = 8;
        private final float[] a = new float[MAX * 4], b = new float[MAX * 4], c = new float[MAX * 4];
        private final Vals u = new Vals().set("uGeA", a).set("uGeB", b).set("uGeC", c);
        private int n;
        private float risca;

        void limpa() {
            n = 0;
            risca = 0;
            u.set("uRis", 0, 0, 0, 0).set("uRisF", 0, 0);
        }

        boolean cheia() {
            return n == MAX;
        }

        // From the anchor: the middle, how far it got, how strong.
        void mancha(Vector3f p, float raio, float forca) {
            mancha(p, raio, forca, 0, 0, 0);
        }

        // floco: the radius of the snow crystal drawn in it (0 = none), which one, how clear.
        void mancha(Vector3f p, float raio, float forca, float floco, float qual, float claro) {
            poe(p, raio, forca, 0, 1, 0, floco, qual, claro, p.y - 2.2f, p.y + 2.2f);
        }

        // Along a way: from p towards (dx, dz), up to comp.
        void faixa(Vector3f p, float ate, float forca, float dx, float dz, float comp, float baixo, float alto) {
            poe(p, ate, forca, dx, dz, comp, 0, 1, 0, baixo, alto);
        }

        void poe(Vector3f p, float raio, float forca, float dx, float dz, float comp, float floco, float qual, float claro, float baixo, float alto) {
            if (n == MAX || forca < .004f || raio <= 0) {
                return;
            }
            int o = n++ * 4;
            quatro(a, o, p.x, p.z, raio, forca);
            quatro(b, o, dx, dz, comp, floco);
            quatro(c, o, qual, claro, baixo, alto);
            u.set("uOndeY", p.y);
        }

        private static void quatro(float[] v, int o, float x, float y, float z, float w) {
            v[o] = x;
            v[o + 1] = y;
            v[o + 2] = z;
            v[o + 3] = w;
        }

        // The cold line her blade draws round there: how much of the turn is done, how strong.
        void risco(Vector3f p, float raio, float volta, float forca) {
            risca = forca;
            u.set("uRis", p.x, p.z, raio, volta).set("uRisF", forca, 0).set("uOndeY", p.y);
            riscoRaio = raio + 1;
            riscoX = p.x;
            riscoZ = p.z;
        }

        private float riscoRaio, riscoX, riscoZ;

        void desenha(UltAto ato) {
            if (n == 0 && risca < .004f || FxPost.sceneDepth() == 0) {
                return;
            }
            float x = riscoX, z = riscoZ, y = u.get("uOndeY");
            if (n > 0) {
                x = z = 0;
                for (int i = 0; i < n; i++) {
                    x += a[i * 4] / n;
                    z += a[i * 4 + 1] / n;
                }
            }
            float r = risca < .004f ? 0 : (float) Math.hypot(riscoX - x, riscoZ - z) + riscoRaio;
            for (int i = 0; i < n; i++) {
                r = Math.max(r, (float) Math.hypot(a[i * 4] - x, a[i * 4 + 1] - z) + a[i * 4 + 2] + 4);
            }
            u.set("uQts", n).set("uOnde", x, z, r, y);
            UltGl.texture("uProf", FxPost.sceneDepth());
            UltGl.texture("uCena", FxPost.sceneColor());
            ato.desenha("rk_geada", forma("quadro", UltGl::quad), 0, UltGl.ALFA, u);
        }
    }

    // ---------- her sword ----------

    // Where the held sword was drawn, as the game drew it: from the camera of that moment.
    private record Mao(Matrix4f m, Vec3 cam, double quando) {
    }

    private static final Map<Integer, Mao> MAOS = new HashMap<>();

    static void visto(LivingEntity e, ItemStack stack, PoseStack pose) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vector3f p = pose.last().pose().getTranslation(new Vector3f());
        // the inventory's little picture of her, or a shadow pass
        if (cam.add(p.x, p.y, p.z).distanceToSqr(e.getPosition(UltCena.parcial())) > 16 * e.getScale() * e.getScale()) {
            return;
        }
        pose.pushPose();
        Minecraft.getInstance().getItemRenderer().getModel(stack, e.level(), e, e.getId()).applyTransform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, pose, false);
        pose.translate(-.5f, -.5f, -.5f);
        SodeNoShirayukiRenderer.toThirdPerson(pose);
        MAOS.put(e.getId(), new Mao(new Matrix4f(pose.last().pose()), cam, UltCena.agora()));
        pose.popPose();
    }

    static void esquece() {
        MAOS.clear();
    }

    static final class Espada {
        private final Vals u = new Vals();

        private static Matrix4f onde(UltAto a) {
            Mao m = MAOS.get(a.dono);
            return m == null || Math.abs(UltCena.agora() - m.quando) > .12 ? null : new Matrix4f().translation(a.rel(m.cam)).mul(m.m);
        }

        // A point along the blade (the page's pixels: 0 the guard, 26 the tip), or null when nobody sees her holding it.
        static Vector3f ponta(UltAto a, float px) {
            Matrix4f m = onde(a);
            return m == null ? null : m.transformPosition(new Vector3f((px - 2.465f) / 32, .91f / 32, .15f / 32));
        }

        // cristal: how much of the blade turned, from the guard; branca: all of it white (the Bankai)
        void desenha(UltAto a, float cristal, float branca) {
            Matrix4f m = cristal < .01f && branca < .01f ? null : onde(a);
            float[] d = m == null ? null : SodeNoShirayukiRenderer.malha();
            if (d == null) {
                return;
            }
            Mesh malha = forma("espada", () -> {
                int n = d.length / 8;
                float[] p = new float[n * 3], t = new float[n * 2], q = new float[n * 3];
                int[] ix = new int[n];
                for (int i = 0; i < n; i++) {
                    System.arraycopy(d, i * 8, p, i * 3, 3);
                    System.arraycopy(d, i * 8 + 3, t, i * 2, 2);
                    System.arraycopy(d, i * 8 + 5, q, i * 3, 3);
                    ix[i] = i;
                }
                return new Mesh(ix).data(0, 3, p).data(1, 3, q).data(2, 2, t);
            });
            a.desenha("rk_espada", malha, 0, UltGl.COLA, u.mat("modelMatrix", m).set("uCr", cristal).set("uBra", branca)
                    .set("uIm", Minecraft.getInstance().getTextureManager().getTexture(SodeNoShirayukiRenderer.TEXTURE).getId()));
        }
    }

    // ---------- the white kimono ----------

    static final class Quimono {
        private final Peca saia = new Peca("saia", 40, 96, 1, true), manga = new Peca("manga", 22, 40, 2, true), laco = new Peca("laco", 44, 10, 6, true), flor = flor(12);
        private final Espaco e = new Espaco();

        private static void poe(Vals u, String nome, Vector3f p) {
            u.set(nome, p.x, p.y, p.z);
        }

        // vestiu: how much of it is on; neve: how much already went as snow
        void desenha(AtoShika a, LivingEntity quem, float vestiu, float neve) {
            Vector3f pes = a.rel(quem.getPosition(UltCena.parcial()));
            e.poe(pes, 0, 1);
            Matrix4f corpo = a.parte(quem, 4), cabeca = a.parte(quem, 5);
            Vector3f o = no(corpo, pes, 0, -11, 0), fr = no(corpo, pes, 0, -11, 10).sub(o).normalize(), cabo = Espada.ponta(a, -7);
            poe(saia.u, "uO", o);
            poe(saia.u, "uFr", fr);
            poe(laco.u, "uFr", fr);
            poe(laco.u, "uO", no(corpo, pes, 0, -9.2f, 0));
            poe(laco.u, "uCb", cabo == null ? o : cabo.sub(pes));
            for (int i = 0; i < 2; i++) {
                Matrix4f braco = a.parte(quem, i);
                float x = i == 0 ? -.5f : .5f;
                poe(manga.u, "uA" + i, no(braco, pes, x, .6f, 0));
                poe(manga.u, "uB" + i, no(braco, pes, x, -9.4f, 0));
            }
            saia.u.set("uCr", UltAto.cl(vestiu * 1.5f, 0, 1) * 1.01f).set("uSo", neve);
            manga.u.set("uCr", UltAto.cl(vestiu * 1.6f - .3f, 0, 1) * 1.01f).set("uSo", neve);
            laco.u.set("uCr", UltAto.su(vestiu * 1.8f - .7f)).set("uSo", neve);
            saia.desenha(a, e);
            manga.desenha(a, e);
            laco.desenha(a, e);
            if (vestiu > .5f && neve < .6f) {
                Vector3f c = no(cabeca, pes, 4.3f, 6.4f, 1.6f), n = no(cabeca, pes, 9, 8.6f, 4).sub(c).normalize();
                poe(flor.u, "uP", c);
                poe(flor.u, "uUp", n);
                flor.u.set("uF", .24f * (1 - UltAto.su(neve * 1.6f)), UltAto.su(vestiu * 2 - 1), 0, 7.3f);
                flor.desenha(a, e);
            }
        }

        private static Vector3f no(Matrix4f parte, Vector3f pes, float x, float y, float z) {
            return parte.transformPosition(new Vector3f(x * PX, y * PX, z * PX)).sub(pes);
        }
    }
}
