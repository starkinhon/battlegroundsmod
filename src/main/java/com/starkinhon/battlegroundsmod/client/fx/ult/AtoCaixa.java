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
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.skill.BlackBoxSpec;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Black Box (Z), Hado 90 Kurohitsugi (golpes/caixa.js): walls of pitch with reiatsu running inside, their corners lit, the lid
// that closes from the rims, spears with a dagger's head that crack the wall where they go in, and the box that breaks in plates.
// How big it is, when it shuts and when each spear goes in come from the server (BlackBox).
final class AtoCaixa extends AtoAizen {
    static final String SKILL = "aizen.black_box";
    private static final float INI = .4f;

    final int caixa;
    private final BlackBoxSpec spec;
    private final Peca placas, lancas;
    // the box in blocks of its own; the spears in the page's, as big as the box got
    private final Espaco lugar = espaco(), fora = espaco();
    private Brasas lascas, poeira;
    private Fios puxa;
    private float w, h, w0, h0, w1, h1;
    private double chegou;
    // when it shut, on the page's clock (the hold is as long as he wants), and what follows
    private float solta = -1, fecha, bum = 1e9f;
    private final int n;
    private final float[] entra, la = new float[36];
    private final Vector3f[] pontas;

    static final Reiatsu.Pronta PLACAS = new Reiatsu.Pronta(19, (r, leve) -> placas(r));

    AtoCaixa(int caixa, int dono, Vec3 base, float meia, float alto, boolean desperto, double agora) {
        super("caixa", dono, base, agora, INI);
        this.caixa = caixa;
        spec = BlackBoxSpec.get(desperto);
        n = Math.min(9, Math.max(1, spec.lancas().golpes()));
        entra = new float[n];
        pontas = new Vector3f[n];
        w = w0 = w1 = meia;
        h = h0 = h1 = alto;
        chegou = agora;
        lugar.em(pe, 0, 1, 1);
        Sorte r = PLACAS.dado();
        placas = bota("aizen_caixa", PLACAS.malha(), 0, UltGl.SOLIDA, 4, lugar);
        placas.fica = true;
        placas.u.set("uPal", 0);
        lancas = bota("aizen_lanca", Reiatsu.tubo(40, 8), n, UltGl.SOLIDA, 5, fora);
        lancas.u.set("uPal", 0);
        List<Fio> z = new ArrayList<>();
        float cheio = spec.caixa().crescerTicks() / 20f, max = (float) Math.max(1, spec.caixa().escalaMax());
        int quantos = 46;
        for (int i = 0; i < quantos; i++) {
            float t = INI + cheio * .97f * i / quantos, a = r.f() * 6.283f, k = mx(1, max, su((t - INI) / cheio)), q = meia * k, d = q + 1.6f + 2 * r.f(), y = .1f + r.f() * 1.2f;
            z.add(new Fio(new Vector3f(Mth.cos(a) * d, y, Mth.sin(a) * d), new Vector3f(Mth.cos(a) * q * .95f, y + 1 + r.f() * alto * k * .6f, Mth.sin(a) * q * .95f), 1.5f * (r.f() - .5f), t, .45f + .3f * r.f(), .5f, .02f + .035f * r.f()));
        }
        puxa = new Fios(this, lugar, z, 26, 6, false, 0, 0);
    }

    // five plates already split into the pieces they break into, in the box's own halves
    private static Mesh placas(Sorte r) {
        List<Float> p = new ArrayList<>(), c = new ArrayList<>(), s = new ArrayList<>(), n = new ArrayList<>(), f = new ArrayList<>();
        List<Integer> ix = new ArrayList<>();
        for (int q = 0; q < 5; q++) {
            double fx = (r.d() - .5) * .6, fy = (r.d() - .5) * .3;
            Reiatsu.Cacos g = Reiatsu.cacos(r, 2, q < 4 ? 1 : 2, q < 4 ? 22 : 18, fx, fy, .014);
            int o = p.size() / 3;
            for (int i = 0; i < g.p.size(); i += 3) {
                vira(p, q, g.p.get(i), g.p.get(i + 1), g.p.get(i + 2), 1);
                vira(c, q, g.c.get(i), g.c.get(i + 1), 0, 1);
                vira(n, q, g.n.get(i), g.n.get(i + 1), g.n.get(i + 2), 0);
                Reiatsu.tres(s, g.s.get(i) * .999, g.s.get(i + 1), g.s.get(i + 2));
                f.add((float) q);
            }
            for (int i : g.ix) {
                ix.add(i + o);
            }
        }
        return new Mesh(Reiatsu.inteiros(ix)).data(0, 3, Reiatsu.soltos(p)).data(4, 3, Reiatsu.soltos(c)).data(3, 3, Reiatsu.soltos(s)).data(6, 3, Reiatsu.soltos(n)).data(5, 1, Reiatsu.soltos(f));
    }

