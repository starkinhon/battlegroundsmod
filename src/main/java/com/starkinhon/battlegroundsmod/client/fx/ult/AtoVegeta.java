// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Gotas;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet;

import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Vegeta (forja/vegeta-remake/site/golpes, approved 2026-12-30). As Goku's: the sky is never touched, they
// only light the place they happen in, and the server says each moment (VegetaNet).
abstract class AtoVegeta extends AtoGoku {
    // what each ki throws on the ground, and what is left of the ground it dug, cooling
    private static final float[][] LUZ = {{1, .72f, .20f}, {.10f, .42f, 1.25f}, {.72f, .30f, 1}};
    private static final float[][] QUE1 = {{.85f, .28f, .02f}, {.05f, .22f, .85f}, {.38f, .05f, .70f}}, QUE2 = {{1.08f, .80f, .24f}, {.5f, .86f, 1.08f}, {.95f, .60f, 1.08f}};

    // where it blew up (on the ground when there is one near) and since when
    final Vector3f c = new Vector3f();
    float est = -1;
    boolean baixo;

    AtoVegeta(int golpe, int dono, Vec3 pos, Vec3 dir, int pal, double agora) {
        super(golpe, dono, pos, dir, agora);
        cena = "vegeta";
        bloom = .34f;
        brilhoSo = true;
        cor(LUZ[pal]);
        v.set("uQ1", QUE1[pal]).set("uQ2", QUE2[pal]).set("uVala", 0, 0, 0, 0).set("uValaQ", 0, 1, 0);
    }

    // in the page's order: how strong, how far, how big its source
    void clareia(Vector3f p, float forca, float alcance, float raio) {
        luz(p, raio, alcance, forca);
    }

    // The page's x, y, z (z the way it goes) round a point.
    Vector3f perto(Vector3f p, double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz).add(p);
    }

    Vector3f vai(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    // It blew up at p, the ground at y (what the server measured before digging).
    void onde(Vector3f p, float y, float alto) {
        est = t;
        float h = y - (float) ancora.y;
        baixo = p.y - h < alto && h - p.y < 3;
        c.set(p.x, baixo ? h : p.y - .8f, p.z);
        v.set("uImp", c.x, c.y, c.z);
    }

    // The hole it left still hot: raio of the crater, dura how long.
    void brasa(float raio, float dura) {
        float q = t - est;
        v.set("uR", raio * 1.15f).set("uBrasa", est < 0 || !baixo ? 0 : .9f * su(q / .06f) * (1 - su(q / dura)));
    }

    boolean olhos() {
        return FxAnchor.firstPersonSelf(dono);
    }

    // the height of the ground beside a furrow, off the way by this much (-9000 none near)
    float beira(Vector3f p, float fora) {
        Vector3f b = perto(p, fora, 0, 0);
        return UltCena.chao(ancora, b.x, b.z, -9000);
    }

    // Dust rolling off both sides of a beam: z how far along it (d its way), R its thickness, tam how big
    void rasto(UltGl.Sorte r, Fumaca f, Vector3f de, Vector3f d, float z, float fora, float leva, float sobe, float frente, float t0, float dura, float tam) {
        Vector3f p = new Vector3f(d).mul(z).add(de);
        float s = r.f() < .5f ? 1 : -1, h = beira(p, s * (fora + 1));
        if (p.y - h > 3.2f || h > p.y + 1) {
            return;
        }
        f.um(t, perto(p, s * fora, 0, 0).setComponent(1, h + .1f), vai(s * leva, sobe, frente), t0, dura, tam);
    }

    // Drops drawn in to a hand all through the charge: quantas in tempo seconds, from perto to perto + mais blocks away.
    void suga(UltGl.Sorte r, Gotas g, int quantas, float ini, float tempo, float perto, float mais, float giro, float gira, float dura, float tam) {
        for (int i = 0; i < quantas; i++) {
            g.puxa(t, VegetaPecas.un(r).mul(perto + mais * r.f()), giro + gira * r.f(), ini + tempo * i / quantas, dura + .25f * r.f(), .02f + tam * r.f(), .2f);
        }
    }

    @Override
    Vec3 centro() {
        return est < 0 ? ancora : mundo(c);
    }

    static AtoVegeta novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, float c, double agora) {
        return switch (golpe) {
            case VegetaNet.LUCORA -> new AtoLucora(dono, pos, dir, agora);
            case VegetaNet.BIG_BANG -> new AtoBigBang(dono, pos, dir, (int) b, agora);
            case VegetaNet.GALICK -> new AtoGalick(dono, pos, dir, (int) b, (int) c, agora);
            case VegetaNet.IMPACTO -> new AtoImpacto(dono, pos, dir, (int) b, (int) c, agora);
            case VegetaNet.FINAL_FLASH -> new AtoFinalFlash(dono, pos, dir, (int) b, agora);
            case VegetaNet.EXPLOSAO -> new AtoExplosao(dono, pos, dir, agora);
            default -> null;
        };
    }
}
