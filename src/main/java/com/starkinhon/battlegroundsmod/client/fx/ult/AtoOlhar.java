// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Madara's Mangekyo (X), as in the approved preview (forja/madara-remake/site/golpes/mangekyo.js): only a look. The eye lights up in
// his face as his head comes forward, and on whoever is caught three carved tomoe open from inside them and lock, with ink
// turning round. The one who is caught goes blind to the world, but not to the sky: it is the eye, wide open. Seconds since the key.
final class AtoOlhar extends AtoMadara {
    static final String SKILL = "madara.mangekyo";
    private static final float OLHA = .74f, HIT = .85f, SAI = .5f;
    private static final int PASSO = 60;

    // One who is caught: q = seconds since then, f = seconds since it let go (negative before).
    private final class Preso {
        final int id;
        final float em;
        float solta;
        final Vector3f p = new Vector3f();
        final Olhos.Fita[] fitas = {new Olhos.Fita(8), new Olhos.Fita(10.9f), new Olhos.Fita(13.8f)};
        // how far the ring has turned, 60 steps a second: the speed changes, so it is added up
        final float[] giros;

        Preso(int id, float em, float dura) {
            this.id = id;
            this.em = em;
            solta = em + dura;
            giros = new float[(int) ((dura + 1.6f) * PASSO) + 2];
            giros[0] = 5;
            for (int i = 1; i < giros.length; i++) {
                float q = i / (float) PASSO;
                giros[i] = giros[i - 1] + (1.5f + 9 * exp(-q * 5) + 5 * su((q - dura + .5f) / .5f)) / PASSO;
            }
            anda();
        }

        void anda() {
            Minecraft mc = Minecraft.getInstance();
            Entity e = mc.level == null ? null : mc.level.getEntity(id);
            if (e != null) {
                p.set(rel(e.getPosition(UltCena.parcial())));
            }
            if ((e == null || e instanceof LivingEntity l && !l.isAlive()) && solta > t) {
                solta = t;
            }
        }

        float giro(float q) {
            float i = cl(q * PASSO, 0, giros.length - 1.001f);
            return mx(giros[(int) i], giros[(int) i + 1], i - (int) i);
        }

        // Where a tomoe is, from the feet of who it holds.
        Vector3f onde(int i, float q) {
            q = Math.max(0, q);
            float a = giro(q) + i * 2.0944f, tt = HIT + q, ab = eo(q / .26f, 3), s = su((em + q - solta) / .9f);
            float r = mx(.12f, 1.02f, ab) + .30f * exp(-q * 9) * (float) Math.sin(Math.min(Math.PI, q * 9)) + .10f * exp(-q * 6) * (float) Math.sin(q * 30) + .05f * (float) Math.sin(tt * 1.7 + i * 2);
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
            float y = 1.2f + sa * r * .55f * exp(-q * 9) + (.30f * sa + .22f * ca) * (1 - exp(-q * 9)) + .12f * (float) Math.sin(tt * 2.1 + i * 2.4) + .8f * s;
            r *= 1 + 1.1f * s;
            float x = ca * r, z = sa * r;
            return new Vector3f(x * rz + z * rx, y, -x * rx + z * rz);
        }

        void desenha() {
            float q = t - em, f = t - solta;
            if (q <= .005f || f >= 1) {
                return;
            }
            for (int i = 0; i < 3; i++) {
                Vector3f o = onde(i, q), fora = new Vector3f(o.x, 0, o.z);
                if (fora.lengthSquared() < 1.0e-4f) {
                    fora.set(0, 0, 1);
                }
                Quaternionf g = new Quaternionf().rotationY((float) Math.atan2(fora.x, fora.z)).rotateZ(.5f * (float) Math.sin((HIT + q) * .9 + i * 2));
                if (q < .3f) {
                    g = new Quaternionf().rotationZ(giro(q) + i * 2.0944f + 1.9f).slerp(g, su(q / .3f));
                }
                float e = (.80f + .3f * exp(-q * 9)) * eo(q / .24f, 2) * (1 + .3f * su(f / .9f));
                AtoOlhar.this.desenha("madara_tomoe", Olhos.tomoe(), 0, UltGl.SOLIDA, new Vals().mat("modelMatrix", new Matrix4f().translation(o.add(p)).rotate(g).scale(e))
                        .set("uTo", i * 1.7f + .3f, su(f / .9f), Math.max(.35f, Math.max(exp(-q * 3), su(f / .4f)))));
                if (q > .01f && q < 1.3f) {
                    int n = i;
                    float larga = .17f * su(q / .08f);
                    fitas[i].desenha(AtoOlhar.this, k -> {
                        float u = Olhos.Fita.u(k), w = .05f * (1 - u), h = q - .24f * (1 - u);
                        Vector3f r = new Vector3f();
                        for (float d = -1; d <= 1; d += .5f) {
                            r.add(onde(n, h + d * w));
                        }
                        return r.mul(.2f).add(p);
                    }, u -> larga * Math.pow(u, .7) * (1 - .35 * u), Math.max(.15f, .8f - q), su((q - .15f) / 1.1f));
                }
            }
        }