    private static void vira(List<Float> l, int face, float x, float y, float z, float v) {
        switch (face) {
            case 4 -> Reiatsu.tres(l, x, z + v, y);
            case 0 -> Reiatsu.tres(l, x, y + .5f * v, z + v);
            case 1 -> Reiatsu.tres(l, x, y + .5f * v, -z - v);
            case 2 -> Reiatsu.tres(l, z + v, y + .5f * v, x);
            default -> Reiatsu.tres(l, -z - v, y + .5f * v, x);
        }
    }

    void cresce(float meia, float alto, double agora) {
        if (solta >= 0) {
            return;
        }
        float k = parte(agora);
        w0 = mx(w0, w1, k);
        h0 = mx(h0, h1, k);
        w1 = meia;
        h1 = alto;
        chegou = agora;
    }

    private float parte(double agora) {
        return cl((float) (agora - chegou) * 20, 0, 1);
    }

    void fecha(float meia, float alto, double agora) {
        if (solta >= 0) {
            return;
        }
        tempo(agora);
        cresce(meia, alto, agora);
        solta = t;
        int perto = Math.max(1, spec.caixa().fecharTicks()), dura = Math.max(n, spec.lancas().duracaoTicks());
        fecha = solta + perto / 20f;
        for (int i = 0; i < n; i++) {
            entra[i] = fecha + Math.round(i * (dura - 1) / (float) Math.max(1, n - 1)) / 20f - .05f;
        }
        // it sinks for a tenth of a second and bursts as the last blow lands
        bum = fecha + (dura + Math.max(1, spec.lancas().quebrarTicks())) / 20f - .1f;
        abre(meia, alto);
    }

