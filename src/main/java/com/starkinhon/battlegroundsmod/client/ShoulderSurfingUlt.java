// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import java.lang.reflect.Method;

import com.mojang.logging.LogUtils;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// The light camera of the big attacks (UltCena.ombro) and of the Gears 3, 4 and 5 (GearCamera) on top of Shoulder Surfing's camera (Stark 2026-12-28), so whoever
// plays with that mod sees it too. Shoulder Surfing places its camera as always, with the player's own distance, side and
// smoothness; the attack only adds to that place, from nothing back to nothing.
//
// Shoulder Surfing picks blocks and bodies along the camera, so the camera is only moved while the frame is drawn: once
// it is over the camera goes back to where Shoulder Surfing left it, and every pick reads that one. The crosshair is drawn
// here meanwhile, on the point it was already aiming at.
public final class ShoulderSurfingUlt {
    private static final double AIM_RANGE = 64;

    // What CameraMixin offers to put the camera somewhere.
    public interface Mover {
        void soulsbattlegrounds$place(Vec3 position, float yaw, float pitch);
    }

    private static boolean moved;
    private static boolean wasMoved;
    private static double reach = 1;
    private static long lastNanos;
    // where Shoulder Surfing left the camera this frame
    private static Vec3 basePosition = Vec3.ZERO;
    private static float baseYaw;
    private static float basePitch;

    private static boolean looked;
    private static Method instance;
    private static Method shoulder;
    private static Method renderer;
    private static Method visible;
    private static Method dynamic;

    private ShoulderSurfingUlt() {
    }

    // At the end of the camera's setup, after Shoulder Surfing: null leaves its camera alone.
    public static ShoulderCam.Pose apply(Camera camera, Entity entity, float partialTick, boolean reverse) {
        wasMoved = moved;
        moved = false;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (reverse || player == null || entity != player || mc.level == null || !ShoulderCam.shoulderSurfingLoaded()
                || mc.options.getCameraType() != CameraType.THIRD_PERSON_BACK || player.isSleeping() || player.isSpectator()) {
            return null;
        }
        float[] ult = GearCamera.add(partialTick, 1);
        if (ult == null) {
            return null;
        }
        long now = System.nanoTime();
        double dt = wasMoved ? Mth.clamp((now - lastNanos) / 1.0E9, 0.0, 0.1) : 0.0;
        lastNanos = now;

        basePosition = camera.getPosition();
        baseYaw = camera.getYRot();
        basePitch = camera.getXRot();
        // its place seen from the eyes: how far to the side, up and behind
        Vec3 eye = player.getEyePosition(partialTick);
        Vec3 from = basePosition.subtract(eye);
        Vec3 look = new Vec3(camera.getLookVector()), left = new Vec3(camera.getLeftVector()), up = new Vec3(camera.getUpVector());
        double side = from.dot(left), high = from.dot(up), back = -from.dot(look);
        // away from the shoulder it already is on (to the right when it is right behind the player)
        double away = side > .05 ? 1 : -1;
        float round = (float) Math.toDegrees(ult[5]), yaw = baseYaw + round, pitch = basePitch * (1 - Math.min(1, Math.abs(ult[5])));
        if (round != 0) {
            // round to their front, looking level: the shoulder turns with it
            left = Vec3.directionFromRotation(0, yaw - 90);
            up = Vec3.directionFromRotation(pitch - 90, yaw);
        }
        float tilt = Math.min(ult[3], pitch + 85);
        tilt = Math.max(tilt, Math.max(-15, pitch - 85));
        Vec3 orbit = Vec3.directionFromRotation(pitch - tilt * ult[4], yaw);
        Vec3 target = eye.add(left.scale(side + ult[1] * away)).add(up.scale(high + ult[2])).subtract(orbit.scale(back + ult[0]));
        // walls: only the way from its place to the new one, so close to a wall it stays where Shoulder Surfing had it
        Vec3 way = target.subtract(basePosition);
        double free = ShoulderCam.freeFraction(mc, player, basePosition, way);
        reach = !wasMoved || free < reach ? free : reach + (free - reach) * (1 - Math.exp(-dt * 6));
        moved = true;
        return new ShoulderCam.Pose(basePosition.add(way.scale(reach)), yaw, pitch - tilt);
    }

    // ---------- its own view, for a move that turns the player's (KaminariFx) ----------

    // Shoulder Surfing keeps where its camera looks apart from the player: turning the player alone leaves it behind.
    private static boolean viewLooked;
    private static Method camera;
    private static Method getPitch;
    private static Method setPitch;
    private static Method getYaw;
    private static Method setYaw;

    // Where its camera looks (pitch, yaw), or null when it is not the one on.
    public static float[] view() {
        Object cam = cameraOf();
        if (cam == null) {
            return null;
        }
        try {
            return new float[] {(Float) getPitch.invoke(cam), (Float) getYaw.invoke(cam)};
        } catch (Throwable e) {
            return null;
        }
    }

