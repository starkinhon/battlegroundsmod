// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.AizenKit;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasa;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Nucleo;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Sokatsui (Shift+X), Hado 33 (golpes/sokatsui.js): blue fire with a body and painted tongues, thin at the palm and fat where
// it catches somebody; let go it comes loose, rises, tears and sinks into deep blue. It follows his aim while it pours
// (AizenKit.fogo keeps the server's), as it always did.
final class AtoSokatsui extends AtoAizen {
    static final String SKILL = "aizen.sokatsui";
    private static final float INI = .45f, T0 = INI + .1f, HIT = T0 + .15f, ACABA = T0 + .55f, FIM = ACABA + 3.1f, L = 11.75f;
    private static final Vector3f MAO = new Vector3f(-.30f, 1.38f, .95f), CE = new Vector3f(0, 1.1f, 12.7f);
    private static final Soma ANDOU = new Soma(t -> t < T0 ? 0 : t < ACABA ? 11 : 11 * Math.exp(-(t - ACABA) * 3) + 1.5, FIM);

    // the stream, from the hand; the burst, where it catches
    private final Espaco jato = espaco(), estouro = espaco();
    private final Nucleo nuc;
    private final Brasas doJato, doEstouro;
    private final Vector3f fim = new Vector3f(0, 1.1f, 12.7f);
    private AizenKit.Fogo fogo;
    private Vector3f ponta = new Vector3f(), c;
    private boolean chao;

    AtoSokatsui(int dono, Vec3 mao, Vec3 dir, float longe, double agora) {
        super("sokatsui", dono, mao, agora, INI);
        v.set("uTinge", 0).set("uCorL", .16f, .52f, 1).set("uQ1", .03f, .16f, .7f).set("uQ2", .45f, .86f, 1.1f).set("uOndaC", .3f, .7f, 1.1f);
        bloom = .20f;
        vol.set("uEsq", 2.2f).set("uPal", 1);
        fogo = new AizenKit.Fogo(mao, dir.lengthSqr() < 1e-6 ? new Vec3(0, 0, 1) : dir.normalize(), Math.max(2, longe));
        Sorte r = new Sorte(23);
        nuc = new Nucleo(this, jato, 5, 2, 1);
        List<Brasa> a = new ArrayList<>(), b = new ArrayList<>();
        for (int i = 0; i < 190; i++) {
            Vector3f d = Reiatsu.un(r);
            d.y = Math.abs(d.y);
            if (i < 60) {
                Vector3f p = new Vector3f(MAO).lerp(CE, r.f());
                a.add(new Brasa(p, new Vector3f((r.f() - .5f) * 5, 1 + 3 * r.f(), 5 + 10 * r.f()), T0 + .1f + .5f * r.f(), .4f + .8f * r.f(), .03f + .06f * r.f(), 1.2f));
            } else {
                Vector3f p = new Vector3f(CE).fma(.8f, d);
                b.add(new Brasa(p, d.mul(4 + 11 * r.f()).add(0, 3 * r.f(), 0), HIT + .4f * r.f(), .8f + 1.9f * r.f(), .03f + .10f * r.f() * r.f(), 1.6f));
            }
        }
        for (int i = 0; i < 90; i++) {
            b.add(new Brasa(new Vector3f((r.f() - .5f) * 4.4f, .2f - .8f * r.f(), 4 + 11 * r.f()), new Vector3f((r.f() - .5f) * .8f, .8f + 1.4f * r.f(), (r.f() - .5f) * .8f), ACABA + .5f + 1.4f * r.f(), .7f + r.f(),
                    .025f + .045f * r.f(), 1));
        }
        doJato = new Brasas(this, jato, a, 1.1f, 9, 0, 1);
        doEstouro = new Brasas(this, estouro, b, 1.1f, 9, 0, 1);
        voam(8, 21, 34, .4f, estouro, HIT - .1f, HIT + .8f);
        aponta();
    }

