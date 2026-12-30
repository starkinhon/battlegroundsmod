// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Casca;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Coroas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Farpas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Raios;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Riscos;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Bankoku Bikkuri Sho (C): one gush of green and gold, bristling with sparks, that leaves his hands, widens and closes round the
// other; blue sparks run on both; at the end the cocoon swells and breaks in chips.
final class AtoChoque extends AtoMestre {
    // DbFx's two old bolts, and where the page's gush leaves from
    private static final int VELHOS = -54;
    private static final float SAI = .95f;

    private final int alvo;
    private final Casca pele = new Casca("km_pele", 150, 104, 1);
    private final Raios meus = new Raios(.034f), dele = new Raios(.028f);
    private final Farpas farpas = new Farpas(false, 7);
    private final Riscos riscos = new Riscos(.8f, true);
    private final Coroas coroas = new Coroas();
    private final Espaco e = new Espaco();
    private float prende = -1, est = -1, zb = 6.5f;

    AtoChoque(int dono, Vec3 pos, Vec3 dir, int alvo, double agora) {
        super("anel", GokuNet.CHOQUE, dono, pos, dir, 41 + dono, agora);
        this.alvo = alvo;
        bloom = .16f;
        cor(.80f, 1, .34f);
        lote(farpas.l);
        lote(riscos.l);
        mede();
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == VELHOS && id == dono;
    }

    // 1 it closes round the other; 2 it bursts
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            prende = t;
            mede();
            for (int i = n(34); i > 0; i--) {
                double a = r.d() * 6.283, q = .5 + 1.1 * r.d();
                float x = (float) (Math.cos(a) * q), y = (float) (1.1 + Math.sin(a) * q * .8);
                riscos.um(t, e.fora(x * .45f, 1.15f + (y - 1.15f) * .45f, Math.min(zb, 1.1f + r.f() * 2.4f)), e.fora(x * 1.3f, Math.max(.12f, y), zb + 1.2f + 2 * r.f()), t + .11f * r.f(), .22f + .1f * r.f(), .012f + .016f * r.f(), 1, 1, .86f);
            }
            clarao(0xFFFFD9, .16f, 2, e.fora(0, 1, zb));
        } else if (fase == 2 && est < 0) {
            est = t;
            mede();
            Vector3f o = e.fora(0, 1, zb);
            for (int i = n(120); i > 0; i--) {
                Vector3f d = KamePecas.esfera(r);
                d.y = d.y * 1.2f + .15f;
                d.z += .25f;
                float f = (float) (5 + 13 * r.d() * r.d());
                float[] cor = r.f() < .55f ? new float[] {1.05f, .78f, .12f} : r.f() < .6f ? new float[] {.78f, .92f, .32f} : new float[] {.45f, .78f, 1.1f};
                Vector3f vai = e.gira(d.x, d.y, d.z);
                farpas.uma(t, new Vector3f(vai).mul(.9f).add(o), vai.mul(f), t + .03f * r.f(), .3f + .45f * r.f(), cor);
            }
            LivingEntity l = vivo(alvo);
            Vector3f piso = l == null ? new Vector3f(o).sub(0, 1, 0) : rel(l.getPosition(UltCena.parcial()));
            piso.y = chao(piso.x, piso.z, piso.y, 2);
            if (temChao(piso, .3f)) {
                coroas.uma(piso.add(0, .12f, 0), new Vector3f(rx * .05f, 1, rz * .05f), 3.3f, .16f, .5f, 5.5f, true, t, .75f);
            }
            quadros("bi", 0xFFFFCC, o);
            clarao(0xFFFFD1, .22f, 3, o);
            borra(o, .3f, 4);
        }
    }

    private void mede() {
        LivingEntity eu = vivo(), l = vivo(alvo);
        if (eu == null || l == null || est >= 0 && t > est) {
            return;
        }
        Vector3f de = maos(eu), ate = meio(l), d = new Vector3f(ate).sub(de);
        rumo(d.x, d.z);
        zb = e.estica(new Vector3f(0, 1.18f, SAI), 1, de, ate);
    }

    @Override
    float fim() {
        return est < 0 ? prende < 0 ? INI + 1.2f : prende + 2.8f : est + 1;
    }

    @Override
    boolean quieto() {
        return est >= 0 && t > est + .6f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        mede();
        float q = prende < 0 ? -1 : t - prende, b = est < 0 ? -1 : t - est;
        meus.limpa();
        dele.limpa();
        if (n > 2 && b < .15f && !cortado()) {
            LivingEntity eu = vivo(), l = vivo(alvo);
            if (eu != null) {
                noCorpo(meus, n(12), eu, FRENTE, q > 0 ? 1 : .8f, 10);
            }
            if (q > 0 && l != null) {
                noCorpo(dele, n(16), l, TODO, 1.15f, 12);
            }
        }
        luz(e.fora(0, 1.3f, zb - .6f), .9f, 5.5f, q < 0 ? 0 : b >= 0 ? 1.4f * exp(-b * 8) : (.42f + .1f * sin(t * 37) + .06f * sin(t * 61)) * su(q / .1f + .5f) + .6f * exp(-q * 12));
        v.set("uVento", q < 0 || cortado() ? 0 : b >= 0 ? 1.4f * exp(-b * 4) : .35f);
        if (b >= 0) {
            empurra(e.fora(0, 1, zb), 4, .7f, b, .3f);
        }
    }

    @Override
    void malhas() {
        solidas = !farpas.l.vazio();
        soltos(farpas.l);
    }

    @Override
    void frente() {
        float q = prende < 0 ? -1 : t - prende, b = est < 0 ? -1 : t - est;
        coroas.desenha(this, t);
        // cut short it comes apart where it is
        float some = cortado() ? su(th / .3f) : 0;
        if (q >= 0 && b < .5f && some < 1) {
            float c = eo((q + .03f) / .16f, 2);
            pele.u.set("ZB", zb).set("uJ", SAI - .1f + (zb + 1.4f - SAI) * eo((q + .05f) / .1f, 1.6f), 1.02f * c * (1 + .05f * sin(t * 23)) * (1 + .5f * eo(b / .14f, 2)),
                    (.72f + .10f * sin(t * 31)) * (1 + 1.3f * eo(b / .12f, 2)), Math.max(some, b > .06f ? cl((b - .06f) / .4f, 0, 1) : 0)).set("uB", b >= 0 ? su((b + .05f) / .07f) : Math.max(0, 1 - q / .12f) * .9f);
            pele.desenha(this, e);
        }
        meus.desenha(this, t);
        dele.desenha(this, t);
        soltos(riscos.l);
    }

    @Override
    void livra() {
        super.livra();
        pele.livra();
        meus.livra();
        dele.livra();
        coroas.livra();
    }
}
