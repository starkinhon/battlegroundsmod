// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

// Shigaraki's Fim do Mundo (forja/ults-camera/site/golpes/shigaraki.js): the sky dries at the pace of the ground, the wall of dust
// that rides the front hides the sun, and every block it takes leaves flakes of ash at the moment it goes. The front runs at the
// server's speed and reach (EndFx).
final class AtoFim extends UltAto {
    private static final int CINZAS = 5200;

    private float toca = -1, vel = 24, alcance = 150;
    private Vector3f imp = new Vector3f();
    private Mesh cinzas;
    private int quantas;

    AtoFim(int dono, Vec3 onde, double agora) {
        super("fim", dono, onde, agora);
        bloom = .16f;
        v.set("uAmb", .8f, .74f, .66f).set("uDes", .5f).set("uForma", 1).set("uR", 170).set("uFog", 140, 215);
    }

    // The five fingers on the ground.
    void toca(Vec3 onde, float vel, float alcance, boolean quebra, double agora) {
        if (toca >= 0 || cortado()) {
            return;
        }
        onde = UltCena.piso(this, onde);
        muda(new Vec3(onde.x, Math.floor(onde.y + .01), onde.z));
        tempo(agora);
        toca = t;
        imp = rel(onde);
        this.vel = Math.max(1, vel);
        this.alcance = alcance;
        if (quebra) {
            espalha();
        }
    }

    boolean espera() {
        return toca < 0 && !cortado();
    }

    private void espalha() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        UltGl.Sorte r = new UltGl.Sorte(71);
        float[] a = new float[CINZAS * 4], b = new float[CINZAS * 4];
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        int n = 0;
        for (int i = 0; i < CINZAS * 3 && n < CINZAS; i++) {
            double an = r.d() * 6.2832, d = alcance * Math.sqrt(r.d());
            // more of it where it can be seen
            if (d > 120 && r.d() < .6 || d < 2.4) {
                continue;
            }
            float x = imp.x + (float) (Math.cos(an) * d), z = imp.z + (float) (Math.sin(an) * d), topo = UltCena.chao(ancora, x, z, -999);
            if (topo < -60) {
                continue;
            }
            // half on what stands (houses, trees), half on the ground it eats
            float y = topo - r.f() * Math.min(3, Math.max(2, topo + 2));
            at.set(ancora.x + x, ancora.y + y, ancora.z + z);
            if (level.getBlockState(at).isAir()) {
                continue;
            }
            a[n * 4] = x;
            a[n * 4 + 1] = y;
            a[n * 4 + 2] = z;
            a[n * 4 + 3] = (float) (d * .97 + Math.max(y, 0) * 2 + 11) / vel + r.f() * .3f;
            float sai = 1 + r.f() * 2.4f;
            b[n * 4] = (float) Math.cos(an) * sai;
            b[n * 4 + 1] = .3f + r.f();
            b[n * 4 + 2] = (float) Math.sin(an) * sai;
            b[n * 4 + 3] = r.f();
            n++;
        }
        quantas = n;
        if (n > 0) {
            cinzas = UltGl.cube().each(3, 4, a).each(4, 4, b);
        }
    }

    @Override
    float fim() {
        return toca < 0 ? t + 10 : toca + 11.1f;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("shig.fim");
    }

    @Override
    boolean cobre(String skill) {
        return !cortado() && skill.equals("shig.fim");
    }

    @Override
    void poseCortou(double agora) {
        if (toca < 0) {
            corta(agora);
        }
    }

    @Override
    void pesa(float w) {
        float[] s = v.all("uSeco");
        v.set("uSeco", s[0], s[1] * w);
    }

    @Override
    void quadro(double agora) {
        if (toca < 0 && t > INI + 3) {
            corta(agora);
        }
        float q = toca < 0 ? -1 : t - toca, r = Math.max(0, q * vel);
        boolean corre = q > 0;
        // the sky comes back at the end, it doesn't snap
        float volta = corre ? 1 - su((q - 7.6f) / 3.2f) : 1;
        v.set("uSeco", r, corre ? su(q / 3.6f) * volta : 0).set("uDark", corre ? .85f * su(q / 3) * volta : 0).set("uLuz", 0).set("uBola", imp.x, imp.y + 1, imp.z)
                .set("uImp", imp.x, imp.y, imp.z).set("uFrente", !corre ? -1 : r > 232 ? 999 : r);
        float d = mx(1, .34f, noite);
        v.set("uFogE", .6f * d, .545f * d, .47f * d);
        volLiga = corre && r < 260;
        ganhoVol = mx(1, .4f, noite);
        if (volLiga) {
            float x = Math.min(r, alcance + 20), w = Math.min(4 + x * .12f, 14) * 1.35f, h = Math.min(8 + x * .2f, 32);
            v.set("uMu", x, w, h).set("uTw", q).set("uMuA", su(q / .25f) * (1 - su((x - alcance + 25) / 32))).set("uAmbF", 1 - su((q - 6) / 4))
                    .set("uVS", imp.x, imp.y, imp.z, x + 26).set("uPiso", -3);
            passos = 96;
        }
    }

    @Override
    void malhas() {
        if (cinzas != null && t - toca < alcance / vel + 6) {
            desenha("cinza", cinzas, quantas, UltGl.SOLIDA, new Vals().set("uTr", t - toca));
            solidas = true;
        }
    }

    @Override
    void livra() {
        if (cinzas != null) {
            cinzas.free();
            cinzas = null;
        }
    }

    @Override
    void camera(Lente c, float n) {
        float q = toca < 0 ? -1 : t - toca;
        float desce = n * lento((t - INI) / 1.3f) * (1 - lento((q - .1f) / 1.4f)), sobe = n * lento((q - .15f) / 3), anda = n * lento((q - 2.4f) / 4.5f);
        float volta = n * lento((q - 7.9f) / 2.4f), w = 1 - volta, tr = tranco(q, 3.4f);
        c.d = 4 + (-.9f * desce + 6.4f * sobe + 2.4f * anda) * w + 1.1f * n * tr;
        c.lado = .95f + (.1f * desce + .9f * sobe) * w;
        c.alto = .15f + (-.35f * desce + 5.2f * sobe + 2.4f * anda) * w;
        // from up there it looks a little down, over the city
        c.sobe = -7 * sobe * w;
        c.fov = 70 + (-5 * desce + 9 * sobe + 3 * anda) * w + 6 * n * tr;
    }
}
