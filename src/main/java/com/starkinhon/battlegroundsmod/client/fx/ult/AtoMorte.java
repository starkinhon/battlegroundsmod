// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.KI;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.MORTE;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.solto;
import static com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.v3;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Orbes;
import com.starkinhon.battlegroundsmod.power.powers.freezaboss.FzNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.world.phys.Vec3;

// Death Ball (Shift+X): almost black, a pink bolt walking on its skin; it sinks, swells, and the dome comes out of it.
final class AtoMorte extends AtoFreeza {
    private static final float T1 = INI + 16 * TK, SOLTA = T1 + 48 * TK, RB = 9, R0 = 40;
    private static final float[] CUPULA = {1.12f, .74f, 1.1f, .14f}, COLUNA = {1.88f, .60f, .24f, .75f};

    private final UltGl.Sorte r = new UltGl.Sorte(23);
    private final Orbes bola = new Orbes(3, MORTE, 1.62f, false, 0, 0, 56);
    private final Fios puxa = new Fios(KI, true, 22, 0), raios = new Fios(KI, false, 16, 40);
    private final Brasas brasas = new Brasas(KI, 1.4f);
    private final Lote marcas;
    private Vector3f c, alvo;
    private float raio, giro, puxou, saltou, toca = -1, bum = -1, some = -1;

    AtoMorte(int dono, Vec3 pos, Vec3 dir, int bola, double agora) {
        super("fz_fogo", FzNet.BOLA, dono, pos, dir, agora, INI);
        fluxo(bola, -1);
        luzes(1, .20f, .60f);
        massa(.92f, .74f, .98f, KI, CUPULA, COLUNA);
        v.set("uAmb", .30f, .15f, .30f).set("uFogE", .34f, .06f, .22f).set("uRosa", 1);
        c = new Vector3f(pe).add(0, 23, 0);
        alvo = la(0, 0, 20);
        marcas = lote(FreezaPecas.marcas());
        lote(puxa.l);
        lote(raios.l);
        lote(brasas.l);
        if (bola >= 0) {
            pedras(new Lascas(23, pos.add(rx * 14, 0, rz * 14), n(90), 32, T1, 1.8f, 3, 15, .2f, .7f));
        }
    }

    @Override
    boolean pequeno() {
        return false;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float cc, double agora) {
        switch (fase) {
            case 1 -> {
                marco(agora, SOLTA);
                alvo = rel(pos);
                FreezaPecas.marca(marcas, t, alvo, 30, t, 2.6f);
            }
            case 2 -> {
                ouve(agora);
                alvo = rel(pos);
                toca = t;
                for (int i = n(120); i > 0; i--) {
                    float a = r.f() * 6.283f, ca = cos(a), sa = sin(a);
                    brasas.mais(t, new Vector3f(alvo).add(ca * 9 * r.f(), .5f, sa * 9 * r.f()), v3(ca * 12 * r.f(), 6 + 9 * r.f(), sa * 12 * r.f()), t + .7f * r.f(), .5f + .6f * r.f(), .07f + .16f * r.f(), 1);
                }
            }
            case 3 -> {
                ouve(agora);
                alvo = rel(pos);
                toca = toca < 0 ? t - .9f : toca;
                bum = t;
                for (int i = n(380); i > 0; i--) {
                    Vector3f d = solto(r);
                    d.y = Math.abs(d.y);
                    brasas.mais(t, new Vector3f(alvo).add(new Vector3f(d).mul(18 * r.f())), d.mul(26 + 62 * r.f()).add(0, 16 * r.f(), 0), t + .05f + .3f * r.f(), 1.2f + 2.6f * r.f(), .14f + .5f * r.f() * r.f(), 4);
                }
            }
            default -> ouve(agora);
        }
    }

    @Override
    float fim() {
        return bum >= 0 ? bum + 6.6f : falou + 6;
    }

