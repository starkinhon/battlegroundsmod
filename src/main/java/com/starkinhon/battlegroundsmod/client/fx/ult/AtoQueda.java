// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.bills.Esfera;

import net.minecraft.world.phys.Vec3;

// The end of Bills' Esfera da Destruição Planetária (Shift + C), back in the world, as in the approved preview
// (forja/bills-remake/site/golpes/esfera.js, "O sol caindo"): the sky turns red, the clouds open in a ring round the sun that brings
// the target down, and where it lands a crown of fire rolls out round a pillar. The cutscene in space stays as it was.
final class AtoQueda extends AtoDestruicao {
    static final String SKILL = Esfera.SKILL;
    private static final float RE = 30;

    private final UltCena.Bola bola;
    private final UltGl.Sorte dado = new UltGl.Sorte(29);
    private final Energia.Orbe sol = new Energia.Orbe(Energia.SOL, Energia.OURO, 1.8f, .15f, .94f);
    private final Fogo.Fios rasto = new Fogo.Fios(3, 0, false).pal(Energia.OURO);
    private final Fogo.Brasas brasa = new Fogo.Brasas(6, 1.6f).pal(Energia.OURO, 0);
    // how high it starts, how long it takes, the ground under it
    private final float alto, cai, piso;
    private float bateu = -1, sumiu = -1, girou, desce;
    private Vector3f c, base;

    AtoQueda(int dono, UltCena.Bola bola, double agora) {
        super("esfera", dono, UltCena.embaixo(bola.pos()), agora);
        this.bola = bola;
        bloom = .24f;
        passos = 96;
        parte = 3;
        ouro();
        ceu(new float[] {.085f, .025f, .045f}, new float[] {.42f, .12f, .045f}, new float[] {.95f, .36f, .12f});
        v.set("uAmb", .30f, .19f, .21f).set("uFogE", .50f, .19f, .07f).set("uPal", Energia.OURO).set("uR", 38);
        c = rel(bola.pos());
        piso = UltCena.chao(ancora, c.x, c.z, 0);
        base = new Vector3f(c.x, piso, c.z);
        float r = bola.raio();
        alto = Math.max(10, c.y - piso - r * .8f - 1.8f);
        cai = alto / 33.4f;
        int n = Math.round(90 * Math.min(1, cai / 4.5f));
        for (int i = 0; i < n; i++) {
            float q = cai * i / n, a = dado.f() * 6.283f, l = r * (.55f + .5f * dado.f()), y = c.y - 33.4f * q, x = (float) Math.cos(a) * l, z = (float) Math.sin(a) * l;
            rasto.poe(new Vector3f(c.x + x, y + r * .3f * dado.f(), c.z + z), new Vector3f(c.x + x * .8f, y + 11 + 15 * dado.f(), c.z + z * .8f), (dado.f() - .5f) * 2, q, .3f + .35f * dado.f(),
                    .6f + .3f * dado.f(), .35f + .8f * dado.f());
        }
    }

    // ---------- the server ----------

    boolean espera() {
        return bateu < 0 && !cortado();
    }

    void bate(Vec3 pos, double agora) {
        tempo(agora);
        bateu = t;
        base = rel(pos);
        poe("uImp", base);
        torra = torra == null ? new Torra(ancora, base, base.y) : torra;
        int n = n(420);
        for (int i = 0; i < n; i++) {
            Vector3f d = solto(dado);
            d.y = Math.abs(d.y);
            Vector3f p = new Vector3f(d).mul(16 * dado.f()).add(base);
            brasa.poe(p, d.mul(24 + 60 * dado.f()).add(0, 14 * dado.f(), 0), .05f + .3f * dado.f(), 1 + 2.2f * dado.f(), .12f + .5f * dado.f() * dado.f(), 4);
        }
    }

    // ---------- the frame ----------

    @Override
    float fim() {
        return bateu < 0 ? t + 5 : bateu + 6.2f;
    }

