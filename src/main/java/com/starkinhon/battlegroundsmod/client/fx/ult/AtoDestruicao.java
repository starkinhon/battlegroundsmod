// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

// What Bills' attacks share (forja/bills-remake): the scene they are drawn in (cena_hakai, Madara's with a sky that turns with the
// attack and the colour of who is inside the Hakai) and the light that tints what it touches.
abstract class AtoDestruicao extends AtoMadara {
    AtoDestruicao(String nome, int dono, Vec3 onde, double agora) {
        super(nome, dono, onde, agora);
        cena = "hakai";
        v.set("uCorL", .62f, .14f, 1).set("uAmb", .15f, .225f, .46f).set("uFogE", .135f, .17f, .36f).set("uDes", .2f).set("uQ1", .40f, .03f, .62f).set("uQ2", 1, .55f, 1.1f).set("uOndaC", .75f, .28f, 1)
                .set("uImp", 0, 0, 0);
    }

    // The colours of the attack's sky: over the head, on the horizon and on the clouds.
    void ceu(float[] zen, float[] hor, float[] nuv) {
        v.set("uZen", zen).set("uHor", hor).set("uNuv", nuv);
    }

    // The sun's.
    void ouro() {
        v.set("uCorL", 1, .55f, .13f).set("uQ1", .85f, .16f, .02f).set("uQ2", 1.12f, .72f, .16f).set("uOndaC", 1.1f, .62f, .16f);
    }

    // The hole in the clouds: where, how wide and how lit its rim is.
    void aro(float x, float z, float raio, float forca) {
        v.set("uAro", x, z, raio, forca);
    }

    static float perto(Vec3 p, float longe) {
        return (float) Math.max(0, 1 - Math.sqrt(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p)) / longe);
    }

    static void clarao(Vec3 p, int cor, float forca, int ticks) {
        float k = perto(p, 64);
        if (k > .05f) {
            ScreenFx.flash(cor, forca * Math.min(1, k * 1.5f), ticks);
        }
    }

    // The ground under a point of this act, or the point's own height when there is none within folga.
    float chao(Vector3f p, float folga) {
        float y = UltCena.chao(ancora, p.x, p.z, p.y);
        return Math.abs(y - p.y) > folga ? p.y : y;
    }

    // How many of the small pieces: half of them on medium quality.
    static int n(int cheio) {
        return com.starkinhon.battlegroundsmod.client.fx.FxConfig.effectQuality() < 2 ? cheio / 2 : cheio;
    }

    // How far up (degrees) someone here has to look to see p; less and less for who turned away from it to fight.
    float acima(Vector3f p) {
        net.minecraft.world.entity.Entity e = entidade();
        if (e == null) {
            return 0;
        }
        Vector3f d = new Vector3f(p).sub(pes().add(0, 1.62f, 0));
        double l = Math.max(1, Math.hypot(d.x, d.z));
        Vec3 olha = Vec3.directionFromRotation(0, e.getViewYRot(UltCena.parcial()));
        return (float) Math.toDegrees(Math.atan2(d.y, l)) * su(((float) ((olha.x * d.x + olha.z * d.z) / l) + .1f) / .8f);
    }

    // A block of the world went away (bloco): does it have to do with this attack?
    void bloco(net.minecraft.core.BlockPos p, net.minecraft.world.level.block.state.BlockState era) {
    }
}
