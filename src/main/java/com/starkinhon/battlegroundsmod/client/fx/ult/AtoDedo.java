// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasa;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Fio;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Um Dedo (B against a punch, golpes/dedo.js): the punch stops on his finger and its force goes by on both sides; silence, him
// behind them putting the sword away; and the cut shows all at once, a thin blade that rips the ground with the air opening on
// both sides of it. The camera goes round to his front for it.
final class AtoDedo extends AtoAizen {
    static final String SKILL = "aizen.um_dedo", ATRAS = "aizen.dedo_atras";
    private static final float B = 1, SOME = B + 15 / 20f, SURGE = B + 17 / 20f, CORTE = B + 32 / 20f, FIM = CORTE + 3, ZA = 1.62f, VB = 72;
    private static final Vector3f DEDO = new Vector3f(-.12f, 1.45f, .98f);

    // the cut's own: the one who is cut stands at (0, 0, 1.62) and flies to -z
    private final Espaco corte = espaco();
    private final Fios vento, rajada;
    private final Brasas estilha, terra;
    private final Peca lam, lam2, onda;
    private boolean cortou;

    AtoDedo(int dono, Vec3 dedo, Vec3 rumo, double agora) {
        super("dedo", dono, dedo, agora, B);
        rumo(rumo.x, rumo.z);
        Vector3f p = pes(), d = rel(dedo);
        casa.em(new Vector3f(), rx, rz, 1);
        Vector3f o = casa.fora(DEDO);
        pe = new Vector3f(d.x - o.x, entidade() == null ? d.y - o.y : p.y, d.z - o.z);
        casa.em(pe, rx, rz, 1);
        corte.em(pe, rx, rz, 1);
        bloom = .20f;
        v.set("uCorL", .62f, .36f, 1).set("uQ1", .24f, .06f, .6f).set("uQ2", .86f, .66f, 1.1f).set("uR", 40).set("uOndaC", .8f, .75f, .9f);
        poe("uImp", casa.fora(0, 0, ZA));
        boolean leve = Reiatsu.leve();
        lam = lamina();
        lam2 = lamina();
        int ns = leve ? 90 : 150, nc = leve ? 12 : 18;
        // clear, and it hides nothing behind it
        onda = bota("aizen_vento", Reiatsu.folhas(new int[] {ns, ns, ns, ns, ns, ns}, new int[] {nc, nc, nc, nc, nc, nc}, new float[] {0, 1, 2, 3, 4, 5}), 0, UltGl.ALFA, 9, corte);
        onda.u.set("uPal", 5);
        Sorte r = new Sorte(61);
        List<Fio> l = new ArrayList<>(), ra = new ArrayList<>();
        for (int i = 0; i < 34; i++) {
            float s = i % 2 == 1 ? 1 : -1, y = .15f + 2.3f * r.f(), x = .55f + 1.6f * r.f();
            l.add(new Fio(new Vector3f(DEDO).add(s * .05f, (y - 1.45f) * .15f, 0), new Vector3f(s * (x + 1.6f + 2 * r.f()), y * (.7f + .5f * r.f()), -1.5f - 2.5f * r.f()), 0, B + .02f + .30f * r.f() * r.f(), .22f + .22f * r.f(),
                    .5f + .3f * r.f(), .008f + .016f * r.f()));
        }
        vento = new Fios(this, casa, l, 26, 3, false, 0, 5);
        // streaks of speed: out of the rip behind the blade, opening in a curve
        for (int i = 0; i < 90; i++) {
            float s = 33 * r.f(), l2 = i % 2 == 1 ? 1 : -1, x = .6f + 2.6f * r.f() * r.f(), y = .3f + 3.6f * r.f() * r.f(), c = 7 + 13 * r.f();
            ra.add(new Fio(new Vector3f(l2 * x, y, ZA - s), new Vector3f(l2 * (x + 1.5f + 5 * r.f()), y + 1.8f * r.f(), ZA - (s + c)), l2 * (.4f + 1.3f * r.f()), CORTE + s / VB + .015f + .30f * r.f() * r.f(), .24f + .34f * r.f(),
                    .5f + .35f * r.f(), .012f + .030f * r.f() * r.f()));
        }
        rajada = new Fios(this, corte, ra, 30, 11, false, 0, 5);
        List<Brasa> a = new ArrayList<>(), b = new ArrayList<>();
        for (int i = 0; i < 40; i++) {
            a.add(new Brasa(DEDO, Reiatsu.un(r).mul(2 + 6 * r.f()), B, .15f + .3f * r.f(), .012f + .03f * r.f(), .2f));
        }
        for (int i = 0; i < 200; i++) {
            float s = 34 * r.f(), l2 = i % 2 == 1 ? 1 : -1;
            b.add(new Brasa(new Vector3f(l2 * 1.5f * r.f(), .4f, ZA - s), new Vector3f(l2 * (2 + 7 * r.f()), 4 + 9 * r.f(), -3 - 8 * r.f()), CORTE + s / VB + .02f, .5f + .9f * r.f(), .03f + .11f * r.f() * r.f(), .8f));
        }
        estilha = new Brasas(this, casa, a, -4, 7, 0, 0);
        terra = new Brasas(this, corte, b, -4, 7, 0, 0);
        voam(5, 21, 95, .22f, corte, CORTE - .1f, CORTE + 1);
    }

