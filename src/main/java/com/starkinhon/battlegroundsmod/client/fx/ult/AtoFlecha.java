// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.fx.AttackClock;
import com.starkinhon.battlegroundsmod.client.fx.FugaRenderer;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Sukuna's fire arrow (Fuga, C) as in the approved preview (forja/sukuna-remake/site/golpes/flecha.js): the fire runs down
// between his fingers, turns into a ball between his palms, stretches into a column, lies down with his body and opens into
// the spear head; one shot, one burst. Seconds since he started; the page's own moments below. While he holds it the arrow
// waits whole and points where he aims, then everything after the shot is counted from the server's word.
// While it forms every piece is placed in his own frame (feet at 0, front +z) and turns with him; after it, in the world.
final class AtoFlecha extends UltAto {
    private static final float TD = .8f, TB = 2.3f, TC = 4.3f, TA = 5.9f, TG = 6.45f, TS = 8.2f, SAI = 9.3f, VOO = 1.4f, SEGURA = 4;
    // the last moment is his again: the camera comes home and the arrow turns to his aim
    static final float MIRA = SAI - 1.25f;
    private static final float PX = .9375f / 16;
    // the furrow: a point of the ground every so many blocks
    private static final int PONTOS = 17;
    private static final float PASSO = 6, TRECHO = 8;

    private static final class Pedaco {
        final Fogo.Fios rasto = new Fogo.Fios(3, 0, false), vala = new Fogo.Fios(4, .05f, false);
        final Fogo.Brasas brasas = new Fogo.Brasas(1, .5f);

        void livra() {
            rasto.livra();
            vala.livra();
            brasas.livra();
        }
    }

    // One straight stretch of the flight: from here, s blocks after the shot, along d.
    private record No(float s, Vector3f p, Vector3f d) {
    }

    private final Fogo.Flecha flecha = new Fogo.Flecha(3.1f);
    private final Fogo.Fios chega = new Fogo.Fios(1, 0, true), sai = new Fogo.Fios(2, 0, false), lingua = new Fogo.Fios(5, 0, false), restos = new Fogo.Fios(6, .06f, false);
    private final Fogo.Brasas brasas = new Fogo.Brasas(1, .5f), estouro = new Fogo.Brasas(2, .6f);
    private final List<Pedaco> trechos = new ArrayList<>();
    private final List<No> caminho = new ArrayList<>();
    private final float[] vala = new float[PONTOS * 4];
    private final UltGl.Sorte dado = new UltGl.Sorte(404);
    private final AttackClock relogio = new AttackClock();
    private boolean montada;
    // it burst on the ground: what is left goes on burning there. Lit once the crater is open
    private boolean noChao, acesos;
    // where the fists end up when the arrow is ready, in his frame
    private Vector3f frenteFim = new Vector3f(), trasFim = new Vector3f();
    private Vector3f mira = new Vector3f(0, 0, 1);
    private Matrix4f lugar = new Matrix4f();
    // this scene's time at the shot and at the burst, -1 until they come
    private float tiro = -1, bateu = -1;
    private double tiroTicks;
    private float voo, andou, feito;
    private Vector3f lado = new Vector3f(1, 0, 0), onde = new Vector3f(), base = new Vector3f(), empurra = new Vector3f();
    private int onda;

    AtoFlecha(int dono, Vec3 pes, double agora) {
        super("flecha", dono, pes, agora);
        acerta(agora, 0);
        bloom = .2f;
        rumoDe(entidade());
        pe = rel(pes);
        v.set("uQ1", .75f, .09f, .02f).set("uQ2", 1.2f, .62f, .12f).set("uOndaC", 1.1f, .42f, .08f).set("uR", 22).set("uCorL", 1, .46f, .14f).set("uAmb", .34f, .115f, .085f)
                .set("uFogE", .20f, .035f, .02f).set("uDes", .25f);
    }

    // ---------- the server ----------

    void dispara(Vec3 pos, Vec3 dir, double agora) {
        if (tiro >= 0 || cortado()) {
            return;
        }
        tempo(agora);
        tiro = t;
        tiroTicks = agora * 20;
        Vector3f d = dir.normalize().toVector3f();
        caminho.add(new No(0, rel(pos), d));
        lado = new Vector3f(rz, 0, -rx);
        onde = rel(pos);
        for (int i = 0; i < PONTOS; i++) {
            vala[i * 4 + 1] = -1000;
        }
        marcaVala(0);
        treme(pos, .12f, 6);
    }

