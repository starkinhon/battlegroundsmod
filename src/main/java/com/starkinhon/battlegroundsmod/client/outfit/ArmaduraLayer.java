// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.outfit;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.boss.GilgameshEntity;
import com.starkinhon.battlegroundsmod.client.compat.IrisCompat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Gilgamesh's gold armour (preview forja/gilgamesh-armadura; Stark 2026-12-24: "a completa, que ficou bem bonita"), on the boss
// and on a player who turns the soul's outfit on. It breaks with the damage, as Stark asked: whole, then without the
// breastplate (2/3 of the life), then only the skin (1/3). Each step throws the pieces off (ArmaduraLascas). It is whole
// again once he is healed. The life is known by every client, so nothing is sent for it.
public class ArmaduraLayer<T extends LivingEntity> extends RenderLayer<T, PlayerModel<T>> {
    private static final float FIRST = 2 / 3f, SECOND = 1 / 3f, HEALED = .95f;

    private static final class State {
        int broken;
        long seen;
    }

    private static final Map<Integer, State> STATES = new HashMap<>();
    // The skirt: columns from hip to hip round the back, and rows.
    private static final int COLS = 18, ROWS = 6;
    private static final float[][][] FOLDS = new float[COLS + 1][ROWS + 1][3];
    private static final float[] CLOTH = new float[(COLS * ROWS * 2 + COLS * 2) * 9], CLOTH_RGB = new float[(COLS * ROWS * 2 + COLS * 2) * 3];
    private static final float[][] RED = {{.69f, .082f, .141f}, {.561f, .063f, .11f}}, HEM = {{.91f, .635f, .102f}, {1, .851f, .439f}};
    private static final ArmaduraMalha.Brush BRUSH = new ArmaduraMalha.Brush();
    private static boolean failed;

    private final boolean slim;

    public ArmaduraLayer(RenderLayerParent<T, PlayerModel<T>> parent, boolean slim) {
        super(parent);
        this.slim = slim;
    }

    // reads the armour before somebody wears it
    public static void warm() {
        ArmaduraMalha.pieces();
    }

    public static void clear() {
        STATES.clear();
        ArmaduraLascas.clear();
    }

    private static boolean wears(LivingEntity entity) {
        return entity instanceof GilgameshEntity || "gilgamesh".equals(Outfits.worn(entity.getId()));
    }

    private static int byLife(LivingEntity entity) {
        float life = entity.getHealth() / Math.max(1, entity.getMaxHealth());
        return life > FIRST ? 0 : life > SECOND ? 1 : 2;
    }

    // The skin's second layer (sleeves, trousers, jacket) goes under the armour, and comes back where it fell. Before the body.
    public static void skin(PlayerModel<?> model, LivingEntity entity) {
        State s = STATES.get(entity.getId());
        int broken = s == null ? byLife(entity) : s.broken;
        model.jacket.visible = broken >= 1;
        model.leftSleeve.visible = model.rightSleeve.visible = model.leftPants.visible = model.rightPants.visible = broken >= 2;
    }

    @Override
    public void render(PoseStack stack, MultiBufferSource buffer, int light, T entity, float limbSwing, float limbSwingAmount, float partial,
            float age, float headYaw, float headPitch) {
        if (failed || !wears(entity) || entity.isInvisible() || entity.isSpectator()) {
            return;
        }
        try {
            draw(stack, buffer, light, entity, limbSwingAmount, partial);
        } catch (RuntimeException e) {
            failed = true;
            BattlegroundsMod.LOGGER.error("Drawing Gilgamesh's armour failed; it is off until the game restarts", e);
        }
    }

    private void draw(PoseStack stack, MultiBufferSource buffer, int light, T entity, float walk, float partial) {
        PlayerModel<T> model = getParentModel();
        // (drawn in a menu the axes are the screen's, and in the shadows of a pack the camera is the sun: no pieces thrown there)
        Matrix4f here = stack.last().pose();
        boolean world = new Vector3f(here.m00(), here.m01(), here.m02()).length() < 4 && Minecraft.getInstance().screen == null
                && !IrisCompat.inShadowPass();
        skirt(model, entity, walk, partial);
        int broken = follow(stack, model, entity, world);
        if (broken >= 2) {
            return;
        }
        ArmaduraMalha.Brush brush = BRUSH.to(buffer.getBuffer(RenderType.entityCutoutNoCull(OutfitDefs.WHITE)), light,
                LivingEntityRenderer.getOverlayCoords(entity, 0));
        for (ArmaduraMalha.Piece piece : ArmaduraMalha.pieces()) {
            if (piece.falls() <= broken || !part(model, piece.bone()).visible) {
                continue;
            }
            Matrix4f m = bone(stack, model, piece.bone());
            float[] p = piece.pos(), c = piece.rgb();
            for (int t = 0, n = piece.chunk().length; t < n; t++) {
                brush.tri(m, p, t * 9, c[t * 3], c[t * 3 + 1], c[t * 3 + 2], true);
            }
        }
        if (model.body.visible) {
            Matrix4f m = bone(stack, model, ArmaduraMalha.HIP);
            for (int t = 0; t < CLOTH_RGB.length / 3; t++) {
                brush.tri(m, CLOTH, t * 9, CLOTH_RGB[t * 3], CLOTH_RGB[t * 3 + 1], CLOTH_RGB[t * 3 + 2], false);
            }
        }
    }

