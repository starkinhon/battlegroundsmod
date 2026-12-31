// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Fumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Nucleo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Veias;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Raikiri (Z): the lightning runs down from his hand and holds on to the ground; low on the run, it leaves bolts caught in the
// furrow; and it goes through: a tree of lightning out of their back and a crack of light across the body.
final class AtoRaikiri extends AtoKakashi {
    // a piece of the furrow: where, when
    private record Passo(Vector3f p, float t) {
    }

    private final Nucleo mao = nucleo(new Nucleo()), golpe = nucleo(new Nucleo(.10f, .2f, 20));
    private final Fumo po = fumo(Fumo.terra(.5f));
    private final List<Passo> vala = new ArrayList<>();
    private float corre = -1, bate = -1, para = -1;
    private final int bola;
    private int alvo = -1;
    private boolean cao;
    private Vector3f onde = new Vector3f();
    private float forca, chao;

    AtoRaikiri(int dono, Vec3 pos, Vec3 dir, int bola, double agora) {
        super("kk_nevoa", KakashiNet.RAIKIRI, dono, pos, dir, 31, agora);
        this.bola = bola;
        veias = new Veias(3600);
        chao = pe.y;
        v.set("uNb", 0, -1, 0, 1).set("uNa", 0, 0, 1, 0).set("uNc", .7f, 0, 0, 0);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.CHIDORI && id == bola || kind == SubNet.KK_CUT && id == alvo;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            corre = t;
            pe = rel(pos);
            rumo(dir.x, dir.z);
            lugarDela();
        } else if (fase == 2) {
            alvo = (int) b;
            boolean outro = bate >= 0;
            bate = t;
            onde = rel(pos);
            float g = chao(onde.x, onde.z, onde.y - 1, 3);
            for (int i = 0, n = n(22); i < n; i++) {
                double a = i * 2.4 + r.d(), q = 1 + .7 * r.d();
                po.um(t, KakashiPecas.v3(onde.x + cos(a) * q, g + .1, onde.z + sin(a) * q), vai(0, 0, 1).add((float) (cos(a) * 2.6), (float) (.5 + r.d()), (float) (sin(a) * 2.6)), t + .02f + .05f * r.f(), .7f + .6f * r.f(),
                        .45f + .6f * r.f(), g + .03f);
            }
            if (outro) {
                para = -1;
            }
        } else if (fase == 3) {
            para = t;
        } else if (fase == 4) {
            cao = true;
            para = t;
        }
    }

    @Override
    float fim() {
        return cao ? para + .7f : bate >= 0 ? bate + 2.4f : para >= 0 ? para + 1.8f : corre >= 0 ? falou + 2.4f : falou + 1.3f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        veias.zera();
        LivingEntity e = eu();
        Vector3f m = mao(-11.5f);
        float q = ticks(bate), viva = cortado() ? Math.max(0, 1 - th / .12f) : 1, tam = 0;
        if (e != null) {
            Vector3f p = rel(e.getPosition(UltCena.parcial()));
            chao = corre < 0 || Math.abs(p.y - chao) > 1.4f ? chao(p.x, p.z, p.y, 2.5f) : chao;
            if (corre >= 0 && para < 0 && bate < 0 && !cortado()) {
                Vector3f u = vala.isEmpty() ? null : vala.get(vala.size() - 1).p();
                if (u == null || u.distance(p) > .85f) {
                    vala.add(new Passo(p, t));
                    for (int i = 0; i < n(3); i++) {
                        float g = chao(p.x, p.z, p.y, 1.5f);
                        po.um(t, perto(new Vector3f(p.x, g + .1f, p.z), (r.d() - .5) * .9 - .3, 0, (r.d() - .5) * .8), vai((r.d() - .5) * 2.4, .5 + .8 * r.d(), -1.2), t + .03f, .5f + .5f * r.f(), .25f + .4f * r.f(), g + .03f);
                    }
                }
            }
        }
        if (cao) {
            // the hound's own act goes on with the lightning; only the mist is left to go here
            tam = 0;
        } else if (corre < 0) {
            tam = t > INI + .02f ? degraus((t - INI - .1f) / .5f) : 0;
        } else {
            float f = bate >= 0 ? bate + .2f : para >= 0 ? para : 1e9f;
            tam = 1.15f * (1 - su((t - f) / .35f));
        }
        tam *= viva;
        forca = tam;
        if (tam > .02f) {
            if (corre < 0) {
                segura(m, tam, 10, chao);
            } else {
                float fino = olhos() ? .55f : 1;
                for (int i = 0, n = n(7); i < n; i++) {
                    double ep = piso(t * 20 / 3 + h(i, 2) * 3), a = i / (double) n * 6.283 + h(i, ep) * 1.6, R = 1 + 1.8 * h(i, ep, 1);
                    Vector3f g = perto(m, cos(a) * R * .75, 0, -.3 - R * h(i, ep, 7) * 1.7);
                    g.y = chao + .03f;
                    veias.raio(t, m, g, j(10 + i, .030 * tam * fino * (.6 + .8 * h(i, 3))).abre(.20).galhos(3).per(3).chao(chao).ponta(.35));
                }
                estala(m, tam * fino, 40, n(5));
            }
            if (!olhos()) {
                Vector3f c = mao(-3);
                for (int i = 0; i < 2; i++) {
                    veias.raio(t, m, perto(c, .14 * (i * 2 - 1), 0, .1), j(50 + i, .016 * tam).abre(.34).galhos(0).per(2.5).passo(.08));
                }
            }
        }
        // what stays caught in the furrow and dies from the back to the front
        for (int i = 1; i < vala.size(); i++) {
            Passo a = vala.get(i - 1), b = vala.get(i);
            float u = t - b.t() - .04f, dura = .30f + .5f * h(i, 8);
            if (u < 0 || u > dura) {
                continue;
            }
            float k = (1 - u / dura) * viva;
            veias.raio(t, perto(a.p(), -.3 + (h(i, 1) - .5) * .6, -.4, 0), perto(b.p(), -.3 + (h(i, 2) - .5) * .8, -.15 + .5 * h(i, 3), .5 * h(i, 4)), j(70 + i, .045 * k * (.6 + .7 * h(i, 5))).abre(.24).galhos(2).per(2 + h(i, 6) * 2).chao(a.p().y - .9));
        }
        LivingEntity dele = vivo(alvo);
        if (q > 0 && q < 15) {
            float k = q / 20;
            if (k < .34f) {
                Vector3f a = perto(onde, 0, .1, -.3 + Math.min(k * 3, .4));
                float f = 1 - su((k - .1f) / .24f);
                for (int i = 0, n = n(11); i < n; i++) {
                    double g = i * 2.399 + h(i, 4), R = .25 + 1.0 * h(i, 5), L = (2.2 + 4.2 * h(i, 6)) * eo(k / .10f, 3);
                    Vector3f d = vai(cos(g) * R, sin(g) * R * .75 + .12, 1).normalize();
                    veias.raio(t, a, mais(a, d.x * L, d.y * L, d.z * L), j(90 + i, (.045 + .06 * h(i, 7)) * f).abre(.17).galhos(4).per(3.2).inteiro().chao(chao));
                }
            }
            float f2 = k < .22f ? 1 : 1 - (k - .22f) / .5f;
            if (f2 > 0 && dele != null) {
                veias.raio((float) piso(t * 8) / 8, corpo(dele, 6.5, 5, 0), corpo(dele, -6.5, -17, 0), j(120, .13 * f2).abre(.10).galhos(5).fixo().ponta(.5).passo(.3));
                choque(dele, 130, 4, f2, .022f);
            }
        }
        float pisca = .88f + .12f * sin(t * 63) * sin(t * 41);
        mao.em(m, (.55f + .75f * tam) * pisca * (olhos() ? .42f : 1), tam > .02f ? 1 : 0);
        golpe.em(perto(onde, 0, .1, .3), (olhos() ? 1.7f : 3.4f) * eo(q / 2.4f, 3), q > 0 ? exp(-q * .42f) : 0);
        float lb = q > 0 ? exp(-q * .17f) : 0;
        if (lb > forca * .5f) {
            clareia(perto(onde, 0, .5, .5), 1.5f * lb, 6);
        } else {
            clareia(new Vector3f(m.x, Math.max(m.y, chao + .5f), m.z), .62f * forca * pisca, 3.4f);
        }
        // charged mist round his feet, then down the furrow
        float ch = (corre < 0 ? su((t - INI - .1f) / .55f) : 1 - su((t - corre) / .35f)) * (cortado() ? 1 - su(th / .6f) : 1) * (cao ? 1 - su((t - para) / .45f) : 1);
        float longe = vala.isEmpty() ? 0 : pagina(vala.get(vala.size() - 1).p());
        boolean esteira = corre >= 0 && longe > .4f && t < (bate >= 0 ? bate : para >= 0 ? para : t) + 1.4f;
        if (ch > .01f && corre < 0 || esteira) {
            volLiga = true;
            passos = 16;
            float raio = 1.2f + 2.6f * su((t - INI) / .8f);
            v.set("uNa", 0, corre < 0 ? .3f : 0, raio, .95f * ch).set("uPiso", pe.y - .9f);
            if (esteira) {
                float ve = Math.max(4, longe / Math.max(.05f, vala.get(vala.size() - 1).t() - corre));
                v.set("uNb", 0, longe, corre, ve).set("uNc", .72f, -.3f, .72f, t);
                Vector3f c = la(-.3f, .3f, longe / 2);
                v.set("uVS", c.x, c.y, c.z, longe / 2 + 3);
            } else {
                v.set("uNb", 0, -1, 0, 1).set("uNc", .72f, 0, 0, t).set("uVS", pe.x, pe.y + .3f, pe.z, raio + 1);
            }
        }
        // what it dug is still hot with it
        float quente = .42f * (1 - su(((bate >= 0 ? t - bate : para >= 0 ? t - para : 0) - .5f) / 1)) * viva;
        if (vala.size() > 1 && !solido(mais(vala.get(vala.size() / 2).p(), 0, -.5, 0))) {
            Vector3f a = vala.get(0).p(), b = vala.get(vala.size() - 1).p();
            v.set("uVala", a.x, a.z, b.x, b.z).set("uValaQ", quente, .6f, a.y - .3f);
        } else {
            v.set("uValaQ", 0, 1, 0);
        }
        brasa(new Vector3f(onde.x, chao, onde.z), 1.6f, .6f, bate < 0 ? -1 : t - bate, 1.4f);
        v.set("uVento", .25f * forca);
    }

    // how far ahead of where the run began
    private float pagina(Vector3f p) {
        return (p.x - pe.x) * rx + (p.z - pe.z) * rz;
    }

    @Override
    Vec3 centro() {
        return bate >= 0 ? mundo(onde) : eu() != null ? eu().position() : ancora;
    }
}
