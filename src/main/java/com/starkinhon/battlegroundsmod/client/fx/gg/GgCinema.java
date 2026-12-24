// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.gg;

import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.client.CutsceneCamera;
import com.starkinhon.battlegroundsmod.client.FaceCutscene;
import com.starkinhon.battlegroundsmod.power.powers.gilgamesh.PortaPlan;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;

// The cutscene of the Porta dos Deuses, for the one casting it and, till the rain starts, whoever is held in its reach: the same shots and cuts as the preview's cinema mode
// (77porta.js, cams.auto). When he lands on the giant sword the camera flies to him and is his own again (Stark 2026-12-24).
public final class GgCinema {
    // He touches the pommel (tick 362 of Porta), and the camera takes a second to reach him.
    private static final double OUT_FROM = 18.1, OUT_TO = 19.4, FOV = 50;
    // The ones it falls on have their own camera back as the first weapons are let go.
    private static final double RUN_FROM = 5.35, RUN_TO = 6;
    // Where he looks when the camera comes back: down at what he did.
    private static final float PITCH = 24;

    // From t on: the camera goes from p to p2 looking from l to l2. lag 0 is a cut, else how fast it catches up.
    private record Take(double t, double lag, Supplier<Vec3> p, Supplier<Vec3> p2, Supplier<Vec3> l, Supplier<Vec3> l2) {
    }

    private static PortaPlan plan;
    private static Take[] takes;
    private static double start, seen, far, rise;
    private static float yaw;
    private static int king;
    private static boolean watcher;
    private static Vec3 at, look;
    // The shot it is on, and how much higher it has to be here to see over what stands in the way.
    private static int on;
    private static double lift;

    private GgCinema() {
    }

    static void start(int owner, PortaPlan p, double from, boolean watching) {
        if (plan != null && !watcher) {
            return;
        }
        if (plan == null) {
            CutsceneCamera.begin("porta");
        }
        plan = p;
        king = owner;
        watcher = watching;
        start = from;
        seen = GgFx.clock();
        Vec3 way = p.c.subtract(p.foot);
        far = way.horizontalDistance();
        rise = way.y;
        yaw = (float) (Mth.atan2(p.fw.z, p.fw.x) * Mth.RAD_TO_DEG) - 90;
        at = null;
        on = -1;
        Supplier<Vec3> k = () -> king().add(0, 1.4, 0);
        takes = new Take[] {
                new Take(0, 0, by(5.5, 2.2, .6), by(8, 1.2, .2), k, k),
                new Take(1.78, 0, w(62, 6, 6), w(74, 4, 4), w(0, 0, 46), w(6, 0, 66)),
                new Take(3.12, 0, w(26, 0, 27), w(84, 6, 14), w(-6, 0, 28), w(-6, 0, 44)),
                new Take(5.15, 0, by(6.4, 2.2, .1), by(5.2, 1.7, .3), k, k),
                new Take(5.98, 0, w(16, 40, 34), w(26, 50, 30), w(20, 0, 26), w(30, 0, 20)),
                new Take(7.35, 0, w(116, 30, 30), w(120, 14, 24), w(30, 0, 22), w(24, 0, 26)),
                new Take(8.85, 0, w(30, -56, 34), w(46, -62, 40), w(48, 0, 10), w(46, 0, 8)),
                new Take(10.35, 0, w(108, -36, 12), w(112, -14, 7), w(50, 0, 42), w(50, 0, 84)),
                new Take(11.7, 0, w(52, 5, 16), w(50.5, 1, 12), w(50, 0, 140), w(50, 0, 140)),
                new Take(14.1, 0, w(106, 30, 5), w(107, 34, 9), w(50, 0, 66), w(50, 0, 38)),
                new Take(14.8, 6, w(107, 34, 9), w(112, 40, 16), w(50, 0, 38), w(50, 0, 34)),
                new Take(16.3, 2.6, w(116, 52, 26), w(112, 74, 46), w(50, 0, 40), w(50, 0, 42))};
    }

    static void stop(int owner) {
        if (king == owner) {
            stop();
        }
    }

    static void stop() {
        if (plan != null) {
            plan = null;
            takes = null;
            CutsceneCamera.end("porta");
        }
    }

    public static boolean active() {
        return plan != null;
    }

    private static double from() {
        return watcher ? RUN_FROM : OUT_FROM;
    }

    private static double to() {
        return watcher ? RUN_TO : OUT_TO;
    }

    private static double age() {
        return GgFx.clock() - start;
    }

    private static Vec3 king() {
        var e = GgFx.level() == null ? null : GgFx.level().getEntity(king);
        return e == null ? plan.foot.add(0, plan.height, 0) : e.getPosition(GgFx.partial());
    }

    // A place of the preview's stage, where the target is 50 blocks ahead: here it can be nearer, farther, higher or lower.
    private static Supplier<Vec3> w(double f, double s, double h) {
        double k = Mth.clamp(f / 50, 0, 1);
        Vec3 v = plan.w(f <= 0 ? f : f < 50 ? f * far / 50 : f + far - 50, s, h).add(0, rise * k, 0);
        return () -> v;
    }

