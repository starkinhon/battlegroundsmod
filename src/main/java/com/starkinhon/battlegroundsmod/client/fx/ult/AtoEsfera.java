// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.bills.DestructionSphere;
import com.starkinhon.battlegroundsmod.skill.DestructionSphereSpec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Bills' Esfera da Destruição (C) as in the approved preview (forja/bills-remake/site/golpes/esfera.js): the film's sun lights up at
// his fingertip, flies, falls into itself and swells; a dome of fire turns into a mushroom of smoke, runs back in time to a point
// and blows up again, bigger. The server says when it leaves, bursts and hits; the rest runs on the skill's own times.
final class AtoEsfera extends AtoDestruicao {
    static final String SKILL = DestructionSphere.SKILL;
    private static final int VOAM = 110;

    // null until its first position comes
    private UltCena.Bola bola;
    private final UltGl.Sorte dado = new UltGl.Sorte(17);
    private final Energia.Orbe sol = new Energia.Orbe(Energia.SOL, Energia.OURO, 1.9f, .15f, .94f);
    private final Fogo.Fios fagulha = new Fogo.Fios(2, 0, true).pal(Energia.OURO), entra = new Fogo.Fios(4, 0, true).pal(Energia.OURO), puxa = new Fogo.Fios(4, 0, true).pal(Energia.OURO);
    private final Fogo.Brasas brasa = new Fogo.Brasas(5, 1.2f).pal(Energia.OURO, 0);
    private final Voo voo = new Voo(41, 21);
    // this scene's time when it left the finger, began to fall into itself, burst to full size and hit; -1 until then
    private float solta = -1, impl = -1, cheia = -1, bum = -1, sumiu = -1, girou, maior, raio;
    // the explosion: the two radiuses, when it stops, runs back, is a point and goes again
    private float r1 = 24, r2 = 34, buraco = 22, volta = 3.3f, dura = 1.3f, bum2 = 5.1f;
    private Vector3f c = new Vector3f(), c0 = new Vector3f(), meio = new Vector3f(), rumo;
    private Matrix4f lugar = new Matrix4f();

    AtoEsfera(int dono, Vec3 pes, double agora) {
        super("esfera", dono, pes, agora);
        bloom = .24f;
        passos = 96;
        parte = 3;
        ouro();
        ceu(new float[] {.055f, .022f, .060f}, new float[] {.38f, .12f, .05f}, new float[] {.90f, .37f, .13f});
        v.set("uAmb", .27f, .19f, .24f).set("uFogE", .36f, .14f, .07f).set("uPal", Energia.OURO);
        for (int i = 0; i < 26; i++) {
            Vector3f d = solto(dado);
            fagulha.poe(new Vector3f(d).mul(.45f + .5f * dado.f()), new Vector3f(d).mul(.09f), 3 + 3 * dado.f(), 1.2f * i / 26, .24f + .2f * dado.f(), .5f, .007f + .010f * dado.f());
        }
    }

    // ---------- the server ----------

    boolean espera(Vec3 onde) {
        return bola == null && !cortado() && ancora.distanceToSqr(onde) < 100;
    }

    void recebe(UltCena.Bola b) {
        bola = b;
    }

    boolean voa() {
        return bola != null && bum < 0 && !cortado();
    }

    void momento(String m, double agora) {
        tempo(agora);
        switch (m) {
            case "soltar" -> solta = t;
            case "implodir" -> cheia = t;
            case "cancelar" -> corta(agora);
            default -> {
            }
        }
    }

