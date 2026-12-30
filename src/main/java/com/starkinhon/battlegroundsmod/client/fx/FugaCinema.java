// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;
import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.client.ShoulderCam;
import com.starkinhon.battlegroundsmod.power.powers.sukuna.Fuga;

import net.minecraft.client.Camera;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

// The camera of the approved preview while Sukuna's arrow forms (forja/sukuna-remake/site/golpes/flecha.js, "volta"), for the
// one casting it only (Stark 2026-12-29: "o ataque vai ter essa camera linda q vc ta mostrando na previa"): one turn round
// him, with no stop and no cut, from his shoulder past his right hand, his front and his left side, and home to his shoulder,
// where the aim is his again. The keys are followed by a smooth curve with a lag, worked out once.
// Positions are in his own frame (feet at 0, facing +z), frozen at the start; his look is held there while it plays so the
// body (which turns with the head) stays where the camera frames it. Walls bring it closer to him.
public final class FugaCinema {
    // seconds; angle round him (0 = behind), distance, height; the point it looks at (side, height, front); field of view
    private static final double[][] KEYS = {{-0.6, 24, 3, 1.77, 0, 1.45, 1.1, 66}, {0, 25, 3, 1.77, 0, 1.45, 1.1, 66}, {0.8, 62, 2.75, 1.6, -0.1, 1.3, 0.7, 60},
            {1.7, 118, 2.25, 1.38, -0.18, 1.2, 0.45, 52}, {2.8, 170, 2.15, 1.25, -0.04, 1.2, 0.45, 48}, {4.1, 208, 2.25, 1.15, 0, 1.24, 0.5, 49},
            {5.5, 240, 2.75, 1.05, 0, 1.38, 0.5, 52}, {6.7, 262, 3.1, 1.2, 0, 1.42, 0.9, 55}, {7.7, 278, 3.3, 1.35, 0, 1.42, 1.15, 57},
            {8.4, 292, 3.4, 1.5, 0, 1.44, 1.4, 59}, {9.2, 328, 3.2, 1.7, 0, 1.44, 2.2, 66}, {9.9, 365, 3, 1.77, 0, 1.4, 3, 70}};
    // The one inside his own expansion (site/golpes/flecha_divina.js, "volta"): it goes up until the whole city shows, burning.
    private static final double[][] BIG = {{-0.6, 24, 3, 1.77, 0, 1.45, 1.1, 66}, {0, 25, 3, 1.77, 0, 1.45, 1.1, 66}, {1, 66, 2.75, 1.6, 0, 1.4, 0.6, 59},
            {2.2, 142, 2.35, 1.42, 0, 1.42, 0.4, 51}, {3.2, 172, 2.2, 1.38, 0, 1.4, 0.4, 47}, {4.1, 184, 2.3, 1.42, 0, 1.32, 0.4, 48}, {4.6, 188, 3.4, 2.6, 0, 1.25, 0.5, 50},
            {5.1, 190.5, 13, 14, 0, 1.1, 0.9, 55}, {5.9, 190, 60, 76, 0, 0.3, 3.5, 64}, {6.8, 188, 82, 105, 0, 0, 6, 68}, {7.6, 190, 80, 101, 0, 0, 6, 68},
            {8.5, 203, 45, 44, 0, 2.6, 9, 65}, {9.4, 224, 29, 13, 0, 4, 11, 61}, {10.3, 241, 25, 6.4, 0, 3.6, 13, 62}, {11.4, 258, 22, 5, 0, 3.4, 14, 65},
            {12.4, 274, 19.5, 4.2, 0, 3.4, 15, 67}, {13.1, 306, 12.5, 3.4, 0, 3.2, 20, 73}, {13.8, 352, 8, 3, 0, 3.6, 42, 79}, {14.4, 370, 7.2, 2.9, 0, 4.6, 66, 80}};
    private static final double LAG = 0.16, STEP = 1 / 60.0;
    // The glide home lasts this: it starts as the camera turns back to his shoulder and is over when the arrow is ready.
    private static final double OUT = 1.25;
    // While the big one bursts, everybody in the expansion sees it from up high (Stark approved it in the preview): from this
    // long after it opened to the end.
    private static final double HIGH_FROM = 0.92, HIGH_FOV = 74;
    private static final String HIGH = "fuga_alto";
    // the first moment comes from where his own camera was
    private static final double IN = 0.7;

    private static final double[][][] PATHS = new double[2][][];
    private static boolean big, high;
    private static int casterId = -1;
    private static double start;
    private static Vec3 feet;
    private static float yaw, pitch;
    // his own camera as it was when he started, and how close the walls let this one get (1 = its own place)
    private static Vec3 fromPosition;
    private static float fromYaw, fromPitch;
    private static double fromFov;
    private static double reach = 1;
    private static long lastNanos;

    private FugaCinema() {
    }

