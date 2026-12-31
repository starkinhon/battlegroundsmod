// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fumo;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.world.phys.Vec3;

// Every puff of smoke of one Naruto's clones: they come out, they go, he swaps places. One act holds them all and asks nothing of
// the scene.
final class AtoFumo extends AtoNaruto {
    private final Fumo fumo = new Fumo();
    private float ultima;

    AtoFumo(int dono, Vec3 pos, float tam, float dura, double agora) {
        super(NarutoNet.FUMO, dono, pos, null, dono * 31 + 7, agora, AZUL);
        lote(fumo.l);
        fase(2, pos, Vec3.ZERO, tam, dura);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float tam, float dura) {
        ultima = t;
        Vector3f p = rel(pos);
        fumo.nuvem(r, t, p, t, tam, n(15), dura, chao(p.x, p.z, p.y - .95f, 1.2f));
    }

    @Override
    float fim() {
        return ultima + 1.4f;
    }

    @Override
    float peso() {
        return 1;
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    void quadro(double agora) {
        luz(pe, .3f, 1, 0);
    }

    @Override
    void malhas() {
        fumo.l.desenha(this, t);
    }
}
