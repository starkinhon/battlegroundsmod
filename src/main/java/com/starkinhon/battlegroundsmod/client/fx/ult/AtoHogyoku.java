// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.AizenKit;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasa;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Fio;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Fios;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Nucleo;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The Hogyoku's evolution (V, golpes/hogyoku.js): a cocoon wound in strips of silk, a flower of light when it hatches and white
// wings of feathers that stay as long as the form does, and end in drops of light. Once the burst is over it only draws the
// wings: the sky and the light of the place are left alone, however long the form is.
final class AtoHogyoku extends AtoAizen {
    static final String SKILL = "aizen.hogyoku";
    private static final float INI = .4f, CAS = INI + .7f, FECHA = CAS + .55f, ECL = INI + 2.75f, ACABA = ECL + 3.9f, RC = .86f, AC = 3.0f;
    private static final Vector3f PEITO = new Vector3f(0, 1.32f, .16f);
    // each lobe of a wing: how many feathers
    private static final int[] PENAS = {11, 7, 7};
    static final Reiatsu.Pronta CASULO = new Reiatsu.Pronta(43, AtoHogyoku::casulo);

    // where it hatched; the drops of the end, two blocks up in the page
    private final Espaco ninho = espaco(), acima = espaco();
    private final Peca casulo, asa, cauda;
    private final Nucleo pedra;
    private final Fios seda;
    private final Brasas po;
    private Brasas gota;
    // when the form ended, on this one's own clock
    private float acabouEm = -1;
    private boolean some;

    AtoHogyoku(int dono, Vec3 pes, float idade, double agora) {
        super("hogyoku", dono, pes, agora, INI + idade);
        v.set("uCorL", .66f, .46f, 1).set("uQ1", .22f, .10f, .55f).set("uQ2", .95f, .88f, 1.1f).set("uR", 9).set("uOndaC", .85f, .78f, 1);
        poe("uImp", pe);
        bloom = .20f;
        ninho.em(pe, rx, rz, 1);
        vol.set("uEsq", 2).set("uPal", 5);
        Sorte r = CASULO.dado();
        casulo = bota("aizen_casulo", CASULO.malha(), 0, UltGl.SOLIDA, 5, ninho);
        casulo.fica = true;
        casulo.u.set("uPal", 5);
        // see-through only for their own eyes; they cover what is behind them all the same
        asa = bota("aizen_asa", leque(), 0, UltGl.VEU, 15, casa);
        cauda = bota("aizen_cauda", caudas(), 0, UltGl.VEU, 15, casa);
        asa.u.set("uPal", 5).set("uPe", 0, 0, 0);
        cauda.u.set("uPal", 5).set("uPe", 0, 0, 0);
        pedra = new Nucleo(this, casa, 2.4f, 4, 0);
        List<Fio> s = new ArrayList<>();
        for (int i = 0; i < 64; i++) {
            float a = r.f() * 6.283f, y = .1f + 2.4f * r.f(), q = 2.2f + 2.8f * r.f();
            s.add(new Fio(new Vector3f(Mth.cos(a) * q, .05f + .6f * r.f(), Mth.sin(a) * q), new Vector3f(Mth.cos(a + 1.6f) * .72f, y, Mth.sin(a + 1.6f) * .72f), 2.4f + 2 * r.f(), CAS - .22f + .55f * y / 2.4f + .1f * r.f(),
                    .32f + .2f * r.f(), .8f + .5f * r.f(), .02f + .045f * r.f()));
        }
        seda = new Fios(this, ninho, s, 26, 7, false, 0, 5);
        List<Brasa> l = new ArrayList<>();
        for (int i = 0; i < 240; i++) {
            Vector3f d = Reiatsu.un(r);
            d.y = Math.abs(d.y);
            Vector3f p = new Vector3f(d.x * .8f, .5f + 1.8f * r.f(), d.z * .8f);
            l.add(new Brasa(p, d.mul(3 + 13 * r.f()).add(0, 2, 0), ECL + .06f * r.f(), 1 + 2.4f * r.f(), .012f + .045f * r.f() * r.f(), 1.6f));
        }
        po = new Brasas(this, ninho, l, -.35f, 2, 1, 5);
        voam(9, 21, 60, .3f, ninho, ECL - .1f, ECL + .6f);
    }

