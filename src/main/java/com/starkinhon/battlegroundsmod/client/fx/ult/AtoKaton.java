// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Madara's Katon (Z), Gōka Mekkyaku, as in the approved preview (forja/madara-remake/site/golpes/katon.js): nothing at the mouth
// until the breath, then a thread of fire that opens into a wall of painted lobes, 37.5 blocks by 20, which turns with his aim.
// It never goes out at once: it tears, rises and cools, and low flames stay on the ground it burned. Seconds since the key.
final class AtoKaton extends AtoMadara {
    private static final float T0 = 53 / 20f, DUR = 111 / 20f, CRE = 18 / 20f, APA = 2.6f, LEN = 37.5f;
    private static Mesh barba;

    private final UltGl.Sorte dado = new UltGl.Sorte(1207);
    private final Fogo.Fios fios = new Fogo.Fios(3, 0, false), ultimas = new Fogo.Fios(4, 0, false), chao = new Fogo.Fios(5, 0, false);
    private final Fogo.Brasas brasas = new Fogo.Brasas(1, 1.1f), sobra = new Fogo.Brasas(2, 1.1f), cuspe = new Fogo.Brasas(9, .7f);
    // when the breath ends: on its own, or as he stops it
    private float acaba = T0 + DUR;
    private boolean montada, acesos;
    private Vector3f boca = new Vector3f(), dir = new Vector3f(0, 0, 1), dx = new Vector3f(1, 0, 0), dy = new Vector3f(0, 1, 0), olho = new Vector3f();
    private Matrix4f lugar = new Matrix4f();
    // how far the way is clear in front of him
    private float livre = LEN * 1.1f, quer = LEN * 1.1f;
    private long visto;

    AtoKaton(int dono, Vec3 pes, double agora) {
        super("katon", dono, pes, agora);
        bloom = .16f;
        v.set("uAmb", .60f, .17f, .10f);
        torra = new Torra(ancora, pe, pe.y);
        mira();
    }

    // His mouth and where it points, as the server measures it (Katon.mouth).
    private void mira() {
        Entity e = entidade();
        if (e == null || cortado() || t > acaba) {
            return;
        }
        float p = UltCena.parcial();
        dir = e.getViewVector(p).toVector3f().normalize();
        dx = Math.abs(dir.y) > .99f ? new Vector3f(rz, 0, -rx) : new Vector3f(0, 1, 0).cross(dir);
        dx.normalize();
        dy = new Vector3f(dir).cross(dx);
        if (Math.abs(dir.y) < .99f) {
            rumo(dir.x, dir.z);
        }
        olho = rel(e.getEyePosition(p));
        pe = pes();
        boca = new Vector3f(olho).add(new Vector3f(dir).mul(.34f)).add(0, primeiraPessoa() ? -.42f : -.08f, 0).add(new Vector3f(dx).mul(.1f));
        lugar = new Matrix4f(dx.x, dx.y, dx.z, 0, dy.x, dy.y, dy.z, 0, dir.x, dir.y, dir.z, 0, boca.x, boca.y, boca.z, 1);
        long agora = com.starkinhon.battlegroundsmod.client.fx.ScreenFx.now();
        if (t > T0 - .1f && agora != visto && Minecraft.getInstance().level != null) {
            visto = agora;
            Vec3 de = mundo(boca), ate = de.add(new Vec3(dir).scale(LEN + 4));
            var hit = Minecraft.getInstance().level.clip(new ClipContext(de, ate, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e));
            quer = hit.getType() == HitResult.Type.MISS ? LEN * 1.1f : (float) hit.getLocation().distanceTo(de) + 1.5f;
        }
        livre += cl(quer - livre, -160 * dt, 60 * dt);
    }

    private static float frente(float q) {
        return LEN * Math.min(1, q / CRE) * (1 + .03f * (float) Math.sin(q * 5));
    }

    // Everything here in his mouth's own frame: it turns with the breath.
    private void monta() {
        montada = true;
        // tongues that leave the wall and die in the air
        for (int i = 0; i < 90; i++) {
            float s = 5 + 30 * (float) Math.pow(dado.d(), .7), a = dado.f() * 3.1416f, r = .18f + 20 * (float) Math.pow(s / LEN, 1.18), w = .72f + .3f * dado.f(), q = T0 + CRE * s / LEN + dado.f() * (DUR - .6f);
            float ca = (float) Math.cos(a), sa = (float) Math.sin(a), k = (.16f + .22f * dado.f()) * r + 1;
            Vector3f p = new Vector3f(ca * r * w, Math.max(-1, sa * r * w * .9f), s), f = new Vector3f(ca * .7f, .5f + sa * .7f, 1.1f).normalize();
            fios.poe(p, new Vector3f(p).add(f.mul(k)), (dado.f() - .5f) * 3, q, .4f + .45f * dado.f(), .55f + .35f * dado.f(), r * (.018f + .045f * dado.f()));
        }
        for (int i = 0; i < 200; i++) {
            float s = 2 + 33 * dado.f(), a = dado.f() * 3.1416f, r = .2f + .5f * s, q = T0 + CRE * s / LEN + dado.f() * DUR;
            brasas.poe(new Vector3f((float) Math.cos(a) * r, (float) Math.sin(a) * r * .85f, s), solto(dado).mul(2.5f).add(0, 2.4f, 5), q, .8f + 1.4f * dado.f(),
                    .025f + .085f * dado.f() * dado.f(), 1.6f);
        }
        // what the breath throws back round his face
        for (int i = 0; i < 70; i++) {
            float l = dado.f() < .5f ? 1 : -1, q = i < 16 ? T0 + .04f * dado.f() : T0 + dado.f() * (DUR - .3f);
            cuspe.poe(new Vector3f(l * (.24f + .10f * dado.f()), (dado.f() - .5f) * .34f, -.1f - .3f * dado.f()), new Vector3f(l * (.5f + 1.3f * dado.f()), .3f + 1.2f * dado.f(), -2.2f - 2.6f * dado.f()),
                    q, .3f + .55f * dado.f(), .014f + .03f * dado.f() * dado.f(), .5f);
        }
    }

