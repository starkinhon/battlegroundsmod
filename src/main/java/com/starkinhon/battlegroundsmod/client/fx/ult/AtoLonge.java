// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Beira;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Jeito;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Letra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Onda;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Ondas;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Palavra;
import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet;

import net.minecraft.world.phys.Vec3;

// Blow away (V): the air is pulled into his mouth, then the shout leaves in waves the size of a street with the whole word riding their
// crest, every letter growing bigger than a person. The ground tears behind it and its dust rolls to the sides.
final class AtoLonge extends AtoInumaki {
    // blocks a second its front goes
    private static final float VF = 32;

    private final Palavra pa = new Palavra("吹っ飛べ", InumakiPecas.ORDEM, 0);
    private final Ondas puxa = new Ondas();
    private final Pedrinhas pedras = new Pedrinhas(this, 22);
    private Poeira po;
    private final float enche;
    private final float[] sobe = new float[4];
    private float solta = -1;
    private int puxou;

    AtoLonge(int dono, Vec3 pos, Vec3 dir, float enche, double agora) {
        super(InumakiNet.LONGE, dono, pos, dir, false, InumakiPecas.ORDEM, null, 85, agora);
        this.enche = enche;
        lote(puxa.l);
        lote(pedras.l);
    }

    @Override
    float engasga() {
        return .9f;
    }

    @Override
    int gotas() {
        return 40;
    }

    private static float raio(float z) {
        return 1.3f + 3.2f * cl(z / 30, 0, 1);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase != 1) {
            return;
        }
        solta = t;
        rumo(dir.x, dir.z);
        aponta(rel(pos), dir);
        on.fala(r, t, rel(pos), rumo.vai(0, .055, 1), 30, .3f, 8.6f, t, new Jeito(n(11), 30, 1.5f, .045f, .10f, .085f, .5f, 1, .02f, pal));
        // the ground under the voice, where it is near enough to be torn
        List<List<Beira>> faixas = new ArrayList<>();
        for (int s = -1; s <= 1; s += 2) {
            List<Beira> l = new ArrayList<>();
            for (int i = 0; i < 60; i++) {
                float z = 1 + i / 59f * 32, x = s * (raio(z) + .25f + .35f * sin(i * 1.3));
                Vector3f m = rumo.em(0, 1.45, z), q = new Vector3f(m).add(rumo.x().x * x, 0, rumo.x().z * x);
                float y = UltCena.chao(ancora, m.x, m.z, -9000);
                if (Math.abs(y - m.y) < 4) {
                    q.y = chao(q.x, q.z, y, 2);
                    l.add(new Beira(q, rumo.x().x * s + rx * .25f, rumo.x().z * s + rz * .25f, t + z / VF + .03f));
                } else if (!l.isEmpty()) {
                    faixas.add(l);
                    l = new ArrayList<>();
                }
            }
            faixas.add(l);
        }
        faixas.removeIf(l -> l.size() < 2);
        if (!faixas.isEmpty()) {
            po = new Poeira(faixas, 1.7f, 2.8f, 1.35f);
        }
        for (int i = n(200); i > 0; i--) {
            float z = 1.2f + 31 * r.f(), e = raio(z), x = (r.f() * 2 - 1) * e;
            Vector3f m = rumo.em(0, 1.45, z), q = new Vector3f(m).add(rumo.x().x * x, 0, rumo.x().z * x);
            float y = UltCena.chao(ancora, q.x, q.z, -9000);
            Vector3f vai = GokuPecas.vira(x / e * (2 + 4 * r.d()), 3 + 7 * r.d(), 5 + 13 * r.d(), rx, rz);
            float quando = t + z / VF + .03f * r.f(), dura = 1.2f + 1.2f * r.f(), g = .06f + .26f * r.f() * r.f();
            if (Math.abs(y - m.y) < 4) {
                pedras.uma(t, new Vector3f(q.x, y + .1f, q.z), vai, quando, dura, g, y);
            }
        }
    }

    @Override
    float acaba() {
        return solta < 0 ? falou + enche + .8f : solta + 2.9f;
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        Vector3f d = new Vector3f(), b = boca(d);
        float m = t - INI, q = solta < 0 ? -1 : t - solta;
        if (q < 0) {
            rosto(true, .45f * su((m - .1f) / .2f), .55f * su(m / enche));
            puxa.segue(b);
            for (int i = puxou; i < 6 && !cortado() && m >= .02f + .075f * i; i = ++puxou) {
                Onda w = new Onda(new Vector3f(), cone(r, new Vector3f(d).add(0, .12f, 0), .28), 2.4f + 1.8f * r.f(), .06f, .7f + .8f * r.f(), t, 1, .36f + .1f * r.f());
                w.jeito(4 + i % 4, 6 + 6 * r.f(), .12f, -.4f, .55f, pal);
                w.volta = true;
                w.sem = r.f();
                puxa.uma(t, w);
            }
            ilumina(new Vector3f(b).add(new Vector3f(d).mul(.5f)), .35f * su(m / enche) * corta, 2.6f);
            dobra(new Vector3f(b).add(new Vector3f(d).mul(.4f)), 1.1f, .5f * su(m / .4f) * corta, 0, 0);
            return;
        }
        rosto(q < 1.9f, 1.15f * su(q / .05f) * (1 - .75f * su((q - .75f) / .15f)) * (1 - su((q - 1.6f) / .2f)), exp(-Math.max(0, q - .5f) * 2));
        ilumina(rumo.em(0, 1.8, Math.min(1.5f + VF * q, 26)), .75f * exp(-q * 1.7f), 8);
        if (q < .7f) {
            dobra(rumo.em(0, 2, 2 + VF * q), 1.5f + 8 * q, .9f * (1 - q / .7f), 2, .8f);
        }
    }

    @Override
    void malhas() {
        super.malhas();
        soltos(pedras.l);
    }

    @Override
    void frente() {
        super.frente();
        if (po != null) {
            po.desenha(this, t);
        }
        soltos(puxa.l, on.l);
        float q = solta < 0 ? -1 : t - solta;
        if (q < 0 || q > 2.1f) {
            return;
        }
        float s = 25 * (1 - (float) Math.pow(1 - cl(q / 1.05f, 0, 1), 1.5)), g = cl(s / 24, 0, 1), eu = olhos() ? 1.2f : 0;
        pa.desenha(this, t, i -> {
            float c = i - 1.5f, e = mx(.75f, 5.2f, g) * (i == 1 ? .82f : 1);
            Vector3f p = rumo.em(-c * mx(.66f, 4.9f, g), mx(2.2f, 6.4f, su(s / 20)) + eu * .3f * (1 - g) + .12f * e * sin(i * 2.1) + .03f * e * sin(t * 47 + i * 2), 1.4f + eu + s - .5f * Math.abs(c));
            // over a hill it climbs with the ground
            float falta = Math.max(0, chao(p.x, p.z, p.y - 2, 6) + .45f * e - p.y);
            sobe[i] += (falta - sobe[i]) * (1 - exp(-dt * 14));
            p.y += sobe[i];
            return new Letra(p, InumakiPecas.quat(rumo.vai(.12f * c, .06f + .05f * sin(i * 3), -1), rumo.y()), e * eo((q + .03f - .02f * i) / .12f, 2), su((q - 1.05f - .10f * i) / .6f), corta, .28f + .9f * exp(-q * 4));
        });
    }

    @Override
    void livra() {
        super.livra();
        pa.livra();
        if (po != null) {
            po.livra();
        }
    }
}
