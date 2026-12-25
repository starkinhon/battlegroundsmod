// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.HashMap;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.network.ModPayloads;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

// The Hand of the Ruler while he holds it (preview 82mao.js, 83maoctl.js): the server says where it is each tick, here it closes
// its fingers, bends to where it goes and is eaten by its own smoke.
public final class JwMao {
    private static final float S = 1.6f;
    private static final Vector3f OFF = new Vector3f(0, 4.1f, 1.62f).mul(S);
    // fingers in degrees (base, middle, tip; index to thumb) and how much each opens
    private static final float[] OPEN = {-14, 6, 8, -16, 5, 8, -14, 6, 8, -12, 8, 10, -16, 4, 6, -7, -1, 5, 11, 6},
            CAGE = {34, 58, 44, 36, 58, 46, 38, 60, 46, 42, 62, 46, 44, 34, 36, -3, 0, 3, 7, 0}, CRUSH = {52, 74, 50, 54, 74, 50, 56, 76, 50, 60, 78, 50, 60, 46, 42, 1, 0, -1, 0, 0};
    private static final float[] JOINTS = joints();
    private static final Map<Integer, Hand> HANDS = new HashMap<>();

    private static final class Hand {
        Vec3 g0, g;
        final float[] a0 = new float[3], a = new float[3];
        float y0, y1, hot, seconds, age, smoke, wait;
        int stage, held = -1;
        double at, last;
        Vec3 v = Vec3.ZERO, arm;
        final Matrix4f m = new Matrix4f();
        Vec3 drawn;
    }

    private JwMao() {
    }

    private static float[] joints() {
        float[][] b = {{1.32f, 3.50f, -.05f}, {.44f, 3.78f, -.08f}, {-.46f, 3.60f, -.06f}, {-1.28f, 3.14f, 0}, {.95f, .72f, .30f}},
                d = {{.17f, 1, 0}, {.03f, 1, 0}, {-.11f, 1, 0}, {-.27f, 1, 0}, {.86f, .72f, .20f}}, l = {{1.72f, 1.16f}, {1.95f, 1.34f}, {1.80f, 1.24f}, {1.40f, .94f}, {1.62f, 1.30f}};
        float[] o = new float[45];
        for (int f = 0; f < 5; f++) {
            Vector3f p = new Vector3f(b[f]), q = new Vector3f(d[f]).normalize();
            for (int j = 0; j < 3; j++) {
                o[f * 9 + j * 3] = p.x;
                o[f * 9 + j * 3 + 1] = p.y;
                o[f * 9 + j * 3 + 2] = p.z;
                if (j < 2) {
                    p.fma(l[f][j], q);
                }
            }
        }
        return o;
    }

    static void receive(int id, Vec3 pos, float[] f) {
        Hand h = HANDS.get(id);
        boolean fresh = h == null || f[3] == 0 && h.stage != 0;
        if (fresh) {
            HANDS.put(id, h = new Hand());
            h.g = pos;
            System.arraycopy(f, 0, h.a, 0, 3);
            h.y1 = f[7];
        }
        h.g0 = h.g;
        h.g = pos;
        System.arraycopy(h.a, 0, h.a0, 0, 3);
        System.arraycopy(f, 0, h.a, 0, 3);
        h.y0 = h.y1;
        h.y1 = f[7];
        if (h.stage != (int) f[3]) {
            h.stage = (int) f[3];
            h.seconds = 0;
        }
        h.held = (int) f[5];
        h.hot = Math.max(h.hot, f[6]);
        h.last = h.at;
        h.at = JwFx.clock();
    }

    static void army(int id, Vec3 pos, float[] f) {
    }

