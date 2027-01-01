// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.animal.luta;

import org.joml.Vector3f;
import org.mozilla.javascript.Scriptable;

import com.starkinhon.battlegroundsmod.animal.db.DbCreature;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;

// One creature in a fight: the entity, and the fight's own record of it (m, in the preview's code).
public final class Lutador {
    final DbCreature e;
    final Luta luta;
    final Fichas.Ficha f;
    Scriptable m;
    Scriptable corpo;
    // where the fight last left it: origin-relative, the ground under it, and what is left of a step it is easing
    double x, z, base, suave, queda;
    Vec3 posto = Vec3.ZERO;
    float vida;
    // the blow being dealt to it right now, and the last one
    boolean apanhando;
    DamageSource golpe;
    boolean invocado;
    private Corpo pose;

    Lutador(Luta luta, DbCreature e) {
        this.luta = luta;
        this.e = e;
        f = e.ficha();
        vida = e.getHealth();
    }

    boolean morto() {
        return m != null && Motor.sim(m, "morto");
    }

    // Where a point of a bone is at that instant of that move, in the fight's space.
    double[] ponto(String osso, float px, float py, float pz, int clip, float t, double x, double y, double z, double yaw) {
        if (pose == null) {
            pose = new Corpo(f, e.modelo());
        }
        pose.direto(clip, t);
        Vector3f p = pose.ponto(osso, px, py, pz).mul(e.escalaLuta());
        double c = Math.cos(yaw), s = Math.sin(yaw);
        return new double[] {x + p.x * c + p.z * s, y + p.y, z - p.x * s + p.z * c};
    }
}
