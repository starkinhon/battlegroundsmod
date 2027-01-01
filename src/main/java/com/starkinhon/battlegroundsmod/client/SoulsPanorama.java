// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.mojang.logging.LogUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

import org.lwjgl.stb.STBImage;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.slf4j.Logger;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

// The title screen background drawn from our own biomes (Stark, 2026-11-22): one panorama drawn by lot each time
// the game opens, out of assets/soulsbattlegrounds/textures/gui/title/souls_panorama/<nome>/panorama_0..5.png
// (the folders /souls panorama saves, copied as they are). A folder missing any of the six faces is skipped.
// None packed: the vanilla panorama stays.
// A face can be a .jpg instead of a .png, the heavy ones are (tools/peso/imagens.py); with both, the .png is the one drawn.
public final class SoulsPanorama {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DIR = "textures/gui/title/souls_panorama";
    private static final String VANILLA = "textures/gui/title/background/panorama_0.png";

    private static boolean picked;
    private static CubeMap chosen;

    private SoulsPanorama() {
    }

    // after a resource reload (F3+T, a resource pack switched) the lot is drawn again from what is loaded now
    public static void reset() {
        picked = false;
        chosen = null;
    }

    public static boolean isVanilla(ResourceLocation firstFace) {
        return "minecraft".equals(firstFace.getNamespace()) && VANILLA.equals(firstFace.getPath());
    }

    // the panorama of this run, picked once on the first menu frame (the resources are loaded by then)
    public static CubeMap chosen() {
        if (!picked) {
            picked = true;
            try {
                chosen = pick(Minecraft.getInstance().getResourceManager());
            } catch (Exception e) {
                LOGGER.warn("Panoramas do Souls: nao consegui listar", e);
                chosen = null;
            }
        }
        return chosen;
    }

    private static CubeMap pick(ResourceManager resources) {
        List<ResourceLocation> bases = new ArrayList<>();
        Set<ResourceLocation> first = new LinkedHashSet<>();
        for (ResourceLocation face : resources.listResources(DIR, rl -> rl.getPath().endsWith("/panorama_0.png") || rl.getPath().endsWith("/panorama_0.jpg")).keySet()) {
            first.add(face.withPath(p -> p.substring(0, p.length() - 4) + ".png"));
        }
        for (ResourceLocation face : first) {
            if (!BattlegroundsMod.MODID.equals(face.getNamespace())) {
                continue;
            }
            String path = face.getPath();
            ResourceLocation base = face.withPath(path.substring(0, path.length() - "_0.png".length()));
            boolean complete = true;
            for (int i = 1; i < 6 && complete; i++) {
                ResourceLocation other = base.withSuffix("_" + i + ".png");
                complete = resources.getResource(other).isPresent() || resources.getResource(jpg(other)).isPresent();
            }
            if (complete) {
                bases.add(base);
            } else {
                LOGGER.warn("Panorama do Souls incompleto (faltam faces): {}", base);
            }
        }
        if (bases.isEmpty()) {
            return null;
        }
        ResourceLocation base = bases.get(ThreadLocalRandom.current().nextInt(bases.size()));
        LOGGER.info("Panorama do menu: {} (de {})", base, bases.size());
        for (int i = 0; i < 6; i++) {
            ResourceLocation face = base.withSuffix("_" + i + ".png");
            if (resources.getResource(face).isEmpty()) {
                // under the .png's name, the one CubeMap asks for
                Minecraft.getInstance().getTextureManager().register(face, new Face(face));
            }
        }
        return new CubeMap(base);
    }

    private static ResourceLocation jpg(ResourceLocation png) {
        return png.withPath(p -> p.substring(0, p.length() - 4) + ".jpg");
    }

    // A face kept as .jpg: the game's own reader (NativeImage.read) only takes .png.
    private static final class Face extends SimpleTexture {
        Face(ResourceLocation png) {
            super(png);
        }

        @Override
        protected TextureImage getTextureImage(ResourceManager resources) {
            if (resources.getResource(location).isPresent()) {
                return super.getTextureImage(resources);
            }
            try (InputStream in = resources.open(jpg(location))) {
                return new TextureImage(null, read(in));
            } catch (IOException e) {
                return new TextureImage(e);
            }
        }

        private static NativeImage read(InputStream in) throws IOException {
            ByteBuffer file = TextureUtil.readResource(in);
            try (MemoryStack stack = MemoryStack.stackPush()) {
                file.flip();
                IntBuffer w = stack.mallocInt(1), h = stack.mallocInt(1);
                ByteBuffer px = STBImage.stbi_load_from_memory(file, w, h, stack.mallocInt(1), 4);
                if (px == null) {
                    throw new IOException("Could not load image: " + STBImage.stbi_failure_reason());
                }
                NativeImage image = new NativeImage(w.get(0), h.get(0), false);
                IntBuffer rgba = px.asIntBuffer();
                for (int y = 0; y < image.getHeight(); y++) {
                    for (int x = 0; x < image.getWidth(); x++) {
                        image.setPixelRGBA(x, y, rgba.get());
                    }
                }
                STBImage.stbi_image_free(px);
                return image;
            } finally {
                MemoryUtil.memFree(file);
            }
        }
    }
}
