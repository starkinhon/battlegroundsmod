// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Fendas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Fita;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Rachas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Regua;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Riscos;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Saia;
import com.starkinhon.battlegroundsmod.item.NanamiBladeItem;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Nanami (forja/nanami-remake/site/golpes, approved whole 2026-12-31). As the other souls': the sky is never
// touched, and the server says each moment (NanamiNet).
abstract class AtoNanami extends AtoGoku {
    // a pixel of a player's model
    static final float PX = .9375f / 16;
    static final float[] OURO = {1, .74f, .30f};

    final UltGl.Sorte r;
    // who swings the blade
    int quem;
    final Fendas fendas = new Fendas();
    final Riscos riscos = new Riscos();
    final Cacos cacos = new Cacos(.5f);
    private final List<Runnable> larga = new ArrayList<>();
    private final List<float[]> claroes = new ArrayList<>();
    // where he has been: when, x, y, z, how he was turned
    private final float[][] trilha = new float[64][5];
    private int passos;

    AtoNanami(int golpe, int dono, Vec3 pos, Vec3 dir, int semente, double agora) {
        super(golpe, dono, pos, dir, agora);
        r = new UltGl.Sorte(semente);
        quem = dono;
        bloom = .2f;
        brilhoSo = true;
        cor(OURO);
        lote(fendas.l);
        lote(riscos.l);
        lote(cacos.l);
    }

    // ---------- pieces that go with the act ----------

    Regua regua(Regua q) {
        larga.add(q::livra);
        return q;
    }

    Corte corte(Corte q) {
        larga.add(q::livra);
        return q;
    }

    Rachas racha(Rachas q) {
        larga.add(q::livra);
        return q;
    }

    Saia saia(Saia q) {
        larga.add(q::livra);
        return q;
    }

    Fita fita(Fita q) {
        larga.add(q::livra);
        return q;
    }

    <T extends TojiBlocos.Lote> T blocos(T q) {
        larga.add(q::livra);
        return q;
    }

    // ---------- places ----------

    // The ground at that place of the page's (x to the left, z ahead, from where the move is), sobe over it.
    Vector3f piso(float x, float z, float sobe) {
        Vector3f p = la(x, 0, z);
        p.y = chao(p.x, p.z, pe.y, 1.7f) + sobe;
        return p;
    }

    // The top of the ground there as it is right now (UltCena.chao keeps each column for two seconds, and here it has just sunk).
    private float agora(float x, float z) {
        ClientLevel level = Minecraft.getInstance().level;
        BlockPos.MutableBlockPos b = BlockPos.containing(ancora.x + x, ancora.y + pe.y + .9, ancora.z + z).mutable();
        if (level == null || !level.isLoaded(b)) {
            return pe.y;
        }
        for (int i = 0; i < 12; i++) {
            if (level.getBlockState(b).blocksMotion()) {
                return (float) (b.getY() + 1 - ancora.y);
            }
            b.move(0, -1, 0);
        }
        return pe.y;
    }

    // The same at the bottom of the hole, block by block.
    Vector3f fundo(float x, float z) {
        Vector3f p = la(x, 0, z);
        p.y = agora(p.x, p.z) + .035f;
        return p;
    }

    // Has the ground gone down round him, that far out? (a block or two may stay up)
    boolean cedeu(float raio) {
        int n = 0;
        for (int i = 0; i < 8; i++) {
            Vector3f p = la(raio * Mth.cos(i * Mth.PI / 4), 0, raio * Mth.sin(i * Mth.PI / 4));
            n += agora(p.x, p.z) < pe.y - .4f ? 1 : 0;
        }
        return n > 4;
    }

    // A point of his body's own (x to his left, y up, z ahead) where he stood at that time.
    Vector3f noCorpo(Vector3f p, float quando) {
        float x = 0, y = 0, z = 0, g = 0;
        if (passos > 0) {
            int i = passos - 1, fim = Math.max(0, passos - trilha.length);
            while (i > fim && trilha[i % trilha.length][0] > quando) {
                i--;
            }
            float[] a = trilha[i % trilha.length], b = trilha[Math.min(passos - 1, i + 1) % trilha.length];
            float k = b[0] > a[0] ? cl((quando - a[0]) / (b[0] - a[0]), 0, 1) : 0;
            x = mx(a[1], b[1], k);
            y = mx(a[2], b[2], k);
            z = mx(a[3], b[3], k);
            g = Mth.rotLerp(k, a[4], b[4]) * Mth.DEG_TO_RAD;
        }
        Entity e = gente(quem);
        float s = e instanceof LivingEntity l ? l.getScale() : 1, sn = Mth.sin(g), cs = Mth.cos(g);
        return new Vector3f(x + (p.x * cs - p.z * sn) * s, y + p.y * s, z + (p.x * sn + p.z * cs) * s);
    }

