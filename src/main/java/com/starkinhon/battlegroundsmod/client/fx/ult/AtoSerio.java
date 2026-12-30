// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import net.minecraft.world.phys.Vec3;

// A serious move of Saitama: the clouds close in a ring over him, the place goes dark and quiet, and the blow tears them open.
abstract class AtoSerio extends AtoSaitama {
    private final float claro;
    // on Io (Saitama's arena) there is no cloud to close, and the sneeze has to be seen tearing Jupiter (ArenaSky)
    private final boolean io;

    AtoSerio(String nome, String skill, int dono, Vec3 onde, double agora, float quando, float claro) {
        super(nome, skill, dono, onde, agora, quando);
        net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
        io = level != null && com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.isArena(level.dimension())
                && "saitama".equals(com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.arenaAt(onde.x, onde.z));
        this.claro = io ? claro * .3f : claro;
        cena = "saitama";
        v.set("uAmb", .64f, .68f, .76f).set("uDes", .3f).set("uFog", 170, 290).set("uMo", 0, 0, 0, 0).set("uMc", 0, 0);
    }

    // Where the page's own zero is, and the way it goes: the sky opens by them.
    void aponta(Vec3 zero, Vec3 dir) {
        pe = rel(zero);
        rumo(dir.x, dir.z);
        poe("uPe", pe);
        v.set("uEixo", rx, 0, rz);
    }

    @Override
    boolean camada() {
        return false;
    }

    @Override
    boolean naFila() {
        return false;
    }

    @Override
    float vale() {
        return 1;
    }

    @Override
    boolean deixaCeu() {
        return io;
    }

    @Override
    boolean ceuFica() {
        return true;
    }

    @Override
    void quadro(double agora) {
        float d = mx(1, .28f, noite);
        v.set("uFogE", .52f * d * claro, .55f * d * claro, .59f * d * claro);
        volLiga = false;
        cena();
    }

    abstract void cena();

    // fecha: how far the clouds closed; abre: how far they are open again; leque: 1 opens like a fan ahead of him
    void ceu(float fecha, float abre, float leque, float mx, float mz) {
        v.set("uMo", io ? 0 : fecha, t, abre, leque).set("uMc", mx, mz);
    }

    // The server stopped him: the sky goes back.
    float volta() {
        return cortado() ? 1 - su(th / .8f) : 1;
    }

    @Override
    void pesa(float w) {
        float[] c = v.all("uMo");
        v.set("uMo", c[0] * w, c[1], c[2], c[3]);
    }
}
