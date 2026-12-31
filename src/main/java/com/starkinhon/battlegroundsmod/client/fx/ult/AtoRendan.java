// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Leva;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Uzumaki;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Uzumaki Naruto Rendan (C): each kick lifts a spring of wind round whoever takes it, bigger than the one before; the heel comes
// down scratching the air and the ground answers with a snail of earth.
final class AtoRendan extends AtoNaruto {
    private static final float SOBE = 4.6f;

    private final Fitas[] mola = new Fitas[4];
    private final Uzumaki[] pes = new Uzumaki[4];
    private final float[] quando = {-1, -1, -1, -1}, onde = new float[4];
    private final Fitas risco = fitas(NarutoPecas.VENTO, 8), sai = fitas(NarutoPecas.VENTO, 9);
    private final Uzumaki cai = giro(NarutoPecas.VENTO, 1.6f), onda = giro(NarutoPecas.TERRA, 2.1f);
    private final Poeira poeira = poeira(6);
    private final Voo pedras = new Voo(41, 22);
    private final int alvo;
    private final Vector3f a, p = new Vector3f();
    private final boolean temChao;
    private float calcanhar = -1, bateu = -1;

    AtoRendan(int dono, Vec3 pos, Vec3 dir, int alvo, double agora) {
        super(NarutoNet.RENDAN, dono, pos, dir, 41, agora, AZUL);
        this.alvo = alvo;
        a = new Vector3f(pe);
        a.y = chao(a.x, a.z, a.y, 1.5f);
        temChao = temChao(a, .6f);
        p.set(pe);
        for (int i = 0; i < 4; i++) {
            mola[i] = fitas(NarutoPecas.VENTO, i);
            pes[i] = giro(new Uzumaki(NarutoPecas.VENTO, 1.5f + .2f * i, 14, 0));
        }
        if (temChao) {
            float[][] fora = {{.9f, -.5f}, {-.9f, -.5f}, {.9f, .6f}, {-.9f, .6f}};
            for (int i = 0; i < 4; i++) {
                poeira.leva(r, t, n(5), perto(a, fora[i][0], 0, fora[i][1]), INI + (18 + 6 * i) / 20f, .05f, .3f, false, 2.4f, .4f, .5f, .15f, -1, 0, .05f);
            }
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            int i = Math.max(0, Math.min(3, (int) valor));
            quando[i] = t;
            onde[i] = rel(pos).y;
            mola[i].joga(r, t, n(9 + 3 * i), new Leva(t, .06f, .40f + .03f * i, .35f, .85f + .22f * i, .75f + .12f * i, -.5f, 1.9f + .35f * i, .5f, .5f, .085f + .012f * i, .55f, i % 2 == 1 ? -1 : 1));
            estala(p, 0xF5F7FF, .06f + .015f * i, 2, 0, 0);
        } else if (fase == 2) {
            calcanhar = t;
            risco.joga(r, t, n(14), new Leva(t, .16f, .30f, .95f, .35f, .22f, 1.4f, -4.2f, 1.2f, .10f, .7f));
            estala(p, 0xF5F7FF, 0, 1, .12f, 6);
        } else if (fase == 3) {
            bateu = t;
            sai.joga(r, t, n(12), new Leva(t, .02f, .42f, .4f, 2.8f, .3f, .1f, .9f, 0, .13f, .6f));
            if (temChao) {
                poeira.leva(r, t, n(34), a, t, .05f, 1.2f, true, 9.5f, 2.6f, 1.2f, .5f, -1, 0, .05f);
                cacos();
            }
            estala(a, 0xFFF7EB, .16f, 3, .26f, 4);
        }
    }

    // bits of the very ground he fell on
    private void cacos() {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        for (int i = n(22); i > 0; i--) {
            double ang = r.d() * 6.283, f = 2 + 4 * r.d(), x = Math.sin(ang), z = Math.cos(ang);
            BlockPos b = BlockPos.containing(ancora.x + a.x + x * .7, ancora.y + a.y - .5, ancora.z + a.z + z * .7);
            pedras.poe(ancora, level.getBlockState(b), new Vector3f(a.x + (float) x * .5f, a.y + .1f, a.z + (float) z * .5f), new Vector3f((float) (x * f), 4 + 4 * r.f(), (float) (z * f)), t, .06f + .13f * r.f() * r.f());
        }
    }

    @Override
    float fim() {
        return bateu < 0 ? falou + 1.6f : bateu + (pedras.quantas() > 0 ? 4.5f : 1.7f);
    }

    @Override
    boolean quieto() {
        return quando[0] < 0 || bateu > 0 && t > bateu + 1.05f;
    }

    @Override
    void pedras(Vec3 cam) {
        pedras.desenha(ancora, cam, t);
    }

    @Override
    void quadro(double agora) {
        Entity e = quem(alvo);
        if (e != null) {
            p.set(rel(e.getPosition(UltCena.parcial())));
        }
        pedras.anda(ancora, t, dt);
        luz(p, .3f, 1, 0);
        float w = bateu < 0 ? -1 : t - bateu;
        v.set("uVento", w > 0 ? 1.3f * exp(-w * 2.5f) : .4f);
        for (int i = 0; i < 4; i++) {
            dobra(new Vector3f(p.x, onde[i] + .7f, p.z), 2, .4f, quando[i] < 0 ? -1 : t - quando[i], .2f);
        }
        dobra(new Vector3f(a).add(0, .5f, 0), 4.6f, .75f, w, .32f);
    }

    @Override
    void frente() {
        float b = calcanhar < 0 ? -1 : t - calcanhar, w = bateu < 0 ? -1 : t - bateu;
        if (w > 0 && temChao) {
            onda.desenha(this, t, new Vector3f(a).add(0, .08f, 0), CIMA, .8f + 3 * eo(w / .6f, 2), .02f, cl(w / .85f, 0, 1), t * 6 - 2 * w, .85f, .2f + .5f * cl(w / .8f, 0, 1));
        }
        for (int i = 0; i < 4; i++) {
            float q = quando[i] < 0 ? -1 : t - quando[i];
            if (q < 0) {
                continue;
            }
            pes[i].desenha(this, t, new Vector3f(p.x, onde[i] + .45f, p.z), CIMA, .3f + (.85f + .22f * i) * eo(q / .18f, 3), .5f, cl(q / .30f, 0, 1), (i % 2 == 1 ? -1 : 1) * t * 12, corta, .12f + .5f * cl(q / .3f, 0, 1));
            mola[i].desenha(this, t, new Vector3f(p).add(0, .5f, 0), CIMA, corta, 1);
        }
        if (b >= 0) {
            cai.desenha(this, t, new Vector3f(p.x, a.y + SOBE + 1.1f, p.z), new Vector3f(0, -1, 0), .4f + 1.3f * eo(b / .15f, 3), -.35f, cl(b / .28f, 0, 1), t * 13, corta, .15f + .4f * cl(b / .3f, 0, 1));
            risco.desenha(this, t, new Vector3f(p).add(0, .9f, 0), CIMA, corta, 1);
        }
        sai.desenha(this, t, new Vector3f(a).add(0, .1f, 0), CIMA);
        po();
    }
}
