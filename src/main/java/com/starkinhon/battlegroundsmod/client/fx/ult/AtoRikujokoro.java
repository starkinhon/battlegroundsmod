// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Peca;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Rukia's B on a tap, Rikujokoro: six bars of light that open round whoever it is and slam on the body all together. They hit at
// tick 10, hold 2.5 s and are gone at 2.95 s. The page's space goes with the body, as big as it is.
final class AtoRikujokoro extends AtoRukia {
    private static final float TB = tk(10), TF = TB + 2.05f, TX = INI + 2.95f;
    private static final Vector3f CE = new Vector3f(0, 1.02f, 0);
    private final Peca barras = new Peca("barras", 40, 16, 6, false), halo = new Peca("halo", 24, 18, 6, false);
    // round the body, and at her fingers
    private final Lote brilho, dedos;
    private final int quem;
    private Vector3f onde;
    private float tam = 1, giro;
    private boolean nasceu, bateu, abriu;

    AtoRikujokoro(int dono, int quem, Vec3 pos, double agora) {
        super(dono, pos, null, "rukia.rikujokoro", 61, agora, RukiaPecas.cacos(15, 1, 0), RukiaPecas.neve(.7f), RukiaPecas.bruma(.4f, .4f));
        brilho = lote(RukiaPecas.fagulhas(true));
        dedos = lote(RukiaPecas.fagulhas(true));
        this.quem = quem;
        onde = pe;
        cor(OURO);
        if (entidade() != null) {
            // the bars look at her, as in the page
            giro = (float) Math.atan2(pos.x - entidade().getX(), pos.z - entidade().getZ());
        }
        barras.u.set("uP", CE.x, CE.y, CE.z);
        halo.u.set("uP", CE.x, CE.y, CE.z);
        segue();
    }

    private void segue() {
        Entity x = quem(quem);
        if (x != null) {
            onde = rel(x.getPosition(UltCena.parcial()));
            tam = Mth.clamp(Math.max(x.getBbHeight() / 1.8f, x.getBbWidth() / .6f * .8f), .6f, 5);
        }
        e.poe(new Matrix4f().translation(onde).rotateY(giro).scale(tam));
    }

    private void brilha(Lote l, Vector3f p, Vector3f v, float t, double dura, double g, double s) {
        l.mais(this.t, t, (float) dura, p.x, p.y, p.z, KamePecas.ha(l.quantos() * 2.1), v.x, v.y, v.z, t, (float) dura, (float) g, (float) s);
    }

    private Vector3f mao() {
        if (!olhos && entidade() instanceof LivingEntity l) {
            return parte(l, 1).transformPosition(new Vector3f(0, -11 * RukiaPecas.PX, 0));
        }
        Entity x = entidade();
        return x == null ? null : rel(x.getEyePosition(UltCena.parcial()).add(x.getViewVector(UltCena.parcial()).scale(1.1))).add(0, -.35f, 0);
    }

    private void bate() {
        for (int i = n(90); i > 0; i--) {
            double a = r.d() * 6.283, y = r.d() * 1.4 - .4;
            brilha(brilho, v(Math.cos(a) * .28, y * .4, Math.sin(a) * .28).add(CE), v(Math.cos(a) * (2 + 7 * r.d()), 3 * y + 1, Math.sin(a) * (2 + 7 * r.d())), (float) (TB + .02 * r.d()), .4 + .5 * r.d(),
                    .025 + .04 * r.d() * r.d(), 1);
        }
        for (int i = n(90); i > 0; i--) {
            double a = Math.floor(r.d() * 6) * 1.0472 + .52, q = .4 + 2 * r.d();
            brilha(brilho, v(Math.cos(a) * q + (r.d() - .5) * .3, (r.d() - .5) * .5, Math.sin(a) * q + (r.d() - .5) * .3).add(CE), v(0, .3, 0), (float) (TB + .2 + 1.9 * r.d()), .7 + .6 * r.d(), .012 + .018 * r.d(), 2);
        }
        treme(CE, .08f, 9);
    }

    private void abre6() {
        for (int i = 0; i < 100; i++) {
            double a = i % 6 * 1.0472 + .5236, q = .3 + 2.2 * r.d();
            brilha(brilho, v(Math.cos(a) * q, (i % 2 == 1 ? -.25 : .25) * q * .9, Math.sin(a) * q).add(CE), v((r.d() - .5) * 1.2, .8 * r.d(), (r.d() - .5) * 1.2), (float) (TF + .3 * r.d()), .5 + .6 * r.d(),
                    .02 + .03 * r.d(), 2);
        }
    }

    private float acesa(float n) {
        return su((n - 3.5f) / 2) * (1 - su((t - TF) / (TX - TF)));
    }

    @Override
    void quadro(double agora) {
        float n = (t - INI) / .05f, k = c1((n - 3.5f) / 6.5f);
        segue();
        Vector3f m = mao();
        if (!cortado()) {
            if (!nasceu && t > INI + .05f && m != null) {
                nasceu = true;
                for (int i = 0; i < 26; i++) {
                    Vector3f d = esfera(r);
                    brilha(dedos, mais(m, d, .10), new Vector3f(d).mul(.7f), (float) (INI + .1 + .3 * r.d()), .35 + .2 * r.d(), .02 + .02 * r.d(), 1);
                }
            }
            if (!bateu && t >= TB) {
                bateu = true;
                bate();
            }
            if (!abriu && t >= TF) {
                abriu = true;
                abre6();
            }
        }
        geada.limpa();
        Vector3f p = k > .2f || m == null ? e.fora(CE.x, CE.y + .3f, CE.z) : m;
        luz(p, .3f, 6 * Math.max(1, tam * .8f), (.24f + cauda(t, TB, .6f, 6)) * acesa(n));
    }

    @Override
    void pecas() {
        float n = (t - INI) / .05f, k = c1((n - 3.5f) / 6.5f), ac = acesa(n);
        dedos.desenha(this, t);
        desenha(brilho);
        if (k > 0 && ac > .01f && !cortado()) {
            halo.u.set("uF", k, ac * (1 + cauda(t, TB, 1.6f, 6)), 0, 0);
            halo.desenha(this, e);
            barras.u.set("uF", k, ac, 0, 0);
            barras.desenha(this, e);
        }
    }

    @Override
    Vec3 centro() {
        return mundo(onde).add(0, 1, 0);
    }

    @Override
    Vector3f claro() {
        return onde;
    }

    @Override
    float solta() {
        return TB;
    }

    @Override
    float fim() {
        return TX + .9f;
    }
}