    @Override
    boolean minha(String skill) {
        return false;
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    Vec3 centro() {
        return mundo(bateu < 0 ? c : base);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        girou += dt * 1.5f;
    }

    @Override
    void quadro(double agora) {
        float r = bola.raio(), q = bateu < 0 ? -1 : t - bateu;
        if (bateu < 0 && !cortado()) {
            bola.em(agora * 20);
            if (bola.viva()) {
                c = rel(bola.pos());
            } else if (sumiu < 0) {
                sumiu = t;
            } else if (t - sumiu > .4f) {
                corta(agora);
            }
        }
        desce = Math.max(0, c.y - piso - r * .8f - 1.8f);
        float k = cl(1 - desce / alto, 0, 1), pul = 1 + .05f * (float) Math.sin(t * 23) + .04f * (float) Math.sin(t * 37), vivo = su(t / 1.2f) * (1 - su((q - 3) / 2.6f));
        v.set("uDark", .94f * vivo).set("uEstr", 0).set("uFogoC", q > 0 ? .95f * exp(-Math.max(0, q - 1) * .75f) : .45f * k * k * k * k);
        volLiga = false;
        if (q < 0) {
            v.set("uBola", c.x, c.y, c.z).set("uBr", r).set("uAlc", 30).set("uLuz", 3.2f * pul * corta).set("uOndaF", 0).set("uBrasa", 0);
            aro(c.x, c.z, k < .21f ? 10 + 22 * su(k / .21f) : 32 + 14 * k, .9f);
            float qm = (float) Math.pow(k, 7);
            if (qm > .05f) {
                torra = torra == null ? new Torra(ancora, base, base.y) : torra;
                torra.roda(base, 14 * qm);
                torra.poe(this, base, .9f, 0, qm * corta);
            } else {
                v.set("uTorrD", 0, 0, 0, 0);
            }
            return;
        }
        v.set("uBola", base.x, base.y + 18, base.z).set("uBr", 14).set("uAlc", 56).set("uLuz", 3.4f * exp(-Math.max(0, q - .8f) * .62f) * pul * (1 - su((q - 4) / 2)));
        v.set("uOnda", q * 62).set("uOndaF", 1.3f * exp(-q * 1.3f)).set("uBrasa", exp(-Math.max(0, q - 2) * .45f) * (1 - su((q - 4.8f) / 1.4f)));
        aro(base.x, base.z, 48 + 170 * eo(q / 3, 2), exp(-q * .7f));
        if (q < .6f) {
            torra.roda(base, Math.min(43, 14 + 70 * q));
        }
        torra.poe(this, base, .95f * (1 - su((q - 2.4f) / 3.4f)), 9 * su(q), 1 - su((q - 4.8f) / 1.4f));
        if (q < 6) {
            volLiga = true;
            v.set("uCe", base.x, base.y - 2, base.z, RE).set("uKe", q + .03f, su((q - 2.2f) / 3.6f) * .98f, 1, .10f).set("uVS", base.x, base.y - 2 + RE * .55f, base.z, RE * 2).set("uPiso", base.y - 20);
        }
        if (q < .8f) {
            Tinta.dobra(mundo(base).add(0, 8, 0), 90, .8 * (1 - q / .8), 2, eo(q / .8f, 2) * .95);
        }
    }

    @Override
    void malhas() {
        solidas = true;
        float q = bateu < 0 ? -1 : t - bateu;
        if (q < .06f) {
            sol.desenha(this, c, bola.raio() * corta, new Vector3f(0, -1, 0), 26 * su(t / .3f) * corta, .21f, girou, 0, 1, 0, true);
        }
        if (q < .12f) {
            rasto.desenha(this, t, Fogo.MUNDO, null, cortado() ? tc : -1);
        }
        if (q > 0) {
            brasa.desenha(this, q, Fogo.MUNDO, -1);
        }
    }

    @Override
    void livra() {
        super.livra();
        sol.livra();
        rasto.livra();
        brasa.livra();
    }

    @Override
    void camera(Lente l, float n) {
        float q = bateu < 0 ? -1 : t - bateu, ca = cl(t / cai, 0, 1), olha = lento(t / .9f) * (1 - lento((t - cai + 1.3f) / 1.2f)), baixa = lento((t - cai + 1.4f) / 1.2f) * (1 - su(q / .1f));
        float tr = q > 0 ? su(q / .07f) * exp(-q * 1.7f) : 0, abre = q < 0 ? 0 : lento(q / .9f) * (1 - .75f * lento((q - 3.6f) / 2));
        l.d = 4 + n * (-1.3f * olha + .8f * baixa + 4.6f * abre + 2.6f * tr);
        l.lado = .95f + n * (.25f * olha + .7f * abre);
        l.alto = .15f + n * (-1.05f * olha - .5f * baixa + 1.7f * abre);
        if (q > 0) {
            // the crater opens under his own feet: over its wall, or the camera would be squeezed against his head inside the smoke
            l.alto += n * cl(base.y - pes().y, 0, 14) * 1.05f * (1 - lento((q - 4.9f) / 1.2f));
        }
        // up with the sun and down again before it lands
        l.sobe = n * (Math.min(55, Math.max(0, acima(c)) * .8f) * olha + 9 * abre);
        l.orb = .04f;
        l.fov = 70 + n * (9 * olha * ca - 7 * baixa + 5 * abre + 13 * tr);
    }
}
