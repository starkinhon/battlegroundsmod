// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Mestre Kame (forja/kame-remake/site/golpes, approved whole 2026-12-30). The pages count in ticks from
// the key; the server's moments (GokuNet.CENA) keep them true.
abstract class AtoMestre extends AtoGoku {
    // a pixel of the model, in blocks
    private static final float PX = .9375f / 16;

    final UltGl.Sorte r;
    // ticks since the key, and the same a frame ago
    float n, nAntes = -1;

    AtoMestre(String volume, int golpe, int dono, Vec3 pos, Vec3 dir, int semente, double agora) {
        super(volume, golpe, dono, pos, dir, agora);
        r = new UltGl.Sorte(semente);
        v.set("uTinge", 0);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        nAntes = n;
        n = (t - INI) * 20;
    }

    // the last moment heard, to set its clock by
    double ouviu;

    @Override
    void ouve(double agora) {
        super.ouve(agora);
        ouviu = agora;
        n = (t - INI) * 20;
    }

    // Draws this body another way while the act lasts (the pose is at its feet). True = it changed the pose.
    boolean molda(LivingEntity e, com.mojang.blaze3d.vertex.PoseStack pose, float partial) {
        return false;
    }

    static float tk(float ticks) {
        return INI + ticks * .05f;
    }

    boolean passou(float tick) {
        return nAntes < tick && n >= tick;
    }

    LivingEntity vivo() {
        return entidade() instanceof LivingEntity l ? l : null;
    }

    static LivingEntity vivo(int id) {
        return Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(id) instanceof LivingEntity l ? l : null;
    }

    // A point of a part of the body as it was last drawn, in the model's pixels (HandTrack.part); null = not drawn.
    Vector3f osso(LivingEntity e, int parte, float x, float y, float z) {
        Matrix4f m = e == null ? null : HandTrack.part(e, parte, UltCena.parcial());
        return m == null ? null : m.transformPosition(new Vector3f(x * PX, y * PX, z * PX)).add(rel(e.getPosition(UltCena.parcial())));
    }

    // Between the two palms; seen from his own eyes, or not drawn, where the server puts them.
    Vector3f maos(LivingEntity e) {
        Vector3f a = osso(e, 0, 0, -11, 1), b = osso(e, 1, 0, -11, 1);
        if (a != null && b != null) {
            return a.add(b).mul(.5f);
        }
        if (e == null) {
            return new Vector3f(pe).add(0, 1.18f, 0);
        }
        Vec3 olha = e.getViewVector(UltCena.parcial());
        return rel(e.getPosition(UltCena.parcial())).add((float) olha.x * .55f, e.getBbHeight() * .58f + (float) olha.y * .55f, (float) olha.z * .55f);
    }

    static Vector3f corpoFrente(LivingEntity e) {
        float yaw = e == null ? 0 : Mth.rotLerp(UltCena.parcial(), e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD;
        return new Vector3f(-Mth.sin(yaw), 0, Mth.cos(yaw));
    }

    static Vector3f chato(Vec3 d, Vector3f senao) {
        double l = Math.hypot(d.x, d.z);
        return l < 1.0e-3 ? senao : new Vector3f((float) (d.x / l), 0, (float) (d.z / l));
    }

    Vector3f meio(Entity e) {
        return rel(e.getPosition(UltCena.parcial())).add(0, e.getBbHeight() * .5f, 0);
    }

    // The page's pedrinhas: q stones round p (of the space e), f how strong, sx and sz where they are thrown.
    void pedrinhas(Pedrinhas l, Espaco e, int q, float x, float z, float quando, float f, float sx, float sz) {
        for (int i = n(q); i > 0; i--) {
            double a = r.d() * 6.283, d = .15 + .5 * r.d();
            Vector3f p = e.fora((float) (x + Math.cos(a) * d), .04f, (float) (z + Math.sin(a) * d));
            Vector3f vai = e.gira((float) (Math.cos(a) * f * (.3 + r.d()) + sx * r.d()), (float) (1.4 + 2.8 * r.d() * Math.min(1, f / 2)), (float) (Math.sin(a) * f * (.3 + r.d()) + sz * r.d()));
            float g = (float) (.035 + .07 * r.d() * r.d());
            l.uma(t, p, vai, quando + .03f * r.f(), .6f + .5f * r.f(), g, chao(p.x, p.z, p.y, 1.5f));
        }
    }

    // The space ripples away from there: how far, how hard, q of dura seconds.
    void empurra(Vector3f c, float raio, float forca, float q, float dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(mundo(c), raio, forca * (1 - q / dura), 2, eo(q / dura, 2));
        }
    }

