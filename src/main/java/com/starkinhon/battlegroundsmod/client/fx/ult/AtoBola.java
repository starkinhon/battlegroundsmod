// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.AttackClock;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Madara's Great Fireball (Shift + Z) as in the approved preview (forja/madara-remake/site/golpes/bola.js): a sun of painted
// flames turning over his head that pulls fire from the air, stretches a tail as it flies and bursts into a low roll of fire.
// The server says when it starts to grow, when it goes and where it bursts (KatonBallRenderer.update); the rest is the page's.
final class AtoBola extends AtoMadara {
    private static final float CHEIA = 6.5f, APA = 3.4f;

    // the ball's number on the server, -1 until it is born
    int bola = -1;
    private final UltGl.Sorte dado = new UltGl.Sorte(88);
    private final Fogo.Fios sol = new Fogo.Fios(11, 0, true), rasto = new Fogo.Fios(12, 0, false), estoura = new Fogo.Fios(13, 0, false);
    private final Fogo.Brasas brasas = new Fogo.Brasas(4, .7f), voa = new Fogo.Brasas(6, .7f);
    private final AttackClock relogio = new AttackClock();
    // this scene's time when it started to grow, went and burst, -1 until then
    private float nasce = -1, saiu = -1, bateu = -1;
    private double saiuTicks;
    private float acima = 1, menor = 1.2f, maior = CHEIA, cresce = 4, raio = 1.2f, passos;
    private Vec3 vel = Vec3.ZERO, de = Vec3.ZERO;
    private int ticks;
    private Vector3f c = new Vector3f(), rumo = new Vector3f(0, 1, 0), corre = new Vector3f(), base = new Vector3f();
    private Matrix4f lugar = new Matrix4f();

    AtoBola(int dono, Vec3 pes, double agora) {
        super("bola", dono, pes, agora);
        bloom = .18f;
        c = rel(pes).add(0, 4, 0);
    }

    // ---------- the server ----------

    void cresce(int id, float acima, float menor, float maior, int ticks, double agora) {
        tempo(agora);
        bola = id;
        nasce = t;
        this.acima = acima;
        this.menor = raio = menor;
        this.maior = maior;
        cresce = ticks / 20f;
        // in the ball's own place (its foot at 0): the fire of the air round it goes in, in a curve
        for (int i = 0; i < 74; i++) {
            float u = i / 74f, q = -.1f + u * (cresce - .3f), r = raio(q + .4f);
            Vector3f d = solto(dado);
            d.y = d.y * .8f - .1f;
            sol.poe(new Vector3f(d).mul(r * (1.32f + .6f * dado.f())).add(0, raio(q), 0), new Vector3f(d).mul(r * .85f), 3 + 2.4f * dado.f(), q, .6f + .45f * dado.f(), .45f + .35f * dado.f(),
                    r * (.020f + .034f * dado.f()));
        }
        for (int i = 0; i < 130; i++) {
            float q = cresce * dado.f(), r = raio(q);
            Vector3f d = solto(dado);
            brasas.poe(new Vector3f(d).mul(r * 1.05f).add(0, r, 0), new Vector3f(d).mul(1.6f).add(-d.z * 3, 1.5f, d.x * 3), q, .7f + dado.f(), .025f + .07f * dado.f() * dado.f(), 1);
        }
    }