    // The arm that leads it: his own follows where the hand is.
    static void pose(LivingEntity e, PlayerModel<?> model, float partial) {
        Hand h = HANDS.get(e.getId());
        if (h == null || h.drawn == null) {
            return;
        }
        float k = Math.min(1, h.age * 9) * (h.stage == 3 ? Mth.clamp(1 - (h.seconds - .2f) / .3f, 0, 1) : 1);
        Vec3 d = h.drawn.subtract(e.getEyePosition(partial));
        float body = Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot), yaw = Mth.wrapDegrees((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90 - body);
        float up = (float) Mth.atan2(d.y + .3, d.horizontalDistance());
        model.rightArm.xRot = Mth.lerp(k, model.rightArm.xRot, -Mth.HALF_PI - up + (h.stage == 2 ? -.7f : 0));
        model.rightArm.yRot = Mth.lerp(k, model.rightArm.yRot, Mth.clamp(yaw, -100, 60) * Mth.DEG_TO_RAD);
        model.rightArm.zRot = Mth.lerp(k, model.rightArm.zRot, 0);
        model.leftArm.zRot = Mth.lerp(k, model.leftArm.zRot, -.25f);
    }

    // The wheel, while it is out.
    public static void onScroll(InputEvent.MouseScrollingEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) {
            return;
        }
        Hand h = HANDS.get(mc.player.getId());
        if (h == null || h.stage >= 2) {
            return;
        }
        event.setCanceled(true);
        if (event.getScrollDeltaY() != 0) {
            PacketDistributor.sendToServer(new ModPayloads.JwAsk(JwNet.ASK_SCROLL, new float[] {(float) event.getScrollDeltaY()}, ""));
        }
    }

    static void tick(ClientLevel level) {
    }

    private static float out(float k, float e) {
        return 1 - (float) Math.pow(1 - Mth.clamp(k, 0, 1), e);
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
        HANDS.values().removeIf(h -> h.stage == 3 ? h.seconds > 1.05f : T - h.at > 1.5);
        for (Hand h : HANDS.values()) {
            h.age += dt;
            h.seconds += dt;
            h.hot *= Math.max(0, 1 - dt * 3.2f);
            float q = (float) Mth.clamp((T - h.at) * 20, 0, 1);
            Vec3 g = h.g0.lerp(h.g, q);
            float th = Mth.lerp(q, h.a0[0], h.a[0]), hy = h.a0[1] + (float) Math.IEEEremainder(h.a[1] - h.a0[1], Math.PI * 2) * q, ro = Mth.lerp(q, h.a0[2], h.a[2]);
            Matrix4f turn = new Matrix4f().rotateY(hy).rotateX(th).rotateZ(ro);
            Vector3f off = turn.transformPosition(new Vector3f(OFF));
            float y0 = h.stage == 0 ? -10 * (float) Math.pow(1 - Mth.clamp(h.age / .22f, 0, 1), 2.6) : 0;
            Vec3 p = g.add(-off.x, -off.y + y0, -off.z);
            JwGl.Scene o = JwGl.WORLD;
            h.m.translation((float) (p.x - o.x), (float) (p.y - o.y), (float) (p.z - o.z)).mul(turn).scale(S);
            Vec3 now = g.add(0, y0, 0);
            if (h.drawn != null && dt > .0005f) {
                Vec3 v = now.subtract(h.drawn).scale(1 / dt);
                if (v.length() < 160) {
                    h.v = h.v.lerp(v, Math.min(1, dt * 12));
                }
            }
            h.drawn = now;
            float grown = h.stage == 0 ? Math.min(1, h.age / .22f * 1.6f) : 1, gone = h.stage == 3 ? Mth.clamp((h.seconds - .15f) / .6f, 0, 1) : 0;
            float eat = gone * gone * (3 - 2 * gone);
            float[] a = h.stage == 0 || h.stage == 1 ? mix(OPEN, CAGE, out((h.age - .22f) / .12f, 2.6f)) : h.stage == 2 ? mix(CAGE, CRUSH, out(h.seconds / .08f, 3)) : OPEN;
            float[] A = new float[15], B = new float[5];
            float t = (float) (T % 3600);
            for (int f = 0; f < 5; f++) {
                for (int j = 0; j < 3; j++) {
                    A[f * 3 + j] = (a[f * 3 + j] + 1.6f * Mth.sin(t * 2.1f + f * 1.3f + j)) * Mth.DEG_TO_RAD;
                }
                B[f] = a[15 + f] * Mth.DEG_TO_RAD;
            }
            float sp = (float) h.v.length(), drag = -Math.min(.045f, 1 / (sp + 1));
            for (String name : new String[] {"mao", "mao_fumo"}) {
                JwGl.Draw d = JwGl.add(name, o);
                d.model.set(h.m);
                d.far = (float) now.distanceTo(cam);
                d.set("uA", A);
                d.set("uAb", B);
                d.set("uJ", JOINTS);
                d.set("uK", grown);
                d.set("uTm", t);
                d.set("uHot", h.hot);
                d.set("uDr", (float) h.v.x * drag, (float) h.v.y * drag, (float) h.v.z * drag);
                d.set("uFz", .46f + 1.1f * gone);
                d.set("uX", eat);
            }
            Vector3f lamp = h.m.transformPosition(new Vector3f(0, 3.4f, 1.2f));
            JwLamps.add(new Vec3(lamp.x + o.x, lamp.y + o.y, lamp.z + o.z), 9 * S, (.55f + 1.6f * h.hot) * grown * (1 - eat), JwLamps.BLUE);
            smoke(level, h, dt, sp, hy, g);
        }
    }

    private static float[] mix(float[] a, float[] b, float k) {
        float[] o = new float[a.length];
        for (int i = 0; i < o.length; i++) {
            o[i] = Mth.lerp(k, a[i], b[i]);
        }
        return o;
    }

    // It never stops coming apart; the arm of smoke comes out of the ground between him and it, and its pool follows.
    private static void smoke(ClientLevel level, Hand h, float dt, float sp, float hy, Vec3 g) {
        JwGl.Scene o = JwGl.WORLD;
        h.smoke += dt * (240 + Math.min(360, sp * 8));
        for (; h.smoke > 1; h.smoke--) {
            float y = JwParts.rr(-5, 5.5f), r = y > 3 ? 1.7f : y < 0 ? 1.1f : 1.4f;
            if (y > .8f && JwParts.RND.nextFloat() < .55f) {
                continue;
            }
            Vector3f p = h.m.transformPosition(new Vector3f(JwParts.rr(-r, r), y, JwParts.rr(-.6f, .7f)));
            JwParts.wisp(new Vec3(p.x + o.x, p.y + o.y, p.z + o.z), h.v.scale(.1).add(JwParts.rr(-.5, .5), JwParts.rr(.5, 1.8), JwParts.rr(-.5, .5)), JwParts.rr(.5, 1.25) * (y < 0 ? 1.4f : .6f),
                    JwParts.rr(.45, .95), JwParts.RND.nextFloat() < .25f ? .9f : .35f);
        }
        if (h.stage > 1) {
            return;
        }
        Vec3 b = new Vec3(g.x - Math.sin(hy) * 7, g.y, g.z - Math.cos(hy) * 7);
        double f = com.starkinhon.battlegroundsmod.power.powers.jinwoo.Terreno.floor(level, b.x, b.y, b.z);
        if (Double.isNaN(f)) {
            return;
        }
        b = new Vec3(b.x, f, b.z);
        h.wait -= dt;
        if (h.arm == null || h.arm.distanceTo(b) > 3.2 || h.wait <= 0) {
            h.arm = b;
            h.wait = .55f;
            JwFx.pool(b, h.stage == 0 ? 3.8f : 2.3f, .8f, .2f);
        }
        Vector3f w = h.m.transformPosition(new Vector3f(0, 0, 0));
        Vec3 wrist = new Vec3(w.x + o.x, w.y + o.y, w.z + o.z);
        for (int i = 0; i < 2; i++) {
            Vec3 q = b.lerp(wrist, JwParts.RND.nextFloat() * .8f);
            JwParts.wisp(q.add(JwParts.rr(-.7, .7), JwParts.rr(-.3, .3), JwParts.rr(-.7, .7)), wrist.subtract(q).scale(.45).add(0, .8, 0), JwParts.rr(.6, 1.3), JwParts.rr(.35, .6), .3f);
        }
    }

    static boolean active() {
        return !HANDS.isEmpty();
    }

    static void clear() {
        HANDS.clear();
    }
}
