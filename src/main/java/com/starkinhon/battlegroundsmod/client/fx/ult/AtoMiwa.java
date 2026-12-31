// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Circulo;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Esteira;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Linha;
import com.starkinhon.battlegroundsmod.client.fx.ult.MiwaPecas.Talho;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.MiwaNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Miwa (forja/miwa-remake/site/golpes/miwa.js, approved whole 2026-12-31). As Goku's: the sky is never touched, they
// only light the place they happen in, and the server says each moment (MiwaNet).
abstract class AtoMiwa extends AtoGoku {
    private static final float[] AGUA = {.42f, .80f, 1.12f};
    static final float PEITO = 1.1f;

    // light at a point that dies off
    private record Luz(float t, Vector3f p, float forca, float cai, float alcance) {
    }

    // the air ripples
    private record Onda(float t, Vector3f p, float raio, float forca, float dura) {
    }

    final Circulo circulo, outro;
    final List<Talho> talhos = new ArrayList<>();
    final List<Corte> cortes = new ArrayList<>();
    final List<Linha> linhas = new ArrayList<>();
    final List<Esteira> esteiras = new ArrayList<>();
    final Gotas gotas;
    private final List<Luz> luzes = new ArrayList<>();
    private final List<Onda> ondas = new ArrayList<>();
    // the scabbard's light, the window's, and the blade's (how lit, how far along)
    float bainha, janela, lamina, ate = .9f;
    private float forte;
    private Vector3f fraco = new Vector3f();

    AtoMiwa(int golpe, int dono, Vec3 pos, Vec3 dir, int sem, double agora) {
        super(golpe, dono, pos, dir, agora);
        bloom = .3f;
        brilhoSo = true;
        cor(AGUA);
        v.set("uTinge", 0);
        circulo = new Circulo(sem % 7 + 1.3f);
        outro = new Circulo(sem % 5 + 6.7f);
        pe.y = chao(pe.x, pe.z, pe.y, 3);
        gotas = lote(new Gotas(sem, pe.y));
        Olhos.querCorpo(dono);
    }

    private Gotas lote(Gotas g) {
        lote(g.l);
        return g;
    }

    // The page's x, y, z, z the way it goes.
    Vector3f vai(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    // what a draw leaning this much turns round
    Vector3f incl(float a) {
        return vai(sin(a), (float) Math.cos(a), 0);
    }

    // The water under her now: on the ground she stands on, or level with her feet up in the air.
    Vector3f poca() {
        Entity e = entidade();
        if (e != null) {
            Vector3f p = pes();
            p.y = chao(p.x, p.z, p.y, 3);
            pe.set(p);
        }
        return pe;
    }

    void luz(float quando, Vector3f p, float forca, float cai, float alcance) {
        luzes.add(new Luz(quando, new Vector3f(p), forca, cai, alcance));
    }

    void ripa(float quando, Vector3f p, float raio, float forca, float dura) {
        ondas.add(new Onda(quando, new Vector3f(p), raio, forca, dura));
    }

    // Only the strongest light shows, as on the page.
    void claro(Vector3f p, float forca, float alcance) {
        for (Luz l : luzes) {
            float f = t < l.t ? 0 : l.forca * exp(-(t - l.t) * l.cai);
            if (f > forca) {
                forca = f;
                p = l.p;
                alcance = l.alcance;
            }
        }
        forte = forca;
        luz(p, .4f, alcance, forca * .34f);
        for (Onda o : ondas) {
            float q = t - o.t;
            if (q > 0 && q < o.dura) {
                Tinta.dobra(mundo(o.p), o.raio, o.forca * (1 - q / o.dura), 2, eo(q / o.dura, 2) * .95f);
            }
        }
    }

    float brilho() {
        return forte;
    }

    // The cut this one carries, closed or not.
    Corte corte(int quem) {
        for (int i = cortes.size() - 1; i >= 0; i--) {
            if (cortes.get(i).quem == quem) {
                return cortes.get(i);
            }
        }
        return null;
    }

    float fimDosCortes(float f) {
        for (Corte c : cortes) {
            f = Math.max(f, Math.min(c.fim, c.t0 + 6));
        }
        return f;
    }

    static float cai(float q, float k) {
        return q > 0 ? exp(-q * k) : 0;
    }

    @Override
    Vec3 centro() {
        return mundo(pe);
    }

    @Override
    void malhas() {
        solidas = gotas.l.vivo(t);
        soltos(gotas.l);
    }

    @Override
    void frente() {
        esteiras.forEach(e -> e.desenha(this, t));
        outro.agua(this);
        circulo.agua(this);
        outro.beirada(this);
        circulo.beirada(this);
        linhas.forEach(l -> l.desenha(this, t, true));
        talhos.forEach(a -> a.desenha(this, t));
        linhas.forEach(l -> l.desenha(this, t, false));
        cortes.forEach(c -> c.desenha(this, t));
        espada();
    }

    private void espada() {
        if (bainha <= .02f && lamina <= .01f) {
            return;
        }
        Olhos.querCorpo(dono);
        Matrix4f m = Olhos.espada(this, dono);
        if (m != null) {
            MiwaPecas.lamina(this, t, m, lamina, ate);
            Vector3f g = m.transformPosition(new Vector3f(.012f, .012f, 0));
            MiwaPecas.bainha(this, t, g, m.transformPosition(new Vector3f(.6f, .02f, 0)).sub(g), bainha, janela);
            return;
        }
        Entity e = entidade();
        if (e == null || e.isInvisible()) {
            return;
        }
        // no sword to be seen: at the scabbard's mouth, low at her left hip
        Vec3 o = Vec3.directionFromRotation(0, e.getViewYRot(UltCena.parcial()));
        Vector3f p = rel(e.getPosition(UltCena.parcial()).add(o.z * .31 + o.x * .25, .53 * e.getBbHeight(), -o.x * .31 + o.z * .25));
        MiwaPecas.bainha(this, t, p, new Vector3f((float) -o.x, -.35f, (float) -o.z), bainha, janela);
    }

    // The body she leaves for a moment, while there is only her image in the water.
    boolean sumiu(int id) {
        return false;
    }

    static AtoMiwa novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case MiwaNet.BATTO -> new AtoBatto(dono, pos, dir, (int) b, agora);
            case MiwaNet.DOMINIO -> new AtoAguaParada(dono, pos, dir, agora);
            case MiwaNet.LINHA -> new AtoCorteLinha(dono, pos, dir, agora);
            case MiwaNet.CONTRA -> new AtoNovaSombra(dono, pos, dir, (int) b, agora);
            case MiwaNet.LUA -> new AtoLuaPartida(dono, pos, dir, b, (int) c, agora);
            default -> null;
        };
    }
}
