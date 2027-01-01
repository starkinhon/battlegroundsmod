// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL33;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;

// Screen passes, done by hand like the big effect mods do: copy the frame into our own texture, then draw one
// full-screen quad back onto it with a shader that reads the copy. Also owns the glow layer and its bloom.
public final class FxPost {
    private static final int GL_READ_FRAMEBUFFER = 36008;
    private static final int GL_DRAW_FRAMEBUFFER = 36009;
    private static final int GL_COLOR_BUFFER_BIT = 16384;
    private static final int GL_NEAREST = 9728;
    private static final int GL_LINEAR = 9729;
    private static final int BLOOM_LEVELS = 5;

    private static TextureTarget scene;
    private static TextureTarget glow;
    private static TextureTarget foto;
    private static TextureTarget bleachGlow;
    private static TextureTarget auraMask;
    private static TextureTarget kaioMask;
    private static final TextureTarget[] BLOOM = new TextureTarget[BLOOM_LEVELS];
    private static boolean depthThisFrame;

    private FxPost() {
    }

    private static RenderTarget main() {
        return Minecraft.getInstance().getMainRenderTarget();
    }

    private static TextureTarget fit(TextureTarget target, int width, int height, boolean depth) {
        if (target == null) {
            target = new TextureTarget(width, height, depth, Minecraft.ON_OSX);
            target.setFilterMode(GL_LINEAR);
        } else if (target.width != width || target.height != height) {
            target.resize(width, height, Minecraft.ON_OSX);
            target.setFilterMode(GL_LINEAR);
        }
        return target;
    }

    // Called once per frame before anything reads the scene depth.
    public static void newFrame() {
        depthThisFrame = false;
    }

    // Keeps this frame's depth (the hand and GUI clear it later) and colors.
    public static void captureScene() {
        RenderTarget main = main();
        scene = fit(scene, main.width, main.height, true);
        scene.copyDepthFrom(main);
        copyColor();
        depthThisFrame = true;
    }

    // The scene's depth again, now with what was drawn since (what paints the ground must not paint over whoever stands on it).
    public static void refreshDepth() {
        if (depthThisFrame && scene != null) {
            scene.copyDepthFrom(main());
            main().bindWrite(false);
        }
    }

    // Texture of this frame's scene depth, or 0 when there is none (shader packs, or nothing captured yet).
    public static int sceneDepth() {
        return depthThisFrame && scene != null ? scene.getDepthTextureId() : 0;
    }

    // The world as it was when this frame's effects began (UltCena repaints it).
    public static int sceneColor() {
        return depthThisFrame && scene != null ? scene.getColorTextureId() : 0;
    }