    // The arrow bent: from pos, s blocks after the shot, it goes along dir.
    void vira(Vec3 pos, Vec3 dir, float s) {
        if (tiro < 0 || bateu >= 0) {
            return;
        }
        caminho.removeIf(n -> n.s >= s && n.s > 0);
        caminho.add(new No(s, rel(pos), dir.normalize().toVector3f()));
        marcaVala(Math.max(s, andou) + 1);
    }

    void explode(Vec3 pos, Vec3 dir, double agora) {
        if (bateu >= 0 || cortado()) {
            return;
        }
        if (tiro < 0) {
            dispara(pos, dir, agora);
        }
        tempo(agora);
        bateu = t;
        Vector3f h = rel(pos);
        float chao = UltCena.chao(ancora, h.x, h.z, h.y);
        // on the ground it stands on it; up high (a wall, a body in the air) the egg opens round the place it hit
        noChao = Math.abs(h.y - chao) < 3.5f;
        base = new Vector3f(h.x, noChao ? Math.min(chao, h.y) : h.y - 36 * .4f, h.z);
        monta(base);
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double longe = cam.distanceTo(pos);
        if (longe < 110) {
            ScreenFx.impactFrame(new int[] {0, 2}, 1, 0xFFFFFF, pos, 0);
            Tinta.depois(.1, () -> ScreenFx.flash(0xFFD180, .3f, 4));
        }
        ScreenShake.start((float) (1.5 * (1 - su((float) (longe - 40) / 90))), 22);
    }

    // The big tongues the egg lets go when it tears, and its embers.
    private void monta(Vector3f o) {
        for (int i = 0; i < 46; i++) {
            float a = dado.f() * 6.283f, r = 10 + 14 * dado.f(), y = 1 + 22 * dado.f() * dado.f(), c = (float) Math.cos(a), s = (float) Math.sin(a);
            Vector3f p = new Vector3f(o.x + c * r, o.y + y - 2, o.z + s * r);
            lingua.poe(p, new Vector3f(p).add(c * 5 * dado.f(), 9 + 15 * dado.f(), s * 5 * dado.f()), (dado.f() - .5f) * 3.5f, .55f + 1.25f * dado.f(), .7f + .7f * dado.f(),
                    .6f + .3f * dado.f(), .7f + 1.5f * dado.f());
        }
        for (int i = 0; i < 420; i++) {
            boolean c = i < 200;
            Vector3f d = solto();
            d.y = Math.abs(d.y);
            float r = c ? 9 + 5 * dado.f() : 30 * dado.f();
            Vector3f p = new Vector3f(o.x + d.x * r, o.y + (c ? 3 + 9 * dado.f() : 1 + 26 * dado.f()), o.z + d.z * r);
            estouro.poe(p, d.mul(c ? 30 + 42 * dado.f() : 3).add(0, c ? 9 * dado.f() : 1, 0), c ? .1f * dado.f() : .8f + 1.8f * dado.f(), 1 + 1.6f * dado.f(),
                    c ? .14f + .3f * dado.f() * dado.f() : .06f + .14f * dado.f(), 2.2f);
        }
    }

    // ---------- the pieces of the forming, once his hands' path is known ----------

    private Vector3f solto() {
        double a = dado.d() * 6.283, y = dado.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return new Vector3f((float) (Math.cos(a) * q), (float) y, (float) (Math.sin(a) * q));
    }

    private static Vector3f mao(int qual, float t) {
        return FugaRenderer.hand(Math.min(t, SAI) * 20, qual);
    }

