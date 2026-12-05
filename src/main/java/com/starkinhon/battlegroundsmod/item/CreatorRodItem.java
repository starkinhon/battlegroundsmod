// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

// The creator rods for staging fights in videos (Stark 2026-12-05): Kill, Heal, Clear, Pacific and Fight Team. Every
// click is read on the client (client/CreatorRodInput, reach 64 blocks, combat mode or not) and done on the server
// (fight/CreatorRods). Creative or op only.
public class CreatorRodItem extends Item {
    public enum Kind {
        KILL("kill_rod", 1),
        HEAL("heal_rod", 2),
        CLEAR("clear_rod", 2),
        PACIFIC("pacific_rod", 2),
        TEAM("fight_team_rod", 2);

        public final String id;
        private final int tips;

        Kind(String id, int tips) {
            this.id = id;
            this.tips = tips;
        }
    }

    private final Kind kind;

    public CreatorRodItem(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.soulsbattlegrounds." + kind.id + ".tip1").withStyle(ChatFormatting.GRAY));
        if (kind.tips > 1) {
            tooltip.add(Component.translatable("item.soulsbattlegrounds." + kind.id + ".tip2").withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.translatable("item.soulsbattlegrounds.creator_rod.only").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