    // The picture as it is right now, at half its size, kept until the next one is taken (the mirror of Kyoka Suigetsu).
    public static int fotografa() {
        RenderTarget main = main();
        int w = Math.max(1, main.width / 2), h = Math.max(1, main.height / 2);
        foto = fit(foto, w, h, false);
        GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, foto.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, w, h, GL_COLOR_BUFFER_BIT, org.lwjgl.opengl.GL11.GL_LINEAR);
        main.bindWrite(false);
        return foto.getColorTextureId();
    }

    private static void copyColor() {
        RenderTarget main = main();
        scene = fit(scene, main.width, main.height, true);
        GlStateManager._glBindFramebuffer(GL_READ_FRAMEBUFFER, main.frameBufferId);
        GlStateManager._glBindFramebuffer(GL_DRAW_FRAMEBUFFER, scene.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, main.width, main.height, 0, 0, scene.width, scene.height, GL_COLOR_BUFFER_BIT, GL_NEAREST);
        main.bindWrite(false);
    }

    public static void beginPasses() {
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
    }

    public static void endPasses() {
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        main().bindWrite(true);
    }

    // One screen pass: the shader reads the frame as it is now (DiffuseSampler) and the scene depth (DepthSampler).
    // Call between beginPasses and endPasses.
    public static void pass(ShaderInstance shader) {
        pass(shader, null);
    }

    // onde: the piece of the screen it can change (0 to 1: left, bottom, right, top); null = all of it.
    static void pass(ShaderInstance shader, float[] onde) {
        copyColor();
        shader.setSampler("DiffuseSampler", scene.getColorTextureId());
        int depth = sceneDepth();
        shader.setSampler("DepthSampler", depth > 0 ? depth : scene.getColorTextureId());
        RenderTarget main = main();
        main.bindWrite(false);
        if (onde != null) {
            int x = (int) Math.floor(onde[0] * main.width), y = (int) Math.floor(onde[1] * main.height);
            RenderSystem.enableScissor(x, y, Math.max(1, (int) Math.ceil(onde[2] * main.width) - x), Math.max(1, (int) Math.ceil(onde[3] * main.height) - y));
        }
        fullScreen(shader);
        if (onde != null) {
            RenderSystem.disableScissor();
        }
    }

    private static void fullScreen(ShaderInstance shader) {
        RenderSystem.setShader(() -> shader);
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        builder.addVertex(0, 0, 0);
        builder.addVertex(1, 0, 0);
        builder.addVertex(1, 1, 0);
        builder.addVertex(0, 1, 0);
        BufferUploader.drawWithShader(builder.buildOrThrow());
    }

    // The glow layer: an empty picture with the scene's depth, so glows still hide behind walls. Everything
    // additive draws into it, then endGlow blurs it and adds it onto the frame.
    private static int glowDrawn;

    static void beginGlow() {
        RenderTarget main = main();
        glow = fit(glow, main.width, main.height, true);
        glow.setClearColor(0, 0, 0, 0);
        glow.clear(Minecraft.ON_OSX);
        glow.copyDepthFrom(main);
        glow.bindWrite(false);
        if (glowDrawn == 0) {
            glowDrawn = GL15.glGenQueries();
        }
        GL15.glBeginQuery(GL33.GL_ANY_SAMPLES_PASSED, glowDrawn);
    }

    // The aura mask, at half size (the outline only needs its shape): cleared, with the scene's depth so bodies behind
    // walls stay hidden. Draw the bodies, then endAuraMask.
    static void beginAuraMask() {
        RenderTarget main = main();
        auraMask = fit(auraMask, Math.max(1, main.width / 2), Math.max(1, main.height / 2), true);
        auraMask.setClearColor(0, 0, 0, 0);
        auraMask.clear(Minecraft.ON_OSX);
        auraMask.copyDepthFrom(main);
        auraMask.bindWrite(true);
    }

    static void endAuraMask() {
        main().bindWrite(true);
    }

    // The Kaioken outline's mask (GokuFx), at full size: the border is only a few pixels wide. Cleared, with the scene's
    // depth so bodies behind walls stay hidden. Draw the bodies, then endKaioMask, then kaioOutline.
    static void beginKaioMask() {
        RenderTarget main = main();
        kaioMask = fit(kaioMask, main.width, main.height, true);
        kaioMask.setClearColor(0, 0, 0, 0);
        kaioMask.clear(Minecraft.ON_OSX);
        kaioMask.copyDepthFrom(main);
        kaioMask.bindWrite(true);
    }

    static void endKaioMask() {
        main().bindWrite(true);
    }

    // The outline over the frame as it is now, read from the mask.
    // The same round one body so far away, going with it into the smoke of somebody else's attack.
    static void kaioOutline(ShaderInstance shader, int id, double longe) {
        Mescla.contorno(id, longe, () -> kaioOutline(shader));
    }

    static void kaioOutline(ShaderInstance shader) {
        if (kaioMask == null) {
            return;
        }
        beginPasses();
        shader.setSampler("MaskSampler", kaioMask.getColorTextureId());
        shader.safeGetUniform("Screen").set((float) main().width, (float) main().height);
        pass(shader);
        endPasses();
    }

    // The outline read from the mask, added into the glow layer (call between beginGlow and endGlow).
    static void auraOutline(ShaderInstance shader) {
        if (auraMask == null) {
            return;
        }
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        shader.setSampler("MaskSampler", auraMask.getColorTextureId());
        shader.safeGetUniform("ScreenSize").set((float) main().width, (float) main().height);
        fullScreen(shader);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        glow.bindWrite(false);
    }

    static void endGlow(boolean bloom) {
        RenderTarget main = main();
        beginPasses();
        TextureTarget source = glow;
        // Nothing glowing on the screen this frame: the card skips the bloom by itself (it only ever adds light).
        GL15.glEndQuery(GL33.GL_ANY_SAMPLES_PASSED);
        GL30.glBeginConditionalRender(glowDrawn, GL30.GL_QUERY_WAIT);
        if (bloom) {
            for (int i = 0; i < BLOOM_LEVELS; i++) {
                BLOOM[i] = fit(BLOOM[i], Math.max(1, main.width >> (i + 1)), Math.max(1, main.height >> (i + 1)), false);
                BLOOM[i].bindWrite(true);
                FxShaders.bloomDown.setSampler("DiffuseSampler", source.getColorTextureId());
                FxShaders.bloomDown.safeGetUniform("Texel").set(1f / source.width, 1f / source.height);
                FxShaders.bloomDown.safeGetUniform("Threshold").set(0f);
                fullScreen(FxShaders.bloomDown);
                source = BLOOM[i];
            }
            RenderSystem.enableBlend();
            RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
            for (int i = BLOOM_LEVELS - 1; i > 0; i--) {
                BLOOM[i - 1].bindWrite(true);
                FxShaders.bloomUp.setSampler("DiffuseSampler", BLOOM[i].getColorTextureId());
                FxShaders.bloomUp.safeGetUniform("Texel").set(1f / BLOOM[i].width, 1f / BLOOM[i].height);
                fullScreen(FxShaders.bloomUp);
            }
        }
        main.bindWrite(true);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        FxShaders.bloomComp.setSampler("DiffuseSampler", glow.getColorTextureId());
        FxShaders.bloomComp.setSampler("BloomSampler", bloom ? BLOOM[0].getColorTextureId() : glow.getColorTextureId());
        FxShaders.bloomComp.safeGetUniform("Intensity").set(bloom ? 1.1f : 0f);
        fullScreen(FxShaders.bloomComp);
        GL30.glEndConditionalRender();
        endPasses();
    }

    // Bleach (Rukia, Byakuya): its glowing pieces go into a layer of their own and only their halo is added, the way the
    // approved pages do it (forja/bleach/lib.js renderGlow + GLOWADD). The shared layer above also adds the sharp light
    // itself, which on these pieces doubled them into white blobs and sparkles.
    public static boolean beginBleachGlow() {
        if (FxShaders.bleachComp == null) {
            return false;
        }
        RenderTarget main = main();
        bleachGlow = fit(bleachGlow, main.width, main.height, true);
        bleachGlow.setClearColor(0, 0, 0, 0);
        bleachGlow.clear(Minecraft.ON_OSX);
        bleachGlow.copyDepthFrom(main);
        bleachGlow.bindWrite(false);
        return true;
    }

    public static void endBleachGlow() {
        RenderTarget main = main();
        beginPasses();
        TextureTarget source = bleachGlow;
        for (int i = 0; i < BLOOM_LEVELS; i++) {
            BLOOM[i] = fit(BLOOM[i], Math.max(1, main.width >> (i + 1)), Math.max(1, main.height >> (i + 1)), false);
            BLOOM[i].bindWrite(true);
            FxShaders.bloomDown.setSampler("DiffuseSampler", source.getColorTextureId());
            FxShaders.bloomDown.safeGetUniform("Texel").set(1f / source.width, 1f / source.height);
            FxShaders.bloomDown.safeGetUniform("Threshold").set(0f);
            fullScreen(FxShaders.bloomDown);
            source = BLOOM[i];
        }
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        for (int i = BLOOM_LEVELS - 1; i > 0; i--) {
            BLOOM[i - 1].bindWrite(true);
            FxShaders.bloomUp.setSampler("DiffuseSampler", BLOOM[i].getColorTextureId());
            FxShaders.bloomUp.safeGetUniform("Texel").set(1f / BLOOM[i].width, 1f / BLOOM[i].height);
            fullScreen(FxShaders.bloomUp);
        }
        main.bindWrite(true);
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE);
        FxShaders.bleachComp.setSampler("DiffuseSampler", bleachGlow.getColorTextureId());
        FxShaders.bleachComp.setSampler("BloomSampler", BLOOM[0].getColorTextureId());
        FxShaders.bleachComp.safeGetUniform("Intensity").set(0.6f);
        fullScreen(FxShaders.bleachComp);
        endPasses();
    }
}
