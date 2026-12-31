// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Quimono;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Rukia's Bankai, Hakka no Togame: silence and white. The ice climbs her, she is in a white kimono with a train and her sword is all
// white; at absolute zero a front of snow runs over the ground, draws a snow crystal ten blocks wide and leaves a garden of frost.
// It lasts 10 s; at the end the kimono goes as snow and she thaws. Zero stays where it happened, the kimono goes with her.
// Whoever is caught is in AtoEstatuas.
final class AtoBankai extends AtoRukia {
    private static final float TZ = tk(16), DURA = 10, RAIO = 10;
    private final Peca frente = new Peca("frente", 22, 190, 1, false), veu = new Peca("veu", 60, 60, 2, false);
    private final Quimono quimono = new Quimono();
    private final Lote jardim, po, casca;
    // where zero happened, and the height of the ground round it at the front
    private Vector3f zero;
    private final float[] borda = new float[48];
    private float ate, td = 999;
    private boolean gelou, zerou;
    private Corpo corpo;

    AtoBankai(int dono, Vec3 pos, double agora) {
        super(dono, pos, null, "rukia.bankai", 97, agora, RukiaPecas.cacos(15, .5f, 0), RukiaPecas.neve(.7f), RukiaPecas.bruma(.30f, .42f));
        jardim = lote(RukiaPecas.jardim());
        po = lote(RukiaPecas.neve(.22f));
        casca = lote(RukiaPecas.cacos(15, .5f, 0));
        jardim.u.set("uFim", 1.0e6f);
        zero = pe;
        frente.u.set("uP", 0, 0, 0).set("uAl", borda);
        veu.u.set("uP", 0, 0, 0);
        bloom = .22f;
    }

    private static float frente(float s) {
        return .6f + 9.4f * eo(s / .55f);
    }

    private void gela() {
        for (int i = n(90); i > 0; i--) {
            double a = r.d() * 6.283, y = r.d() * 1.7;
            floco(ns, v(Math.cos(a) * .9, y * .3, Math.sin(a) * .9), v(-Math.sin(a) * 1.6 - Math.cos(a) * .9, 1.6 + 1.6 * r.d(), Math.cos(a) * 1.6 - Math.sin(a) * .9), (float) (INI + .75 * r.d()), .6 + .5 * r.d(),
                    .018 + .024 * r.d() * r.d(), .6);
        }
        nuvem(10, v(0, 0, 0), INI + .3f, new Nuvem(.5, .9, .34, 1.3, .10, .12, .1, .4));
    }

    private void zera() {
        Entity ela = entidade();
        if (ela != null) {
            zero = rel(ela.getPosition(UltCena.parcial()));
        }
        // off the ground, the cold still falls to it
        float h = (float) (ShikaPecas.piso(ancora.x + zero.x, ancora.y + zero.y, ancora.z + zero.z) - ancora.y);
        zero.y = zero.y - h < 5 ? h : zero.y;
        e.poe(zero, rx, rz);
        java.util.List<Vector3f> la = new java.util.ArrayList<>();
        for (int i = 0; i < 420 && la.size() < n(210); i++) {
            double q = 1.7 + 8.1 * Math.sqrt(r.d()), a = r.d() * 6.283;
            Vector3f p = v(Math.cos(a) * q, 0, Math.sin(a) * q);
            if (la.stream().anyMatch(o -> o.distanceSquared(p) < .42f * .42f)) {
                continue;
            }
            float alto = solo(p.x, p.z);
            if (Math.abs(alto) > 2.5f || !firme(p, alto)) {
                continue;
            }
            la.add(p);
            jardim.mais(t, 0, 1.0e6f, p.x, alto, p.z, KamePecas.ha(la.size() * 2.33 + 1), (float) (.32 + .62 * Math.pow(r.d(), 1.7)), r.d() < .52 ? 0 : 1, 0,
                    (float) (TZ + .55 * (1 - Math.cbrt(1 - Math.min(.999, Math.max(0, q - .6) / 9.4))) + .12 + .7 * r.d() * r.d()));
        }
        for (int i = n(260); i > 0; i--) {
            double a = r.d() * 6.283, s = .5 * r.d(), q = frente((float) s);
            floco(ns, v(Math.cos(a) * q, .1 + .5 * r.d(), Math.sin(a) * q), v(Math.cos(a) * 5 * (1 - s), 1 + 3.4 * r.d(), Math.sin(a) * 5 * (1 - s)), (float) (TZ + s), 1.2 + 1.4 * r.d(), .018 + .036 * r.d() * r.d(), 1);
        }
        nuvem(26, v(0, 0, 0), TZ + .02f, new Nuvem(1.2, 12, .8, 1.7, .10, .12, .1, .12));
        treme(v(0, 0, 0), .06f, 6);
    }