    private void forma() {
        montada = true;
        frenteFim = mao(1, SAI);
        trasFim = mao(0, SAI);
        // locks coming to the ball from far and from every side
        Vector3f c = new Vector3f(0, 18 * PX, 9 * PX);
        for (int i = 0; i < 58; i++) {
            Vector3f d = solto();
            d.y = d.y * .7f + .15f;
            float u = i / 58f, r = .7f + 1.9f * dado.f() * (.35f + .65f * u);
            chega.poe(new Vector3f(d).mul(r).add(c), new Vector3f(d).mul(.10f), (dado.f() < .8f ? 1 : -1) * (2.5f + 3 * dado.f()), TB - .25f + u * (TA - TB - .3f), .75f + .55f * dado.f(),
                    .35f + .35f * dado.f(), .022f + .045f * dado.f() * dado.f());
        }
        // fire running down between his fingers
        for (int i = 0; i < 34; i++) {
            float f = (i % 4 - 1.5f) * .055f, u = i / 34f, q = TD - .05f + u * (TB - TD + .25f), dura = .45f + .35f * dado.f();
            Vector3f m = mao(0, q + .1f).add(0, -.03f, .04f + .06f * dado.f());
            float cai = .25f + .55f * dado.f();
            sai.poe(new Vector3f(m).add(f, 0, 0), new Vector3f(m).add(f * (2 + 2 * dado.f()) + .1f * u, -cai, .05f + .2f * (dado.f() - .5f)), 1.2f * (dado.f() - .5f), q, dura,
                    .5f + .3f * dado.f(), .010f + .022f * dado.f() * Math.min(1, .3f + u * 2));
        }
        // the head closes with ribbons coming back to it
        for (int i = 0; i < 26; i++) {
            float a = dado.f() * 6.283f, w = .5f + .8f * dado.f(), s = (float) Math.sin(a);
            Vector3f p = new Vector3f(frenteFim).add((float) Math.cos(a) * w * .7f, s * w, -.5f + 1.1f * dado.f());
            float z = .1f + dado.f();
            sai.poe(p, new Vector3f(frenteFim).add(0, .12f * s, z), (dado.f() < .5f ? -1 : 1) * (1.5f + 2 * dado.f()), TG - .1f + 1.15f * i / 26, .6f + .4f * dado.f(), .45f + .3f * dado.f(),
                    .025f + .04f * dado.f());
        }
        // then it lets tongues go backwards, for as long as he may hold it
        float ate = SAI + SEGURA + .3f - TG - 1.2f;
        int n = Math.round(ate * 26 / (SAI - TG - 1.2f));
        for (int i = 0; i < n; i++) {
            float a = dado.f() * 6.283f, w = .35f + .6f * dado.f(), ux = (float) Math.cos(a) * .6f, uy = (float) Math.sin(a), k = .4f + .6f * dado.f();
            Vector3f p = new Vector3f(frenteFim).add(ux * w * .5f, uy * w * .5f, .25f * dado.f());
            sai.poe(p, new Vector3f(p).add(ux * k, uy * k + .25f * dado.f(), -.4f - .9f * dado.f()), (dado.f() - .5f) * 3, TG + .8f + ate * (i + dado.f()) / n, .5f + .4f * dado.f(),
                    .5f + .3f * dado.f(), .028f + .05f * dado.f());
        }
        int nb = Math.round(150 * (SAI + SEGURA - TD) / (SAI - TD));
        for (int i = 0; i < nb; i++) {
            float u = (i + dado.f()) / nb;
            Vector3f d = solto();
            brasas.poe(new Vector3f(d).mul(.3f + 1.6f * dado.f()).add(c), new Vector3f(d).mul(.3f + .8f * dado.f()), TD + .3f + u * (SAI + SEGURA - TD), 1 + 1.1f * dado.f(),
                    .008f + .014f * dado.f() * dado.f(), .35f);
        }
    }

    // ---------- the flight ----------

    // The tip, s blocks after the shot.
    private Vector3f ponta(float s) {
        No n = no(s);
        return new Vector3f(n.d).mul(s - n.s).add(n.p);
    }

    private No no(float s) {
        No n = caminho.get(0);
        for (No o : caminho) {
            if (o.s <= s) {
                n = o;
            }
        }
        return n;
    }

    // How many seconds after the shot it is s blocks away.
    private static float quando(float s) {
        return VOO * (float) Math.pow(Math.max(0, s) / 44, .8);
    }

    // The ground under the flight from s blocks on, read before the server opens it.
    private void marcaVala(float de) {
        for (int i = 0; i < PONTOS; i++) {
            float s = (float) Fuga.TRENCH_FROM + i * PASSO;
            if (s < de) {
                continue;
            }
            Vector3f p = ponta(s);
            float chao = UltCena.chao(ancora, p.x, p.z, -1000), alto = p.y - chao;
            vala[i * 4] = p.x;
            vala[i * 4 + 1] = chao < -900 || alto < -1 || alto > Fuga.TRENCH_ABOVE + .5f ? -1000 : chao;
            vala[i * 4 + 2] = p.z;
            vala[i * 4 + 3] = s;
        }
    }

