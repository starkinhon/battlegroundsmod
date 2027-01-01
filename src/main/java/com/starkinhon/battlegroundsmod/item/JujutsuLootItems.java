// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.item;

import java.util.List;

import com.starkinhon.battlegroundsmod.ModItems;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.combat.Freeze;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

// The items of the Jujutsu structures (Stark 2027-01-01, universe/JujutsuMissoes): one from each, only from its mission (the Dedo do
// Sukuna, from the school, was already there).
public final class JujutsuLootItems {
    private JujutsuLootItems() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(JujutsuLootItems::onIncoming);
    }

    private static void onIncoming(LivingIncomingDamageEvent event) {
        Entity by = event.getSource().getEntity();
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide) {
            return;
        }
        if (by != null && (JjItemFx.caught(victim) || JjItemFx.shielded(victim, by))) {
            event.setCanceled(true);
            return;
        }
        // the Katana da Alma Partida cuts the soul, whatever the body wears
        if (by instanceof LivingEntity living && event.getSource().getDirectEntity() == by && living.getMainHandItem().is(ModItems.SPLIT_SOUL_KATANA.get())) {
            event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> 0f);
        }
    }

    // Selo da Barreira: a dome round the player for some seconds: who is out stays out, and so does what they throw.
    public static class BarrierSeal extends NarutoLootItems.Usable {
        private static final int LIFE = 20 * 7;

        public BarrierSeal(Properties properties) {
            super(properties, "selo_barreira", 0x9FC4FF, 20 * 60, false);
        }

        @Override
        protected boolean use(ServerPlayer player, ItemStack stack, InteractionHand hand) {
            ServerLevel level = player.serverLevel();
            JjItemFx.put(level, JjItemFx.DOME, player.position(), player, null, LIFE);
            level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.9f, 1.6f);
            level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.2f, 0.6f);
            return true;
        }
    }

    // Corda Negra: whips who is in sight; what he was doing is undone and he can't use his techniques for some seconds.
    public static class BlackRope extends NarutoLootItems.Usable {
        public BlackRope(Properties properties) {
            super(properties, "corda_negra", 0xA88CE0, 20 * 45, false);
        }

        @Override
        protected boolean use(ServerPlayer player, ItemStack stack, InteractionHand hand) {
            LivingEntity target = SubCommon.aimed(player, 14);
            if (target == null) {
                player.displayClientMessage(Component.translatable("message.soulsbattlegrounds.jj_sem_alvo"), true);
                return false;
            }
            ServerLevel level = player.serverLevel();
            PowerLogic.seal(target, target instanceof Player || target instanceof SoulBoss ? 80 : 120);
            JjItemFx.put(level, JjItemFx.ROPE, player.position(), player, target, 16);
            target.hurt(level.damageSources().playerAttack(player), 4);
            level.sendParticles(ParticleTypes.SQUID_INK, target.getX(), target.getY(0.6), target.getZ(), 16, 0.3, 0.4, 0.3, 0.06);
            level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 1.2f, 0.5f);
            level.playSound(null, target.blockPosition(), SoundEvents.LEASH_KNOT_PLACE, SoundSource.PLAYERS, 1.6f, 0.6f);
            return true;
        }
    }

    // Reino da Prisão: closes round one enemy in sight. He can do nothing in there, and nothing reaches him.
    public static class PrisonRealm extends NarutoLootItems.Usable {
        public PrisonRealm(Properties properties) {
            super(properties, "reino_prisao", 0xE0B48A, 20 * 120, false);
        }

        @Override
        protected boolean use(ServerPlayer player, ItemStack stack, InteractionHand hand) {
            LivingEntity target = SubCommon.aimed(player, 12);
            if (target == null || target.getBbWidth() > 3.5f || target.getBbHeight() > 6) {
                player.displayClientMessage(Component.translatable(target == null ? "message.soulsbattlegrounds.jj_sem_alvo" : "message.soulsbattlegrounds.jj_grande_demais"), true);
                return false;
            }
            ServerLevel level = player.serverLevel();
            int ticks = target instanceof Player || target instanceof SoulBoss ? 70 : 140;
            PowerLogic.interrupt(target);
            Freeze.hold(target, ticks);
            JjItemFx.put(level, JjItemFx.CUBE, target.position(), player, target, ticks);
            level.playSound(null, target.blockPosition(), SoundEvents.WARDEN_TENDRIL_CLICKS, SoundSource.PLAYERS, 1.4f, 0.5f);
            level.playSound(null, target.blockPosition(), SoundEvents.PISTON_CONTRACT, SoundSource.PLAYERS, 1f, 0.5f);
            return true;
        }
    }

    // Katana da Alma Partida (onIncoming): a fast blade no armour stops.
    public static class SplitSoulKatana extends SwordItem {
        public SplitSoulKatana(Properties properties) {
            super(Tiers.NETHERITE, properties.attributes(SwordItem.createAttributes(Tiers.NETHERITE, 4, -2.2f)));
        }

        @Override
        public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
            if (attacker.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY(0.6), target.getZ(), 5, 0.25, 0.3, 0.25, 0.03);
            }
            return super.hurtEnemy(stack, target, attacker);
        }

        @Override
        public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("item.soulsbattlegrounds.katana_alma_partida.desc").withStyle(s -> s.withColor(0xC9D4E6)));
        }
    }

    // Verme de Armazenamento: a curse that swallows what it is given, and keeps it. Three rows, kept in the item itself.
    public static class StorageWorm extends NarutoLootItems.Lore {
        private static final int SIZE = 27;

        public StorageWorm(Properties properties) {
            super(properties, "verme_armazenamento", 0xC59BE0);
        }

        @Override
        public boolean canFitInsideContainerItems() {
            return false;
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (player instanceof ServerPlayer server) {
                server.openMenu(new SimpleMenuProvider((id, inventory, p) -> new Belly(id, inventory, stack), stack.getHoverName()));
                level.playSound(null, player.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.PLAYERS, 0.8f, 0.6f);
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        @Override
        public void onDestroyed(ItemEntity entity) {
            ItemContainerContents in = entity.getItem().set(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            if (in != null) {
                ItemUtils.onContainerDestroyed(entity, in.nonEmptyItemsCopy());
            }
        }

        private static final class Belly extends ChestMenu {
            private Belly(int id, Inventory inventory, ItemStack worm) {
                super(MenuType.GENERIC_9x3, id, inventory, new Stomach(worm), 3);
            }

            // no worm is ever moved while one is open: neither this one nor another into it
            @Override
            public void clicked(int slot, int button, ClickType type, Player player) {
                Item worm = ModItems.STORAGE_WORM.get();
                if (slot >= 0 && slot < slots.size() && getSlot(slot).getItem().is(worm)
                        || type == ClickType.SWAP && button >= 0 && player.getInventory().getItem(button).is(worm)) {
                    return;
                }
                super.clicked(slot, button, type, player);
            }
        }

        private static final class Stomach extends SimpleContainer {
            private final ItemStack worm;
            private boolean ready;

            private Stomach(ItemStack worm) {
                super(SIZE);
                this.worm = worm;
                worm.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(getItems());
                ready = true;
            }

            @Override
            public void setChanged() {
                super.setChanged();
                if (ready) {
                    worm.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
                }
            }

            @Override
            public boolean canPlaceItem(int slot, ItemStack stack) {
                return stack.getItem().canFitInsideContainerItems();
            }

            @Override
            public boolean stillValid(Player player) {
                return !worm.isEmpty() && (player.getMainHandItem() == worm || player.getOffhandItem() == worm);
            }
        }
    }
}