    // The plate of silk in shards, each cut finer so it bends with the cocoon.
    private static Mesh casulo(Sorte r, boolean leve) {
        int vezes = leve ? 1 : 2;
        Reiatsu.Cacos g = Reiatsu.cacos(r, RC * 2 * Math.PI, AC * .995, 84, .02, -.03, .02);
        int n = g.ix.size() << 2 * vezes;
        float[][] d = new float[4][n * 3];
        int[] ix = new int[n];
        for (int i = 0; i < n; i++) {
            ix[i] = i;
        }
        int o = 0;
        for (int i = 0; i < g.ix.size(); i += 3) {
            o = parte(d, o, canto(g, g.ix.get(i)), canto(g, g.ix.get(i + 1)), canto(g, g.ix.get(i + 2)), vezes);
        }
        return new Mesh(ix).data(0, 3, d[0]).data(4, 3, d[1]).data(3, 3, d[2]).data(6, 3, d[3]);
    }

    private static float[] canto(Reiatsu.Cacos g, int i) {
        float[] f = new float[12];
        for (int k = 0; k < 3; k++) {
            f[k] = g.p.get(i * 3 + k);
            f[3 + k] = g.c.get(i * 3 + k);
            f[6 + k] = g.s.get(i * 3 + k);
            f[9 + k] = g.n.get(i * 3 + k);
        }
        return f;
    }

    private static int parte(float[][] out, int o, float[] a, float[] b, float[] c, int vezes) {
        if (vezes == 0) {
            for (float[] q : new float[][] {a, b, c}) {
                for (int k = 0; k < 12; k++) {
                    out[k / 3][o * 3 + k % 3] = q[k];
                }
                o++;
            }
            return o;
        }
        float[] ab = meio(a, b), bc = meio(b, c), ca = meio(c, a);
        o = parte(out, o, a, ab, ca, vezes - 1);
        o = parte(out, o, ab, b, bc, vezes - 1);
        o = parte(out, o, ca, bc, c, vezes - 1);
        return parte(out, o, ab, bc, ca, vezes - 1);
    }

    private static float[] meio(float[] a, float[] b) {
        float[] m = new float[a.length];
        for (int i = 0; i < m.length; i++) {
            m[i] = (a[i] + b[i]) / 2;
        }
        return m;
    }

    // Three lobes a side, a fan of feathers each.
    private static Mesh leque() {
        List<int[]> f = new ArrayList<>();
        for (int k = 0; k < 3; k++) {
            f.add(new int[] {PENAS[k] * (Reiatsu.leve() ? 7 : 12), Reiatsu.leve() ? 14 : 22});
        }
        return folhas(f, .99999f, 1);
    }

    private static Mesh caudas() {
        int[] g = Reiatsu.leve() ? new int[] {32, 5} : new int[] {54, 7};
        return folhas(List.of(g, g, g), 1, (float) (Math.PI * 2));
    }

