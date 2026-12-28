// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.Pedra;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Madara's Meteoro and Meteoro Duplo (forja/ults-camera/site/golpes/madara.js): the sky catches fire and opens where the rock
// goes through the clouds, its shadow grows on the ground, and the blast is a mushroom of smoke with the fire inside. The
// rocks are the server's (MeteorRenderer keeps when each one falls), so a clash or a shockwave holds these too.
final class AtoMeteoro extends UltAto {
    private static final float CHAMA = INI + 1;
    private static final int FAGULHAS = 150;
    private static Mesh rocha, casca, prato;

    private static final class Bloco {
        Pedra p;
        Vector3f s, e;
        float cai, tb = -1, idade, passa;
        // when it landed and when something erased it, in this attack's time
        float caiu = -1, sumiu = -1;
        float[][] fag;
    }

    private final List<Bloco> pedras = new ArrayList<>();
    private final boolean duplo;
    private Vector3f alvo = new Vector3f();
    private Vector3f dir = new Vector3f(0, -1, 0);
    private Mesh fagulhas;
    private float[] matrizes, vidas;

    AtoMeteoro(int dono, Vec3 onde, double agora, String skill) {
        super("meteoro", dono, onde, agora);
        duplo = skill.startsWith("madara.meteoro_duplo");
        bloom = .34f;
        v.set("uAmb", .74f, .42f, .33f).set("uFogE", .86f, .4f, .2f).set("uDes", .25f).set("uCorL", 1, .5f, .2f).set("uOndaC", 1, .5f, .18f)
                .set("uQ1", .5f, .09f, .02f).set("uQ2", 1.1f, .55f, .16f).set("uFog", 108, 156).set("uPiso", -20);
    }

    // False when this rock is of another throw.
    boolean recebe(Pedra p, double agora) {
        if (cortado() || pedras.size() >= (duplo ? 2 : 1)) {
            return false;
        }
        Vector3f c = rel(p.chao());
        if (pedras.isEmpty()) {
            Vector3f d = rel(p.inicio());
            if (d.distance(pes()) > 420) {
                return false;
            }
            alvo = c;
            dir = rel(p.fim()).sub(d).normalize();
            acerta(agora, CHAMA + (float) p.idade(UltCena.parcial()) / 20);
        } else if (c.distance(alvo) > 6) {
            return false;
        }
        Bloco b = new Bloco();
        b.p = p;
        b.s = rel(p.inicio());
        b.e = rel(p.fim());
        b.cai = p.ticks() / 20f;
        UltGl.Sorte r = new UltGl.Sorte(12 + pedras.size());
        b.fag = new float[FAGULHAS][];
        for (int i = 0; i < FAGULHAS; i++) {
            double a = r.d() * 6.283, w = 9 + r.d() * 26, s = .12 + Math.pow(r.d(), 3) * .5;
            b.fag[i] = new float[] {(float) (Math.cos(a) * w), 8 + r.f() * 30, (float) (Math.sin(a) * w), 1 + r.f() * 2.4f, (float) s, r.f() * 6, r.f() * 6, 13 + r.f() * 8};
        }
        pedras.add(b);
        return true;
    }

    private Vector3f onde(Bloco b, float idade) {
        float k = cl(idade / b.cai, 0, 1), ac = b.p.acelera();
        return new Vector3f(b.s).lerp(b.e, k * (1 - ac) + k * k * ac);
    }

    private Vector3f agora(Bloco b) {
        Vec3 m = b.p.empurrada(UltCena.parcial());
        return onde(b, b.idade).add((float) m.x, (float) m.y, (float) m.z);
    }

    private void conta() {
        for (Bloco b : pedras) {
            if (b.caiu >= 0) {
                b.tb = t - b.caiu;
                continue;
            }
            if (b.sumiu >= 0) {
                continue;
            }
            b.idade = (float) b.p.idade(UltCena.parcial()) / 20;
            b.tb = b.idade - b.cai;
            if (b.tb >= 0) {
                b.caiu = t - b.tb;
            } else if (!b.p.viva()) {
                b.sumiu = t;
                b.tb = -1;
            }
        }
    }

    private boolean noAr(Bloco b) {
        return b.sumiu < 0 && b.idade > 0 && b.tb < .04f;
    }

