// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.TjFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Placas;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiBlocos.Voam;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Corrente;
import com.starkinhon.battlegroundsmod.client.fx.ult.TojiPecas.Rasgo;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// C: Corrente de Mil Milhas. The chain has weight: it leaves his hand, lags behind the spear and curls. The spear is a blur of
// steel that leaves the air torn behind it, and what it reaches flies off the way of the turn.
final class AtoCorrente extends AtoToji {
    private static final float INICIO = .5f, T8 = INICIO + 8, CORTE = 42;
    private static final int TICKS = 160;
    // the server's angle and reach tick by tick (TjChain, the same sums)
    private final double[] th = new double[TICKS + 1], raio = new double[TICKS + 1];
    private final Corrente corrente = new Corrente();
    private final Placas placas;
    private int voltas;
    private boolean parou;

    AtoCorrente(int id, Vec3 pos, float th0, double agora) {
        super(2, id, pos, null, agora, INICIO, 77);
        double a = th0;
        for (int i = 0; i <= TICKS; i++) {
            double om, R;
            if (i < 22) {
                om = 6.5 * s(i / 12.0);
                R = 3 + 4 * s(i / 20.0);
            } else if (i < 70) {
                double k = s((i - 22) / 48.0);
                om = 6.5 - 2.4 * k;
                R = 7 + 53 * k;
            } else if (i < 134) {
                om = 4.1;
                R = 60 + Math.sin(i / 20.0 * 3) * 1.5;
            } else {
                double k = s((i - 134) / 26.0);
                om = 4.1 * (1 - k) + 1;
                R = 60 * (1 - k) + 2;
            }
            a += om / 20;
            th[i] = a;
            raio[i] = R;
        }
        teto = INICIO + .5f;
        placas = new Placas(this, pe, 3, 26, .16f, .8f);
        rasga();
        varre();
        // wind that follows the turn at every height and distance
        for (int i = 0; i < quantos(54); i++) {
            float quando = INICIO + .5f + 7 * r.f(), q = R(quando) * (.25f + .75f * raiz(r.f())), an = th(quando) - .2f - r.f(), g = (.5f + .5f * r.f()) * Math.min(1.5f, 22 / (q + 6)),
                    y = .5f + 5 * r.f(), y2 = y + 2 * r.f();
            sopros.mais(em(an, q, y), em(an + g * .55f, q / cos(g * .5f), (y + y2) / 2), em(an + g * 1.1f, q * 1.05f, y2), quando, .45f + .35f * r.f(), .8f, .30f + .022f * q * (.5f + r.f()), 0,
                    2 * r.f());
        }
        for (int i = 0; i < 24; i++) {
            float quando = INICIO + 1.7f + i * .235f, q = R(quando) * (.55f + .4f * r.f()), an = th(quando) - .4f;
            if (q > 14) {
                Vector3f p = em(an, q, 0);
                p.y = UltCena.chao(ancora, p.x, p.z, 0);
                if (p.y < 5) {
                    vento.baque(p, 7 + 4 * r.f(), 4 + 3 * r.f(), quando);
                }
            }
        }
        vento.tufao(v3(pe.x, pe.y - .2f, pe.z), 8, 5, 7.7f, INICIO + .3f);
    }

    private static double s(double x) {
        x = Math.max(0, Math.min(1, x));
        return x * x * (3 - 2 * x);
    }

    private static float le(double[] v, float t) {
        float x = cl((t - INICIO) * 20, 0, TICKS - .001f);
        int i = (int) x;
        return (float) (v[i] + (v[i + 1] - v[i]) * (x - i));
    }

    private float th(float t) {
        return le(th, t);
    }

    private float R(float t) {
        return le(raio, t);
    }

    private float alt(float t) {
        float q = R(t);
        return 3.2f + sin(th(t) * 2) * 1.2f + (q < 12 ? (12 - q) * .6f : 0);
    }

