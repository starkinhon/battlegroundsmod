// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// A move of Saitama (forja/saitama-remake/site/golpes, approved 2026-12-30). The normal ones are small: air, earth and light
// round the blow, the day's own sky. The serious ones (AtoSerio) take the sky.
abstract class AtoSaitama extends UltAto {
    // the preview starts its key a tenth of a second sooner than UltAto
    static final float ANTES = .1f, INICIO = .5f;

    final String skill;
    // where the volume is drawn
    Palco palco;
    private final List<Peca> pecas = new ArrayList<>();
    private final List<Mesh> malhas = new ArrayList<>();
    private Terra ondas;
    private float ondaR, ondaH, ondaL = 2;

    AtoSaitama(String nome, String skill, int dono, Vec3 onde, double agora, float quando) {
        super(nome, dono, onde, agora);
        this.skill = skill;
        cena = "gojo";
        bloom = .15f;
        v.set("uAmb", .6f, .64f, .72f).set("uFogE", .55f, .6f, .7f).set("uDes", .1f).set("uCorL", 1, .95f, .85f).set("uTinge", 0).set("uFog", 110, 170);
        acerta(agora, quando + ANTES);
    }

    // The preview's clock.
    float p() {
        return t - ANTES;
    }

    // ... stopped where it was cut
    float pc() {
        return tc - ANTES;
    }

    @Override
    boolean camada() {
        return true;
    }

    @Override
    boolean bolaCerta() {
        return true;
    }

    @Override
    float vale() {
        // any big attack near keeps its sky and its light
        return .4f;
    }

    @Override
    boolean minha(String s) {
        return s.equals(skill);
    }

    @Override
    boolean cobre(String s) {
        return s.equals(skill);
    }

    <T extends Peca> T peca(T p) {
        pecas.add(p);
        return p;
    }

    Mesh malha(Mesh m) {
        malhas.add(m);
        return m;
    }

    // Did it happen on the ground? (In the air there is no earth to throw.)
    boolean pisa(Vec3 onde, double folga) {
        Vector3f p = rel(onde);
        return Math.abs(p.y - UltCena.chao(ancora, p.x, p.z, p.y)) < folga;
    }

    // The top of the ground right under a point of the world.
    Vec3 noChao(Vec3 onde) {
        Vector3f p = rel(onde);
        return new Vec3(onde.x, ancora.y + UltCena.chao(ancora, p.x, p.z, p.y), onde.z);
    }

    // One of the server's hits: the snap of light where it landed.
    void acerto(int id, Vec3 onde, float quanto) {
    }

    // The wave that lifts the ground (Terra): how far it is, how high and how wide.
    void onda(Vector3f centro, int de, int ate) {
        if (ondas == null) {
            ondas = new Terra(ancora, centro, de, ate);
        }
    }

    void onda(float frente, float altura, float largo) {
        ondaR = frente;
        ondaH = altura;
        ondaL = largo;
    }

    @Override
    boolean terra() {
        if (ondas == null) {
            return false;
        }
        ondas.anda(ondaR);
        if (ondaH < .03f) {
            return false;
        }
        ondas.desenha(v, ondaR, ondaH, ondaL, false);
        return true;
    }

    // The volume of this frame: its ball in the page's space.
    void volume(int passos, float x, float y, float z, float raio, float piso) {
        volLiga = true;
        this.passos = passos;
        v.set("uVS", x, y, z, raio).set("uPiso", piso);
    }

    void luz(Vector3f onde, float raio, float alcance, float quanto) {
        poe("uBola", onde);
        v.set("uBr", raio).set("uAlc", alcance).set("uLuz", quanto);
    }

    void dobra(Vec3 p, float raio, float forca, float idade) {
        ScreenFx.holdWarp(p, raio, forca, 0, new Vec3(0, 1, 0), idade);
    }

    @Override
    Vals doVolume(Vals own) {
        return palco == null ? own : palco.volume(own);
    }

    // The clock of the pieces: a cut keeps what was already loose.
    float relogio() {
        return p();
    }

    @Override
    void malhas() {
        for (Peca q : pecas) {
            if (q instanceof Cacos c) {
                c.desenha(relogio());
            }
        }
    }

    @Override
    void frente() {
        for (Peca q : pecas) {
            if (q instanceof Sopros s) {
                s.desenha(relogio());
            }
        }
        for (Peca q : pecas) {
            if (q instanceof Estalos e) {
                e.desenha(relogio());
            }
        }
    }

    @Override
    void livra() {
        pecas.forEach(Peca::livra);
        malhas.forEach(Mesh::free);
        malhas.clear();
        if (ondas != null) {
            ondas.livra();
            ondas = null;
        }
    }

    // sin and cos of the page, short
    static float sin(double x) {
        return (float) Math.sin(x);
    }

    static float cos(double x) {
        return (float) Math.cos(x);
    }

    static float raiz(double x) {
        return (float) Math.sqrt(x);
    }

    static final float VOLTA = (float) (2 * Math.PI);

    static Vector3f v3(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }
}
