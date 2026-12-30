// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.FOGO;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.PRATA;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.v3;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.FzFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Aura;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Estouros;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Orbes;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Poder Total (Shift+V): he swells inside a tall flare, the little red ball sinks into the planet, and Namek starts to die: the
// red sky, the lava in the cracks and the spouts stay for as long as the server says so. The other big moves take the sky over
// this one and give it back; the small ones happen under it.
final class AtoTotal extends AtoFreeza {
    private static final float PULSO = INI + 46 * TK, BAIXA = INI + 52 * TK, SOLTA = INI + 63 * TK, ENTRA = INI + 70 * TK;

    private record Jato(Vector3f p, float t) {
    }

    private final UltGl.Sorte r = new UltGl.Sorte(19);
    private final Aura aura = new Aura(KI, .5f), prata = new Aura(PRATA, .35f);
    private final Orbes bolinha = new Orbes(5, FOGO, 2.1f, true, .1f, .92f, 20);
    private final Estouros pulso = new Estouros(KI, 56), saiu = new Estouros(FOGO, 48);
    private final Brasas brasas = new Brasas(KI, 1), lava = new Brasas(FOGO, -3.2f);
    private final Fios fios = new Fios(KI, false, 16, 0);
    private final Lote marcas, jorros;
    private final List<Jato> jatos = new ArrayList<>();
    private Vector3f furo;
    private float bate = -1, entra = -1, sai = -1, giro, solta, acaba = -1;

    AtoTotal(int dono, Vec3 pos, Vec3 dir, int bola, double agora) {
        super("anel", FzNet.TOTAL, dono, pos, dir, agora, INI);
        fluxo(bola, -1);
        luzes(1, .34f, .74f);
        ceu(.060f, .008f, .020f, .52f, .06f, .035f, .98f, .26f, .10f);
        v.set("uAmb", .38f, .20f, .26f).set("uFogE", .46f, .10f, .05f).set("uR", 3.8f);
        furo = la(0, 0, 7);
        marcas = lote(FreezaPecas.marcas());
        jorros = lote(FreezaPecas.colunas());
        lote(pulso.l);
        lote(saiu.l);
        lote(brasas.l);
        lote(lava.l);
        lote(fios.l);
        if (bola >= 0) {
            FreezaPecas.marca(marcas, t, pe, 9, INI, PULSO - INI);
            for (int i = n(110); i > 0; i--) {
                float a = r.f() * 6.283f, d = 1 + 3 * r.f();
                brasas.mais(t, new Vector3f(pe).add(cos(a) * d, .1f, sin(a) * d), v3(0, 3 + 7 * r.f(), 0), INI + .2f + 2 * r.f(), .5f + .6f * r.f(), .02f + .05f * r.f(), .4f);
            }
            pedras(new Lascas(19, pos, n(80), 9, INI + .3f, 1.2f, 1, 4, .15f, .4f));
        }
    }

    // How far Namek has gone red by this one's hand.
    float namek() {
        return entra < 0 ? 0 : su((t - entra) / 1.3f) * (acaba < 0 ? 1 : 1 - su((t - acaba) / 1.6f)) * cc;
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KI_AURA ? id == dono : super.guarda(kind, id);
    }

    @Override
    boolean pequeno() {
        return false;
    }

    @Override
    float vale() {
        // from the start of the end of the world on it is the background of the fight
        return entra < 0 ? 1 : .35f;
    }