    public static void pitch(float x) {
        Object cam = cameraOf();
        if (cam != null) {
            try {
                setPitch.invoke(cam, x);
            } catch (Throwable e) {
                // another version: its view stays where the mouse left it
            }
        }
    }

    public static void yaw(float y) {
        Object cam = cameraOf();
        if (cam != null) {
            try {
                setYaw.invoke(cam, y);
            } catch (Throwable e) {
                // another version: its view stays where the mouse left it
            }
        }
    }

    private static Object cameraOf() {
        if (!ShoulderCam.shoulderSurfingLoaded() || Minecraft.getInstance().options.getCameraType() != CameraType.THIRD_PERSON_BACK || crosshair() == null) {
            return null;
        }
        if (!viewLooked) {
            viewLooked = true;
            try {
                Method get = Class.forName("com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing").getMethod("getCamera");
                Class<?> type = get.getReturnType();
                getPitch = type.getMethod("getXRot");
                setPitch = type.getMethod("setXRot", float.class);
                getYaw = type.getMethod("getYRot");
                setYaw = type.getMethod("setYRot", float.class);
                camera = get;
            } catch (Throwable e) {
                LogUtils.getLogger().warn("Souls: Shoulder Surfing's view can't be turned ({})", e.toString());
            }
        }
        try {
            return camera == null ? null : camera.invoke(instance.invoke(null));
        } catch (Throwable e) {
            return null;
        }
    }

    // No light camera this frame (a cutscene, first person, the vanilla view).
    public static void none() {
        moved = false;
    }

    // The frame was drawn: Shoulder Surfing gets its camera back for its picks.
    public static void onFrameEnd(RenderFrameEvent.Post event) {
        if (moved) {
            ((Mover) Minecraft.getInstance().gameRenderer.getMainCamera()).soulsbattlegrounds$place(basePosition, baseYaw, basePitch);
        }
    }

    // Shoulder Surfing draws its crosshair for the camera it knows: while ours is on, it is drawn here instead.
    public static void onLayer(RenderGuiLayerEvent.Pre event) {
        if (!moved || !event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        event.setCanceled(true);
        if (mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) {
            return;
        }
        Object crosshair = crosshair();
        if (crosshair == null || !ask(visible, crosshair, true)) {
            return;
        }
        Vec3 from = basePosition, look = Vec3.directionFromRotation(basePitch, baseYaw);
        if (ask(dynamic, crosshair, false)) {
            // the dynamic one marks what the player's own look hits
            float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            from = player.getEyePosition(partial);
            look = Vec3.directionFromRotation(player.getViewXRot(partial), player.getViewYRot(partial));
        }
        Vec3 point = from.add(look.scale(ShoulderCam.aimed(mc, player, from, look, AIM_RANGE)));
        ShoulderCam.drawCrosshair(event.getGuiGraphics(), mc.gameRenderer.getMainCamera(), point);
    }

    // Its crosshair, or null in the plain third person (no crosshair there). By reflection, like ShoulderSurfingSetup.
    private static Object crosshair() {
        if (!looked) {
            looked = true;
            try {
                Class<?> api = Class.forName("com.github.exopandora.shouldersurfing.api.client.IShoulderSurfing");
                Method getRenderer = api.getMethod("getCrosshairRenderer");
                Class<?> type = getRenderer.getReturnType();
                // versions 5 and up, then 4
                visible = method(type, "isCrosshairVisible");
                if (visible == null) {
                    visible = method(type, "doRenderCrosshair");
                }
                dynamic = method(type, "isCrosshairDynamic");
                if (dynamic == null) {
                    dynamic = method(type, "isCrosshairDynamic", Entity.class);
                }
                shoulder = api.getMethod("isShoulderSurfing");
                renderer = getRenderer;
                instance = instanceOf(api);
            } catch (Throwable e) {
                LogUtils.getLogger().warn("Souls: Shoulder Surfing's crosshair can't be read ({})", e.toString());
            }
        }
        if (instance == null) {
            return null;
        }
        try {
            Object mod = instance.invoke(null);
            return (Boolean) shoulder.invoke(mod) ? renderer.invoke(mod) : null;
        } catch (Throwable e) {
            return null;
        }
    }

    // Version 5 has it on the interface, version 4 on a class beside it.
    private static Method instanceOf(Class<?> api) throws ReflectiveOperationException {
        Method m = method(api, "getInstance");
        return m != null ? m : Class.forName("com.github.exopandora.shouldersurfing.api.client.ShoulderSurfing").getMethod("getInstance");
    }

    private static Method method(Class<?> type, String name, Class<?>... args) {
        try {
            return type.getMethod(name, args);
        } catch (NoSuchMethodException e) {
            return null;
        }
    }

    private static boolean ask(Method m, Object on, boolean otherwise) {
        if (m == null) {
            return otherwise;
        }
        try {
            return (Boolean) (m.getParameterCount() == 0 ? m.invoke(on) : m.invoke(on, Minecraft.getInstance().player));
        } catch (Throwable e) {
            return otherwise;
        }
    }
}
