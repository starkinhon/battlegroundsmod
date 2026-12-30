// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Copa;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galho;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Galhos;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Cúpula de Madeira (Shift+X): ribs of wood close over him like a hull; it creaks when struck, its sap lights up in the gaps, and nine
// stakes shoot at whoever did it. At the end the ribs go back into the earth.
final class AtoCupula extends AtoHashirama {
    private static final float RZ = 2.05f, RY = 2.75f, PI = (float) Math.PI;
    private final Sorte r = new Sorte(267);
    private final Galhos costelas, miolo;
    private final Folhas folhas;
    private final Copa copa;
    private Galhos estacas;
    private Palco lado;
    // when it was struck, when it answered and when it opened (-1 = not yet)
    private float golpeou = -1, contra = -1, abre = -1;

    AtoCupula(int dono, Vec3 onde, Vec3 dir, double agora) {
        super(HsNet.DOME, dono, onde, dir, agora, INICIO);
        bloom = .16f;
        lado = pal;
        List<Galho> A = new ArrayList<>(), N = new ArrayList<>();
        int n = 11;
        for (int i = 0; i < n; i++) {
            float u = (i + .5f) / n * 2 - 1, z = u * 1.02f * RZ, k = (float) Math.sqrt(Math.max(1 - u * u * .92f, .05f)), rx = RZ * k, ry = RY * (.38f + .62f * k), l = (i & 1) == 1 ? 1 : -1, inc = (r.f() - .5f) * .16f;
            Vector3f[] p = new Vector3f[11];
            for (int j = 0; j <= 10; j++) {
                float a = -.12f * PI + 1.24f * PI * j / 10, x = cos(a) * rx * l, y = sin(a) * ry;
                p[j] = v3(x * (1 + .03f * sin(j * 2 + i)), y, z + inc * x + .05f * sin(j * 1.7f + i * 2));
            }
            float g = .30f + .05f * r.f();
            A.add(new Galho(INICIO + .02f + .06f * Math.abs(u) + .02f * r.f(), 34, q -> g * (1.35f - .55f * q) * (q > .97f ? .6f : 1), p).n(12).passo(.22f).gomos(4 + i % 3).torce(.5f).nos(.16f).tipo(i % 4 == 2 ? 0 : 1).ponta(1.3f));
        }
        for (float[] c : new float[][] {{0, 1.04f, .10f}, {.95f, .86f, .13f}, {-1, .84f, .12f}}) {
            Vector3f[] p = new Vector3f[10];
            for (int j = 0; j <= 9; j++) {
                float a = -.12f * PI + 1.24f * PI * j / 9;
                p[j] = v3(c[0] * (1 - .3f * Math.abs(cos(a))) + .08f * sin(j * 2), sin(a) * RY * c[1] + .16f, -cos(a) * (RZ + .22f) * (c[0] != 0 ? .92f : 1));
            }
            A.add(new Galho(INICIO + c[2], 36, q -> .20f * (1.3f - .6f * q), p).n(9).passo(.22f).gomos(3).torce(.6f).nos(.16f).tipo(2).ponta(1.1f));
        }
        for (int i = 0; i < 8; i++) {
            float a = i / 8f * PI;
            Vector3f[] p = new Vector3f[9];
            for (int j = 0; j <= 8; j++) {
                float b = -.1f * PI + 1.2f * PI * j / 8;
                p[j] = v3(cos(b) * cos(a) * RZ * .86f, sin(b) * RY * .88f, cos(b) * sin(a) * RZ * .86f);
            }
            N.add(new Galho(INICIO + .06f, 34, q -> .36f, p).n(7).passo(.3f).gomos(3).torce(.3f).ponta(1));
        }
        for (int i = 0; i < 13; i++) {
            float a = i / 13f * 6.283f + r.f() * .3f, lr = 1.6f + 2.2f * r.f();
            Vector3f[] p = new Vector3f[5];
            for (int j = 0; j <= 4; j++) {
                float u = j / 4f, d = 1.7f + lr * u, x = cos(a + u * .7f) * d, z = sin(a + u * .7f) * d;
                p[j] = v3(x, pal.chao(x, z) + (j == 4 ? -.6f : .12f + .4f * (1 - u) + .22f * r.f()), z);
            }
            float g = .16f + .12f * r.f();
            A.add(new Galho(INICIO + .1f + .06f * r.f(), 15, u -> g * (1.2f - .9f * u), p).n(8).passo(.25f).gomos(3).torce(.4f).tipo(r.f() < .5f ? 2 : 0).ponta(.8f));
        }
        Lascas terra = peca(new Lascas(this, pal, 90, HashiramaPecas.TERRA, 22));
        for (int i = 0; i < n(60); i++) {
            float a = r.f() * 6.28f;
            terra.mais(cos(a) * 2.1f, .1f, sin(a) * 2.1f, cos(a) * (2 + 4 * r.f()), 4 + 7 * r.f(), sin(a) * (2 + 4 * r.f()), INICIO + .05f * r.f(), 1.8f, .06f + .22f * r.f() * r.f(), 0);
        }
        folhas = peca(new Folhas(this, pal, 92));
        solta(INICIO + .2f);
        copa = copa();
        for (int i = 0; i < 15; i++) {
            float a = r.f() * 6.28f, h = .5f + .5f * r.f(), q = cos(h * 1.4f);
            copa.mais(cos(a) * RZ * q * 1.12f, .3f + RY * sin(h * 1.4f), sin(a) * RZ * q * 1.12f, INICIO + .3f + .15f * r.f(), .28f + .26f * r.f(), ((i & 1) == 1 ? Blocks.OAK_LEAVES : Blocks.JUNGLE_LEAVES).defaultBlockState());
        }
        costelas = madeira(A, 6);
        miolo = madeira(N, 8);
    }