        Vals tinta() {
            float q = t - em, f = t - solta;
            return new Vals().set("uGi", su(q / .12f), 2 * giro(q), eu(id) ? .3f : mx(1.7f, .62f, su(q / .6f)), su(f / 1.1f) + .35f * exp(-q * 9)).set("uPe", p.x, p.y, p.z)
                    .set("uVS", p.x, p.y + 1, p.z, 2.7f).set("uPiso", p.y);
        }
    }

    private final List<Preso> presos = new ArrayList<>();
    private Vector3f ceu = new Vector3f(0, .425f, -.905f);
    private boolean bateu, clarao;

    AtoOlhar(int dono, Vec3 pes, double agora) {
        super("olhar", dono, pes, agora);
        bloom = .15f;
        passos = 34;
        v.set("uCorL", 1, .10f, .06f).set("uAmb", .50f, .15f, .18f).set("uFogE", .20f, .012f, .022f).set("uDes", .6f).set("uCeu1", .30f, .05f, .07f).set("uCeu2", .06f, .012f, .03f)
                .set("uCeuF", .85f);
    }

    private static boolean eu(int id) {
        Minecraft mc = Minecraft.getInstance();
        return mc.getCameraEntity() != null && mc.getCameraEntity().getId() == id;
    }

    // The curse lands on this one (Mangekyo, moment "stun").
    void prende(int id, int ticks) {
        presos.add(new Preso(id, t, ticks / 20f));
        if (eu(id)) {
            Vector3f d = pes().sub(presos.get(presos.size() - 1).p);
            float l = (float) Math.hypot(d.x, d.z);
            ceu = (l < .1f ? new Vector3f(-rx, .47f, -rz) : new Vector3f(d.x / l, .47f, d.z / l)).normalize();
        }
    }

    boolean espera() {
        return !cortado() && t < HIT + 1;
    }

    // The one looking is caught: blind to the world, not to the sky.
    boolean cega() {
        return !cortado() && meu() != null;
    }

    private Preso meu() {
        for (Preso p : presos) {
            if (eu(p.id) && t < p.solta + .9f) {
                return p;
            }
        }
        return null;
    }

    private float solta() {
        float s = presos.isEmpty() ? HIT + .4f : 0;
        for (Preso p : presos) {
            s = Math.max(s, p.solta);
        }
        return s;
    }

    @Override
    void poseCortou(double agora) {
        tempo(agora);
        if (presos.isEmpty() && t < HIT - .05f) {
            corta(agora);
        }
    }

    @Override
    float vale() {
        return cega() ? 4 : 1;
    }

