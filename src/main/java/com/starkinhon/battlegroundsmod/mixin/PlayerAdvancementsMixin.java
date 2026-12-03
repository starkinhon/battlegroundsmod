// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import java.util.Collection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import com.starkinhon.battlegroundsmod.power.AdvancementLayout;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.PlayerAdvancements;

// The advancements go to the client in a HashSet's order, and the client opens a tab for each root in the order it
// reads them: the mod's tabs came out scattered among vanilla's (Stark 2026-12-02). The list goes sorted, the mod's
// tabs first and in a fixed order (power/AdvancementLayout.TAB_ORDER).
@Mixin(PlayerAdvancements.class)
public abstract class PlayerAdvancementsMixin {
    @ModifyArg(method = "flushDirty", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/game/ClientboundUpdateAdvancementsPacket;<init>(ZLjava/util/Collection;Ljava/util/Set;Ljava/util/Map;)V"),
            index = 1)
    private Collection<AdvancementHolder> soulsbattlegrounds$tabOrder(Collection<AdvancementHolder> added) {
        return AdvancementLayout.sorted(added);
    }
}
