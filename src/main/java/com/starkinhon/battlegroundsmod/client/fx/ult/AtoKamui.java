// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashMap;
import java.util.Map;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Fumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Nucleo;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Kamui (X): it is the very place that winds round and goes down a point, with dust, leaves, earth and whoever is caught shrinking
// into it. Silence; and then it opens turning the other way and spits them out with dark chips of the other side.
final class AtoKamui extends AtoKakashi {
    private static final float R = 4.4f;
    private final int bola;
    private final Vector3f c = new Vector3f(pe);
    private final float g;
    private final Nucleo olho = nucleo(new Nucleo(.16f, .3f, 9, 1.3f, .10f, .06f));
    private final Fumo po = fumo(Fumo.terra(.35f)), volta = fumo(Fumo.terra(.35f));
    private final Cacos terra = cacos(new Cacos(150, 9, 0, false, new float[][] {{.42f, .30f, .20f}, {.34f, .24f, .16f}, {.30f, .48f, .16f}, {.38f, .56f, .20f}, {.30f, .46f, .15f}})),
            escuro = cacos(new Cacos(90, 11, .8f, false, ESCURO));
    private final float abre = t;
    private float some = -1, reabre = -1;
    private boolean levou;
    // who came out, and when
    private final Map<Integer, Float> sairam = new HashMap<>();

