// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.item;

import java.util.List;

import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.client.ClientHooks;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

// The one-use Livro das Almas (Stark 2026-12-01): handed once at the start of a progression world (intro/Intro.finish,
// at the end of the tutorial or when it is skipped). Right click opens the Livro das Almas with every soul open; the
// soul picked is put on (and stays in the book from then on, like one won in a fight) and this book is gone. Closing
// the screen without picking keeps it.
public class SoulBookOnceItem extends Item {

    public SoulBookOnceItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            ClientHooks.openPowerSelectOnce();
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.soulsbattlegrounds.soul_book_once.tip1").withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("item.soulsbattlegrounds.soul_book_once.tip2").withStyle(ChatFormatting.GRAY));
    }

    // The soul picked in the screen opened by this book (ModPayloads.SoulBookPick). Only with a book in the inventory:
    // one is used up and the soul is put on, whatever the world's rules. The player's own kit (Powers.INATA) and the
    // taught techniques are not souls to pick.
    public static void pick(ServerPlayer player, String id) {
        Power power = Powers.get(id);
        if (power == null || !(Powers.divine().contains(power) || Powers.sub().contains(power))
                || com.starkinhon.battlegroundsmod.power.SoulSync.known(player, id) || id.equals(player.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).power)
                || com.starkinhon.battlegroundsmod.intro.Intro.active(player)
                || com.starkinhon.battlegroundsmod.challenge.Dungeon.inRun(player)) {
            return;
        }
        ItemStack book = find(player);
        if (book.isEmpty()) {
            return;
        }
        book.shrink(1);
        PowerLogic.select(player, power);
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.soul_book_once.used"), true);
    }

    // The book in the hand first, then anywhere in the inventory.
    private static ItemStack find(ServerPlayer player) {
        Item item = ModItems.SOUL_BOOK_ONCE.get();
        for (InteractionHand hand : InteractionHand.values()) {
            if (player.getItemInHand(hand).is(item)) {
                return player.getItemInHand(hand);
            }
        }
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.is(item)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    // Given once: at the end of the tutorial or when it is skipped (intro/Intro.finish), only where souls are earned
    // (Progression on). Elsewhere every soul is already free in the normal book.
    public static void give(ServerPlayer player) {
        if (!com.starkinhon.battlegroundsmod.power.Progression.on(player)) {
            return;
        }
        ItemStack stack = new ItemStack(ModItems.SOUL_BOOK_ONCE.get());
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.soul_book_once.given").withStyle(ChatFormatting.GOLD), false);
    }
}
