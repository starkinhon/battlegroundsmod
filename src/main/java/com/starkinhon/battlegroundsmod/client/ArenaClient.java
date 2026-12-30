// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.challenge.ArenaTemplate;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;
import com.starkinhon.battlegroundsmod.client.fx.ArenaSky;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

// The challenge arenas on the client (the web preview is the reference, JOGO = PRÉVIA): no clouds crossing the scenery,
// and each arena's own fog distance (arenas.json "neblina"; the colours come from its biome).
public final class ArenaClient {
    // tools/arenas/mesher.py brightness() for each light level, as the page shows it (multiplied in linear light), undone from what the game's Brightness at its default (50%)
    // adds afterwards, so the arena looks like its preview there; the option still makes it lighter or darker.
    private static final float[] LIGHT = new float[16];

    static {
        for (int i = 0; i < 16; i++) {
            float l = i / 15f, want = (float) Math.pow(.06 + .94 * Math.pow(l / (4 - 3 * l), .55), 1 / 2.2), low = 0, high = 1;
            for (int k = 0; k < 20; k++) {
                float x = (low + high) / 2, seen = x + .5f * (1 - (float) Math.pow(1 - x, 4) - x);
                if (seen < want) {
                    low = x;
                } else {
                    high = x;
                }
            }
            LIGHT[i] = high;
        }
    }

    private ArenaClient() {
    }

    // Whether the camera is in a night arena that keeps its preview's sky and light (ArenaTemplate.Meta.clara).
    public static boolean clear() {
        return clearMeta() != null;
    }

    private static ArenaTemplate.Meta clearMeta() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !mc.level.dimension().equals(ChallengeArenas.ARENAS_NIGHT)
                && !mc.level.dimension().equals(ChallengeArenas.ARENAS_CAVE)) {
            return null;
        }
        Vec3 at = mc.gameRenderer.getMainCamera().getPosition();
        ArenaTemplate.Meta meta = ArenaTemplate.meta(ChallengeArenas.arenaAt(at.x, at.z));
        return meta != null && meta.clara() ? meta : null;
    }

    public static void onRegisterEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "arena"),
                new DimensionSpecialEffects(Float.NaN, true, DimensionSpecialEffects.SkyType.NORMAL, false, false) {
                    @Override
                    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
                        if (clear()) {
                            return color;
                        }
                        return color.multiply(brightness * 0.94f + 0.06f, brightness * 0.94f + 0.06f, brightness * 0.91f + 0.09f);
                    }

                    @Override
                    public boolean renderSky(ClientLevel level, int ticks, float partial, Matrix4f view, Camera camera,
                            Matrix4f projection, boolean foggy, Runnable setupFog) {
                        // a cave: only the fog's color behind it, no moon nor stars
                        ArenaTemplate.Meta meta = clearMeta();
                        return meta != null && meta.fechada() || ArenaSky.render(level, ticks + partial, view, camera, projection);
                    }

                    @Override
                    public void adjustLightmapColors(ClientLevel level, float partial, float skyDarken, float flicker, float skyLight,
                            int block, int sky, Vector3f colors) {
                        ArenaTemplate.Meta meta = clearMeta();
                        if (meta != null) {
                            // the preview: moonlight of 4, whatever burns over it
                            float light = LIGHT[Math.max(block, Math.max(0, sky - 11))];
                            float[] tint = meta.luz();
                            if (tint == null || block >= 15) {
                                colors.set(light, light, light);
                            } else {
                                // the page multiplies it in linear light
                                colors.set(light * (float) Math.pow(tint[0], 1 / 2.2), light * (float) Math.pow(tint[1], 1 / 2.2),
                                        light * (float) Math.pow(tint[2], 1 / 2.2));
                            }
                        }
                    }

                    @Override
                    public boolean isFoggyAt(int x, int y) {
                        return false;
                    }
                });
    }

    public static void onFog(ViewportEvent.RenderFog event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !ChallengeArenas.isArena(mc.level.dimension()) || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        Vec3 at = event.getCamera().getPosition();
        ArenaTemplate.Meta meta = ArenaTemplate.meta(ChallengeArenas.arenaAt(at.x, at.z));
        if (meta == null || meta.neblina() == null || meta.neblina().length < 2) {
            return;
        }
        float far = Math.min(meta.neblina()[1], event.getFarPlaneDistance());
        float near = Math.min(meta.neblina()[0], far * 0.75f);
        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.setCanceled(true);
    }
}
