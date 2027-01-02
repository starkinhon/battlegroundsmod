// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.starkinhon.battlegroundsmod.challenge.ChallengeArenas;
import com.starkinhon.battlegroundsmod.client.fx.gg.GgFx;
import com.starkinhon.battlegroundsmod.client.fx.jw.JwDominio;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.world.NamekWorld;
import com.starkinhon.battlegroundsmod.power.powers.opm.OpmShape;

import java.lang.ref.WeakReference;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;

// The arenas whose sky is alive (Stark 2026-12-30: "em vez de fzr com bloco, vc poderia só fzr no céu"): Jupiter over Io
// (Saitama), the worlds round Beerus's planet and, since the same day, the sky of each of the others' scene in the anime or the
// manga ("pegar como estava o cenário nos animes mangá e meter"; tools/arenas/ceus.py). It takes the place of the game's own sky, so it is the first thing in the
// picture: every attack that paints the sky is drawn later and covers it. Six faces, no texture.
public final class ArenaSky {
    private static final float[][] BOX = {
            {-1, -1, -1, 1, -1, -1, 1, 1, -1, -1, 1, -1}, {-1, -1, 1, -1, 1, 1, 1, 1, 1, 1, -1, 1},
            {-1, -1, -1, -1, 1, -1, -1, 1, 1, -1, -1, 1}, {1, -1, -1, 1, -1, 1, 1, 1, 1, 1, 1, -1},
            {-1, 1, -1, 1, 1, -1, 1, 1, 1, -1, 1, 1}, {-1, -1, -1, -1, -1, 1, 1, -1, 1, 1, -1, -1}};

    // Saitama's Serious Sneeze aimed at Jupiter: it gets there a little after leaving his face, tears the gas off as in the manga
    // (chapter 168), and the planet stays like that for a good while; leaving the arena brings it back whole.
    private static final double REACH = .9 * 20, TORN = 180 * 20, HEAL = 14 * 20;
    private static double hit = -1;
    // the visit it happened in: going out and back in makes another level
    private static WeakReference<ClientLevel> visit = new WeakReference<>(null);

    private ArenaSky() {
    }

