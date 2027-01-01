// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import static com.starkinhon.battlegroundsmod.client.fx.DbFx.bb;
import static com.starkinhon.battlegroundsmod.client.fx.DbFx.dsk;
import static com.starkinhon.battlegroundsmod.client.fx.DbFx.rel;
import static com.starkinhon.battlegroundsmod.client.fx.DbFx.rib;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.fx.Smoke;
import com.starkinhon.battlegroundsmod.power.powers.sub.jj.TodoNet;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

// Todo's effects, ported from the approved preview (forja/todo-kit/todo-shinjuku.html and shinjuku-todo.js) number by
// number after Stark's test on 2026-11-28 ("quero no Todo de verdade, em todas as técnicas"):
//  - the clap (claps.add, CLAP_F): a thin white ring in the world facing where he looks (each one tilted up to 0.15,
//    turned at random), its width changing round it, tearing into pieces as it opens (0.3 to 0.3 + 1.6, big 2.4, easeOut3)
//    over 0.22 s (big 0.32), with 6 (big 9) thin white streaks out of its middle, each with its own angle, length and
//    delay, and the screen's shock ring (0.2, big 0.35);
//  - the swap (swapFx.swap, GRING_F): a ring lying on the ground under both places (radius 0.9 of its square, 0.4 to
//    0.4 + 1.4..2.0 in 0.35 s) and a thin white line joining them 1.1 up for 2 frames;
//  - the body that left (afters.add): TodoAfter;
//  - the Hold Z's marker (makeMark): four white L brackets on the ground round the one chosen, turning;
//  - a hit (hitFx + makeFlash): the flash, the screen's shock ring, a shake and one manga frame on a big one;
//  - the V's contact (phase 'contato'): the target squashed while the shake grows.
public final class TodoFx {
    private static final float[] WHITE = {1, 1, 1};
    private static final float[] RED = FxDraw.rgb(0xFF2A3A);
    private static final float[] PALE_BLUE = {0.86f, 0.92f, 1f};

    private static final class Fx {
        final int kind;
        final int id;
        final Vec3 pos;
        final Vec3 dir;
        final float a;
        final float b;
        final float c;
        final double born;
        Object data;

        Fx(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c, double born) {
            this.kind = kind;
            this.id = id;
            this.pos = pos;
            this.dir = dir;
            this.a = a;
            this.b = b;
            this.c = c;
            this.born = born;
        }
    }

    // The clap's ring: its frame (right, up, facing; tilted and turned), width, seed, and its streaks.
    private record Clap(Vector3f u, Vector3f v, float w, float seed, float grow, float life, Vector3f su, Vector3f sv, float[][] streaks) {
    }

    // The two rings of a swap (each on the ground under its place, with its own growth and seed).
    private record Swap(Vec3 ringA, Vec3 ringB, float growA, float growB, float seedA, float seedB) {
    }

    private static final List<Fx> SHOTS = new ArrayList<>();
    private static final Map<Integer, Fx> MARKS = new HashMap<>();
    // id -> {born, ticks}
    private static final Map<Integer, double[]> SQUASH = new HashMap<>();
    private static final java.util.Set<Integer> SQUASHED = new java.util.HashSet<>();
    private static long shookAt = -1;

    private TodoFx() {
    }

    static boolean handles(int kind) {
        return TodoNet.has(kind);
    }

    static boolean active() {
        return !SHOTS.isEmpty() || !MARKS.isEmpty() || !SQUASH.isEmpty();
    }

    static void clear() {
        SHOTS.clear();
        MARKS.clear();
        SQUASH.clear();
        TodoAfter.clear();
    }

    private static float rnd() {
        return (float) Math.random();
    }