    void explode(Vec3 pos, boolean despertado, double agora) {
        tempo(agora);
        bum = t;
        DestructionSphereSpec.Explosao e = DestructionSphereSpec.get(despertado).explosao();
        r1 = (float) Math.max(2, e.raio());
        r2 = (float) Math.max(r1, e.raio2());
        buraco = (float) e.raioCratera();
        volta = e.rewindAt() / 20f;
        dura = Math.max(.05f, e.voltaTicks() / 20f);
        bum2 = e.secondAt() / 20f;
        c0 = rel(pos);
        meio = new Vector3f(c0).add(0, 2.6f, 0);
        poe("uImp", c0);
        v.set("uR", buraco);
        torra = new Torra(ancora, c0, c0.y);
        float espera = bum + volta + dura;
        for (int i = 0; i < 54; i++) {
            Vector3f d = solto(dado);
            d.y = Math.abs(d.y) * .8f + .03f;
            Vector3f a = new Vector3f(d).mul(9 + 17 * dado.f()).add(meio);
            puxa.poe(a, d, 2.8f * (.6f + dado.f()), espera - .5f + .75f * dado.f(), .22f + .2f * dado.f(), .5f + .3f * dado.f(), .10f + .12f * dado.f());
        }
        solta(n(150), bum, r1, .7f);
        solta(n(260), bum + bum2, r2, 1.1f);
    }

    private void solta(int n, float t0, float r, float vive) {
        for (int i = 0; i < n; i++) {
            Vector3f d = solto(dado);
            d.y = Math.abs(d.y);
            Vector3f p = new Vector3f(d).mul(r * .5f * dado.f()).add(c0);
            brasa.poe(p, d.mul(r * (1 + 1.8f * dado.f())).add(0, 8 * dado.f(), 0), t0 + .1f + .15f * dado.f(), vive + 1.4f * dado.f(), .10f + .38f * dado.f() * dado.f(), 3);
        }
    }

    // What the second explosion throws of the ground it opens.
    @Override
    void bloco(BlockPos p, BlockState era) {
        float q = bum < 0 ? -1 : t - bum - bum2;
        if (q < -.1f || q > .9f || voo.quantas() >= n(VOAM) || !era.canOcclude() || dado.f() > .03f) {
            return;
        }
        Vector3f r = rel(Vec3.atCenterOf(p)), d = new Vector3f(r).sub(c0.x, c0.y - 9, c0.z);
        if (Math.hypot(d.x, d.z) > buraco + 4) {
            return;
        }
        d.y = Math.abs(d.y) + 3;
        voo.poe(ancora, era, r, d.normalize(17 + 20 * dado.f()).add(0, 6 + 8 * dado.f(), 0), t + .06f * dado.f(), dado.f() < .45f ? 1 : .35f + .45f * dado.f());
    }

    // ---------- the frame ----------

    @Override
    float fim() {
        return bum < 0 ? t + 5 : bum + bum2 + 5;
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
        return bum < 0 && bola == null ? ancora : mundo(bum < 0 ? c : c0);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        girou += dt * (impl < 0 && cheia < 0 ? 1.6f : 2.6f);
        voo.anda(ancora, t, dt);
    }