    // The second one is still to be thrown.
    private boolean falta() {
        return duplo && pedras.size() == 1 && pedras.get(0).idade < 2.6f && pedras.get(0).sumiu < 0;
    }

    // Seconds since the last one landed (less than zero: still to come).
    private float ultimo() {
        if (pedras.isEmpty()) {
            return t - CHAMA - 3.5f;
        }
        Bloco b = pedras.get(pedras.size() - 1);
        return b.sumiu >= 0 ? pedras.get(0).tb : falta() ? b.tb - 2 : b.tb;
    }

    private float primeiro() {
        return pedras.isEmpty() ? t - CHAMA - 3.5f : pedras.get(0).tb;
    }

    @Override
    float fim() {
        return pedras.isEmpty() ? CHAMA + 20 : t - ultimo() + 6.6f;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("madara.meteoro");
    }

    @Override
    boolean cobre(String skill) {
        return skill.startsWith("madara.meteoro");
    }

    @Override
    void poseCortou(double agora) {
        if (pedras.isEmpty()) {
            corta(agora);
        }
    }

    @Override
    Vec3 centro() {
        return ancora.add(alvo.x, alvo.y, alvo.z);
    }

    @Override
    void quadro(double agora) {
        conta();
        if (pedras.isEmpty() ? t > CHAMA + .8f : pedras.stream().allMatch(b -> b.sumiu >= 0) && !falta()) {
            corta(agora);
        }
        float bu = ultimo(), fim = su((bu - 1.6f) / 3.6f), a = su((tc - CHAMA + .5f) / 1.9f) * cc;
        v.set("uDark", .9f * a * (1 - fim)).set("uImp", alvo.x, alvo.y, alvo.z).set("uMd", dir.x, dir.y, dir.z).set("uSombD", dir.x, dir.y, dir.z);
        float[] m = new float[8], e = new float[8], ca = new float[2], tb = {-1, -1}, re = {20, 20};
        Bloco perto = null, mU = null;
        for (int i = 0; i < pedras.size(); i++) {
            Bloco b = pedras.get(i);
            Vector3f p = agora(b);
            put(m, i, p, b.p.raio());
            ca[i] = b.idade > 0 ? su(b.idade / .5f) * (1 - su(b.tb / .7f)) * (b.sumiu >= 0 ? 1 - su((t - b.sumiu) / .6f) : 1) : 0;
            if (noAr(b) && perto == null) {
                perto = b;
            }
            if (b.caiu >= 0) {
                mU = b;
                tb[i] = b.tb;
            }
            put(e, i, new Vector3f(alvo).sub(0, b.p.fundo() * .35f * su(b.tb / .4f), 0), 0);
            re[i] = b.p.cratera() * 1.4f;
        }
        v.set("uM", m).set("uE", e).set("uCa", ca).set("uTb", tb).set("uRE", re);

        // light: the rock's own, stronger as it nears, then the blast's
        float luz = 0, sombra = 0;
        Vector3f pp = perto == null ? null : agora(perto);
        float kp = perto == null ? 0 : cl(perto.idade / perto.cai, 0, 1);
        if (perto != null) {
            v.set("uBola", pp.x, pp.y, pp.z).set("uBr", perto.p.raio()).set("uAlc", 34 + perto.p.raio()).set("uSomb", pp.x, pp.y, pp.z, perto.p.raio() * 1.12f);
            luz = (.25f + 1.15f * kp * kp) * su(perto.idade / .6f);
            sombra = su((perto.idade - .2f) / 1) * (.35f + .65f * kp);
        }
        for (Bloco b : pedras) {
            if (b.tb > 0 && !(perto != null && b.tb > 1.2f)) {
                float f = 2.1f * exp(-b.tb * .8f) * (1 - su((b.tb - 3.4f) / 2));
                if (f > luz || perto == null) {
                    luz = Math.max(luz, f);
                    v.set("uBola", alvo.x, alvo.y + 4 + 15 * su(b.tb / .8f), alvo.z).set("uBr", b.p.raio() * .8f).set("uAlc", 36);
                }
                sombra *= 1 - exp(-b.tb * 2);
            }
        }
        v.set("uLuz", luz * cc).set("uSombF", sombra);

        // the ground: embers in the hole, the wave running out
        float ub = mU == null ? -1 : mU.tb, onda = mU == null ? 1 : mU.p.onda();
        v.set("uR", mU == null ? 15 : mU.p.cratera()).set("uBrasa", ub > 0 ? exp(-Math.max(0, ub - 1) * .3f) * (1 - .4f * su((ub - 3) / 3)) : 0)
                .set("uOnda", ub > 0 ? 3 + 40 * ub : -1).set("uOndaF", ub > 0 ? 1.1f * (1 - su((3 + 40 * ub) / onda - .15f)) : 0)
                .set("uVento", ub > 0 ? 1.6f * exp(-ub) : .5f * kp * kp);

        // the hole it opens in the clouds
        float nuvem = Math.min(v.get("uNuvem") == 0 ? 96 : v.get("uNuvem"), 300);
        Bloco fura = null;
        for (Bloco b : pedras) {
            b.passa = passagem(b, nuvem);
            if (fura == null || b.idade > b.passa || b.tb > 0) {
                fura = b;
            }
        }
        if (fura != null) {
            float q = (fura.tb > 0 ? fura.cai + fura.tb : fura.idade) - fura.passa;
            Vector3f f = onde(fura, fura.passa);
            v.set("uFuro", f.x, f.z, q > -.15f ? fura.p.raio() * 1.1f + (q + .15f) * 11 : 0, q > 0 ? exp(-q * .7f) : 0);
        } else {
            v.set("uFuro", 0, 0, 0, 0);
        }
        v.set("uFogo", perto != null ? 1 : Math.max(0, 1 - Math.max(0, ub) * .3f));

        // the ball that holds the smoke, so the rest of the screen costs nothing
        Bloco cauda = perto;
        for (Bloco b : pedras) {
            if (cauda == null && b.sumiu >= 0 && t - b.sumiu < .6f) {
                cauda = b;
            }
        }
        boolean fumaca = mU != null && mU.tb < 7.6f || mU != null && bu < 0;
        volLiga = cauda != null || fumaca;
        ganhoVol = mx(1, .75f, noite);
        if (volLiga) {
            float R = mU == null ? 20 : mU.p.cratera() * 1.4f;
            if (cauda != null) {
                float r = cauda.p.raio();
                Vector3f c = agora(cauda).sub(new Vector3f(dir).mul(r * 6));
                if (mU != null && mU.tb < 8) {
                    Vector3f q = new Vector3f(alvo).add(0, 10, 0), meio = new Vector3f(c).add(q).mul(.5f);
                    v.set("uVS", meio.x, meio.y, meio.z, c.distance(q) / 2 + 95);
                    passos = 100;
                } else {
                    v.set("uVS", c.x, c.y, c.z, r * 7.6f);
                    passos = 64;
                }
            } else {
                v.set("uVS", alvo.x, alvo.y + 12, alvo.z, R * 3);
                passos = 72;
            }
            v.set("uPiso", alvo.y - 20);
        }
    }

