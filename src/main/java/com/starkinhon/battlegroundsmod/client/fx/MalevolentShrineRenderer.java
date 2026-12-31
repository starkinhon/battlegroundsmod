// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.hs.HsWood;
import com.starkinhon.battlegroundsmod.domain.MalevolentShrine;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The Malevolent Shrine placed in the world (ShrineModel, 1 unit = 1 block, mouth toward the entity's front). The
// entities only say where they are; FxWorld draws them with the other sculpted models.
public class MalevolentShrineRenderer extends EntityRenderer<MalevolentShrine> {
    private record Place(Vec3 at, float yaw) {
    }

    private static final List<Place> SEEN = new ArrayList<>();

    public MalevolentShrineRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0f;
        ShrineModel.warm();
    }

    static boolean active() {
        return !SEEN.isEmpty() || GauntletFx.shrine() != null;
    }

    static void flush(Vec3 camera) {
        GauntletFx.Shrine up = GauntletFx.shrine();
        if (up != null) {
            SEEN.add(new Place(up.at(), up.yaw()));
        }
        for (Place p : SEEN) {
            Vec3 o = p.at.subtract(camera);
            ShrineModel.world(new Matrix4f().translation((float) o.x, (float) o.y, (float) o.z).rotateY(-p.yaw * Mth.DEG_TO_RAD), new Vector3f(),
                    HsWood.bright(p.at.add(0, 26, 0)));
        }
        SEEN.clear();
    }

    @Override
    public void render(MalevolentShrine shrine, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (SEEN.size() > 64) {
            // nothing has drawn them for a while
            SEEN.clear();
        }
        SEEN.add(new Place(shrine.getPosition(partialTick), shrine.getYRot()));
        super.render(shrine, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(MalevolentShrine shrine) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
