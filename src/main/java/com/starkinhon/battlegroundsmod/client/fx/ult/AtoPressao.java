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

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Spiritual pressure (Shift+B, golpes/pressao.js): slabs of it fall all round him and a heavy dark wave stands at the rim while
// he holds; let go it is an aura, four mantles of flame that climb round him with him still to be seen in the middle.
// How wide and how strong come from the server every tick (Reiatsu).
final class AtoPressao extends AtoAizen {
    static final String SKILL = "aizen.reiatsu", SOLTA_ANIM = "aizen.reiatsu_explode";
    private static final float INI = .4f, SOLTA = INI + 2.6f, FIM = SOLTA + 4.6f;

    // the aura's: as big as the radius it was let go with
    private final Espaco livre = espaco();
    private final Peca peso, aura, halo;
    private final Brasas bate, brasa;
    private final Fios sobe;
    // how long he has been holding (it never jumps when he lets go)
    private float seguro, raio, raioAlvo = 6, carga, cargaAlvo, razao = 1, fundo;
    private double ouvi;
    private boolean soltou;

    AtoPressao(int dono, Vec3 pes, double agora) {
        super("pressao", dono, pes, agora, INI);
        ouvi = agora;
        v.set("uCorL", .50f, .24f, 1).set("uQ1", .16f, .04f, .42f).set("uQ2", .80f, .56f, 1.1f).set("uR", 24).set("uEsc", .5f);
        poe("uImp", pe);
        bloom = .20f;
        vol.set("uPal", 0);
        Sorte r = new Sorte(31);
        List<float[]> l = new ArrayList<>();
        List<Brasa> b = new ArrayList<>();
        for (int i = 0; i < 420; i++) {
            laje(r, INI + .02f + 2.5f * (float) Math.pow(r.f(), .8), i % 2 == 1, l, b);
        }
        // he can hold a little longer than the page did
        for (int i = 0; i < 84; i++) {
            laje(r, INI + 2.5f + .7f * i / 84, i % 2 == 1, l, b);
        }
        int passo = Reiatsu.leve() ? 2 : 1, n = l.size() / passo;
        float[] a = new float[n * 4], c = new float[n * 4];
        for (int i = 0; i < n; i++) {
            float[] q = l.get(i * passo);
            System.arraycopy(q, 0, a, i * 4, 4);
            System.arraycopy(q, 4, c, i * 4, 3);
        }
        peso = bota("aizen_peso", fuso().each(3, 4, a).each(5, 4, c), n, UltGl.SOLIDA, 6, casa);
        peso.u.set("uPal", 0);
        bate = new Brasas(this, casa, b, -5, 3, 0, 0);
        List<Brasa> m = new ArrayList<>();
        for (int i = 0; i < 260; i++) {
            float g = r.f() * 6.283f, q = 24 * Mth.sqrt(r.f());
            m.add(new Brasa(new Vector3f(Mth.cos(g) * q, tigela(q) - 8.5f, Mth.sin(g) * q), new Vector3f(Mth.cos(g) * 2 * r.f(), 5 + 13 * r.f(), Mth.sin(g) * 2 * r.f()), SOLTA + .05f + 2.4f * r.f(), .9f + 1.6f * r.f(),
                    .06f + .22f * r.f() * r.f(), 2));
        }
        brasa = new Brasas(this, livre, m, 1.2f, 5, 0, 0);
        boolean leve = Reiatsu.leve();
        int f = leve ? 2 : 1;
        // the page's writes its depth, the halo does not
        aura = bota("aizen_aura", Reiatsu.folhas(new int[] {36 / f, 88 / f * (leve ? 5 : 4) / 4, 88 / f, 88 / f}, new int[] {22 / f, 34 / f, 22 / f, 22 / f}, new float[] {0, 1, 2, 3}), 0, UltGl.VEU, 9, livre);
        halo = bota("aizen_aura", Reiatsu.folhas(new int[] {44 / f, 44 / f}, new int[] {16 / f, 16 / f}, new float[] {1, 2}), 0, UltGl.ALFA, 10, livre);
        aura.u.set("uHa", 0).set("uPal", 0);
        halo.u.set("uHa", 1).set("uPal", 0);
        List<Fio> z = new ArrayList<>();
        for (int i = 0; i < 80; i++) {
            float g = r.f() * 6.283f, q = 2 + 17 * r.f() * r.f(), y = tigela(q) - 8.6f, h = 9 + 22 * r.f();
            z.add(new Fio(new Vector3f(Mth.cos(g) * q, y, Mth.sin(g) * q), new Vector3f(Mth.cos(g + .5f) * q * .55f, y + h, Mth.sin(g + .5f) * q * .55f), 1.5f + 2 * r.f(), SOLTA + .04f + 2.6f * r.f(), .45f + .5f * r.f(),
                    .5f + .3f * r.f(), .03f + .07f * r.f() * r.f()));
        }
        sobe = new Fios(this, livre, z, 30, 17, false, -.2f, 0);
        voam(7, 4.5f, 90, .06f, livre, SOLTA - .1f, SOLTA + .9f);
    }