    private static void put(float[] a, int i, Vector3f p, float w) {
        a[i * 4] = p.x;
        a[i * 4 + 1] = p.y;
        a[i * 4 + 2] = p.z;
        a[i * 4 + 3] = w;
    }

    private float passagem(Bloco b, float y) {
        float a = 0, z = b.cai;
        for (int i = 0; i < 14; i++) {
            float h = (a + z) / 2;
            if (onde(b, h).y > y) {
                a = h;
            } else {
                z = h;
            }
        }
        return a;
    }

    @Override
    void malhas() {
        if (rocha == null) {
            rocha = UltGl.ball(14, true);
            casca = UltGl.sphere(48, 32);
            prato = UltGl.disk(96);
        }
        Bloco cai = null;
        for (Bloco b : pedras) {
            if (!noAr(b)) {
                continue;
            }
            if (cai == null) {
                cai = b;
            }
            Vector3f p = agora(b), eixo = new Vector3f(dir).cross(0, 1, 0);
            if (eixo.lengthSquared() < 1.0e-5f) {
                eixo.set(1, 0, 0);
            }
            float r = b.p.raio();
            Vals own = new Vals().set("uP", p.x, p.y, p.z, r).set("uAp", 1)
                    .mat("modelMatrix", new Matrix4f().translation(p).rotate((float) Math.toRadians(b.idade * 40), eixo.normalize()).scale(r));
            desenha("pedra", rocha, 0, UltGl.SOLIDA, own);
            own.mat("modelMatrix", lugar(p, r * 1.22f));
            desenha("halo", casca, 0, UltGl.SOMA, own);
            solidas = true;
        }
        if (cai != null) {
            float k = cl(cai.idade / cai.cai, 0, 1), pisca = -cai.tb < 1 ? ((int) (t * 20 / 3) % 2 != 0 ? 1 : .4f) : 1;
            float forca = (.06f + .3f * k) * pisca * su(cai.idade / .4f);
            desenha("disco", prato, 0, UltGl.ALFA, new Vals().set("uAp", forca).mat("modelMatrix", lugar(new Vector3f(alvo).add(0, .08f, 0), cai.p.dano())));
        }
        faiscas();
    }

