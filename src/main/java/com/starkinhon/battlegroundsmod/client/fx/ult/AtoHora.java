// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Fita;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Pano;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Racha;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Rachas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Regua;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Saia;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Tecido;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Overtime (page: hora.js). His tie is cloth: out of the collar, round the fist, its end loose in the wind. The light of the end of
// the afternoon only touches the ground and the people. Each target gets a ruler of its own and it breaks in ten as he goes by; at
// the end the big one falls on the street and his fist breaks it on the seven, the rim of the crater leaning out.
final class AtoHora extends AtoNanami {
    private static final float R = 6.5f, CAI = 8 / 20f, VOLTAS = 3.4f;
    private static final float[] OUROS = {.35f, .55f, .75f};

    private static final class Marca {
        final Alvo alvo;
        final Regua regua;
        final float nasce;
        float bate = -1;

        Marca(Alvo alvo, Regua regua, float nasce) {
            this.alvo = alvo;
            this.regua = regua;
            this.nasce = nasce;
        }
    }

    private final List<Marca> marcas = new ArrayList<>();
    private final List<Corte> cortes = new ArrayList<>();
    private final Fita gravata = fita(new Fita(Tecido.GRAVATA, 150)), rabo = fita(new Fita(Tecido.GRAVATA, 40));
    private final Pano solto = new Pano(20, 8);
    private final Cacos grandes = new Cacos(1.1f);
    private final TojiBlocos.Pele placas = blocos(new TojiBlocos.Pele(this)), beira = blocos(new TojiBlocos.Pele(this));
    private final TojiBlocos.Voam pedras = blocos(new TojiBlocos.Voam(this));
    private final float dura;
    private Matrix4f direito, esquerdo, corpo;
    private float salta = -1, cai = -1, acabou = -1, claro = 1;
    private boolean inteiro;
    private int seguidos;
    private Regua rua;
    private Rachas rac, embaixo;
    private Saia po;

    AtoHora(int dono, Vec3 pos, Vec3 dir, int ticks, double agora) {
        super(NanamiNet.HORA, dono, pos, dir, 70, agora);
        dura = ticks / 20f;
        lote(grandes.l);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.DASH_TRAIL && id == dono;
    }

    private static float tt(float tick) {
        return INI + tick / 20;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        switch (fase) {
            case NanamiNet.MARCOU -> marcas.add(new Marca(new Alvo((int) c, NanamiPecas.ANG), regua(new Regua(20 + marcas.size() * 5.3f, NanamiPecas.ANG)), t));
            case NanamiNet.AVANCA -> {
                int i = seguidos++, k = Math.min(2, i);
                cortes.add(corte(new Corte(i % 2 == 0 ? NanamiPecas.VAI : NanamiPecas.VEM, 1.2f, .42f, .22f, OUROS[k], 1, 6 + i * 3.7f, i % 2 == 0 ? .03f : .10f)).em(t + .15f));
            }
            case NanamiNet.ACERTOU -> acerta(pos, dir, (int) c);
            case NanamiNet.SALTOU -> prepara(pos);
            case NanamiNet.CAIU -> caiu(pos, b > .5f);
            case NanamiNet.SAIU -> acabou = cai < 0 ? t : acabou;
            default -> {
            }
        }
    }

    private void acerta(Vec3 pos, Vec3 dir, int quem) {
        for (Marca m : marcas) {
            if (m.alvo.id == quem && m.bate < 0) {
                m.bate = t;
                m.alvo.onde(pos, dir);
                int i = Math.min(2, Math.max(0, seguidos - 1));
                Vector3f rumo = cortes.isEmpty() ? new Vector3f(m.alvo.eixo).negate() : giraCorpo(cortes.get(cortes.size() - 1).rumo(), t).normalize();
                bate(m.alvo, rumo, 2.6f + .25f * i, .10f, .38f, 1.7f + .2f * i, .28f, 10, 3);
                clarao(NanamiPecas.mais(m.alvo.sete, m.alvo.d, -.3f), .7f, 7, 3.4f);
                sacode(m.alvo.p, .6f, 5);
            }
        }
    }

