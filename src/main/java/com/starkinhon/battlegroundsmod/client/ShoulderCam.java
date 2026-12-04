// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import org.joml.Vector3f;
import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

// The mod's own combat camera (Stark 2026-12-03, before the CurseForge launch): whoever downloads only the mod gets an
// over-the-shoulder third person right away, without Shoulder Surfing. It takes the place of the F5 back view.
//
// Aim: the player keeps aiming exactly where they always did (their eyes along their look, which is what the server and every
// power use). Only the camera turns a little so the centre of the screen falls on the same point the player's look hits,
// so the shot never leaves half a block beside the crosshair. Nothing changes for the server.
//
// Placed in mixin/CameraMixin after vanilla and under every cutscene, the combat flight camera, the clash and the
// expansions (those keep the camera to themselves, as before). With Shoulder Surfing installed it stays off: that one runs.
public final class ShoulderCam {
    // Behind, to the side and above the eyes, in blocks (near / normal / far in the Experiência do jogador menu).
    private static final double[] BACK = {2.3, 3.0, 4.0};
    private static final double SIDE = 0.75;
    private static final double UP = 0.25;
    // How far the look is followed to find the aimed point, and the nearest it is taken (so a wall in the face does not
    // swing the camera round). Bodies only up to ENTITY_RANGE (a 64 block box every frame is too much with a crowd of bots).
    private static final double AIM_RANGE = 64;
    private static final double AIM_MIN = 2.0;
    private static final double ENTITY_RANGE = 40;
    // Below this distance from the eyes the camera would be inside the head: the player's own body is not drawn.
    private static final double HIDE_BODY = 0.8;
    private static final ResourceLocation CROSSHAIR = ResourceLocation.withDefaultNamespace("hud/crosshair");

    // Swaps the shoulder (right / left). I is free in vanilla and in the mod.
    public static final KeyMapping SWAP_SHOULDER = new KeyMapping("key.soulsbattlegrounds.swap_shoulder", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_I, "key.categories.soulsbattlegrounds");

    private static boolean active;
    private static boolean wasActive;
    private static boolean hideBody;
    private static double side = 1;
    private static double reachShoulder = 1;
    private static double reachBehind = 1;
    private static double aimDistance = 16;
    private static long lastNanos;
    private static Boolean shoulderSurfing;

    private ShoulderCam() {
    }

    public record Pose(Vec3 position, float yaw, float pitch) {
    }

    public static boolean shoulderSurfingLoaded() {
        if (shoulderSurfing == null) {
            shoulderSurfing = ModList.get().isLoaded("shouldersurfing");
        }
        return shoulderSurfing;
    }

    // Whether the combat camera can run at all (turned on, and no other camera mod in charge).
    public static boolean enabled() {
        return FxConfig.get(FxConfig.COMBAT_CAMERA) && !shoulderSurfingLoaded();
    }

    // Whether it placed the camera on the last frame (the crosshair and the hidden body go by it).
    public static boolean active() {
        return active;
    }

    // Called at the start of every camera setup: nothing is placed until apply says so.
    public static void beginFrame() {
        wasActive = active;
        active = false;
        hideBody = false;
    }