    private Vector3f em(float a, float q, float y) {
        return v3(pe.x + cos(a) * q, pe.y + y, pe.z + sin(a) * q);
    }

    private Vector3f lanca(float t) {
        return em(th(t), R(t), alt(t));
    }

    // it leans outward and forward
    private Vector3f rumoLanca(float t) {
        float a = th(t), k = .55f;
        return v3(-sin(a) + cos(a) * k, .04f, cos(a) + sin(a) * k).normalize();
    }

    @Override
    float fim() {
        return T8 + 2.4f;
    }

    @Override
    float entra() {
        return .25f;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, double agora) {
    }

    // The server's next tick of the turn (or its end).
    void volta(boolean gira, double agora) {
        if (!gira) {
            parou = true;
            teto = 1.0e9f;
            if (t < T8 - .4f) {
                corta(agora);
            } else {
                marco(agora, Math.max(t, T8 - .02f), 1.0e9f);
            }
            return;
        }
        float quando = INICIO + voltas++ / 20f;
        tempo(agora);
        if (Math.abs(quando - t) > .1f) {
            marco(agora, quando, quando + .4f);
        } else {
            teto = quando + .4f;
        }
    }

    // ---------- the torn air ----------

    private Rasgo rasgo(float de, float ate, float comp, float vida, float sem, float k, float larg, float atraso) {
        return new Rasgo(de, ate, comp, vida, sem, (tt, p, d) -> {
            float u = tt - atraso, a = th(u), q = R(u);
            p.set(pe.x + cos(a) * q * k, pe.y + alt(u) * (.55f + .45f * k) + (1 - k) * 1.2f, pe.z + sin(a) * q * k);
            d.set(-cos(a), .10f * (q > 12 ? 1 : -1), -sin(a));
            return Math.min(larg, 1.2f + q * .30f);
        });
    }

    private void rasga() {
        rasgos.add(rasgo(INICIO + .1f, T8 - .1f, .8f, .75f, 1.7f, 1, 17, 0).aco(1, .30f));
        rasgos.add(rasgo(INICIO + 1.2f, T8 - .3f, .6f, .6f, 5.1f, .70f, 20, .08f).pele(.9f, .05f, .3f));
        rasgos.add(rasgo(INICIO + .3f, T8 - .1f, .36f, .4f, 8.3f, .38f, 5, .18f).pele(.7f, .05f, .3f));
    }

    // ---------- what the chain hits ----------