    void lanca(int id, Vec3 pos, Vec3 vel, float raio, int ticks, double agora) {
        tempo(agora);
        bola = id;
        if (nasce < 0) {
            nasce = t - cresce;
        }
        saiu = t;
        saiuTicks = agora * 20;
        this.raio = raio;
        this.vel = vel;
        this.ticks = ticks;
        de = pos;
        c = rel(pos);
        // what it leaves in the air, as far as it may go
        float voo = ticks / 20f, k = raio / CHEIA;
        Vector3f volta = vel.scale(-1).normalize().toVector3f();
        int n = Math.round(voo * 35);
        for (int i = 0; i < n; i++) {
            float q = .06f + voo * (i + dado.f()) / n;
            Vector3f d = solto(dado), p = rel(pos.add(vel.scale(q * 20))).add(new Vector3f(d).mul(raio * (.75f + .3f * dado.f())));
            rasto.poe(p, new Vector3f(p).add(new Vector3f(volta).mul((4 + 6 * dado.f()) * k)).add(new Vector3f(d).mul(1.5f * dado.f() * k)).add(0, 1 + dado.f(), 0), (dado.f() - .5f) * 3, q,
                    .3f + .4f * dado.f(), .6f + .3f * dado.f(), (.20f + .42f * dado.f()) * k);
        }
        Tinta.treme(pos, .13, 7);
    }

    void explode(Vec3 pos, float raio, double agora) {
        if (bateu >= 0) {
            return;
        }
        tempo(agora);
        this.raio = raio;
        bateu = t;
        c = rel(pos);
        float chao = UltCena.chao(ancora, c.x, c.z, c.y - raio * .6f), k = raio / CHEIA, re = raio * 2.4f;
        // on the ground it rolls over it; up in the air it opens round where it hit
        boolean noChao = Math.abs(c.y - chao) < raio + 2.5f;
        base = new Vector3f(c.x, noChao ? chao : c.y - re * .3f, c.z);
        if (noChao) {
            torra = new Torra(ancora, base, base.y);
        }
        // the last locks leave the roll as it tears
        for (int i = 0; i < 30; i++) {
            float a = dado.f() * 6.283f, r = re * (.55f + .5f * dado.f()), ca = (float) Math.cos(a), sa = (float) Math.sin(a), l = (3 + 4 * dado.f()) * k;
            Vector3f p = new Vector3f(base).add(ca * r, (.5f + 3 * dado.f()) * k, sa * r);
            estoura.poe(p, new Vector3f(p).add(ca * l, (3 + 7 * dado.f()) * k, sa * l), (dado.f() - .5f) * 3, .3f + 1.2f * dado.f(), .6f + .6f * dado.f(), .6f + .3f * dado.f(), (.35f + .75f * dado.f()) * k);
        }
        for (int i = 0; i < 52; i++) {
            float u = i / 52f, a = dado.f() * 6.283f, r = re * (float) Math.sqrt(dado.d()) * (.95f - .4f * u), ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            Vector3f p = new Vector3f(base).add(ca * r, (1 + (6.5f * (1 - r / re) + 2) * dado.f() + 2 * u) * k, sa * r);
            estoura.poe(p, new Vector3f(p).add((ca * 1.4f + dado.f() - .5f) * k, (3 + 3.5f * dado.f()) * (1 - .4f * u) * k, sa * 1.4f * k), (dado.f() - .5f) * 2.4f, 1.1f + 1.75f * u, .6f + .6f * dado.f(),
                    .6f + .3f * dado.f(), (.28f + .55f * dado.f()) * (1 - .5f * u) * k);
        }
        if (noChao) {
            // low flames round the crater, smaller and further apart with time
            for (int i = 0; i < 90; i++) {
                float u = i / 90f, a = dado.f() * 6.283f, r = raio * 1.32f + (re - raio * 1.38f) * dado.f(), x = base.x + (float) Math.cos(a) * r, z = base.z + (float) Math.sin(a) * r;
                float y = UltCena.chao(ancora, x, z, base.y);
                if (Math.abs(y - base.y) > 8) {
                    continue;
                }
                Vector3f p = new Vector3f(x, y - .15f, z);
                estoura.poe(p, new Vector3f(p).add((dado.f() - .5f) * .9f, (.7f + 2.1f * dado.f() * dado.f()) * (1 - .65f * u), (dado.f() - .5f) * .9f), (dado.f() - .5f) * 2,
                        1.3f + 2.5f * (float) Math.pow(u, 1.3), .55f + .6f * dado.f(), .95f, (.16f + .26f * dado.f()) * (1 - .55f * u));
            }
        }
        for (int i = 0; i < 200; i++) {
            Vector3f d = solto(dado);
            d.y = Math.abs(d.y);
            voa.poe(new Vector3f(d).mul(5 * dado.f() * k).add(base).add(0, 2 * k, 0), d.mul((14 + 30 * dado.f()) * k).add(0, 8 * dado.f() * k, 0), .08f * dado.f(), .9f + 1.6f * dado.f(),
                    .06f + .22f * dado.f() * dado.f(), 2);
        }
    }