    // The breath is over: seconds from there. The last locks rise from the wall as it tears, low flames lick the burned ground.
    private void apaga() {
        acesos = true;
        float alcance = Math.min(LEN, Math.min(frente(acaba - T0), livre));
        for (int i = 0; i < 64; i++) {
            float k = i / 64f, s = Math.min(alcance, 7) + Math.max(0, alcance - 10) * dado.f(), a = .25f + 2.6f * dado.f(), r = .18f + 20 * (float) Math.pow(s / LEN, 1.18), w = (.75f - .45f * k) * (.6f + .5f * dado.f());
            Vector3f p = new Vector3f((float) Math.cos(a) * r * w, Math.max(-.6f, (float) Math.sin(a) * r * w * .9f + 2.6f * k * k), s + 2);
            ultimas.poe(p, new Vector3f(p).add((dado.f() - .5f) * 2.4f, (2.2f + 3 * dado.f()) * (1 - .4f * k), .6f + 1.6f * dado.f()), (dado.f() - .5f) * 2.4f, .25f + 2.1f * k, .55f + .55f * dado.f(),
                    .6f + .3f * dado.f(), (.16f + .42f * dado.f()) * (1 - .55f * k));
        }
        for (int i = 0; i < 90; i++) {
            float s = 2 + Math.max(0, alcance - 3) * dado.f(), a = dado.f() * 3.1416f, r = (.2f + .5f * s) * dado.f();
            sobra.poe(new Vector3f((float) Math.cos(a) * r, (float) Math.sin(a) * r * .8f, s), solto(dado).mul(1.4f).add(0, 2.2f, 1.5f), .2f + 2.3f * dado.f(), .8f + .9f * dado.f(),
                    .03f + .08f * dado.f() * dado.f(), 1.6f);
        }
        for (int i = 0; i < 170; i++) {
            float k = i / 170f, h = (.5f + 1.9f * dado.f() * dado.f()) * (1 - .65f * k);
            Vector3f p = torra.ponto(dado, .5f);
            if (p == null) {
                continue;
            }
            p.y -= .15f;
            chao.poe(p, new Vector3f(p).add((dado.f() - .5f) * .8f, h, (dado.f() - .5f) * .9f), (dado.f() - .5f) * 2, -.2f + 3 * (float) Math.pow(k, 1.35), .55f + .6f * dado.f(), .95f,
                    (.14f + .22f * dado.f()) * (1 - .55f * k));
        }
    }

    @Override
    void poseCortou(double agora) {
        tempo(agora);
        if (t < T0) {
            corta(agora);
        } else if (t < acaba) {
            // he stopped it, or it was stopped: the fire already out burns away like at the end of any breath
            acaba = t;
        }
    }

    @Override
    float fim() {
        return acaba + 4.2f;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals("madara.katon");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("madara.katon");
    }

    @Override
    Vec3 centro() {
        return mundo(new Vector3f(boca).add(new Vector3f(dir).mul(t > T0 ? 12 : 0)));
    }

