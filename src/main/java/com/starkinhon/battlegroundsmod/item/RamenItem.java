// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.item;

import java.util.List;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Items;

// Ramen do Ichiraku (Naruto): a full meal that keeps healing for a while. Teuchi gives one a day.
public class RamenItem extends Item {
    public RamenItem(Properties properties) {
        super(properties.stacksTo(16).food(new FoodProperties.Builder().nutrition(12).saturationModifier(1.2f).alwaysEdible()
                // Naruto's Senzu: eaten for the healing, full or not (Stark 2026-11-13: the Inseto de Alma keeps the
                // hunger full and the ramen could not be eaten)
                .effect(new MobEffectInstance(MobEffects.REGENERATION, 300, 1), 1f).usingConvertsTo(Items.BOWL).build()));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.soulsbattlegrounds.ramen.desc").withStyle(s -> s.withColor(0xFFC27A)));
    }
}
