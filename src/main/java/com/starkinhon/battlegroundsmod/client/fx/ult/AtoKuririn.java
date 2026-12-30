// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Kuririn (forja/kuririn-remake/site/golpes/kuririn.js, approved whole 2026-12-30). It goes by the same
// messages as Goku's (GokuNet.CENA) and lights the world the same way; everything it draws is Kuririn's own.
abstract class AtoKuririn extends AtoGoku {
    static final float TK = .05f;

    final UltGl.Sorte r;
    final Lote faiscas = lote(KuririnPecas.faiscas(9)), farpas = lote(KuririnPecas.farpas()), poeira = lote(KuririnPecas.poeira());

    AtoKuririn(int golpe, int semente, int dono, Vec3 pos, Vec3 dir, double agora) {
        super(golpe, dono, pos, dir, agora);
        r = new UltGl.Sorte(semente);
        cor(1, .88f, .55f);
        v.set("uTinge", 0);
        bloom = .20f;
    }

    // The page's light: stronger at night, when it is all there is.
    void clareia(Vector3f p, float quanto, float raio, float alcance) {
        luz(p, raio, alcance, quanto * (2.5f - 1.5f * v.get("uDia")));
    }

    // Seen through his own eyes: what he holds is drawn smaller and out of the way, or it would cover the whole screen.
    boolean olhos() {
        return FxAnchor.firstPersonSelf(dono);
    }

    // His fist as the pose has it now; null = his body isn't being drawn (first person).
    Vector3f punho(boolean direito) {
        if (!(entidade() instanceof LivingEntity l) || olhos()) {
            return null;
        }
        Vec3 p = HandTrack.fist(l, direito, UltCena.parcial());
        return p == null ? null : rel(p);
    }

    Vector3f solto() {
        double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return v3(Math.cos(a) * q, y, Math.sin(a) * q);
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    @Override
    Vec3 centro() {
        return ancora;
    }
}
