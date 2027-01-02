// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.world.NamekWorld;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;

// On Namek the Mine's sun is Earth's (Stark: "o intruso é o sol normal do mine"): its texture is swapped for a blank one
// there, so only Namek's own suns (DragonWind) show.
@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    private static final ResourceLocation BATTLEGROUNDSMOD$NO_SUN = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID,
            "textures/environment/no_sun.png");

    @ModifyArg(method = "renderSky", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(ILnet/minecraft/resources/ResourceLocation;)V",
            ordinal = 0), index = 1, require = 0)
    private ResourceLocation soulsbattlegrounds$noSunOnNamek(ResourceLocation texture) {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension() == NamekWorld.LEVEL ? BATTLEGROUNDSMOD$NO_SUN : texture;
    }

    // Under the painted skies of the biomes the game's sun goes out (LandSkies.gameSun); the moon, drawn next, is left as it was.
    @WrapOperation(method = "renderSky", require = 0, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V", ordinal = 1))
    private void soulsbattlegrounds$oneSun(com.mojang.blaze3d.vertex.MeshData sun, Operation<Void> draw) {
        float left = com.starkinhon.battlegroundsmod.client.fx.LandSkies.gameSun();
        float[] c = com.mojang.blaze3d.systems.RenderSystem.getShaderColor();
        float r = c[0], g = c[1], b = c[2], a = c[3];
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(r, g, b, a * left);
        draw.call(sun);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(r, g, b, a);
    }

    // The light of the blocks that changed is shared out among the frames (LightPace).
    @WrapOperation(method = "renderLevel", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/lighting/LevelLightEngine;runLightUpdates()I"))
    private int soulsbattlegrounds$lightPace(net.minecraft.world.level.lighting.LevelLightEngine engine, Operation<Integer> all) {
        return com.starkinhon.battlegroundsmod.client.LightPace.run(engine);
    }

    // Shibuya's street light is read from the blocks once: a block changed reads its chunk again (no light left floating
    // over a destroyed street, sign or lamp).
    @Inject(method = "blockChanged", at = @At("HEAD"), require = 0)
    private void soulsbattlegrounds$shibuyaBlockChanged(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.state.BlockState oldState, net.minecraft.world.level.block.state.BlockState newState, int flags,
            CallbackInfo ci) {
        com.starkinhon.battlegroundsmod.client.fx.ShibuyaAirFx.blockChanged(pos);
        com.starkinhon.battlegroundsmod.client.fx.cidade.CityClient.blockChanged(pos);
        // the blocks the Izanami puts back come flying in
        com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.bloco(pos, oldState, newState);
    }

    // Caught in Madara's Mangekyo: the world goes dark on its own terms there (cena_madara) and the sky must stay.
    @Inject(method = "doesMobEffectBlockSky", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$mangekyoSky(net.minecraft.client.Camera camera, CallbackInfoReturnable<Boolean> cir) {
        if (com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.cega()) {
            cir.setReturnValue(false);
        }
    }

    // Under Shenlong's storm the Mine's flat clouds would hang in front of the storm sky (it is drawn at the far plane).
    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true, require = 0)
    private void soulsbattlegrounds$noCloudsInStorm(CallbackInfo ci) {
        // (and under the Colônia's barrier, which has its own smoky sky, and in the Gear 5 moonlit night, which has clouds of its own)
        if (com.starkinhon.battlegroundsmod.client.fx.ShenlongScene.stormNow() > 0.15 || com.starkinhon.battlegroundsmod.client.fx.ColoniaAirFx.hidesClouds()
                || com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.noite() > .5f) {
            ci.cancel();
            return;
        }
        // the painted skies of the biomes have clouds of their own: the Mine's flat ones go out as they come in
        float painted = com.starkinhon.battlegroundsmod.client.fx.LandSkies.painted();
        if (painted > .9f) {
            ci.cancel();
        } else if (painted > 0) {
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, 1 - painted);
        }
    }

    @Inject(method = "renderClouds", at = @At("RETURN"), require = 0)
    private void soulsbattlegrounds$cloudsBack(CallbackInfo ci) {
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    // Itadori's domain is up above the build height, where the light is 0: what reads the light from the world there
    // (damage numbers, other mods' labels) went black (Stark 2026-11-28). Full light inside it. No blocks are up there,
    // so the chunk light is not touched.
    @Inject(method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
            at = @At("HEAD"), cancellable = true, require = 0)
    private static void soulsbattlegrounds$itadoriDomainLight(net.minecraft.world.level.BlockAndTintGetter level,
            net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (com.starkinhon.battlegroundsmod.client.fx.ItadoriDomainScene.litAt(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)) {
            cir.setReturnValue(net.minecraft.client.renderer.LightTexture.FULL_BRIGHT);
        }
    }
}
