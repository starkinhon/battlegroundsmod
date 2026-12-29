// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.AzulRenderer;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// Gojo's Blue, tapped or held (approved preview, forja/gojo-remake/site/golpes/azul.js): an orb of light painted as in the
// anime. In his hand it is only that, with a breath of wind; once it leaves, the rubble it pulls piles up round it and the
// dust of the ground climbs to it twisting; at the end it tears and the stones fly. Where it is and how big comes from the
// server, by AzulRenderer.
final class AtoAzul extends AtoGojo {
    // seconds: the held one shrinks this long before it bursts, the tapped one fades
    private static final float IMP = .2f, SOME = .3f;
    private static final float[] FORA = {.1f, .42f, 1}, DENTRO = {.24f, .66f, 1.05f};

    private final AzulRenderer.Orb orbe;
    private Vector3f at = new Vector3f();
    private float raio, ch, gi;
    // where the ground under it is (NaN: not measured), and the seconds since the end (-1 = still going)
    private float chao = Float.NaN, acaba = -1, solto = -1;
    private boolean estoura, some;
    private double visto;

    private final Vals vCaco = new Vals(), vFag = new Vals(), vEst = new Vals(), vVento = new Vals();
    private boolean temCaco, temFag, temEst, temVento;
    private int cacos, fios;
    private float auraR, auraF;

    AtoAzul(AzulRenderer.Orb orbe, double agora) {
        super("azul", -1, orbe.at(ScreenFx.now()), agora);
        this.orbe = orbe;
        bloom = .22f;
        v.set("uCorL", .1f, .36f, 1);
        vCaco.set("uLo", 1);
        vFag.set("uC1", .38f, .88f, 1).set("uC2", .95f, 1.05f, 1.1f).set("uModo", 1).set("uIda", 0);
        vEst.set("uC1", .25f, .66f, 1).set("uC2", 1, 1.1f, 1.15f).set("uModo", 2).set("uQt", 1).set("uNo", 0, 1, 0);
        vVento.set("uC1", .5f, .66f, .88f).set("uC2", .9f, .95f, 1).set("uModo", 1).set("uSo", 0).set("uCo", 0, 0, 0).set("uFi", 0, 0, 0).set("uDi", 0, 0, 1);
        visto = agora;
    }

    @Override
    boolean mostra(Object fonte) {
        return fonte == orbe;
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("gojo.azul");
    }

    @Override
    boolean acabou() {
        return acaba > (some ? .3f : IMP + (ch > 0 ? 1.9f : 1.1f));
    }

    @Override
    Vec3 centro() {
        return mundo(at);
    }

    // The Unlimited Purple takes it: it goes on in that one's scene.
    void engole() {
        some = true;
        acaba = 10;
    }