    // Is there a block to grow on?
    private boolean firme(Vector3f p, float alto) {
        Vector3f w = e.fora(p.x, alto - .3f, p.z);
        return solido(w) || solido(w.add(0, -.3f, 0));
    }

    // The heights the front runs over: from its last step outwards.
    private void mede(float raio) {
        for (; ate < raio && ate < RAIO + 1; ate++) {
            for (int i = 0; i < 48; i++) {
                double a = i / 48. * Math.PI * 2;
                borda[i] = cl(degrau((float) (Math.cos(a) * (ate + 1)), (float) (Math.sin(a) * (ate + 1)), borda[i]), -5, 5);
            }
        }
    }

    boolean acabando() {
        return td < 900;
    }

    // The server's c = 1: ten seconds went by, or something broke it.
    void acaba(double agora) {
        if (td < 900) {
            return;
        }
        tempo(agora);
        td = t;
        jardim.u.set("uFim", td + .2f);
        if (!(entidade() instanceof LivingEntity ela) || t < INI + .15f) {
            return;
        }
        // from here on what falls off her is measured from her
        Vector3f p = rel(ela.getPosition(UltCena.parcial()));
        for (int i = n(60); i > 0; i--) {
            double a = r.d() * 6.283, y = .1 + 1.7 * r.d();
            solta(casca, p, v(Math.cos(a) * .3, y, Math.sin(a) * .24), v(Math.cos(a) * (.6 + 1.5 * r.d()), .4 + 1.2 * r.d(), Math.sin(a) * (.6 + 1.5 * r.d())), (float) (td + .7 * r.d() * r.d() + .05), 1.1 + .6 * r.d(),
                    .03 + .07 * r.d() * r.d());
        }
        float yaw = ela.yBodyRot * ((float) Math.PI / 180), tx = sin(yaw), tz = -(float) Math.cos(yaw);
        for (int i = n(260); i > 0; i--) {
            double k = r.d(), a = r.d() * 6.283, y = 1.5 * (1 - k) * r.d() + .05, q = .3 + .5 * (1 - y / 1.5), tras = .5 * r.d();
            solta(null, p, v(Math.cos(a) * q + tx * tras, y, Math.sin(a) * q + tz * tras), v(Math.cos(a) * .9 * r.d() + tx * .5, .5 + 1.2 * r.d(), Math.sin(a) * .9 * r.d() + tz * .5), (float) (td + .1 + .9 * r.d()),
                    1.2 + 1.2 * r.d(), .016 + .028 * r.d() * r.d());
        }
        // her breath, kneeling
        Vector3f boca = new Vector3f(p).add(-tx * .62f, .75f, -tz * .62f);
        Vector3f c = e.dentro(boca);
        for (int k = 0; k < 3; k++) {
            nuvem(3, new Vector3f(c.x, c.y - solo(c.x, c.z), c.z), td + 1 + .42f * k, new Nuvem(.06, .35, .11, .8, .10, 0, .05, .05));
        }
    }

    private void solta(Lote gelo, Vector3f pes, Vector3f p, Vector3f v, float quando, double dura, double g) {
        Vector3f q = e.dentro(new Vector3f(pes).add(p)), d = e.dentro(new Vector3f(pes).add(v)).sub(e.dentro(pes));
        float h = e.dentro(pes).y;
        if (gelo != null) {
            gelo.mais(t, quando, (float) dura, q.x, q.y, q.z, r.f(), d.x, d.y, d.z, quando, (float) g, h, (float) dura, 1.4f);
        } else {
            ns.mais(t, quando, (float) dura, q.x, q.y, q.z, r.f(), d.x, d.y, d.z, quando, (float) dura, (float) g, 1.8f, h);
        }
    }

    // How much of the cold is still on the ground.
    private float frio() {
        return 1 - su((t - td - .3f) / 1.1f);
    }