    // Sheets for both sides: aP = along and across, aD = which one and which side.
    private static Mesh folhas(List<int[]> quais, float ate, float largo) {
        int v = 0, q = 0;
        for (int[] f : quais) {
            v += 2 * (f[0] + 1) * (f[1] + 1);
            q += 2 * f[0] * f[1] * 6;
        }
        float[] p = new float[v * 3], l = new float[v * 2];
        int[] ix = new int[q];
        v = q = 0;
        for (int k = 0; k < quais.size(); k++) {
            int ns = quais.get(k)[0], nc = quais.get(k)[1];
            for (int sg = 1; sg >= -1; sg -= 2) {
                int v0 = v;
                for (int i = 0; i <= ns; i++) {
                    for (int j = 0; j <= nc; j++, v++) {
                        p[v * 3] = Math.min(ate, i / (float) ns);
                        p[v * 3 + 1] = j / (float) nc * largo;
                        l[v * 2] = k;
                        l[v * 2 + 1] = sg;
                        if (i < ns && j < nc) {
                            int a = v0 + i * (nc + 1) + j;
                            for (int d : new int[] {a, a + nc + 1, a + 1, a + 1, a + nc + 1, a + nc + 2}) {
                                ix[q++] = d;
                            }
                        }
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(3, 3, p).data(4, 2, l);
    }

    // The server sends it again now and then: how old it is.
    void idade(float segundos, double agora) {
        if (acabouEm < 0 && Math.abs(t - INI - segundos) > .5f) {
            acerta(agora, INI + segundos);
        }
    }

    void acaba() {
        if (acabouEm >= 0 || cortado()) {
            return;
        }
        acabouEm = t;
        Sorte r = new Sorte(431);
        List<Brasa> m = new ArrayList<>();
        for (int i = 0; i < 260; i++) {
            int k = i % 3;
            float sg = i % 2 == 1 ? 1 : -1, a = k == 0 ? mx(1.6f, .5f, r.f()) : k < 2 ? mx(.4f, -.3f, r.f()) : mx(-.4f, -1.2f, r.f()), q = (k == 0 ? 3 : 2.2f) * (.25f + .75f * r.f()) * .8f;
            m.add(new Brasa(new Vector3f(sg * Mth.cos(a) * q * .9f, 1.38f - 2 + Mth.sin(a) * q, -.4f - q * .3f), new Vector3f(sg * .5f * r.f(), .5f + .8f * r.f(), -.4f * r.f()), ACABA + .1f + .8f * (1 - q / 3) + .2f * r.f(),
                    .8f + .7f * r.f(), .015f + .04f * r.f() * r.f(), .7f));
        }
        gota = new Brasas(this, acima, m, .5f, 6, 1, 5);
    }

    boolean acabada() {
        return acabouEm >= 0 || cortado();
    }

    @Override
    boolean livre() {
        return t > ECL + .6f;
    }

    @Override
    float fim() {
        return acabouEm < 0 ? 1e6f : acabouEm + 2.6f;
    }

    // the wings alone, after the burst
    @Override
    boolean quieto() {
        return t > ECL + 3.4f;
    }

    @Override
    float peso() {
        return super.peso() * (1 - su((t - ECL - 2.6f) / .8f));
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    Vec3 centro() {
        return mundo(new Vector3f(casa.o));
    }

    @Override
    Vector3f voa(Vector3f p, Sorte r) {
        float q = (float) Math.hypot(p.x, p.z) + .1f;
        return q < 2.4f ? null : new Vector3f(p.x / q * (5 + 8 * r.f()), 7 + 8 * r.f(), p.z / q * (5 + 8 * r.f()));
    }

    // Who wears it on this screen: him, or the clone of him while he is under Kyoka; null = nobody to be seen.
    private Entity quem(Entity e) {
        if (e == null || !AizenKit.unseen(e, dono)) {
            return e;
        }
        Entity c = AizenKit.cloneOf(e);
        return c;
    }

    @Override
    void quadro(double agora) {
        Entity e = entidade();
        if (e == null || !e.isAlive()) {
            if (e != null || t < ECL + 2.8f) {
                corta(agora);
            }
            some = true;
        }
        Entity quem = quem(e);
        some = quem == null || olhos(quem);
        if (quem != null) {
            float a = quem instanceof LivingEntity l ? Mth.rotLerp(UltCena.parcial(), l.yBodyRotO, l.yBodyRot) : quem.getViewYRot(UltCena.parcial());
            a *= Mth.DEG_TO_RAD;
            casa.em(rel(quem.getPosition(UltCena.parcial())), -Mth.sin(a), Mth.cos(a), 1);
        }
        float q = t - ECL, c = t - CAS, f = acabouEm < 0 ? -1 : t - acabouEm;
        float tr = q > 0 ? 1 : (float) Math.pow(cl((t - FECHA - .15f) / (ECL - FECHA - .15f), 0, 1), 1.6), tre = q < 0 ? .02f * (float) Math.pow(cl((t - FECHA) / (ECL - FECHA), 0, 1), 3) : 0;
        if (q < 0) {
            pe = new Vector3f(casa.o);
        }
        ninho.o.set(pe).add(tre * Mth.sin(t * 83), 0, tre * Mth.cos(t * 97));
        casulo.ve = c > 0 && q < 2.8f && !(some && q < 0) && !cortado();
        casulo.u.set("uFe", cl(c / .55f, 0, 1)).set("uQb", Math.max(0, q)).set("uTr", tr);
        pedra.em(PEITO, t > INI && c < .35f && !some ? .13f * eo((t - INI) / .25f, 3) * (1 + .12f * Mth.sin(t * 25)) * (1 - su(c / .35f)) : 0, .25f);
        seda.em(t);
        po.em(t);
        if (gota != null) {
            acima.em(new Vector3f(casa.o).add(0, 2, 0), casa.rx, casa.rz, 1);
            gota.em(ACABA + f);
            gota.m.ve &= !some;
        }
        asa.ve = cauda.ve = q > .02f && f < 1.3f && !some && corta > .01f;
        if (asa.ve) {
            float y = chao(casa.o), alfa = 1;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && mc.player.getId() == dono && quem == e) {
                alfa = mx(.4f, 1, su((casa.dentro(rel(mc.gameRenderer.getMainCamera().getPosition())).z + .8f) / 2.2f));
            }
            // seen through, they must not hide the smoke, the flame in his hand or anyone else's attack
            boolean vidro = alfa < .98f;
            for (Peca p : new Peca[] {asa, cauda}) {
                p.fim = vidro;
                p.modo = vidro ? UltGl.ALFA : UltGl.VEU;
                p.u.set("uA", eo((q - .03f) / 1.25f, 2.2f), 5.8f * Math.max(0, q - .5f), cortado() ? 1 - corta : su(f / 1.15f), exp(-Math.max(0, q) * 1.1f)).set("uPis", Float.isNaN(y) ? -1000 : y - casa.o.y).set("uAlf", alfa);
            }
        }
        if (q > 0 && q < 1.35f) {
            fumo(ninho, new Vector3f(0, 2.5f, 0), 11, 72);
            vol.set("uF", q, su((q - .12f) / 1.2f), 0, 0).set("uPiso", -2.4f);
        }
        luz(ninho, new Vector3f(0, 1.5f + Math.max(0, q) * .6f, 0), .6f, q > 0 ? 13 : 5, (q > 0 ? 2.1f * exp(-q * 1.7f) + .28f : t > INI ? .5f * su((t - INI) / .2f) + .7f * tr * (.8f + .2f * Mth.sin(t * 17)) : 0) * corta);
        v.set("uDark", .30f * su(t - INI) * (1 - su(q / .5f)) * corta).set("uBrasa", q > 0 ? exp(-q * 2) : 0);
        if (q > 0 && q < .4f) {
            Tinta.dobra(mundo(ninho.fora(0, 1.4f, 0)), 13, .7f * (1 - q / .4f), 2, eo(q / .4f, 2) * .95f);
        }
    }

    @Override
    void camera(Lente l, float k) {
        float q = t - ECL, g = (lento((q - .35f) / 1.3f) - lento((q - 2.7f) / 1.1f)) * k, volta = 1 - lento((q - 3) / 1);
        l.gira = g * 2.62f;
        l.d = 4 - .5f * k * su((t - CAS) / 1.6f) * (q < 0 ? 1 : 1 - su(q / .3f)) + k * 1.9f * su(q / .5f) * volta;
        l.lado = .95f * (1 - g);
        l.alto = .15f + .35f * g;
        l.fov = 70 - 4 * k * su((t - CAS) / 1.5f) * (1 - su(q / .1f));
    }
}
