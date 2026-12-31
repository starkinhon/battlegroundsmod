// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SasukeNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Sasuke (forja/sasuke-remake/site/golpes, approved whole 2026-12-31). As Goku's: the sky is never touched, they
// only light the place they happen in, and the server says each moment (SasukeNet).
abstract class AtoSasuke extends AtoGoku {
    static final float[] AZUL = {.16f, .52f, 1.25f}, FOGO = {1.32f, .56f, .13f}, SANGUE = {.9f, .10f, .10f};

    // where it hit and since when
    final Vector3f c = new Vector3f();
    float est = -1;

    AtoSasuke(int golpe, int dono, Vec3 pos, Vec3 dir, float[] luz, double agora) {
        super(golpe, dono, pos, dir, agora);
        cena = "sasuke";
        bloom = .3f;
        brilhoSo = true;
        cor(luz);
        v.set("uQ1", .02f, .10f, .55f).set("uQ2", .35f, .75f, 1.35f).set("uVala", 0, 0, 0, 0).set("uValaQ", 0, 1, 0).set("uQuei", 0, 0, 0, 0).set("uQueiD", 0, 1, 0, 1).set("uPele", 1);
        Olhos.querCorpo(dono);
    }

    // An effect of the server's with an id of its own: true = this act draws it, or takes its place.
    boolean recebe(int kind, int id, Vec3 pos, float b, float c) {
        return false;
    }

    // Sasuke's own eyes (Kakashi's and the others' carry another b)
    boolean seusOlhos(int kind, int id, float b) {
        return kind == SubNet.EYES && id == dono && b == 1;
    }

    // The page's x, y, z (z the way it goes) round a point.
    Vector3f perto(Vector3f p, double x, double y, double z) {
        return vai(x, y, z).add(p);
    }

    Vector3f vai(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    boolean olhos() {
        return FxAnchor.firstPersonSelf(dono);
    }

    // The point of his right hand (y pixels down from the shoulder), as he is drawn; through his own eyes, low at the right.
    Vector3f mao(float y) {
        Olhos.querCorpo(dono);
        Entity e = entidade();
        if (e == null) {
            return new Vector3f(pe).add(0, .9f, 0);
        }
        Vector3f m = olhos() ? null : Olhos.membro(this, dono, Olhos.MAO, -1, y, 0);
        if (m != null) {
            return m;
        }
        float p = UltCena.parcial();
        Vec3 o = olhos() ? e.getViewVector(p) : Vec3.directionFromRotation(0, e.getViewYRot(p)), d = new Vec3(-o.z, 0, o.x);
        d = d.lengthSqr() < 1.0e-6 ? new Vec3(1, 0, 0) : d.normalize();
        return olhos() ? rel(e.getEyePosition(p).add(o.scale(1.15)).add(d.scale(.55)).add(0, -.55, 0)) : rel(e.getPosition(p).add(0, e.getBbHeight() * .4, 0).add(d.scale(.45)).add(o.scale(.1)));
    }

    // The mouth, and the way he looks in d.
    Vector3f boca(Vector3f d) {
        Entity e = entidade();
        if (e == null) {
            return new Vector3f(pe).add(0, 1.45f, 0);
        }
        float p = UltCena.parcial();
        Vec3 o = e.getViewVector(p);
        d.set((float) o.x, (float) o.y, (float) o.z);
        return rel(e.getEyePosition(p).add(o.scale(.33)).add(0, -.15, 0));
    }

    static LivingEntity vivo(int id) {
        return Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(id) instanceof LivingEntity l && l.isAlive() ? l : null;
    }

    Vector3f onde(Entity e) {
        return rel(e.getPosition(UltCena.parcial()));
    }

    // The ground under a point, as long as it is near this height.
    SasukePecas.Chao piso(float y, float folga) {
        return (x, z) -> chao(x, z, y, folga);
    }

    // Light on the place: how strong, how far, how big its source (the page's order).
    void clareia(Vector3f p, float forca, float alcance, float raio) {
        luz(p, raio, alcance, forca);
    }

    // Current on the skin of somebody, as they stand this frame.
    void corrente(LivingEntity e, float k, float gor, float... so) {
        if (k <= .01f || e == null || e.isInvisible() || FxAnchor.firstPersonSelf(e.getId())) {
            return;
        }
        Corpo b = Corpo.de(e);
        if (b != null) {
            b.corrente(this, t, k, gor, so);
            b.livra();
        }
    }

    @Override
    Vec3 centro() {
        return est < 0 ? ancora : mundo(c);
    }

    static AtoSasuke novo(int golpe, int dono, Vec3 pos, Vec3 dir, float b, double agora) {
        return switch (golpe) {
            case SasukeNet.KATON -> new AtoGoukakyuu(dono, pos, dir, (int) b, agora);
            case SasukeNet.CHIDORI -> new AtoChidori(dono, pos, dir, (int) b, agora);
            case SasukeNet.SENBON -> new AtoSenbon(dono, pos, dir, (int) b, agora);
            case SasukeNet.SHARINGAN -> new AtoSharingan(dono, pos, dir, agora);
            case SasukeNet.KIRIN -> new AtoKirin(dono, pos, dir, (int) b, agora);
            default -> null;
        };
    }
}
