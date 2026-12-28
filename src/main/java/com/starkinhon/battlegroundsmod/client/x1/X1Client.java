// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import com.starkinhon.battlegroundsmod.network.ModPayloads;

import net.minecraft.nbt.CompoundTag;

public final class X1Client {
    private X1Client() {
    }

    public static void sync(CompoundTag tag) {
        com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.info("[x1] sync {}", tag);
        if (tag.getInt("fase") == 3) {
            net.neoforged.neoforge.network.PacketDistributor.sendToServer(new ModPayloads.X1Act(13, "", "", ""));
        }
    }

    public static void bars(ModPayloads.X1Bars bars) {
    }
}
