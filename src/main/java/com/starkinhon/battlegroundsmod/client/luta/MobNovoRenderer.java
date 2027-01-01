// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.luta;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.starkinhon.battlegroundsmod.animal.db.DbCreature;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

// The remade biome mobs (animal/luta/Fichas) in the world: the approved preview's boxes and movement.
public final class MobNovoRenderer<T extends DbCreature> extends EntityRenderer<T> {
    public MobNovoRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public boolean shouldRender(T e, Frustum frustum, double x, double y, double z) {
        // the body goes past the box it is hit at: wings, tails, a blow's reach
        double k = 1 + e.getBbWidth() * 0.8;
        return e.shouldRender(x, y, z) && (e.noCulling || frustum.isVisible(e.getBoundingBox().inflate(k, k * 0.6 + (e.ficha().voa > 0 ? 1 : 0), k)));
    }

    @Override
    protected float getShadowRadius(T e) {
        return e.desenho instanceof Desenho d && d.oculto() ? 0 : Mth.clamp(e.getBbWidth() * 0.55f, 0.25f, 1.8f);
    }

    @Override
    public void render(T e, float giro, float parte, PoseStack pose, MultiBufferSource buffers, int luz) {
        Desenho d = Desenho.de(e);
        float alto = d.quadro(parte);
        if (d.oculto() || !d.malha.pronta() || e.isInvisible()) {
            return;
        }
        pose.pushPose();
        pose.translate(0, alto, 0);
        pose.mulPose(Axis.YP.rotation(d.yaw));
        pose.scale(d.esc, d.esc, d.esc);
        boolean some = d.some > 0.01f;
        ResourceLocation t = d.malha.textura(d.alfa);
        int cor = some ? Math.round((1 - d.some) * 255) << 24 | 0xFFFFFF : -1;
        d.malha.desenha(d.corpo, pose.last(), buffers.getBuffer((some ? MobTipos.SOME : MobTipos.INTEIRO).apply(t)), d.alfa, cor,
                MobTipos.overlay(e.hurtTime > 5, d.aviso), luz);
        pose.popPose();
        super.render(e, giro, parte, pose, buffers, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(T e) {
        MobMalha m = Desenho.de(e).malha;
        return m.pronta() ? m.textura(e.alfa()) : net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation();
    }

    // who swims in the ground or comes out of it (shark, centipede, Zetsu) takes the light of the air above, not the dark inside the block
    private static net.minecraft.core.BlockPos claro(net.minecraft.world.entity.Entity e, net.minecraft.core.BlockPos pos) {
        for (int i = 0; i < 4 && e.level().getBlockState(pos).canOcclude(); i++) {
            pos = pos.above();
        }
        return pos;
    }

    @Override
    protected int getSkyLightLevel(T e, net.minecraft.core.BlockPos pos) {
        return super.getSkyLightLevel(e, claro(e, pos));
    }

    @Override
    protected int getBlockLightLevel(T e, net.minecraft.core.BlockPos pos) {
        return super.getBlockLightLevel(e, claro(e, pos));
    }
}
