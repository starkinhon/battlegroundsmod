// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.starkinhon.battlegroundsmod.universe.MissionMobs;

import net.minecraft.world.entity.Mob;

// Peaceful wiped every monster on its first tick, the ones a mission or the path brought too (Stark 2026-12-04, second
// audit): the world's end-game bosses vanished right after using up the day's try, the Dragon Ball waves were won for
// free and the Jujutsu path's curses never stayed. Those (MissionMobs.kept) stay in Peaceful; the rest goes as before.
// Only Peaceful's wipe is skipped: the rest of checkDespawn (and any rule of their own for leaving, like a world boss
// left alone) runs as before.
@Mixin(Mob.class)
public abstract class MobPeacefulMixin {
    @Redirect(method = "checkDespawn", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;shouldDespawnInPeaceful()Z"))
    private boolean soulsbattlegrounds$keepMissionMobs(Mob self) {
        return !MissionMobs.kept(self) && ((MobPeacefulAccessor) self).soulsbattlegrounds$shouldDespawnInPeaceful();
    }
}
