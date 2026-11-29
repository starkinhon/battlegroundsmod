// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.item;

import com.starkinhon.battlegroundsmod.power.powers.sub.jj.Nobara;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;

/**
 * Nobara Kugisaki's cursed-technique hammer, rendered with the baked 3D GLB mesh.
 * Use (right click) as Nobara: one nail thrown where she aims, like a kunai (Stark 2026-11-28).
 */
public class NobaraHammerItem extends SwordItem {
    public NobaraHammerItem(Properties properties) {
        super(Tiers.NETHERITE, properties.attributes(SwordItem.createAttributes(Tiers.NETHERITE, 3, -2.4f)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        if (level instanceof ServerLevel server) {
            if (!Nobara.throwOne(player, server)) {
                return InteractionResultHolder.fail(stack);
            }
            player.getCooldowns().addCooldown(this, Nobara.THROW_COOLDOWN);
            player.swing(hand, true);
            return InteractionResultHolder.consume(stack);
        }
        // (the client only plays the swing; the server decides)
        return InteractionResultHolder.consume(stack);
    }
}