    // What the arrow leaves behind over one stretch, standing still in the world: made just before it gets there.
    private void trecho(float de) {
        Pedaco t = new Pedaco();
        for (int i = 0; i < 12; i++) {
            float s = de + TRECHO * (i + dado.f() * .7f) / 12, g = 1 + 1.5f * Math.min(1, s / 44), a = dado.f() * 6.283f;
            Vector3f d = no(s).d, up = new Vector3f(d).cross(lado).normalize(), o = new Vector3f(lado).mul((float) Math.cos(a)).add(new Vector3f(up).mul((float) Math.sin(a) * .9f + .2f));
            Vector3f p = ponta(Math.max(0, s - 1.2f)).add(new Vector3f(o).mul(g * (.15f + .4f * dado.f())));
            Vector3f b = new Vector3f(p).add(new Vector3f(o).mul(.4f + 1.1f * dado.f())).add(0, .4f + .8f * dado.f(), 0).add(new Vector3f(d).mul(2 + 2.5f * dado.f() * g));
            t.rasto.poe(p, b, (dado.f() - .5f) * 3, quando(s) + .01f, .26f + .32f * dado.f(), .6f + .3f * dado.f(), g * (.05f + .10f * dado.f()));
        }
        for (int i = 0; i < 20; i++) {
            float s = de + TRECHO * (i + dado.f()) / 20, e = dado.f() < .5f ? -1 : 1;
            float x = e * (.5f + .7f * dado.f()), y = -.9f + .5f * dado.f(), h = 1.5f + 2.1f * dado.f() * dado.f(), fora = e * .5f * dado.f(), vai = .7f * (dado.f() - .3f);
            float giro = (dado.f() - .5f) * 2.4f, q = quando(s) + .05f + .9f * dado.f() * dado.f(), dura = .45f + .5f * dado.f(), comp = .75f + .2f * dado.f(), g = .10f + .16f * dado.f();
            Vector3f c = ponta(s), d = no(s).d;
            float chao = UltCena.chao(ancora, c.x, c.z, -1000), alto = c.y - chao;
            if (s < Fuga.TRENCH_FROM || chao < -900 || alto < -1 || alto > Fuga.TRENCH_ABOVE) {
                continue;
            }
            Vector3f p = new Vector3f(c.x + lado.x * x, chao + y, c.z + lado.z * x);
            t.vala.poe(p, new Vector3f(p).add(lado.x * fora + d.x * vai, h, lado.z * fora + d.z * vai), giro, q, dura, comp, g);
        }
        for (int i = 0; i < 16; i++) {
            float s = de + TRECHO * dado.f();
            Vector3f d = solto();
            t.brasas.poe(ponta(s).add(new Vector3f(d).mul(.6f)), new Vector3f(d).mul(3).add(0, 1, 0).add(new Vector3f(no(s).d).mul(4)), quando(s), .6f + .9f * dado.f(),
                    .03f + .05f * dado.f() * dado.f(), 1);
        }
        trechos.add(t);
    }

    // ---------- the frame ----------

    @Override
    float fim() {
        return bateu >= 0 ? bateu + 5.9f : tiro >= 0 ? t + 5 : Math.max(t + 5, SAI + SEGURA + 6);
    }

    @Override
    float peso() {
        return su(t / .5f) * (cortado() ? 1 - su((th - 1.1f) / .5f) : 1 - su((t - fim() + .6f) / .6f));
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("sukuna.fuga");
    }

    @Override
    boolean cobre(String skill) {
        return skill.startsWith("sukuna.fuga");
    }

    @Override
    Vec3 centro() {
        return tiro < 0 ? ancora : ancora.add(onde.x, onde.y, onde.z);
    }