    @Override
    void quadro(double agora) {
        mira();
        if (!montada && t > T0 - 1) {
            monta();
        }
        float q = t - T0, f = t - acaba;
        if (!acesos && f > -.2f && t > T0) {
            apaga();
        }
        float viva = su(q / .12f) * (1 - su((f - .2f) / 2.3f)), pul = 1 + .06f * (float) Math.sin(t * 23) + .05f * (float) Math.sin(t * 37.7);
        float g = q > 0 ? Math.min(frente(Math.min(q, acaba - T0)), livre) : 0;
        v.set("uDark", 0).set("uBr", 1 + g * .22f).set("uLuz", 3 * viva * pul * corta).set("uAlc", 4 + g * .36f);
        poe("uBola", new Vector3f(boca).add(new Vector3f(dir).mul(q > 0 ? Math.max(1, g * .46f) : 0)).add(0, q > 0 ? 1.5f + g * .24f : 0, 0));
        if (q > 0 && f < 0) {
            torra.leque(boca, dir, Math.min(g, LEN) * su(q / .5f));
        }
        torra.poe(this, boca, 1 - .62f * su((f - .2f) / 2.4f), 6.5f * su(q / 1.6f), su(q / .3f) * (1 - su((f - 2.6f) / 1.4f)));
        volLiga = q > .01f && f < APA && !cortado();
        if (volLiga) {
            float fe = g + 3 * Math.max(0, f), m = Math.max(2, fe * .5f + 1), k = f / APA;
            v.set("uKa", q, Math.max(.4f, fe), f > 0 ? 27 * (float) Math.pow(f / 2.3f, 1.2) : 0, f > 0 ? .74f * (float) Math.pow(k, .85) + .26f * (float) Math.pow(k, 7) : 0);
            poe("uBo", boca);
            poe("uDi", dir);
            poe("uDx", dx);
            poe("uDy", dy);
            v.set("uKf", .30f * exp(-q * 3.5f)).set("uPiso", pe.y - 40);
            Vector3f c = new Vector3f(boca).add(new Vector3f(dir).mul(m)).add(new Vector3f(dy).mul(g * .13f));
            v.set("uVS", c.x, c.y, c.z, m * 1.36f + 1.2f);
        }
        if (q > 0 && q < .45f) {
            Tinta.dobra(mundo(new Vector3f(boca).add(new Vector3f(dir).mul(3 + 26 * q))), 5 + 34 * q, .5 * (1 - q / .45), 2, .8);
        }
    }

    @Override
    void malhas() {
        solidas = true;
        float q = t - T0, f = t - acaba;
        if (!montada || cortado()) {
            return;
        }
        fios.desenha(this, t, lugar, null, acaba);
        brasas.desenha(this, t, lugar, acaba);
        if (!primeiraPessoa()) {
            cuspe.desenha(this, t, lugar, acaba);
            barbas(su((q + .02f) / .22f), su((f + .1f) / .45f));
        }
        ultimas.desenha(this, f, lugar, null, -1);
        sobra.desenha(this, f, lugar, -1);
        chao.desenha(this, f, Fogo.MUNDO, null, -1);
    }

    // side, height, length | thickness, seed, pace of each of the six
    private static final float[][] LINGUAS = {{1, .05f, 1.35f, .062f, .13f, 7.1f}, {-1, .01f, 1.62f, .070f, .37f, 5.9f}, {1, -.10f, 1, .050f, .58f, 8.3f}, {-1, -.13f, 1.18f, .046f, .71f, 9.2f},
            {1, .15f, .82f, .040f, .86f, 10.1f}, {-1, .13f, 1.05f, .052f, .24f, 6.6f}};

    private void barbas(float nasce, float some) {
        if (nasce <= .01f || some >= 1) {
            return;
        }
        if (barba == null) {
            int nu = 28, nc = 6, o = 0;
            List<Float> p = new ArrayList<>(), l = new ArrayList<>(), m = new ArrayList<>();
            List<Integer> ix = new ArrayList<>();
            for (float[] k : LINGUAS) {
                for (int i = 0; i <= nu; i++) {
                    for (int j = 0; j <= nc; j++) {
                        p.addAll(List.of(i / (float) nu, (float) (j / (double) nc * Math.PI * 2), 0f));
                        l.addAll(List.of(k[0], k[1], k[2], 0f));
                        m.addAll(List.of(k[3], k[4], k[5], 0f));
                        if (i < nu && j < nc) {
                            int a = o + i * (nc + 1) + j;
                            ix.addAll(List.of(a, a + nc + 1, a + 1, a + 1, a + nc + 1, a + nc + 2));
                        }
                    }
                }
                o += (nu + 1) * (nc + 1);
            }
            barba = new Mesh(ix.stream().mapToInt(i -> i).toArray()).data(0, 3, tudo(p)).data(3, 4, tudo(l)).data(4, 4, tudo(m));
        }
        // flat like the wind of it: it goes back over his shoulders whatever the pitch
        Vector3f z = new Vector3f(rx, 0, rz), x = new Vector3f(rz, 0, -rx);
        desenha("madara_barba", barba, 0, UltGl.SOLIDA, new Vals().set("uCe", olho.x, olho.y - .1f, olho.z).set("uHx", x.x, x.y, x.z).set("uHy", 0, 1, 0).set("uHz", z.x, z.y, z.z).set("uBa", t, nasce, some));
    }

    private static float[] tudo(List<Float> l) {
        float[] f = new float[l.size()];
        for (int i = 0; i < f.length; i++) {
            f[i] = l.get(i);
        }
        return f;
    }

    @Override
    void livra() {
        super.livra();
        fios.livra();
        ultimas.livra();
        chao.livra();
        brasas.livra();
        sobra.livra();
        cuspe.livra();
    }

    @Override
    void camera(Lente c, float n) {
        float a = lento((t - T0 + .3f) / .9f) * (1 - lento(t - acaba)) * n;
        c.d = 4 + 2.2f * a;
        c.lado = .95f + .9f * a;
        c.alto = .15f + 1.3f * a;
    }
}
