// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.x1;

import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.client.SoulColors;
import com.starkinhon.battlegroundsmod.client.livro.Alma;
import com.starkinhon.battlegroundsmod.power.PowerData;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;

// Whose interface it is: the soul the player wears (its character, name and seven shades), or the player's own skin in gray
// lilac without one. ficha = its place in X1Arte.fichas(), -1 with no soul.
public record Dono(int ficha, String id, String nome, int[] r, ResourceLocation pele, boolean slim) {

    public static Dono eu() {
        LocalPlayer eu = Minecraft.getInstance().player;
        PowerData d = eu == null ? null : eu.getData(ModAttachments.POWER);
        if (d != null && d.hasPower()) {
            int[] majin = SoulColors.MAJIN.equals(SoulColors.hud(d.power)) ? Alma.rampa(SoulColors.hue(SoulColors.MAJIN), SoulColors.sat(SoulColors.MAJIN)) : null;
            for (X1Arte.Ficha f : X1Arte.fichas()) {
                if (f.alma().power().id().equals(d.power)) {
                    return new Dono(f.alma().i(), f.id(), f.nome(), majin != null ? majin : f.r(), f.pele(), f.slim());
                }
            }
        }
        PlayerSkin s = eu == null ? net.minecraft.client.resources.DefaultPlayerSkin.get(net.minecraft.Util.NIL_UUID) : eu.getSkin();
        return new Dono(-1, "", eu == null ? "" : eu.getName().getString(), Alma.rampa(258, .34f), s.texture(), s.model() == PlayerSkin.Model.SLIM);
    }

    // "Tier 3  640/900", as the skills' column and the inventory say it; the numbers only while there is a next Tier to reach.
    public static String tier() {
        LocalPlayer eu = Minecraft.getInstance().player;
        PowerData d = eu == null ? null : eu.getData(ModAttachments.POWER);
        if (d == null) {
            return "";
        }
        String n = poder(d);
        return com.starkinhon.battlegroundsmod.power.Tiers.name(d.tier).getString() + (n.isEmpty() ? "" : "  " + n);
    }

    public static String poder(PowerData d) {
        double custo = com.starkinhon.battlegroundsmod.power.Progression.cost(d.tier);
        return com.starkinhon.battlegroundsmod.power.Progression.clientOn && custo > 0 ? Math.round(d.poder) + "/" + Math.round(custo) : "";
    }
}