    @Override
    float jogou() {
        return bum < 0 ? -1 : t - bum;
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        float s = toca < 0 ? -1 : t - toca;
        giro += dt * (1.1f + 1.6f * su(s / .8f));
        DbFx.Ponto p = bum < 0 ? ponto(SubNet.DEATH_BALL, 0) : null;
        if (p != null && !p.fim()) {
            falou = t;
            c = rel(p.pos());
            // it swells right before it bursts
            raio = p.raio() * (s < 0 ? 1 : 1 - .16f * su(s / .7f) + .55f * (float) Math.pow(cl((s - .6f) / .3f, 0, 1), 3)) * su((t - T1 + .15f) / .15f);
        } else if (bum < 0 && t > T1 + .3f && some < 0) {
            // it was put out, or a clash took it
            some = t;
        }
        if (cortado() || bum >= 0 || some >= 0 || t < T1 || raio < .05f) {
            return;
        }
        // the ki of the whole planet goes up to it, while it grows
        for (puxou += t < T1 + 2.3f ? dt * n(52) : 0; puxou > 1; puxou--) {
            Vector3f d = solto(r);
            d.y = d.y * .7f - .15f;
            puxa.mais(t, new Vector3f(d).mul(raio * 1.9f + 4 + 10 * r.f()).add(c), d.mul(raio * .97f), 1.6f + 2 * r.f(), t, .3f + .3f * r.f(), .5f, .05f + .13f * r.f());
        }
        // short discharges jumping off its skin
        for (saltou += t > T1 + .8f ? dt * n(28) : 0; saltou > 1; saltou--) {
            Vector3f d = solto(r), e = solto(r).cross(d).normalize();
            raios.mais(t, new Vector3f(d).mul(raio * .99f), new Vector3f(d).add(e.mul(.35f + .4f * r.f())).normalize().mul(raio * (1.02f + .22f * r.f())), 5, t, .12f + .10f * r.f(), .8f,
                    .05f + .10f * r.f() * raio / 9);
        }
    }

    @Override
    void quadro(double agora) {
        float q = bum < 0 ? -1 : t - bum, s = toca < 0 ? -1 : t - toca, fica = some < 0 ? 1 : 1 - su((t - some) / .35f);
        volLiga = false;
        bola.comeca();
        if (t > T1 - .15f && q < .06f && raio > .02f) {
            bola.mais(c, raio * fica * corta, null, 0, .37f, giro, .55f * (float) Math.pow(cl((s - .5f) / .4f, 0, 1), 2), 1);
        }
        puxa.alvo(c);
        raios.lugar(c);
        if (q >= 0 && q < 6.5f) {
            explosao(new Vector3f(alvo).add(0, -1, 0), R0, q + .02f, su((q - 3) / 3.4f) * .98f, .06f, 1.25f, alvo.y - 16);
        }
        float pul = 1 + .05f * sin(t * 23) + .04f * sin(t * 37), vivo = su((t - T1) / 1.4f) * (q < 0 ? fica : 1 - su((q - 3.6f) / 2.6f));
        if (q < 0) {
            luz(c, raio, 5 + raio * 3.4f, t < T1 ? 0 : (1.2f + .9f * su(s / .5f)) * pul * fica);
        } else {
            luz(new Vector3f(alvo).add(0, 20, 0), 14, 54, 3.3f * exp(-Math.max(0, q - .8f) * .7f) * pul * (1 - su((q - 4) / 2)));
        }
        float cr = su((t - T1) / 2.4f) * fica;
        escuro(.96f * vivo);
        v.set("uFogoC", q > 0 ? .55f * exp(-Math.max(0, q - .8f) * .9f) : 0).set("uAro", q > 0 ? alvo.x : c.x, q > 0 ? alvo.z : c.z, q > 0 ? 48 + 170 * eo(q / 3, 2) : 60 - 34 * cr, q > 0 ? exp(-q * .7f) : .9f * cr * cc);
        v.set("uVento", q > 0 ? 2.8f * exp(-q * .9f) : t > T1 ? -.7f * vivo * cc : 0).set("uOnda", q > 0 ? q * 64 : s > 0 ? s * 26 : -1)
                .set("uOndaF", q > 0 ? 1.3f * exp(-q * 1.3f) : s > 0 ? .8f * exp(-s * 2) : 0).set("uImp", alvo.x, alvo.y, alvo.z).set("uR", q > 0 ? 36 : 12)
                .set("uBrasa", q > 0 ? exp(-Math.max(0, q - 2.4f) * .4f) * (1 - su((q - 5) / 1.5f)) : s > 0 ? .8f : 0).set("uRacha", s > 0 ? Math.min(95, 14 + 40 * s + (q > 0 ? 60 * q : 0)) : 0)
                .set("uRachaF", s > 0 ? su(s / .3f) * (1 - su((q - 3) / 3)) : 0);
    }

    @Override
    void malhas() {
        solidas = true;
        feito(puxa.l);
        feito(raios.l);
        feito(brasas.l);
        if (!cortado() && bum < 0) {
            marcas.desenha(this, t);
        }
    }

    @Override
    void frente() {
        bola.desenha(this);
    }

    @Override
    Vec3 centro() {
        return bum >= 0 ? ancora.add(alvo.x, alvo.y, alvo.z) : ancora.add(c.x, c.y - 10, c.z);
    }

    @Override
    void livra() {
        super.livra();
        bola.livra();
    }
}
