// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.torneio;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

// The tournament as this client knows it (challenge/Torneio.manda).
public final class TorneioClient {
    static int passo, fase;
    static String alma = "", arena = "";
    static boolean quebra = true;
    // the rounds that already have their souls, from the first one up
    static List<List<String>> fases = List.of();

    private TorneioClient() {
    }

    public static void clear() {
        passo = fase = 0;
        alma = arena = "";
        fases = List.of();
    }

    public static void sync(CompoundTag tag) {
        if (tag.getInt("passo") == 0) {
            clear();
            return;
        }
        passo = tag.getInt("passo");
        fase = tag.getInt("fase");
        alma = tag.getString("alma");
        arena = tag.getString("arena");
        quebra = tag.getBoolean("quebra");
        List<List<String>> l = new ArrayList<>();
        for (net.minecraft.nbt.Tag t : tag.getList("fases", net.minecraft.nbt.Tag.TAG_LIST)) {
            List<String> r = new ArrayList<>();
            ((ListTag) t).forEach(s -> r.add(s.getAsString()));
            l.add(r);
        }
        fases = l;
    }
}