    // It went out with no burst (he was stopped, or something erased it).
    void some(double agora) {
        if (bateu < 0) {
            corta(agora);
        }
    }

    // ---------- the frame ----------

    private float raio(float q) {
        return mx(menor, maior, su(q / cresce));
    }

    @Override
    void poseCortou(double agora) {
        if (nasce < 0) {
            corta(agora);
        }
    }

    @Override
    float fim() {
        return bateu >= 0 ? bateu + 5 : t + 5;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("madara.katon_gigante");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("madara.katon_gigante");
    }

    @Override
    Vec3 centro() {
        return mundo(c);
    }

    @Override
    void quadro(double agora) {
        if (nasce < 0 && t > 3) {
            corta(agora);
        }
        Entity e = entidade();
        float q = bateu < 0 ? -1 : t - bateu, g = nasce < 0 ? -1 : t - nasce, voo = 0;
        if (nasce >= 0 && saiu < 0 && !cortado()) {
            if (e == null) {
                corta(agora);
            } else {
                raio = raio(g);
                Vector3f pe = rel(e.getEyePosition(UltCena.parcial())).add(0, acima, 0);
                c = new Vector3f(pe).add(0, raio, 0);
                lugar = new Matrix4f().translation(pe);
            }
        } else if (saiu >= 0 && bateu < 0 && !cortado()) {
            double idade = relogio.age(agora * 20 - saiuTicks, a -> de.add(vel.scale(Math.min(a, ticks))));
            voo = (float) idade / 20;
            c = rel(de.add(vel.scale(Math.min(idade, ticks))).add(relogio.moved(UltCena.parcial())));
            if (relogio.dead() || !relogio.clashing() && idade > ticks + 6) {
                corta(agora);
            }
        }
        passos = voo;
        float v1 = saiu < 0 ? 0 : su((t - saiu) / .5f), n = nasce < 0 ? 0 : su(g / .5f), pul = 1 + .05f * (float) Math.sin(t * 21) + .04f * (float) Math.sin(t * 33.3), k = raio / CHEIA;
        rumo = new Vector3f(0, 1, 0);
        if (saiu >= 0) {
            rumo.lerp(vel.scale(-1).normalize().toVector3f(), v1).normalize();
        }
        // how far the drawing of the flame has run: a sum of steps, so a change of pace is never a jump
        corre.add(new Vector3f(rumo).mul((.75f + 1.1f * (saiu < 0 ? 0 : su((t - saiu) / .7f))) * dt));
        v.set("uDark", 0);
        volLiga = false;
        if (q < 0) {
            poe("uBola", c);
            v.set("uBr", raio).set("uLuz", nasce < 0 ? 0 : (1.3f + 1.7f * su(g / 4)) * n * pul * corta).set("uAlc", 5 + raio * 2.6f).set("uOndaF", 0).set("uBrasa", 0).set("uTorrD", 0, 0, 0, 0);
            volLiga = nasce >= 0 && th < .45f;
            if (volLiga) {
                float r = raio * n * (.4f + .6f * corta);
                v.set("uAnd", corre.x, corre.y, corre.z).set("uCe", c.x, c.y, c.z, r).set("uCt", rumo.x, rumo.y, rumo.z, 1.25f + v1).set("uKb", g, 0, 1.4f * (1 - corta), .05f)
                        .set("uVS", c.x + rumo.x * r * .7f * v1, c.y + rumo.y * r * (.15f + .7f * v1), c.z + rumo.z * r * .7f * v1, r * (1.5f + .9f * v1)).set("uPiso", c.y - 400);
            }
            if (nasce >= 0 && saiu < 0) {
                Tinta.dobra(mundo(c), raio * 1.9, .12 * n * pul, 1, 0);
            } else if (saiu >= 0 && t - saiu < .4f) {
                float s = (t - saiu) / .4f;
                Tinta.dobra(mundo(c), raio * 2.6, .6 * (1 - s), 2, eo(s, 2) * .9);
            }
            return;
        }
        v.set("uBola", base.x, base.y + 11 * k, base.z).set("uBr", 9 * k).set("uLuz", 3.2f * (1 - su((q - .7f) / 2.7f)) * pul).set("uAlc", 19 * k);
        poe("uImp", base);
        v.set("uR", raio * 1.3f).set("uOnda", q * 46).set("uOndaF", 1.1f * exp(-q * 4)).set("uBrasa", exp(-Math.max(0, q - 1) * .5f) * (1 - su((q - 3) / 2)));
        volLiga = q < APA;
        if (volLiga) {
            float cr = 1 - exp(-q * 7), rm = raio * 2.4f * 1.05f * cr * (1 + .06f * q) + 1, u = cl((q - .6f) / (APA - .6f), 0, 1);
            v.set("uCe", base.x, base.y - .6f, base.z, rm).set("uKb", q, 1, .78f * (float) Math.pow(u, .95) + .22f * (float) Math.pow(u, 7), .34f * exp(-q * 5) - .10f * su((q - .6f) / 1.2f))
                    .set("uVS", base.x, base.y + rm * .4f, base.z, rm * 1.42f).set("uPiso", base.y - 5 - raio);
        }
        if (torra != null) {
            float re = raio * 2.4f;
            if (q < .6f) {
                torra.roda(base, Math.min(re, 60 * q));
            }
            torra.poe(this, base, .9f * (1 - .6f * su((q - 1) / 2.4f)), 7 * k * su(q / 1.2f), 1 - su((q - 3.4f) / 1.4f));
        }
        if (q < .5f) {
            Tinta.dobra(mundo(base).add(0, 4 * k, 0), 30 * k, .6 * (1 - q / .5), 2, eo(q / .5f, 2));
        }
    }

