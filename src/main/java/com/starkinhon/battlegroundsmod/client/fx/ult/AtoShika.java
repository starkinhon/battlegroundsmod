// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Faixa;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Garras;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Tira;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.ShikaNet;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Shikamaru (forja/shikamaru-remake/site/golpes, approved whole 2026-12-31). His shadow is drawn straight on
// the world and lights nothing, so a move made of it alone asks nothing of the scene; the papers and the flare do light the place.
// The server says each moment (ShikaNet).
abstract class AtoShika extends AtoNaruto {
    static final float[] BRASA = {1, .47f, .12f};
    // the joints of a player's model (pixels from the feet), for whoever has another body: right arm, left arm, right leg, left leg,
    // body, head
    private static final float[][] JUNTAS = {{-5, 22, 0}, {5, 22, 0}, {-1.9f, 12, 0}, {1.9f, 12, 0}, {0, 24, 0}, {0, 24, 0}};

    private final List<Faixa> faixas = new ArrayList<>();
    private final List<Garras> garras = new ArrayList<>();

    AtoShika(int golpe, int dono, Vec3 pos, Vec3 dir, int semente, double agora) {
        super(golpe, dono, pos, dir, semente, agora, BRASA);
        bloom = .30f;
        // its fire lights the ground, it does not paint it (as in the page)
        v.set("uTinge", 0);
    }

    Faixa faixa(float sem, int i) {
        Faixa f = new Faixa(sem, i);
        faixas.add(f);
        return f;
    }

    Garras garras(int n, int s, float casca) {
        Garras g = new Garras(n, s, casca);
        garras.add(g);
        return g;
    }

    static float ha(double n) {
        return ShikaPecas.ha(n);
    }

    static float cos(double x) {
        return (float) Math.cos(x);
    }

    // Is his shadow out after somebody? (The one the flare stretches is what the Kagemane runs out of.)
    boolean corre() {
        return false;
    }

    // Another paper or blast goes in the act that is up already.
    boolean junta() {
        return false;
    }

    // How big a body is next to a player's.
    static float corpulento(Entity e) {
        return e == null ? 1 : cl(e.getBbWidth() / .6f, .8f, 4);
    }

    // Where a part of this body is now, as this act has it (0 right arm, 1 left arm, 2 right leg, 3 left leg, 4 body, 5 head): blocks,
    // y up, z ahead of it.
    Matrix4f parte(LivingEntity e, int qual) {
        float p = UltCena.parcial(), meio = e.getBbHeight() * .5f;
        Vector3f pe = rel(e.getPosition(p)), tr = treme(e);
        Quaternionf gira = corpo(e, p);
        Matrix4f m = new Matrix4f().translation(tr == null ? pe : pe.add(tr));
        if (gira != null) {
            m.translate(0, meio, 0).rotate(gira).translate(0, -meio, 0);
        }
        Matrix4f dela = HandTrack.part(e, qual, p);
        if (dela != null) {
            return m.mul(dela);
        }
        float[] j = JUNTAS[qual];
        return m.rotateY(-Mth.rotLerp(p, e.yBodyRotO, e.yBodyRot) * Mth.DEG_TO_RAD).scale(e.getBbHeight() / 1.8f).translate(j[0] * .9375f / 16, j[1] * .9375f / 16, j[2]);
    }

    // It leans: frente how far ahead, lado how far to its side (degrees).
    static Quaternionf inclina(Entity e, float parcial, float frente, float lado) {
        float y = e instanceof LivingEntity l ? Mth.rotLerp(parcial, l.yBodyRotO, l.yBodyRot) : e.getYRot(), s = sin(y * Mth.DEG_TO_RAD), c = cos(y * Mth.DEG_TO_RAD);
        // ahead of it is (-s, 0, c); its left is (c, 0, s)
        return new Quaternionf().rotationAxis(frente * Mth.DEG_TO_RAD, c, 0, s).mul(new Quaternionf().rotationAxis(lado * Mth.DEG_TO_RAD, -s, 0, c));
    }

    // Is this body the one looking?
    static boolean eu(int id) {
        return Minecraft.getInstance().player != null && Minecraft.getInstance().player.getId() == id;
    }

    void pernas(List<Tira> l, Entity e, Vector3f pe, float sem, float quanto) {
        ShikaPecas.pernas(l, pe, sem, quanto, t, corpulento(e));
    }

    @Override
    void quadro(double agora) {
        luz(pe, .3f, 1, 0);
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    void livra() {
        super.livra();
        faixas.forEach(Faixa::livra);
        garras.forEach(Garras::livra);
    }

    static AtoShika novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case ShikaNet.KAGEMANE -> new AtoKagemane(dono, pos, dir, (int) b, (int) c, agora);
            case ShikaNet.NUI -> new AtoNui(dono, pos, dir, (int) c, agora);
            case ShikaNet.PAPEIS -> new AtoPapeis(dono, pos, dir, b, c, agora);
            case ShikaNet.ESTOURO -> new AtoEstouro(dono, pos, dir, b, c, agora);
            case ShikaNet.XEQUE -> new AtoXeque(dono, pos, dir, agora);
            case ShikaNet.SINAL -> new AtoSinal(dono, pos, dir, c, agora);
            default -> null;
        };
    }
}