    @Override
    void quadro(double agora) {
        if (bola == null ? t > 1.5f : bum < 0 && t - sumiu > .4f && sumiu >= 0) {
            // it never came, or it went out with no burst
            corta(agora);
        }
        if (bola != null && bum < 0) {
            bola.em(agora * 20);
            if (bola.viva()) {
                c = rel(bola.pos());
                raio = bola.raio();
                rumo = bola.vel().lengthSqr() < .01 ? rumo : bola.vel().normalize().toVector3f();
                maior = Math.max(maior, raio);
                lugar = new Matrix4f().translation(c);
                if (solta >= 0 && impl < 0 && cheia < 0 && raio < maior * .97f) {
                    impl = t;
                    for (int i = 0; i < 36; i++) {
                        Vector3f d = solto(dado);
                        d.y = Math.abs(d.y) * .8f + .03f;
                        entra.poe(new Vector3f(d).mul(5 + 9 * dado.f()), new Vector3f(d).mul(.2f), 2 * (.6f + dado.f()), t - .1f + .3f * dado.f(), .22f + .2f * dado.f(), .5f + .3f * dado.f(),
                                .06f + .12f * dado.f());
                    }
                }
            } else if (sumiu < 0) {
                sumiu = t;
            }
        }
        float pul = 1 + .05f * (float) Math.sin(t * 23) + .04f * (float) Math.sin(t * 37), r = raio * corta, im = impl < 0 ? 0 : su((t - impl) / .3f) * (bum < 0 ? 1 : 0);
        volLiga = false;
        if (bum < 0) {
            v.set("uBola", c.x, c.y, c.z).set("uBr", Math.max(.12f, r)).set("uAlc", r < .2f ? 2.6f : 6 + r * 2.6f)
                    .set("uLuz", bola == null ? 0 : (r < .2f ? .9f * su(t / .3f) : 2.6f) * pul * (impl >= 0 && cheia < 0 ? 1.6f : 1) * corta);
            v.set("uDark", su(t / 1.3f) * mx(.62f, .95f, im)).set("uFogoC", 0).set("uEstr", 0).set("uOndaF", 0).set("uBrasa", 0).set("uTorrD", 0, 0, 0, 0);
            aro(c.x, c.z, 16 * im, .9f * im);
            if (impl >= 0 && cheia < 0) {
                Tinta.dobra(mundo(c), 10, .5 * su((t - impl) / .15f), 3, .1);
            }
            return;
        }
        float q1 = t - bum, q2 = q1 - bum2, q3 = q1 - volta, vo = q2 < 0 ? su(q3 / .8f) : 0;
        boolean de2 = q2 >= 0, atras = q3 > 0 && !de2;
        // how old the explosion is: it goes, stops, walks back, and the second one starts from nothing
        float ida = Math.min(3, volta), id = q1 < ida ? q1 : q3 < 0 ? ida : q3 < dura ? ida * (float) Math.pow(1 - q3 / dura, 1.25) : de2 ? q2 : -1;
        if (id >= 0) {
            volLiga = q2 < 4.8f;
            float R = de2 ? r2 : r1;
            v.set("uCe", c0.x, c0.y, c0.z, R).set("uKe", id + .02f, de2 ? su((q2 - 2) / 2.8f) * .98f : 0, 0, de2 ? .05f : 0).set("uVS", c0.x, c0.y + R * .5f, c0.z, R * (1.32f + .35f * su(id / 2)))
                    .set("uPiso", c0.y - (de2 ? 11 : 6));
            v.set("uBola", c0.x, c0.y + 13 + 8 * su(id / 2), c0.z).set("uBr", 11).set("uAlc", de2 ? 44 : 34)
                    .set("uLuz", 3 * exp(-Math.max(0, id - .5f) * .75f) * (1 - .35f * su(id / 3)) * pul * (1 - su((q2 - 3.6f) / 1.4f)));
        } else {
            v.set("uBola", meio.x, meio.y, meio.z).set("uBr", 1).set("uAlc", 16).set("uLuz", 1.8f * pul);
        }
        float vivo = su(t / 1.3f) * (1 - su((q2 - 2.6f) / 2.2f)), fo = de2 ? exp(-Math.max(0, q2 - .7f) * .9f) : .8f * exp(-Math.max(0, q1 - .4f) * .9f) * (1 - vo);
        v.set("uDark", vivo * mx(.62f, .95f, Math.max(vo, su(q1 / .2f) * .6f))).set("uFogoC", .9f * fo).set("uEstr", vo * .6f);
        aro(c0.x, c0.z, de2 ? 30 + 150 * eo(q2 / 2.4f, 2) : atras ? mx(120, 14, su(q3 / 1.7f)) : 16 + 104 * eo(q1 / 2.2f, 2), .9f * Math.max(fo, vo));
        float onda = de2 ? q2 : q3 < 0 ? q1 : -1;
        v.set("uOnda", onda > 0 ? onda * 55 : atras ? 60 * (1 - q3 / 1.8f) : -1).set("uOndaF", onda > 0 ? 1.1f * exp(-onda * 1.7f) : atras ? .5f : 0)
                .set("uBrasa", de2 ? exp(-Math.max(0, q2 - 1.4f) * .5f) * (1 - su((q2 - 3.8f) / 1.2f)) : 0);
        if (q1 < .8f || de2 && q2 < .6f) {
            torra.roda(c0, Math.min(r1 * .95f, 60 * q1) + (de2 ? Math.min(r2 - r1, 60 * q2) : 0));
        }
        torra.poe(this, c0, de2 ? .9f * (1 - su((q2 - 1.6f) / 3)) : .8f * exp(-Math.max(0, q1 - .5f)), 9 * su(q1 / 1.5f), 1 - su((q2 - 3.7f) / 1.3f));
        if (atras) {
            Tinta.dobra(mundo(meio), 34, .35 * su(q3 / .6f), 1, 0);
        }
        float qd = de2 ? q2 : q1;
        if (qd < .7f) {
            Tinta.dobra(mundo(c0).add(0, 6, 0), de2 ? 74 : 56, .7 * (1 - qd / .7), 2, eo(qd / .7f, 2) * .95);
        }
    }

