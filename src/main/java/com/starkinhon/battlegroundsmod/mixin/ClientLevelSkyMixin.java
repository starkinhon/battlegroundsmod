// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.starkinhon.battlegroundsmod.client.ArenaClient;
import com.starkinhon.battlegroundsmod.client.fx.BiomeColorEase;
import com.starkinhon.battlegroundsmod.client.fx.gg.GgFx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.CubicSampler;
import net.minecraft.world.phys.Vec3;

// The biome sky color eased in time as well as in space (BiomeColorEase): no cut in the sky's color crossing a border
// flying fast.
@Mixin(ClientLevel.class)
public abstract class ClientLevelSkyMixin {
    @WrapOperation(method = "getSkyColor", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/CubicSampler;gaussianSampleVec3(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/util/CubicSampler$Vec3Fetcher;)Lnet/minecraft/world/phys/Vec3;"),
            require = 0)
    private Vec3 soulsbattlegrounds$easeSky(Vec3 at, CubicSampler.Vec3Fetcher fetcher, Operation<Vec3> original) {
        return BiomeColorEase.SKY.ease(at, original.call(at, fetcher));
    }

    // A night arena that keeps its preview's sky (ArenaClient.clear): the biome's color as it is, not multiplied down to
    // black by midnight.
    @ModifyExpressionValue(method = "getSkyColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Mth;clamp(FFF)F", ordinal = 0),
            require = 0)
    private float soulsbattlegrounds$arenaSky(float day) {
        return ArenaClient.clear() ? 1 : day;
    }

    // Under the storm of Gilgamesh's Enuma Elish and the night of his Porta dos Deuses the clouds close with the sky, instead of
    // hanging white in front of it.
    @ModifyReturnValue(method = "getCloudColor", at = @At("RETURN"), require = 0)
    private Vec3 soulsbattlegrounds$cloudsInStorm(Vec3 color) {
        float k = GgFx.storm(), n = GgFx.night();
        n = Math.max(n, com.starkinhon.battlegroundsmod.client.fx.jw.JwDominio.dark());
        Vec3 c = k <= 0 ? color : color.lerp(new Vec3(.17, .02, .035), k);
        return n <= 0 ? c : c.lerp(new Vec3(.03, .028, .04), n);
    }

    // The day behind the clouds, which let some of it through.
    @ModifyReturnValue(method = "getSkyColor", at = @At("RETURN"), require = 0)
    private Vec3 soulsbattlegrounds$skyBehindClouds(Vec3 color) {
        float n = GgFx.night(), j = com.starkinhon.battlegroundsmod.client.fx.jw.JwDominio.dark();
        // and Jinwoo's domain
        color = j <= 0 ? color : color.lerp(new Vec3(.03, .05, .11), j);
        return n <= 0 ? color : color.lerp(new Vec3(.05, .04, .06), n);
    }

    // The Porta dos Deuses turns the day into night: the light on the world too, not only the sky.
    @ModifyReturnValue(method = "getSkyDarken", at = @At("RETURN"), require = 0)
    private float soulsbattlegrounds$nightFalls(float light) {
        float n = Math.max(GgFx.night(), com.starkinhon.battlegroundsmod.client.fx.jw.JwDominio.dark() * .8f);
        return n <= 0 ? light : Math.min(light, light + (.2f - light) * n);
    }
}
