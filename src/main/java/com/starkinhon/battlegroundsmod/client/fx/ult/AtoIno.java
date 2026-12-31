// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Solto;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Soltos;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.InoNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Ino (forja/ino-remake/site/golpes/ino.js, approved whole 2026-12-31: "um dos melhores"). As the other souls':
// the sky is never touched and the server says each moment (InoNet). What stays on bodies and on the ground is AtoMentes'.
abstract class AtoIno extends AtoNaruto {
    // a tick
    static final float TK = .05f, PI = (float) Math.PI;
    static final float[] ROXO = {.62f, .30f, 1.15f};

    final Soltos pontos = lote2(false), petalas = lote2(true);
    final Clarao clarao = new Clarao();
    private final List<Runnable> larga = new ArrayList<>(List.of(clarao::livra));
    // since the key was pressed
    float s;

    AtoIno(int golpe, int dono, Vec3 pos, Vec3 dir, int semente, double agora) {
        super(golpe, dono, pos, dir, semente, agora, ROXO);
        bloom = .24f;
        v.set("uTinge", 0);
    }

    private Soltos lote2(boolean petala) {
        Soltos l = new Soltos(petala);
        lote(l.l);
        return l;
    }

    <T> T peca(T p, Runnable livra) {
        larga.add(livra);
        return p;
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        s = t - INI;
        v.set("uLuz", 0).set("uLuz2", 0);
    }

    // A light of the move: the last one says where, all of them say how much.
    void acende(Vector3f p, float forca, float raio) {
        if (forca > 0) {
            luz(p, raio, 7, Math.min(1.1f, v.get("uLuz") / Math.max(.01f, cc) + forca * (1 + .5f * noite)));
        }
    }

    void amassa(Vector3f p, float raio, float forca, int modo, float idade) {
        Tinta.dobra(mundo(p), raio, forca, modo, idade);
    }

    static float sai(float x) {
        return eo(x, 3);
    }

    Vector3f solto() {
        return FreezaPecas.solto(r);
    }

    // Loose petals and specks go together: solid first, light after.
    void solidos() {
        float l = luzDo(pes().add(0, 1, 0));
        petalas.l.u.set("uLm", l, l, l);
        petalas.l.desenha(this, t);
    }

    // Splinters of light out of a place.
    void caco(float quando, Vector3f p, int n) {
        for (int i = 0, m = n(n); i < m; i++) {
            Vector3f d = solto();
            pontos.um(t, new Solto(new Vector3f(d).mul(.2f).add(p), d.mul(2 + 6 * r.f() * r.f()), quando, .35f + .6f * r.f(), .022f + .030f * r.f() * r.f(), 3, 1.5f, .2f, InoPecas.LUZ[i % 3]));
        }
    }

    // ---------- where things are on a body ----------

    // Is the camera behind this one's own eyes? (Hers may be behind the eyes of whoever she drives.)
    static boolean porDentro(int id) {
        Minecraft mc = Minecraft.getInstance();
        return mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && mc.getCameraEntity().getId() == id;
    }

    static Matrix4f parte(LivingEntity e, int qual) {
        return porDentro(e.getId()) ? null : HandTrack.part(e, qual, UltCena.parcial());
    }

    // A point of the head, in the model's pixels over the neck.
    Vector3f cabeca(Entity e, float y, float z) {
        Vector3f pe = rel(e.getPosition(UltCena.parcial()));
        Matrix4f m = e instanceof LivingEntity l ? parte(l, 5) : null;
        if (m != null) {
            return m.transformPosition(new Vector3f(0, y * InoPecas.PX, z * InoPecas.PX)).add(pe);
        }
        Vec3 olha = e.getViewVector(UltCena.parcial());
        float k = e.getBbHeight() / 1.8f;
        return pe.add((float) olha.x * z * InoPecas.PX * k, e.getEyeHeight() + (y - 3.7f) * InoPecas.PX * k, (float) olha.z * z * InoPecas.PX * k);
    }

    Vector3f testa(Entity e) {
        return cabeca(e, 5.2f, 4.3f);
    }

    Vector3f topo(Entity e) {
        return cabeca(e, 8, 0);
    }

    Vector3f meio(Entity e) {
        return cabeca(e, 4, 0);
    }

    Vector3f mao(Entity e, boolean direita) {
        Vector3f pe = rel(e.getPosition(UltCena.parcial()));
        Matrix4f m = e instanceof LivingEntity l ? parte(l, direita ? 0 : 1) : null;
        if (m != null) {
            return m.transformPosition(new Vector3f(0, -10 * InoPecas.PX, 0)).add(pe);
        }
        double yaw = Math.toRadians(e instanceof LivingEntity l ? l.yBodyRot : e.getYRot()), lado = (direita ? -1 : 1) * .36 * e.getBbWidth() / .6;
        return pe.add((float) (Math.cos(yaw) * lado), e.getBbHeight() * .4f, (float) (Math.sin(yaw) * lado));
    }

    // Between her hands, or where they would be.
    Vector3f maos(Vector3f senao, float quanto) {
        Entity e = entidade();
        if (!(e instanceof LivingEntity l) || parte(l, 0) == null) {
            return senao;
        }
        return mao(e, true).add(mao(e, false)).mul(.5f).lerp(senao, quanto);
    }

    @Override
    void malhas() {
        solidos();
    }

    @Override
    void frente() {
        pontos.l.desenha(this, t);
    }

    @Override
    void livra() {
        super.livra();
        larga.forEach(Runnable::run);
    }

    static AtoIno novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case InoNet.SHINTEN -> new AtoShintenshin(dono, pos, dir, (int) b, c > .5f, agora);
            case InoNet.SHINRAN -> new AtoShinranshin(dono, pos, dir, agora);
            case InoNet.ELO -> new AtoElo(dono, pos, dir, (int) c, agora);
            case InoNet.FLORES -> new AtoSementes(dono, pos, dir, agora);
            case InoNet.TEATRO -> new AtoTeatro(dono, pos, dir, agora);
            case InoNet.MENTES -> new AtoMentes(pos, agora);
            default -> null;
        };
    }
}
