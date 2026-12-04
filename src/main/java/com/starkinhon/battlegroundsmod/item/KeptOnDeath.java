package com.starkinhon.battlegroundsmod.item;

import com.starkinhon.battlegroundsmod.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

// The progression's books come back after death even with keepInventory off (Stark 2026-12-02): the Livro dos Desafios
// (general and per-universe), the one-use Livro das Almas and the Livro das Almas. They never hit the ground (so nothing
// is duplicated, and the Shenlong wish does not count them among the lost items): taken out of the drops, kept on the
// dead player and put back in the new player's inventory.
public final class KeptOnDeath {
    private static final String KEY = "soulsbattlegrounds_kept_on_death";
    private static final String XP_KEY = "soulsbattlegrounds_kept_xp";

    private KeptOnDeath() {
    }

    public static void register() {
        // before ShenlongServer.onDrops, which records what the death dropped
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, KeptOnDeath::onDrops);
        NeoForge.EVENT_BUS.addListener(KeptOnDeath::onClone);
        // the levels come back with the player (onClone): no orbs left in the arena for a partner to pick up as well
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p && com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.isArena(p.level().dimension())) {
                e.setCanceled(true);
            }
        });
    }

    public static boolean kept(ItemStack stack) {
        if (stack.is(ModItems.CHALLENGE_BOOK.get()) || stack.is(ModItems.SOUL_BOOK_ONCE.get())
                || stack.is(ModItems.POWER_BOOK.get())) {
            return true;
        }
        for (var book : ModItems.CHALLENGE_BOOKS.values()) {
            if (stack.is(book.get())) {
                return true;
            }
        }
        return false;
    }

    private static void onDrops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        // Dying in a challenge arena (Stark 2026-12-04, the audit): the drops fell in the arena dimension, where nobody goes
        // back, and the next fight there wiped them. There everything comes back with the player, the levels too.
        boolean arena = com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.isArena(player.level().dimension());
        if (arena) {
            player.getPersistentData().putInt(XP_KEY, player.experienceLevel);
            player.getPersistentData().putFloat(XP_KEY + "_p", player.experienceProgress);
        }
        ListTag list = new ListTag();
        var it = event.getDrops().iterator();
        while (it.hasNext()) {
            ItemEntity drop = it.next();
            ItemStack stack = drop.getItem();
            if (!stack.isEmpty() && (arena || kept(stack))) {
                list.add(stack.save(player.registryAccess()));
                drop.discard();
                it.remove();
            }
        }
        if (!list.isEmpty()) {
            // a second death before the respawn (it does not happen, but) adds to what was already kept
            ListTag old = player.getPersistentData().getList(KEY, Tag.TAG_COMPOUND);
            old.addAll(list);
            player.getPersistentData().put(KEY, old);
        }
    }

    private static void onClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var old = event.getOriginal().getPersistentData();
        if (old.contains(XP_KEY)) {
            player.setExperienceLevels(old.getInt(XP_KEY));
            player.experienceProgress = old.getFloat(XP_KEY + "_p");
            old.remove(XP_KEY);
            old.remove(XP_KEY + "_p");
        }
        ListTag list = event.getOriginal().getPersistentData().getList(KEY, Tag.TAG_COMPOUND);
        event.getOriginal().getPersistentData().remove(KEY);
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = ItemStack.parseOptional(player.registryAccess(), list.getCompound(i));
            if (!stack.isEmpty() && !player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
    }
}