    // the bowl the ground becomes, from its lowest point
    private static float tigela(float q) {
        return 9 * (float) Math.pow(q / 22, 2.4);
    }

    private static float cresce(float t) {
        return t < INI ? 0 : mx(6, 25, su(cl((t - INI) / 2.5f, 0, 1))) * eo((t - INI) / .25f, 2);
    }

    // one slab of weight: where, from how high, when, how long, how thick, its dice; and the dust it knocks up
    private static void laje(Sorte r, float t, boolean po, List<float[]> l, List<Brasa> b) {
        float r0 = cresce(t) * .95f, a = r.f() * 6.283f, q = 1.9f + (r0 - 1.9f) * Mth.sqrt(r.f()), x = Mth.cos(a) * q, z = Mth.sin(a) * q;
        r.f();
        float g = (.03f + .13f * r.f() * r.f()) * (.6f + q / 14);
        l.add(new float[] {x, 16 + 12 * r.f(), z, t, 4 + 9 * r.f(), g * 2.2f, r.f()});
        if (po) {
            for (int k = 0; k < 3; k++) {
                float c = r.f() * 6.283f;
                b.add(new Brasa(new Vector3f(x, .15f, z), new Vector3f(Mth.cos(c) * (2 + 4 * r.f()), 1.5f + 3 * r.f(), Mth.sin(c) * (2 + 4 * r.f())), t + .2f, .25f + .35f * r.f(), .03f + .06f * r.f(), .3f));
            }
        }
    }

