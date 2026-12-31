// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Cortina;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Losango;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Maos;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Solto;
import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Vidro;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.InoNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// V, Teatro Mental: a flower of light opens on the ground as far as it always reached, with a low curtain round it. Her hands, giant,
// hold everyone by strings; at the end they close and each mind turns to glass and bursts. No dome and no sky of its own.
final class AtoTeatro extends AtoIno {
    private static final float ABR = 16 * TK, FIO = ABR + 20 * TK, LUT = FIO + 18 * TK, PUX = LUT + 30 * TK, EST = PUX + 18 * TK, R = 20;
    // bodies with strings of their own on hands and head; the ones after only have the head's
    private static final int INTEIROS = 6, MAX = 14;
    // which hand and finger each string is tied to, three for each body (the page's)
    private static final int[][] DEDO = {{0, 0}, {0, 1}, {1, 1}, {0, 2}, {0, 3}, {0, 4}, {1, 2}, {1, 3}, {1, 0}, {1, 4}};

    private static final class Preso {
        int id;
        Vector3f cabeca, direita, esquerda;
        float solto = -1;
    }

    private final List<Preso> presos = new ArrayList<>();
    private final Losango losango = new Losango();
    private final Cortina cortina = new Cortina();
    private final Maos maos = new Maos();
    private final Fios fios = new Fios();
    private final Vidro vidro = new Vidro();
    private final Vector3f centro = new Vector3f();
    private boolean achou, estourou;
    private float est = -1;

