// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Coroas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Rastro;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Riscos;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The drunk's crooked palm (Z again, or a dodge): the fist that missed cuts the air where his head was, and the air bursts in the
// other's belly. One act a palm, never on the same side by rule.
final class AtoPalma extends AtoMestre {
    private final boolean outro, esquiva, palma;
    private final Rastro mao = new Rastro(new float[] {INI, tk(2.4f), .10f}), soco = new Rastro(new float[] {INI, INI + .12f, .13f});
    private final Coroas coroas = new Coroas();
    private final Riscos riscos = new Riscos(.9f, false);
    private final Pedrinhas pedras = new Pedrinhas(this, 22);
    private final Espaco dele = new Espaco();
    private final Vector3f onde;
    private final float longe;

    // pos: the feet of the other, dir: from him to the other, lado: 0 or 1, c: 0 a palm, 1 a dodge and a palm, 2 only a dodge
    AtoPalma(int dono, Vec3 pos, Vec3 dir, float lado, int c, double agora) {
        super("anel", GokuNet.PALMA, dono, pos, dir, 31 + (int) (agora * 20) % 997, agora);
        outro = lado > .5f;
        esquiva = c > 0;
        palma = c < 2;
        lote(riscos.l);
        lote(pedras.l);
        onde = new Vector3f(pe).add(0, 1.25f, 0);
        longe = (float) dir.horizontalDistance();
        Vector3f eu = new Vector3f(pe).sub((float) dir.x, (float) dir.y, (float) dir.z);
        dele.poe(eu, rx, rz);
        if (palma) {
            Espaco e = new Espaco().poe(pe, rx, rz);
            if (outro) {
                coroa(coroas, e, new float[] {.08f, 1.3f, -.3f}, new float[] {-.35f, .4f, .9f}, 1.35f, .28f, 9.9f, -1.1f, false, t, .34f);
            } else {
                coroa(coroas, e, new float[] {-.05f, 1.2f, -.3f}, new float[] {.2f, .15f, 1}, 1.15f, .5f, 3.7f, .8f, false, t, .3f);
            }
            for (int i = n(outro ? 15 : 11); i > 0; i--) {
                double a = r.d() * 6.283, q = .2 + .5 * r.d();
                float x = (float) (Math.cos(a) * q), y = (float) (1.25 + Math.sin(a) * q);
                riscos.um(t, e.fora(x, y, -.1f + .5f * r.f()), e.fora(x * 1.7f, Math.max(.2f, 1.25f + (y - 1.25f) * 1.7f), 1.5f + 1.7f * r.f()), t + .04f * r.f(), .17f + .12f * r.f(), (float) (.009 + .014 * r.d() * r.d()));
            }
            if (temChao(pe, .8f)) {
                pedrinhas(pedras, e, 8, 0, .4f, t + .08f, 1.2f, 0, 2.5f);
            }
        }
        if (esquiva && temChao(eu, .8f)) {
            float s = outro ? 1 : -1;
            coroa(coroas, dele, new float[] {s * .36f, .05f, .08f}, new float[] {s * .5f, 1, outro ? .1f : 0}, outro ? .66f : .55f, outro ? .25f : .35f, outro ? 18 : 13, 0, true, t, outro ? .46f : .42f);
            pedrinhas(pedras, dele, 6, s * .36f, 0, t, 1.1f, s, 0);
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    @Override
    float fim() {
        return INI + 1.4f;
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        if (!palma) {
            return;
        }
        empurra(onde, 1.9f, .45f, t - INI, .26f);
        LivingEntity e = vivo();
        Vector3f a = osso(e, 0, 0, -12.5f, .5f), b = osso(e, 0, 0, -4.5f, .5f);
        if (a != null && b != null) {
            mao.ve(t, a, b);
        }
    }

    // The punch that finds nobody: from the other's shoulder to beside his head.
    private Vector3f[] passa(float q) {
        float s = outro ? 1 : -1, k = su((q - INI) / .12f), x = mx(s * .34f, -s * .06f, k), y = mx(1.32f, 1.56f, k) + .08f * sin(k * Math.PI), z = mx(longe - .3f, .12f, k);
        return new Vector3f[] {dele.fora(x, y, z), dele.fora(x + s * .05f, y - .13f, z + .22f)};
    }

    @Override
    void malhas() {
        solidas = !pedras.l.vazio();
        soltos(pedras.l);
    }

    @Override
    void frente() {
        coroas.desenha(this, t);
        if (palma) {
            mao.desenha(this, t, null);
        }
        if (esquiva) {
            soco.desenha(this, t, this::passa);
        }
        soltos(riscos.l);
    }

    @Override
    void livra() {
        super.livra();
        coroas.livra();
        mao.livra();
        soco.livra();
    }
}
