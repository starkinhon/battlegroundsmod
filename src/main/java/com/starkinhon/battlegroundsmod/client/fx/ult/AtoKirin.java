// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Coluna;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Dragao;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Fagulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Fio;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Miolo;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Olhar;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Relampago;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SasukeNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Kirin (V): clouds are born only over the target, lit from inside where the bolt runs; the dragon shows its head, roars and falls;
// thick bolts, roots of light on the ground that cool each in its own time, and a cage of arcs that closes upwards and snaps. The sky
// round it does not change.
final class AtoKirin extends AtoSasuke {
    private static final float R = 8, NUNCA = 1.0e9f, ESTALA = .93f;

    // one root on the ground: which way and how far, which bolt, how thick, how long it takes to cool
    private record Raiz(double x, double z, double s, double w, float esfria) {
    }

    private final int alvo;
    private final UltGl.Sorte r = new UltGl.Sorte(202);
    private final Olhar olhar = new Olhar();
    private final Relampago rel = new Relampago(60000);
    private final Miolo miolo = new Miolo();
    private final Coluna coluna = new Coluna();
    private final Clarao clarao = new Clarao(.24f, .58f, 1.35f);
    private final Nuvem nuvem = new Nuvem(r, 50);
    private final Dragao dragao = new Dragao();
    private final Fagulhas fag = new Fagulhas(14, 1.9f, .4f);
    private final Fumaca fumo = new Fumaca(41, new float[] {.66f, .66f, .68f}, new float[] {.30f, .29f, .32f}, new float[] {.40f, .75f, 1.3f});
    private final Raiz[] raizes = new Raiz[11];
    private Lascas pedras;
    private float chama = NUNCA, desce = NUNCA;
    private boolean baixo;
    private final Vector3f ceu = new Vector3f(), cai = new Vector3f(), m = new Vector3f();
    private final float[] l1 = new float[4], l2 = new float[4];
    private float mao;