    private boolean perto(Vec3 p) {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p) < 48 * 48;
    }

    // The page's impact frames, one a tick: b white, i inverted.
    void quadros(String seq, int cor, Vector3f onde) {
        Vec3 p = mundo(onde);
        if (perto(p)) {
            int[] m = new int[seq.length()];
            for (int i = 0; i < m.length; i++) {
                m[i] = seq.charAt(i) == 'b' ? 0 : 2;
            }
            ScreenFx.impactFrame(m, 1, cor, p, 0);
        }
    }

    void clarao(int cor, float alfa, int ticks, Vector3f onde) {
        if (perto(mundo(onde))) {
            ScreenFx.flash(cor, alfa, ticks);
        }
    }

    void borra(Vector3f onde, float quanto, int ticks) {
        Vec3 p = mundo(onde);
        if (perto(p)) {
            ScreenFx.radialBlur(p, quanto, ticks);
        }
    }

    // ---------- the drunk ----------

    // Where a blow of his lands: b which one, from the feet of who takes it. The page's crowns of air.
    static void coroa(KamePecas.Coroas l, Espaco e, float[] p, float[] d, float r, float fundo, float sem, float gira, boolean terra, float t, float dura) {
        l.uma(e.fora(p[0], p[1], p[2]), e.gira(d[0], d[1], d[2]), r, fundo, gira, sem, terra, t, dura);
    }

    // Sparks that run over a body, another place several times a second (kame.js noCorpo). i0 to i1: which ones.
    static final int[] TODO = {4, 0, 1, 2, 3, 5}, FRENTE = {0, 1, 0, 1, 4, 2, 3};
    private static final float[][] CX = {{2.3f, 2, -10, 2.3f}, {2.3f, 2, -10, 2.3f}, {2.3f, 0, -12, 2.3f}, {2.3f, 0, -12, 2.3f}, {4.3f, 0, -12, 2.4f}, {4.4f, 8, 0, 4.4f}};

    void noCorpo(KamePecas.Raios l, int quantos, LivingEntity e, int[] ossos, float forca, float vezes) {
        for (int i = 0; i < quantos; i++) {
            double ep = Math.floor(t * vezes * (.7 + .6 * KamePecas.ha(i * 3.7)) + KamePecas.ha(i) * 5), b = i * 13.1 + ep * 7.3;
            if (KamePecas.ha(b + 6 * 2.9) >= .62f) {
                continue;
            }
            int k = ossos[Math.min(ossos.length - 1, (int) (KamePecas.ha(b + 2.9) * ossos.length))];
            float w = KamePecas.ha(b + 2 * 2.9) * 6.283f, y = KamePecas.ha(b + 3 * 2.9), w2 = w + 1.2f + 1.4f * KamePecas.ha(b + 4 * 2.9), y2 = cl(y + (KamePecas.ha(b + 5 * 2.9) - .5f) * .9f, 0, 1);
            Vector3f p = pele(e, k, w, y), q = pele(e, k, w2, y2);
            if (p != null && q != null) {
                l.um(p, q, forca * (.6f + .6f * KamePecas.ha(b + 7 * 2.9)), KamePecas.ha(b + 8 * 2.9));
            }
        }
    }

    private Vector3f pele(LivingEntity e, int k, float w, float y) {
        float[] c = CX[k];
        Vector3f p = osso(e, k, (float) Math.cos(w) * c[0] * 1.15f, c[1] + (c[2] - c[1]) * y, (float) Math.sin(w) * c[3] * 1.25f);
        if (p == null && !com.starkinhon.battlegroundsmod.client.fx.FxAnchor.firstPersonSelf(e.getId())) {
            // no arms or legs to go by: round the whole of it
            float r = e.getBbWidth() * .55f;
            p = rel(e.getPosition(UltCena.parcial())).add((float) Math.cos(w) * r, e.getBbHeight() * (k == 5 ? .8f + .2f * y : k == 2 || k == 3 ? .4f * y : .4f + .4f * y), (float) Math.sin(w) * r);
        }
        return p;
    }
}
