// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Agulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Funis;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Saias;
import com.starkinhon.battlegroundsmod.client.fx.ult.PiccoloPecas.Torroes;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Piccolo (forja/piccolo-remake/site/golpes/piccolo.js, approved whole 2026-12-30). The sky is never touched.
abstract class AtoPiccolo extends AtoGoku {
    // a pixel of a player's model
    static final float PX = .9375f / 16;

    final UltGl.Sorte r;
    final Torroes terra = new Torroes(.35f), terraLeve = new Torroes(.6f);
    final Saias saias = new Saias();
    final Funis funis = new Funis();
    // through his own eyes
    boolean olhos;

    AtoPiccolo(int golpe, int dono, Vec3 pos, Vec3 dir, int semente, double agora, float... cor) {
        super(golpe, dono, pos, dir, agora);
        r = new UltGl.Sorte(semente);
        cor(cor);
        v.set("uTinge", 0);
        bloom = .26f;
        lote(terra.l);
        lote(terraLeve.l);
    }

    Agulhas agulhas(int pal) {
        Agulhas a = new Agulhas(pal);
        lote(a.l);
        return a;
    }

    // A point of his arm in the model's pixels from the shoulder (x to his left, y up the arm); null when he was not drawn lately.
    Vector3f naMao(boolean direito, float x, float y) {
        Matrix4f m = entidade() instanceof LivingEntity e ? HandTrack.held(e, direito, UltCena.parcial()) : null;
        return m == null || FxAnchor.firstPersonSelf(dono) ? null : m.transformPosition(new Vector3f(x * PX, y * PX, 0)).add(pes());
    }

    // The page's way there: x to the left, y up, z ahead.
    Vector3f gira(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    // Where he looks on the ground, as an angle for Torroes.leva.
    float angulo() {
        return (float) Math.atan2(rx, rz);
    }

    Vector3f pesNoChao() {
        Vector3f p = pes();
        p.y = chao(p.x, p.z, p.y, 2);
        return p;
    }

    void impacto(Vector3f p, int cor, int... quadros) {
        Vec3 onde = mundo(p);
        if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(onde) < 40 * 40) {
            ScreenFx.impactFrame(quadros, 1, cor, onde, 0);
        }
    }

    // q since the blow: the air ripples out of it.
    void dobra(Vector3f c, float raio, float forca, float q, float dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(mundo(c), raio, forca * (1 - q / dura), 2, eo(q / dura, 2) * .95f);
        }
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        olhos = FxAnchor.firstPersonSelf(dono);
        solidas = true;
        volLiga = false;
    }

    // The dust, over everything solid.
    void poeiras() {
        saias.desenha(this, t);
        soltos(terra.l, terraLeve.l);
    }

    @Override
    void livra() {
        super.livra();
        saias.livra();
        funis.livra();
    }
}
