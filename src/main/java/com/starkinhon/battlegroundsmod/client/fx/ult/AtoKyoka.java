// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasa;
import com.starkinhon.battlegroundsmod.client.fx.ult.Reiatsu.Brasas;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Kyoka Suigetsu (X) when the lie ends (golpes/kyoka.js): the picture of him cracks like a mirror and each shard carries off
// a bent piece of it. While it cracks the picture is the world of this very frame; when it breaks it stays as it was.
final class AtoKyoka extends AtoAizen {
    static final String SKILL = "aizen.kyoka";
    private static final float X2 = 3.7f, QB = X2 + .2f, FIM = QB + 2.6f, RAIO = .74f, ALT = 2.4f;

    // the clone that cracks
    final int clone;
    private final Peca vidro;
    private final Brasas po;
    private boolean quebrou, foto;

    static final Reiatsu.Pronta VIDRO = new Reiatsu.Pronta(77, (r, leve) -> Reiatsu.cacos(r, RAIO * 2 * Math.PI, ALT, 74, 0, .12, .012).malha());

    AtoKyoka(int dono, int clone, Vec3 pes, Vec3 frente, double agora) {
        super("kyoka", dono, pes, agora, X2);
        this.clone = clone;
        if (frente.horizontalDistanceSqr() > 1e-6) {
            rumo(frente.x, frente.z);
        }
        casa.em(pe, rx, rz, 1);
        Sorte r = VIDRO.dado();
        vidro = bota("aizen_espelho", VIDRO.malha(), 0, UltGl.SOLIDA, 4, casa);
        vidro.fica = true;
        List<Brasa> l = new ArrayList<>();
        for (int i = 0; i < 150; i++) {
            float a = r.f() * 6.283f, y = .1f + 2.3f * r.f();
            l.add(new Brasa(new Vector3f(Mth.sin(a) * RAIO, y, Mth.cos(a) * RAIO), new Vector3f(Mth.sin(a) * (1 + 5 * r.f()), 1 + 2.5f * r.f(), Mth.cos(a) * (1 + 5 * r.f())), QB + .02f * r.f(), .35f + .8f * r.f(),
                    .008f + .022f * r.f(), .1f));
        }
        po = new Brasas(this, casa, l, -2.6f, 4, 1, 5);
    }

    void quebra(double agora) {
        if (!quebrou) {
            quebrou = true;
            acerta(agora, QB);
            Tinta.anel(mundo(pe), .5, 1.3, .35);
        }
    }

    // the sky and the light of the place are left as they are: only the glass is drawn
    @Override
    boolean quieto() {
        return true;
    }

    @Override
    float fim() {
        return FIM;
    }

    @Override
    boolean minha(String skill) {
        return false;
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    @Override
    void quadro(double agora) {
        if (!quebrou) {
            if (t > QB + 1.5f) {
                corta(agora);
            }
            t = Math.min(t, QB - .001f);
        }
        float q = t - QB;
        vidro.ve = q < 2.5f && !cortado();
        vidro.u.set("uRa", eo((t - X2) / .2f, 1.6f)).set("uQb", Math.max(0, q));
        po.em(t);
        if (q > 0 && q < .3f) {
            Tinta.dobra(mundo(casa.fora(0, 1.3f, 0)), 3, .35f * (1 - q / .3f), 2, eo(q / .3f, 2) * .9f);
        }
    }

    @Override
    void malhas() {
        if (!quebrou || !foto) {
            foto = true;
            vidro.u.set("uIm", FxPost.fotografa()).mat("uFoto", new Matrix4f().set(v.all("projectionMatrix")).mul(new Matrix4f().set(v.all("viewMatrix"))).mul(casa.matriz()));
        }
        super.malhas();
    }

    @Override
    void camera(Lente l, float k) {
        l.d = 4 - .7f * k * lento((t - X2 + .4f) / .5f) * (1 - lento((t - QB - 1.4f) / .8f));
    }
}