    // six sides, thick near the foot and a needle at both ends
    private static Mesh fuso() {
        float[] p = new float[11 * 7 * 3];
        int[] ix = new int[10 * 6 * 6];
        int o = 0, q = 0;
        for (int j = 0; j <= 10; j++) {
            float y = 1 - j / 5f, k = y < -.7f ? (y + 1) / .3f : (float) Math.pow(Math.max(0, (1 - y) / 1.7f), .8);
            for (int i = 0; i <= 6; i++) {
                double a = i / 6.0 * Math.PI * 2;
                p[o++] = (float) Math.sin(a) * k;
                p[o++] = y;
                p[o++] = (float) Math.cos(a) * k;
                if (i < 6 && j < 10) {
                    int v = j * 7 + i;
                    ix[q++] = v;
                    ix[q++] = v + 7;
                    ix[q++] = v + 1;
                    ix[q++] = v + 1;
                    ix[q++] = v + 7;
                    ix[q++] = v + 8;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    boolean soltou() {
        return soltou || cortado();
    }

    // Every tick he holds: the radius and how strong it is by now.
    void segura(Vec3 pes, float r, float forca, double agora) {
        ouvi = agora;
        raioAlvo = r;
        cargaAlvo = cl((forca - .3f) / .7f, 0, 1);
        Vector3f p = rel(pes);
        pe.x = p.x;
        pe.z = p.z;
    }

    void solta(Vec3 pes, float r, float c, double agora) {
        if (r <= 0) {
            corta(agora);
            return;
        }
        soltou = true;
        seguro = t;
        acerta(agora, SOLTA);
        float s = cl(r / 25, .35f, 1.2f);
        Vector3f p = rel(pes);
        pe.x = p.x;
        pe.z = p.z;
        livre.em(pe, rx, rz, s);
        razao = (2 + 7 * c) / (9 * s);
        poe("uImp", pe);
        v.set("uR", 24 * s);
        carga = c;
    }

    @Override
    Vector3f voa(Vector3f p, Sorte r) {
        float q = (float) Math.hypot(p.x, p.z) + .1f;
        return q < 6 || p.z < 0 && Math.abs(p.x) < 9 ? null : new Vector3f(p.x / q * (.3f + 1.6f * r.f()), 5 + 8 * r.f(), p.z / q * (.3f + 1.6f * r.f()));
    }

    @Override
    float pedaco(Sorte r) {
        return .3f + .7f * r.f() * r.f();
    }

    @Override
    float fim() {
        return soltou ? FIM : 1e6f;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL) || skill.equals(SOLTA_ANIM);
    }

    @Override
    boolean cobre(String skill) {
        return minha(skill);
    }

    @Override
    void quadro(double agora) {
        if (!soltou && agora - ouvi > .6) {
            corta(agora);
        }
        float s = soltou ? t - SOLTA : -1, tt = soltou ? seguro + s : t, k = 1 - exp(-dt * 12);
        raio = raio == 0 ? raioAlvo : raio + (raioAlvo - raio) * k;
        carga += soltou ? 0 : (cargaAlvo - carga) * k;
        casa.em(pe, rx, rz, 1);
        peso.ve = tt > INI && s < .5f && !cortado();
        peso.u.set("uK", tt);
        bate.em(tt);
        brasa.em(t);
        brasa.m.ve &= soltou;
        sobe.em(t);
        sobe.m.ve &= soltou;
        aura.ve = halo.ve = s > 0 && s < 4.1f;
        float x = aura.ve ? chao(pes()) : Float.NaN;
        // the floor of the crater he stands on; high over it (or over a hole) it stays the page's
        float y = Float.isNaN(x) ? -9 * razao * livre.s : Math.max(x - pe.y, -9 * livre.s * Math.max(razao, 1));
        fundo += (y - fundo) * (1 - exp(-dt * 9));
        for (Peca p : new Peca[] {aura, halo}) {
            p.u.set("uA", s, eo(cl(s / .55f, 0, 1), 3), su((s - 2.3f) / 1.7f), su(s / .3f) * razao).set("uAy", fundo / livre.s);
        }
        float r = raio * eo((t - INI) / .25f, 2);
        if (t > INI && !soltou && corta > .02f) {
            fumo(casa, new Vector3f(), r * 1.35f + 3, 80);
            float g = chao(casa.fora(0, 0, r * .6f));
            vol.set("uO", 0, Float.isNaN(g) ? 0 : cl(g - pe.y, -4, 1) * .5f, 0, r).set("uK", t - INI, .25f * (1 - su((t - INI) / .3f)) + 1 - corta, 0, 0).set("uEsq", 2).set("uPiso", -3);
        }
        float vive = su(s / .16f) * (1 - su((s - 2.5f) / 1.5f));
        v.set("uDark", s < 0 ? .52f * carga * corta : .58f * mx(.5f, 1, carga) * (1 - su((s - 2.3f) / 1.7f))).set("uBrasa", s > 0 ? exp(-s * 1.1f) : 0);
        if (s > 0) {
            luz(livre, new Vector3f(0, 5, 0), 1, 34, (1.25f + .15f * Mth.sin(s * 11) + 1.2f * exp(-s * 6)) * vive);
        } else {
            luz(casa, new Vector3f(0, 2.4f, 0), 1, 6 + 12 * carga, (.55f + .7f * carga) * su((t - INI) / .2f) * corta);
        }
    }

    @Override
    void camera(Lente l, float k) {
        float s = soltou ? t - SOLTA : -1, a = lento(s / .6f), f = 1 - lento((s - 3.1f) / 1.3f), e = livre.s, c = su(carga) * (soltou ? f : 1);
        l.d = 4 + k * (1.6f * c + 10.5f * e * a * f);
        l.lado = mx(.95f, .2f, k * a * f);
        l.alto = .15f - .55f * k * c * (1 - a) + 1.7f * e * k * a * f;
        l.sobe = 2.5f * k * a * f;
        l.fov = 70 + 7 * k * c * (1 - su(s / .3f));
    }
}
