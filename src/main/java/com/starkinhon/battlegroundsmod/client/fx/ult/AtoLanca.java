// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.hs.HsFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galho;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Lança Ramificada (B): the trunk comes out of his wooden sleeve, opens into six branches half way and all of them close on one spot.
final class AtoLanca extends AtoHashirama {
    private static final float SOLTA = INICIO + .55f, HIT = SOLTA + .4f, FIM = HIT + 3.4f;
    private Vector3f mao = v3(-.36f, 1.36f, .82f), alvo;

    AtoLanca(int dono, Vec3 onde, Vec3 dir, double agora) {
        super(HsNet.LANCE, dono, onde.subtract(0, 1.36, 0), dir, agora, INICIO);
        mao = pal.local(onde);
        v.set("uAmb", .8f, .82f, .84f);
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        if (a == 1) {
            marco(agora, SOLTA);
            Vec3 d = dir.subtract(pos);
            // from here on the page's z is the way of the lance
            pal = new SaitamaPecas.Palco(this, new Vec3(pos.x, dir.y - 1.25, pos.z), d.x, d.z);
            mao = pal.local(pos);
            alvo = pal.local(dir);
            monta();
            HsFx.arm(dono, HIT - SOLTA + 2.2f);
        }
    }

    private static Vector3f fio(Vector3f de, Vector3f dir, float d, Vector3f x, float a, Vector3f y, float b) {
        return new Vector3f(de).fma(d, dir).fma(a, x).fma(b, y);
    }