    // He leaps: the big ruler falls on the street where he will, and what will give way is taken as it stands.
    private void prepara(Vec3 pos) {
        if (salta >= 0) {
            return;
        }
        salta = t;
        pe.set(rel(pos));
        rua = regua(new Regua(this, -2.4f, 0, true, 0, 12, .15f, .85f, (float) Math.PI, .16f, 41));
        rac = racha(new Rachas(List.of(new Racha(0, 0, Mth.HALF_PI, 9.6f, .20f, 9, false), new Racha(0, 0, -Mth.HALF_PI, 9.6f, .24f, 9, true), new Racha(0, 0, .5f, 7.8f, .12f, 5, false),
                new Racha(0, 0, Mth.PI - .35f, 8.1f, .12f, 5, false)), 75, .55f, true, 81, .22f, (x, z) -> piso(x, z, .035f)));
        AtoRoda.pele(this, placas, r, R, d -> .05f + .20f * d, 1.2f, d -> .01f + .10f * (float) Math.pow(d / R, 1.4));
        AtoRoda.voa(this, pedras, r, 150, R, 16);
        int ox = Mth.floor(ancora.x), oz = Mth.floor(ancora.z);
        for (int x = Mth.floor(pe.x) - 10; x <= pe.x + 10; x++) {
            for (int z = Mth.floor(pe.z) - 10; z <= pe.z + 10; z++) {
                float dx = x + .5f - pe.x, dz = z + .5f - pe.z, d = (float) Math.hypot(dx, dz), k = (d - R - .1f) / 2.5f;
                if (k < 0 || k > 1 || r.f() > .85f * (1 - .6f * k)) {
                    continue;
                }
                beira.mais(ox + x, oz + z, pe.y, 1.7f, .09f + (d - R) * .016f, (float) Math.atan2(dz, dx), .9f * (1 - .75f * k) * (.45f + .8f * r.f()), (.85f - .6f * k) * (.6f + .7f * r.f()), (r.f() - .5f) * .7f, r.f());
            }
        }
        beira.fecha();
        po = saia(new Saia(List.<float[][]>of(AtoRoda.roda(this, R + .6f, .12f, 90)), 1.1f, 1.5f, 3));
    }

    private void caiu(Vec3 pos, boolean nada) {
        if (cai >= 0) {
            return;
        }
        prepara(pos);
        cai = t;
        inteiro = nada;
        Vector3f d = GokuPecas.vira(-1, .10, .05, rx, rz).normalize();
        fendas.abre(t, new Vector3f(pe).add(0, .5f, 0), d, 11, .26f, .55f);
        riscos.joga(r, t, new Vector3f(pe).add(0, .22f, 0), CIMA, 4.8f, .38f, 30, .10f);
        grandes.quebra(r, t, la(-2.4f, .2f, 0), GokuPecas.vira(1, 0, 0, rx, rz), 12, CIMA, 6);
        clarao(new Vector3f(pe).add(0, 1.2f, 0), 1.25f, 3, 6);
        borra(pe, .32f, 5);
        sacode(pe, 1.3f, 11);
    }

    @Override
    float fim() {
        return cai > 0 ? cai + 3.2f : acabou > 0 ? acabou + .6f : INI + dura + 1;
    }

    @Override
    void quadro(double agora) {
        float q = cai < 0 ? -1 : t - cai, some = cai > 0 ? 1 - su((q - 1.6f) / 1.2f) : acabou > 0 ? 1 - su((t - acabou) / .5f) : 1;
        direito = parte(0);
        esquerdo = parte(1);
        corpo = parte(4);
        if (!clareia()) {
            // between blows, what is lit is the fist he wraps and then the marks
            float f = 0;
            Vector3f p = pe;
            for (Marca m : marcas) {
                if (m.bate < 0 && t < m.nasce + 1) {
                    f = .22f * su((t - m.nasce) / .1f) * (1 - su((t - m.nasce - .6f) / .4f));
                    p = m.alvo.sete;
                }
            }
            if (marcas.isEmpty() && direito != null) {
                f = .22f * su((t - tt(6)) / .6f) * some;
                p = direito.transformPosition(new Vector3f(0, -9 * PX, 4 * PX));
            }
            luz(p, .3f, 3.4f, f);
        }
        // a low sun that only touches the ground and the people
        luz2(la(-13, 9, -8), 13, .85f * su((t - tt(6)) / .7f) * some);
        v.set("uCorL2", 1, .60f, .24f).set("uVento", q > 0 ? 1.6f * exp(-q * 2) : 0);
        dobra(new Vector3f(pe).add(0, .3f, 0), 10, .4f, q, .3f);
        for (Marca m : marcas) {
            if (m.bate < 0) {
                m.alvo.onde();
            }
        }
        if (direito != null) {
            Vector3f punho = direito.transformPosition(new Vector3f(1.2f * PX, -9.2f * PX, -2.6f * PX));
            claro = luzDo(punho);
            if (t > tt(17)) {
                solto.anda(t, punho, .12f + .63f * su((t - tt(17)) / .15f), chao(punho.x, punho.z, punho.y - 1.2f, 4) + .03f);
            }
        }
        if (q > .22f && embaixo == null && !inteiro && cedeu(2.5f)) {
            embaixo = racha(new Rachas(List.of(new Racha(0, 0, Mth.HALF_PI, 5.6f, .16f, 5, false), new Racha(0, 0, -Mth.HALF_PI, 5.6f, .24f, 6, true)), 60, .45f, true, 81, .22f, this::fundo, true));
        }
    }

