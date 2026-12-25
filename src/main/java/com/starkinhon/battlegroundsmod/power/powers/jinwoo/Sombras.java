// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.jinwoo;

import java.util.List;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;

// B, the Arsenal: the shadows a Jinwoo has out, calling them and sending them back.
public final class Sombras {
    // the eight of the anime, by id, strongest last
    public static final List<String> NAMED = List.of("igris", "beru", "tank", "iron", "tusk", "kaisel", "greed", "bellion");

    private Sombras() {
    }

    // The shadows of this caster alive in the field.
    public static List<LivingEntity> of(LivingEntity caster) {
        return List.of();
    }

    // Sends them all back to him.
    public static void recall(LivingEntity caster) {
    }

    // Which ones the next B of a mob calls (ids of NAMED, and how many soldiers and mages). Without a plan: whatever
    // suits the fight. Mobs always have the whole arsenal, and their stamina is not drained.
    public static void plan(LivingEntity caster, List<String> named, int soldiers, int mages) {
    }

    static boolean use(LivingEntity caster, ServerLevel level) {
        return false;
    }

    static void resetStatics() {
    }
}
