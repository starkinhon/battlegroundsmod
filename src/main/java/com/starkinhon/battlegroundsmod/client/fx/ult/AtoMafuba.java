// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Coroas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pote;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Riscos;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Mafuba (V): a gale of green strokes lifts the other spinning, the foot of the tornado walks to the jar and all of it runs in round
// a column of white light; the lid, the paper seal, and with too much life left the jar breaks. Kame.mafuba's ticks: 9 the wind,
// 36 up there, 52 to the jar, 68 the lid, 76 the seal, 80 dead or out.
final class AtoMafuba extends AtoMestre {
    private static final float ES = Pote.ES;

    private final int alvo, pote;
    // the page's space, from his feet to where the other stood
    private final Espaco e = new Espaco();
    private final Vector3f jar, boca, chao, ar, meio, inicio;
    // the page has 8.5 blocks between them
    private final float larga;
    private final Casca vento = new Casca("km_vento", 70, 40, 2), tornado = new Casca("km_vento", 84, 56, 3), luz = new Casca("km_luz", 70, 26, 1), brecha = new Casca("km_brecha", 24, 48, 1);
    private Casca sobra;
    private final Pote barro;
    private final Riscos riscos = new Riscos(.9f, true);
    private final Coroas coroas = new Coroas();
    private final Pedrinhas cacos = new Pedrinhas(this, 22);
    private Corpo borda;
    private float giro, giro17, m, sai = -1, quebra = 80;
    private boolean fechou, morre = true;
    private final Vector3f p = new Vector3f(), mao = new Vector3f(0, 1.2f, .95f);

    // pos: where the jar stands; dir: from his feet to the other's; alvo: who; pote: the first of the old look's five ids
    AtoMafuba(int dono, Vec3 pos, Vec3 dir, int alvo, int pote, double agora) {
        super("anel", GokuNet.MAFUBA, dono, pos, dir, 77 + dono, agora);
        this.alvo = alvo;
        this.pote = pote;
        bloom = .16f;
        Vector3f eu = entidade() == null ? new Vector3f(pe) : rel(entidade().position());
        e.poe(eu, rx, rz);
        inicio = new Vector3f(eu).add((float) dir.x, (float) dir.y, (float) dir.z);
        jar = e.dentro(pe);
        boca = new Vector3f(jar).add(0, .8f, 0);
        Vector3f s = e.dentro(inicio);
        chao = e.dentro(new Vector3f(inicio.x, chao(inicio.x, inicio.z, inicio.y, 12), inicio.z));
        ar = new Vector3f(s).add(0, 2.6f, 0);
        meio = new Vector3f(ar).lerp(boca, .5f).add(-.5f, 2.4f, 0);
        larga = Math.max(.3f, s.z / 8.5f);
        p.set(s);
        barro = new Pote(this, pe);
        tornado.u.set("uSem", 0);
        vento.u.set("uSem", 2);
        lote(riscos.l);
        lote(cacos.l);
    }

    @Override
    boolean guarda(int kind, int id) {
        return id >= pote && id <= pote + 4 && (kind == SubNet.JAR || kind == SubNet.GALE || kind == SubNet.SPIRAL || kind == SubNet.TORNADO);
    }

