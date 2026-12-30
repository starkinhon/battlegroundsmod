// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galho;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Golem de Madeira (Shift+C): a giant tears itself out of a crater full of roots, roars, punches, sweeps the ground and slams what it
// caught, under an olive sky. The giant is HsGolem's, drawn before the scene so that its light falls on it. The page's zero is its
// feet (the page has them 9.5 ahead of him).
final class AtoGolem extends AtoHashirama {
    private static final float NASCE = INICIO + .4f, S = 1.4f;
    private final Sorte r = new Sorte(55);
    private final Vector3f quem;
    private float nasceu = -1, volta = -1, soco = -1, bateu = -9, garra = -1, cravou = -9;
    private Vector3f alvo = v3(0, 0, 20), ga, gb;

    AtoGolem(int dono, Vec3 base, Vec3 dir, double agora) {
        super(HsNet.S_GOLEM, dono, base, dir, agora, INICIO);
        net.minecraft.world.entity.Entity e = entidade();
        quem = e == null ? v3(0, 0, -9.5f) : pal.local(e.position());
        bloom = .2f;
        v.set("uAmb", .70f, .72f, .56f).set("uFogE", .40f, .42f, .26f).set("uDes", .12f).set("uRim", .2f).set("uEsc", .3f);
        ceu(new float[] {.62f, .60f, .36f}, new float[] {.20f, .25f, .16f}, new float[] {.13f, .17f, .11f}, new float[] {.52f, .54f, .33f}, .8f);
        v.set("uMc", pe.x + rx * 20, pe.z + rz * 20);
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        switch ((int) a % 10) {
            case 1 -> {
                marco(agora, NASCE);
                nasceu = t;
                nasce();
            }
            case 2 -> {
                soco = agora(agora);
                bateu = soco + 1;
                alvo = pal.local(pos);
                Lascas l = temporaria(new Lascas(this, pal, 41 + t, HashiramaPecas.TERRA, 22));
                jato(l, alvo, 260, 7, bateu, 1.05f, 1.3f);
                quebra(alvo, bateu);
                rastro(v3(-14, 27, -10), v3(-9, 24, 8), alvo, soco + .8f, .2f, 14);
            }
            case 3 -> {
                garra = agora(agora);
                ga = pal.local(pos);
                gb = pal.local(dir);
                Lascas l = temporaria(new Lascas(this, pal, 43 + t, HashiramaPecas.TERRA, 22));
                Vector3f d = new Vector3f(gb).sub(ga).normalize();
                for (int i = 0; i < 26; i++) {
                    float k = i / 26f;
                    Vector3f p = new Vector3f(ga).lerp(gb, su(k));
                    for (int j = 0; j < n(7); j++) {
                        float f = 10 + 8 * r.f(), g = (r.f() - .4f) * 13;
                        l.mais(p.x + r.f() - .5f, p.y + .2f, p.z + 2 * r.f() - 1, d.x * f - d.z * g, 5 + 10 * r.f(), d.z * f + d.x * g, t + k + .02f * r.f(), 2.4f, .15f + .5f * r.f() * r.f(), p.y);
                    }
                }
                rastro(mais(ga, v3(0, 1, 0), 1), mais(new Vector3f(ga).lerp(gb, .5f), v3(0, 1, 0), 1.4f), mais(gb, v3(0, 1, 0), 1), t + .1f, .55f, 14);
            }
            case 4, 7 -> {
                // caught, or thrown back by a block: the hand stops there
                agora(agora);
                garra = -1;
            }
            case 5 -> {
                cravou = agora(agora);
                Vector3f p = pal.local(pos);
                Lascas l = temporaria(new Lascas(this, pal, 45 + t, HashiramaPecas.TERRA, 22));
                jato(l, p, 190, 5, t, .9f, 1.1f);
                quebra(p, t);
                rastro(v3(0, 16 * S, 9 * S), v3(0, 11 * S, 14 * S), p, t - .1f, .16f, 10);
                alvo = p;
            }
            case 6 -> volta = volta < 0 ? agora(agora) : volta;
            default -> {
            }
        }
    }