    // The camera for the local player in the F5 back view, or null to leave vanilla's. camera still holds the player's own
    // view rotation (vanilla set it just before). eye is the eyes with vanilla's smoothed eye height (Stark 2026-12-03:
    // the raw eye height jumped when crouching and the camera jumped with it).
    public static Pose apply(Camera camera, Entity entity, float partialTick, boolean reverse, Vec3 eye) {
        Minecraft mc = Minecraft.getInstance();
        if (reverse || !enabled() || entity != mc.player || mc.level == null
                || mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK
                || CutsceneCamera.anyOpen() || mc.player.isSleeping() || mc.player.isSpectator()) {
            return null;
        }
        LocalPlayer player = mc.player;
        long now = System.nanoTime();
        double dt = wasActive ? Mth.clamp((now - lastNanos) / 1.0E9, 0.0, 0.1) : 0.0;
        lastNanos = now;

        Vec3 look = Vec3.directionFromRotation(player.getViewXRot(partialTick), player.getViewYRot(partialTick));
        Vector3f l = camera.getLeftVector();
        Vector3f u = camera.getUpVector();
        Vec3 left = new Vec3(l.x(), l.y(), l.z());
        Vec3 up = new Vec3(u.x(), u.y(), u.z());

        // the shoulder glides over when swapped
        double wantSide = FxConfig.get(FxConfig.COMBAT_CAMERA_LEFT) ? -1 : 1;
        side = wasActive ? side + (wantSide - side) * (1 - Math.exp(-dt * 10)) : wantSide;

        double back = BACK[Mth.clamp(FxConfig.get(FxConfig.COMBAT_CAMERA_DISTANCE), 0, BACK.length - 1)];
        // walls, in two steps so a wall at the shoulder only takes the side away and keeps the distance behind: first out
        // to the shoulder, then back from there. The camera comes in at once and goes back out softly.
        Vec3 shoulder = left.scale(-SIDE * side).add(up.scale(UP));
        Vec3 behind = look.scale(-back);
        reachShoulder = ease(reachShoulder, freeFraction(mc, player, eye, shoulder), dt);
        Vec3 pivot = eye.add(shoulder.scale(reachShoulder));
        reachBehind = ease(reachBehind, freeFraction(mc, player, pivot, behind), dt);
        Vec3 position = pivot.add(behind.scale(reachBehind));
        hideBody = position.distanceTo(eye) < HIDE_BODY;

        // the point the player's own look hits; only how far it is eases, the direction follows the mouse exactly
        // (from the real eyes, the ones the game aims from, not the smoothed ones the camera rides on)
        Vec3 aimEye = player.getEyePosition(partialTick);
        double hit = Math.max(AIM_MIN, aimed(mc, player, aimEye, look));
        aimDistance = wasActive ? aimDistance + (hit - aimDistance) * (1 - Math.exp(-dt * 12)) : hit;
        Vec3 target = aimEye.add(look.scale(aimDistance));

        Vec3 d = target.subtract(position);
        if (d.lengthSqr() < 1.0E-6) {
            return null;
        }
        double h = Math.sqrt(d.x * d.x + d.z * d.z);
        active = true;
        float yaw = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG);
        float pitch = (float) (-Mth.atan2(d.y, h) * Mth.RAD_TO_DEG);
        return new Pose(position, yaw, pitch);
    }

    // A wall distance: closer at once, farther softly (snapped on the first frame).
    private static double ease(double current, double free, double dt) {
        return !wasActive || free < current ? free : current + (free - current) * (1 - Math.exp(-dt * 6));
    }

    // How much of offset (0 to 1) is clear of blocks, tested from 8 corners round origin like vanilla's third person.
    private static double freeFraction(Minecraft mc, Entity player, Vec3 origin, Vec3 offset) {
        double length = offset.length();
        if (length < 1.0E-4) {
            return 1;
        }
        double best = length;
        for (int i = 0; i < 8; i++) {
            double fx = ((i & 1) * 2 - 1) * 0.1;
            double fy = ((i >> 1 & 1) * 2 - 1) * 0.1;
            double fz = ((i >> 2 & 1) * 2 - 1) * 0.1;
            Vec3 from = origin.add(fx, fy, fz);
            HitResult r = mc.level.clip(new ClipContext(from, from.add(offset), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
            if (r.getType() != HitResult.Type.MISS) {
                best = Math.min(best, r.getLocation().distanceTo(from));
            }
        }
        return Mth.clamp(best / length, 0, 1);
    }

    // How far along the look the first block or body is (AIM_RANGE when nothing).
    private static double aimed(Minecraft mc, LocalPlayer player, Vec3 eye, Vec3 look) {
        Vec3 end = eye.add(look.scale(AIM_RANGE));
        HitResult block = mc.level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        double distance = block.getType() == HitResult.Type.MISS ? AIM_RANGE : block.getLocation().distanceTo(eye);
        double bodies = Math.min(distance, ENTITY_RANGE);
        Vec3 stop = eye.add(look.scale(bodies));
        AABB box = player.getBoundingBox().expandTowards(look.scale(bodies)).inflate(1);
        EntityHitResult body = ProjectileUtil.getEntityHitResult(player, eye, stop, box,
                e -> !e.isSpectator() && e.isPickable() && !e.isInvisibleTo(player), bodies * bodies);
        return body == null ? distance : body.getLocation().distanceTo(eye);
    }

    // Client tick: the shoulder swap key.
    public static void tick(ClientTickEvent.Post event) {
        while (SWAP_SHOULDER.consumeClick()) {
            if (enabled() && Minecraft.getInstance().screen == null) {
                FxConfig.set(FxConfig.COMBAT_CAMERA_LEFT, !FxConfig.get(FxConfig.COMBAT_CAMERA_LEFT));
            }
        }
    }

    // With the camera right against the head (a wall behind), the player's own body would cover the screen.
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        if (active && hideBody && event.getEntity() == Minecraft.getInstance().player) {
            event.setCanceled(true);
        }
    }

    // Vanilla only draws the crosshair in first person: in the combat camera it is drawn here, the same way.
    public static void renderCrosshair(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.options.hideGui || mc.player == null || mc.screen != null
                || mc.getDebugOverlay().showDebugScreen() || mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK) {
            return;
        }
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        graphics.blitSprite(CROSSHAIR, (graphics.guiWidth() - 15) / 2, (graphics.guiHeight() - 15) / 2, 15, 15);
        RenderSystem.defaultBlendFunc();
    }

    // The first time a world is joined without Shoulder Surfing (Stark 2026-12-03), the player starts in the combat
    // camera, once. After that the F5 they pick is kept.
    public static void onLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        if (shoulderSurfingLoaded() || FxConfig.get(FxConfig.COMBAT_CAMERA_SETUP)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (FxConfig.get(FxConfig.COMBAT_CAMERA) && mc.options.getCameraType() == CameraType.FIRST_PERSON) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        }
        FxConfig.set(FxConfig.COMBAT_CAMERA_SETUP, true);
    }
}
