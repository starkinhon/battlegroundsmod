// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import com.starkinhon.battlegroundsmod.world.ModWorldgen;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

// The skies and the haze of the biomes made anew (Stark 2026-12-31, the preview "biomas"; tools/mundo/ceus): by day, each biome's
// painted sky and the distance and the colour its land melts into. By night the air of each biome stays as its own class makes it.
// The Dragon Ball lands' other skies are in DragonWind.
public final class LandSkies {
    // near, far: the haze in blocks; near 0: the distance stays as the biome's own class has it (the Mar da Névoa's mist opens and
    // closes, the Norte's comes with the blizzard). wet: the sky stays under the rain, which never stops there. still: its sun is
    // painted low and stays there, it does not go with the game's.
    private static final class Land {
        final String sky;
        final ResourceKey<Biome> biome;
        final float r, g, b, near, far;
        final boolean wet, still;
        float now, last;

        Land(String sky, ResourceKey<Biome> biome, int haze, float near, float far, boolean wet) {
            this.sky = sky;
            this.biome = biome;
            r = (haze >> 16 & 255) / 255f;
            g = (haze >> 8 & 255) / 255f;
            b = (haze & 255) / 255f;
            this.near = near;
            this.far = far;
            this.wet = wet;
            still = sky.equals("shibuya") || sky.equals("kyoto") || sky.equals("myoboku");
        }
    }

    private static final Land[] LANDS = {
            new Land("folha", ModWorldgen.FLORESTA_DA_FOLHA, 0xa8dfdf, 150, 430, false),
            new Land("morte", ModWorldgen.FLORESTA_DA_MORTE, 0x45563f, 40, 230, false),
            new Land("vale", ModWorldgen.VALE_DO_FIM, 0xaed9ed, 160, 460, false),
            new Land("chuva", ModWorldgen.VILA_DA_CHUVA, 0x6b6e82, 50, 300, true),
            new Land("myoboku", ModWorldgen.MONTE_MYOBOKU, 0xc7e680, 110, 400, false),
            new Land("nevoa", ModWorldgen.MAR_DA_NEVOA, 0x709191, 0, 0, false),
            new Land("vento", ModWorldgen.DESERTO_DO_VENTO, 0xf0d69e, 150, 430, false),
            new Land("templos", ModWorldgen.TEMPLOS_ANTIGOS, 0xe9d8d2, 90, 400, false),
            new Land("kyoto", ModWorldgen.OUTONO_DE_KYOTO, 0xedd3b4, 130, 430, false),
            new Land("aldeia", ModWorldgen.ALDEIA_AMALDICOADA, 0x8a9184, 60, 330, false),
            new Land("dagon", ModWorldgen.MAR_DE_DAGON, 0xbfe8ee, 170, 460, false),
            new Land("jogo", ModWorldgen.TERRAS_DO_JOGO, 0x7a3f2a, 90, 380, false),
            new Land("hanami", ModWorldgen.FLORESTA_DE_HANAMI, 0xd2ecc4, 110, 400, false),
            new Land("negra", ModWorldgen.FLORESTA_NEGRA, 0x4c3f60, 45, 330, false),
            new Land("shibuya", ModWorldgen.SHIBUYA, 0xc39aa6, 120, 430, false),
            new Land("colonia", ModWorldgen.COLONIA_DO_JOGO_DO_ABATE, 0x6f627c, 70, 360, false),
            new Land("norte", ModWorldgen.NORTE_GELADO, 0xd6e6f2, 0, 0, false),
            new Land("picos", ModWorldgen.PICOS_DO_DRAGAO, 0xe2ecd9, 150, 520, false)};

    private LandSkies() {
    }

    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        boolean here = mc.level != null && mc.player != null && mc.level.dimension() == Level.OVERWORLD;
        if (here && mc.isPaused()) {
            return;
        }
        for (Land l : LANDS) {
            l.last = l.now;
            l.now = here ? Mth.clamp(l.now + (BiomeAura.in("ceu_" + l.sky, b -> b.is(l.biome)) ? .012f : -.015f), 0, 1) : 0;
        }
    }

    // How much of it shows: by day, going out with the sun, the rain and the way to the next biome.
    private static float shown(ClientLevel level, Land l, float partial) {
        float k = Mth.lerp(partial, l.last, l.now);
        if (k <= 0) {
            return 0;
        }
        float day = Mth.clamp(Mth.cos(level.getSunAngle(partial)) * 2.5f - .1f, 0, 1);
        return k * day * (l.wet ? 1 : 1 - level.getRainLevel(partial));
    }

    public static void onRenderLevel(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY || level == null || level.dimension() != Level.OVERWORLD) {
            return;
        }
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        for (Land l : LANDS) {
            float k = shown(level, l, partial);
            if (k > 0) {
                ArenaSky.over(l.sky, event.getRenderTick() + partial, event.getModelViewMatrix(), event.getProjectionMatrix(), k);
            }
        }
    }

    // How much of the sky is a painted one, here or over the Dragon Ball lands (0 to 1).
    public static float painted() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.level.dimension() != Level.OVERWORLD) {
            return 0;
        }
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false), k = DragonWind.painted(mc, partial);
        for (Land l : LANDS) {
            k += shown(mc.level, l, partial);
        }
        return Math.min(1, k);
    }

    // How much of the game's own sun is left under them: the painted sky has the sun, and the game's square came through it (Stark
    // 2027-01-02: "2 sols"). It comes back as the painted one goes out; where the painted sun stays low in its own place, only at the very end.
    public static float gameSun() {
        Minecraft mc = Minecraft.getInstance();
        float hidden = painted() * 3;
        if (hidden > 0) {
            float partial = mc.getTimer().getGameTimeDeltaPartialTick(false);
            for (Land l : LANDS) {
                hidden += l.still ? shown(mc.level, l, partial) * 5 : 0;
            }
        }
        return 1 - Math.min(1, hidden);
    }

    private static boolean dry() {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getFluidInCamera() == FogType.NONE;
    }

    // After the biomes' own (the order they are registered in), before the attacks'.
    public static void onFogColor(ViewportEvent.ComputeFogColor event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !dry()) {
            return;
        }
        for (Land l : LANDS) {
            float k = shown(level, l, (float) event.getPartialTick());
            if (k > 0) {
                event.setRed(Mth.lerp(k, event.getRed(), l.r));
                event.setGreen(Mth.lerp(k, event.getGreen(), l.g));
                event.setBlue(Mth.lerp(k, event.getBlue(), l.b));
            }
        }
    }

    public static void onFog(ViewportEvent.RenderFog event) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || event.getMode() != FogRenderer.FogMode.FOG_TERRAIN || !dry()) {
            return;
        }
        // where the land ends for this player: the haze has to be whole there
        float end = Minecraft.getInstance().options.getEffectiveRenderDistance() * 16;
        for (Land l : LANDS) {
            float k = l.near > 0 ? shown(level, l, (float) event.getPartialTick()) : 0;
            if (k > 0) {
                event.setNearPlaneDistance(Mth.lerp(k, event.getNearPlaneDistance(), Math.min(l.near, end * .6f)));
                event.setFarPlaneDistance(Mth.lerp(k, event.getFarPlaneDistance(), Math.min(l.far, end)));
                event.setCanceled(true);
            }
        }
    }
}
