// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Copa;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Prisão Gigante (C): the ground cracks in a square, a tower of woven wood shoots up round the target, stakes close inside it and it
// comes down. The wood is HsMata's (it can be climbed and broken); here are the light inside it, the dust and what flies.
// The page's zero is the middle of the tower.
final class AtoPrisao extends AtoHashirama {
    private static final float FECHA = INICIO + .9f, H = 8, HT = 24, AP = 33, VEL = 55;
    private static final int[][] LADOS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
    private final Sorte r = new Sorte(733);
    private final Lascas terra, casca;
    private final Folhas folhas;
    private final Copa copa;
    private final Vector3f usa;
    private float subiu = -1, dentro = -1, cai = -1;

    AtoPrisao(int dono, Vec3 onde, Vec3 dir, double agora) {
        super(HsNet.S_PRISON, dono, onde, dir, agora, INICIO);
        // the tower stands square with the world
        pal = new SaitamaPecas.Palco(this, onde, 0, 1);
        usa = pal.local(onde.subtract(dir.x, dir.y, dir.z));
        bloom = .16f;
        v.set("uAmb", .66f, .70f, .70f).set("uFogE", .44f, .50f, .50f).set("uDes", .12f).set("uRim", .2f).set("uEsc", .25f).set("uCorL", 1, .92f, .66f);
        terra = peca(new Lascas(this, pal, 61, HashiramaPecas.TERRA, 22));
        casca = peca(new Lascas(this, pal, 62, HashiramaPecas.LENHA, 22));
        folhas = peca(new Folhas(this, pal, 63));
        copa = copa();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 26; j++) {
                float u = (r.f() - .5f) * 16, x = LADOS[i][0] != 0 ? LADOS[i][0] * H : u, z = LADOS[i][1] != 0 ? LADOS[i][1] * H : u;
                terra.mais(x, .2f, z, (r.f() - .5f) * 4, 3 + 5 * r.f(), (r.f() - .5f) * 4, INICIO + .12f + .62f * (1 - Math.abs(u) / H), 1.6f, .1f + .22f * r.f(), 0);
            }
        }
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        switch ((int) a % 10) {
            case 1 -> {
                marco(agora, FECHA);
                subiu = t;
                sobe();
            }
            case 2 -> {
                dentro = agora(agora);
                for (int i = 0; i < n(80); i++) {
                    float an = r.f() * 6.28f;
                    casca.mais(cos(an), 4 + 4 * r.f(), sin(an), cos(an) * (3 + 7 * r.f()), 3 + 9 * r.f(), sin(an) * (3 + 7 * r.f()), t + .08f * r.f(), 2.6f, .1f + .3f * r.f(), 0);
                }
            }
            case 3 -> {
                cai = agora(agora);
                for (int i = 0; i < n(260); i++) {
                    int[] l = LADOS[(int) (r.f() * 4) & 3];
                    float an = (r.f() - .5f) * 17, y = AP * r.f();
                    casca.mais(l[0] * 8 - l[1] * an, y, l[1] * 8 + l[0] * an, l[0] * 5 * r.f() + (r.f() - .5f) * 3, 2 * r.f(), l[1] * 5 * r.f() + (r.f() - .5f) * 3, t + .1f + .9f * r.f() * (1 - y / 60), 3, .16f + .8f * r.f() * r.f(), 0);
                }
                solta(40, t, 1, 0);
            }
            default -> {
            }
        }
    }

    private void solta(int quantas, float de, float por, float mais) {
        for (int i = 0; i < quantas; i++) {
            float an = r.f() * 6.28f;
            folhas.mais(cos(an) * 9, 6 + 26 * r.f(), sin(an) * 9, cos(an) * 4 * r.f(), 1, sin(an) * 4 * r.f(), de + mais + por * r.f(), 4.5f, .13f + .12f * r.f(), 0, false);
        }
    }

    private void sobe() {
        float t = subiu;
        for (int sx = -1; sx <= 1; sx += 2) {
            for (int sz = -1; sz <= 1; sz += 2) {
                for (int i = 0; i < n(46); i++) {
                    float a = r.f() * 6.28f;
                    terra.mais(sx * H + cos(a) * 2.4f, .2f, sz * H + sin(a) * 2.4f, cos(a) * (3 + 9 * r.f()), 8 + 17 * r.f(), sin(a) * (3 + 9 * r.f()), t + .04f * r.f(), 3, .16f + .8f * r.f() * r.f(), 0);
                }
            }
        }
        solta(50, t, .8f, .5f);
        for (int i = 0; i < 26; i++) {
            int[] l = LADOS[(int) (r.f() * 4) & 3];
            float a = (r.f() - .5f) * 13, y = 3 + 21 * r.f(), x = l[0] * 8.7f - l[1] * a, z = l[1] * 8.7f + l[0] * a;
            for (int k = 0; k < 2 + 3 * r.f(); k++) {
                copa.mais(Math.round(x + (r.f() - .5f) * 2), Math.round(y + (r.f() - .5f) * 2) + .5f, Math.round(z + (r.f() - .5f) * 2), t + .25f + y / VEL + .1f * r.f(), .7f + .3f * r.f(), ((k & 1) == 1 ? Blocks.JUNGLE_LEAVES : Blocks.OAK_LEAVES).defaultBlockState());
            }
        }
        for (int i = 0; i < 70; i++) {
            float a = r.f() * 6.28f, q = 4.2f * (float) Math.sqrt(r.f());
            copa.mais(Math.round(cos(a) * q), AP + Math.round((r.f() - .4f) * 3.5f) + .5f, Math.round(sin(a) * q), t + .85f + .25f * r.f(), 1, ((i & 1) == 1 ? Blocks.JUNGLE_LEAVES : Blocks.OAK_LEAVES).defaultBlockState());
        }
    }

    @Override
    void quadro(double agora) {
        float q = subiu < 0 ? -1 : t - subiu, k = dentro < 0 ? -1 : t - dentro, c = cai < 0 ? -1 : t - cai, den = q > 0 ? su(q / .5f) * (1 - su(c)) : 0;
        copa.some = su(c / 1.2f);
        poeira(36, new Nuvem(0, 0, 0, q, 3, 9 + 8 * (1 - exp(-q * 2)), 3.5f + 3 * (1 - exp(-q * 2)), 5 + 5 * (1 - exp(-q * 2)), false, 1, .8f, 4),
                new Nuvem(0, 0, 0, k, 1.8f, 1 + 5 * (1 - exp(-k * 3)), 3, 4.5f, false, .7f, .8f, 14),
                new Nuvem(0, 0, 0, c, 3, 7 + 9 * (1 - exp(-c * 1.5f)), 5, 9 + 5 * Math.max(c, 0), false, .9f, .8f, 24));
        escuro(.30f * den);
        // dark inside, the light coming in through the gaps from his side
        Vector3f s = pal.no(0, 40, 0);
        v.set("uSomb", s.x, s.y, s.z, 8.6f).set("uSombD", 0, -1, 0).set("uSombF", .78f * den * cc);
        if (q < 0) {
            luz(usa.x, usa.y + .9f, usa.z, .5f, 4, .5f * su((t - INICIO) / .4f));
        } else {
            float l = (float) Math.max(Math.hypot(usa.x, usa.z), 1);
            luz(usa.x / l * 7.5f - usa.z / l * 5.5f, 15, usa.z / l * 7.5f + usa.x / l * 5.5f, 1, 7, .55f * den);
        }
        v.set("uVento", q > 0 ? 1.4f * exp(-q * 1.2f) : 0);
    }

    @Override
    float fim() {
        return cai >= 0 ? cai + 3.4f : subiu >= 0 ? falou + 6 : INICIO + 2;
    }
}