    // two skins from the edge to the back, as the page's
    private Peca lamina() {
        int ns = Reiatsu.leve() ? 40 : 72, nc = Reiatsu.leve() ? 10 : 14;
        Peca p = bota("aizen_lamina", Reiatsu.folhas(new int[] {ns, ns}, new int[] {nc, nc}, new float[] {1, -1}), 0, UltGl.SOLIDA, 5, corte);
        p.u.set("uPal", 0);
        return p;
    }

    // Now it shows: from the one who was cut, the way they fly.
    void corta(Vec3 alvo, Vec3 voa, double agora) {
        cortou = true;
        acerta(agora, CORTE);
        Vector3f a = rel(alvo);
        float y = chao(a);
        a.y = Float.isNaN(y) ? a.y - .9f : y;
        poeEm(corte, a, -voa.x, -voa.z, ZA, 1);
        poe("uImp", a);
    }

    @Override
    Vector3f voa(Vector3f p, Sorte r) {
        float s = ZA - p.z;
        return Math.abs(p.x) > 7 ? null : new Vector3f(Math.signum(p.x + .001f) * (3 + 7 * r.f()), 7 + 10 * r.f(), s > 0 ? -4 - 8 * r.f() : 2 + 3 * r.f());
    }

    boolean cortou() {
        return cortou;
    }

    @Override
    boolean livre() {
        return cortou && t > CORTE + .2f;
    }

    @Override
    float fim() {
        return FIM;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL) || skill.equals(ATRAS);
    }

    @Override
    boolean cobre(String skill) {
        return skill.startsWith(SKILL) || skill.equals(ATRAS);
    }

    @Override
    void quadro(double agora) {
        if (!cortou && t > CORTE - .02f) {
            if (t > CORTE + .5f) {
                corta(agora);
            }
            t = CORTE - .02f;
        }
        float q = t - B, c = t - CORTE, pos = Math.min(c * VB, 40), m = Math.max(0, c);
        lam.ve = c > 0 && c < .95f;
        lam2.ve = c > .01f && c < .8f;
        lam.u.set("uO", 0, 2.7f, ZA - 1.5f - pos, 6.5f * Math.min(1, .55f + c * 9)).set("uQ", -1, su((c - .32f) / .55f), .25f * exp(-m * 7), 0).set("uGi", .92f);
        lam2.u.set("uO", -2.6f - .05f * pos, 1.5f, ZA + 1.5f + Math.min(c * 50, 25), 3.8f * Math.min(1, .5f + c * 9)).set("uQ", 1, su((c - .25f) / .5f), .2f * exp(-m * 7), 0).set("uGi", 1.86f);
        vento.em(t);
        rajada.em(t);
        rajada.m.ve &= cortou;
        estilha.em(t);
        terra.em(t);
        terra.m.ve &= cortou;
        onda.ve = c > 0 && c < 1.9f;
        onda.u.set("uK", c);
        luz(c > 0 ? corte : casa, new Vector3f(0, 2.2f, c > 0 ? ZA - Math.min(pos, 20) : 1), 1, 11, c > 0 ? 1.5f * exp(-c * 3) : q > 0 ? .9f * exp(-q * 9) : 0);
        if (q > 0 && q < .5f) {
            Tinta.dobra(mundo(casa.fora(DEDO)), 2.6f + 3 * q, .8f * (1 - q / .5f), 2, eo(q / .5f, 2) * .95f);
        }
        if (c > 0 && c < .4f) {
            Tinta.dobra(mundo(corte.fora(0, 1.6f, ZA)), 16, .8f * (1 - c / .4f), 2, eo(c / .4f, 2) * .95f);
        }
    }

    @Override
    void camera(Lente l, float k) {
        float tt = cortou ? t : Math.min(t, CORTE), c = tt - CORTE;
        float volta = 1 - lento((c - 1.4f) / .8f), perto = su((tt - B) / .08f) * (1 - su((tt - SOME) / .1f));
        float g = lento((tt - SURGE - .12f) / .52f) * k * volta, h = lento((c + .1f) / .7f) * k * volta;
        l.gira = g * (Mth.PI + .5f);
        l.d = 4 - .8f * k * perto + .6f * g + 2.2f * k * lento(c / .5f) * volta;
        l.lado = .95f - .85f * g;
        l.alto = .15f + 3.2f * h;
        l.sobe = -19 * h;
        l.fov = 70 - 6 * k * perto + 6 * k * su(c / .06f) * (1 - su((c - .2f) / .8f));
    }
}
