// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InumakiPecas.Megafone;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.InumakiNet;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// The megaphone (B): it comes up to his mouth and stays there until a word goes through it; the snake eye on its side lights when he speaks.
final class AtoMegafone extends AtoInumaki {
    private final Megafone me = new Megafone();
    private float falada = -1, guardado = -1;

    AtoMegafone(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(InumakiNet.MEGA, dono, pos, dir, false, InumakiPecas.ORDEM, null, 74, agora);
    }

    @Override
    boolean recebe(int kind, int id, float valor) {
        if (kind == SubNet.MEGAPHONE && id == dono) {
            falou = valor > 0 ? t : falou;
            return true;
        }
        // the cough belongs to the word
        return false;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1 && falada < 0) {
            falada = t;
            guardado = t + 1.55f;
        } else if (fase == 2 && guardado < 0) {
            guardado = t;
        }
    }

    @Override
    float acaba() {
        return (guardado < 0 ? falou + 1 : guardado + .25f) + .3f;
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        rosto(t > INI + .1f && falada < 0 && guardado < 0, 0, .15f);
        ilumina(pe, 0, 1);
    }

    @Override
    void malhas() {
        super.malhas();
        Entity e = entidade();
        float k = su((t - INI - .06f) / .22f) * (guardado < 0 ? 1 : 1 - su((t - guardado) / .25f)) * corta, q = falada < 0 ? -1 : t - falada;
        if (k < .02f || e == null) {
            return;
        }
        Olhos.querCorpo(dono);
        Matrix4f m = olhos() ? naMao(e, k) : Olhos.rosto(this, dono);
        if (m == null) {
            return;
        }
        m.translate(-.5f + 2.5f * (1 - k), .75f - 9 * (1 - k), 5.3f).rotateX(1.1f * (1 - k)).rotateY(-.6f * (1 - k)).rotateZ(.15f * (1 - k)).scale((.55f + .45f * k) * .92f * (q > 0 ? 1 + .10f * exp(-q * 7) * sin(q * 90) : 1));
        BlockPos b = BlockPos.containing(e.getEyePosition());
        float ceu = Math.max(0, e.level().getBrightness(LightLayer.SKY, b) - e.level().getSkyDarken()), bloco = e.level().getBrightness(LightLayer.BLOCK, b);
        me.desenha(this, m, q > 0 ? exp(-Math.max(0, q - .35f) * 2.6f) : .10f * k, .3f + .7f * Math.max(ceu, bloco) / 15);
    }

    // Through his own eyes: low at the right, like a held item.
    private Matrix4f naMao(Entity e, float k) {
        float p = UltCena.parcial();
        Vec3 o = e.getViewVector(p), d = o.cross(new Vec3(0, 1, 0));
        d = d.lengthSqr() < 1.0e-4 ? new Vec3(1, 0, 0) : d.normalize();
        Vector3f z = new Vector3f((float) o.x, (float) o.y, (float) o.z), x = new Vector3f((float) -d.x, 0, (float) -d.z), y = new Vector3f(z).cross(x), c = rel(e.getEyePosition(p).add(o.scale(.42)).add(d.scale(.34)));
        c.add(new Vector3f(y).mul(-.36f));
        return new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, z.x, z.y, z.z, 0, c.x, c.y, c.z, 1).scale(.8f / 16).translate(0, 0, -5.3f);
    }

    @Override
    void livra() {
        super.livra();
        me.livra();
    }
}