    // 1 the lid falls: b 1 it will break, c how long the seal lasts
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1 && !fechou) {
            acerta(ouviu, tk(68));
            tempo(ouviu);
            n = nAntes = 68;
            falou = t;
            fechou = true;
            morre = b < .5f;
            quebra = 68 + c;
        }
    }

    @Override
    float fim() {
        // the old jar's own stream lives on until then
        return fechou ? tk(178) : tk(68) + 1.5f;
    }

    @Override
    boolean quieto() {
        return n > 100 || fechou && !morre && n > quebra + 34;
    }

    private static float mais(float x) {
        return exp(-Math.abs(x) * .5f);
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        m = cortado() ? 999 : fechou ? n : Math.min(n, 68);
        sai = fechou && !morre && !cortado() ? n - quebra : -1;
        giro += dt * (n < 9 ? 0 : n < 36 ? 7 + 5 * su((n - 12) / 20) : n < 52 ? 13 : n < 70 ? 16 : 14);
        if (n < 17) {
            giro17 = giro;
        }
        LivingEntity eu = vivo(), l = vivo(alvo);
        if (l != null && m < 68) {
            p.set(e.dentro(rel(l.getPosition(UltCena.parcial()))));
            trilho(p);
        }
        if (eu != null && m < 68) {
            mao.set(e.dentro(maos(eu)));
        }
        if (!cortado()) {
            momentos();
        }
        Vector3f c = new Vector3f(p).add(0, .95f, 0);
        float forte = cortado() ? 0 : su((m - 9) / 6) * (1 - su((m - 66) / 4));
        if (m > 52 && m < 76) {
            cor(.72f, .95f, 1);
        } else {
            cor(.34f, 1, .52f);
        }
        luz(m > 54 && m < 79 ? e.fora(boca.x, boca.y + .5f, boca.z) : sai >= 0 ? e.fora(jar.x, jar.y + 1, jar.z) : e.fora(c.x, m < 52 ? c.y : p.y, c.z), .8f, 5.5f,
                cortado() ? 0 : forte * (.55f + .07f * sin(t * 33)) + (m > 74.3f && m < 90 ? .8f * exp(-(m - 74.35f) * .5f) : 0) + (sai >= 0 ? 1.2f * exp(-sai * .3f) : 0));
        v.set("uVento", cortado() ? 0 : 1.5f * forte + (sai >= 0 ? 1.4f * exp(-sai * .16f) : 0));
        if (!cortado() && m > 9 && m < 68) {
            float f = m < 36 ? .9f * cl((m - 9) / 27, 0, 1) : m < 52 ? 1.15f : 1 - .7f * (m - 52) / 16, raio = m < 36 ? 2.6f : m < 52 ? 3.4f : 2.2f * (1 - .6f * (m - 52) / 16);
            // the swirl turns in the plane of the screen, so its axis runs to the camera
            Vec3 meio = mundo(e.fora(p.x, m < 52 ? c.y : p.y, p.z));
            Vec3 olho = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            ScreenFx.holdWarp(meio, raio * 1.25f, f * .8f, 1, olho.subtract(meio).normalize(), 0);
        }
        if (sai > 0) {
            empurra(e.fora(jar.x, jar.y + .8f, jar.z), 3.4f, .8f, sai * .05f, .35f);
        }
    }

    // What happens once, each at its tick.
    private void momentos() {
        if (passou(9)) {
            for (int i = n(70); i > 0; i--) {
                double a = r.d() * 6.283, q = .4 + 1.5 * r.d();
                float z = (.8f + 5 * r.f()) * larga, x = (float) (Math.cos(a) * q), y = (float) (Math.sin(a) * q);
                float[] cor = r.f() < .4f ? new float[] {.95f, 1.06f, .95f} : new float[] {.45f, .86f, .52f};
                riscos.um(t, e.fora(x * .5f, Math.max(.08f, 1.1f + y * .5f), z), e.fora(x * 1.6f, Math.max(.1f, 1.3f + y * 1.3f), z + (3 + 3 * r.f()) * larga), (float) (t + 1.25 * r.d() * r.d() + .02), .22f + .14f * r.f(), .012f + .022f * r.f(), cor);
            }
        }
        Vector3f b = e.fora(boca.x, boca.y, boca.z);
        if (passou(36)) {
            clarao(0xF2FFF2, .30f, 3, b);
        }
        if (passou(52)) {
            clarao(0xF2FFFF, .34f, 3, b);
        }
        if (!fechou) {
            return;
        }
        if (passou(74.4f)) {
            coroas.uma(b, e.gira(0, 1, .02f), 1.7f, .10f, .8f, 2.2f, false, t, .3f);
        }
        if (passou(76)) {
            if (morre) {
                quadros("bi", 0xE6FFE6, b);
            }
            clarao(0xFFFFFF, .2f, 3, b);
        }
        if (!morre && passou(quebra)) {
            quadros("bi", 0xCCFFD9, b);
            clarao(0xD9FFE6, .25f, 3, b);
            borra(b, .3f, 4);
            Tinta.treme(mundo(b), .2, 7);
            Vector3f j = e.fora(jar.x, jar.y, jar.z);
            for (int i = n(46); i > 0; i--) {
                double a = r.d() * 6.283, y = r.d() * .8, f = 3 + 6 * r.d();
                float[] cor = r.f() < .78f ? new float[] {.88f, .83f, .72f} : r.f() < .6f ? new float[] {.19f, .44f, .39f} : new float[] {.72f, .66f, .55f};
                cacos.uma(t, new Vector3f(j).add(KamePecas.v3(Math.cos(a) * .4, .1 + y * .7, Math.sin(a) * .4)), KamePecas.v3(Math.cos(a) * f, 2.5 + 6.5 * r.d(), Math.sin(a) * f), t, 1.9f + .8f * r.f(), (float) (.07 + .15 * r.d() * r.d()), j.y, cor);
            }
            coroas.uma(j.add(0, .12f, 0), e.gira(0, 1, .04f), 3.4f, .2f, -.6f, 7.7f, true, t, .7f);
            sobra = new Casca("km_vento", 60, 48, 2);
            sobra.u.set("uSem", 5);
        }
    }

    // The one it takes spins and stretches in the whirl, and goes in head first.
    @Override
    boolean molda(LivingEntity l, PoseStack pose, float partial) {
        if (l.getId() != alvo || cortado() || n < 17 || n > 68 || fechou) {
            return false;
        }
        float a = su((n - 17) / 12), pu = su((n - 52) / 6), g = giro, h = l.getBbHeight() * .5f;
        if (a < .001f) {
            return false;
        }
        float corpo = (float) Math.atan2(-Mth.sin(Mth.rotLerp(partial, l.yBodyRotO, l.yBodyRot) * Mth.DEG_TO_RAD), Mth.cos(Mth.rotLerp(partial, l.yBodyRotO, l.yBodyRot) * Mth.DEG_TO_RAD));
        // in the world: turned as the page turns it, on top of the way it already faces
        Quaternionf q = new Quaternionf().rotationY(corpo + a * (g - giro17) * .55f).rotateX(a * (.35f * sin(g * .23f) + .9f * pu)).rotateZ(a * .4f * (float) Math.cos(g * .19f)).rotateY(-corpo);
        if (pu > 0) {
            float k = su(cl((n - 52) / 14, 0, 1));
            Vector3f al = curva(Math.max(0, k - .06f)).sub(curva(Math.min(1, k + .06f)));
            al = e.gira(al.x, al.y, al.z).normalize();
            q.slerp(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), al).rotateY(g * .5f), pu);
        }
        float fino = 1 - .22f * a - .25f * pu;
        pose.pushPose();
        if (n > 50) {
            Vector3f aqui = rel(l.getPosition(partial)), la = trilho(e.dentro(new Vector3f(aqui)));
            la = e.fora(la.x, la.y, la.z).sub(aqui);
            pose.translate(la.x, la.y, la.z);
        }
        pose.translate(0, h, 0);
        pose.mulPose(q);
        pose.scale(fino, 1 + .28f * a + .75f * pu, fino);
        pose.translate(0, -h, 0);
        return true;
    }

    // Its place comes from the server a few ticks late, and on the way into the jar that shows: it is drawn on the same curve
    // as the white stream, where the server has it.
    private Vector3f trilho(Vector3f pe) {
        float k = su(cl((n - 52) / 14, 0, 1));
        return pe.lerp(curva(k).add(0, .25f * k * k - .9f * (1 - .97f * k), 0), su((n - 50) / 3));
    }

    private Vector3f curva(float q) {
        return new Vector3f(ar).lerp(meio, q).lerp(new Vector3f(meio).lerp(boca, q), q);
    }

    private static void poe(Vals u, String nome, float x, float y, float z) {
        u.set(nome, x, y, z);
    }

    @Override
    void malhas() {
        solidas = true;
        jarro();
        soltos(cacos.l);
        float a = su((n - 4) / 5) * (1 - su((n - 66) / 6)) * corta;
        if (borda != null) {
            borda.livra();
            borda = null;
        }
        LivingEntity eu = vivo();
        if (a > .01f && eu != null && !eu.isInvisible() && !FxAnchor.firstPersonSelf(dono) && (borda = Corpo.de(eu)) != null) {
            borda.borda(this, .045f * (1 + .25f * sin(t * 40)) * a, .80f, .94f, 1.12f, 1);
        }
    }

    // It hops while it holds him, the lid drops and turns, the paper lands on it.
    private void jarro() {
        float some = cortado() ? su(th / .5f) : morre ? su((n - 98) / 26) : 0;
        if (sai >= 0 || some >= 1) {
            return;
        }
        float cai = fechou ? n - 68 : -1, bate = fechou ? n - 74.35f : -1, luta = bate < 0 ? 0 : morre ? Math.max(0, 1 - bate / 10) : .5f + .5f * cl(bate / 6, 0, 1), nasce = .001f + su(n / 3), rec = bate > 0 ? exp(-bate * .5f) * sin(bate * 1.4f) : 0;
        double q = Math.floor(t * 30);
        Matrix4f j = new Matrix4f(e.matriz()).translate(jar.x + (KamePecas.ha(q) - .5f) * .07f * luta, jar.y + Math.max(0, sin(t * 21)) * .10f * luta, jar.z + (KamePecas.ha(q + .5) - .5f) * .07f * luta)
                .rotateZ((KamePecas.ha(q + .2) - .5f) * .16f * luta).scale(nasce, nasce * (1 - .10f * rec), nasce), tampa = null, papel = null;
        if (cai >= 0) {
            float solto = Math.max(0, 1 - cai / 6.3f), y = Math.max(1.02f, 2.6f - 15 * cai * cai * .0025f);
            tampa = new Matrix4f().translation(0, y * ES, 0).rotateX(.5f * solto).rotateY(cai * .3f * solto).rotateZ(.3f * solto);
        }
        if (fechou && n >= 76) {
            float po = Math.max(1, 1.7f - (n - 76) * .25f);
            papel = new Matrix4f().translation(0, .46f * ES, 0).rotateY((float) Math.atan2(.5, -2.4)).scale(1 + (po - 1) * .5f, po, 1 + (po - 1) * .5f);
        }
        barro.desenha(this, j, tampa, papel, some);
    }

    @Override
    void frente() {
        coroas.desenha(this, t);
        // cut short, what is up comes apart
        float k = cortado() ? n : m, solta = cortado() ? 1.3f * su(th / .35f) : 0;
        if (solta < 1.25f) {
            Vector3f c = new Vector3f(p).add(0, .95f, 0);
            if (k > 8.6f && k < 53) {
                poe(vento.u, "uA", mao.x, mao.y, mao.z);
                poe(vento.u, "uM", mx(mao.x, c.x, .5f) + sin(t * 5) * .25f, mx(mao.y, c.y, .45f) - .1f, mx(mao.z, c.z, .5f));
                poe(vento.u, "uB", c.x, c.y, c.z + .8f);
                vento.u.set("uF", .22f, 1.75f, eo((k - 8.6f) / 4, 1.5f), Math.max(solta, su((k - 46) / 7))).set("uG", giro * 1.25f, 1.6f, 7.5f * larga, .25f * exp(-(k - 9) * .2f));
                vento.desenha(this, e);
            }
            float cr = su((k - 11) / 20), es = su((k - 51) / 5), dr = su((k - 55) / 12), perna = 1 - .97f * dr;
            Vector3f a = new Vector3f(chao).lerp(boca, es).add(0, .02f, 0), topo = new Vector3f(chao).add(0, 1 + 5.6f * cr, 0), b = new Vector3f(topo).lerp(new Vector3f(ar).add(0, 1.5f, .5f), es), d = new Vector3f(chao).lerp(topo, .5f).lerp(meio, es);
            if (k > 11 && k < 67.6f) {
                poe(tornado.u, "uA", a.x, a.y, a.z);
                poe(tornado.u, "uM", d.x, d.y, d.z);
                poe(tornado.u, "uB", b.x, b.y, b.z);
                tornado.u.set("uF", mx(.55f + .55f * cr, .13f, es), mx(.6f + 2.5f * cr, 2.1f, es), perna, Math.max(solta, .55f * (1 - su((k - 11) / 6)) + .25f * su((k - 64) / 3.4f)))
                        .set("uG", giro, 2.4f, mx(3 + 4 * cr, 9, es), .3f * mais(k - 36) + .3f * mais(k - 52) + .2f * es);
                tornado.desenha(this, e);
            }
            if (k > 51.6f && k < 67.4f && !cortado()) {
                poe(luz.u, "uA", a.x, a.y, a.z);
                poe(luz.u, "uM", d.x, d.y, d.z);
                poe(luz.u, "uB", b.x, b.y, b.z);
                luz.u.set("uF", .10f, .95f * (1 - .3f * dr), perna * su((k - 51.5f) / 3.5f), 1);
                luz.desenha(this, e);
            }
        }
        float bo = cortado() ? 0 : su((m - 53) / 3) * (1 - su((m - 72.6f) / 1.8f));
        if (bo > .01f) {
            brecha.u.set("uBc", boca.x, jar.y + .79f, boca.z).set("uQ", .75f * bo + .5f * mais(m - 67), .30f, bo, 0);
            brecha.desenha(this, e);
        }
        if (sobra != null && sai > 0 && sai < 13) {
            float q = sai / 13;
            poe(sobra.u, "uA", jar.x, jar.y + .05f, jar.z);
            poe(sobra.u, "uM", jar.x + .3f, jar.y + 1.6f + 2 * q, jar.z + .5f);
            poe(sobra.u, "uB", jar.x - .2f, jar.y + 3.2f + 3.2f * eo(q, 2), jar.z + 1.1f);
            sobra.u.set("uF", .6f + eo(q, 2), 1.4f + 2.2f * eo(q, 2), eo(q * 3, 2), q * q * .9f - .12f).set("uG", giro * 1.2f, 2.2f, 5, .55f * (1 - q));
            sobra.desenha(this, e);
        }
        if (!cortado()) {
            soltos(riscos.l);
        }
    }

    @Override
    void livra() {
        super.livra();
        vento.livra();
        tornado.livra();
        luz.livra();
        brecha.livra();
        barro.livra();
        coroas.livra();
        if (sobra != null) {
            sobra.livra();
        }
        if (borda != null) {
            borda.livra();
        }
    }
}
