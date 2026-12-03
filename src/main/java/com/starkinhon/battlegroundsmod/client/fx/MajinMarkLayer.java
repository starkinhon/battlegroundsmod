// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

// Babidi's mark (universe/MajinMark): Stark's M (50x50, textures/entity/marca_majin.png) on the forehead of a player who
// wears it, following the head as it is posed. As the approved preview (forja/majin-marca makeMark): 0.18 of a block
// wide (about 2.9 skin pixels), centered 0.075 above the middle of the head, a hair in front of the face. Dormant it is
// plain black in the skin's light. In its moments (client/fx/MajinFx) it is drawn from the same bitmap each frame: it
// burns in stroke by stroke from the lower left curl (white, yellow and magenta at the tip, embers cooling behind),
// flashes hot all over, and its edge lights violet and pulses; a soft violet glow follows whatever is hot or lit.
public class MajinMarkLayer<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {
    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/entity/marca_majin.png");
    private static final Set<Integer> MARKED = new HashSet<>();
    static final int MW = 50, MH = 50;
    // The drawing: which pixels are on, the order they burn in (0..1, -1 off), which are on the edge.
    static boolean[] on;
    static float[] ord;
    static boolean[] edge;
    private static boolean loadFailed;

    // One live texture per body in a moment (and its glow); freed when the moment is over.
    private static final class Live {
        final ResourceLocation core, glow;
        final DynamicTexture coreTex, glowTex;
        String key = "";
        int unused;