    private void jato(Lascas l, Vector3f c, int n, float R0, float t0, float f, float g) {
        for (int i = 0; i < n(n); i++) {
            float a = r.f() * 6.28f, q = R0 * (.3f + .7f * r.f());
            l.mais(c.x + cos(a) * q, c.y + .2f, c.z + sin(a) * q, cos(a) * (4 + 20 * r.f()) * f, (9 + 22 * r.f()) * f, sin(a) * (4 + 20 * r.f()) * f, t0 + .04f * r.f(), 3 + r.f(), .2f + g * r.f() * r.f(), c.y);
        }
    }

    private void quebra(Vector3f c, float t0) {
        Lascas l = temporaria(new Lascas(this, pal, 42 + t0, HashiramaPecas.LENHA, 18));
        for (int i = 0; i < n(70); i++) {
            float a = r.f() * 6.28f;
            l.mais(c.x + cos(a) * 2, c.y + 1, c.z + sin(a) * 2, cos(a) * (6 + 14 * r.f()), 6 + 14 * r.f(), sin(a) * (6 + 14 * r.f()), t0, 3, .15f + .5f * r.f(), c.y);
        }
    }

    // the air the arm drags along its way
    private void rastro(Vector3f a, Vector3f m, Vector3f b, float t0, float dura, int n) {
        Sopros s = temporaria(new Sopros(this, pal, 6, .75f, 7));
        for (int i = 0; i < n; i++) {
            float u = (i + r.f()) / n * .7f, w = Math.min(1, u + .35f);
            Vector3f o = v3(r.f() - .5f, r.f() - .5f, r.f() - .5f).mul(5);
            s.mais(arco(a, m, b, u).add(o), arco(a, m, b, (u + w) / 2).add(o), arco(a, m, b, w).add(o), t0 + dura * u, .28f + .15f * r.f(), .75f, .35f + .5f * r.f(), 0, 0);
        }
    }

    private static Vector3f arco(Vector3f a, Vector3f m, Vector3f b, float u) {
        return new Vector3f(a).mul((1 - u) * (1 - u)).fma(2 * u * (1 - u), m).fma(u * u, b);
    }

    private void nasce() {
        List<Galho> R = new ArrayList<>();
        for (int i = 0; i < 17; i++) {
            float a = i / 17f * 6.283f + (r.f() - .5f) * .3f, R0 = 6 + 3 * r.f(), LR = 9 + 13 * r.f(), sg = (r.f() - .5f) * 1.3f;
            if (sin(a) < -.62f || sin(a) > .86f) {
                continue;
            }
            Vector3f[] p = new Vector3f[7];
            for (int k = 0; k <= 6; k++) {
                float u = k / 6f, d = R0 + LR * u, an = a + sg * u * u;
                p[k] = v3(cos(an) * d, k == 0 ? -8 : k == 6 ? -2.5f : mx(-4.5f, .8f, su(u * 1.5f)) + (1.6f + 3 * r.f()) * sin(u * 3), sin(an) * d);
            }
            float g = 1 + 1.1f * r.f();
            R.add(new Galho(NASCE + .1f + .8f * r.f(), 15 + 8 * r.f(), u -> g * (1 - .72f * u), p).n(14).passo(.8f).gomos(5).torce(.1f).ponta(4));
        }
        madeira(R, 5);
        jato(temporaria(new Lascas(this, pal, 41, HashiramaPecas.TERRA, 22)), v3(0, 0, 0), 240, 11, NASCE, .9f, 1.3f);
        // earth and bark running off it while it rises
        Lascas l = temporaria(new Lascas(this, pal, 42, HashiramaPecas.LENHA, 18));
        for (int i = 0; i < n(230); i++) {
            float te = .25f + 2.2f * r.f(), a = r.f() * 6.28f, h = -27 + 27 * (1 - pow(1 - Math.min(te / 2, 1), 3)) + 20 * r.f();
            l.mais(cos(a) * 9, Math.max(1, h * S), sin(a) * 7, cos(a) * 4 * r.f(), 1 + 2 * r.f(), sin(a) * 4 * r.f(), NASCE + te, 3.2f, .18f + .65f * r.f() * r.f(), 0);
        }
        Folhas f = peca(new Folhas(this, pal, 9));
        for (int i = 0; i < n(170); i++) {
            float a = r.f() * 6.28f, q = 26 * (float) Math.sqrt(r.f());
            f.mais(cos(a) * q, 12 + 22 * r.f(), 10 + sin(a) * q, (r.f() - .5f) * 5, 1, 2 + 4 * r.f(), NASCE + 1.2f + (r.f() < .45f ? .6f + .6f * r.f() : 14 * r.f()), 4 + 2 * r.f(), .14f + .13f * r.f(), 0, false);
        }
    }

