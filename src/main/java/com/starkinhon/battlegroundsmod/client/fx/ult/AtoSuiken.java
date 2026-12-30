// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Bolhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Coroas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Rastro;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Riscos;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Suiken (Z), the drunken fist: no energy at all, only the air his hands drag, the air each blow bursts in its own way, the earth
// under his feet and the bubbles of a drunk. It never touches the light of the place.
final class AtoSuiken extends AtoMestre {
    private static final float[] PASSOS = {4, 9.5f, 17.5f, 35.5f, 53}, LARGA = {.42f, .5f, .6f, .7f, .62f}, SEM = {31, 35, 39, 43, 47};

    private final Rastro direita = new Rastro(new float[] {tk(17.4f), tk(19.2f), .10f}, new float[] {tk(36.3f), tk(38.3f), .12f}, new float[] {tk(53.6f), tk(55.4f), .09f}),
            esquerda = new Rastro(new float[] {tk(20.6f), tk(22.3f), .10f}, new float[] {tk(53.4f), tk(55.5f), .10f}), perna = new Rastro(new float[] {tk(39.6f), tk(42), .12f});
    private final Coroas coroas = new Coroas();
    private final Casca rasteira = new Casca("km_rasteira", 54, 18, 1), tora = new Casca("km_tora", 60, 60, 1);
    private final Bolhas bolhas = new Bolhas();
    private final Riscos riscos = new Riscos(.9f, false);
    private final Pedrinhas pedras = new Pedrinhas(this, 22);
    private final Espaco dele = new Espaco(), chaoE = new Espaco(), toraE = new Espaco();
    private boolean combo;
    private float bolha = tk(1), varre = -1, empurra = -1, bateu = -9, forca, raio;
    private final Vector3f onde = new Vector3f();

    AtoSuiken(int dono, Vec3 pos, Vec3 dir, boolean combo, double agora) {
        super("anel", GokuNet.SUIKEN, dono, pos, dir, 77 + dono, agora);
        this.combo = combo;
        lote(bolhas.l);
        lote(riscos.l);
        lote(pedras.l);
    }

