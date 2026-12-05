// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.fight;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// The Pacific Rod's calm mobs (Stark 2026-12-05): no target and no damage dealt, bosses and almas divinas included,
// until the rod wakes them or the Fight Rod / Fight Team Rod puts them in a fight. They still walk around and can be
// hit. Saved on the mob (persistent data), so a calm boss stays calm after the world reloads.
public final class Pacific {
    private static final String TAG = "souls_pacific";
    private static final Set<Mob> CALM = Collections.newSetFromMap(new WeakHashMap<>());

    private Pacific() {
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(Pacific::onJoin);
        // Last, so no other listener gives a calm mob a target back.
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, false, LivingChangeTargetEvent.class, Pacific::onChangeTarget);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, LivingIncomingDamageEvent.class, Pacific::onDamage);
        NeoForge.EVENT_BUS.addListener(Pacific::onServerTick);
        NeoForge.EVENT_BUS.addListener(Pacific::onServerStopped);
    }

    public static boolean is(Entity entity) {
        return entity instanceof Mob mob && CALM.contains(mob);
    }

    // Calm when it was not, back to normal when it was. Returns the new state.
    static boolean toggle(Mob mob) {
        if (CALM.contains(mob)) {
            release(mob);
            return false;
        }
        CALM.add(mob);
        mob.getPersistentData().putBoolean(TAG, true);
        FightRod.release(mob);
        TeamFight.remove(mob);
        calmDown(mob);
        return true;
    }

    static void release(Mob mob) {
        CALM.remove(mob);
        mob.getPersistentData().remove(TAG);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && mob.getPersistentData().getBoolean(TAG)) {
            CALM.add(mob);
        }
    }

    private static void onChangeTarget(LivingChangeTargetEvent event) {
        if (event.getEntity() instanceof Mob mob && CALM.contains(mob) && event.getNewAboutToBeSetTarget() != null) {
            event.setNewAboutToBeSetTarget(null);
        }
    }

    // Nothing a calm mob does hurts anyone: a skill already in the air, an area hit, its summons' owner credit.
    private static void onDamage(LivingIncomingDamageEvent event) {
        if (is(event.getSource().getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onServerTick(ServerTickEvent.Post event) {
        if (CALM.isEmpty() || event.getServer().getTickCount() % 5 != 0) {
            return;
        }
        for (Mob mob : CALM.toArray(Mob[]::new)) {
            if (mob.isAlive() && !mob.isRemoved()) {
                calmDown(mob);
            }
        }
    }

    // A boss never lets go of a living target on setTarget(null) (SoulBoss.setTarget), so the target is set to the mob
    // itself and onChangeTarget turns it into none, which every setTarget accepts.
    private static void calmDown(Mob mob) {
        if (mob.getTarget() != null) {
            mob.setTarget(mob);
        }
        if (mob.getBrain().checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT)) {
            mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
        }
        if (mob instanceof NeutralMob neutral && neutral.isAngry()) {
            neutral.stopBeingAngry();
        }
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        CALM.clear();
    }
}