    @Override
    float fim() {
        return solta() + 1.4f;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("madara.mangekyo_olhar");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    Vec3 centro() {
        Preso p = presos.isEmpty() ? null : presos.get(0);
        return p == null ? mundo(pes()) : mundo(p.p);
    }

    @Override
    void quadro(double agora) {
        presos.forEach(Preso::anda);
        pe = pes();
        float q = t - HIT, f = t - solta(), aceso = aceso();
        Preso eu = meu();
        v.set("uDark", .42f * su((t - OLHA) / .8f) * (1 - su(f)) * corta);
        if (presos.isEmpty()) {
            Entity e = entidade();
            Vector3f o = e == null ? new Vector3f(pe).add(0, 1.6f, 0) : rel(e.getEyePosition(UltCena.parcial()));
            v.set("uBola", o.x + rx * .3f, o.y, o.z + rz * .3f).set("uBr", .2f).set("uLuz", (.34f + .5f * lento((t - SAI) / .3f)) * aceso * (1 + .1f * (float) Math.sin(t * 25))).set("uAlc", 3.4f);
        } else {
            Preso p = eu == null ? presos.get(0) : eu;
            float k = t - p.em, s = 1 - su((t - p.solta) / .8f);
            if (k > .1f && !clarao) {
                // once the black and white frame is over
                clarao = true;
                ScreenFx.flash(0xBF0808, .3f, 4);
            }
            if (!bateu) {
                bateu = true;
                Tinta.treme(mundo(p.p), .16, 7);
                ScreenFx.radialBlur(mundo(p.p), .35f, 6);
            }
            v.set("uBola", p.p.x, p.p.y + 1.4f, p.p.z).set("uBr", .8f).set("uLuz", (.55f + 1.2f * exp(-k * 6) + .06f * (float) Math.sin(t * 7)) * s).set("uAlc", 4.6f);
            if (eu != null) {
                float x = t - p.em, g = t - p.solta;
                v.set("uDark", Math.max(v.get("uDark"), su((x - .05f) / .5f) * (1 - su(g / .8f))));
                Vector3f b = new Vector3f(ceu).mul(38).add(p.p);
                v.set("uBola", b.x, b.y + 6, b.z).set("uBr", 6).set("uAlc", 40).set("uLuz", .85f * su(x / .6f) * s);
            }
        }
        if (eu != null) {
            float x = t - eu.em, g = t - eu.solta, pisca = (x - 3.4f) / .09f;
            v.set("uOlho", eo((x - .9f) / .9f, 3) * (1 - su(g / .45f)) * (1 - .9f * exp(-pisca * pisca)), .5f * t + 5 * exp(-Math.max(0, x - .9f) * 1.4f), 1 + .4f * (float) Math.sin(t * 5))
                    .set("uOD", ceu.x, ceu.y, ceu.z).set("uCega", su((x - .15f) / .7f) * (1 - su((g + .1f) / .8f)));
        } else {
            v.set("uOlho", 0, 0, 0).set("uCega", 0);
        }
        v.set("uVento", q > 0 && !presos.isEmpty() ? .5f * exp(-q * 3) : 0);
        for (Preso p : presos) {
            float k = t - p.em;
            if (k > 0 && k < .4f) {
                Tinta.dobra(mundo(p.p).add(0, 1.15, 0), 4.5, .7 * (1 - k / .4), 2, eo(k / .4f, 2));
            }
        }
        Preso p0 = presos.isEmpty() ? null : presos.get(0);
        if (p0 != null && t < p0.solta + .6f) {
            Tinta.dobra(mundo(p0.p).add(0, 1.15, 0), 2.6, (.10 + .5 * exp(-(t - p0.em) * 4)) * (1 - su((t - p0.solta) / .6f)), 1, 0);
        }
        volLiga = !presos.isEmpty();
    }

    private float aceso() {
        return su((t - OLHA) / .10f) * (1 - su((t - solta()) / .5f)) * corta;
    }

    @Override
    List<Vals> muitos() {
        List<Vals> l = new ArrayList<>();
        for (Preso p : presos) {
            if (l.size() < 4 && t - p.em > .01f && t - p.solta < 1.1f) {
                l.add(p.tinta());
            }
        }
        return l;
    }

    @Override
    void malhas() {
        solidas = true;
        // head down with the eyes shut, and as it comes forward they open on the Mangekyo
        float abre = t < OLHA ? mx(1, .08f, su((t - .2f) / .2f)) : mx(.08f, .74f, eo((t - OLHA) / .11f, 3)), q = Math.max(0, t - HIT);
        if (t < solta() + .5f && !cortado()) {
            Olhos.desenha(this, dono, Math.max(.003f, aceso()), t < OLHA ? 0 : 2.6f * eo((t - OLHA) / .9f, 3) + .5f * (t - OLHA) + 7 * su(q / .5f) * su(q), abre);
        }
        presos.forEach(Preso::desenha);
    }

    @Override
    void livra() {
        super.livra();
        presos.forEach(p -> List.of(p.fitas).forEach(Olhos.Fita::livra));
    }

    @Override
    void camera(Lente c, float n) {
        float a = lento((t - .4f)) * (1 - lento(t - solta())) * n;
        c.d = 4 - .7f * a;
        c.lado = .95f + .35f * a;
        c.fov = 70 - 9 * a - 5 * n * lento((t - SAI) / .42f) * (1 - lento((t - HIT - .25f) / .7f));
    }
}