    @Override
    void quadro(double agora) {
        Entity e = entidade();
        boolean voa = tiro >= 0;
        if (!voa && e != null && !cortado()) {
            float p = UltCena.parcial(), yaw = (float) Math.toRadians(e.getViewYRot(p));
            pe = pes();
            rumo(-Math.sin(yaw), Math.cos(yaw));
            // where he aims, as his own frame sees it
            Vec3 o = e.getViewVector(p);
            mira = new Vector3f((float) (o.x * rz - o.z * rx), (float) o.y, (float) (o.x * rx + o.z * rz));
        }
        lugar = new Matrix4f(rz, 0, -rx, 0, 0, 1, 0, 0, rx, 0, rz, 0, pe.x, pe.y, pe.z, 1);
        if (!montada && FugaRenderer.hand(0, 0) != null) {
            forma();
        }
        if (voa && bateu < 0 && !cortado()) {
            voo = (float) (relogio.age(agora * 20 - tiroTicks, a -> ancora.add(new Vec3(ponta((float) Fuga.flown(a))))) / 20);
            empurra = relogio.moved(UltCena.parcial()).toVector3f();
            if (relogio.dead()) {
                // held by a clash that ended: the clash made the blast, the arrow is gone
                corta(agora);
            }
        }
        if (!cortado() && (!voa && t > SAI + SEGURA + 3 || voa && bateu < 0 && !relogio.clashing() && voo > 4)) {
            corta(agora);
        }
        andou = voa ? (float) Fuga.flown(voo * 20) : 0;
        if (voa) {
            onde = bateu >= 0 ? new Vector3f(base) : ponta(andou).add(empurra);
        }
        while (voa && bateu < 0 && feito < andou + TRECHO && feito < 96) {
            trecho(feito);
            feito += TRECHO;
        }
        ondas();
        luzes();
    }

    // What the forming has got to: the numbers of the page's quadro().
    private float nasce, cc, ae, ga;

    private void luzes() {
        boolean voa = tiro >= 0;
        float q = bateu < 0 ? -1 : t - bateu, vt = voa ? voo : 0;
        float esc = su((t - TD) / 2.4f) * (1 - su((q - 3) / 2));
        v.set("uDark", esc * .94f * cc());
        nasce = (float) Math.pow(su((t - TB) / 1.9f), .75);
        cc = su((t - TC - .25f) / .95f);
        ga = su((t - TG) / 1);
        ae = cl((t - TG - .45f) / 1.25f, 0, 1);
        float pul = 1 + .10f * (float) (Math.sin(t * 31) * Math.sin(t * 17.3)), some = corta;
        if (q < 0) {
            float fo = su((t - TD) / 1.2f) * .28f + nasce * .4f + cc * .2f + su(ae * 1.2f) * .4f;
            Vector3f b;
            if (voa) {
                b = new Vector3f(onde).sub(new Vector3f(no(andou).d).mul(.8f));
            } else {
                Vector3f r = montada ? mao(0, t) : new Vector3f(0, 1, .4f), l = montada ? mao(1, t) : new Vector3f(0, 1, .4f);
                Vector3f m = new Vector3f(r).lerp(new Vector3f(r).lerp(l, .5f), su((t - TB) / .8f)).lerp(new Vector3f(l).add(new Vector3f(aponta()).mul(.6f)), ga);
                b = lugar.transformPosition(m);
            }
            poe("uBola", b);
            v.set("uBr", .2f + .8f * ga).set("uLuz", fo * pul * (1 + .45f * pulso) * (voa ? mx(.62f, 1.1f, su(vt / .15f)) : .62f) * some)
                    .set("uAlc", 4.5f + 4 * ga + (voa ? 9 * su(vt / .4f) : 0));
            v.set("uImp", pe.x, pe.y, pe.z).set("uOnda", gR).set("uOndaF", gF * .26f * su((gR - .5f) / 4)).set("uBrasa", 0);
            volLiga = false;
        } else {
            v.set("uBola", base.x, base.y + 13, base.z).set("uBr", 14).set("uLuz", 2.3f * su(q / .05f) * exp(-Math.max(0, q - 1) * .9f) * pul).set("uAlc", 52);
            poe("uImp", base);
            v.set("uOnda", q * 62).set("uOndaF", 1.2f * exp(-q * 3.2f)).set("uBrasa", exp(-Math.max(0, q - 1.2f) * .55f));
            volLiga = q > 0 && q < 4.1f;
            // it tears slower and slower while it cools, down to the last small pieces
            if (volLiga) {
                float cr = 1 - exp(-q * 8.5f), ra = .38f * su((q - .65f) / 1.2f) + .62f * cl((q - 1.6f) / 2.5f, 0, 1), rm = 23 * cr * (1 + .05f * q), h = Math.max(.8f, 36 * (1 - exp(-q * 6.2f)) * (1 + .10f * q));
                v.set("uOv", base.x, base.y - 1.5f, base.z, q).set("uOt", Math.max(.6f, rm), h, ra, .56f + .55f * exp(-q * 6) - .30f * su((q - .35f) / 1.9f) - .10f * su((q - 1.7f) / 1.8f))
                        .set("uVS", base.x, base.y + h * .48f, base.z, Math.max(rm * 1.45f, h * .78f)).set("uPiso", base.y - 9);
            }
            if (q < .6f) {
                Tinta.dobra(ancora.add(base.x, base.y + 9, base.z), 40, .55 * (1 - q / .6), 2, eo(q / .6f, 2));
            }
        }
        v.set("uVp", vala).set("uVf", voa ? t - tiro : 0, 1.9f, voa ? some : 0, andou);
        if (voa && bateu < 0 && vt < .25f) {
            Tinta.dobra(ancora.add(onde.x, onde.y, onde.z), 3, .4 * (1 - vt / .25), 2, eo(vt / .25f, 2) * .9);
        }
    }

