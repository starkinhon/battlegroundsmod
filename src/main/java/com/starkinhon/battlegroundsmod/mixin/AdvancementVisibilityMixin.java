// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.advancements.AdvancementNode;
import net.minecraft.server.advancements.AdvancementVisibilityEvaluator;

// The game only tells a player about the achievements two steps ahead of what is done. The mod's wall (client/x1/Conquistas)
// has a place for each one, done or not, so all of the mod's go.
@Mixin(AdvancementVisibilityEvaluator.class)
public abstract class AdvancementVisibilityMixin {
    @Inject(method = "evaluateVisibility(Lnet/minecraft/advancements/AdvancementNode;Ljava/util/function/Predicate;Lnet/minecraft/server/advancements/AdvancementVisibilityEvaluator$Output;)V",
            at = @At("HEAD"), cancellable = true)
    private static void soulsbattlegrounds$all(AdvancementNode node, Predicate<AdvancementNode> done, AdvancementVisibilityEvaluator.Output out, CallbackInfo ci) {
        AdvancementNode root = node.root();
        if (root.holder().id().getNamespace().equals(BattlegroundsMod.MODID) && root.advancement().display().isPresent()) {
            soulsbattlegrounds$tell(root, out);
            ci.cancel();
        }
    }

    private static void soulsbattlegrounds$tell(AdvancementNode node, AdvancementVisibilityEvaluator.Output out) {
        node.children().forEach(n -> soulsbattlegrounds$tell(n, out));
        out.accept(node, node.advancement().display().isPresent());
    }
}
