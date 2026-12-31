// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.ChosoPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.ChosoPecas.Lencois;
import com.starkinhon.battlegroundsmod.client.fx.ult.ChosoPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// A move of Choso's (forja/choso-remake/site/golpes/choso.js, approved whole 2026-12-31). Real blood: dark, wet, no light of its own, so
// it never touches the light of the place. The moments come from ChosoNet, and where the blood is from the streams it always had.
abstract class AtoChoso extends AtoMestre {
    static final int COR = 0xB80A0F;
    // the sun of the page
    private static final Vector3f SOL = new Vector3f(-.669f, .669f, -.322f);

    final Gotas gotas = new Gotas(this::piso);
    final Lencois lencois = new Lencois();
    final Poeira po = new Poeira();
    final Pedrinhas pedras = new Pedrinhas(this, 22);
    boolean olhos;
    private float claro = -1;

    AtoChoso(int golpe, int dono, Vec3 pos, Vec3 dir, double agora) {
        super("anel", golpe, dono, pos, dir, 31 + dono * 7, agora);
        lote(gotas.l);
        lote(po.l);
        lote(pedras.l);
        v.set("uSold", SOL.x, SOL.y, SOL.z).set("uLm", 1);
    }

    // One of the streams of blood: true = it is this move's.
    abstract boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c);

    float piso(float x, float z, float y) {
        return chao(x, z, y, 7);
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        olhos = FxAnchor.firstPersonSelf(dono);
        volLiga = false;
        // in a cave it is as dark as anything there (the night is the page's own)
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            BlockPos b = BlockPos.containing(ondeLuz());
            float k = .22f + .78f * Math.max(level.getBrightness(LightLayer.SKY, b), level.getBrightness(LightLayer.BLOCK, b)) / 15f;
            claro = claro < 0 ? k : claro + (k - claro) * Math.min(1, dt * 6);
            v.set("uLm", claro);
        }
    }

    Vec3 ondeLuz() {
        return entidade() == null ? ancora.add(pe.x, pe.y + 1, pe.z) : entidade().position().add(0, 1, 0);
    }

    // The numbers of a shell that is drawn in a space of its own: the sun stays where it is.
    static Vals sol(Espaco e, Vals u) {
        Vector3f s = new Matrix4f(e.matriz()).invert().transformDirection(new Vector3f(SOL)).normalize();
        return u.set("uSold", s.x, s.y, s.z);
    }

    // The right hand, a little past the palm; through his own eyes, where the server has it.
    Vector3f mao(LivingEntity e) {
        Vector3f m = osso(e, 0, 0, -10.4f, .6f);
        if (m != null || e == null) {
            return m != null ? m : new Vector3f(pe).add(0, 1.1f, 0);
        }
        Vec3 o = e.getViewVector(UltCena.parcial()), l = Vec3.directionFromRotation(0, e.getViewYRot(UltCena.parcial()));
        return rel(e.getPosition(UltCena.parcial())).add((float) (o.x * .45 - l.z * .38), e.getBbHeight() * .62f + (float) o.y * .45f, (float) (o.z * .45 + l.x * .38));
    }

    static Vector3f vec(Vec3 d) {
        return new Vector3f((float) d.x, (float) d.y, (float) d.z);
    }

    static Vector3f anda(Vector3f p, Vector3f d, float s) {
        return new Vector3f(p).add(d.x * s, d.y * s, d.z * s);
    }

    void punhado(int q, Vector3f p, Vector3f d, float quando, float f, float ab, float g, float raio, float esp, float dura) {
        gotas.punhado(r, t, q, p, d, quando, f, ab, g, raio, esp, dura);
    }

    void lencol(Vector3f p, Vector3f d, float R, float fundo, float sem, float dura, float cai) {
        lencois.um(p, d, R, fundo, sem, t, dura, cai, piso(p.x, p.z, p.y));
    }

    static void poe(Vals u, String nome, Vector3f p) {
        u.set(nome, p.x, p.y, p.z);
    }

    @Override
    void malhas() {
        solidas = true;
        lencois.desenha(this, t);
        soltos(gotas.l, pedras.l);
        if (!cortado()) {
            sangue();
        }
    }

    // The shells of the move itself.
    abstract void sangue();

    @Override
    void frente() {
        soltos(po.l);
    }

    @Override
    void livra() {
        super.livra();
        lencois.livra();
    }

    // A place the server moves tick by tick, drawn one tick behind so that it never jumps.
    static final class Segue {
        final Vector3f antes = new Vector3f(), agora = new Vector3f();
        private float em = -1;

        void vai(float t, Vector3f p) {
            antes.set(em < 0 ? p : onde(t));
            agora.set(p);
            em = t;
        }

        boolean tem() {
            return em >= 0;
        }

        Vector3f onde(float t) {
            return new Vector3f(antes).lerp(agora, cl((t - em) / .05f, 0, 1));
        }
    }
}