    // How broken it is now; what just broke flies off.
    private int follow(PoseStack stack, PlayerModel<T> model, T entity, boolean world) {
        long now = System.nanoTime();
        State s = STATES.get(entity.getId());
        int byLife = byLife(entity);
        if (s == null || now - s.seen > 10_000_000_000L) {
            for (Iterator<State> it = STATES.values().iterator(); it.hasNext();) {
                if (now - it.next().seen > 10_000_000_000L) {
                    it.remove();
                }
            }
            s = new State();
            s.broken = byLife;
            STATES.put(entity.getId(), s);
        }
        s.seen = now;
        if (byLife > s.broken && world) {
            List<ArmaduraLascas.Loose> loose = new ArrayList<>();
            for (ArmaduraMalha.Piece piece : ArmaduraMalha.pieces()) {
                if (piece.falls() > s.broken && piece.falls() <= byLife) {
                    ArmaduraLascas.cut(loose, piece, bone(stack, model, piece.bone()));
                }
            }
            if (byLife == 2) {
                ArmaduraLascas.cloth(loose, CLOTH, CLOTH_RGB, COLS, bone(stack, model, ArmaduraMalha.HIP));
            }
            Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            ArmaduraLascas.burst(entity, loose, cam, byLife);
            s.broken = byLife;
        } else if (s.broken > 0 && entity.getHealth() >= entity.getMaxHealth() * HEALED) {
            s.broken = 0;
        }
        return s.broken;
    }

    // ---- Where each piece is ---------------------------------------------------------------------------------------

    private static ModelPart part(PlayerModel<?> model, int bone) {
        return switch (bone) {
            case ArmaduraMalha.HEAD -> model.head;
            case ArmaduraMalha.ARM_R -> model.rightArm;
            case ArmaduraMalha.ARM_L -> model.leftArm;
            case ArmaduraMalha.LEG_R -> model.rightLeg;
            case ArmaduraMalha.LEG_L -> model.leftLeg;
            default -> model.body;
        };
    }

    // From the mesh's pixels (y up, front +z) to the camera's space.
    private Matrix4f bone(PoseStack stack, PlayerModel<?> model, int bone) {
        stack.pushPose();
        part(model, bone).translateAndRotate(stack);
        Matrix4f m = new Matrix4f(stack.last().pose());
        stack.popPose();
        boolean body = bone == ArmaduraMalha.TORSO || bone >= ArmaduraMalha.FRONT_R || bone == ArmaduraMalha.HIP;
        float dx = bone == ArmaduraMalha.LEG_R ? -.1f : bone == ArmaduraMalha.LEG_L ? .1f : 0;
        m.translate(dx / 16, (body ? 12 : 0) / 16f, 0).scale(1 / 16f, -1 / 16f, -1 / 16f);
        if (!slim && (bone == ArmaduraMalha.ARM_R || bone == ArmaduraMalha.ARM_L)) {
            // 4 pixel arms: the pieces were made for 3
            float s = bone == ArmaduraMalha.ARM_L ? 1 : -1;
            m.translate(s, 0, 0).scale(1.24f, 1, 1).translate(-.5f * s, 0, 0);
        }
        // the plates of the skirt go up with the thigh
        float back = bone == ArmaduraMalha.FRONT_R || bone == ArmaduraMalha.SIDE_R ? leg(model, model.rightLeg)
                : bone == ArmaduraMalha.FRONT_L || bone == ArmaduraMalha.SIDE_L ? leg(model, model.leftLeg) : 0;
        if (bone == ArmaduraMalha.FRONT_R || bone == ArmaduraMalha.FRONT_L) {
            m.rotateX(Math.min(0, back) * .95f);
        } else if (bone >= ArmaduraMalha.SIDE_R) {
            m.rotateX(back * .55f);
        }
        return m;
    }