    // now: ScreenFx.now(), in ticks, when the wind leaves; from and aim: where it leaves and which way it blows.
    public static void sneeze(Vec3 from, Vec3 aim, double now) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !ChallengeArenas.isArena(level.dimension()) || !"saitama".equals(ChallengeArenas.arenaAt(from.x, from.z))
                || aim.z > -.6 * Math.hypot(aim.x, aim.z)) {
            return;
        }
        double t = now - hit;
        if (hit < 0 || t > TORN || t < 0) {
            hit = now + REACH;
            visit = new WeakReference<>(level);
        }
    }

    private static void jupiter(ShaderInstance sh) {
        double t = hit < 0 ? 0 : ScreenFx.now() - hit;
        if (t > TORN + HEAL) {
            hit = -1;
        }
        if (hit < 0 || t <= 0) {
            sh.safeGetUniform("Sneeze").set(0f, 0f);
            return;
        }
        double closes = 1 - OpmShape.smooth((t - TORN) / HEAL);
        sh.safeGetUniform("Sneeze").set((float) (t / 20), (float) ((1 - Math.exp(-t / 20 * 2.4)) * closes));
    }

    private static ShaderInstance shader(Camera camera) {
        Vec3 at = camera.getPosition();
        String arena = ChallengeArenas.arenaAt(at.x, at.z);
        return "saitama".equals(arena) ? FxShaders.ioSky : "bills".equals(arena) ? FxShaders.billsSky : FxShaders.arenaSkies.get(arena);
    }

    // The dear ones are drawn first in a picture SMALLER times smaller, and the shader takes from it every pixel it can (between()
    // in the .fsh). Beerus's cost 3 ms a frame on an RTX 5060 without this (2026-12-30).
    private static final int SMALLER = 3;
    private static TextureTarget small;

    private static void small(ShaderInstance sh, float r, float g, float b, float veil) {
        sh.setSampler("Small", null);
        sh.safeGetUniform("SmallSize").set(0f, 0f);
        if (veil >= 1) {
            return;
        }
        // whatever is being drawn into (the game's picture, a panorama's, Iris's) goes back as it was
        int into = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] view = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, view);
        int w = Math.max(1, view[2] / SMALLER), h = Math.max(1, view[3] / SMALLER);
        if (small == null) {
            small = new TextureTarget(w, h, false, Minecraft.ON_OSX);
            small.setFilterMode(GL11.GL_LINEAR);
        } else if (small.width != w || small.height != h) {
            small.resize(w, h, Minecraft.ON_OSX);
            small.setFilterMode(GL11.GL_LINEAR);
        }
        try {
            small.bindWrite(true);
            sh.safeGetUniform("Veil").set(r, g, b, 0f);
            box(sh);
        } finally {
            GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, into);
            GlStateManager._viewport(view[0], view[1], view[2], view[3]);
        }
        sh.safeGetUniform("Veil").set(r, g, b, veil);
        sh.setSampler("Small", small.getColorTextureId());
        sh.safeGetUniform("SmallSize").set((float) w, (float) h);
        sh.safeGetUniform("Picture").set((float) view[2], (float) view[3]);
    }

    private static void box(ShaderInstance sh) {
        RenderSystem.setShader(() -> sh);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        for (float[] f : BOX) {
            for (int i = 0; i < 12; i += 3) {
                b.addVertex(f[i] * 50, f[i + 1] * 50, f[i + 2] * 50);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
    }

    // Draws it when the camera is in one of those arenas or on Namek (its sky is the one of the preview, 2026-12-31); false: the
    // game's own sky.
    public static boolean render(ClientLevel level, float ticks, Matrix4f view, Camera camera, Matrix4f projection) {
        boolean namek = level.dimension() == NamekWorld.LEVEL;
        ShaderInstance sh = namek ? FxShaders.arenaSkies.get("namek") : ChallengeArenas.isArena(level.dimension()) ? shader(camera) : null;
        if (sh == null || sh != FxShaders.ioSky || visit.get() != level) {
            hit = -1;
        }
        if (sh == null) {
            return false;
        }
        if (sh == FxShaders.ioSky) {
            jupiter(sh);
        }
        sh.safeGetUniform("Sun").set(0f, 0f, 0f, 0f);
        // an attack is taking the sky: this one goes out into the plain colour the game's sky would have, night and all
        // (ClientLevelSkyMixin), and nothing of it shows through what the attack paints
        float storm = GgFx.storm(), veil = Math.max(Math.max(GgFx.night(), JwDominio.dark()), Math.max(storm, UltCena.tomaCeu()));
        Vec3 plain = level.getSkyColor(camera.getPosition(), ticks - (int) ticks).lerp(new Vec3(.17, .02, .035), storm);
        // Namek falling apart under Freeza
        float doom = FzFx.doomSky();
        if (doom > 0) {
            plain = plain.lerp(new Vec3(.46, .09, .06), doom);
            veil = Math.max(veil, doom);
        }
        draw(sh, ticks, view, projection, plain, Math.min(1, veil), 1);
        return true;
    }

    // The painted skies of the preview over the game's own, in the biomes that have one: by day, going out with the sun, the rain and
    // the way to the next biome (alpha), so nights and sunsets stay as they are. Called right after the game's sky.
    static void over(String sky, float ticks, Matrix4f view, Matrix4f projection, float alpha) {
        ShaderInstance sh = FxShaders.arenaSkies.get(sky);
        float taken = Math.max(Math.max(GgFx.night(), JwDominio.dark()), Math.max(GgFx.storm(), UltCena.tomaCeu()));
        alpha *= 1 - Math.min(1, taken);
        if (sh != null && alpha > .004f) {
            // its sun is the game's, not a second one (tools/arenas/ceus.py, FOLLOW)
            float a = Minecraft.getInstance().level.getSunAngle(ticks - (int) ticks);
            sh.safeGetUniform("Sun").set((float) -Math.sin(a), (float) Math.cos(a), 0f, 1f);
            draw(sh, ticks, view, projection, Vec3.ZERO, 0, alpha);
        }
    }

    private static void draw(ShaderInstance sh, float ticks, Matrix4f view, Matrix4f projection, Vec3 plain, float veil, float alpha) {
        sh.safeGetUniform("Veil").set((float) plain.x, (float) plain.y, (float) plain.z, veil);
        sh.safeGetUniform("Time").set((ticks % 1_728_000) / 20f);
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.set(view);
        RenderSystem.applyModelViewMatrix();
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(projection, RenderSystem.getVertexSorting());
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.disableBlend();
        try {
            if (sh != FxShaders.ioSky) {
                small(sh, (float) plain.x, (float) plain.y, (float) plain.z, veil);
            }
            if (alpha < 1) {
                RenderSystem.enableBlend();
                GL14.glBlendColor(0, 0, 0, alpha);
                RenderSystem.blendFunc(GlStateManager.SourceFactor.CONSTANT_ALPHA, GlStateManager.DestFactor.ONE_MINUS_CONSTANT_ALPHA);
            }
            box(sh);
        } finally {
            if (alpha < 1) {
                RenderSystem.defaultBlendFunc();
                RenderSystem.disableBlend();
            }
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.restoreProjectionMatrix();
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
    }
}