    // Lumps of burning rock thrown out of the hole.
    private void faiscas() {
        int n = 0;
        for (Bloco b : pedras) {
            if (b.tb <= .03f || b.tb > 3.5f) {
                continue;
            }
            if (fagulhas == null) {
                matrizes = new float[FAGULHAS * 2 * 16];
                vidas = new float[FAGULHAS * 2 * 4];
                fagulhas = UltGl.cube().each(3, 4, vidas).each(8, 16, matrizes);
            }
            float q = b.tb - .03f, dr = (1 - exp(-q * .5f)) * 2;
            Matrix4f m = new Matrix4f();
            for (float[] f : b.fag) {
                float k = q / f[3];
                if (k >= 1) {
                    continue;
                }
                m.translation(alvo.x + f[0] * dr, alvo.y + Math.max(-8, 2 + f[1] * dr - f[7] * .3f * q * q), alvo.z + f[2] * dr)
                        .rotateX(f[5] + q * 5).rotateY(f[6] + q * 4).scale(f[4] * (1 - k * .6f)).get(matrizes, n * 16);
                vidas[n * 4] = 1 - k;
                n++;
            }
        }
        if (n > 0) {
            fagulhas.change(3, n * 4);
            fagulhas.change(8, n * 16);
            desenha("fagulha", fagulhas, n, UltGl.SOLIDA, null);
            solidas = true;
        }
    }

    @Override
    void livra() {
        if (fagulhas != null) {
            fagulhas.free();
            fagulhas = null;
        }
    }

    // ---------- the light camera ----------

    // How far up the rock is over what the camera already sees.
    private float sobe(Bloco b) {
        Entity e = entidade();
        if (e == null) {
            return 0;
        }
        Vector3f p = agora(b).sub(pes());
        Vector3f fr = new Vector3f(alvo).sub(pes());
        fr.y = 0;
        if (fr.lengthSquared() < 1) {
            return 0;
        }
        fr.normalize();
        Vec3 olha = Vec3.directionFromRotation(0, e.getViewYRot(UltCena.parcial()));
        // only while they look that way: whoever turns round to fight keeps a level camera
        float vira = su(((float) (olha.x * fr.x + olha.z * fr.z) + .1f) / .8f);
        float d = (float) Math.hypot(p.x, p.z), at = p.x * fr.x + p.z * fr.z;
        return vira * (at < 4 ? 35 : cl((float) Math.toDegrees(Math.atan2(p.y - 4, d)) - 22, 0, 35));
    }

    @Override
    void camera(Lente c, float n) {
        conta();
        float b1 = primeiro(), bu = ultimo();
        float a = n * lento((t - CHAMA + .35f) / 1.5f), fim = n * lento((b1 - .05f) / 1.7f), volta = n * lento((bu - 3.9f) / 2.2f), s = 0, tranco = 0;
        if (!pedras.isEmpty()) {
            s = sobe(pedras.get(0)) * (1 - lento(b1 / .7f));
            if (pedras.size() > 1) {
                s = Math.max(s, sobe(pedras.get(1)) * lento((b1 + .1f) / 1.1f)) * (1 - lento(bu / .7f));
            }
        }
        for (Bloco b : pedras) {
            tranco += b.tb > 0 ? exp(-b.tb * 2.4f) * su(b.tb / .07f) : 0;
        }
        float fica = 1 - volta;
        c.d = 4 + a * 4.2f * fica + fim * 7.5f * fica;
        c.lado = .95f + a * .65f * fica;
        c.alto = .15f - a * .3f * (1 - fim) + 6 * fim * fica;
        c.sobe = s * a + 7 * fim * fica;
        c.orb = .04f;
        c.fov = 70 + 15 * a * fica + 9 * n * tranco;
    }
}
