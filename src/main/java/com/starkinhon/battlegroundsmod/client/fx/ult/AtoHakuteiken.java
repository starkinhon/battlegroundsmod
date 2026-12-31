// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Asas;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Flor;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Rio;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Talho;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Shift+V, Shukei Hakuteiken: the whole storm goes into him, the wings open feather by feather, he flies and gives one white cut.
final class AtoHakuteiken extends AtoByakuya {
    private static final float ASAS = .4f, VOA = .9f, CORTA = 1.15f, SOLTA = CORTA + .7f;
    private static final float[] BRANCA = {1, .80f, .96f}, ENTRA = {.5f, 1.6f, 2.7f};

    private final int alvo;
    private final Asas asas = new Asas();
    private final Vector3f onde = new Vector3f(), eu = new Vector3f();
    private Matrix4f corpo;
    private boolean abriu, voou, cortou, largou;

    AtoHakuteiken(int dono, Vec3 pos, int alvo, double agora) {
        super(HAKUTEI, dono, pos, null, 29, .8f, .8f, false, agora, BRANCA);
        this.alvo = alvo;
        LivingEntity e = vivo(alvo);
        onde.set(e == null ? perto(pe, 0, 0, 6) : rel(e.position()));
        rumo(onde.x - pe.x, onde.z - pe.z);
        eu.set(pe);
        for (int i = 0; i < 3; i++) {
            rios.add(new Rio(1500, 22, .6f, .10f, 1.3f, .35f));
        }
        for (AtoByakuya x : UltCena.byakuya(dono)) {
            if (x instanceof AtoKageyoshi k) {
                k.entrega();
            }
        }
        ondas.um(t, pe.x, pe.z, piso(pe.x, pe.z, pe.y), 4.6f, INI + ASAS, .9f);
    }

