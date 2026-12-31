// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Racha;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Rachas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Regua;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Saia;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Collapse on the ground ahead (page: chao.js). The ruler is painted down the street, twenty blocks of it; his fist opens the crack
// over it, gold at the bottom, and then the ground obeys: the slabs come loose, tip and fall in one after the other.
final class AtoChao extends AtoNanami {
    private static final int LINHA = 20;
    private static final float VEL = 46, SOCO = 7 / 20f, ESPERA = 8 / 20f;
    private final Regua re;
    private final Rachas rac;
    private final Saia po;
    private final TojiBlocos.Pele placas = blocos(new TojiBlocos.Pele(this));
    private final TojiBlocos.Voam lascas = blocos(new TojiBlocos.Voam(this)), pedras = blocos(new TojiBlocos.Voam(this));
    private float soco = -1;
    // nothing breaks here: the crack stays and fades by itself
    private boolean inteiro;

    AtoChao(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(NanamiNet.CHAO, dono, pos, dir, 12, agora);
        float meio = LINHA / 2f;
        re = regua(new Regua(this, 0, meio, false, 0, LINHA, .16f, .8f, (float) Math.PI / 2, .15f, 3.3f));
        rac = racha(new Rachas(List.of(new Racha(0, 0, 0, LINHA, .17f, 17, true)), VEL, .55f, true, 8, .22f, (x, z) -> piso(x, z, .035f)));
        placas();
        for (int i = 0; i < 26; i++) {
            double a = r.d() * 2 * Math.PI, f = 1.5 + 4 * r.d();
            Vector3f p = la(sin(a) * .8f, 0, (float) Math.cos(a) * .8f);
            lascas.mais(p.x, pe.y - .5f, p.z, new Vector3f(sin(a) * (float) f, 2.5f + 4 * r.f(), (float) (Math.cos(a) * f)), .02f * r.f(), .05f + .11f * r.f() * r.f(), pe.y, r.f());
        }
        lascas.fecha();
        for (int i = 0; i < 130; i++) {
            float u = r.f() * LINHA, s = r.f() < .5f ? -1 : 1;
            Vector3f p = piso(s * r.f() * 1.3f, u, 0);
            pedras.mais(p.x, p.y - .5f, p.z, GokuPecas.vira(s * (1 + 3 * r.d()), 3.5 + 5 * r.d(), (r.d() - .3) * 3, rx, rz), u / 20 + .04f * r.f(), .06f + .20f * r.f() * r.f(), p.y - 1, r.f());
        }
        pedras.fecha();
        float[][][] lados = new float[2][46][];
        for (int k = 0; k < 2; k++) {
            int s = k * 2 - 1;
            for (int i = 0; i < 46; i++) {
                float z = i / 45f * LINHA;
                Vector3f p = piso(s * (1.25f + .3f * sin(i * 1.3)), z, 0);
                lados[k][i] = new float[] {p.x, p.y, p.z, s * rz, -s * rx, Math.max(0, z - .5f) / 20};
            }
        }
        po = saia(new Saia(List.of(lados), .95f, .95f, 1.5f));
    }

    // The skin of the street along the crack, in the order it gives way.
    private void placas() {
        Vector3f a = la(0, 0, 0), b = la(0, 0, LINHA);
        int ox = Mth.floor(ancora.x), oz = Mth.floor(ancora.z);
        for (int x = Mth.floor(Math.min(a.x, b.x)) - 3; x <= Math.max(a.x, b.x) + 3; x++) {
            for (int z = Mth.floor(Math.min(a.z, b.z)) - 3; z <= Math.max(a.z, b.z) + 3; z++) {
                float dx = x + .5f - pe.x, dz = z + .5f - pe.z, lado = dx * rz - dz * rx, frente = dx * rx + dz * rz;
                if (Math.abs(lado) > 1.9f || frente < -.8f || frente > LINHA + .8f || r.f() > .95f) {
                    continue;
                }
                // it tips into the crack and a little ahead
                float l = (float) Math.hypot(lado, .35f), fx = (-lado * rz + .35f * rx) / l, fz = (lado * rx + .35f * rz) / l;
                placas.mais(ox + x, oz + z, chao(pe.x + dx, pe.z + dz, pe.y, 1.7f), .6f, Math.max(0, frente - 1.2f) / 20 + .05f * r.f(), (float) Math.atan2(fz, fx), .35f * (.3f + r.f()), .35f + .75f * r.f(), .15f + .55f * r.f(),
                        r.f() < .3f ? .62f : .97f, r.f());
            }
        }
        placas.fecha();
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase != NanamiNet.SOCOU || soco >= 0) {
            return;
        }
        soco = t;
        inteiro = b > .5f;
        riscos.joga(r, t, new Vector3f(pe).add(0, .12f, 0), CIMA, 2.1f, .34f, 20, .16f);
        sacode(pe, .9f, 8);
    }

    @Override
    float fim() {
        return (soco < 0 ? INI + SOCO + .4f : soco + ESPERA) + 3.6f;
    }

    @Override
    boolean quieto() {
        return false;
    }

    @Override
    void quadro(double agora) {
        float q = soco < 0 ? -1 : t - soco;
        if (q < 0) {
            luz(new Vector3f(pe).add(0, .55f, 0), .3f, 4.2f, .25f * su((t - INI - SOCO + .04f) / .12f));
        } else {
            // the light goes with the head of the crack
            luz(piso(0, Math.min(q * VEL, LINHA * .85f), .55f), .3f, 4.2f, .75f * exp(-q * 2.4f));
            luz2(new Vector3f(pe).add(0, .4f, 0), 3.4f, .9f * exp(-q * 6));
        }
        v.set("uVento", q > 0 ? .8f * exp(-q * 3) : 0);
    }

    @Override
    boolean terra() {
        if (soco < 0) {
            return false;
        }
        float q = t - soco, w = q - ESPERA;
        boolean ha = lascas.desenha(q);
        if (!inteiro && w > 0) {
            ha |= pedras.desenha(w);
            placas.desenha("nn_placa", w, 3.6f);
            ha = true;
        }
        return ha;
    }

    @Override
    void malhas() {
        rente(() -> {
            float[] m = NanamiPecas.mede(t, INI + .02f, INI + SOCO - .04f);
            float q = soco < 0 ? -1 : t - soco;
            if (soco >= 0) {
                rac.desenha(this, q, cl((fim() - .2f - t) / .8f, 0, 1));
            }
            re.desenha(this, m[0], m[1], m[2], soco < 0 ? 1 - corta : su((q - .02f) / .22f));
        });
    }

    @Override
    void frente() {
        golpes();
        if (soco >= 0 && !inteiro) {
            po.desenha(this, t - soco - ESPERA);
        }
    }
}
