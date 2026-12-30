// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galho;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Substituição de Madeira (Shift+B): what was struck was wood: it bursts, he comes out of the ground behind the target and a stake
// bursts under it. The stump and the big stake are HsMata's (they stay). The page's zero is where he stood.
final class AtoSubstituicao extends AtoHashirama {
    private static final float INI = .8f, ESTOURA = INI + .35f;
    private final Sorte r = new Sorte(158);
    private float estourou = -1, furou = -1;
    private Vector3f surge, alvo;

    AtoSubstituicao(int dono, Vec3 onde, Vec3 dir, double agora) {
        super(HsNet.S_SWAP, dono, onde, dir, agora, INI);
        v.set("uAmb", .78f, .82f, .82f).set("uCorL", 1, .94f, .62f);
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        if (a % 10 == 1) {
            marco(agora, ESTOURA);
            estourou = t;
            surge = pal.local(dir);
            Lascas l = peca(new Lascas(this, pal, 95, HashiramaPecas.LENHA, 22));
            for (int i = 0; i < n(150); i++) {
                float y = 1.9f * r.f(), an = r.f() * 6.28f;
                l.mais(cos(an) * .3f, y, sin(an) * .25f, cos(an) * (2 + 11 * r.f()), 1 + 7 * r.f(), sin(an) * (2 + 8 * r.f()) - 2, t + .02f * r.f(), 2.2f + r.f(), .05f + .24f * r.f() * r.f(), 0);
            }
            Folhas f = peca(new Folhas(this, pal, 96));
            for (int i = 0; i < 44; i++) {
                float an = r.f() * 6.28f;
                Vector3f o = i < 28 ? v3(0, 0, 0) : surge;
                f.mais(o.x + cos(an) * .5f, o.y + .3f + 1.5f * r.f(), o.z + sin(an) * .5f, cos(an + 1) * (3 + 6 * r.f()), 1 + 4 * r.f(), sin(an + 1) * (3 + 6 * r.f()), t + (i < 28 ? .02f : .06f) + .05f * r.f(), 2.6f + r.f(), .07f + .07f * r.f(), o.y, false);
            }
        } else if (a % 10 == 2) {
            furou = agora(agora);
            alvo = pal.local(pos);
            raizes(pal.local(pos.add(dir)).sub(alvo));
        }
    }

    // roots round his palm that run to the target, and the small stakes round the big one
    private void raizes(Vector3f d) {
        List<Galho> B = new ArrayList<>(), S = new ArrayList<>();
        float t = furou, para = (float) Math.atan2(alvo.z - surge.z, alvo.x - surge.x);
        for (int i = 0; i < 8; i++) {
            float a = para + (r.f() - .5f) * 1.5f, L = 2 + 1.4f * r.f(), sg = r.f() - .5f;
            Vector3f[] p = new Vector3f[6];
            for (int j = 0; j <= 5; j++) {
                float u = j / 5f;
                p[j] = v3(surge.x + (r.f() - .5f) * .3f + cos(a + sg * u) * L * u, surge.y + (j == 0 || j == 5 ? -.5f : .10f + .28f * r.f()), surge.z + (r.f() - .5f) * .2f + sin(a + sg * u) * L * u);
            }
            B.add(new Galho(t - .30f + .05f * r.f(), 11, u -> .15f * (1.2f - .7f * u), p).n(7).passo(.2f).gomos(3).torce(.5f).tipo(2).ponta(.7f));
        }
        for (int i = 0; i < 6; i++) {
            float a = i * 1.05f + r.f() * .5f, l = 1.6f + 1.7f * r.f();
            Vector3f c = v3(alvo.x + cos(a) * 1.7f - d.x * 1.4f, alvo.y - .6f, alvo.z + sin(a) * 1.7f - d.z * 1.4f), e = v3(cos(a) * .55f + d.x * .3f, 1, sin(a) * .55f + d.z * .3f).normalize();
            S.add(new Galho(t - .02f + .03f * r.f(), 40, u -> .30f * pow(1 - u, .8) + .006f, c, mais(c, e, l * .5f), mais(c, e, l)).n(7).passo(.25f).gomos(3).torce(.3f).tipo(i & 1).ponta(.8f));
        }
        madeira(B, 9);
        madeira(S, 13);
        Lascas l = peca(new Lascas(this, pal, 97, HashiramaPecas.TERRA, 22));
        for (int i = 0; i < n(90); i++) {
            float a = r.f() * 6.28f;
            l.mais(alvo.x + cos(a) * 1.2f, alvo.y + .1f, alvo.z + sin(a) * 1.2f, cos(a) * (2 + 9 * r.f()), 6 + 12 * r.f(), sin(a) * (2 + 9 * r.f()), t, 2.3f, .08f + .4f * r.f() * r.f(), alvo.y);
        }
    }

    @Override
    void quadro(double agora) {
        float q = t - INI, a = estourou < 0 ? -1 : t - estourou, h = furou < 0 ? -1 : t - furou;
        some = su((h - 1.8f) / 1);
        poeira(34, new Nuvem(0, 0, 0, a, 1.3f, .8f + 2 * (1 - exp(-a * 4)), 1.4f, 2, false, .85f, .8f, 3),
                new Nuvem(surge == null ? v3(0, 0, 0) : surge, a - .05f, 1, .7f + 1.6f * (1 - exp(-a * 4)), 1.1f, 1.2f, false, .7f, .8f, 7),
                new Nuvem(alvo == null ? v3(0, 0, 0) : alvo, h, 1.9f, 1.4f + 4 * (1 - exp(-h * 3.6f)), 2.1f, 3, false, .95f, .8f, 13));
        if (h > 0) {
            luz(alvo.x, alvo.y + 1, alvo.z, .4f, 4.4f, .9f * exp(-h * 6));
        } else if (a > 0) {
            luz(surge.x, surge.y + 1, surge.z, .4f, 2.6f, .5f * su(a / .3f));
        } else {
            luz(0, 1, .4f, .4f, 2.6f, .3f * su(q / .3f));
        }
        escuro(.22f * su(q / .2f) * (1 - su((h - .2f) / .6f)));
        v.set("uVento", h > 0 ? 1.2f * exp(-h * 2) : a > 0 ? .7f * exp(-a * 3) : 0);
    }

    @Override
    float fim() {
        return furou >= 0 ? furou + 2.8f : falou + 1.6f;
    }
}
