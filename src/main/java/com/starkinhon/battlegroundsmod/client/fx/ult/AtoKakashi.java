// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Fumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Nucleo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Veias;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Kakashi (forja/kakashi-remake/site/golpes, approved whole 2026-12-31). As the other souls': the sky is never
// touched, they only light the place they happen in, and the server says each moment (KakashiNet).
abstract class AtoKakashi extends AtoGoku {
    // a pixel of the model, in blocks
    static final float PX = .9375f / 16;
    static final float[] RAIO = {.36f, .70f, 1.15f};
    // brown, earth and leaf of what a place throws up
    static final float[][] TERRA = {{.42f, .30f, .20f}, {.34f, .24f, .16f}, {.33f, .50f, .18f}}, ESCURO = {{.03f, .03f, .06f}, {.05f, .05f, .10f}, {.02f, .02f, .03f}};
    // the Mangekyo lit in his face
    static final float[] OLHO = {1.4f, .08f, .05f};

    final UltGl.Sorte r;
    // what the page draws with, by the kind: only the ones a move asks for
    Veias veias;
    private final List<Nucleo> nucleos = new ArrayList<>();
    private final List<Cacos> cacos = new ArrayList<>();
    private final List<Fumo> fumos = new ArrayList<>();
    // the light of the place on loose things
    private float luzVista = -9;

    AtoKakashi(String volume, int golpe, int dono, Vec3 pos, Vec3 dir, int semente, double agora) {
        super(volume, golpe, dono, pos, dir, agora);
        r = new UltGl.Sorte(semente);
        cena = "vegeta";
        bloom = .30f;
        brilhoSo = true;
        cor(RAIO);
        v.set("uTinge", 0).set("uQ1", .03f, .16f, .85f).set("uQ2", .55f, .95f, 1.25f).set("uVala", 0, 0, 0, 0).set("uValaQ", 0, 1, 0).set("uLm", 1, 1, 1);
        lugarDela();
    }

    AtoKakashi(int golpe, int dono, Vec3 pos, Vec3 dir, int semente, double agora) {
        this("anel", golpe, dono, pos, dir, semente, agora);
    }

    // where the page's middle is now, for the volumes
    void lugarDela() {
        v.set("uPe", pe.x, pe.y, pe.z);
    }

    Nucleo nucleo(Nucleo o) {
        nucleos.add(o);
        return o;
    }

    Nucleo olho() {
        return nucleo(new Nucleo(.13f, .3f, 12, OLHO));
    }

    Cacos cacos(Cacos o) {
        cacos.add(o);
        return o;
    }

    Fumo fumo(Fumo o) {
        fumos.add(o);
        lote(o.l);
        return o;
    }

    boolean olhos() {
        return FxAnchor.firstPersonSelf(dono);
    }

    LivingEntity eu() {
        return entidade() instanceof LivingEntity l ? l : null;
    }

    static LivingEntity vivo(int id) {
        return Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(id) instanceof LivingEntity l ? l : null;
    }