        Live(int id) {
            Minecraft mc = Minecraft.getInstance();
            core = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "majin_mark_live_" + id);
            glow = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "majin_mark_glow_" + id);
            coreTex = new DynamicTexture(new NativeImage(MW, MH, true));
            glowTex = new DynamicTexture(new NativeImage(MW, MH, true));
            mc.getTextureManager().register(core, coreTex);
            mc.getTextureManager().register(glow, glowTex);
            glowTex.setFilter(true, false);
        }

        void free() {
            Minecraft mc = Minecraft.getInstance();
            mc.getTextureManager().release(core);
            mc.getTextureManager().release(glow);
        }
    }

    private static final Map<Integer, Live> LIVE = new HashMap<>();

    public MajinMarkLayer(RenderLayerParent<T, M> parent) {
        super(parent);
    }

    public static void set(int entityId, boolean on) {
        if (on) {
            MARKED.add(entityId);
        } else {
            MARKED.remove(entityId);
        }
    }

    public static boolean marked(int entityId) {
        return MARKED.contains(entityId);
    }

    // Whether the player at the keyboard wears it (the interface turns dark purple, client/SoulColors.hud).
    public static boolean localMarked() {
        var player = Minecraft.getInstance().player;
        return player != null && MARKED.contains(player.getId());
    }

    static boolean hasLive() {
        return !LIVE.isEmpty();
    }

    public static void clear() {
        MARKED.clear();
        LIVE.values().forEach(Live::free);
        LIVE.clear();
    }

    // Reads the drawing once: on/off, the burning order (shortest path inside the drawing from its lowest-left pixel,
    // as the preview), the edge.
    static boolean bitmap() {
        if (on != null) {
            return true;
        }
        if (loadFailed) {
            return false;
        }
        try (InputStream in = Minecraft.getInstance().getResourceManager().getResource(TEXTURE).orElseThrow().open(); NativeImage img = NativeImage.read(in)) {
            boolean[] o = new boolean[MW * MH];
            for (int y = 0; y < MH; y++) {
                for (int x = 0; x < MW; x++) {
                    o[y * MW + x] = x < img.getWidth() && y < img.getHeight() && (img.getPixelRGBA(x, y) >>> 24) > 0;
                }
            }
            int start = -1;
            int best = Integer.MAX_VALUE;
            for (int y = 0; y < MH; y++) {
                for (int x = 0; x < MW; x++) {
                    if (o[y * MW + x] && x * 3 - y < best) {
                        best = x * 3 - y;
                        start = y * MW + x;
                    }
                }
            }
            float[] dist = new float[MW * MH];
            java.util.Arrays.fill(dist, 1e9f);
            List<Integer> open = new ArrayList<>();
            if (start >= 0) {
                dist[start] = 0;
                open.add(start);
            }
            while (!open.isEmpty()) {
                int bi = 0;
                for (int i = 1; i < open.size(); i++) {
                    if (dist[open.get(i)] < dist[open.get(bi)]) {
                        bi = i;
                    }
                }
                int c = open.remove(bi);
                int cx = c % MW, cy = c / MW;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        if (dx == 0 && dy == 0) {
                            continue;
                        }
                        int nx = cx + dx, ny = cy + dy;
                        if (nx < 0 || ny < 0 || nx >= MW || ny >= MH || !o[ny * MW + nx]) {
                            continue;
                        }
                        int n = ny * MW + nx;
                        float nd = dist[c] + (dx != 0 && dy != 0 ? 1.414f : 1);
                        if (nd < dist[n]) {
                            if (dist[n] > 1e8f) {
                                open.add(n);
                            }
                            dist[n] = nd;
                        }
                    }
                }
            }
            float mx = 0;
            for (int i = 0; i < MW * MH; i++) {
                if (o[i] && dist[i] < 1e8f) {
                    mx = Math.max(mx, dist[i]);
                }
            }
            float[] or = new float[MW * MH];
            boolean[] e = new boolean[MW * MH];
            for (int y = 0; y < MH; y++) {
                for (int x = 0; x < MW; x++) {
                    int i = y * MW + x;
                    or[i] = !o[i] ? -1 : dist[i] < 1e8f && mx > 0 ? dist[i] / mx : 1;
                    if (!o[i]) {
                        continue;
                    }
                    int[][] nb = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    for (int[] d : nb) {
                        int nx = x + d[0], ny = y + d[1];
                        if (nx < 0 || ny < 0 || nx >= MW || ny >= MH || !o[ny * MW + nx]) {
                            e[i] = true;
                        }
                    }
                }
            }
            ord = or;
            edge = e;
            on = o;
            return true;
        } catch (Exception ex) {
            loadFailed = true;
            BattlegroundsMod.LOGGER.error("Could not read the Majin mark's drawing", ex);
            return false;
        }
    }

    static int abgr(int a, int r, int g, int b) {
        return (a & 255) << 24 | (b & 255) << 16 | (g & 255) << 8 | (r & 255);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount,
            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        int id = entity.getId();
        float[] st = MajinFx.markState(id, partialTick);
        boolean show = st != null ? st[5] > 0.5f : MARKED.contains(id);
        if (!show || entity.isInvisible() || !getParentModel().head.visible) {
            return;
        }
        poseStack.pushPose();
        getParentModel().head.translateAndRotate(poseStack);
        PoseStack.Pose pose = poseStack.last();
        // the head is 8x8x8 pixels from y -8 to 0; the M is 2.88 px wide, its middle 5.2 px above the neck
        float h = 1.44f / 16, cy = -5.2f / 16, z = -4.07f / 16;
        boolean live = st != null && (st[0] < 1 || st[1] > 0.004f || st[3] > 0.004f || st[4] > 0.004f) && bitmap();
        if (!live) {
            quad(buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), pose, h, cy, z, packedLight);
        } else {
            Live l = LIVE.computeIfAbsent(id, Live::new);
            l.unused = 0;
            paint(l, st);
            quad(buffer.getBuffer(RenderType.entityCutoutNoCull(l.core)), pose, h, cy, z, LightTexture.FULL_BRIGHT);
            if (st[6] > 0.004f) {
                quad(buffer.getBuffer(RenderType.eyes(l.glow)), pose, h * 2, cy, z - 0.06f / 16, LightTexture.FULL_BRIGHT);
            }
        }
        poseStack.popPose();
    }

    // Once a second or so: frees the live textures of bodies no longer in a moment.
    static void tick() {
        LIVE.entrySet().removeIf(e -> {
            if (++e.getValue().unused > 40) {
                e.getValue().free();
                return true;
            }
            return false;
        });
    }

    // The preview's makeMark.set, pixel for pixel: st = reveal, lit, pulse, burn, hotAll, (show), glow opacity.
    private static void paint(Live l, float[] st) {
        float reveal = st[0], lit = st[1], pulse = st[2], burn = st[3], hotAll = st[4], glowOp = st[6];
        String key = String.format(java.util.Locale.ROOT, "%.3f%.2f%.2f%.2f%.2f%.2f", reveal, lit, pulse, burn, hotAll, glowOp);
        if (key.equals(l.key)) {
            return;
        }
        l.key = key;
        NativeImage core = l.coreTex.getPixels(), glow = l.glowTex.getPixels();
        if (core == null || glow == null) {
            return;
        }
        float tipW = 0.07f;
        float[] gw = new float[MW * MH];
        for (int y = 0; y < MH; y++) {
            for (int x = 0; x < MW; x++) {
                int i = y * MW + x;
                float o = ord[i];
                if (!on[i] || o > reveal) {
                    core.setPixelRGBA(x, y, 0);
                    continue;
                }
                float behind = reveal - o;
                float r = 12, g = 10, b = 18;
                float hot = Math.max(burn * (reveal < 1 ? Mth.clamp(1 - behind / tipW, 0, 1) : 0), hotAll);
                float ember = burn * Mth.clamp(1 - behind / 0.28f, 0, 1) * 0.75f;
                if (ember > 0) {
                    r = Mth.lerp(ember, r, 160);
                    g = Mth.lerp(ember, g, 30);
                    b = Mth.lerp(ember, b, 120);
                }
                if (hot > 0) {
                    r = Mth.lerp(hot, r, 255);
                    g = Mth.lerp(hot, g, hot > 0.6f ? 250 : 190);
                    b = Mth.lerp(hot, b, hot > 0.6f ? 235 : 90);
                }
                if (edge[i] && lit > 0) {
                    float e = lit * (0.65f + 0.35f * pulse);
                    r = Mth.lerp(e, r, 190);
                    g = Mth.lerp(e, g, 95);
                    b = Mth.lerp(e, b, 255);
                }
                core.setPixelRGBA(x, y, abgr(255, Math.round(r), Math.round(g), Math.round(b)));
                gw[i] = Math.max(lit * (0.55f + 0.45f * pulse), Math.max(hot, ember * 0.6f));
            }
        }
        // the glow: the hot/lit silhouette blurred (the preview's blur 5 px + 2 px over a quad twice the size), each glow
        // pixel two of the drawing's
        float[] blur = boxBlur(boxBlur(gw, 4), 2);
        for (int gy = 0; gy < MH; gy++) {
            for (int gx = 0; gx < MW; gx++) {
                float sum = 0;
                for (int k = 0; k < 4; k++) {
                    int mx = gx * 2 - 25 + (k & 1), my = gy * 2 - 25 + (k >> 1);
                    if (mx >= 0 && my >= 0 && mx < MW && my < MH) {
                        sum += blur[my * MW + mx];
                    }
                }
                float a = Mth.clamp(sum / 4 * 1.8f, 0, 1) * glowOp;
                // eyes() adds the color: premultiply by the alpha
                glow.setPixelRGBA(gx, gy, abgr(255, Math.round(178 * a), Math.round(90 * a), Math.round(255 * a)));
            }
        }
        l.coreTex.upload();
        l.glowTex.upload();
    }

    private static float[] boxBlur(float[] in, int r) {
        float[] tmp = new float[MW * MH], out = new float[MW * MH];
        for (int y = 0; y < MH; y++) {
            for (int x = 0; x < MW; x++) {
                float s = 0;
                for (int k = -r; k <= r; k++) {
                    int xx = x + k;
                    if (xx >= 0 && xx < MW) {
                        s += in[y * MW + xx];
                    }
                }
                tmp[y * MW + x] = s / (2 * r + 1);
            }
        }
        for (int y = 0; y < MH; y++) {
            for (int x = 0; x < MW; x++) {
                float s = 0;
                for (int k = -r; k <= r; k++) {
                    int yy = y + k;
                    if (yy >= 0 && yy < MH) {
                        s += tmp[yy * MW + x];
                    }
                }
                out[y * MW + x] = s / (2 * r + 1);
            }
        }
        return out;
    }

    private static void quad(VertexConsumer out, PoseStack.Pose pose, float h, float cy, float z, int light) {
        vertex(out, pose, -h, cy + h, z, 0, 1, light);
        vertex(out, pose, h, cy + h, z, 1, 1, light);
        vertex(out, pose, h, cy - h, z, 1, 0, light);
        vertex(out, pose, -h, cy - h, z, 0, 0, light);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int light) {
        out.addVertex(pose, x, y, z).setColor(255, 255, 255, 255).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, 0, 0, -1);
    }
}