    Vector3f giraCorpo(Vector3f d, float quando) {
        return noCorpo(d, quando).sub(noCorpo(new Vector3f(), quando));
    }

    static Entity gente(int id) {
        return Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
    }

    boolean segura() {
        return gente(quem) instanceof LivingEntity e && e.getMainHandItem().getItem() instanceof NanamiBladeItem;
    }

    // A part of his body as it is drawn, from the anchor (HandTrack.part). null = it isn't on the screen.
    Matrix4f parte(int qual) {
        if (!(gente(quem) instanceof LivingEntity e) || FxAnchor.firstPersonSelf(quem)) {
            return null;
        }
        Matrix4f m = HandTrack.part(e, qual, UltCena.parcial());
        return m == null ? null : new Matrix4f().translation(rel(e.getPosition(UltCena.parcial()))).mul(m);
    }

    // The cleaver in his hand: blocks along it, x to the tip, y to its back. The way the game holds it (ItemInHandLayer, then
    // NanamiBladeRenderer.toThirdPerson).
    Matrix4f lamina() {
        Matrix4f m = segura() ? parte(0) : null;
        return m == null ? null : m.scale(.9375f).scale(1, -1, -1).rotateX((float) (-Math.PI / 2)).rotateY((float) Math.PI).translate(1 / 16f, .125f, -.625f)
                .rotateX((float) (Math.PI / 2)).translate(0, -.01f, -.03f).rotateYXZ(91 * Mth.DEG_TO_RAD, 2 * Mth.DEG_TO_RAD, -3 * Mth.DEG_TO_RAD);
    }

