// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoClone;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

// Naruto's shadow clone: drawn exactly like whoever made it. A player's skin (wide or slim arms), or a mob Naruto's own
// texture.
public class NarutoCloneRenderer extends HumanoidMobRenderer<NarutoClone, PlayerModel<NarutoClone>> {
    private final PlayerModel<NarutoClone> wide;
    private final PlayerModel<NarutoClone> slim;
    // The CPM model's texture while a clone of a player with Customizable Player Models is drawn (null otherwise).
    private ResourceLocation cpmTexture;

    public NarutoCloneRenderer(EntityRendererProvider.Context context) {
        super(context, new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER), false), 0.5f);
        this.wide = getModel();
        this.slim = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new HumanoidArmorLayer<>(this, new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)),
                new HumanoidArmorModel<>(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
    }

    // the owner in sight says their skin (with the Aparência da Alma on, the soul's); out of sight, the account's
    private PlayerSkin skin(NarutoClone entity) {
        var connection = Minecraft.getInstance().getConnection();
        PlayerInfo info = connection == null ? null : entity.owner().map(connection::getPlayerInfo).orElse(null);
        if (entity.owner().map(id -> Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getPlayerByUUID(id)).orElse(null)
                instanceof net.minecraft.client.player.AbstractClientPlayer owner) {
            return owner.getSkin();
        }
        return info != null ? info.getSkin() : entity.owner().map(DefaultPlayerSkin::get).orElseGet(() -> DefaultPlayerSkin.get(entity.getUUID()));
    }

    private Entity ownerMob(NarutoClone entity) {
        var level = Minecraft.getInstance().level;
        Entity owner = level == null ? null : level.getEntity(entity.ownerId());
        return owner != null && !(owner instanceof Player) && !(owner instanceof NarutoClone) ? owner : null;
    }

    @Override
    public void render(NarutoClone entity, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        model = ownerMob(entity) == null && skin(entity).model() == PlayerSkin.Model.SLIM ? slim : wide;
        com.starkinhon.battlegroundsmod.client.compat.CpmCompat.Bound cpm = com.starkinhon.battlegroundsmod.client.compat.CpmCompat.bind(model,
                cpmPlayer(entity), skin(entity).texture(), buffers, RenderType::entityCutoutNoCull);
        cpmTexture = cpm == null ? null : cpm.texture();
        try {
            super.render(entity, yaw, partial, pose, buffers, light);
        } finally {
            cpmTexture = null;
            if (cpm != null) {
                cpm.end();
            }
        }
    }

    // whose CPM model the clone wears: the player who made it (a mob Naruto's clone keeps the mob's texture)
    // (the player must be in sight: CPM reads its animation state from the entity; otherwise the vanilla skin)
    private net.minecraft.world.entity.player.Player cpmPlayer(NarutoClone entity) {
        var level = Minecraft.getInstance().level;
        if (!com.starkinhon.battlegroundsmod.client.compat.CpmCompat.loaded() || level == null || ownerMob(entity) != null) {
            return null;
        }
        return entity.owner().map(level::getPlayerByUUID).orElse(null);
    }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public ResourceLocation getTextureLocation(NarutoClone entity) {
        if (cpmTexture != null) {
            return cpmTexture;
        }
        Entity mob = ownerMob(entity);
        if (mob != null) {
            var renderer = (net.minecraft.client.renderer.entity.EntityRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob);
            return renderer.getTextureLocation(mob);
        }
        return skin(entity).texture();
    }
}
