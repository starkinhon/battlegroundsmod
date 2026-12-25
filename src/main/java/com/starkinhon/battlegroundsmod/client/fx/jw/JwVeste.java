// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix4f;

import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The souls he took (SubAlmas and divine souls), as shadows: their own skin split in black and deep blue with the seam lit, over
// the pose their real model is in, so every one of their moves still shows.
public final class JwVeste {
    private static final class Worn {
        double seen;
        int lord;
        float t, seed = JwParts.RND.nextFloat();
        boolean rising;
    }

    private static final Map<Integer, Worn> WORN = new HashMap<>();
    // a skin's darkest and lightest, and whether it is laid out as a player's (else: not drawn this way)
    private static final Map<ResourceLocation, float[]> SKINS = new HashMap<>();
    // how it comes up: seconds, height
    private static final float[][] UP = {{0, -2.35f}, {.8f, -1.36f}, {1.4f, -1.16f}, {2.1f, -.56f}, {2.9f, 0}};

    private JwVeste() {
    }

    static void receive(int id, Vec3 pos, float[] f) {
        Worn w = WORN.get(id);
        if (w == null) {
            WORN.put(id, w = new Worn());
        }
        w.seen = JwFx.clock();
        w.lord = (int) f[0];
        if (f[1] > 0) {
            w.rising = true;
            w.t = 0;
            JwFx.pool(pos, 1.7f, 5, .5f, w.lord);
            JwCapa.exit(pos, .8f, 3.4f, 2.8f, 1.3f, 0, w.lord);
            JwLamps.boom(pos.add(0, .5, 0), 4, .9f, JwLamps.BLUE);
        }
    }

    public static boolean hidden(int id) {
        if (WORN.isEmpty() || !WORN.containsKey(id)) {
            return false;
        }
        Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(id);
        return e instanceof LivingEntity l && skin(l) != null;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static float[] skin(LivingEntity e) {
        var r = (net.minecraft.client.renderer.entity.EntityRenderer) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(e);
        if (!(r instanceof net.minecraft.client.renderer.entity.LivingEntityRenderer<?, ?> l) || !(l.getModel() instanceof net.minecraft.client.model.PlayerModel<?>)) {
            return null;
        }
        ResourceLocation at = r.getTextureLocation(e);
        return SKINS.computeIfAbsent(at, k -> read(k, e)).length == 0 ? null : new float[] {-Minecraft.getInstance().getTextureManager().getTexture(at).getId(), SKINS.get(at)[0], SKINS.get(at)[1]};
    }

    private static float[] read(ResourceLocation at, LivingEntity e) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(at); NativeImage im = NativeImage.read(in)) {
            if (im.getWidth() != im.getHeight()) {
                return new float[0];
            }
            int[] n = new int[256];
            int all = 0;
            for (int y = 0; y < im.getHeight(); y++) {
                for (int x = 0; x < im.getWidth(); x++) {
                    int c = im.getPixelRGBA(x, y);
                    if (c >>> 24 > 127) {
                        n[(int) ((c & 255) * .35f + (c >> 8 & 255) * .5f + (c >> 16 & 255) * .15f)]++;
                        all++;
                    }
                }
            }
            float lo = 0, hi = 1;
            int sum = 0;
            for (int i = 0; i < 256; i++) {
                if (sum < all * .06f) {
                    lo = i / 255f;
                }
                if (sum < all * .94f) {
                    hi = i / 255f;
                }
                sum += n[i];
            }
            return new float[] {lo, Math.max(hi, lo + .1f)};
        } catch (Exception x) {
            // somebody's downloaded skin: not in the resources, the middle of any skin does
            return new float[] {.08f, .8f};
        }
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
        WORN.entrySet().removeIf(w -> T - w.getValue().seen > 6 || level.getEntity(w.getKey()) == null);
        float partial = JwFx.partial();
        for (Map.Entry<Integer, Worn> q : WORN.entrySet()) {
            if (!(level.getEntity(q.getKey()) instanceof LivingEntity e) || !hidden(e.getId())) {
                continue;
            }
            Worn w = q.getValue();
            w.t += dt;
            float y = 0, eye = 1, hot = e.hurtTime > 0 ? e.hurtTime / 10f : 0;
            if (w.rising && w.t < 2.9f) {
                int i = 0;
                while (i < 3 && w.t > UP[i + 1][0]) {
                    i++;
                }
                y = Mth.lerp(JwCapa.smooth((w.t - UP[i][0]) / (UP[i + 1][0] - UP[i][0])), UP[i][1], UP[i + 1][1]);
                eye = w.t < .85f ? 0 : Mth.lerp(Mth.clamp((w.t - .95f) / .6f, 0, 1), 1.8f, 1);
                hot = Math.max(hot, .35f * (1 - w.t / 2.9f));
            }
            Matrix4f[] b = JwBody.pose(e.getId());
            float[] skin = skin(e);
            if (b == null || skin == null) {
                continue;
            }
            Vec3 at = e.getPosition(partial).add(0, y, 0);
            JwGl.Scene in = JwDominio.scene(w.lord);
            float[] pm = new float[36 * 16];
            JwSombras.put(pm, 0, b);
            JwSombras.batch(in, "soldado", pm, new float[] {(float) (at.x - in.x), (float) (at.y - in.y), (float) (at.z - in.z), 0}, new float[] {0, w.seed, eye, hot}, new float[] {1, 0}, 1,
                    (float) at.distanceTo(cam), skin);
            JwLamps.add(at.add(0, 1.5, 0), 3, .6f * eye, JwDominio.light(w.lord));
            if (JwParts.RND.nextFloat() < .35f * dt * 60) {
                JwParts.wisp(at.add(JwParts.rr(-.35, .35), JwParts.rr(.3, 1.9), JwParts.rr(-.35, .35)), new Vec3(JwParts.rr(-.2, .2), JwParts.rr(.3, .9), JwParts.rr(-.2, .2)), JwParts.rr(.14, .32),
                        JwParts.rr(.5, .9), JwParts.RND.nextFloat() < .12f ? .5f : .12f);
            }
        }
    }

    static boolean active() {
        return !WORN.isEmpty();
    }

    static void clear() {
        WORN.clear();
    }
}