    // Walks the whole turn once: which standing columns it gets to, and when.
    private void varre() {
        List<float[]> pe0 = new ArrayList<>(), hit = new ArrayList<>();
        for (int x = -42; x <= 42; x += 2) {
            for (int z = -42; z <= 42; z += 2) {
                float d = (float) Math.hypot(x, z), h = UltCena.chao(ancora, pe.x + x, pe.z + z, 0) - pe.y;
                if (d > 4 && d < CORTE && h > 4) {
                    pe0.add(new float[] {x, z, d, h, (float) Math.atan2(z, x)});
                }
            }
        }
        for (int i = 14; i <= TICKS && !pe0.isEmpty(); i++) {
            double de = th[i - 1], anda = th[i] - de, R = Math.min(raio[i], CORTE);
            int tick = i;
            pe0.removeIf(c -> {
                double off = ((c[4] - de) % VOLTA + VOLTA) % VOLTA;
                if (c[2] > R || off > anda) {
                    return false;
                }
                hit.add(new float[] {c[0], c[1], c[3], INICIO + (float) (tick - 1 + off / anda) / 20, c[4]});
                return true;
            });
        }
        if (hit.isEmpty()) {
            return;
        }
        for (int i = 0; i < quantos(620); i++) {
            float[] c = hit.get((int) (r.f() * .999f * hit.size()));
            float w = 10 + 20 * r.f(), f = 6 * r.f(), ca = cos(c[4]), sa = sin(c[4]);
            caco(v3(pe.x + c[0] + r.f() * 2 - 1, pe.y + 2 + r.f() * 5, pe.z + c[1] + r.f() * 2 - 1), pe.y, v3(-sa * w + ca * f, 4 + 11 * r.f(), ca * w + sa * f), c[3] + .04f * r.f(), 1.6f + 1.2f * r.f(),
                    .14f + .5f * r.f() * r.f());
        }
        Voam q = blocos();
        for (int i = 0; i < quantos(900); i++) {
            float[] c = hit.get((int) (r.f() * .999f * hit.size()));
            float y = 3 + (c[2] - 3) * r.f(), w = 9 + 17 * r.f(), lo = .35f + .65f * cl(y / 20, 0, 1), f = 7 * r.f(), ca = cos(c[4]), sa = sin(c[4]);
            q.mais(pe.x + c[0] + r.f() * 2 - 1, pe.y + y, pe.z + c[1] + r.f() * 2 - 1, v3(-sa * w + ca * f, 3 + 9 * r.f() * lo, ca * w + sa * f), c[3] + .02f * r.f() + .012f * Math.max(y - 4, 0),
                    r.f() < .55f ? 1 : .5f, pe.y - .4f, r.f());
        }
        q.fecha();
        // one gust for each lot of walls it goes through
        Map<Integer, List<float[]>> lotes = new HashMap<>();
        for (float[] c : hit) {
            lotes.computeIfAbsent(Math.floorDiv((int) c[0], 14) * 100 + Math.floorDiv((int) c[1], 14), k -> new ArrayList<>()).add(c);
        }
        for (List<float[]> l : lotes.values()) {
            if (l.size() > 6) {
                l.sort((x, y) -> Float.compare(x[3], y[3]));
                float[] m = l.get((int) (l.size() * .3f)), e = l.get((int) (l.size() * .8f));
                float tam = Math.min(15, 5 + raiz(l.size()) * 1.15f);
                vento.baque(v3(pe.x + m[0], pe.y, pe.z + m[1]), tam * .85f, tam * .55f, m[3]);
                if (e[3] - m[3] > .8f) {
                    vento.baque(v3(pe.x + e[0], pe.y, pe.z + e[1]), tam * .7f, tam * .45f, e[3]);
                }
            }
        }
    }

    // ---------- the frame ----------

    private boolean vai() {
        return !parou && !cortado() && t < T8 - .02f;
    }

    private void mao(float t, Vector3f out) {
        Entity e = entidade();
        float a = th(t);
        out.set(pe.x + cos(a) * .35f, (e == null ? pe.y : pes().y) + (e == null ? 2.4f : e.getBbHeight() * 1.3f), pe.z + sin(a) * .35f);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        if (vai()) {
            corrente.anda(t, this::mao, (tt, p) -> p.set(lanca(tt)).fma(-.5f, rumoLanca(tt)), pe.y);
        }
    }

    @Override
    void quadro(double agora) {
        vento.gira = -(th(t) - th(INICIO)) * .8f;
        vento(vai() ? .9f * su((t - INICIO) / .8f) : .9f * exp(-(t - T8) * 2));
    }

    @Override
    boolean blocos(Vec3 cam) {
        if (!vai()) {
            return false;
        }
        Vector3f p = lanca(t);
        TjFx.lanca(new Vec3(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z), rumoLanca(t), cam);
        return true;
    }

    @Override
    boolean pecas() {
        float q = t - INICIO - 1.1f;
        if (q <= 0 || q > 26 / 20f + 2 || cortado()) {
            return false;
        }
        placas.desenha(this, q, 20);
        return true;
    }

    @Override
    void malhas() {
        super.malhas();
        if (vai()) {
            corrente.desenha(this);
        }
    }

    @Override
    void livra() {
        super.livra();
        corrente.livra();
        placas.livra();
    }
}