    // some leaves shaken loose
    private void solta(float quando) {
        for (int i = 0; i < 11; i++) {
            float a = r.f() * 6.28f;
            folhas.mais(cos(a) * 1.6f, 1.5f + 1.6f * r.f(), sin(a) * 1.6f, cos(a) * 5 * r.f(), 3 * r.f(), sin(a) * 5 * r.f(), quando + .2f * r.f(), 2.8f, .07f + .06f * r.f(), 0, false);
        }
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        float t = agora(agora);
        if (a == 1 && golpeou < 0) {
            golpeou = t;
            lado = new Palco(this, pos, dir.x, dir.z);
            Lascas l = peca(new Lascas(this, lado, 91, HashiramaPecas.LENHA, 22));
            for (int i = 0; i < 26; i++) {
                l.mais((r.f() - .5f) * .5f, 1.4f, 2.1f, (r.f() - .5f) * 8, 1 + 5 * r.f(), 2 + 6 * r.f(), t, 1.6f, .04f + .10f * r.f(), 0);
            }
        } else if (a == 2 && contra < 0) {
            contra = t;
            fura(t);
            solta(t);
        } else if (a == 3 && abre < 0) {
            abre = t;
            solta(t + .1f);
        }
    }

    // the nine stakes of the answer
    private void fura(float t) {
        List<Galho> S = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            float ax = (r.f() - .5f) * 1.5f, ay = i / 9f * .75f + r.f() * .12f, len = 2.9f + 1.9f * r.f(), g = .24f + .10f * r.f(), cv = (r.f() - .5f) * .5f;
            Vector3f d = v3(ax * .62f, .10f + ay * .55f, 1).normalize(), b = v3(d.x * 1.3f, Math.max(.35f, .4f + ay * 1.7f), 1.15f), la = v3(d.z, 0, -d.x);
            S.add(new Galho(t + .03f * r.f(), 58, u -> g * pow(1 - pow(u, 1.5), .85) + .008f, b, mais(b, d, len * .45f).fma(cv, la), mais(b, d, len + .9f)).n(9).passo(.25f).gomos(4).torce(.35f).nos(.14f).tipo(i & 1).ponta(1.3f));
            for (int j = 0; j < 2; j++) {
                float u = .4f + .35f * r.f(), l = .5f + .5f * r.f();
                Vector3f o = mais(b, d, len * u).fma(cv * .8f, la), e = new Vector3f(d).mul(.8f).add(r.f() - .5f, r.f() - .3f, 0).normalize();
                S.add(new Galho(t + .04f, 12, q -> g * .4f * (1 - q) + .005f, o, mais(o, e, l * .5f), mais(o, e, l)).n(6).passo(.15f).gomos(3).tipo(1).ponta(.3f));
            }
        }
        estacas = new Galhos(lado, S, 12);
        galhos.add(estacas);
        Lascas l = peca(new Lascas(this, lado, 93, HashiramaPecas.LENHA, 22));
        for (int i = 0; i < n(80); i++) {
            l.mais((r.f() - .5f) * 2, .5f + 1.6f * r.f(), 2 + r.f(), (r.f() - .5f) * 13, 2 + 7 * r.f(), 5 + 12 * r.f(), t, 2.2f, .05f + .2f * r.f(), 0);
        }
    }

    @Override
    void quadro(double agora) {
        float a = t - INICIO, g = golpeou < 0 ? -1 : t - golpeou, c = contra < 0 ? -1 : t - contra, b = abre < 0 ? -1 : t - abre, range = g > 0 && c < 0 ? Math.min(1, g / .3f) : 0;
        for (Galhos m : new Galhos[] {costelas, miolo}) {
            m.sai = su(b / .62f);
            m.u.set("uSeg", sin(t * 83) * .035f * range, 0, cos(t * 71) * .035f * range);
        }
        costelas.u.set("uSeiva", range * 1.1f + (c > 0 ? .8f * exp(-c * 3) : 0));
        miolo.u.set("uSeiva", range * 1.6f);
        if (estacas != null) {
            estacas.sai = su((b - .02f) / .4f);
        }
        copa.some = su(b / .3f);
        poeira(34, new Nuvem(0, 0, 0, a, 1.6f, 2 + 2.6f * (1 - exp(-a * 3)), 1.5f, 1.7f, false, .85f, .8f, 3),
                new Nuvem(pal.local(lado.mundo(0, 0, 3.4f)), c, 1.7f, 1 + 4 * (1 - exp(-c * 4)), 1.9f, 2.4f, false, .9f, .8f, 9),
                new Nuvem(0, 0, 0, b, 1.3f, 1.8f + 1.6f * (1 - exp(-b * 3)), 1.4f, 1.5f, false, .8f, .8f, 19));
        v.set("uCorL", .72f, 1, .42f);
        luz(pal.local(lado.mundo(0, 1.4f, 2.4f)), .5f, 3.2f, .75f * range + (c > 0 ? .9f * exp(-c * 7) : 0));
        escuro(.20f * range + (c > 0 ? .20f * exp(-c * 4) : 0));
        v.set("uVento", a > 0 ? .8f * exp(-a * 2) + (c > 0 ? 1.2f * exp(-c * 2) : 0) : 0);
    }

    @Override
    float fim() {
        return abre >= 0 ? abre + 1.6f : falou + 8;
    }
}
