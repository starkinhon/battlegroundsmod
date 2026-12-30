// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Agulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Cascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Centelhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Fumo;

import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Freeza (forja/freeza-sub-remake/site/golpes/freeza.js, approved 2026-12-30). As Goku's, it only lights the
// place it happens in: the sky stays as it is. The boss and the Divine Freeza have looks of their own and never come here.
abstract class AtoFreezaSub extends AtoGoku {
    static final Vector3f SOBE = new Vector3f(0, 1, 0);
    private static final float[] ROSA = {.95f, .16f, .70f}, ROXO = {.62f, .36f, 1}, SOL = {1, .50f, .10f};

    final UltGl.Sorte r;
    final Agulhas ag;
    final Centelhas ce;
    final Fumo roxa, terra;
    private final float forca;

    AtoFreezaSub(int golpe, int pal, int semente, int dono, Vec3 onde, Vec3 dir, double agora) {
        super(golpe, dono, onde, dir, agora);
        r = new UltGl.Sorte(semente);
        bloom = .24f;
        forca = pal == FreezaSubPecas.SOL ? .5f : .3f;
        cor(pal == FreezaSubPecas.SOL ? SOL : pal == FreezaSubPecas.ROXO ? ROXO : ROSA);
        v.set("uDes", .2f).set("uTinge", 0).set("uOndaC", .92f, .84f, .72f);
        if (pal == FreezaSubPecas.SOL) {
            v.set("uQ1", .80f, .07f, .02f).set("uQ2", 1.1f, .62f, .14f);
        } else {
            v.set("uQ1", .62f, .05f, .50f).set("uQ2", 1.05f, .62f, .95f);
        }
        ag = new Agulhas(pal);
        ce = new Centelhas(pal);
        roxa = pal == FreezaSubPecas.SOL ? new Fumo(pal, Fumo.CINZA, 1.4f, .85f, 1.6f, .8f) : new Fumo(pal, Fumo.ROXA, golpe == GokuNet.FZ_PSYCHO ? 2.6f : 1.1f, .8f, .4f, 2);
        terra = new Fumo(pal, Fumo.TERRA, pal == FreezaSubPecas.SOL ? 1 : .5f, 1, .5f, pal == FreezaSubPecas.SOL ? 1.5f : 2);
        lote(ag.l);
        lote(ce.l);
        lote(roxa.l);
        lote(terra.l);
    }

    <T> T de(T peca, Lote l) {
        lote(l);
        return peca;
    }

    void rosa() {
        v.set("uCorL", ROSA);
    }

    // f, how far and how big the light is, as the page counts them
    void brilha(Vector3f p, float f, float alcance, float raio) {
        luz(p, raio, alcance, f * forca);
    }

    void dobra(Vector3f c, float raio, float quanto, float q, float dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(mundo(c), raio, quanto * (1 - q / dura), 2, eo(q / dura, 2) * .95f);
        }
    }

    void quadros(Vector3f c, int cor, int... quais) {
        ScreenFx.impactFrame(quais, 1, cor, mundo(c), 0);
    }

    LivingEntity vivo(int id) {
        Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
        return e instanceof LivingEntity l && l.isAlive() ? l : null;
    }

    Vector3f dele(Entity e) {
        return rel(e.getPosition(UltCena.parcial()));
    }

    // the angle whose way is this one, as roda counts it (0 = +z)
    static float angulo(double x, double z) {
        return (float) Math.atan2(x, z);
    }

    // How much bigger than itself this one is drawn now.
    float incha(int id) {
        return 1;
    }

    static AtoGoku novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case GokuNet.FZ_BEAM -> new AtoFsRaio(dono, pos, dir, agora);
            case GokuNet.FZ_TELE -> new AtoFsTele(dono, pos, dir, (int) b, agora);
            case GokuNet.FZ_DISCO -> new AtoFsDisco(dono, pos, dir, (int) b, agora);
            case GokuNet.FZ_NOVA -> new AtoFsNova(dono, pos, dir, (int) b, agora);
            case GokuNet.FZ_PSYCHO -> new AtoFsPsycho(dono, pos, dir, (int) b, (int) c, agora);
            default -> null;
        };
    }
}