    @Override
    void quadro(double agora) {
        float n = (t - INI) / .05f, s = t - TZ;
        if (!gelou && t > INI) {
            gelou = true;
            gela();
        }
        if (!zerou && s >= .05f && td > 900) {
            zerou = true;
            zera();
        }
        if (td > 900 && t > TZ + DURA + .7f) {
            // its end never came
            acaba(agora);
        }
        float so = frio(), f = zerou ? frente(s) : 0;
        if (zerou) {
            mede(f);
            if (s > .3f && t < td - .4f) {
                for (int i = agora(r, 100); i > 0; i--) {
                    double a = r.d() * 6.283, q = RAIO * Math.sqrt(r.d());
                    float x = (float) (Math.cos(a) * q), z = (float) (Math.sin(a) * q), h = borda[(int) (a / 6.2832 * 48) % 48] * (float) (q / RAIO);
                    po.mais(t, t, 3.4f, x, (float) (h + .3 + 4.6 * r.d()), z, r.f(), 0, 0, 0, t, (float) (2 + 1.4 * r.d()), (float) (.011 + .017 * r.d() * r.d()), 2.2f, h);
                }
                for (int i = agora(r, 7); i > 0; i--) {
                    double a = r.d() * 6.283, q = 2 + 7 * r.d();
                    rolo(v(Math.cos(a) * q, .1, Math.sin(a) * q), v((r.d() - .5) * .9, .05, (r.d() - .5) * .9), t, 2.2 + r.d(), .55 + .5 * r.d());
                }
            }
        }
        geada.limpa();
        Vector3f ela = entidade() == null ? pe : pes();
        if (zerou) {
            float baixo = 0, alto = 0;
            for (float h : borda) {
                baixo = Math.min(baixo, h);
                alto = Math.max(alto, h);
            }
            geada.poe(zero, f + .2f, so, 0, 1, 0, 9.6f, 5.3f, .62f, zero.y + baixo - 1, zero.y + alto + 2.2f);
        }
        if (entidade() == null || entidade().onGround()) {
            geada.mancha(ela, 1.5f * su(n / 14), so * .9f);
        }
        float g = su((t - INI - .1f) / .7f);
        luz((zerou ? new Vector3f(zero).add(0, 1.3f, 0) : new Vector3f(ela).add(0, 1.3f, 0)), .3f, 12, .28f * g * (1 - su(s / .3f)) + (zerou ? .32f * exp(-s * 3.4f) : 0));
        bloom = .22f * (1 - su((s - 1.6f) / .9f));
        if (zerou) {
            dobra(new Vector3f(zero).add(0, 1, 0), 3 + 8 * c1(s), .22f, s, .5f);
        }
    }

    @Override
    void pecas() {
        float s = t - TZ, g = su((t - INI - .1f) / .7f), neve = su((t - td - .05f) / 1), branca = t < td ? g : g * (1 - su((t - td - .5f) / .9f));
        if (!olhos && entidade() instanceof LivingEntity ela && ela.isAlive() && !ela.isInvisible()) {
            if (branca > .003f) {
                Corpo c = Corpo.de(ela);
                if (c != null) {
                    if (corpo != null) {
                        corpo.livra();
                    }
                    corpo = c;
                    corpo.branco(this, branca * .98f);
                }
            }
            espada.desenha(this, branca * .98f, branca);
            if (t > INI + .15f && neve < .98f) {
                quimono.desenha(this, ela, su((t - INI - .15f) / .75f), neve);
            }
        }
        desenha(jardim);
        desenha(casca);
        desenha(ns);
        desenha(po);
        if (zerou) {
            if (s > .01f && s < 1.15f) {
                frente.u.set("uF", frente(s), .95f * su(s / .12f), pow(c1((s - .30f) / .80f), 1.1), 0);
                frente.desenha(this, e);
            }
            if (s < 2.4f && !olhos) {
                veu.u.set("uF", 23 * eo((s + .12f) / .5f, 2), (1 - su((s - .35f) / 1.1f)) * su((s + .12f) / .15f), t * .9f, 0);
                veu.desenha(this, e);
            }
        }
        desenha(bs);
    }

    @Override
    Vec3 centro() {
        return mundo(zero);
    }

    @Override
    Vector3f claro() {
        return zero;
    }

    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    boolean quieto() {
        return t > TZ + 2.6f;
    }

    @Override
    float fim() {
        return td > 900 ? 9999 : td + 3.6f;
    }

    @Override
    void livra() {
        super.livra();
        if (corpo != null) {
            corpo.livra();
        }
    }
}