    AtoTeatro(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(InoNet.TEATRO, dono, pos, dir, 5, agora);
        cena = "ino";
        bloom = .26f;
        InoPecas.esculpe();
        v.set("uMandC", pe.x, pe.z).set("uAlc", 11);
        centro.set(0, 0, 8.4f);
        peca(losango, losango::livra);
        peca(cortina, cortina::livra);
        peca(maos, maos::livra);
        peca(fios, fios::livra);
        peca(vidro, vidro::livra);
        for (int i = 0, n = n(90); i < n; i++) {
            float a = r.f() * 6.28f, d = 3 + 17 * (float) Math.sqrt(r.d());
            petalas.um(t, new Solto(new Vector3f(pe).add((float) Math.cos(a) * d, .1f + r.f(), sin(a) * d), new Vector3f((r.f() - .5f) * .8f, .5f + .8f * r.f(), (r.f() - .5f) * .8f),
                    INI + ABR + d / 20 * .7f + 2.6f * r.f(), 1.3f + 1.6f * r.f(), .10f + .08f * r.f(), .5f, -.05f, .7f, InoPecas.LIL[i % 4]));
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        switch (fase) {
            case 2 -> {
                Preso p = new Preso();
                p.id = (int) b;
                p.cabeca = rel(pos);
                if (presos.size() < MAX) {
                    presos.add(p);
                }
            }
            case 3 -> {
                for (Preso p : presos) {
                    if (p.id == (int) b && p.solto < 0) {
                        p.solto = t;
                    }
                }
            }
            case 4 -> {
                est = t;
                estourou = true;
                Vector3f meio = new Vector3f();
                int k = 0;
                for (Preso p : presos) {
                    if (quem(p.id) == null) {
                        continue;
                    }
                    meio.add(p.cabeca);
                    for (int i = 0, n = k < INTEIROS ? n(34) : 8; i < n; i++) {
                        Vector3f d = solto();
                        petalas.um(t, new Solto(new Vector3f(d).mul(.4f).add(p.cabeca), d.mul(2 + 6 * r.f()).add(0, 1.6f, 0), t + .03f * k, 1.3f + 1.2f * r.f(), .11f + .11f * r.f(), 1.7f, 1.8f, .8f, InoPecas.LIL[i % 4]));
                    }
                    caco(t + .03f * k, p.cabeca, k < INTEIROS ? 60 : 16);
                    k++;
                }
                if (k > 0) {
                    estala(meio.div(k), 0xCC9EFF, .34f, 3, .45f, 5);
                }
            }
            default -> {
            }
        }
    }

    // How far into the end it is (below 0: it has not burst).
    private float es() {
        return est < 0 ? -1 : t - est;
    }

    private float some() {
        return (est < 0 ? 1 : 1 - su((es() - .15f) / 1.1f)) * corta;
    }

    private float fecha() {
        return estourou ? 1 : su((s - PUX) / (EST - PUX));
    }

    @Override
    void quadro(double agora) {
        float q = s / ABR, ab = s - ABR, es = es(), fe = fecha(), fim = some();
        for (Preso p : presos) {
            Entity e = quem(p.id);
            if (e != null) {
                p.cabeca = meio(e);
                p.direita = mao(e, true);
                p.esquerda = mao(e, false);
            }
        }
        float raio = ab > 0 ? mx(.5f, R, sai(ab / (14 * TK))) : 0;
        v.set("uMand", raio, ab > 0 ? fim * (1 + 1.2f * (es > 0 ? exp(-es * 5) : 0)) : 0, R, s * .05f + .3f);
        if (s > 0 && ab < 0) {
            amassa(la(0, 1, .62f), 1.3f, .07f * su(q) * corta, 0, 0);
        }
        palco();
        if (ab > 0) {
            acende(la(0, 2.2f, 6), (.22f + .25f * fe) * fim * su(ab / .4f), 2);
        }
        if (es > 0) {
            acende(gira(0, 2.8f, 0).add(lugar()), (noite > .5f ? .5f : .8f) * exp(-es * 6), 2);
            amassa(gira(0, 2.6f, 0).add(lugar()), 7, .26f * (1 - cl(es / .6f, 0, 1)), 2, es / .6f);
        }
        v.set("uAlc", 11);
        mexe();
    }

    // The hands stand over the middle of whom they hold.
    private void palco() {
        Vector3f c = new Vector3f();
        int n = 0;
        for (Preso p : presos) {
            if (p.solto < 0) {
                float x = p.cabeca.x - pe.x, z = p.cabeca.z - pe.z;
                c.add(x * rz - z * rx, Math.max(0, p.cabeca.y - pe.y - 1.7f), x * rx + z * rz);
                n++;
            }
        }
        if (n > 0 && est < 0) {
            c.div(n);
            c.y = Math.min(c.y, s < PUX ? 6 : centro.y);
            if (!achou) {
                centro.set(c);
                achou = true;
            }
            centro.lerp(c, Math.min(1, dt * 2.5f));
        }
    }

    private Vector3f lugar() {
        return la(centro.x, centro.y, centro.z);
    }

    private void mexe() {
        float fe = fecha(), lu = su((s - LUT) / .2f) * (1 - su((s - PUX) / .2f)), mz = su((s - FIO + .55f) / .55f);
        Quaternionf vira = new Quaternionf().rotationY(angulo());
        for (int i = 0; i < 2; i++) {
            float l = i == 1 ? 1 : -1, w = s * 5.2f + i * 1.7f;
            float y = 8.6f + 2.4f * (1 - sai(mz)) + .18f * sin(s * 1.7f + i) + .30f * lu * sin(w * 1.3f) + 1.2f * fe;
            float[] d = new float[5];
            for (int j = 0; j < 4; j++) {
                d[j] = mx(.42f + .10f * j + .13f * sin(s * 1.9f + j * 1.1f + i) + .30f * lu * Math.max(0, sin(w * 1.2f + j * 1.6f)), 1.42f, su((fe - .25f) / .75f));
            }
            d[4] = mx(.25f + .12f * sin(s * 2 + i), .95f, su((fe - .3f) / .7f));
            Quaternionf q = new Quaternionf(vira).rotateYXZ(-l * .10f, .98f + .10f * sin(s * 1.1f + i) + .10f * fe, l * -.10f + .08f * lu * sin(w * .8f));
            maos.poe(i, la(centro.x + l * 2.6f, centro.y + y - .5f, centro.z + .3f * sin(s * 1.3f + i * 2)), q, 2.1f, d);
        }
    }

    @Override
    void frente() {
        float q = s / ABR, ab = s - ABR, es = es(), fe = fecha(), fim = some();
        cortina.desenha(this, t, pe, ab > 0 ? mx(.5f, R, sai(ab / (14 * TK))) : 0, ab > 0 ? su(ab / .4f) * fim * .95f : 0, 5.2f);
        if (s > 0) {
            Vector3f selo = la(0, 1, .62f);
            // opening, it would go through her own eyes
            float vejo = olhos ? 1 - su(ab / .04f) : 1;
            losango.desenha(this, t, maos(selo, .6f), new Vector3f(rx, 0, rz), .40f * mx(1.5f, 1, sai(q * 1.6f)) * (1 + 1.6f * sai(ab / .25f)), eo(q * 1.2f, 2), su(q * 5) * (1 - su(ab / .25f)) * vejo * corta);
            if (ab < .4f && !olhos) {
                clarao.desenha(this, la(0, 1, .7f), .4f + .5f * q + 1.8f * sai(ab * 4), (ab < 0 ? .5f * su(q) : .9f * (1 - ab / .4f)) * corta);
            }
        }
        float sm = (est < 0 ? 1 : 1 - su((es - .05f) / .45f)) * corta, mz = su((s - FIO + .55f) / .55f);
        if (!presos.isEmpty() && mz > 0 && sm > .01f) {
            maos.desenha(this, mz * sm);
            fios.limpa();
            float lu = su((s - LUT) / .2f) * (1 - su((s - PUX) / .2f));
            for (int i = 0; i < presos.size(); i++) {
                Preso p = presos.get(i);
                float g = s - FIO - i * 1.6f * TK, so = p.solto >= 0 ? t - p.solto : es < 0 ? -1 : es - .03f * i, k = su((g - .35f) / .25f);
                if (g <= 0 || so > .4f) {
                    continue;
                }
                Vector3f[] ate = {new Vector3f(p.cabeca).add(0, .28f, 0), p.direita, p.esquerda};
                for (int j = 0; j < (i < INTEIROS ? 3 : 1); j++) {
                    int n = i * 3 + j;
                    int[] dedo = DEDO[n % DEDO.length];
                    if (ate[j] != null) {
                        fios.poe(n, maos.ponta(dedo[0], dedo[1]), ate[j], su((g - j * .05f) / .5f), sm, mx(.5f, .03f, k) + .25f * lu * sin(s * 9 + n), .013f, s < PUX ? (s * 1.1f + n * .29f) % 1.4f : (s * 3 + n * .1f) % 1, so > 0 ? cl(so / .4f, 0, 1) : 0);
                    }
                }
            }
            fios.desenha(this, t);
        }
        for (int i = 0; i < Math.min(INTEIROS, presos.size()); i++) {
            Preso p = presos.get(i);
            if (porDentro(p.id)) {
                continue;
            }
            float so = es < 0 ? -1 : es - .03f * i;
            vidro.desenha(this, p.cabeca, .74f, estourou ? 1 : su((s - PUX - .05f) / .7f) * corta, so >= 0 ? so : -1, 10, i + 1);
            if (s > PUX && so < .6f) {
                clarao.desenha(this, p.cabeca, so < 0 ? .5f + .5f * fe : 1 + 1.6f * sai(so * 4), (so < 0 ? .3f * fe : .75f * (1 - so / .6f) * (1 - so / .6f)) * corta);
            }
        }
        super.frente();
    }

    // Its flower is on the ground: whatever else of hers is up, the ground is this one's.
    @Override
    float vale() {
        return 3;
    }

    @Override
    float fim() {
        return INI + EST + 2.4f;
    }
}
