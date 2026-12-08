// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import java.util.Map;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.google.gson.JsonElement;
import com.starkinhon.battlegroundsmod.power.AdvancementLayout;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;

// After the advancements load (world start and /reload), the mod's tabs get their fixed layout (power/AdvancementLayout).
@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin {
    @org.spongepowered.asm.mixin.Shadow
    private net.minecraft.advancements.AdvancementList advancements;

    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("TAIL"))
    private void soulsbattlegrounds$layout(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler,
            CallbackInfo ci) {
        AdvancementLayout.apply(this.advancements);
    }
}