    // A way in the page's axes (z ahead), in the world.
    Vector3f vai(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    Vector3f perto(Vector3f p, double x, double y, double z) {
        return vai(x, y, z).add(p);
    }

    static Vector3f mais(Vector3f p, double x, double y, double z) {
        return KakashiPecas.v3(p.x + x, p.y + y, p.z + z);
    }

    static float h(double a) {
        return KakashiPecas.h(a);
    }

    static float h(double a, double b) {
        return KakashiPecas.h(a, b);
    }

    static float h(double a, double b, double c) {
        return KakashiPecas.h(a, b, c);
    }

    static float cos(double x) {
        return (float) Math.cos(x);
    }

    static double piso(double x) {
        return Math.floor(x);
    }

    // ticks since a moment of this act (negative = it did not happen yet)
    float ticks(float desde) {
        return desde < 0 ? -1 : (t - desde) * 20;
    }

    // A point of a part of a body as it was last drawn (0 right arm ... 4 body, 5 head), in the model's pixels; null = not drawn.
    Vector3f osso(LivingEntity e, int parte, float x, float y, float z) {
        Matrix4f m = e == null ? null : HandTrack.part(e, parte, UltCena.parcial());
        return m == null ? null : m.transformPosition(new Vector3f(x * PX, y * PX, z * PX)).add(rel(e.getPosition(UltCena.parcial())));
    }

    private Vector3f semOsso(LivingEntity e, double lado, double alto, double frente) {
        float g = Mth.rotLerp(UltCena.parcial(), e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD, fx = -Mth.sin(g), fz = Mth.cos(g);
        return rel(e.getPosition(UltCena.parcial())).add((float) (fz * lado + fx * frente), (float) alto, (float) (-fx * lado + fz * frente));
    }

    // His right hand (or up the arm, y pixels from the shoulder). Through his own eyes: low and to the side, out of the way.
    Vector3f mao(float y) {
        LivingEntity e = eu();
        if (e == null) {
            return new Vector3f(pe).add(0, 1, 0);
        }
        if (olhos()) {
            Vec3 q = e.getViewVector(UltCena.parcial());
            Vector3f p = rel(e.getEyePosition(UltCena.parcial())).add((float) q.x * 1.1f, (float) q.y * 1.1f - .62f, (float) q.z * 1.1f);
            float g = e.getViewYRot(UltCena.parcial()) * Mth.DEG_TO_RAD;
            return p.add(-Mth.cos(g) * .62f, (y + 11.5f) * .04f, -Mth.sin(g) * .62f);
        }
        Vector3f p = osso(e, 0, 0, y, 0);
        return p != null ? p : semOsso(e, -.4, e.getBbHeight() * (.72 + y * .028), .15);
    }

    // A point of a body from the neck, in pixels; a body that is not a player's by its size.
    Vector3f corpo(LivingEntity e, double x, double y, double z) {
        Vector3f p = osso(e, 4, (float) x, (float) y, (float) z);
        if (p != null) {
            return p;
        }
        float w = e.getBbWidth() / .6f, a = e.getBbHeight() / 1.8f;
        return semOsso(e, x * PX * w, (1.41 + y * PX) * a, z * PX * w);
    }

    Vector3f meio(LivingEntity e) {
        return rel(e.getPosition(UltCena.parcial())).add(0, e.getBbHeight() * .5f, 0);
    }

    Jeito j(double semente, double grosso) {
        return veias.jeito(semente, grosso);
    }

    // The shock running all over a body: q bolts between points of it, f how strong.
    void choque(LivingEntity e, int semente, int q, float f, float grosso) {
        for (int i = 0; i < q; i++) {
            double ep = piso(t * 9 + h(i) * 2), a = h(i, ep) * 6.28, y = 4 - 23 * h(i, ep, 2);
            veias.raio(t, corpo(e, cos(a) * 5.5, y, sin(a) * 4.4), corpo(e, cos(a + 1.4 + h(i, ep, 3)) * 6.5, y - 10 + 16 * h(i, ep, 4), sin(a + 1.4 + h(i, ep, 3)) * 5.2),
                    j(semente + i, grosso * f).abre(.28).galhos(1).per(2.2).passo(.1));
        }
    }

    // The Raikiri in his hand: held to the ground by its bolts, opening round it like roots, and crackling in the air.
    void segura(Vector3f mao, float tam, int semente, float chao) {
        float fino = olhos() ? .55f : 1;
        int n = n(3 + (int) (6 * tam));
        for (int i = 0; i < n; i++) {
            double ep = piso(t * 20 / 3 + h(i, 2) * 3), a = i / (double) n * 6.283 + h(i, ep) * 1.6, R = .8 + 2.7 * h(i, ep, 1) * tam;
            veias.raio(t, mao, KakashiPecas.v3(mao.x + cos(a) * R, chao + .03, mao.z + sin(a) * R), j(semente + i, .030 * tam * fino * (.6 + .8 * h(i, 3))).abre(.20).galhos(3).per(3).chao(chao).ponta(.35));
        }
        estala(mao, tam * fino, semente + 30, n(5));
    }

    void estala(Vector3f mao, float tam, int semente, int q) {
        for (int i = 0; i < q; i++) {
            double ep = piso(t * 10), a = h(i, ep) * 6.283, b = h(i, ep, 3) * 2.4 - .7, L = tam * (.35 + .6 * h(i, ep, 4));
            veias.raio(t, mao, mais(mao, cos(a) * cos(b) * L, sin(b) * L, sin(a) * cos(b) * L), j(semente + i, .020 * tam).abre(.30).galhos(1).per(2).passo(.1));
        }
    }

    // how much of the four steps the Raikiri has grown, x of its time gone
    static float degraus(float x) {
        return Math.max(.25f, .25f * (float) Math.ceil(cl(x, 0, 1) * 4));
    }

    void poeOlho(Nucleo o, float raio, float forca) {
        LivingEntity e = eu();
        Vector3f p = olhos() || e == null || e.isInvisible() ? null : osso(e, 5, 2, 3.6f, 4.6f);
        o.em(p, raio, p == null ? 0 : forca);
    }

    // in the page's order: how strong, how far
    void clareia(Vector3f p, float forca, float alcance) {
        luz(p, .4f, alcance, forca);
    }

    // The hole it left still lit by the lightning: raio of the crater, q since then, dura how long.
    void brasa(Vector3f c, float raio, float forca, float q, float dura) {
        boolean ha = q > 0 && !solido(mais(c, 0, -.5, 0));
        v.set("uImp", c.x, c.y, c.z).set("uR", raio * 1.15f).set("uBrasa", ha ? forca * su(q / .06f) * (1 - su(q / dura)) : 0);
    }

    // the Kamui winding the place there
    void dobra(Vector3f p, float raio, float forca, double giro, double lado) {
        ScreenFx.holdSpiral(mundo(p), raio, forca * cc, (float) giro, (float) lado);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        if (veias != null) {
            veias.olho = olhos() ? rel(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) : null;
        }
        if (t - luzVista > .4f && Minecraft.getInstance().level != null) {
            luzVista = t;
            var level = Minecraft.getInstance().level;
            BlockPos b = BlockPos.containing(centro().add(0, 1.2, 0));
            float ceu = Math.max(0, level.getBrightness(LightLayer.SKY, b) - level.getSkyDarken()), bloco = level.getBrightness(LightLayer.BLOCK, b), k = .3f + .7f * Math.max(ceu, bloco) / 15;
            v.set("uLm", k, k, k * (ceu > bloco ? 1 : .92f));
        }
    }

    @Override
    void malhas() {
        cacos.forEach(o -> o.desenha(this));
    }

    @Override
    void frente() {
        fumos.forEach(o -> soltos(o.l));
        if (veias != null) {
            veias.desenha(this);
        }
        nucleos.forEach(o -> o.desenha(this));
    }

    @Override
    void livra() {
        super.livra();
        cacos.forEach(Cacos::livra);
        nucleos.forEach(Nucleo::livra);
        if (veias != null) {
            veias.livra();
        }
    }

    static AtoKakashi novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case KakashiNet.RAIKIRI -> new AtoRaikiri(dono, pos, dir, (int) b, agora);
            case KakashiNet.RAIJU -> new AtoRaiju(dono, pos, dir, (int) b, (int) c, agora);
            // it is all in the bending of the place: with that off, the ball of before
            case KakashiNet.KAMUI -> FxConfig.on(FxConfig.DISTORTION) ? new AtoKamui(dono, pos, dir, (int) b, agora) : null;
            case KakashiNet.COPIA -> new AtoCopia(dono, pos, dir, (int) b, agora);
            case KakashiNet.CAES -> new AtoCaes(dono, pos, dir, (int) b, agora);
            case KakashiNet.SUSANOO -> new AtoSusanoo(dono, pos, dir, (int) b, (int) c, agora);
            case KakashiNet.SENNEN -> new AtoSennen(dono, pos, dir, (int) b, agora);
            default -> null;
        };
    }
}
