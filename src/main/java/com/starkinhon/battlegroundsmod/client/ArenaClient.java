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
            float l = i / 15f;
            LIGHT[i] = under((float) Math.pow(.06 + .94 * Math.pow(l / (4 - 3 * l), .55), 1 / 2.2));
        }
    }

    private ArenaClient() {
    }

    // What the game makes of a light after the hook (brightness at the middle of its slider), and the light that ends up as one wanted.
    private static float seen(float x) {
        float y = (1 - x) * (1 - x);
        return x + .5f * (1 - y * y - x);
    }

    private static float under(float want) {
        float low = 0, high = 1;
        for (int k = 0; k < 14; k++) {
            float x = (low + high) / 2;
            if (seen(x) < want) {
                low = x;
            } else {
                high = x;
            }
        }
        return high;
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

    // The colour a day arena's sky leaves on the ground (arenas.json "luz"): the red moon's over Madara's desert, the storm's...
    private static float[] dayTint(ClientLevel level) {
        if (!ChallengeArenas.isArena(level.dimension())) {
            return null;
        }
        Vec3 at = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        ArenaTemplate.Meta meta = ArenaTemplate.meta(ChallengeArenas.arenaAt(at.x, at.z));
        return meta != null && !meta.clara() ? meta.luz() : null;
    }

    private static float linear(float tint) {
        return (float) Math.pow(tint, 1 / 2.2);
    }

    public static void onRegisterEffects(RegisterDimensionSpecialEffectsEvent event) {
        // Namek: its own painted sky, clouds and all (dimension_type/namek.json)
        event.register(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "namek"),
                new DimensionSpecialEffects(Float.NaN, true, DimensionSpecialEffects.SkyType.NORMAL, false, false) {
                    @Override
                    public Vec3 getBrightnessDependentFogColor(Vec3 color, float brightness) {
                        return color;
                    }

                    @Override
                    public boolean renderSky(ClientLevel level, int ticks, float partial, Matrix4f view, Camera camera,
                            Matrix4f projection, boolean foggy, Runnable setupFog) {
                        return ArenaSky.render(level, ticks + partial, view, camera, projection);
                    }

                    @Override
                    public boolean isFoggyAt(int x, int y) {
                        return false;
                    }
                });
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
                            float light = LIGHT[Math.max(meta.luzMinima(), Math.max(block, sky - 11))];
                            float[] tint = meta.luz();
                            if (tint == null || block >= 15) {
                                colors.set(light, light, light);
                            } else {
                                // the page multiplies it in linear light
                                colors.set(light * linear(tint[0]), light * linear(tint[1]), light * linear(tint[2]));
                            }
                            return;
                        }
                        float[] tint = block >= 15 ? null : dayTint(level);
                        if (tint != null) {
                            colors.set(under(seen(Math.min(1, colors.x)) * linear(tint[0])), under(seen(Math.min(1, colors.y)) * linear(tint[1])),
                                    under(seen(Math.min(1, colors.z)) * linear(tint[2])));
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
        float plane = event.getFarPlaneDistance(), far = meta.neblina()[1], near = meta.neblina()[0];
        if (far > plane) {
            // The last chunks fade, but only so far: gone whole into one colour, the towers and hills at the end of the view stand
            // as flat cut-outs in front of a sky that has its own drawing (ArenaSky).
            far = plane * 1.12f;
            near = Math.min(near, plane * .82f);
        }
        event.setNearPlaneDistance(near);
        event.setFarPlaneDistance(far);
        event.setCanceled(true);
    }
}