    // The local player started a Fuga (FugaRenderer.receive).
    public static void start(int id, double at, Vec3 feetAt, float yawAt, float pitchAt, boolean bigOne) {
        Minecraft minecraft = Minecraft.getInstance();
        Camera camera = minecraft.gameRenderer.getMainCamera();
        fromPosition = camera.getPosition();
        fromYaw = camera.getYRot();
        fromPitch = camera.getXRot();
        fromFov = -1;
        if (casterId < 0) {
            CutsceneCamera.begin("fuga");
        }
        casterId = id;
        big = bigOne;
        start = at;
        feet = feetAt;
        yaw = yawAt;
        pitch = pitchAt;
        reach = 1;
        lastNanos = 0;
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
        return casterId >= 0 || high();
    }

    private static boolean high() {
        FugaRenderer.Burst b = FugaRenderer.burst();
        // (the simple look has no fire on that scale to see from up there)
        return b != null && b.time() >= HIGH_FROM && UltCena.on();
    }

    private static double outTo() {
        return Fuga.fireTick(big) / 20.0;
    }

    private static double outFrom() {
        return outTo() - OUT;
    }

    // Seconds since he started.
    private static double age() {
        return (FugaRenderer.clock() - start) / 20;
    }

    // Every client tick: holds his look while the camera frames him; from the glide on the HUD, the aim and his own camera
    // underneath are back.
    public static void tick() {
        if (high() != high) {
            high = !high;
            if (high) {
                CutsceneCamera.begin(HIGH);
            } else {
                CutsceneCamera.end(HIGH);
            }
        }
        if (high) {
            Minecraft.getInstance().options.setCameraType(CameraType.THIRD_PERSON_BACK);
            Minecraft.getInstance().options.hideGui = true;
        }
        if (casterId < 0) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || player.getId() != casterId || age() > outTo()) {
            stop();
            return;
        }
        if (age() < outFrom()) {
            minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            minecraft.options.hideGui = true;
            player.setYRot(yaw);
            player.setYHeadRot(yaw);
            player.setXRot(pitch);
            player.yRotO = yaw;
            player.xRotO = pitch;
        } else {
            CutsceneCamera.end("fuga");
        }
    }

    private static double smooth(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    // The curve through the keys (cubic, its slope at a key goes from the one before to the one after).
    private static double[] raw(double[][] KEYS, double t) {
        int i = 0;
        while (i < KEYS.length - 2 && KEYS[i + 1][0] <= t) {
            i++;
        }
        double[] a = KEYS[Math.max(0, i - 1)], b = KEYS[i], c = KEYS[i + 1], d = KEYS[Math.min(KEYS.length - 1, i + 2)], out = new double[7];
        double dt = c[0] - b[0], u = Mth.clamp((t - b[0]) / dt, 0, 1), u2 = u * u, u3 = u2 * u;
        for (int j = 1; j <= 7; j++) {
            double m0 = (c[j] - a[j]) / Math.max(0.01, c[0] - a[0]) * dt, m1 = (d[j] - b[j]) / Math.max(0.01, d[0] - b[0]) * dt;
            out[j - 1] = (2 * u3 - 3 * u2 + 1) * b[j] + (u3 - 2 * u2 + u) * m0 + (3 * u2 - 2 * u3) * c[j] + (u3 - u2) * m1;
        }
        return out;
    }

    private static double[] cinema(double t) {
        boolean far = big && UltCena.on();
        if (big && !far) {
            // the simple look lights no streets: the plain arrow's framing, over the longer time this one takes
            t *= (double) Fuga.fireTick(false) / Fuga.fireTick(true);
        }
        double[][] keys = far ? BIG : KEYS, path = PATHS[far ? 1 : 0];
        if (path == null) {
            int n = (int) ((keys[keys.length - 1][0] + LAG * 8) / STEP) + 1;
            double k = 1 - Math.exp(-STEP / LAG);
            double[][] made = new double[n][];
            made[0] = raw(keys, 0);
            for (int i = 1; i < n; i++) {
                double[] to = raw(keys, i * STEP);
                made[i] = new double[7];
                for (int j = 0; j < 7; j++) {
                    made[i][j] = made[i - 1][j] + (to[j] - made[i - 1][j]) * k;
                }
            }
            path = PATHS[far ? 1 : 0] = made;
        }
        double x = Mth.clamp(t / STEP, 0, path.length - 1.001);
        int i = (int) x;
        double[] out = new double[7];
        for (int j = 0; j < 7; j++) {
            out[j] = Mth.lerp(x - i, path[i][j], path[i + 1][j]);
        }
        return out;
    }

    private static Vec3 toWorld(double x, double y, double z) {
        return feet.add(new Vec3(x, y, z).yRot(-yaw * Mth.DEG_TO_RAD));
    }

    // How much of the frame is the cinema's (1) against his own view (0).
    private static double blend() {
        return 1 - smooth((age() - outFrom()) / (OUT));
    }

    // Closer to what it looks at when a wall stands between: in at once, back out softly.
    private static Vec3 clear(Minecraft minecraft, Vec3 at, Vec3 position) {
        Vec3 way = position.subtract(at);
        double length = way.length(), free = length;
        for (int i = 0; i < 8; i++) {
            Vec3 from = at.add(((i & 1) * 2 - 1) * 0.1, ((i >> 1 & 1) * 2 - 1) * 0.1, ((i >> 2 & 1) * 2 - 1) * 0.1);
            HitResult r = minecraft.level.clip(new ClipContext(from, from.add(way), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, minecraft.player));
            if (r.getType() != HitResult.Type.MISS) {
                free = Math.min(free, r.getLocation().distanceTo(from));
            }
        }
        long now = System.nanoTime();
        double dt = lastNanos == 0 ? 1 : Mth.clamp((now - lastNanos) / 1.0E9, 0, 0.1), want = free / Math.max(length, 1.0E-4);
        lastNanos = now;
        reach = want < reach ? want : reach + (want - reach) * (1 - Math.exp(-dt * 5));
        return at.add(way.scale(reach));
    }

    private static float turn(double k, float from, float to) {
        return from + (float) (Mth.wrapDegrees(to - from) * k);
    }

    // camera: vanilla's own setup of this frame is already in it.
    public static FaceCutscene.Shot shot(Camera camera, float partialTick) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (high()) {
            return above(FugaRenderer.burst());
        }
        if (casterId < 0 || player == null || minecraft.level == null) {
            return null;
        }
        double t = age();
        double[] c = cinema(t);
        double turn = Math.toRadians(c[0]);
        Vec3 at = toWorld(c[3], c[4], c[5]);
        // from the middle of his body, always clear, and out to the camera's place
        Vec3 position = clear(minecraft, feet.add(0, 1.4, 0), toWorld(-Math.sin(turn) * c[1], c[2], -Math.cos(turn) * c[1]));
        Vec3 look = at.subtract(position);
        float camYaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90;
        float camPitch = (float) (-Mth.atan2(look.y, look.horizontalDistance()) * Mth.RAD_TO_DEG);
        double in = smooth(t / IN);
        if (in < 1) {
            position = fromPosition.lerp(position, in);
            camYaw = turn(in, fromYaw, camYaw);
            camPitch = (float) Mth.lerp(in, fromPitch, camPitch);
        }
        double b = blend();
        if (t >= outFrom()) {
            // his own camera, whichever it is: the combat one, the game's or another mod's
            ShoulderCam.Pose own = ShoulderCam.apply(camera, player, partialTick, false, player.getEyePosition(partialTick));
            Vec3 to = own != null ? own.position() : camera.getPosition();
            position = to.lerp(position, b);
            camYaw = turn(b, own != null ? own.yaw() : camera.getYRot(), camYaw);
            camPitch = (float) Mth.lerp(b, own != null ? own.pitch() : camera.getXRot(), camPitch);
        }
        return new FaceCutscene.Shot(position, camYaw, camPitch);
    }

    // Up behind the shot and to its right, backing off and up as it bursts again.
    private static FaceCutscene.Shot above(FugaRenderer.Burst b) {
        double u = slow((b.time() - HIGH_FROM) / (Fuga.BRA - HIGH_FROM)), v = smooth((b.time() - Fuga.SEG + 0.55) / 1.5);
        Vec3 f = b.way(), from = high(b.mid(), f, -216 - 26 * u - 62 * v, 64 + 66 * u + 62 * v, -196 - 22 * u - 56 * v), at = high(b.mid(), f, 0, 40 + 34 * u + 14 * v, 10);
        Vec3 look = at.subtract(from);
        return new FaceCutscene.Shot(from, (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90, (float) (-Mth.atan2(look.y, look.horizontalDistance()) * Mth.RAD_TO_DEG));
    }

    private static Vec3 high(Vec3 mid, Vec3 f, double x, double y, double z) {
        return mid.add(x * f.z + z * f.x, y, -x * f.x + z * f.z);
    }

    private static double slow(double x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * x * (x * (x * 6 - 15) + 10);
    }

    // Rooted while it forms, vanilla would narrow the field of view and push him and the arrow out of the picture.
    public static void onFovModifier(ComputeFovModifierEvent event) {
        if (event.getNewFovModifier() < 1 && FugaRenderer.holding(event.getPlayer().getId())) {
            event.setNewFovModifier(1);
        }
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (event.usedConfiguredFov() && high()) {
            event.setFOV(HIGH_FOV);
            return;
        }
        if (casterId < 0 || !event.usedConfiguredFov()) {
            return;
        }
        if (fromFov < 0) {
            fromFov = event.getFOV();
        }
        double fov = Mth.lerp(smooth(age() / IN), fromFov, cinema(age())[6]);
        event.setFOV(Mth.lerp(blend(), event.getFOV(), fov));
    }
}
