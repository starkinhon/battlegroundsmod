// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Racha;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Rachas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Regua;
import com.starkinhon.battlegroundsmod.client.fx.ult.NanamiPecas.Saia;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.NanamiNet;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Collapse round him (page: roda.js). The ruler closes in a circle at his feet; ten cracks leave by its ten marks, seven dark and
// three lit, and the street goes down ring after ring with the slabs tipping to the middle.
final class AtoRoda extends AtoNanami {
    private static final float R = 10, SOCO = 7 / 20f, ANEL = 2.45f;
    private final Regua re;
    private final Rachas rac;
    private final List<Racha> dez = new ArrayList<>();
    private final Saia po;
    private final TojiBlocos.Pele placas = blocos(new TojiBlocos.Pele(this));
    private final TojiBlocos.Voam pedras = blocos(new TojiBlocos.Voam(this));
    private Rachas embaixo;
    private float soco = -1;
    private boolean inteiro;

    AtoRoda(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(NanamiNet.RODA, dono, pos, dir, 40, agora);
        re = regua(new Regua(this, 0, 0, false, ANEL, (float) (2 * Math.PI) * ANEL * .995f, .085f, .42f, (float) Math.PI * .6f, .075f, 5.1f));
        for (int i = 0; i < 10; i++) {
            float a = (float) (Math.PI / 2 - (i / 10. - .5) * 2 * Math.PI);
            dez.add(new Racha(Mth.cos(a) * .4f, -Mth.sin(a) * .4f, (float) Math.PI / 2 + a, R * (.93f + .16f * r.f()), i > 6 ? .15f : .12f, 6 + (int) (3 * r.f()), i > 6));
        }
        rac = racha(new Rachas(dez, 60, .7f, true, 15, .26f, (x, z) -> piso(x, z, .035f)));
        pele(this, placas, r, R, d -> d < .34f ? 0 : .07f + .24f * d, .8f, AtoRoda::hora);
        voa(this, pedras, r, 200, R, 46);
        po = saia(new Saia(List.<float[][]>of(roda(this, R * .92f, .42f, 110)), 1.15f, 1.7f, 3.2f));
    }

    // When the ground gives way that far from him, since the punch.
    static float hora(float d) {
        return .01f + Math.max(0, d - 2.6f) / (R - 2.6f) * .45f;
    }

    interface Conta {
        float de(float d);
    }

    // The skin of a round hole that falls to its middle: dens of it, by how far out (0 to 1).
    static void pele(AtoNanami a, TojiBlocos.Pele l, UltGl.Sorte r, float raio, Conta dens, float pulo, Conta hora) {
        int ox = Mth.floor(a.ancora.x), oz = Mth.floor(a.ancora.z), n = Mth.ceil(raio) + 1;
        for (int x = Mth.floor(a.pe.x) - n; x <= a.pe.x + n; x++) {
            for (int z = Mth.floor(a.pe.z) - n; z <= a.pe.z + n; z++) {
                float dx = a.pe.x - x - .5f, dz = a.pe.z - z - .5f, d = (float) Math.hypot(dx, dz);
                if (d > raio || r.f() > dens.de(d / raio)) {
                    continue;
                }
                l.mais(ox + x, oz + z, a.pe.y, 1.7f, hora.de(d) + .05f * r.f(), (float) Math.atan2(dz, dx), pulo * (.3f + r.f()), .35f + .75f * r.f(), .15f + .55f * r.f(), r.f() < .3f ? .62f : .97f, r.f());
            }
        }
        l.fecha();
    }