    @Override
    void quadro(double agora) {
        float q = nasceu < 0 ? -1 : t - nasceu, b = t - bateu, c = t - cravou, v0 = volta < 0 ? -1 : t - volta;
        some = su((v0 - .3f) / 1.5f);
        List<Nuvem> l = new ArrayList<>();
        l.add(new Nuvem(alvo, cravou > 0 ? c : -1, 3.4f, 2 + 14 * (1 - exp(-c * 2.4f)), 5 + 3 * (1 - exp(-c * 2)), 7 + 7 * (1 - exp(-c * 2)), false, 1, .8f, 26));
        l.add(new Nuvem(alvo, bateu > 0 && bateu > cravou ? b : -1, 3.8f, 3 + 19 * (1 - exp(-b * 2.2f)), 5 + 5 * (1 - exp(-b * 2)), 8 + 10 * (1 - exp(-b * 2)), false, 1.1f, .8f, 17));
        l.add(new Nuvem(0, 0, 0, v0 - .2f, 2, 5 + 8 * su(v0 / 1.5f), 5, 8, false, .8f, .8f, 35));
        if (garra > 0) {
            for (int i = 0; i < 3; i++) {
                float k = i * .3f, x = t - garra - k;
                l.add(new Nuvem(new Vector3f(ga).lerp(gb, su(k)), x, 1.6f, 1.5f + 4 * (1 - exp(-x * 3)), 3, 5, false, .8f, .8f, 50 + k * 30));
            }
        }
        l.add(new Nuvem(0, 0, 0, q, 4.6f, 9 + 15 * (1 - exp(-q * 1.4f)), 5 + 4 * (1 - exp(-q)), 7 + 9 * (1 - exp(-q * 1.4f)), false, 1, .8f, 2));
        HashiramaPecas.poeira(this, l, 28);
        float f = su((tc - INICIO) / .9f) * (1 - su((v0 - .6f) / 1.4f));
        fecha(f, t, 0, .8f);
        escuro(.55f * f);
        float ru = su((q - 1.7f) / .4f) * (1 - su((q - 3) / .6f));
        v.set("uCorL", 1, .82f, .48f);
        if (q > 1.4f) {
            // the light of its eyes on its own chest and the ground ahead
            luz(0, 13.2f * S, 9, 1.5f, 9, (.30f + .8f * ru) * (1 - su(v0 / .8f)));
        } else {
            luz(quem.x, quem.y + 1, quem.z + .6f, 1.5f, 4, .5f * su((t - INICIO) / .4f) * (q < 0 ? 1 : exp(-q * 4)));
        }
        // the fist's shadow growing where it will land
        Vector3f s = pal.no(alvo.x, alvo.y + 40, alvo.z);
        v.set("uSomb", s.x, s.y, s.z, 6).set("uSombD", 0, -1, 0).set("uSombF", soco < 0 ? 0 : .75f * su((t - soco) / .8f) * (1 - su(b / .2f)) * cc);
        v.set("uVento", q > 0 ? 2 * ru + 1.6f * exp(-q) + (b > 0 && bateu > 0 ? 2 * exp(-b * 1.4f) : 0) : 0);
    }

    @Override
    boolean grande() {
        return true;
    }

    @Override
    float[] cor() {
        return new float[] {.66f, .68f, .38f};
    }

    @Override
    float fim() {
        return volta >= 0 ? volta + 2.2f : nasceu >= 0 ? falou + 12 : INICIO + 1.6f;
    }
}