    private float cc() {
        return super.cc;
    }

    // ---------- the rings of heat ----------

    private float pulso, gR, gF;

    private void ondas() {
        pulso = gR = gF = 0;
        double[] w;
        for (int i = 0; (w = Fuga.wave(false, i)) != null; i++) {
            float a = t - (float) w[0];
            if (a <= 0 || tiro >= 0 && w[0] > tiro || cortado() && w[0] > tc) {
                break;
            }
            if (i >= onda) {
                onda = i + 1;
                treme(ancora.add(pe.x, pe.y, pe.z), .035f * (float) w[1], 7);
            }
            float k = a / (float) Fuga.WAVE_LIFE, r = (float) Fuga.waveRadius(false, w[2], a), f = (float) w[1];
            if (k >= 1) {
                continue;
            }
            if (1 - k > gF) {
                gF = 1 - k;
                gR = r;
            }
            pulso = Math.max(pulso, f * exp(-a * 5) * su(a / .05f));
            Vector3f m = lugar.transformPosition(new Vector3f(0, 1.15f, .3f));
            Tinta.dobra(ancora.add(m.x, m.y, m.z), 1.9, .30 * f * (1 - k), 2, eo(k, 2));
        }
    }

    private static void treme(Vec3 onde, float k, float solta) {
        Tinta.treme(onde, k, solta);
    }

    // The arrow's way in his frame: straight ahead while the camera is away, then his aim.
    private Vector3f aponta() {
        return new Vector3f(0, 0, 1).lerp(mira, su((t - MIRA) / 1)).normalize();
    }

    @Override
    void malhas() {
        solidas = true;
        boolean voa = tiro >= 0;
        float q = bateu < 0 ? -1 : t - bateu, ate = voa ? tiro : cortado() ? tc : -1;
        if (montada) {
            Vector3f r = mao(0, t), l = mao(1, t);
            if (!voa) {
                seguraFlecha(r, l);
            }
            chega.desenha(this, t, lugar, new Vector3f(r).lerp(l, .5f), ate);
            sai.desenha(this, t, lugar, null, ate);
            brasas.desenha(this, t, lugar, ate);
        }
        double[] w;
        for (int i = 0; (w = Fuga.wave(false, i)) != null && w[0] < t; i++) {
            if (tiro >= 0 && w[0] > tiro || cortado() && w[0] > tc) {
                break;
            }
            float a = t - (float) w[0];
            Fogo.onda(this, pe, (float) Fuga.waveRadius(false, w[2], a), a / (float) Fuga.WAVE_LIFE, .5f + .75f * (float) w[1], i * 7.3f + 1);
        }
        if (!voa) {
            return;
        }
        float vt = t - tiro;
        if (q < .04f) {
            Vector3f d = no(andou).d;
            flecha.zera();
            flecha.rc = .08f + .22f * su(voo / .5f);
            flecha.g = 1 + 2.2f * su(voo / 1.1f);
            flecha.ab = 1 - .10f * su(voo / .2f);
            flecha.sol = .25f * su(voo / .3f);
            flecha.apaga = 1.4f * (1 - corta);
            flecha.up.set(new Vector3f(d).cross(lado));
            Vector3f f = new Vector3f(onde).sub(new Vector3f(d).mul((float) Fuga.TIP_AHEAD * flecha.g));
            float atras = mx(frenteFim.distance(trasFim), 2.4f, su(voo / .3f));
            flecha.desenha(this, Fogo.MUNDO, new Vector3f(d).mul(-atras).add(f), f);
        }
        // the clash holds the arrow but not what it left behind
        for (Pedaco p : trechos) {
            float lim = bateu >= 0 ? bateu - tiro : cortado() ? tc - tiro : quando(andou);
            p.rasto.desenha(this, vt, Fogo.MUNDO, null, lim);
            p.vala.desenha(this, vt, Fogo.MUNDO, null, lim + 1);
            p.brasas.desenha(this, vt, Fogo.MUNDO, lim);
        }
        if (q > 0) {
            lingua.desenha(this, q, Fogo.MUNDO, null, -1);
            if (!acesos && noChao && q > 1.1f) {
                acesos = true;
                Fogo.restos(restos, dado, ancora, base, 21, 190, 1.2f, 3.4f, 7.5f);
            }
            restos.desenha(this, q, Fogo.MUNDO, null, -1);
            estouro.desenha(this, q, Fogo.MUNDO, -1);
        }
    }