    private void joga(Vector3f p, float t, int quantas, float v) {
        for (int i = n(quantas); i > 0; i--) {
            float a = r.f() * 6.283f;
            lava.mais(this.t, new Vector3f(p).add(0, 1 + 3 * r.f(), 0), v3(cos(a) * v * r.f(), 6 + 12 * r.f(), sin(a) * v * r.f()), t + .5f * r.f(), .7f + .9f * r.f(), .06f + .15f * r.f(), .8f);
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        switch (fase) {
            case 1 -> {
                marco(agora, PULSO);
                bate = t;
                pulso.mais(t, new Vector3f(pe).add(0, 1.1f, 0), t, 2.6f, .5f, .3f, 1);
            }
            case 2 -> {
                marco(agora, ENTRA);
                entra = t;
                furo = rel(pos);
            }
            case 3 -> {
                ouve(agora);
                sai = t;
                furo = rel(pos);
                saiu.mais(t, new Vector3f(furo).add(0, .4f, 0), t, 4.4f, .8f, .7f, 1);
                FreezaPecas.coluna(jorros, t, furo, t, 1.5f, 11, 2.1f);
                joga(furo, t, 130, 12);
            }
            case 4 -> {
                ouve(agora);
                FreezaPecas.marca(marcas, t, rel(pos), 1.6f, t, .8f);
            }
            case 5 -> {
                ouve(agora);
                Vector3f p = rel(pos);
                jatos.add(new Jato(p, t));
                FreezaPecas.coluna(jorros, t, p, t, 1.15f, b, 1.35f);
                joga(p, t, 34, 6);
            }
            default -> ouve(agora);
        }
    }

    @Override
    float fim() {
        return acaba >= 0 ? acaba + 2 : entra >= 0 ? t + 9 : falou + 5;
    }

    @Override
    float jogou() {
        return bate < 0 ? -1 : t - bate;
    }

    @Override
    float[] joga(float q) {
        return new float[] {7 * (1 - exp(-q * 2)), 3 * q - 10 * q * q};
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        giro += dt * (1 + 1.6f * su((t - INI) / 2));
        if (entra >= 0 && acaba < 0 && t > entra + 1 && !FzFx.morre(dono)) {
            acaba = t;
        }
        Entity e = entidade();
        if (e != null && t > INI + .7f && acaba < 0 && !cortado()) {
            // sparks crawling on his body
            Vector3f p = pes();
            for (solta += dt * 6; solta > 1; solta--) {
                float a = r.f() * 6.283f, h = .3f + 1.7f * r.f(), l = 1 + .7f * r.f();
                fios.mais(t, new Vector3f(p).add(cos(a) * .55f, h, sin(a) * .45f), new Vector3f(p).add(cos(a + .8f) * l, h + .8f * (r.f() - .3f), sin(a + .8f) * l), 5, t, .12f + .10f * r.f(), .8f, .018f + .02f * r.f());
            }
        }
    }

    private float bulk() {
        return su((t - INI - 10 * TK) / (32 * TK));
    }

    @Override
    void quadro(double agora) {
        float qp = bate < 0 ? -1 : t - bate, qe = entra < 0 ? -1 : t - entra, qs = sai < 0 ? -1 : t - sai, k = bulk(), fa = su((t - INI) / .6f), pul = 1 + .06f * sin(t * 23) + .05f * sin(t * 37), nam = namek();
        volLiga = false;
        bolinha.comeca();
        DbFx.Ponto b = entra < 0 && t > BAIXA ? ponto(SubNet.DEATH_BALL, 0) : null;
        if (b != null && !b.fim()) {
            float u = cl((t - SOLTA) / (ENTRA - SOLTA), 0, 1);
            Vector3f c = rel(b.pos());
            bolinha.mais(c, .22f * su((t - BAIXA) / .3f) * corta, new Vector3f(furo).sub(mao(.3f)).normalize(), u > 0 ? 1.4f * su(u / .3f) : 0, .2f, t * 4, 0, 0);
        }
        if (qs > 0) {
            anel(new Vector3f(furo).add(0, .1f, 0), qs, 1.6f, 6, 2.4f, 24);
        } else {
            anel(new Vector3f(pe).add(0, .1f, 0), qp, 1.6f, 9, 2.2f, 24);
        }
        Vector3f p = pes(), imp = qe > 0 ? furo : pe;
        if (qe < 0) {
            luzes(1, .34f, .74f);
            luz(new Vector3f(p).add(0, 1.6f, 0), .8f, mx(4, 8, k), (1 + .5f * k) * fa * pul + bate(qp, 1.6f, 5));
            v.set("uLuz2", 0);
        } else {
            fogo();
            float l = bate(qs, 2.2f, 1.6f);
            Vector3f onde = furo;
            for (Jato j : jatos) {
                float q = t - j.t, f = q > 0 && q < 1.2f ? 1.7f * (1 - su((q - .5f) / .7f)) : 0;
                if (f > l) {
                    l = f;
                    onde = j.p;
                }
            }
            jatos.removeIf(j -> t - j.t > 1.3f);
            luz(new Vector3f(onde).add(0, 2.4f, 0), 1, 10, l * pul);
            // the light of whatever small move he is making under this sky, or his own flare's
            AtoFreeza outro = UltCena.outro(this);
            float[] o = outro == null ? null : outro.v.all("uBola");
            if (o != null && outro.v.get("uLuz") > .3f) {
                luz2(new Vector3f(o[0], o[1], o[2]).add(outro.ancora.subtract(ancora).toVector3f()), outro.v.get("uAlc"), outro.v.get("uLuz"));
            } else {
                luz2(new Vector3f(p).add(0, 1.8f, 0), 5, acaba < 0 ? 1 : nam);
            }
        }
        v.set("uDark", Math.max(.50f * su((t - INI) / 1.4f) * (acaba < 0 ? cc : nam), .94f * nam)).set("uFogoC", .30f * su((qe - .3f) / 1.6f) * nam);
        v.set("uImp", imp.x, imp.y, imp.z).set("uRacha", qe > 0 ? 5 + 34 * eo(qe / 2.2f, 1.6f) : 0).set("uRachaF", qe > 0 ? su(qe / .3f) * nam : 0)
                .set("uBrasa", qs > 0 ? .75f * nam : qp > 0 && qe < 0 ? .7f * exp(-qp * 1.4f) : 0).set("uOnda", qp > 0 && qe < 0 ? qp * 30 : -1).set("uOndaF", qp > 0 && qe < 0 ? .9f * exp(-qp * 2.6f) : 0)
                .set("uVento", qp > 0 ? (.5f + 2 * exp(-qp * 2)) * (qe < 0 ? 1 : nam) : .8f * fa * cc);
    }

    @Override
    void malhas() {
        solidas = true;
        feito(pulso.l);
        feito(saiu.l);
        feito(jorros);
        feito(brasas.l);
        feito(lava.l);
        feito(fios.l);
        if (!cortado()) {
            marcas.desenha(this, t);
        }
    }

    @Override
    void frente() {
        Entity e = entidade();
        if (e != null && !e.isInvisible()) {
            float k = bulk(), qp = bate < 0 ? -1 : t - bate, f = su((t - INI) / .6f) * (acaba < 0 ? 1 : 1 - su((t - acaba) / .8f)) * corta;
            Vector3f p = pes();
            aura.desenha(this, p, mx(1, 1.5f, k), mx(2.9f, 4.6f, k) * (1 + (qp > 0 ? .5f * exp(-qp * 4) : 0)), .95f * f, giro * 1.5f);
            prata.desenha(this, p, mx(.7f, 1.05f, k), mx(2.5f, 3.4f, k), .75f * f, giro * 1.9f + 7);
        }
        bolinha.desenha(this);
    }

    @Override
    Vec3 centro() {
        Vector3f p = entra < 0 ? pe : pes();
        return ancora.add(p.x, p.y, p.z);
    }

    @Override
    boolean ceuFica() {
        return true;
    }

    @Override
    float[] cor() {
        return new float[] {1.15f, .30f, .12f};
    }

    @Override
    void livra() {
        super.livra();
        aura.livra();
        prata.livra();
        bolinha.livra();
    }
}