    private static Supplier<Vec3> by(double f, double s, double h) {
        Vec3 v = plan.w(f, s, h).subtract(plan.foot);
        return () -> king().add(v);
    }

    // Every client tick: his look is held the way the attack goes, so that is what he sees when the camera comes back.
    public static void tick() {
        if (plan == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || !player.isAlive() || age() > to() || age() < -1) {
            stop();
            return;
        }
        minecraft.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        minecraft.options.hideGui = age() < from() || CutsceneCamera.savedHideGui();
        if (watcher) {
            return;
        }
        player.setYRot(yaw);
        player.setYHeadRot(yaw);
        player.setXRot(PITCH);
        player.yRotO = yaw;
        player.xRotO = PITCH;
    }

    public static FaceCutscene.Shot shot(float partial) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (plan == null || player == null) {
            return null;
        }
        double t = age(), dt = Mth.clamp(t - (seen - start), 0, .25);
        seen = start + t;
        int i = 0;
        while (i < takes.length - 1 && t >= takes[i + 1].t) {
            i++;
        }
        Take s = takes[i];
        double end = i < takes.length - 1 ? takes[i + 1].t : s.t + 2.6, k = GgFx.smooth((t - s.t) / (end - s.t));
        Vec3 p = s.p.get().lerp(s.p2.get(), k), l = s.l.get().lerp(s.l2.get(), k);
        if (i != on) {
            on = i;
            lift = lift(s);
        }
        p = p.add(0, lift, 0);
        double c = s.lag == 0 || at == null ? 1 : 1 - Math.exp(-dt * s.lag);
        at = at == null ? p : at.lerp(p, c);
        look = look == null ? l : look.lerp(l, c);
        Vec3 way = look.subtract(at), pos = at;
        float y = (float) (Mth.atan2(way.z, way.x) * Mth.RAD_TO_DEG) - 90, x = (float) (-Mth.atan2(way.y, way.horizontalDistance()) * Mth.RAD_TO_DEG);
        double b = GgFx.smooth((t - from()) / (to() - from()));
        if (b > 0) {
            Vec3 own = player.getEyePosition(partial);
            float yaw = player.getViewYRot(partial), pitch = player.getViewXRot(partial);
            if (CutsceneCamera.savedType() != CameraType.FIRST_PERSON) {
                own = own.subtract(Vec3.directionFromRotation(pitch, yaw).scale(4));
            }
            // round him, and with the eyes on him till it is behind his back
            pos = at.lerp(own, b).add(plan.w(0, watcher ? 0 : 26 * Math.sin(b * Math.PI), 0).subtract(plan.foot));
            Vec3 to = look.lerp(player.getEyePosition(partial), watcher ? 0 : Math.min(1, b * 3)).subtract(pos);
            y = (float) (Mth.atan2(to.z, to.x) * Mth.RAD_TO_DEG) - 90;
            x = (float) (-Mth.atan2(to.y, to.horizontalDistance()) * Mth.RAD_TO_DEG);
            float turn = watcher ? (float) b : GgFx.smooth((b - .8) / .2);
            y += Mth.wrapDegrees(yaw - y) * turn;
            x = Mth.lerp(turn, x, pitch);
        }
        return new FaceCutscene.Shot(pos, y, x);
    }

    // The preview's stage is a low town. Here there can be a hill, a wall or a palace between the camera and what it films.
    private static double lift(Take s) {
        for (int up = 0; up <= 48; up += 3) {
            boolean clear = true;
            for (int i = 0; i <= 2 && clear; i++) {
                clear = open(s.p.get().lerp(s.p2.get(), i / 2.0).add(0, up, 0), s.l.get().lerp(s.l2.get(), i / 2.0));
            }
            if (clear) {
                return up;
            }
        }
        return 0;
    }

    // Whether nothing stands in the first three quarters of the way.
    private static boolean open(Vec3 from, Vec3 to) {
        if (GgFx.level() == null) {
            return true;
        }
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int n = (int) Math.ceil(from.distanceTo(to) * 1.5);
        for (int i = 0; i <= n; i++) {
            Vec3 q = from.lerp(to, .75 * i / n);
            if (GgPorta.seen(GgFx.level().getBlockState(p.set(q.x, q.y, q.z)))) {
                return false;
            }
        }
        return true;
    }

    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        if (plan != null) {
            event.setFOV(Mth.lerp(GgFx.smooth((age() - from()) / (to() - from())), FOV, event.getFOV()));
        }
    }

    // The camera is up to 100 blocks from where the sounds are: for him they play at full volume, wherever it goes.
    public static void onSound(PlaySoundEvent event) {
        SoundInstance sound = event.getSound();
        if (plan != null && sound != null && !sound.isRelative() && sound.getLocation().getPath().contains("porta_") && sound.getLocation().getPath().contains("gilgamesh")) {
            event.setSound(new SimpleSoundInstance(sound.getLocation(), SoundSource.PLAYERS, 1, 1, RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
        }
    }
}
