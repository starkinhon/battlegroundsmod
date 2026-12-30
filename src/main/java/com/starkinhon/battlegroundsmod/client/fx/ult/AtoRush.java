// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Crista;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Farpas;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Rastros;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Kaioken Rush (C): every step leaves a tongue of fire on the way and a red image of him that comes apart; each of the four blows
// has a snap of its own and the kick pushes a wave ahead. The aura and the outline are the game's.
final class AtoRush extends AtoGoku {
    private record Imagem(Corpo corpo, float t) {
    }

    private final UltGl.Sorte r = new UltGl.Sorte(57);
    private final List<Imagem> imagens = new ArrayList<>();
    private final Farpas farpas = new Farpas(GokuPecas.VERMELHO);
    private final Gotas gotas = new Gotas(GokuPecas.VERMELHO);
    private final Poeira poeira = new Poeira(6);
    private final Rastros rastros = new Rastros();
    private final Lote jatos = lote(GokuPecas.jatos(GokuPecas.VERMELHO));
    private final Bola clarao = new Bola(GokuPecas.VERMELHO, 3.4f, 0);
    private final Crista crista = new Crista(GokuPecas.VERMELHO);
    private Lascas pedras;
    private float bateu = -1, chute = -1;
    private final Vector3f c = new Vector3f(), piso = new Vector3f(), e = new Vector3f(0, 0, 1);

    AtoRush(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(GokuNet.RUSH, dono, pos, dir, agora);
        vermelho();
        bloom = .25f;
        lote(farpas.l);
        lote(gotas.l);
        lote(poeira.l);
        lote(rastros.l);
        c.set(pe).add(0, 1.2f, 0);
        // round whoever takes it
        pedras = new Lascas(57, pos.add(dir), n(26), 3.2f, t + .05f, 1.1f, .8f, 1.2f, .07f, .1f);
    }