    @Override
    boolean terra() {
        float q = cai < 0 ? -1 : t - cai;
        if (q <= 0 || inteiro) {
            return false;
        }
        pedras.desenha(q);
        placas.desenha("nn_placa", q, 3.2f);
        beira.desenha("nn_beira", q, 3.2f);
        return true;
    }

    // ---------- the tie ----------

    private static Vector3f dir(Matrix4f m, double x, double y, double z, Vector3f p) {
        return m.transformDirection(p.set((float) x, (float) y, (float) z)).normalize();
    }

    private void gravata(float larg) {
        float en = su((t - tt(6)) / .6f), tira = su((t - tt(2)) / .15f);
        Vector3f me = esquerdo.transformPosition(new Vector3f(0, -10.6f * PX, PX));
        if (t < tt(5.5f)) {
            // out of the collar
            Vector3f gola = corpo.transformPosition(new Vector3f(0, -PX, 2.6f * PX)), frente = dir(corpo, 0, 0, 1, new Vector3f());
            gravata.desenha(this, (u, p, l, n) -> {
                p.set(gola).lerp(me, u * tira).add(0, -.16f * sin(Math.PI * u) * (1.1f - tira), 0).add(frente.x * .05f * sin(Math.PI * u), 0, frente.z * .05f * sin(Math.PI * u));
                dir(corpo, 1, .15, 0, l);
                n.set(frente);
            }, larg * .92f * su((t - tt(1.5f)) / .05f), 2.1f, claro);
            return;
        }
        float cap = Math.max(en, .02f), preso = en < .999f ? .62f : 1;
        Vector3f pe = new Vector3f(), nb = dir(direito, 0, 1, 0, new Vector3f()), lixo = new Vector3f();
        volta(cap, pe, lixo);
        Vector3f vai = new Vector3f(me).sub(pe).normalize(), cima = new Vector3f(0, .4f, 1).normalize();
        gravata.desenha(this, (u, p, l, n) -> {
            if (u <= preso) {
                volta(u / preso * cap, p, n);
                l.set(nb);
                return;
            }
            float k = (u - preso) / (1 - preso);
            p.set(pe).lerp(me, k).add(0, -.22f * sin(Math.PI * k) * (1 - en * .7f), 0);
            l.set(vai).cross(sin(k * 2 + t * 6) * .4f, .3f, 1).normalize();
            n.set(cima);
        }, larg, 2.1f, claro);
    }

    // A point of the turns round the fist and the way it faces.
    private void volta(float k, Vector3f p, Vector3f n) {
        double an = k * VOLTAS * 2 * Math.PI + .6, c = Math.cos(an), s = Math.sin(an), raio = 2.45 / Math.pow(Math.pow(Math.abs(c), 6) + Math.pow(Math.abs(s), 6), 1 / 6.) + .10 * k;
        direito.transformPosition(p.set((float) (c * raio) * PX, mx(-9.9f, -5.2f, k) * PX, (float) (s * raio) * PX));
        dir(direito, c, 0, s, n);
    }

    @Override
    void malhas() {
        float q = cai < 0 ? -1 : t - cai, some = cl((fim() - .2f - t) / .8f, 0, 1);
        rente(() -> {
            if (q > 0) {
                rac.desenha(this, q, some);
            }
            if (embaixo != null) {
                embaixo.desenha(this, q - .2f, some);
            }
            if (rua != null && cai < 0) {
                float[] m = NanamiPecas.mede(t, salta + .02f, salta + CAI - .10f);
                rua.desenha(this, m[0], m[1], m[2], 1 - corta);
            }
        });
        float larg = .12f * su((fim() - .5f - t) / .3f) * corta;
        if (direito != null && esquerdo != null && corpo != null && larg > .004f) {
            solidas = true;
            if (t > tt(1.5f)) {
                gravata(larg);
            }
            if (t > tt(17) && solto.ha()) {
                rabo.desenha(this, (u, p, l, n) -> solto.em(t, .6f, u, p, l, n), larg * .92f, .75f, claro);
            }
        }
    }

    @Override
    void frente() {
        for (Marca m : marcas) {
            if (m.bate < 0) {
                m.alvo.regua(m.regua, su((t - m.nasce + .1f) / .16f), -1, su((t - m.nasce - .06f) / .08f), cai > 0 ? su((t - cai) / .2f) : acabou > 0 ? su((t - acabou) / .25f) : 1 - corta);
            }
        }
        if (!cortado()) {
            cortes.forEach(c -> c.desenha(this, t));
        }
        golpes();
        soltos(grandes.l);
        if (cai >= 0 && !inteiro) {
            po.desenha(this, t - cai);
        }
    }
}