    // Lays the page along the fire as it points now.
    private void aponta() {
        Vector3f h = rel(fogo.mao()), d = fogo.dir().toVector3f();
        float hd = (float) Math.hypot(d.x, d.z), len = fogo.len();
        boolean reto = Math.abs(d.y) > .6f;
        if (hd > .05f) {
            rumo(d.x, d.z);
        }
        float s = cl((reto ? len : len * hd) / L, .5f, 1.1f);
        ponta = new Vector3f(h).fma(len, d);
        for (Espaco e : new Espaco[] {jato, estouro}) {
            e.em(new Vector3f(), rx, rz, s);
            e.sobe = reto ? (float) Math.asin(d.y) : 0;
        }
        jato.o.set(h).sub(jato.fora(MAO));
        fim.set(0, MAO.y, MAO.z + len / s);
        if (!reto) {
            fim.set(0, MAO.y + d.y * len / s, MAO.z + len * hd / s);
        }
        estouro.o.set(ponta).sub(estouro.fora(CE));
        float y = chao(ponta);
        chao = !Float.isNaN(y) && ponta.y - y < 3.5f;
        jato.piso = estouro.piso = Float.isNaN(y) || reto ? -1000 : (y - jato.o.y) / s;
        estouro.piso = Float.isNaN(y) || reto ? -1000 : (y - estouro.o.y) / s;
        c = new Vector3f(ponta.x, Float.isNaN(y) ? ponta.y : y, ponta.z);
    }

    @Override
    Vector3f voa(Vector3f p, Sorte r) {
        Vector3f d = new Vector3f(p.x, Math.abs(p.y + 3) + 1, Math.abs(p.z - 13) * .6f + 1).normalize();
        return d.mul(6 + 9 * r.f()).add(0, 3 + 4 * r.f(), 0);
    }

    @Override
    float fim() {
        return FIM;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    Vec3 centro() {
        return mundo(ponta);
    }

    @Override
    void quadro(double agora) {
        if (t < ACABA) {
            AizenKit.Fogo f = AizenKit.fogo(dono);
            if (f != null) {
                fogo = f;
            }
            aponta();
        }
        float q = t - T0, h = t - HIT, s = t - ACABA, comp = fim.z - MAO.z, e = jato.s;
        if (q > 0 && s < 2.9f) {
            float re = h > 0 ? 2.75f * eo(h / .28f, 2.2f) * (1 + .10f * su(s / .8f)) : 0, sol = Math.max(0, s), ra = su((s - .05f) / 2.6f);
            fumo(jato, new Vector3f(0, (MAO.y + fim.y) / 2 + .8f, (MAO.z + fim.z) / 2 + 1), comp / 2 + 4.6f + Math.abs(fim.y - MAO.y) * .4f, 60);
            vol.set("uMao", MAO.x, MAO.y, MAO.z).set("uCh", fim.x, fim.y, fim.z).set("uB1", s > 0 ? comp * eo(s / .5f, 1.6f) * .93f : 0, comp * Math.min(1, q / .15f), re, (1 - .5f * su(s / .7f)) * eo(q / .08f, 3))
                    .set("uB2", ra, 1.05f * (1 - exp(-sol * 1.1f)), ANDOU.em(t), .45f * (1 - exp(-Math.max(0, h) * 4))).set("uCal", .28f * exp(-Math.max(0, h) * 5) * (h > 0 ? 1 : 0) - .05f)
                    .set("uPiso", jato.piso - (h > .1f ? 2.4f : .1f));
        }
        nuc.em(MAO, t < T0 ? .16f * su((t - INI) / .1f) : .24f * (1 - su((s + .08f) / .2f)), .15f);
        doJato.em(t);
        doEstouro.em(t);
        Vector3f b = new Vector3f(MAO).lerp(fim, cl(q / .15f, 0, 1));
        b.y += .5f + su(h);
        luz(jato, b, 1.6f, 9.5f, q < 0 ? .4f * su((t - INI) / .1f) : 2.3f * (1 + .08f * Mth.sin(t * 31) + .05f * Mth.sin(t * 47)) * (1 - su((s - .1f) / 2.5f)));
        poe("uImp", c);
        v.set("uR", 6 * e).set("uRaso", c.y - .5f).set("uBrasa", h > .1f && chao ? exp(-Math.max(0, s) * .9f) : 0).set("uOnda", h > 0 && chao ? h * 26 : -1).set("uOndaF", h > 0 ? .25f * exp(-h * 5) : 0);
        if (h > 0 && chao) {
            queima(c, s < 0 ? Math.min(4.4f * e, 26 * h) : 0, 1, 2.4f * su(h / .6f));
        }
        if (h > 0 && h < .35f) {
            Tinta.dobra(mundo(ponta), 8 * e, .6f * (1 - h / .35f), 2, eo(h / .35f, 2) * .95f);
        }
    }

    @Override
    void camera(Lente l, float k) {
        l.d = 4 + .8f * k * su((t - T0) / .15f) * (1 - lento(t - ACABA));
        l.fov = 70 + 6 * k * su((t - T0) / .08f) * (1 - su((t - ACABA) / .4f));
    }
}
