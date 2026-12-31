// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Corte;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Fita;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Pano;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Regua;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Tecido;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet;

import net.minecraft.world.phys.Vec3;

// The counter (page: guarda.js). The blow dies on the blade, dry and white, and the cloth shivers; the ruler cracks onto whoever
// threw it already locked on the seven, and the answer goes in there.
final class AtoDevolve extends AtoNanami {
    private static final float RESPONDE = .15f, ANG = .34f;
    private final Corte corte = corte(new Corte(NanamiPecas.RESPOSTA, 1.3f, .48f, .26f, .6f, 1, 5.5f, .08f));
    private final Regua re = regua(new Regua(11.9f, ANG));
    private final Fita fita = fita(new Fita(Tecido.PANO, 40));
    private final Pano pano = new Pano(16, 9);
    private final Vector3f aqui = new Vector3f();
    private Alvo alvo;
    private float apara = -1, bate = -1, solta = -1, claro = 1;
    private boolean ha;

    AtoDevolve(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(NanamiNet.CONTRA, dono, pos, dir, 51, agora);
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.GUARD && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == NanamiNet.APAROU && apara < 0) {
            apara = t;
            rumo(dir.x, dir.z);
            alvo = new Alvo((int) c, ANG);
            alvo.onde();
            float[] g = NanamiPecas.GUARDA;
            Vector3f z = new Vector3f(rx, 0, rz), ponta = noCorpo(new Vector3f(g[0], g[1], g[2]), t), cabo = noCorpo(new Vector3f(g[3], g[4], g[5]), t);
            aqui.set(ponta).lerp(cabo, .45f);
            fendas.abre(t, NanamiPecas.mais(aqui, z, .1f), new Vector3f(ponta).sub(cabo).normalize(), 1.5f, .05f, .16f);
            riscos.joga(r, t, NanamiPecas.mais(aqui, z, .12f), z, .95f, .2f, 10, .8f, .3f);
            corte.em(t + RESPONDE);
            sacode(aqui, .4f, 3);
        } else if (fase == NanamiNet.RESPONDEU && alvo != null && bate < 0) {
            bate = t;
            alvo.onde(pos, dir);
            if (!UltCena.quebrou(alvo.id)) {
                bate(alvo, giraCorpo(corte.rumo(), t).normalize(), 3.1f, .12f, .5f, 2.2f, .33f, 20, 5);
            }
            clarao(NanamiPecas.mais(alvo.sete, alvo.d, -.3f), 1.05f, 6, 3.4f);
            borra(alvo.sete, .2f, 4);
            sacode(alvo.p, .9f, 8);
        } else if (fase == NanamiNet.BAIXOU) {
            solta = t;
        }
    }

    @Override
    float fim() {
        return apara > 0 ? apara + 1.7f : solta > 0 ? solta + .25f : INI + 1.8f;
    }

    @Override
    boolean quieto() {
        return apara < 0 || t > apara + 1.1f;
    }

    @Override
    void quadro(double agora) {
        float q = apara < 0 ? -1 : t - apara;
        cor(OURO);
        if (!clareia() && q >= 0 && q < .3f) {
            // the block's own light is white
            v.set("uCorL", 1, .96f, .88f);
            luz(new Vector3f(rx, 0, rz).mul(.3f).add(aqui), .3f, 2.4f, .55f * exp(-q * 14));
        }
        dobra(aqui, 1.6f, .5f, q, RESPONDE);
        if (alvo != null && bate < 0) {
            alvo.onde();
        }
        Matrix4f m = lamina();
        ha = m != null;
        if (ha) {
            Vector3f p = m.transformPosition(new Vector3f(.62f, -.05f, 0)).lerp(m.transformPosition(new Vector3f(-.1f, -.05f, 0)), .85f);
            claro = luzDo(p);
            pano.anda(t, p, .5f, chao(p.x, p.z, p.y - 1.2f, 3) + .03f);
        }
    }

    @Override
    void malhas() {
        if (ha && pano.ha()) {
            solidas = true;
            float some = apara < 0 && solta > 0 ? 1 - su((t - solta) / .2f) : su((fim() - .1f - t) / .3f);
            fita.desenha(this, (u, p, l, n) -> pano.em(t, 1, u, p, l, n), .13f * some * su((t - INI) / .12f) * corta, .5f, claro);
        }
    }

    @Override
    void frente() {
        if (alvo != null && bate < 0) {
            float q = t - apara;
            alvo.regua(re, su(q / .05f), -1, su((q - .05f) / .05f), su((q - RESPONDE - .1f) / .15f));
        }
        corte.desenha(this, t);
        golpes();
    }
}