    AtoKamui(int dono, Vec3 pos, Vec3 dir, int bola, double agora) {
        super(KakashiNet.KAMUI, dono, pos, dir, 21, agora);
        this.bola = bola;
        g = chao(c.x, c.z, c.y - 1, 4);
        po.suga(c);
        for (int i = 0, n = n(34); i < n; i++) {
            double a = i * 2.4 + r.d(), q = 1.6 + 4.2 * r.d(), x = c.x + cos(a) * q, z = c.z + sin(a) * q;
            float h = chao((float) x, (float) z, g, 2.5f);
            po.um(t, KakashiPecas.v3(x, h + .1 + .3 * r.d(), z), new Vector3f(), abre + .05f + .95f * r.f(), .55f + .5f * r.f(), .25f + .45f * r.f(), h);
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.KAMUI && (id == bola || id == bola + 1) || kind == SubNet.KK_SHARDS || (kind == SubNet.EYES || kind == SubNet.SELF_SCREEN) && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float o) {
        if (fase == 1) {
            some = t;
            levou = b > 0;
        } else if (fase == 2) {
            reabre = t;
            for (int i = 0; i < n(16); i++) {
                double a = i * 2.4 + r.d();
                volta.um(t, KakashiPecas.v3(c.x + cos(a) * .3, g + .15, c.z + sin(a) * .3), KakashiPecas.v3(cos(a) * 5, .5 + r.d(), sin(a) * 5), t + .15f + .04f * r.f(), .6f + .6f * r.f(), .3f + .45f * r.f(), g + .03f);
            }
        } else if (fase == 3) {
            sairam.put((int) b, t);
        }
    }

    @Override
    float fim() {
        // while they are on the other side it only waits
        return reabre >= 0 ? reabre + 2.4f : some >= 0 ? some + (levou ? 30 : .9f) : falou + 2.6f;
    }

    @Override
    boolean quieto() {
        return some >= 0 && reabre < 0 && t > some + .7f;
    }

    private float forca() {
        float a = (t - abre) * 20;
        return su(a / 8) * (some >= 0 ? 1 - su((t - some) * 20 / 3) : 1 - su((a - 28) / 5) * .35f);
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        boolean cort = cortado() && some < 0;
        float vi = cort ? Math.max(0, 1 - th / .18f) : 1, tq = (t - abre) * 20, k = forca() * vi, a = ticks(reabre), kv = reabre < 0 ? 0 : su(a / 5) * (1 - su((a - 10) / 6)), tv = t - reabre - .15f;
        poeOlho(olho, .34f * (.8f + .2f * sin(t * 40)), some < 0 && !cortado() ? su(tq / 3) : some >= 0 ? 1 - su((t - some) / .3f) : 0);
        float pul = 1 + .03f * sin(t * 31);
        if (k > .01f) {
            dobra(c, R * pul * (.35f + .65f * k), k, tq / 20 * 9 + Math.pow(Math.max(tq / 20, 0), 2) * 5, .02 + .98 * su((tq - 7) / 21));
        }
        if (kv > .01f) {
            dobra(c, R * .95f * (.35f + .65f * kv), kv * .95f, tv * 16, -.02 - .98 * (1 - su((tv + .05f) / .3f)));
        }
        if (some >= 0) {
            onda(c, 5, t - some, .4f);
        }
        boolean segue = !cort && (some < 0 || t < some + .3f);
        if (!segue) {
            po.l.zera();
        }
        terra.em(t, (i, o) -> {
            float t0 = abre + .1f + 1.05f * h(i, 11), du = .5f + .5f * h(i, 12), u = (t - t0) / du;
            if (u < 0 || u > 1 || !segue) {
                return false;
            }
            double b = i * 2.4 + 5.5 * u * u, r0 = 1.4 + 4.4 * h(i, 13), q = r0 * (1 - Math.pow(u, 1.6));
            o[0] = c.x + cos(b) * (float) q;
            o[1] = g + .06f + (c.y - g - .06f) * (float) Math.pow(u, .8) + sin(u * Math.PI) * (.5f + 1.3f * h(i, 14)) * (h(i, 15) - .25f);
            o[2] = c.z + sin(b) * (float) q;
            o[3] = (.035f + .10f * h(i, 16) * h(i, 16)) * (1 - .8f * u * u);
            return true;
        });
        escuro.em(t, (i, o) -> {
            float u = tv - .06f * h(i, 21), vida = .9f + h(i, 22);
            if (reabre < 0 || u < 0 || u > vida) {
                return false;
            }
            float b = h(i, 23) * 6.283f, el = h(i, 24) * 1.25f, f = (1 - exp(-u * 3)) / 3 * (2.5f + 8 * h(i, 25)), q = u / vida;
            o[0] = c.x + cos(b) * cos(el) * f;
            o[1] = Math.max(g + .05f, c.y + sin(el) * f - 4.5f * u * u);
            o[2] = c.z + sin(b) * cos(el) * f;
            o[3] = (.03f + .11f * h(i, 26) * h(i, 26)) * (1 - q * q * q);
            return true;
        });
        v.set("uVento", 1.1f * Math.max(k, kv * .8f)).set("uLuz", 0);
    }

    @Override
    boolean molda(LivingEntity e, PoseStack pose, float partial) {
        Float saiu = sairam.get(e.getId());
        if (saiu != null) {
            float s = mx(.15f, 1, eo((t - saiu) * 20 / 3.5f, 3));
            if (s > .995f) {
                return false;
            }
            pose.pushPose();
            pose.translate(0, e.getBbHeight() * .5f, 0);
            pose.scale(s, s, s);
            pose.translate(0, -e.getBbHeight() * .5f, 0);
            return true;
        }
        if (e.getId() == dono || cortado() || some >= 0 && t > some + .2f) {
            return false;
        }
        Vector3f p = meio(e);
        float d = p.distance(c), a = (t - abre) * 20;
        if (d > 6) {
            return false;
        }
        // nearer, it turns more; at the point it goes in, long and thin
        float q = 1 - su((d - .4f) / 5), vo = q * q * su(a / 14), en = su((a - 17) / 11) * su((2.6f - d) / 1.6f), s = 1 - .97f * en;
        if (vo < .01f) {
            return false;
        }
        boolean par = (e.getId() & 1) == 0;
        float gi = (float) ((18 * a + .75 * a * a) * Math.PI / 180 * .55) * vo;
        pose.pushPose();
        Vector3f vai = new Vector3f(c).sub(p).mul(en);
        pose.translate(vai.x, e.getBbHeight() * .5f + vai.y, vai.z);
        pose.mulPose(new Quaternionf().rotateY(gi).rotateX(vo * (par ? 1.1f : .66f)).rotateZ(vo * (par ? -1.4f : 1.4f)));
        pose.scale(s, s * (1 + .5f * en * (1 - en) * 4), s);
        pose.translate(0, -e.getBbHeight() * .5f, 0);
        return true;
    }
}
