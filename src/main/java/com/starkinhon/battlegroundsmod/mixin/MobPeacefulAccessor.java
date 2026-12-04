// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.entity.Mob;

// Mob.shouldDespawnInPeaceful is protected: MobPeacefulMixin still asks it for everyone it does not keep.
@Mixin(Mob.class)
public interface MobPeacefulAccessor {
    @Invoker("shouldDespawnInPeaceful")
    boolean soulsbattlegrounds$shouldDespawnInPeaceful();
}