    // What it throws: small stones from everywhere and, near the rim, whole pieces.
    static void voa(AtoNanami a, TojiBlocos.Voam l, UltGl.Sorte r, int miudas, float raio, int grandes) {
        for (int i = 0; i < miudas + grandes; i++) {
            boolean grande = i >= miudas;
            double an = r.d() * 2 * Math.PI, d = grande ? raio * (.5 + .45 * r.d()) : raio * Math.sqrt(r.d()), f = grande ? 3 + 5 * r.d() : 2 + 6 * r.d();
            float x = (float) (Math.cos(an) * d) + a.pe.x, z = (float) (Math.sin(an) * d) + a.pe.z, y = a.chao(x, z, a.pe.y, 2);
            l.mais(x, y - .5f, z, new Vector3f((float) (Math.cos(an) * f), (grande ? 5 : 4) + 6.5f * r.f(), (float) (Math.sin(an) * f)), hora((float) d * R / raio) * raio / R + .03f * r.f(),
                    grande ? .4f + .5f * r.f() : .07f + .28f * r.f() * r.f(), d < raio * .6f ? a.pe.y - 2 : y, r.f());
        }
        l.fecha();
    }

    // A ring of dust round him.
    static float[][] roda(AtoNanami a, float raio, float quando, int n) {
        float[][] p = new float[n + 1][];
        for (int i = 0; i <= n; i++) {
            float an = i / (float) n * Mth.TWO_PI, c = Mth.cos(an), s = Mth.sin(an), x = a.pe.x + c * raio, z = a.pe.z + s * raio;
            p[i] = new float[] {x, a.chao(x, z, a.pe.y, 1.7f), z, c, s, quando};
        }
        return p;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase != NanamiNet.SOCOU || soco >= 0) {
            return;
        }
        soco = t;
        inteiro = b > .5f;
        riscos.joga(r, t, new Vector3f(pe).add(0, .2f, 0), CIMA, 4.6f, .36f, 30, .10f);
        borra(pe, .25f, 4);
        sacode(pe, 1.1f, 9);
    }

    @Override
    float fim() {
        return (soco < 0 ? INI + SOCO + .4f : soco) + 3.4f;
    }

    @Override
    void quadro(double agora) {
        float q = soco < 0 ? -1 : t - soco;
        luz(new Vector3f(pe).add(0, q > 0 ? 1.7f : .5f, 0), .3f, q < 0 ? 3 : 7.5f, q < 0 ? .28f * su((t - INI - SOCO + .04f) / .12f) : exp(-q * 3.2f));
        v.set("uVento", q > 0 ? 1.4f * exp(-q * 2.5f) : 0);
        dobra(new Vector3f(pe).add(0, .3f, 0), 11, .35f, q, .3f);
        if (q > .6f && embaixo == null && !inteiro && cedeu(R * .4f)) {
            // the same ten at the bottom, once it is all open
            List<Racha> l = new ArrayList<>();
            for (Racha o : dez) {
                l.add(new Racha(o.x(), o.z(), o.rumo(), R * .86f, o.ouro() ? .16f : .10f, 3, o.ouro()));
            }
            embaixo = racha(new Rachas(l, 60, .5f, true, 15, .16f, this::fundo, true));
        }
    }

    @Override
    boolean terra() {
        float q = soco < 0 ? -1 : t - soco;
        if (q <= 0 || inteiro) {
            return false;
        }
        pedras.desenha(q);
        placas.desenha("nn_placa", q, 3.4f);
        return true;
    }

    @Override
    void malhas() {
        float q = soco < 0 ? -1 : t - soco, some = cl((fim() - .2f - t) / .8f, 0, 1);
        rente(() -> {
            if (q > 0) {
                rac.desenha(this, q, some);
            }
            if (embaixo != null) {
                embaixo.desenha(this, q - .5f, some);
            }
            float[] m = NanamiPecas.mede(t, INI + .02f, INI + SOCO - .04f);
            re.desenha(this, m[0], m[1], m[2], soco < 0 ? 1 - corta : su((q - .02f) / .16f));
        });
    }

    @Override
    void frente() {
        golpes();
        if (soco >= 0 && !inteiro) {
            po.desenha(this, t - soco);
        }
    }
}