    // 1 a blow: pos the feet of who takes it, dir the way of it, b which one; 2 nobody left to hit
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 2) {
            combo = false;
        } else if (fase == 1) {
            golpe((int) b, rel(pos), dir);
        }
    }

    private void golpe(int k, Vector3f p, Vec3 dir) {
        rumo(dir.x, dir.z);
        Espaco e = new Espaco().poe(p, rx, rz);
        bateu = t;
        onde.set(p).add(0, 1.3f, 0);
        forca = k == 4 ? .6f : .35f;
        raio = k == 4 ? 3.2f : 1.5f;
        switch (k) {
            case 0 -> coroa(coroas, e, new float[] {-.1f, 1.42f, -.32f}, new float[] {.55f, .1f, .8f}, .95f, .45f, 2.3f, .3f, false, t, .28f);
            case 1 -> coroa(coroas, e, new float[] {.12f, 1.55f, -.32f}, new float[] {-.7f, .35f, .6f}, .78f, .95f, 7.1f, -.6f, false, t, .26f);
            case 2 -> coroa(coroas, e, new float[] {0, 1.35f, -.32f}, new float[] {.25f, -.12f, 1}, 1.35f, .3f, 11.4f, 1.7f, false, t, .34f);
            case 3 -> {
                coroa(coroas, e, new float[] {0, .15f, -.1f}, new float[] {-.5f, .9f, .3f}, 1, .55f, 15.2f, 0, true, t, .42f);
                pedrinhas(pedras, e, 14, 0, -.4f, t, 2, 3, 1);
            }
            default -> {
                empurra = t;
                Vector3f eu = pes();
                Vector3f vai = new Vector3f(p).sub(eu);
                rumo(vai.x, vai.z);
                toraE.poe(eu, rx, rz);
                coroa(coroas, e, new float[] {0, 1.3f, -.3f}, new float[] {0, .06f, 1}, 2.3f, .28f, 20.7f, .4f, false, t, .36f);
                if (temChao(p, .8f)) {
                    coroa(coroas, e, new float[] {0, .1f, 0}, new float[] {0, 1, .25f}, 2.5f, .16f, 26.3f, 0, true, t, .8f);
                    pedrinhas(pedras, e, 34, 0, .3f, t, 2.6f, 0, 6);
                }
                for (int i = n(26); i > 0; i--) {
                    double a = r.d() * 6.283, q = .25 + .95 * r.d();
                    float x = (float) (Math.cos(a) * q), y = (float) (1.3 + Math.sin(a) * q * .85), z = -.9f + 1.2f * r.f();
                    riscos.um(t, e.fora(x * .7f, y, z), e.fora(x * 1.35f, Math.max(.15f, 1.3f + (y - 1.3f) * 1.35f), z + 3.2f + 3.6f * r.f()), t + .07f * r.f(), .22f + .16f * r.f(), (float) (.010 + .020 * r.d() * r.d()));
                }
                quadros("b", 0xFFFFFF, onde);
                borra(onde, .22f, 3);
            }
        }
    }

    @Override
    float fim() {
        return tk(80) + 2;
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        empurra(onde, raio, forca, t - bateu, raio > 3 ? .3f : .25f);
        LivingEntity e = vivo();
        if (e == null || cortado()) {
            return;
        }
        Vector3f eu = pes(), f = corpoFrente(e);
        dele.poe(eu, f.x, f.z);
        if (combo) {
            ve(direita, e, 0, -12.5f, -5);
            ve(esquerda, e, 1, -12.5f, -5);
            ve(perna, e, 2, -12, -6);
            if (temChao(eu, .6f)) {
                for (int i = 0; i < 5; i++) {
                    if (passou(PASSOS[i])) {
                        float s = i % 2 == 0 ? -1 : 1;
                        coroa(coroas, dele, new float[] {s * .18f, .05f, .15f}, new float[] {s * .3f, 1, -.2f}, LARGA[i], .3f, SEM[i], 0, true, t, .38f + .05f * i);
                        pedrinhas(pedras, dele, 5, 0, 0, t, 1, 0, -.6f);
                    }
                }
                if (passou(40)) {
                    varre = t;
                    chaoE.poe(eu, f.x, f.z);
                }
            }
        }
        if (n > 78) {
            return;
        }
        if (passou(6)) {
            soluco(e);
        }
        for (int i = 0; i < 4 && t >= bolha; i++) {
            Vector3f p = osso(e, 5, (r.f() - .5f) * 7, 7 + 2 * r.f(), (r.f() - .5f) * 6);
            if (p == null) {
                p = dele.fora((r.f() - .5f) * .5f, e.getEyeHeight() + .3f, .2f);
            }
            bolhas.uma(t, p, dele.gira((r.f() - .5f) * .5f, .55f + .6f * r.f(), (r.f() - .5f) * .5f), t, .9f + 1.1f * r.f(), .030f + .085f * (float) Math.pow(r.d(), 1.8), .04f + .08f * r.f(), 2.4f + 3 * r.f());
            bolha = Math.max(bolha + .06f + .17f * r.f(), t - .1f);
        }
    }

    // The big one comes out of his mouth with the hiccup, and three small ones behind it.
    private void soluco(LivingEntity e) {
        Vector3f p = osso(e, 5, 0, 1.2f, 4.3f);
        if (p == null) {
            p = dele.fora(0, e.getEyeHeight() - .25f, .9f);
        }
        bolhas.uma(t, p, dele.gira(-.75f, .495f, 1.1f), t, 1.5f, .21f, .06f, 2.6f);
        float[][] l = {{.07f, .5f, .04f, .9f}, {.045f, .8f, .09f, .7f}, {.095f, .3f, .15f, 1.2f}};
        for (float[] q : l) {
            bolhas.uma(t, p, dele.gira(q[1] - .7f, .835f, 1.3f), t + q[2], q[3], q[0], .05f, 4 + q[1]);
        }
    }

    private void ve(Rastro l, LivingEntity e, int parte, float ponta, float pulso) {
        Vector3f a = osso(e, parte, 0, ponta, .5f), b = osso(e, parte, 0, pulso, .5f);
        if (a != null && b != null) {
            l.ve(t, a, b);
        }
    }

    @Override
    void malhas() {
        solidas = !pedras.l.vazio();
        soltos(pedras.l);
    }

    @Override
    void frente() {
        float s = varre < 0 ? -1 : (t - varre) / .62f, q = empurra < 0 ? -1 : (t - empurra) / .42f;
        if (s > 0 && s < 1) {
            rasteira.u.set("uP", 0, .02f, 0).set("uA", -1.75f, .95f, 1.02f, .12f + .88f * eo((t - varre) / .16f, 2)).set("uK", Math.max(0, (t - varre - .075f) / .54f));
            rasteira.desenha(this, chaoE);
        }
        coroas.desenha(this, t);
        if (q > 0 && q < 1) {
            tora.u.set("uP", 0, 1.36f, .75f).set("uE", 1.2f + 4.2f * eo((t - empurra) / .22f, 2.4f), .95f, .75f * su((q - .15f) / .85f), 0).set("uK", q);
            tora.desenha(this, toraE);
        }
        if (!cortado()) {
            direita.desenha(this, t, null);
            esquerda.desenha(this, t, null);
            perna.desenha(this, t, null);
        }
        soltos(riscos.l, bolhas.l);
    }

    @Override
    void livra() {
        super.livra();
        coroas.livra();
        rasteira.livra();
        tora.livra();
        direita.livra();
        esquerda.livra();
        perna.livra();
    }
}