    @Override
    void quadro(double agora) {
        double now = agora * 20;
        float dt = cl((float) (agora - visto), 0, .1f);
        visto = agora;
        float k = Math.max(0, orbe.age(now) / 20), fim = orbe.ended(now) / 20;
        if (acaba < 10) {
            if (fim < 0 && orbe.lost(now)) {
                some = true;
                acaba = Math.max(0, acaba) + dt;
            } else if (fim >= 0) {
                acaba = fim;
                // a held one that fades instead of imploding was cut short; so was a tapped one that never left his hand
                some = !orbe.imploded() && (ch > 0 || orbe.loose(now) < 0);
            }
        }
        if (acaba < 0) {
            ch = orbe.charge(UltCena.parcial());
        }
        at = rel(orbe.at(now));
        raio = orbe.radius();
        solto = orbe.loose(now) < 0 ? -1 : orbe.loose(now) / 20;
        float seg = su(ch / .12f), imp = seg > 0 ? IMP : SOME, corta = some ? 1 - su(acaba / .3f) : 1, sp = su(k / .15f) * corta * (some || acaba < 0 ? 1 : 1 - su(acaba / imp));
        float q = some || acaba < 0 ? -1 : acaba - imp, vb = mx(.42f, .62f, seg), s = Math.max(0, solto), R = raio, Rs = R * sp;
        boolean vivo = q < 0 && corta > 0, est = q >= 0, solta = solto >= 0;
        estoura = est;
        // how big the end of a held one is, against the full one's of the preview
        float gr = seg > 0 ? cl(R / 2, .3f, 1.3f) : 1;
        gi += dt * (1.9f + .75f * ch + (solta ? 1.6f * mx(.3f, .5f, seg) : 0));
        float pul = 1 + .05f * s(k * 13), inc = mx(.62f, .42f, seg);
        float nx = s(k * .31f) * inc, nz = -.3f + c(k * .27f) * inc * .6f;

        // the ground under it, and the dust that climbs
        float po = 0;
        if (seg > 0 && solta && !est) {
            float g = UltCena.chao(ancora, at.x, at.z, Float.NaN);
            if (!Float.isNaN(g)) {
                chao = Float.isNaN(chao) || Math.abs(chao - g) > 12 ? g : chao + (g - chao) * (1 - exp(-dt * 4));
                float alt = at.y - chao;
                po = su((s - .6f) / 1) * seg * sp * su((alt + R * .3f) / R) * (1 - su((alt - 8) / 4));
            }
        }
        volLiga = vivo || est && q < vb;
        passos = seg > 0 ? 40 : 30;
        v.set("uO", at.x, at.y, at.z, est ? R : Math.max(Rs, .02f)).set("uSo", vivo ? sp : 0).set("uCa", mx(.6f, ch, seg)).set("uGi", gi).set("uQu", k * (1.1f + ch)).set("uNo", nx, .95f, nz)
                .set("uPo", po).set("uPe", at.x, (Float.isNaN(chao) ? 0 : chao) - 1.2f, at.z);
        if (est) {
            float li = cl(q / vb, 0, 1);
            v.set("uBu", li, mx(1.7f, 9.5f * gr, seg) * eo(li, 2.6f) + .15f, mx(.24f, 1.25f * gr, seg) * (1 - .45f * li), seg > 0 ? 3 : 8);
        } else {
            v.set("uBu", -1, 0, 1, 0);
        }
        v.set("uVS", at.x, at.y, at.z, est ? mx(2.6f, 13 * gr, seg) : po > .01f ? Math.max(8.6f, R * 2.32f) : Rs * 2.32f + .05f);

        // its light on the world
        float L = vivo ? sp * mx(.8f, .6f + .45f * ch, seg) * pul : est ? mx(.8f, 1.7f, seg) * exp(-q * mx(8, 5, seg)) : 0;
        v.set("uBola", at.x, at.y, at.z).set("uBr", Math.max(.3f, R)).set("uLuz", L * .6f).set("uAlc", est && seg > 0 ? 16 * gr : mx(5.5f, 6 + 9 * ch, seg));
        auraF = est && q < vb ? exp(-q * mx(9, 5, seg)) * mx(1, .55f, seg) : 0;
        auraR = mx(3.4f, 15 * gr, seg);

        // wind while it charges, almost see-through
        float so = Math.max(0, s - .1f);
        temVento = vivo && k > .05f && so < .7f;
        fios = seg > 0 ? 13 : 7;
        vVento.set("uO", at.x, at.y, at.z, Rs).set("uAlcF", mx(2.2f, mx(1.9f, 1.1f, ch), seg)).set("uK", k).set("uQt", sp * (1 - su(so / .7f)))
                .set("uTamF", Rs * mx(.5f, mx(.6f, .22f, ch), seg)).set("uF", seg > 0 ? 1.5f : .9f, seg > 0 ? .9f : .2f, .75f, 0);

        // the rubble: only once it left his hand
        float ju = est ? 1 : !solta ? 0 : seg > 0 ? su((solto - .05f) / 1.2f) : su((solto + .02f) / .26f);
        temCaco = vivo && ju > 0 || est && q < 1.7f;
        cacos = seg > 0 ? 480 : 110;
        vCaco.set("uO", at.x, at.y, at.z, est ? R : Rs).set("uNo", nx, .95f, nz).set("uK", k * mx(1.7f, 1, seg)).set("uJu", ju).set("uEx", est ? q : -1)
                .set("uChao", Float.isNaN(chao) ? at.y - 40 : chao).set("uLo", est ? 1 : mx(.4f, 1, su(s / .8f)));
        v.set("uMa", est ? 0 : mx(.62f, 1, ju));

        // what it sucks in, and the sparks of the push that sends it out and of the end
        temFag = vivo && k > .1f;
        vFag.set("uO", at.x, at.y, at.z, Rs).set("uNo", nx, .95f, nz).set("uQt", (.45f + .55f * ch) * sp).set("uAlcF", mx(3.4f, 2.4f + 1.6f * ch, seg)).set("uTamF", R * mx(.06f, .028f, seg));
        temEst = est && q < 1;
        if (temEst) {
            vEst.set("uIda", q).set("uO", at.x, at.y, at.z, R).set("uAlcF", mx(2.6f, 11 * gr, seg)).set("uTamF", mx(.04f, .13f * gr, seg));
        } else if (seg > 0 && vivo && solta && s < .55f) {
            temEst = true;
            vEst.set("uIda", s / .55f).set("uO", at.x, at.y, at.z, R).set("uAlcF", 5 * gr).set("uTamF", .09f * gr);
        }

        // the space bends round it, and with the end
        if (vivo) {
            dobra(at, Rs * (2.3f + .3f * ch), mx(.5f, .3f + .1f * ch, seg) * mx(.12f, 1, su(s / .7f)), 2, k);
        }
        if (est && q < .55f) {
            dobra(at, mx(3, 14 * gr, seg), mx(.35f, .6f, seg) * (1 - q / .55f), 0, q);
        }
    }

    @Override
    void malhas() {
        if (temCaco) {
            solidas = true;
            desenha("gojo_caco", cacos(cacos, 41), cacos, UltGl.SOLIDA, vCaco);
        }
        aura(at, auraR, auraF, 0, FORA, DENTRO);
        if (temFag) {
            desenha("gojo_fagulha", fagulhas(70, 5), ch > 0 ? 70 : 34, UltGl.ALFA, vFag);
        }
        if (temEst) {
            desenha("gojo_fagulha", fagulhas(90, 8), 90, UltGl.ALFA, vEst);
        }
    }

    @Override
    void frente() {
        // the wind fades by itself where the orb is in front of it
        if (temVento) {
            desenha("gojo_vento", ventos(fios, 33), fios, UltGl.ALFA, vVento);
        }
    }
}
