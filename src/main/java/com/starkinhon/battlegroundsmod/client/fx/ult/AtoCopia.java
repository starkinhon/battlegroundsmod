// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Nucleo;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The copied technique (C): the move comes off its owner as a red ghost, slides to Kakashi and fits into his body, and his eye lights.
// No symbol of the Sharingan (Stark 2026-12-31: "só o som já deixa bem claro"). What comes out then has its owner's own look.
final class AtoCopia extends AtoKakashi {
    private static final float[] FORCA = {1, .55f, .36f, .22f};
    private final Nucleo olho = olho();
    // the owner of the move as they were: null when they are not here any more
    private final Corpo dele;
    private final Vals[] u = new Vals[4];
    private float vira;

    AtoCopia(int dono, Vec3 pos, Vec3 dir, int quem, double agora) {
        super(KakashiNet.COPIA, dono, pos, dir, 5, agora);
        LivingEntity e = quem == dono ? null : vivo(quem);
        dele = e == null || e.isInvisible() || e.position().distanceToSqr(pos) > 64 * 64 ? null : Corpo.de(e);
        for (int i = 0; i < 4; i++) {
            u[i] = new Vals();
        }
        LivingEntity eu = eu();
        if (dele != null && eu != null) {
            vira = net.minecraft.util.Mth.wrapDegrees(eu.yBodyRot - dele.vira());
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return (kind == SubNet.KK_EYE || kind == SubNet.EYES) && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    @Override
    float fim() {
        return INI + 2.05f;
    }

    private float lig() {
        float q = (t - INI) * 20;
        return su((t - INI + .02f) / .08f) * (1 - su((q - 34) / 6)) * (cortado() ? Math.max(0, 1 - th / .15f) : 1);
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float q = (t - INI) * 20, lig = lig();
        poeOlho(olho, .30f + .14f * lig, lig * (.85f + .15f * sin(t * 37)));
        luz(pes().add(vai(0, 1.2, .9)), .4f, 3, .26f * lig * (1 - su((q - 8) / 14)));
        v.set("uCorL", 1.1f, .10f, .08f).set("uVento", 0);
    }

    @Override
    void frente() {
        LivingEntity e = eu();
        float q = (t - INI) * 20, lig = lig();
        if (dele != null && e != null && lig > .01f && !(olhos() && q > 5)) {
            Vector3f de = rel(dele.onde()), ate = pes();
            for (int i = 0; i < 4; i++) {
                float w = (q - .2f - i * .55f) / 5.6f, x = cl(w, 0, 1), k = x * x * (3 - 2 * x), so = 1 - su((q - 7) / (i > 0 ? 2 : 7));
                if (w <= 0 || so <= .01f) {
                    continue;
                }
                float s = 1.02f + (i > 0 ? 0 : .05f + .10f * su((q - 6) / 8));
                Vector3f p = new Vector3f(de).lerp(ate, k);
                // seen from both sides here: half as strong as the page's, that only draws the near one
                u[i].set("uOp", .62f * lig * FORCA[i] * su(w * 6) * so).set("uCorte", .25f - .5f * su((q - 7) / 7));
                dele.outro(this, "kk_fantasma", UltGl.ALFA, new Matrix4f().translation(p).rotateY((float) Math.toRadians(-vira * su((x - .15f) / .7f))).scale(s), u[i]);
            }
        }
        super.frente();
    }

    @Override
    void livra() {
        super.livra();
        if (dele != null) {
            dele.livra();
        }
    }
}