    // The ball grows between his palms, stretches with his hands into the column; the head comes thin out of the fist and then
    // opens its wings.
    private void seguraFlecha(Vector3f r, Vector3f l) {
        float es = su((t - TC) / 1.15f), cb = nasce * (1 - su((t - TC - .75f) / .75f)), resp = .018f * (float) Math.sin(t * 3.1) + .012f * (float) Math.sin(t * 7.3);
        flecha.zera();
        flecha.rb = cb * mx(.31f, .15f, es) * (1 + .05f * (float) Math.sin(t * 11));
        flecha.es = 1 + 2.1f * es;
        flecha.rc = cc * mx(.115f, .055f, su((t - TG) / 1.1f));
        flecha.g = ga * (.92f + .08f * su((t - TS) / .7f));
        flecha.ab = .13f + .87f * (su(ae) + .10f * (float) Math.sin(ae * 3.1416) * ae) + resp * su(ae * 2);
        flecha.sol = 1.1f * (float) Math.sin(3.1416 * cl((t - TG - .2f) / 1.7f, 0, 1));
        flecha.apaga = 1.4f * (1 - corta);
        Vector3f tras = new Vector3f(r), frente = new Vector3f(l), d = aponta();
        if (t >= TG - .3f) {
            float u = su((t - TG + .3f) / 1.2f), longe = tras.distance(frente);
            frente.add(new Vector3f(d).mul(.16f * u));
            tras.lerp(new Vector3f(d).mul(-longe - .16f).add(frente), u * .85f);
        }
        Vector3f n = new Vector3f(frente).sub(tras).normalize();
        flecha.up.set(0, n.z, -n.y - .7f * (1 - su((t - TC) / 1.2f)));
        flecha.desenha(this, lugar, tras, frente);
    }

    @Override
    void livra() {
        chega.livra();
        sai.livra();
        lingua.livra();
        restos.livra();
        brasas.livra();
        estouro.livra();
        trechos.forEach(Pedaco::livra);
        trechos.clear();
    }

    // FugaCinema has the camera until MIRA; then it is this one over his shoulder.
    @Override
    void camera(Lente c, float n) {
        float vt = tiro < 0 ? -1 : t - tiro, q = bateu < 0 ? -1 : t - bateu, volta = bateu < 0 ? 1 : 1 - lento((q - 2.1f) / 1.7f), w = n * volta * su((t - MIRA) / 1.25f);
        c.d = 4 + w * (-.3f + 2.2f * su(vt / .5f) + 4.5f * lento((q + .1f) / 1.1f));
        c.lado = .95f + w * (1 - .7f * su(vt / .7f));
        c.alto = .15f + w * (.7f * su(vt / .8f) + 4.6f * lento((q + .1f) / 1.1f));
        c.sobe = w * 9 * su((q + .1f) / .6f) * (1 - su((q - 2.6f) / .8f));
        c.fov = 70 + 6 * w * su(vt / .25f);
    }
}