    // How strongly it is felt here (the screen effects of DbFx.screen: full up to 20 blocks, gone at 60).
    private static float near(Vec3 pos) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.cameraEntity == null) {
            return 0;
        }
        double d = mc.cameraEntity.position().distanceTo(pos);
        return (float) Mth.clamp(1 - (d - 20) / 40, 0, 1);
    }

    // The preview's shake(a): a kick that dies down at 1.4 a second.
    private static void shake(float amount, float near) {
        if (amount * near > 0.01f) {
            ScreenShake.start(amount * near, Math.max(3, Math.round(amount / 1.4f * 20)));
        }
    }

    private static void shock(Vec3 pos, float pow, int color, float near) {
        if (near > 0 && pow > 0) {
            ScreenFx.shockRing(pos, pow, color, 0.55f, 0.35f);
        }
    }

    static void receive(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c) {
        if (com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.freeza() && (kind == TodoNet.AFTER || kind == TodoNet.MARK && a > 0)) {
            // the new look (fx/ult/AtoTodo) has no copy left behind, and its own hand over the head
            return;
        }
        double now = ScreenFx.now();
        float near = near(pos);
        Fx f = new Fx(kind, id, pos, dir, a, b, c, now);
        switch (kind) {
            case TodoNet.CLAP -> {
                if (b == 1) {
                    // The fake clap: only the flash between the hands and a little shake, no ring.
                    shake(0.15f, near);
                } else {
                    f.data = clap(dir, a == 1);
                    shock(pos, a == 1 ? 0.35f : 0.2f, 0xFFFFFF, near);
                }
            }
            case TodoNet.SWAP -> f.data = new Swap(ground(pos), ground(pos.add(dir)), 1.4f + 0.6f * rnd(), 1.4f + 0.6f * rnd(), rnd() * 9,
                    rnd() * 9);
            case TodoNet.AFTER -> {
                TodoAfter.add(id, pos, dir, rnd());
                return;
            }
            case TodoNet.MARK -> {
                if (a <= 0) {
                    MARKS.remove(id);
                } else {
                    Fx old = MARKS.get(id);
                    // the same mark held on: it keeps its turn
                    MARKS.put(id, old != null && now - old.born < old.a + 2 ? new Fx(kind, id, pos, dir, a + (float) (now - old.born), b, c, old.born) : f);
                }
                return;
            }
            case TodoNet.HIT -> {
                boolean big = a == 1;
                boolean red = ((int) c & 2) != 0;
                if (((int) c & 16) == 0) {
                    shock(pos, big ? 0.9f : 0.4f, red ? 0xFF2A3A : 0xFFFFFF, near);
                }
                shake(Math.max(big ? 0.7f : 0.3f, b), near);
                if (big && near > 0) {
                    // one manga frame (the preview's IMPACT pass: ink on paper, the tint at 14 %)
                    ScreenFx.impactFrame(new int[] {3}, 1, red ? 0xFF2030 : 0xFFFFFF, pos, 0);
                }
                if (((int) c & 1) != 0) {
                    DbFx.screen(61, pos);
                }
                if (((int) c & 8) != 0) {
                    // no flash at pos (the Shift+V's start: only the speed lines and the shake)
                    return;
                }
            }
            case TodoNet.SHOCK -> {
                shock(pos, a, (int) b, near);
                shake(c, near);
                return;
            }
            case TodoNet.DUST -> {
                dust((int) a, pos, dir, (int) b, c);
                return;
            }
            case TodoNet.SQUASH -> {
                if (a <= 0) {
                    SQUASH.remove(id);
                } else {
                    SQUASH.put(id, new double[] {now, a});
                }
                return;
            }
            default -> {
                return;
            }
        }
        SHOTS.add(f);
    }

    private static void dust(int which, Vec3 pos, Vec3 dir, int color, float k) {
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        switch (which) {
            case TodoNet.WAVE -> Smoke.groundWave(level, pos, color, k);
            case TodoNet.KICK -> Smoke.kick(level, pos, dir, color, k, k * 0.85, k, Math.round(k * 11));
            case TodoNet.DASH -> Smoke.dashTrail(level, pos, dir, color, (int) k);
            default -> Smoke.bulletTrail(level, pos, pos.add(dir), color, k);
        }
    }

    // The ground under a point (the preview's groundAt), looking 24 blocks down; nothing there: the point itself.
    private static Vec3 ground(Vec3 p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.cameraEntity == null) {
            return p;
        }
        Vec3 from = p.add(0, 0.6, 0);
        HitResult hit = mc.level.clip(new ClipContext(from, from.add(0, -24, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                mc.cameraEntity));
        return hit.getType() == HitResult.Type.MISS ? p : hit.getLocation();
    }

    private static Clap clap(Vec3 facing, boolean big) {
        Vector3f n0 = new Vector3f((float) facing.x, 0, (float) facing.z);
        if (n0.lengthSquared() < 1.0E-4f) {
            n0.set(0, 0, 1);
        }
        n0.normalize();
        Vector3f up = new Vector3f(0, 1, 0);
        Vector3f r0 = new Vector3f(up).cross(n0).normalize();
        // m.rotation.set(rnd * 0.3 - 0.15, facing + rnd * 0.3 - 0.15, rnd * 3): Rx Ry Rz in the body's frame
        Matrix3f frame = new Matrix3f(r0, up, n0);
        Matrix3f m = new Matrix3f(frame).rotateXYZ(rnd() * 0.3f - 0.15f, rnd() * 0.3f - 0.15f, rnd() * 3);
        Vector3f u = m.transform(new Vector3f(1, 0, 0));
        Vector3f v = m.transform(new Vector3f(0, 1, 0));
        int n = big ? 9 : 6;
        float[][] streaks = new float[n][];
        for (int i = 0; i < n; i++) {
            // angle, length, width, delay (s)
            streaks[i] = new float[] {rnd() * Mth.TWO_PI, 0.25f + 0.5f * rnd(), 0.018f + 0.012f * rnd(), rnd() * 0.04f};
        }
        return new Clap(u, v, 0.05f + 0.03f * rnd(), rnd() * 9, big ? 2.4f : 1.6f, big ? 0.32f : 0.22f, r0, up, streaks);
    }

    private static float easeOut3(float x) {
        float t = Mth.clamp(x, 0, 1);
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    private static float fract(float x) {
        return x - (float) Math.floor(x);
    }

    private static double life(Fx f) {
        return switch (f.kind) {
            case TodoNet.CLAP -> f.data instanceof Clap cl ? cl.life() * 20 + 1 : 4;
            case TodoNet.SWAP -> 7.5;
            case TodoNet.HIT -> ((int) f.c & 4) != 0 ? 6.5 : 4.5;
            default -> 10;
        };
    }

    static void draw(double now, float partial) {
        if (DbFx.pass) {
            SHOTS.removeIf(f -> now - f.born > life(f));
            // a mark can sit on one of his stones too (the Z held on a stone)
            MARKS.values().removeIf(f -> now - f.born > f.a + 1 || !(FxAnchor.entity(f.id) instanceof Entity e) || !e.isAlive());
            SQUASH.values().removeIf(s -> now - s[0] > s[1] + 1);
        }
        for (Fx f : SHOTS) {
            Mescla.de(f.id);
            float age = (float) (now - f.born) + partial;
            if (age < 0) {
                continue;
            }
            switch (f.kind) {
                case TodoNet.CLAP -> {
                    if (f.data instanceof Clap cl) {
                        ring(f, cl, age);
                    } else {
                        flash(rel(f.pos), age, 3.2f, 0.1f, 0.6f, WHITE);
                    }
                }
                case TodoNet.SWAP -> swap(f, (Swap) f.data, age);
                case TodoNet.HIT -> {
                    boolean red = ((int) f.c & 2) != 0;
                    boolean long_ = ((int) f.c & 4) != 0;
                    float[] col = red ? RED : WHITE;
                    if (long_) {
                        flash(rel(f.pos), age, 6, 0.1f, 1.4f, col);
                    } else {
                        flash(rel(f.pos), age, 4, 0.1f, f.a == 1 ? 0.8f : 0.6f, col);
                    }
                }
                default -> {
                }
            }
        }
        for (Fx f : MARKS.values()) {
            Mescla.de(f.id);
            mark(f, (float) (now - f.born) + partial, partial);
        }
        squashShake(now);
    }

    // ---------- the clap ----------

    private static void ring(Fx f, Clap cl, float age) {
        float t = age / 20;
        float k = t / cl.life();
        if (k >= 1) {
            return;
        }
        Vector3f c = rel(f.pos);
        float scale = 0.3f + cl.grow() * easeOut3(k);
        int segs = 72;
        for (int i = 0; i < segs; i++) {
            float a0 = -Mth.PI + i * Mth.TWO_PI / segs;
            float a1 = a0 + Mth.TWO_PI / segs;
            float am = (a0 + a1) / 2;
            // the width changes round the ring (the shader's h(floor(a * 5)))
            float w = cl.w() * (0.6f + 0.8f * fract(Mth.sin(Mth.floor(am * 5) * 91.7f + cl.seed()) * 43758.5f));
            // it tears into pieces as it opens
            float gap = fract(am * 2.3f / Mth.TWO_PI + cl.seed()) < 0.18f ? 0 : 1;
            float al = (1 - k) * Mth.lerp(k, 1, gap);
            if (al <= 0.01f) {
                continue;
            }
            float rIn = (0.46f - w * 0.3f) * scale;
            float rOut = (0.46f + w * 0.3f) * scale;
            Vector3f p0 = on(c, cl, a0, rIn);
            Vector3f p1 = on(c, cl, a1, rIn);
            Vector3f p2 = on(c, cl, a1, rOut);
            Vector3f p3 = on(c, cl, a0, rOut);
            if (!DbFx.pass) {
                FxDraw.quad(p0, p1, p2, p3, FxDraw.SOLID, 0, WHITE, al, false);
            } else {
                // the page's bloom on the white line
                Vector3f q0 = on(c, cl, a0, (0.46f - w * 0.9f) * scale);
                Vector3f q1 = on(c, cl, a1, (0.46f - w * 0.9f) * scale);
                Vector3f q2 = on(c, cl, a1, (0.46f + w * 0.9f) * scale);
                Vector3f q3 = on(c, cl, a0, (0.46f + w * 0.9f) * scale);
                FxDraw.quad(q0, q1, q2, q3, FxDraw.SOLID, 0, PALE_BLUE, al * 0.35f, true);
            }
        }
        // the streaks: each from 0.25 out, running 0.9 further as it fades, starting a little late
        for (float[] s : cl.streaks()) {
            float u = Mth.clamp((t - s[3]) / cl.life(), 0, 1);
            if (u <= 0 || u >= 1) {
                continue;
            }
            Vector3f along = new Vector3f(cl.su()).mul(-Mth.sin(s[0])).add(new Vector3f(cl.sv()).mul(Mth.cos(s[0])));
            Vector3f across = new Vector3f(cl.su()).mul(Mth.cos(s[0])).add(new Vector3f(cl.sv()).mul(Mth.sin(s[0])));
            float mid = 0.25f + 0.9f * easeOut3(u);
            Vector3f a = new Vector3f(c).add(new Vector3f(along).mul(mid - s[1] / 2));
            Vector3f b = new Vector3f(c).add(new Vector3f(along).mul(mid + s[1] / 2));
            Vector3f h = new Vector3f(across).mul(s[2] / 2);
            if (!DbFx.pass) {
                FxDraw.quad(new Vector3f(a).sub(h), new Vector3f(b).sub(h), new Vector3f(b).add(h), new Vector3f(a).add(h), FxDraw.SOLID, 0, WHITE,
                        1 - u, false);
            } else {
                Vector3f h2 = new Vector3f(h).mul(3);
                FxDraw.quad(new Vector3f(a).sub(h2), new Vector3f(b).sub(h2), new Vector3f(b).add(h2), new Vector3f(a).add(h2), FxDraw.SOLID, 0,
                        PALE_BLUE, (1 - u) * 0.3f, true);
            }
        }
    }

    private static Vector3f on(Vector3f c, Clap cl, float ang, float r) {
        return new Vector3f(c).add(new Vector3f(cl.u()).mul(Mth.cos(ang) * r)).add(new Vector3f(cl.v()).mul(Mth.sin(ang) * r));
    }

    // ---------- the swap ----------

    private static void swap(Fx f, Swap s, float age) {
        float k = age / 7f;
        if (k < 1) {
            groundRing(rel(s.ringA().add(0, 0.03, 0)), k, s.growA(), s.seedA());
            groundRing(rel(s.ringB().add(0, 0.03, 0)), k, s.growB(), s.seedB());
        }
        // the line: 0.09 s (2 frames), fading
        float lk = age / 1.8f;
        if (lk < 1 && f.dir.lengthSqr() > 0.04) {
            Vector3f a = rel(f.pos.add(0, 1.1, 0));
            Vector3f b = rel(f.pos.add(f.dir).add(0, 1.1, 0));
            rib(a, b, 0.04f, FxDraw.SOLID, 0, WHITE, 1 - lk, false);
            rib(a, b, 0.12f, FxDraw.SOFT, 0.6f, PALE_BLUE, (1 - lk) * 0.4f, true);
        }
    }

    private static void groundRing(Vector3f c, float k, float grow, float seed) {
        float scale = 0.4f + grow * easeOut3(k);
        float al = (1 - k) * 0.9f;
        int segs = 64;
        for (int i = 0; i < segs; i++) {
            float a0 = -Mth.PI + i * Mth.TWO_PI / segs;
            float a1 = a0 + Mth.TWO_PI / segs;
            float am = (a0 + a1) / 2;
            float w = 0.04f + 0.05f * fract(Mth.sin(Mth.floor(am * 4 + seed) * 7.1f) * 99);
            float rIn = (0.45f - w * 0.3f) * scale;
            float rOut = (0.45f + w * 0.3f) * scale;
            Vector3f p0 = new Vector3f(c).add(Mth.cos(a0) * rIn, 0, Mth.sin(a0) * rIn);
            Vector3f p1 = new Vector3f(c).add(Mth.cos(a1) * rIn, 0, Mth.sin(a1) * rIn);
            Vector3f p2 = new Vector3f(c).add(Mth.cos(a1) * rOut, 0, Mth.sin(a1) * rOut);
            Vector3f p3 = new Vector3f(c).add(Mth.cos(a0) * rOut, 0, Mth.sin(a0) * rOut);
            if (!DbFx.pass) {
                FxDraw.quad(p0, p1, p2, p3, FxDraw.SOLID, 0, WHITE, al, false);
            } else {
                float gIn = (0.45f - w * 0.9f) * scale;
                float gOut = (0.45f + w * 0.9f) * scale;
                FxDraw.quad(new Vector3f(c).add(Mth.cos(a0) * gIn, 0, Mth.sin(a0) * gIn), new Vector3f(c).add(Mth.cos(a1) * gIn, 0, Mth.sin(a1) * gIn),
                        new Vector3f(c).add(Mth.cos(a1) * gOut, 0, Mth.sin(a1) * gOut), new Vector3f(c).add(Mth.cos(a0) * gOut, 0, Mth.sin(a0) * gOut),
                        FxDraw.SOLID, 0, PALE_BLUE, al * 0.3f, true);
            }
        }
    }

    // ---------- the Hold Z's marker ----------

    // makeMark: corner i sits at angle i * 90 + 45 degrees, 0.62 out, 0.04 over the ground, turned by -a + 0.75 pi; its
    // two bars (0.32 by 0.05) start at the corner along its own x and z. The whole marker turns one radian a second
    // (b its way); c 1 pulses it (the Shift+V's dash: 0.5 + 0.5 sin(30 t)).
    private static void mark(Fx f, float age, float partial) {
        if (!(FxAnchor.entity(f.id) instanceof Entity e)) {
            return;
        }
        float t = age / 20;
        float in = Mth.clamp(age / 2, 0, 1);
        float op = (f.c == 1 ? 0.5f + 0.5f * Mth.sin(t * 30) : 1) * in;
        if (op <= 0.01f) {
            return;
        }
        float sc = Math.max(1, e.getBbWidth() / 0.6f);
        float turn = t * (f.b < 0 ? -1 : 1);
        Vec3 feet = e.getPosition(partial);
        Vec3 g = e.onGround() ? feet : ground(feet);
        Vector3f c = rel(new Vec3(feet.x, g.y + 0.06, feet.z));
        for (int i = 0; i < 4; i++) {
            float a = i * Mth.HALF_PI + Mth.PI / 4;
            float rot = -a + Mth.PI * 0.75f;
            Vector3f corner = new Vector3f(Mth.cos(a) * 0.62f, 0, Mth.sin(a) * 0.62f);
            // thicker than the preview's 0.05 and glowing white (Stark 2026-11-29: "mal dá para enxergar")
            bar(c, corner, rot, turn, 0.14f, 0, 0.32f, 0.08f, sc, op);
            bar(c, corner, rot, turn, 0, 0.14f, 0.08f, 0.32f, sc, op);
        }
    }

    // One bar of a bracket: centred at (x, z) in the corner's own frame, size (w along x, d along z).
    private static void bar(Vector3f c, Vector3f corner, float rot, float turn, float x, float z, float w, float d, float sc, float op) {
        Vector3f[] p = quadOf(c, corner, rot, turn, x, z, w, d, sc, 0);
        if (!DbFx.pass) {
            FxDraw.quad(p[0], p[1], p[2], p[3], FxDraw.SOLID, 0, WHITE, op, false);
        } else {
            // the glow: the bar itself lit white, and a soft white halo round it
            FxDraw.quad(p[0], p[1], p[2], p[3], FxDraw.SOLID, 0, WHITE, op * 0.9f, true);
            Vector3f[] h = quadOf(c, corner, rot, turn, x, z, w, d, sc, 0.16f);
            FxDraw.quad(h[0], h[1], h[2], h[3], FxDraw.SOFT, 0, WHITE, op * 0.7f, true);
        }
    }

    // The bar's corners, grown by pad on every side.
    private static Vector3f[] quadOf(Vector3f c, Vector3f corner, float rot, float turn, float x, float z, float w, float d, float sc, float pad) {
        Vector3f[] p = new Vector3f[4];
        float hw = w / 2 + pad, hd = d / 2 + pad;
        float[][] k = {{-hw, -hd}, {hw, -hd}, {hw, hd}, {-hw, hd}};
        for (int i = 0; i < 4; i++) {
            Vector3f local = DbFx.rotY(new Vector3f(x + k[i][0], 0, z + k[i][1]), rot).add(corner);
            p[i] = new Vector3f(c).add(DbFx.rotY(local, turn).mul(sc));
        }
        return p;
    }

    // ---------- a hit ----------

    // makeFlash / flashStep: dur in ticks, the shell growing s0 + s1 * sqrt(f) and fading 1 - f; white in the middle, the
    // color round it.
    private static void flash(Vector3f p, float age, float dur, float s0, float s1, float[] col) {
        float f = age / dur;
        if (f >= 1) {
            return;
        }
        float s = s0 + s1 * (float) Math.sqrt(f);
        float op = 1 - f;
        bb(p, 2.6f * s, 0, FxDraw.SOFT, 0.5f, col, op * 0.9f, true);
        bb(p, 1.3f * s, 0, FxDraw.SOFT, 0.9f, WHITE, op, true);
        dsk(p, new Vector3f(p).negate(), 2 * s, FxDraw.RING, 0.12f, col, op * 0.8f, true);
    }

    // ---------- the V's slow motion ----------

    private static void squashShake(double now) {
        if (SQUASH.isEmpty() || !DbFx.pass) {
            return;
        }
        long tick = (long) now;
        if (tick == shookAt) {
            return;
        }
        shookAt = tick;
        for (Map.Entry<Integer, double[]> en : SQUASH.entrySet()) {
            double[] s = en.getValue();
            float sq = smooth((float) ((now - s[0]) / s[1]));
            Entity e = FxAnchor.entity(en.getKey());
            if (e != null && now - s[0] <= s[1]) {
                // shake(0.08 + 0.25 * sq) every frame of the contact
                ScreenShake.start((0.08f + 0.25f * sq) * near(e.position()), 3);
            }
        }
    }

    private static float smooth(float x) {
        float t = Mth.clamp(x, 0, 1);
        return t * t * (3 - 2 * t);
    }

    // The target squashed by the fist (1 + 0.12 wide, 1 - 0.14 tall, smoothly over the contact), let go at once after.
    public static void onRenderPre(RenderLivingEvent.Pre<?, ?> event) {
        if (SQUASH.isEmpty() || event.isCanceled()) {
            return;
        }
        double[] s = SQUASH.get(event.getEntity().getId());
        if (s == null) {
            return;
        }
        double age = ScreenFx.now() + event.getPartialTick() - s[0];
        if (age < 0 || age > s[1]) {
            return;
        }
        float sq = smooth((float) (age / s[1]));
        event.getPoseStack().pushPose();
        event.getPoseStack().scale(1 + 0.12f * sq, 1 - 0.14f * sq, 1 + 0.12f * sq);
        SQUASHED.add(event.getEntity().getId());
    }

    public static void onRenderPost(RenderLivingEvent.Post<?, ?> event) {
        if (SQUASHED.remove(event.getEntity().getId())) {
            event.getPoseStack().popPose();
        }
    }
}
