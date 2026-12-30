// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashSet;
import java.util.Set;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.KuririnPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.KuririnPecas.Tentaculos;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Kakusan Koha (C): the ball goes up with a thick tail, swells, pushes out and becomes 14 bent rays of ki, each with a drop for a
// head that squashes on the ground.
final class AtoKakusan extends AtoKuririn {
    private static final int RAIOS = 14;
    private static final float SOBE = 5 * TK, PARA = 9 * TK, AREA = 11.2f;

    private final Bola bola = new Bola();
    private final Tentaculos grossos = new Tentaculos(60, 12, 6), respingos = new Tentaculos(22, 8, 9);
    private final Lote pocas = lote(KuririnPecas.pocas()), estala = lote(KuririnPecas.faiscas(3));
    private final Set<Integer> feixes = new HashSet<>();
    private int id = -1, sal;
    private float subiu = -1, abriu = -1, caiu = -1;
    // the hands, where it opens, the middle of the ground under it, the last one to land
    private final Vector3f maos = new Vector3f(), alto = new Vector3f(), meio, ultimo = new Vector3f();

    // meio: the middle of where it will rain
    AtoKakusan(int dono, Vec3 pos, Vec3 meio, double agora) {
        super(GokuNet.KAKUSAN, 14, dono, pos, meio.subtract(pos), agora);
        this.meio = rel(meio);
        lote(grossos.l);
        lote(respingos.l);
    }

    @Override
    boolean guarda(int kind, int qual) {
        return kind == SubNet.KI_BALL && qual == id || kind == SubNet.KI_BEAM && feixes.contains(qual);
    }

