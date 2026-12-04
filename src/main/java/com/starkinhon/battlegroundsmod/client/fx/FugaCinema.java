// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import org.joml.Vector3d;

import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;

// The cinema camera of Sukuna's Fuga (v27, forja/sukuna-fuga/big.js SHOTS[0]), for the one casting it only: the close on
// his face as the four eyes light up, sliding down slowly to the right arm where the flame is born, following the
// ribbons round him and settling on the ball. Stark (2026-12-04, card "Carrega e solta onde mirar"): only the formation
// is a cutscene; at the bow the camera glides back to him so he can aim, and C again lets the arrow go.
// Stark ("as cutscenes são muito duras, parece um player; quero a câmera cinematográfica do Mine"): the path is a smooth
// curve through the keys (Catmull-Rom, almost linear in time so it never stops on them), and on top of it the lag of
// Minecraft's cinematic camera: an exponential average of the path over the last TAU ticks, worked out from the path
// itself (not frame by frame), so it is the same at any frame rate.
// Positions are in his own frame (feet at 0, facing +z, the preview's), frozen at the start; his look is held there
// while it plays so the body (which turns with the head) stays where the camera frames it.
public final class FugaCinema {
    // Preview ticks (the warped pose time, FugaRenderer.poseTime): the keys, then the glide back to his own view.
    private static final double[][] KEYS = {
            // t, position, look at, fov
            {0, 0, 1.66, 1.9, 0, 1.62, 0, 30},
            {10, 0.03, 1.64, 1.6, 0, 1.61, 0, 29},
            {20, -1.0, 1.45, 2.0, -0.45, 1.05, 0.45, 34},
            {30, -1.9, 1.3, 1.7, -0.5, 0.98, 0.35, 34},
            {40, -1.3, 1.25, 2.3, -0.1, 0.97, 0.6, 34},
            {56, -0.9, 1.3, 2.5, 0, 0.98, 0.65, 34}};
    private static final double TAU = 5;
    // Game ticks after the start: the glide back to his own view (the preview cuts to the bow at preview tick 57, game 123).
    private static final double OUT_FROM = 110, OUT_TO = 130;

    private static int casterId = -1;
    private static double start;
    private static Vec3 feet;
    private static float yaw, pitch;

    private FugaCinema() {
    }

    // The local player started a Fuga (FugaRenderer.receive).
    public static void start(int id, double at, Vec3 feetAt, float yawAt, float pitchAt) {
        if (casterId < 0) {
            CutsceneCamera.begin("fuga");
        }
        casterId = id;
        start = at;
        feet = feetAt;
        yaw = yawAt;
        pitch = pitchAt;
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        minecraft.options.hideGui = true;
    }

    // Cut off (the move stopped) or over.
    public static void stop() {
        if (casterId < 0) {
            return;
        }
        casterId = -1;
        CutsceneCamera.end("fuga");
    }

    public static boolean active() {
        return casterId >= 0;
    }

    private static double age() {
        return FugaRenderer.clock() - start;
    }

    // Every client tick: holds his look while the camera frames him, and ends after the glide back.
    public static void tick() {
        if (casterId < 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.getId() != casterId || age() > OUT_TO) {
            stop();
            return;
        }
        if (age() < OUT_FROM) {
            minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            minecraft.options.hideGui = true;
            player.setYRot(yaw);
            player.setYHeadRot(yaw);
            player.setXRot(pitch);
            player.yRotO = yaw;
            player.xRotO = pitch;
        } else {
            // the HUD (the prompt, the cooldowns) comes back as the camera glides home
            minecraft.options.hideGui = CutsceneCamera.savedHideGui();
        }
    }

    private static double smooth(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static double cr(double a, double b, double c, double d, double u) {
        double u2 = u * u, u3 = u2 * u;
        return 0.5 * (2 * b + (-a + c) * u + (2 * a - 5 * b + 4 * c - d) * u2 + (-a + 3 * b - 3 * c + d) * u3);
    }

    // The raw path at preview tick t: 7 numbers (position, look at, fov).
    private static double[] raw(double t) {
        double[] out = new double[7];
        if (t <= KEYS[0][0]) {
            System.arraycopy(KEYS[0], 1, out, 0, 7);
            return out;
        }
        int j = 0;
        while (j < KEYS.length - 2 && t > KEYS[j + 1][0]) {
            j++;
        }
        double[] a = KEYS[Math.max(0, j - 1)], b = KEYS[j], c = KEYS[j + 1], d = KEYS[Math.min(KEYS.length - 1, j + 2)];
        double lin = Mth.clamp((t - b[0]) / Math.max(1.0E-6, c[0] - b[0]), 0, 1);
        double u = smooth(lin) * 0.35 + lin * 0.65;
        for (int k = 0; k < 7; k++) {
            out[k] = cr(a[k + 1], b[k + 1], c[k + 1], d[k + 1], u);
        }
        return out;
    }

    // The smoothed camera at preview tick t (the preview's cinemaCam).
    private static double[] cinema(double t) {
        double t0 = Math.max(0, t - TAU * 5);
        double st = Math.max(0.25, TAU / 8);
        double[] sum = new double[7];
        double w = 0;
        for (double s = t; s >= t0; s -= st) {
            double k = Math.exp(-(t - s) / TAU);
            double[] r = raw(s);
            for (int i = 0; i < 7; i++) {
                sum[i] += r[i] * k;
            }
            w += k;
        }
        double k = Math.exp(-(t - t0) / TAU) * TAU / st;
        double[] r = raw(t0);
        for (int i = 0; i < 7; i++) {
            sum[i] += r[i] * k;
        }
        w += k;
        for (int i = 0; i < 7; i++) {
            sum[i] /= w;
        }
        return sum;
    }

    private static Vec3 toWorld(double x, double y, double z) {
        return feet.add(new Vec3(x, y, z).yRot(-yaw * Mth.DEG_TO_RAD));
    }

    // How much of the frame is the cinema's (1) against his own view (0).
    private static double blend() {
        return 1 - smooth((age() - OUT_FROM) / (OUT_TO - OUT_FROM));
    }

    public static FaceCutscene.Shot shot(float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        if (casterId < 0 || minecraft.player == null) {
            return null;
        }
        double[] c = cinema(FugaRenderer.poseTime(age()));
        Vec3 position = toWorld(c[0], c[1], c[2]);
        Vec3 look = toWorld(c[3], c[4], c[5]).subtract(position);
        float camYaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90;
        float camPitch = (float) (-Mth.atan2(look.y, look.horizontalDistance()) * Mth.RAD_TO_DEG);
        double b = blend();
        if (b < 1) {
            LocalPlayer viewer = minecraft.player;
            Vec3 own = viewer.getEyePosition(partialTick);
            float ownYaw = viewer.getViewYRot(partialTick);
            float ownPitch = viewer.getViewXRot(partialTick);
            position = own.lerp(position, b);
            camYaw = ownYaw + (float) (Mth.wrapDegrees(camYaw - ownYaw) * b);
            camPitch = (float) Mth.lerp(b, ownPitch, camPitch);
        }
        return new FaceCutscene.Shot(position, camYaw, camPitch);
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (casterId < 0) {
            return;
        }
        double[] c = cinema(FugaRenderer.poseTime(age()));
        event.setFOV(Mth.lerp(blend(), event.getFOV(), c[6]));
    }
}