    // The spears and what flies off them, now that the size is known.
    private void abre(float meia, float alto) {
        Sorte r = new Sorte(23);
        float s = Math.max(.35f, meia / 1.5f), wp = 1.5f, hp = alto / s;
        fora.em(pe, 0, 1, s);
        float[] az = {.5f, 2.75f, 4.4f, 1.75f, 5.6f, 3.6f}, el = {.34f, .62f, .18f, .95f, .5f, .1f};
        float[] a = new float[n * 4], b = new float[n * 4];
        List<Brasa> l = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            float q = az[i % 6] + (i / 6) * .7f, e = el[i % 6];
            Vector3f d = new Vector3f(-Mth.cos(q) * Mth.cos(e), -Mth.sin(e), -Mth.sin(q) * Mth.cos(e)), al = new Vector3f((r.f() - .5f) * wp * .8f, hp * (.35f + .4f * r.f()), (r.f() - .5f) * wp * .8f);
            float k = 9;
            k = Math.min(k, d.x == 0 ? 9 : Math.max((wp - al.x) / -d.x, (-wp - al.x) / -d.x));
            k = Math.min(k, d.z == 0 ? 9 : Math.max((wp - al.z) / -d.z, (-wp - al.z) / -d.z));
            Vector3f en = new Vector3f(al).fma(-k, d);
            pontas[i] = new Vector3f(en).mul(s);
            System.arraycopy(new float[] {al.x, al.y, al.z, entra[i]}, 0, a, i * 4, 4);
            System.arraycopy(new float[] {d.x, d.y, d.z, r.f()}, 0, b, i * 4, 4);
            for (int j = 0; j < 26; j++) {
                Vector3f v = Reiatsu.un(r).mul(2.5f + 4 * r.f()).fma(-4 * r.f(), d);
                l.add(new Brasa(en, v, entra[i] + .10f + .03f * r.f(), .25f + .45f * r.f(), .025f + .07f * r.f() * r.f(), .6f));
            }
        }
        lancas.m.each(3, 4, a).each(5, 4, b);
        lancas.u.set("uBum", bum - .02f);
        lascas = new Brasas(this, fora, l, 0, 3, 0, 0);
        List<Brasa> f = new ArrayList<>();
        for (int i = 0; i < 260; i++) {
            Vector3f d = Reiatsu.un(r);
            float q = r.f();
            f.add(new Brasa(new Vector3f(d.x * wp, hp * .5f + d.y * hp * .5f, d.z * wp), new Vector3f(d).mul(2 + 9 * r.f()).add(0, 2, 0), bum + .1f + .1f * r.f(), .7f + 1.5f * r.f(), .03f + .10f * q * q, 1.4f));
        }
        poeira = new Brasas(this, fora, f, 1.5f, 8, 0, 0);
    }

    @Override
    float fim() {
        return solta < 0 ? 1e6f : bum + 2.4f;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith(SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    Vec3 centro() {
        return ancora.add(pe.x, pe.y + h * .5, pe.z);
    }

    @Override
    void quadro(double agora) {
        float k = parte(agora);
        w = mx(w0, w1, k);
        h = mx(h0, h1, k);
        float q = t - bum, viva = cortado() ? 1 - su(th / .4f) : 1, s = su((t - INI) / .7f), sa = 0;
        for (int i = 0; i < n; i++) {
            float e = solta < 0 ? 0 : t - entra[i] - .08f;
            if (solta >= 0) {
                la[i * 4] = pontas[i].x;
                la[i * 4 + 1] = pontas[i].y;
                la[i * 4 + 2] = pontas[i].z;
            }
            la[i * 4 + 3] = Math.max(0, e);
            if (e > 0) {
                sa = Math.max(sa, exp(-e * 14));
            }
        }
        float bateu = solta < 0 ? 0 : exp(-Math.abs(t - fecha) * 9), sobe = s * viva;
        placas.ve = q < 2.2f && viva > .001f;
        placas.u.set("uB", 0, h * (1 - .02f * sa), 0, w * (1 - .03f * sa)).set("uSob", sobe).set("uTam", solta < 0 ? 0 : (float) Math.pow(cl((t - solta) / Math.max(.05f, fecha - solta), 0, 1), 1.6))
                .set("uQb", Math.max(0, q)).set("uCal", solta >= 0 && t > fecha ? .30f * exp(-(t - fecha) * 12) + .10f * sa : .10f * sa).set("uLa", la);
        lancas.ve = solta >= 0 && t > fecha - .1f;
        lancas.u.set("uK", t);
        if (lascas != null) {
            lascas.em(t);
            poeira.em(t);
        }
        puxa.em(t);
        puxa.m.ve &= solta < 0 && !cortado();
        float f = sobe * (1 - su(q / .35f)) * (1 + .5f * sa + .5f * bateu);
        if (f > .02f) {
            fumo(lugar, new Vector3f(0, h * .5f, 0), (float) Math.hypot(h * .5f + 1.2f, w * 1.42f + .8f), 56);
            vol.set("uCx", 0, h * s, 0, w).set("uCy", f, 1 - su(q / .3f), 0, 0).set("uPal", 0);
        }
        float bate = solta < 0 ? 0 : 1.5f * exp(-Math.abs(t - fecha) * 10);
        luz(lugar, new Vector3f(0, h * .5f, 0), w, 4 + w * 1.8f, (.75f * sobe + .9f * sa + bate) * (1 - su(q / .5f)) + (q > .1f ? 1.6f * exp(-(q - .1f) * 5) : 0));
        poe("uImp", pe);
        v.set("uOnda", q > .1f ? (q - .1f) * 22 : -1).set("uOndaF", q > .1f ? .3f * exp(-(q - .1f) * 5) : 0);
        Vector3f c = new Vector3f(pe).add(0, h * .5f, 0);
        float es = Math.max(.35f, w / 1.5f);
        if (q > .1f && q < .5f) {
            Tinta.dobra(mundo(c), 10 * es, .7f * (1 - (q - .1f) / .4f), 2, eo((q - .1f) / .4f, 2) * .95f);
        } else if (q > 0 && q < .1f) {
            Tinta.dobra(mundo(c), 7 * es, .8f * q / .1f, 0, 0);
        }
    }

    @Override
    void camera(Lente l, float nivel) {
        float k = nivel * lento((t - INI) / 2.6f);
        l.d = 4 + .7f * k;
        l.lado = .95f + .2f * k;
        l.alto = .15f + .05f * k;
        l.fov = solta < 0 ? 70 : 70 - 4 * nivel * lento((t - solta) / .4f) * (1 - lento((t - bum) / .3f));
    }
}