    // 1 a step: pos where he was, dir how far he goes, valor which one, outro the way he turns up there;
    // 2 a blow: pos the target's middle, dir the way of it, valor which one
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        int k = (int) valor;
        if (fase == 1) {
            passo(k, pos, dir, outro);
        } else if (fase == 2) {
            golpe(k, rel(pos), dir);
        }
    }

    private void passo(int k, Vec3 pos, Vec3 dir, float yaw) {
        if (entidade() instanceof LivingEntity l) {
            if (!l.isInvisible() && !FxAnchor.firstPersonSelf(dono)) {
                Corpo corpo = Corpo.de(l);
                if (corpo != null) {
                    imagens.add(new Imagem(corpo, t));
                }
            }
            salta(l, pos.add(dir), yaw);
        }
        Vector3f a = rel(pos).add(0, 1, 0), b = rel(pos.add(dir)).add(0, 1, 0), d = new Vector3f(b).sub(a);
        if (d.lengthSquared() > .01f) {
            Vector3f s = new Vector3f(-d.z, 0, d.x);
            if (s.lengthSquared() < 1.0e-5f) {
                s.set(1, 0, 0);
            }
            s.normalize();
            Vector3f m = new Vector3f(a).lerp(b, .5f).add(new Vector3f(s).mul(new float[] {.5f, 1.7f, -1.5f, 1.9f, -1.6f}[k]));
            m.y += new float[] {.2f, .5f, -.2f, .7f, -.3f}[k];
            rastros.um(t, a, m, b, t - .02f, .05f, k > 0 ? .46f : .62f, k > 0 ? .46f : .55f);
            for (float o = -.35f; k > 0 && o < .5f; o += .75f) {
                rastros.um(t, new Vector3f(a).add(0, o, 0), new Vector3f(m).add(0, o * 2.2f, 0).add(new Vector3f(s).mul(o)), new Vector3f(b).add(0, o * .6f, 0), t, .06f, .34f + .1f * r.f(), .16f);
            }
        }
        Vector3f de = new Vector3f(a.x, chao(a.x, a.z, a.y - 1, 1.5f), a.z), ate = new Vector3f(b.x, chao(b.x, b.z, b.y - 1, 1.5f), b.z);
        if (temChao(ate, .5f)) {
            poeira.roda(r, t, n(k > 3 ? 12 : 7), ate, t + .02f, .05f, .4f, 3, .7f, .7f, .22f);
        }
        if (k == 0 && temChao(de, .5f)) {
            poeira.roda(r, t, n(12), de, t, .05f, .5f, 5, .8f, .9f, .3f);
        }
    }

    private void golpe(int k, Vector3f onde, Vec3 dir) {
        bateu = t;
        c.set(onde);
        rumo(dir.x, dir.z);
        e.set(rx, 0, rz);
        switch (k) {
            case 0 -> farpas.mais(r, t, n(9), c, e, t, 1.5f, .10f, .9f, .5f, .20f, -.3f, 3.4f);
            case 1 -> farpas.mais(r, t, n(8), new Vector3f(c).add(0, .3f, 0), e, t, 1.9f, .08f, .95f, 1.2f, .20f, 0, 6.283f);
            case 2 -> farpas.mais(r, t, n(13), new Vector3f(c).add(0, -.15f, 0), e, t, 1.4f, .12f, .5f, .2f, .22f, 0, 6.283f);
            case 3 -> farpas.mais(r, t, n(9), new Vector3f(c).add(0, .25f, 0), new Vector3f(rx, 1.6f, rz).normalize(), t, 2.2f, .10f, .8f, 1.3f, .24f, 0, 6.283f);
            default -> {
                chute = t;
                piso.set(c.x, chao(c.x, c.z, c.y - 1, 2.2f), c.z);
                farpas.mais(r, t, n(22), c, new Vector3f(rx, .3f, rz).normalize(), t, 2.9f, .15f, .8f, .25f, .28f, 0, 6.283f);
                farpas.mais(r, t, n(8), c, new Vector3f(rx, .35f, rz).normalize(), t + .02f, 4.6f, .09f, .75f, 1.8f, .34f, 0, 6.283f);
                boolean chaoPerto = temChao(piso, .6f);
                GokuPecas.parte(jatos, r, n(9), new Vector3f(piso).add(0, .4f, 0), 2.3f, rx, rz, t + .02f, .7f, .2f, true, (x, z) -> chaoPerto ? chao(x, z, piso.y, 4) + .1f : piso.y - 1);
                if (chaoPerto) {
                    poeira.leva(r, t, n(26), new Vector3f(e).mul(.5f).add(piso), t + .02f, .05f, .5f, false, 10, 2, 1.2f, .42f, 2.2f, (float) Math.atan2(rx, rz), .05f);
                }
                estala(c, 0xFFDBCC, .14f, 2, .3f, 3);
            }
        }
        boolean fim = k > 3;
        for (int i = n(fim ? 60 : 14); i > 0; i--) {
            Vector3f q = GokuPecas.v3(r.d() - .5, r.d() - .3, r.d() - .5).normalize().mul((fim ? 6 : 3.4f) * (.4f + r.f())).add(new Vector3f(e).mul((fim ? 11 : 5) * r.f()));
            gotas.um(t, new Vector3f(c), q.add(0, 1.5f, 0), t + .02f * r.f(), .3f + .4f * r.f(), (.025f + .06f * r.f() * r.f()) * (fim ? 1.5f : 1), 12);
        }
    }

    @Override
    float fim() {
        return chute < 0 ? falou + 1 : chute + 1.7f;
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = chute < 0 ? cortado() ? th : -1 : t - chute;
        if (q > 1.3f) {
            return false;
        }
        pedras.desenha(cam, t, chute < 0 ? tc : chute, q);
        return true;
    }

    // the last of the dust asks for nothing of the scene
    @Override
    boolean quieto() {
        return chute >= 0 && t > chute + .92f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float h = bateu < 0 ? 9 : t - bateu, ch = chute < 0 ? -1 : t - chute;
        float liga = su((t - INI) / .1f) * (ch < 0 ? 1 : 1 - su((ch - .3f) / .45f));
        boolean fim = chute >= 0;
        luz(pes().add(0, 1.2f, 0), .3f, fim && h < .5f ? 7 : 4, Math.max(.55f * liga, h < .5f ? (fim ? 1.2f : .9f) * exp(-h * 7) : 0));
        v.set("uVento", ch > 0 ? 1.5f * exp(-ch * 3) : .3f * liga);
        anel(piso, ch, .9f, 5, .8f, 12);
        onda(c, 6, ch, .35f);
    }

    @Override
    void malhas() {
        solidas = true;
        for (Imagem i : imagens) {
            float q = t - i.t;
            i.corpo.fantasma(this, q > .42f ? 1 : .12f + .88f * Math.max(0, q) / .42f);
        }
        soltos(rastros.l, farpas.l, gotas.l);
        float ch = chute < 0 ? -1 : t - chute;
        if (ch > .02f && ch < .5f) {
            float u = eo(ch / .5f, 2);
            crista.desenha(this, t * 1.5f, new Vector3f(e).mul(.5f + 6.5f * u).add(c).add(0, .05f + 1.9f * u, 0), new Vector3f(rx, .3f, rz), .55f + 1.5f * eo(ch / .45f, 3), .10f + .9f * su((ch - .1f) / .38f));
        }
    }

    @Override
    void frente() {
        float h = bateu < 0 ? 9 : t - bateu, vd = chute >= 0 ? .20f : .12f;
        if (h < vd) {
            clarao.desenha(this, t * 3, c, (chute >= 0 ? 1.05f : .52f) * eo(h / .035f, 2) * (1 - su((h - .04f) / (vd - .04f))), 0);
        }
        soltos(jatos, poeira.l);
    }

    @Override
    void livra() {
        super.livra();
        clarao.livra();
        crista.livra();
        imagens.forEach(i -> i.corpo.livra());
    }
}
