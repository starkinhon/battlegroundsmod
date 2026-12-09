// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.port;

import net.minecraftforge.fml.loading.FMLEnvironment;

// Reflexão por nome num membro do Minecraft: no jogo de verdade (jar reobf) os nomes são SRG (f_110511_, m_142706_);
// só no ambiente de desenvolvimento são os oficiais. Sem isso a reflexão do mod falhava calada no PC do Stark
// (FxRenderTypes.textureOf sempre null: corpos de cinza/gelo/cortes, fantasmas da Makima; camada da mão do Luffy).
public final class Srg {
    private Srg() {
    }

    public static String n(String official, String srg) {
        return FMLEnvironment.production ? srg : official;
    }

    // Confere no carregamento do cliente que cada nome usado existe (o CI do port falha se não).
    static void check() {
        StringBuilder bad = new StringBuilder();
        try {
            if (com.starkinhon.battlegroundsmod.client.fx.FxRenderTypes.textureOf(net.minecraft.client.renderer.RenderType.entitySolid(
                    new net.minecraft.resources.ResourceLocation("textures/entity/zombie/zombie.png"))) == null) {
                bad.append(" textureOf");
            }
        } catch (RuntimeException | LinkageError e) {
            bad.append(" textureOf(").append(e).append(')');
        }
        try {
            net.minecraft.client.renderer.entity.LivingEntityRenderer.class.getDeclaredField(n("layers", "f_115291_"));
        } catch (ReflectiveOperationException | RuntimeException e) {
            bad.append(" layers");
        }
        try {
            net.minecraft.server.level.ChunkMap.class.getDeclaredMethod(n("getUpdatingChunkIfPresent", "m_140174_"), long.class);
        } catch (ReflectiveOperationException | RuntimeException e) {
            bad.append(" getUpdatingChunkIfPresent");
        }
        if (bad.length() == 0) {
            com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.info("Souls port: reflexao SRG ok");
        } else {
            com.starkinhon.battlegroundsmod.BattlegroundsMod.LOGGER.error("Souls port: reflexao SRG FALHOU:{}", bad);
        }
    }
}