    // 1 the ball goes (dir: the place where it opens, valor its id, outro the throw of the dice); 2 it opens; 3 one of the rays (pos
    // where it lands, dir: how thick, after and in how many ticks, valor: which one, + 100 if it goes for somebody, outro its id);
    // 4 that one lands (dir.x the ground, outro the colour of the ground)
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        switch (fase) {
            case 1 -> {
                subiu = t;
                id = (int) valor;
                sal = (int) outro;
                maos.set(rel(pos));
                alto.set(rel(dir));
                boolean olhos = olhos();
                if (olhos) {
                    maos.add(rx * .8f, -.75f, rz * .8f);
                }
                grossos.mais(t, maos, alto, new Vector3f(maos).lerp(alto, .5f).add(GokuPecas.vira(-.5, .2, .3, rx, rz)), t, SOBE, olhos ? .13f : .42f, 1.1f, 1.2f, .16f, .52f, 1);
                float[] ru = new float[RAIOS * 3];
                for (int i = 0; i < RAIOS; i++) {
                    Vector3f b = i < 6 ? new Vector3f(meio).add(0, 1.2f, 0) : new Vector3f(meio).add((h(i, 3) - .5f) * AREA, 0, (h(i, 4) - .5f) * AREA), d = curva(i, b, i < 6).sub(alto).normalize();
                    ru[i * 3] = d.x;
                    ru[i * 3 + 1] = d.y;
                    ru[i * 3 + 2] = d.z;
                }
                bola.rumos(ru);
            }
            case 2 -> {
                abriu = t;
                for (int i = n(24); i > 0; i--) {
                    KuririnPecas.faisca(estala, t, alto, solto().mul(4 + 7 * r.f()), t + .03f * r.f(), .25f + .3f * r.f(), .016f + .03f * r.f(), 1.2f, 2);
                }
            }
            case 3 -> {
                int i = (int) valor % 100;
                boolean alguem = valor >= 100;
                feixes.add((int) outro);
                Vector3f b = rel(pos);
                float vai = (float) dir.z * TK;
                grossos.mais(t, alto, b, curva(i, b, alguem), t + (float) dir.y * TK, vai, (float) dir.x * .55f * 1.55f, 1.75f, 2, vai * .80f, vai + .28f, 1);
            }
            case 4 -> esborracha(rel(pos), valor < 100, (float) dir.y, (int) outro);
            default -> {
            }
        }
    }

    // the same dice the server throws for where each one falls
    private float h(int i, int k) {
        return Db.hash(i, k, sal);
    }

    // The point that bends the way of a ray: out to its side and up before it comes down.
    private Vector3f curva(int i, Vector3f b, boolean alguem) {
        double a = alguem ? i / 6.0 * 6.283 + .4 : Math.atan2(b.z - alto.z, b.x - alto.x) + (h(i, 21) - .5) * .5, fora = alguem ? 2.2 + 1.8 * h(i, 22) : 1.2 + 1.8 * h(i, 22);
        return new Vector3f(alto).lerp(b, .38f).add(v3(Math.cos(a) * fora, .9 + 2.2 * h(i, 23), Math.sin(a) * fora));
    }

    private void esborracha(Vector3f p, boolean chao, float grosso, int cor) {
        caiu = t;
        ultimo.set(p);
        float w = grosso * .55f, tam = .6f + grosso * 1.6f, a0 = r.f() * 6.283f;
        if (chao) {
            p.y += .06f;
            KuririnPecas.poca(pocas, t, p, tam * .92f, t, .34f + .1f * r.f());
        }
        int n = chao ? 6 : 3;
        for (int i = 0; i < n; i++) {
            double a = a0 + (i + .7 * r.d()) / n * 6.283, d = tam * (.6 + .75 * r.d());
            float al = tam * (.5f + 1.1f * r.f());
            Vector3f b = new Vector3f(p).add((float) (Math.cos(a) * d), chao ? -.02f : -1, (float) (Math.sin(a) * d));
            respingos.mais(t, p, b, new Vector3f(p).lerp(b, .45f).add(0, al * 1.7f, 0), t + .01f * r.f(), .20f + .16f * r.f(), w * (.22f + .30f * r.f()), 1.9f, .34f + .3f * r.f(), .06f, .42f + .1f * r.f(), 0);
        }
        for (int i = n(9); i > 0; i--) {
            Vector3f d = solto();
            KuririnPecas.faisca(faiscas, t, p, v3(d.x * 5, 2 + 5 * r.d(), d.z * 5), t + .02f * r.f(), .2f + .3f * r.f(), .014f + .02f * r.f(), 1, 2);
        }
        for (int i = chao ? n(5) : 0; i > 0; i--) {
            double a = r.d() * 6.283, c = Math.cos(a), s = Math.sin(a);
            KuririnPecas.farpa(farpas, t, new Vector3f(p).add((float) c * .3f, 0, (float) s * .3f), v3(c * .8, .5 + .7 * r.d(), s * .8), .4f + .6f * r.f(), .05f + .06f * r.f(), t + .02f * r.f(), .3f + .2f * r.f(), cor);
            if (i < 5) {
                KuririnPecas.po(poeira, t, new Vector3f(p).add((float) c * .4f, .1f, (float) s * .4f), v3(c * 2.2, .5, s * 2.2), t + .06f + .08f * r.f(), .7f + .6f * r.f(), .34f + .30f * r.f(), cor);
            }
        }
    }

    @Override
    float fim() {
        return abriu < 0 ? falou + 1.2f : Math.max(abriu + 1, caiu + 1.5f);
    }

    @Override
    boolean quieto() {
        return caiu >= 0 && t > caiu + .7f && t > abriu + 1;
    }

    @Override
    Vec3 centro() {
        return subiu < 0 ? ancora : mundo(alto);
    }

    // where the ball is and how big
    private final Vector3f onde = new Vector3f();
    private float raio, bro;

    @Override
    void quadro(double agora) {
        volLiga = false;
        float s = t - INI, q = subiu < 0 ? -1 : t - subiu;
        bro = 0;
        if (q < 0) {
            palmas();
            raio = (.10f + .14f * su(s / .1f)) * (olhos() ? .4f : 1);
        } else if (q < SOBE) {
            float u = cl(q / SOBE, 0, 1);
            onde.set(maos).lerp(alto, u * (.75f + .25f * u));
            raio = (.28f + .24f * eo(u, 3)) * (olhos() ? mx(.4f, 1, u) : 1);
        } else if (abriu < 0) {
            float k = cl((q - SOBE) / PARA, 0, 1);
            onde.set(alto);
            raio = .52f * (1 + .30f * su(k)) + .03f * sin(s * 26);
            bro = (float) Math.pow(k, 2.2);
        } else {
            float k = (t - abriu) / .34f;
            onde.set(alto);
            raio = k < 1 ? .68f * (float) Math.pow(1 - k, .7) : 0;
            bro = 1;
        }
        raio *= corta;
        if (abriu < 0 || t < abriu + .1f) {
            clareia(onde, .38f * su(s / .1f) * corta, .6f, 9);
        } else {
            clareia(new Vector3f(ultimo).add(0, .8f, 0), caiu < 0 ? 0 : .55f * exp(-(t - caiu) * 6), .5f, 9);
        }
    }

    // between his two hands, before it goes
    private void palmas() {
        Vector3f d = punho(true), e = punho(false);
        Entity x = entidade();
        if (d != null && e != null) {
            onde.set(d).add(e).mul(.5f).add(rx * .12f, 0, rz * .12f);
        } else if (x != null) {
            onde.set(rel(x.getPosition(UltCena.parcial()).add(0, x.getBbHeight() * (olhos() ? .42 : .58), 0).add(x.getViewVector(UltCena.parcial()).scale(olhos() ? .9 : .55))));
        }
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(faiscas, estala, farpas);
    }

    @Override
    void frente() {
        soltos(poeira, pocas);
        grossos.desenha(this, t);
        respingos.desenha(this, t);
        bola.desenha(this, onde, raio, bro);
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
    }
}