    // How far back a leg is from the body, in radians (forward: negative).
    private static float leg(PlayerModel<?> model, ModelPart leg) {
        return Mth.clamp(leg.xRot - model.body.xRot, -1.6f, 1.2f);
    }

    // ---- The red cloth ---------------------------------------------------------------------------------------------

    // One sheet from hip to hip round the back, with pleats: each column hangs from the belt, opens a little, sways, and is pushed
    // by the leg that goes back instead of letting it through (preview moveSaia).
    private void skirt(PlayerModel<T> model, T entity, float walk, float partial) {
        float t = (entity.tickCount % 24000 + partial) / 20, go = Mth.clamp(walk, 0, 1), wind = .7f + .5f * go;
        float right = Math.max(0, leg(model, model.rightLeg)), left = Math.max(0, leg(model, model.leftLeg));
        for (int i = 0; i <= COLS; i++) {
            float u = i / (float) COLS * 2 - 1, f = (270 + u * 104) * Mth.DEG_TO_RAD, dx = Mth.cos(f), dz = Mth.sin(f), pleat = i % 2 == 1 ? .38f : -.12f;
            float x = Math.signum(dx) * (float) Math.pow(Math.abs(dx), .4) * 4.72f, z = Math.signum(dz) * (float) Math.pow(Math.abs(dz), .4) * 2.92f;
            float behind = Math.max(0, -dz), hold = Math.min(1, behind * 1.6f), push = Math.abs(x) < 1.2f ? Math.max(right, left) * .9f : x < 0 ? right : left;
            float y = -.2f, r = 0, step = (10.4f - .5f * Math.abs(u) + (i % 2 == 1 ? .35f : 0)) / ROWS;
            put(FOLDS[i][0], x + dx * pleat * .3f, y, z + dz * pleat * .3f);
            for (int k = 1; k <= ROWS; k++) {
                float s = k / (float) ROWS;
                float sway = (Mth.sin(t * 2.1f - s * 2.6f + u * 2.3f) * .06f + Mth.sin(t * 3.7f - s * 4 + u * 5.1f) * .025f) * wind * (.4f + s);
                float angle = .13f + .05f * wind + go * .16f * behind + sway + push * hold * 1.02f + (Math.abs(u) > .75f ? .12f : 0);
                r += Mth.sin(angle) * step + (k == 1 ? Math.min(1.1f, push * 2.2f * hold) : 0);
                y -= Mth.cos(angle) * step;
                float out = r + pleat * (.4f + s * .9f);
                put(FOLDS[i][k], x + dx * out + Mth.sin(t * 1.4f + s * 2 + u * 3) * .12f * s * wind, y, z + dz * out);
            }
        }
        float[] a = new float[3], b = new float[3];
        int o = 0;
        for (int i = 0; i < COLS; i++) {
            float[][] p = FOLDS[i], q = FOLDS[i + 1];
            for (int k = 0; k <= ROWS; k++) {
                boolean hem = k == ROWS, last = k == ROWS - 1;
                float[] c = hem ? HEM[i % 2 == 1 ? 0 : 1] : RED[i % 2 == 1 ? 1 : 0];
                float shade = hem ? .95f : last ? .8f : 1 - .22f * k / ROWS + (i % 3 == 0 ? .05f : 0);
                if (hem || last) {
                    // the last row is cut in cloth and gold
                    mix(a, p[ROWS - 1], p[ROWS]);
                    mix(b, q[ROWS - 1], q[ROWS]);
                }
                float[] tl = hem ? a : p[k], tr = hem ? b : q[k], br = hem ? q[ROWS] : last ? b : q[k + 1], bl = hem ? p[ROWS] : last ? a : p[k + 1];
                o = face(o, tl, tr, br, c, shade);
                o = face(o, tl, br, bl, c, shade);
            }
        }
    }

    private static void put(float[] to, float x, float y, float z) {
        to[0] = x;
        to[1] = y;
        to[2] = z;
    }

    private static void mix(float[] to, float[] a, float[] b) {
        for (int j = 0; j < 3; j++) {
            to[j] = Mth.lerp(.72f, a[j], b[j]);
        }
    }

    private static int face(int o, float[] a, float[] b, float[] c, float[] rgb, float shade) {
        System.arraycopy(a, 0, CLOTH, o * 9, 3);
        System.arraycopy(b, 0, CLOTH, o * 9 + 3, 3);
        System.arraycopy(c, 0, CLOTH, o * 9 + 6, 3);
        for (int j = 0; j < 3; j++) {
            CLOTH_RGB[o * 3 + j] = rgb[j] * shade;
        }
        return o + 1;
    }
}