    private void monta() {
        Sorte r = new Sorte(808);
        List<Galho> A = new ArrayList<>(), B = new ArrayList<>(), S = new ArrayList<>();
        Folhas fol = peca(new Folhas(this, pal, 72));
        Lascas las = peca(new Lascas(this, pal, 71, HashiramaPecas.LENHA, 22));
        Sopros sop = peca(new Sopros(this, pal, 8, .7f, 40));
        Vector3f H = mao, T0 = alvo, X = v3(1, 0, 0), Y = v3(0, 1, 0), dir = new Vector3f(T0).sub(H);
        float dist = dir.length(), metade = Math.min(7.2f, dist * .5f), tm = .11f, vm = metade / tm, resto = Math.max(dist - metade, 2) * 1.17f, vr = resto / (HIT - SOLTA - tm), chao = pal.chao(T0.x, T0.z), e = Math.min(1, dist / 14);
        dir.normalize();
        Vector3f S0 = mais(H, dir, metade);
        A.add(new Galho(SOLTA, vm, u -> .20f + .36f * su(u * 1.6f) + .16f * su((u - .75f) / .25f), mais(H, dir, -.25f), mais(H, dir, metade * .3f).add(.05f, .12f, 0), mais(H, dir, metade * .64f).add(-.12f, .05f, 0), mais(S0, dir, .5f))
                .n(14).passo(.3f).gomos(6).torce(.55f).nos(.14f).ponta(2.2f));
        for (int k = 0; k < 4; k++) {
            Vector3f[] p = new Vector3f[10];
            float a0 = k * 1.57f + r.f();
            for (int i = 0; i <= 9; i++) {
                float u = i / 9f, a = a0 + u * 5.2f * ((k & 1) == 1 ? 1 : -1), rr = .17f + .42f * su(u * 1.4f) + (i == 9 ? .5f : 0);
                p[i] = fio(H, dir, -.35f + (metade + .1f) * u, X, cos(a) * rr, Y, sin(a) * rr);
            }
            A.add(new Galho(SOLTA + .01f, vm * 1.2f, u -> .13f * (1.1f - .7f * u), p).n(7).passo(.3f).gomos(3).torce(.4f).tipo((k & 1) == 1 ? HashiramaPecas.RAIZ : 0).ponta(.9f));
        }
        for (int i = 0; i < 6; i++) {
            float an = i / 6f * 6.283f + r.f() * .4f, esp = (2.0f + 1.3f * r.f()) * .9f * e;
            Vector3f rad = v3(cos(an), sin(an), 0), end = mais(T0, rad, .22f + .2f * r.f()), seg = new Vector3f(end).sub(S0);
            float baixo = rad.y < -.2f ? .42f : 1;
            Vector3f[] p = {new Vector3f(S0), mais(S0, seg, .2f).fma(esp * .75f * baixo, rad), mais(S0, seg, .52f).fma(esp * baixo, rad).add(sin(i * 2) * .4f, 0, 0), mais(S0, seg, .84f).fma(esp * .36f * baixo, rad), end,
                    mais(end, dir, 1.9f).fma(-.5f, rad).add(0, -.75f, 0)};
            float g = .40f + .09f * r.f(), t0 = SOLTA + tm * .9f + .03f * r.f();
            for (Vector3f q : p) {
                q.y = Math.max(q.y, chao + .25f);
            }
            B.add(new Galho(t0, vr * (1 + .06f * r.f()), u -> g * (1.25f - .3f * u) * pow(Math.max(1 - pow(u, 3), 0), .8) + .015f, p).n(10).passo(.28f).gomos(4).torce(.5f).nos(.16f).tipo(i % 3 == 0 ? 1 : 0).ponta(1.7f));
            for (int j = 0; j < 7; j++) {
                float u = .14f + .68f * (j + r.f()) / 7;
                Vector3f o = HashiramaPecas.curva(p, u), tg = HashiramaPecas.curva(p, u + .02f).sub(o).normalize(), d = new Vector3f(tg).mul(.8f).fma(.5f + .6f * r.f(), rad).add(r.f() - .5f, r.f() - .5f, 0).normalize();
                float l = .55f + .75f * r.f(), tt = t0 + u * resto / vr + .02f;
                S.add(new Galho(tt, 9, q -> g * .42f * pow(1 - q, .9) + .008f, o, mais(o, d, l * .55f).add(0, .06f, 0), mais(o, d, l)).n(6).passo(.15f).gomos(3).tipo(r.f() < .4f ? 1 : 2).ponta(.4f));
                if (j % 2 == 1) {
                    for (int m = 0; m < 3; m++) {
                        fol.mais(o.x, o.y, o.z, (r.f() - .5f) * 6, 2 + 3 * r.f(), (r.f() - .5f) * 6 + 5, tt, 2.5f + r.f(), .08f + .06f * r.f(), chao, false);
                    }
                }
            }
        }
        for (int i = 0; i < n(90); i++) {
            float a = r.f() * 6.28f;
            las.mais(T0.x, T0.y, T0.z, cos(a) * (2 + 9 * r.f()), 2 + 8 * r.f(), sin(a) * (2 + 5 * r.f()) + 7 * r.f(), HIT - .01f, 2.4f, .06f + .18f * r.f(), chao);
        }
        for (int i = 0; i < n(40); i++) {
            float a = r.f() * 6.28f;
            las.mais(H.x, H.y, H.z, cos(a) * 4 * r.f(), 2 + 4 * r.f(), 2 + 6 * r.f(), SOLTA, 1.8f, .04f + .09f * r.f(), 0);
        }
        for (int i = 0; i < n(130); i++) {
            float u = r.f(), a = r.f() * 6.28f;
            Vector3f q = new Vector3f(H).lerp(T0, u);
            las.mais(q.x + cos(a) * 1.6f * r.f(), q.y + sin(a) * 1.4f, q.z, cos(a) * 1.6f, 1.5f * r.f(), 1.5f * (r.f() - .5f), HIT + 1.7f + .8f * r.f(), 2, .05f + .15f * r.f(), chao);
        }
        for (int i = 0; i < 24; i++) {
            float a = r.f() * 6.28f, w = r.f(), R = .8f + 1.6f * r.f();
            Vector3f q = new Vector3f(H).lerp(T0, w * .9f);
            sop.mais(new Vector3f(q).add(cos(a) * R * .5f, sin(a) * R * .5f, -1), new Vector3f(q).add(cos(a) * R, sin(a) * R * .8f, 1.4f), new Vector3f(q).add(cos(a) * R * 1.15f, sin(a) * R, 4),
                    SOLTA + (1 + 15 * w) / 42, .22f + .14f * r.f(), .06f + .08f * r.f(), .8f, 0, 0);
        }
        madeira(A, 3);
        madeira(B, 5);
        madeira(S, 7);
    }

    @Override
    void quadro(double agora) {
        float q = alvo == null ? -1 : t - SOLTA, h = alvo == null ? -1 : t - HIT;
        some = su((h - 1.6f) / 1.1f);
        if (q > 0) {
            float cz = Math.min(3, alvo.z * .3f);
            poeira(30, new Nuvem(v3(0, pal.chao(0, cz), cz), q, 1.1f, 1 + 3 * (1 - exp(-q * 4)), 1.4f, 1.5f, false, .7f * cc, .8f, 3),
                    new Nuvem(v3(alvo.x, pal.chao(alvo.x, alvo.z), alvo.z + 1), h, 1.5f, .8f + 3.4f * (1 - exp(-h * 4)), 1.6f, 2.1f, false, .85f * cc, .8f, 9));
        }
        luz(h > 0 ? alvo : mao, .4f, h > 0 ? 5 : 2.6f, h > 0 ? .8f * exp(-h * 6) : .55f * su((t - INICIO) / .5f));
        escuro(.22f * su((t - INICIO) / .4f) * (1 - su((h - .3f) / .7f)));
        v.set("uVento", q > 0 ? 1.4f * exp(-q * 2.4f) : 0);
    }

    @Override
    float fim() {
        return alvo == null ? INICIO + 1.6f : FIM;
    }
}