    AtoKirin(int dono, Vec3 pos, Vec3 dir, int alvo, double agora) {
        super(SasukeNet.KIRIN, dono, pos, dir, AZUL, agora);
        this.alvo = alvo;
        v.set("uQ1", .02f, .12f, .62f).set("uQ2", .40f, .80f, 1.4f);
        lote(fag.l);
        lote(fumo.l);
        ceu.set(pe).add(0, 22, 0);
        cai.set(pe);
        c.set(pe);
        for (int i = 0; i < raizes.length; i++) {
            double a = i / (double) raizes.length * 6.283 + (r.d() - .5) * .4, l = R * (.85 + .6 * r.d());
            raizes[i] = new Raiz(Math.cos(a) * l, Math.sin(a) * l, 900 + i * 7.7, .07 + .05 * r.d(), .9f + .9f * r.f());
        }
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, float b, float c) {
        return seusOlhos(kind, id, b) && t < INI + 1;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            chama = t;
            pedras = new Lascas(202, mundo(pe), n(44), 7.5f, t + 2.1f, 1.4f, .8f, 3, .12f, .4f);
        } else if (fase == 2) {
            desce = t;
            cai.set(rel(pos.add(dir))).sub(0, .9f, 0);
        } else if (fase == 3 && est < 0) {
            est = t;
            baixo = outro > .5f;
            c.set(rel(pos));
            if (baixo) {
                c.y = valor - (float) ancora.y;
            }
            cai.set(c);
            v.set("uImp", c.x, c.y, c.z);
            bate();
        }
    }

    private void bate() {
        for (int i = 0, n = baixo ? n(38) : 0; i < n; i++) {
            double a = i * 2.4 + r.d(), q = 1.5 + 5 * Math.sqrt(r.d()), k = 4 + 7 * r.d(), x = Math.cos(a), z = Math.sin(a);
            fumo.um(t, SasukePecas.v3(c.x + x * q, c.y + .2, c.z + z * q), SasukePecas.v3(x * k, 1 + 2.6 * r.d(), z * k), t + .06f + .16f * r.f(), 1.1f + 1.3f * r.f(), .7f + 1.2f * r.f() * r.f());
        }
        for (int i = baixo ? n(24) : 0; i > 0; i--) {
            double a = r.d() * 6.283, q = 5 * Math.sqrt(r.d()), x = Math.cos(a), z = Math.sin(a);
            fumo.um(t, SasukePecas.v3(c.x + x * q, c.y - 1.4 + r.d(), c.z + z * q), SasukePecas.v3(x * .8, 1.4 + 2.2 * r.d(), z * .8), t + .55f + .7f * r.f(), 1.2f + 1.3f * r.f(), .6f + .9f * r.f());
        }
        for (int i = n(120); i > 0; i--) {
            double a = r.d() * 6.283, k = 5 + 17 * r.d(), x = Math.cos(a), z = Math.sin(a);
            fag.um(t, SasukePecas.v3(c.x + x * .8, c.y + .5, c.z + z * .8), SasukePecas.v3(x * k, 4 + 16 * r.d(), z * k), t + .03f * r.f(), .35f + .9f * r.f(), .018f + .035f * r.f() * r.f());
        }
    }

    @Override
    float fim() {
        return est >= 0 ? est + 3.4f : chama < NUNCA ? falou + 6 : INI + 2.6f;
    }

    @Override
    boolean blocos(Vec3 cam) {
        float u = est < 0 ? -1 : t - est;
        if (pedras == null || u > 1) {
            return false;
        }
        if (u < 0) {
            pedras.desenha(cam, t, tc, th);
        } else {
            pedras.joga(cam, t, est, 9 * eo(u, 2), 5 * u - 9 * u * u, 1 - su((u - .3f) / .6f));
        }
        return true;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float u = est < 0 ? -1 : t - est;
        boolean on = t > chama, voa = t > desce;
        m.set(mao(11));
        LivingEntity a = alvo < 0 || voa ? null : vivo(alvo);
        if (a != null) {
            cai.set(onde(a));
        }
        // the light going about inside the clouds
        float forca = on ? (.25f + .75f * su((t - chama - 1.6f) / 2)) * (u > 0 ? 1.8f * exp(-u * 2.5f) : 1) * corta : 0;
        raioDentro(l1, 0, forca);
        raioDentro(l2, 1, forca);
        if (u > 0 && u < .5f) {
            l1[0] = c.x;
            l1[1] = ceu.y - 2;
            l1[2] = c.z;
            l1[3] = 6 * exp(-u * 5);
        }
        float q = on ? (t - chama - 2.8f) * 20 : 0;
        dragao.poe(t, voa ? 22 + Math.min(est < 0 ? 5.9f : 99, (t - desce) * 20) : Math.min(22, q), ceu, cai);
        dragao.op *= corta;
        rel.comeca();
        float s1 = on ? su((t - chama) / .1f) * (1 - su((t - chama - .9f) / .3f)) : .7f * su((t - INI - .3f) / .3f), s2 = voa ? 1 - su((t - desce - .45f) / .2f) : 0;
        mao = Math.max(s1, s2) * corta;
        if (mao > .02f) {
            SasukePecas.vivos(t, 4, 401, (i, s, id) -> {
                Vector3f d = SasukePecas.v3(SasukePecas.ha(s) * 2 - 1, .3 + 1.2 * SasukePecas.ha(s + 1), SasukePecas.ha(s + 2) * 2 - 1).normalize();
                rel.risca(m, d.mul((.3f + .7f * SasukePecas.ha(s + 3)) * (olhos() ? .5f : 1)).add(m), new Fio(s, .014).jeito(.25, 2, SasukePecas.apaga(id) * mao).cresce(id * 5, 4));
            });
        }
        if (on) {
            raios(u);
        }
        float pi = .75f + .35f * SasukePecas.pisca(t);
        if (u > 0) {
            clareia(new Vector3f(c).add(0, 3.4f, 0), (1.35f * exp(-u * 3.2f) + .45f * (1 - su((u - .9f) / .9f))) * pi, 14, 2.4f);
            onda(new Vector3f(c).add(0, 1, 0), 14, u, .4f);
            if (baixo) {
                anel(c, u - .04f, 1.7f, 12, 1.7f, 16);
                v.set("uQuei", c.x, c.z, 8.2f * eo(u / .25f, 3), .85f * (1 - su((t - fim() + 1) / .9f))).set("uR", 7.5f).set("uBrasa", .9f * su(u / .06f) * (1 - su(u / 1.5f)));
            }
        } else if (voa) {
            Vector3f p = dragao.aparece() ? dragao.espinha[0] : cai;
            clareia(new Vector3f(p.x, Math.max(cai.y + 2, p.y), p.z), 1.1f * pi, 12, 1.5f);
        } else if (on && t > chama + 1) {
            clareia(new Vector3f(l1[0], l1[1] - 3, l1[2]), .30f * l1[3], 16, 1.5f);
        } else {
            clareia(m, .4f * mao * pi, 1.8f, .2f);
        }
        v.set("uVento", u > 0 ? 2.2f * exp(-u * 1.6f) : on ? .3f + .5f * su((t - chama) / 3) : .12f);
    }

    private void raioDentro(float[] l, int i, float forca) {
        double per = .13 + .05 * i, q = t / per + i * .4, n = Math.floor(q), f = q - n, a = SasukePecas.ha(n * 1.9 + i * 7) * 6.283, d = 9 * Math.sqrt(SasukePecas.ha(n * 3.1 + i));
        l[0] = ceu.x + (float) (Math.cos(a) * d);
        l[1] = ceu.y - .6f + 1.6f * SasukePecas.ha(n * 7.7);
        l[2] = ceu.z + (float) (Math.sin(a) * d);
        l[3] = SasukePecas.ha(n * 5.3 + i * 3) < mx(.35f, .95f, su((t - chama - 1) / 3)) ? 2.6f * forca * (float) (1 - f * f) : 0;
    }

    private void raios(float u) {
        SasukePecas.Chao piso = piso(c.y, 6);
        // under the clouds
        float q = su((t - chama - 1.3f) / 1.5f) * (u > 0 ? 1 - su((u - .3f) / .9f) : 1) * corta;
        if (q > .02f) {
            SasukePecas.vivos(t, n(Math.round(1 + 6 * q)), 431, 3, (i, s, id) -> {
                if (SasukePecas.ha(s + 9) > .25 + .6 * q) {
                    return;
                }
                double a0 = SasukePecas.ha(s) * 6.283, d = 8.5 * Math.sqrt(SasukePecas.ha(s + 1)), a1 = a0 + (SasukePecas.ha(s + 2) - .5) * 1.6, d1 = 9 * Math.sqrt(SasukePecas.ha(s + 3)), y = ceu.y - 1.9 - 1.2 * SasukePecas.ha(s + 4);
                rel.risca(SasukePecas.v3(ceu.x + Math.cos(a0) * d, y, ceu.z + Math.sin(a0) * d), SasukePecas.v3(ceu.x + Math.cos(a1) * d1, y - 1.6 * SasukePecas.ha(s + 5), ceu.z + Math.sin(a1) * d1),
                        new Fio(s, .055).jeito(.20, 4, SasukePecas.apaga(id) * q).cresce(id * 3, 5));
            });
        }
        // the mane: bolts jumping off the dragon's back
        if (dragao.aparece() && dragao.op > .05f) {
            SasukePecas.vivos(t, n(13), 461, (i, s, id) -> {
                int k = (int) (SasukePecas.ha(s) * 19);
                Vector3f a = dragao.espinha[k], b = dragao.espinha[Math.min(20, k + 1 + (int) (SasukePecas.ha(s + 1) * 3))], d = SasukePecas.sorteado(s + 2);
                float luz = SasukePecas.apaga(id) * dragao.op;
                if (a.y < c.y + .5f) {
                    return;
                }
                if (i < 7) {
                    rel.risca(new Vector3f(a).fma(.8f, d), new Vector3f(b).fma(.9f, d), new Fio(s, .045).jeito(.2, 2, luz).arco(d.x * .9, d.y * .9, d.z * .9).cresce(id * 4, 4));
                } else {
                    rel.risca(new Vector3f(a).fma(.6f, d), new Vector3f(a).fma(1.8f + 2.4f * SasukePecas.ha(s + 5), d), new Fio(s, .05).jeito(.24, 3, luz).cresce(id * 4, 4));
                }
            });
        }
        // the ground answers before it falls: threads rising round the target
        if (u < 0 && t > chama + 2.4f && !cortado() && Math.abs(chao(pe.x, pe.z, pe.y, 4) - pe.y) < 1.5f) {
            float k = su((t - chama - 2.4f) / 1.6f);
            SasukePecas.vivos(t, 7, 491, (i, s, id) -> {
                double an = SasukePecas.ha(s) * 6.283, d = 1 + 6.5 * SasukePecas.ha(s + 1);
                if (SasukePecas.ha(s + 7) > .3 + .5 * k) {
                    return;
                }
                Vector3f a = SasukePecas.v3(pe.x + Math.cos(an) * d, 0, pe.z + Math.sin(an) * d);
                a.y = piso.em(a.x, a.z);
                rel.risca(a, new Vector3f(a).add((SasukePecas.ha(s + 2) - .5f) * .9f, .5f + 1.7f * SasukePecas.ha(s + 3), (SasukePecas.ha(s + 4) - .5f) * .9f), new Fio(s, .016).jeito(.22, 1, SasukePecas.apaga(id) * k).cresce(id * 3, 4));
            });
        }
        if (u > 0) {
            queda(u, piso);
        }
    }

    private void queda(float u, SasukePecas.Chao piso) {
        double b = Math.floor(t * 20);
        float pr = 1 - su((u - .30f) / .45f), y1 = ceu.y - 1.5f;
        for (int i = 0; i < 4 && pr > 0; i++) {
            double s = 520 + i * 13 + (i < 1 ? Math.floor(b / 2) : b) * 3.7, a = SasukePecas.ha(s) * 6.283, q = i > 0 ? 1.6 : .3;
            rel.risca(SasukePecas.v3(c.x + Math.cos(a) * q * 2, y1, c.z + Math.sin(a) * q * 2), SasukePecas.v3(c.x + Math.cos(a) * q * .4, piso.em(c.x, c.z) + .1, c.z + Math.sin(a) * q * .4),
                    new Fio(s, new double[] {.52, .24, .17, .12}[i] * (.35 + .65 * pr)).jeito(new double[] {.075, .10, .13, .15}[i], i > 1 ? 5 : 2, Math.min(1, pr * 1.4)).fim(.8).cresce(1, 6));
        }
        if (baixo) {
            // the roots are born at once, stay where they are and cool each in its own time
            for (int i = 0; i < raizes.length; i++) {
                Raiz z = raizes[i];
                float k = 1 - su((u - .25f) / z.esfria);
                if (k > .02f) {
                    rel.risca(new Vector3f(c), SasukePecas.v3(c.x + z.x, c.y, c.z + z.z), new Fio(z.s, z.w * (.35 + .65 * k)).jeito(.13, FxConfig.effectQuality() < 2 ? 3 : 5, k * (u < .5f ? .8 + .2 * SasukePecas.ha(b + i) : 1)).chao(piso, .06, 0).fim(.45).cresce(u / .10, 6));
                }
            }
            SasukePecas.vivos(t, n(Math.round(13 * (1 - su((u - .7f) / 1.1f)))), 601, 3, (i, s, id) -> {
                double a0 = SasukePecas.ha(s) * 6.283, d = 7.6 * Math.sqrt(SasukePecas.ha(s + 1)), a1 = a0 + (SasukePecas.ha(s + 2) - .5) * .9, d1 = d + 1.2 + 2.6 * SasukePecas.ha(s + 3);
                rel.risca(SasukePecas.v3(c.x + Math.cos(a0) * d, c.y, c.z + Math.sin(a0) * d), SasukePecas.v3(c.x + Math.cos(a1) * d1, c.y, c.z + Math.sin(a1) * d1),
                        new Fio(s, .035).jeito(.18, 3, SasukePecas.apaga(id) * (1 - .6 * su(u / 1.6f))).chao(piso, .06, .25).cresce(id * 3, 4));
            });
        }
        // the cage: arcs from the edge up to the top, that close and snap
        float g = su((u - .10f) / .12f) * (1 - su((u - ESTALA + .01f) / .06f)), fecha = 1 - .94f * lento((u - .30f) / .62f);
        if (g > 0) {
            SasukePecas.vivos(t, 13, 641, 2, (i, s, id) -> {
                double a = i / 13.0 * 6.283 + (SasukePecas.ha(s) - .5) * .5, rr = R * fecha * (.92 + .16 * SasukePecas.ha(s + 1)), x = Math.cos(a), z = Math.sin(a);
                Vector3f p = SasukePecas.v3(c.x + x * rr, 0, c.z + z * rr);
                p.y = baixo ? piso.em(p.x, p.z) : c.y;
                rel.risca(p, SasukePecas.v3(c.x + x * rr * .10, c.y + 8.6 + 1.6 * SasukePecas.ha(s + 2), c.z + z * rr * .10),
                        new Fio(s, .055 + .03 * SasukePecas.ha(s + 3)).jeito(.09, 3, SasukePecas.apaga(id) * g).arco(x * rr * .36, 1.2, z * rr * .36).fim(.7).cresce(id * 3 + .25, 5));
            });
        }
        float es = u - ESTALA;
        for (int i = 0; i < 12 && es > 0 && es < .28f; i++) {
            double s = 700 + i * 9.1 + Math.floor(b / 2) * 3;
            Vector3f o = new Vector3f(c).add(0, 8.9f, 0);
            rel.risca(o, SasukePecas.sorteado(s).mul(2 + 3 * SasukePecas.ha(s + 5)).add(o), new Fio(s, .05).jeito(.2, 3, 1 - es / .28f));
        }
    }

    @Override
    void malhas() {
        solidas = true;
        olhar.desenha(this, su((t - INI - .1f) / .1f) * (1 - su((t - INI - 2.3f) / .12f)) * corta, 6 * eo((t - INI - .1f) / .6f, 3), t > INI + .1f ? Math.max(0, 1 - (t - INI - .1f) * 3) : 0);
        if (t > chama) {
            float u = est < 0 ? -1 : t - est;
            nuvem.desenha(this, t, ceu, cl((t - chama) / 1.9f, 0, 1), cortado() ? cl(th / 1.2f, 0, 1) : cl((u - .4f) / 1.9f, 0, 1), l1, l2);
        }
        soltos(fumo.l, fag.l);
    }

    @Override
    void frente() {
        dragao.desenha(this);
        rel.desenha(this);
        miolo.desenha(this, t, m, .15f * mao * (olhos() ? .6f : 1), .8f);
        float u = est < 0 ? -1 : t - est, k = u > 0 ? Math.min(1, u / .03f) * (1 - su((u - .15f) / .6f)) : t > desce ? .16f * su((t - desce) / .3f) * corta : 0;
        coluna.desenha(this, t, new Vector3f(cai.x, u > 0 ? c.y : cai.y, cai.z), ceu.y - 1, u > 0 ? 3 - 1.4f * su(u / .7f) : 1.6f, k * (.8f + .3f * SasukePecas.pisca(t)));
        float e = u - ESTALA;
        if (e > 0 && e < .3f) {
            clarao.desenha(this, new Vector3f(c).add(0, 8.9f, 0), 5, .8f * (1 - e / .3f));
        } else if (u > 0) {
            clarao.desenha(this, new Vector3f(c).add(0, 1.2f, 0), 11, .9f * exp(-u * 5));
        }
    }

    @Override
    void livra() {
        super.livra();
        olhar.livra();
        rel.livra();
        miolo.livra();
        coluna.livra();
        clarao.livra();
        nuvem.livra();
    }
}
