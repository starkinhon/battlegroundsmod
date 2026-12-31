// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.challenge.X1;
import com.starkinhon.battlegroundsmod.client.SoulSkins;
import com.starkinhon.battlegroundsmod.client.livro.Alma;

import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;

// Everybody who shows up in the Diário, the talks and the tracker, by the name the missions use: the souls, the final
// bosses and who lives in the structures, each with a skin and seven shades of its own.
public final class Elenco {
    private static final Map<String, Integer> COR = Map.ofEntries(Map.entry("npc_mestre_kame", 28), Map.entry("npc_bulma", 195), Map.entry("npc_gohan", 32), Map.entry("npc_korin", 44),
            Map.entry("npc_boo", 325), Map.entry("npc_kaioh", 200), Map.entry("npc_kakashi", 205), Map.entry("npc_jiraiya", 8), Map.entry("npc_yaga", 276), Map.entry("npc_shoko", 165),
            Map.entry("npc_maki", 140), Map.entry("saibaman", 110), Map.entry("cell_jr", 190), Map.entry("dabura", 0), Map.entry("namekiano_7", 120), Map.entry("namekiano_0", 120),
            Map.entry("ninja_renegado_0", 210), Map.entry("ninja_som_0", 280), Map.entry("ninja_som", 280), Map.entry("espadachim_nevoa_0", 190), Map.entry("ninja_chuva_0", 220),
            Map.entry("zetsu_branco_0", 100), Map.entry("sapo_ninja_0", 20));
    // these mobs have a model of their own, in blocks: a skin that reads as them
    private static final Map<String, String> PELE = Map.of("ninja_som_0", "ninja_som", "espadachim_nevoa_0", "ninja_renegado_1", "ninja_chuva_0", "anbu_raiz", "zetsu_branco_0", "namekiano_0",
            "sapo_ninja_0", "npc_jiraiya");
    private static final Set<String> FINOS = Set.of("npc_bulma", "npc_shoko", "npc_maki");
    private static final Map<String, Dono> FEITOS = new HashMap<>();
    private static String lingua = "";

    private Elenco() {
    }

    // The name here of a power of the mod.
    public static String alma(com.starkinhon.battlegroundsmod.power.Power q) {
        for (X1Arte.Ficha f : X1Arte.fichas()) {
            if (f.alma().power().id().equals(q.id())) {
                return f.id();
            }
        }
        return q.id();
    }

    static Dono de(String id) {
        String l = net.minecraft.client.Minecraft.getInstance().getLanguageManager().getSelected();
        if (!l.equals(lingua)) {
            lingua = l;
            FEITOS.clear();
        }
        return FEITOS.computeIfAbsent(id, k -> {
            if (X1.INTRUDERS.contains(k)) {
                return ficha(X1Arte.ficha(X1Arte.indice(k)));
            }
            for (X1Arte.Ficha f : X1Arte.fichas()) {
                if (f.id().equals(k)) {
                    return ficha(f);
                }
            }
            var poder = com.starkinhon.battlegroundsmod.power.Powers.get(k);
            if (poder != null) {
                // a power with no challenge of its own
                return new Dono(-1, k, Alma.limpa(poder.name().getString()), Alma.de(0, 0, poder, "").r(), SoulSkins.texture(k), SoulSkins.slim(k));
            }
            String nome = "entity." + BattlegroundsMod.MODID + "." + k;
            return new Dono(-1, k, I18n.exists(nome) ? I18n.get(nome) : "", Alma.rampa(COR.getOrDefault(k, 200), .5f),
                    ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/" + PELE.getOrDefault(k, k) + ".png"), FINOS.contains(k));
        });
    }

    static Dono ficha(X1Arte.Ficha f) {
        return new Dono(f.alma().i(), f.id(), f.nome(), f.r(), f.pele(), f.slim());
    }
}