    @Override
    boolean blocos(Vec3 cam) {
        voo.desenha(ancora, cam, t);
        return voo.quantas() > 0;
    }

    @Override
    void malhas() {
        solidas = true;
        if (bum < 0) {
            boolean anda = solta >= 0 && impl < 0 && cheia < 0;
            sol.desenha(this, c, raio * corta * (1 + .06f * (float) Math.sin(t * 27) * (cheia < 0 ? 1 : 0)), rumo, anda ? Math.min(.9f, (t - solta) * 5) : 0, .21f, girou, 0, 1, 0, true);
            fagulha.desenha(this, t, lugar, new Vector3f(), solta >= 0 ? solta : cortado() ? tc : -1);
            entra.desenha(this, t, lugar, new Vector3f(), cheia);
            return;
        }
        float q1 = t - bum, q2 = q1 - bum2, qe = q1 - volta - dura;
        if (qe > -.12f && q2 < .04f) {
            float w = cl((qe + .12f) / .15f, 0, 1);
            sol.desenha(this, meio, (1.5f - .9f * su(qe / .5f)) * w * (1 + .12f * (float) Math.sin(t * 60)), null, 0, .21f, girou * 3, .5f, 1, 0, true);
        }
        puxa.desenha(this, t, Fogo.MUNDO, meio, -1);
        if (q1 < volta || q2 > 0) {
            brasa.desenha(this, t, Fogo.MUNDO, -1);
        }
    }

    @Override
    void livra() {
        super.livra();
        sol.livra();
        fagulha.livra();
        entra.livra();
        puxa.livra();
        brasa.livra();
    }

    @Override
    void camera(Lente l, float n) {
        float q1 = bum < 0 ? -1 : t - bum, q2 = bum < 0 ? -1 : q1 - bum2, ini = impl >= 0 ? impl : cheia;
        float carga = lento(t / 1.1f) * (solta < 0 ? 1 : 1 - lento((t - solta) / .5f)), g = ini < 0 ? 0 : lento((t - ini) / 1.3f), vai = solta < 0 ? 0 : lento((t - solta) / 1.2f) * (1 - g);
        float s = bum < 0 ? 0 : lento((q1 - volta) / 1.3f) * (1 - su(q2 / .18f)), fim = bum < 0 ? 0 : lento((q2 - 2.6f) / 2), w = 1 - .7f * fim, tr = tranco(q1, 2.2f) * .8f + tranco(q2, 2.2f) * 1.25f;
        l.d = 4 + n * (-1.5f * carga - .5f * vai + 4.4f * g * w - 2.6f * s + 2.6f * tr);
        l.lado = .95f + n * (-.15f * carga + .7f * g * w);
        l.alto = .15f + n * (-.35f * carga - .9f * g * (1 - s) * w * (q2 < 0 ? 1 : .4f) + .5f * s);
        // it only looks up once the ball is out of his hands for good: before that he is still aiming it
        l.sobe = bum < 0 ? 0 : 11 * n * lento(q1 / .9f) * (1 - .75f * s) * w;
        l.orb = .04f;
        l.fov = 70 + n * (-9 * carga - 4 * vai + 7 * g * w - 13 * s + 11 * tr);
    }
}