    // How lit the world is there, for the cloth.
    float luzDo(Vector3f p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return 1;
        }
        BlockPos b = BlockPos.containing(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z);
        return .3f + .7f * Math.max(Math.max(0, level.getBrightness(LightLayer.SKY, b) - level.getSkyDarken()), level.getBrightness(LightLayer.BLOCK, b)) / 15f;
    }

    // ---------- who he hits ----------

    // A body with the ruler on it: the bar across the chest, turned to whoever measures.
    final class Alvo {
        final int id;
        // from him to them, along the ruler, its middle and its seventh mark, how much bigger than a person
        final Vector3f d = new Vector3f(0, 0, 1), eixo = new Vector3f(), p = new Vector3f(), sete = new Vector3f(), pes = new Vector3f();
        float s = 1, meia = .3f;
        private final float ang;

        Alvo(int id, float ang) {
            this.id = id;
            this.ang = ang;
        }

        Alvo onde() {
            Entity e = gente(id), o = gente(quem);
            if (e != null) {
                pes.set(rel(e.getPosition(UltCena.parcial())));
                s = cl(e.getBbHeight() / 1.8f, .6f, 2.5f);
                meia = e.getBbWidth() / 2;
                if (o != null) {
                    Vec3 v = e.getPosition(UltCena.parcial()).subtract(o.getPosition(UltCena.parcial()));
                    if (v.horizontalDistanceSqr() > .01) {
                        d.set((float) v.x, 0, (float) v.z).normalize();
                    }
                }
            }
            return poe();
        }

        // Where the server says the blow went in.
        Alvo onde(Vec3 meio, Vec3 dir) {
            onde();
            if (gente(id) == null) {
                pes.set(rel(meio)).sub(0, .9f, 0);
            }
            if (dir.horizontalDistanceSqr() > 1.0e-6) {
                d.set((float) dir.x, 0, (float) dir.z).normalize();
            }
            return poe();
        }

        private Alvo poe() {
            p.set(d).mul(-(meia + .12f)).add(pes).add(0, 1.22f * s, 0);
            float c = Mth.cos(ang);
            eixo.set(-d.z * c, Mth.sin(ang), d.x * c);
            sete.set(NanamiPecas.mais(p, eixo, .4f * s));
            return this;
        }

        void regua(Regua q, float abre, float cursor, float trava, float some) {
            q.em(p, (float) Math.atan2(d.x, d.z) + (float) Math.PI, s).desenha(AtoNanami.this, abre, cursor, trava, some);
        }
    }

    // ---------- the blow ----------

    // The critical goes in: the spindle of light along the way of the cut, the strokes, the ruler broken in ten.
    // raio and comp: how big the strokes and the spindle; fora: how far the pieces are carried (0 = the ruler stays whole)
    void bate(Alvo a, Vector3f rumo, float comp, float larg, float dura, float raio, float vida, int quantos, float leva) {
        Vector3f c = NanamiPecas.mais(a.sete, a.d, a.meia + .1f), fora = new Vector3f(a.d).negate();
        fendas.abre(t, c, rumo, comp * a.s, larg * a.s, dura);
        riscos.joga(r, t, c, fora, raio * a.s, vida, quantos, .35f);
        if (leva > 0) {
            cacos.quebra(r, t, a.p, a.eixo, 2 * a.s, new Vector3f(a.d).add(0, .18f, 0), leva);
        }
    }

    // A flash of the technique's light on the ground and the people, now: how strong, how fast it dies, how far.
    void clarao(Vector3f p, float quanto, float cai, float alcance) {
        claroes.add(new float[] {t, p.x, p.y, p.z, quanto, cai, alcance});
    }

    // The strongest of them is the light of the place; false = none is left.
    boolean clareia() {
        float melhor = .004f;
        float[] qual = null;
        for (float[] c : claroes) {
            float f = c[4] * exp(-(t - c[0]) * c[5]);
            if (f > melhor) {
                melhor = f;
                qual = c;
            }
        }
        luz(qual == null ? pe : new Vector3f(qual[1], qual[2], qual[3]), .3f, qual == null ? 1 : qual[6], qual == null ? 0 : melhor);
        return qual != null;
    }

    void sacode(Vector3f p, float forca, int ticks) {
        Entity e = Minecraft.getInstance().cameraEntity;
        float perto = e == null ? 0 : cl(1 - (float) e.position().distanceTo(mundo(p)) / 24, 0, 1);
        if (perto > 0) {
            ScreenShake.start(forca * perto, ticks);
        }
    }

    // The blur of the page, for who is near.
    void borra(Vector3f p, float forca, int ticks) {
        Vec3 c = mundo(p);
        if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(c) < 48 * 48) {
            ScreenFx.radialBlur(c, forca, ticks);
        }
    }

    // q since the blow: the air ripples out of it.
    void dobra(Vector3f c, float raio, float forca, float q, float dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(mundo(c), raio, forca * (1 - q / dura), 2, eo(q / dura, 2));
        }
    }

    // What lies on the ground goes a hair in front of it.
    static void rente(Runnable desenha) {
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-2, -4);
        desenha.run();
        RenderSystem.polygonOffset(0, 0);
        RenderSystem.disablePolygonOffset();
    }

    void golpes() {
        soltos(riscos.l, cacos.l, fendas.l);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        volLiga = false;
        if (gente(quem) instanceof LivingEntity e) {
            float k = UltCena.parcial();
            Vector3f p = rel(e.getPosition(k));
            float[] x = trilha[passos++ % trilha.length];
            x[0] = t;
            x[1] = p.x;
            x[2] = p.y;
            x[3] = p.z;
            x[4] = Mth.rotLerp(k, e.yBodyRotO, e.yBodyRot);
        }
    }

    @Override
    void livra() {
        super.livra();
        larga.forEach(Runnable::run);
    }

    // The same act takes a new moment 0 (somebody measured again).
    boolean continua() {
        return false;
    }

    static AtoNanami novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case NanamiNet.PONTO -> new AtoPonto(dono, pos, dir, (int) b, (int) c, agora);
            case NanamiNet.LAMINAS -> new AtoLaminas(dono, pos, dir, (int) c, agora);
            case NanamiNet.CONTRA -> new AtoDevolve(dono, pos, dir, agora);
            case NanamiNet.CHAO -> new AtoChao(dono, pos, dir, agora);
            case NanamiNet.RODA -> new AtoRoda(dono, pos, dir, agora);
            case NanamiNet.HORA -> new AtoHora(dono, pos, dir, (int) b, agora);
            default -> null;
        };
    }
}