    @Override
    void malhas() {
        solidas = true;
        float g = t - nasce, q = t - bateu;
        if (nasce >= 0) {
            float ate = saiu >= 0 ? saiu - nasce : cortado() ? tc - nasce : -1;
            if (bateu < 0 && saiu < 0 || g < cresce + .6f) {
                sol.desenha(this, g, lugar, lugar.invert(new Matrix4f()).transformPosition(new Vector3f(c)), ate);
            }
            brasas.desenha(this, g, lugar, ate);
        }
        if (saiu >= 0) {
            // held by a clash, what it already left goes on burning
            rasto.desenha(this, t - saiu, Fogo.MUNDO, null, bateu >= 0 ? bateu - saiu : cortado() ? tc - saiu : passos);
        }
        if (bateu >= 0) {
            estoura.desenha(this, q, Fogo.MUNDO, null, -1);
            voa.desenha(this, q, Fogo.MUNDO, -1);
        }
    }

    @Override
    void livra() {
        super.livra();
        sol.livra();
        rasto.livra();
        estoura.livra();
        brasas.livra();
        voa.livra();
    }

    @Override
    void camera(Lente l, float n) {
        if (nasce < 0) {
            return;
        }
        float a = n * lento((t - nasce) / 3.4f) * (saiu < 0 ? 1 : 1 - lento((t - saiu - .3f) / 1.6f));
        l.d = 4 + 10 * a;
        l.lado = .95f + 3.4f * a;
        l.alto = .15f + 1.2f * a;
        l.sobe = 11 * a;
        l.orb = .25f - .6f * a;
    }
}