    // 1 it was broken
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float a, float b) {
        corta(UltCena.agora());
    }

    @Override
    float fim() {
        return INI + CORTA + 2.8f;
    }

    @Override
    boolean quieto() {
        return q() > SOLTA + 1;
    }

    @Override
    Vec3 centro() {
        return mundo(eu);
    }

    @Override
    float[] espada() {
        float k = q() * 20;
        return new float[] {1, su((k - 3) / 6) * (1 - su((q() - SOLTA) / .5f)) * corta, su((k - 6) / 6)};
    }

    private float some() {
        return Math.max(cl((q() - SOLTA) / .6f, 0, 1), 1 - corta);
    }

    @Override
    void quadro(double agora) {
        float q = q(), k = q * 20, w = q - CORTA;
        if (entidade() != null) {
            eu.set(pes());
        }
        Matrix4f m = entidade() instanceof LivingEntity e && !olhos ? HandTrack.part(e, 4, UltCena.parcial()) : null;
        corpo = m == null ? null : new Matrix4f().translation(eu).mul(m).translate(0, -3.2f * .0586f, -2 * .0586f);
        // the storm winds up into him
        float g = cl((q + .35f) / .72f, 0, 1);
        for (int i = 0; i < 3; i++) {
            if (g >= 1 || cortado()) {
                rios.get(i).para();
                continue;
            }
            float[][] l = new float[57][];
            for (int j = 0; j <= 56; j++) {
                float u = j / 56f, raio = 4.2f * (float) Math.pow(1 - u, 1.25) + .12f, a = i * 2.09f + u * 5.2f + t * 2.2f;
                l[j] = new float[] {eu.x + (float) Math.cos(a) * raio, eu.y + Math.max(mx(ENTRA[i], 1.05f, su(u * 1.2f)) + .2f * sin(a * 2), .2f), eu.z + sin(a) * raio, mx(.42f, .10f, u)};
            }
            rios.get(i).em(l, (float) Math.pow(g, 1.8), 1, 18 * (q + .7f), t * 3, olhos ? .6f : 1);
        }
        Vector3f h = perto(onde, 0, 1.2, 0);
        if (!voou && q >= VOA && !cortado()) {
            voou = true;
            float d = (float) Math.hypot(onde.x - pe.x, onde.z - pe.z);
            for (int i = n(16); i > 0; i--) {
                double a = r.d() * 6.2832, raio = .7 + 1.6 * r.d(), z = r.d() * d * .4;
                rastros.um(t, perto(pe, Math.cos(a) * raio, 2.6 + Math.sin(a) * raio * .8, z), perto(pe, Math.cos(a) * raio, 2 + Math.sin(a) * raio * .8, z + d * .4 + 3 * r.d()), t + .02f + (float) z * .02f + .04f * r.f(), .02f + .02f * r.f());
            }
        }
        if (q > VOA && w < 0 && !cortado()) {
            // the wings leave feathers on the way
            for (int i = agora(r, 2080); i > 0; i--) {
                float s = r.d() < .5 ? -1 : 1, x = .2f + 2.4f * r.f();
                Vector3f p = perto(eu, s * x, 1.3 + .5 * x * (r.d() - .2), -.5);
                soltas.um(t, p, gira(s * (1 + 2 * r.d()), (r.d() - .3) * 2.4, 9 * r.d()), t + .02f, .9f + 1.5f * r.f(), .06f + .07f * r.f(), 3, .3f + .7f * r.f(), piso(p.x, p.z, pe.y));
            }
            if (olhos || alvo >= 0 && com.starkinhon.battlegroundsmod.client.fx.FxAnchor.firstPersonSelf(alvo)) {
                ScreenFx.radialBlur(mundo(h), .18f, 3);
            }
        }
        if (!cortou && w >= -.03f && !cortado()) {
            cortou = true;
            float hora = INI + CORTA;
            talhos.add(new Talho(perto(onde, 0, 1.35, -2.1), gira(-.38, .92, 0), gira(0, 0, 1), 3.4f, 3, 1.15f, .07f, .5f, hora - .03f, 5, -1, true));
            flores.add(new Flor(perto(h, 0, 0, -.5), 2.8f, hora, .45f, 2, .31f));
            for (int i = n(900); i > 0; i--) {
                double a = r.d() * 6.2832, s = Math.sqrt(r.d());
                Vector3f p = perto(h, (r.d() - .5) * .5, (r.d() - .5) * .8, (r.d() - .5) * .4);
                soltas.um(t, p, gira(Math.cos(a) * 9 * s, Math.sin(a) * 3.2 * s + 1, 3 + 9 * r.d() * s), hora + .03f * r.f(), .9f + 1.6f * r.f(), .06f + .07f * r.f(), 3.6f, .3f + .7f * r.f(), piso(p.x, p.z, onde.y));
            }
            riscos.um(t, perto(h, 0, 0, -.32), gira(.92, .39, 0), 1.5f, .085f, hora, .6f);
            for (int i = n(14); i > 0; i--) {
                double a = r.d() * 6.2832;
                riscos.um(t, perto(h, 0, 0, -.3), gira(Math.cos(a), Math.sin(a) * .7, -.2), .3f + .8f * r.f(), .025f, hora + .03f * r.f(), .18f + .16f * r.f());
            }
            Vector3f p = perto(onde, 0, 0, -.5);
            ondas.um(t, p.x, p.z, piso(p.x, p.z, onde.y), 5.4f, hora, .9f);
            treme(h, .15f);
        }
        if (!largou && (q >= SOLTA || cortado() && q > ASAS) && corpo != null) {
            // the wings come apart and their feathers go up slowly
            largou = true;
            for (int i = n(620); i > 0; i--) {
                double s = r.d() < .5 ? -1 : 1, x = Math.pow(r.d(), .7) * 3.2;
                Vector3f p = corpo.transformPosition(v3(s * x, .15 + (x < 1.5 ? .5 : .9) * (r.d() - .35) * (x * .7 + .5), -.3 - .3 * r.d() - .1 * x));
                soltas.um(t, p, gira(s * .8 * r.d(), .3 + 1.5 * r.d(), (r.d() - .5) * .9), t + .05f + .35f * (float) (1 - x / 3.2) + .2f * r.f(), 1 + 1.1f * r.f(), .07f + .09f * r.f(), 1.6f, -.55f - .7f * r.f(), eu.y - 20);
            }
        }
        dobra(h, 5, .5f, cortou ? w : -1, .26f);
        luz(perto(eu, 0, 1.4, w > 0 ? .8 : -.4), .3f, 7.5f, w < 0 ? .42f * su((k - 5) / 8) : Math.max(.36f * (1 - some()), .7f * exp(-w * 5)));
        v.set("uVento", k > 8 ? .7f + (w > 0 ? exp(-w * 2) : 0) : .3f);
        abriu = k > 6.5f;
    }

    @Override
    void veus() {
        float k = q() * 20, some = some();
        if (corpo != null && abriu && some < 1) {
            float voa = su((k - 17.5f) / 2) * (1 - su((k - 21.5f) / 1.5f));
            asas.desenha(this, t, corpo, cl((k - 6.5f) / 8, 0, 1), -.42f * voa + .30f * su((k - 22) / 1.2f) * (1 - su((k - 25) / 6)) + .18f * sin(Math.PI * cl((k - 12) / 6, 0, 1)), some, su((k - 8) / 8));
        }
    }
}
