// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import static com.starkinhon.battlegroundsmod.client.fx.CargaFx.*;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Vegeta's four charges, the approved preview line by line (forja/cargas-db/vg: vg_prop.js, vg_dome.js and
// vg_outline.js; Stark 2026-11-29 "todos 1 milhao por cento aprovados"), each with a look of its own in place of the
// purple aura:
// - Galick Gun: purple lightning crackling over his body, the ball and the ground, sparks leaping from the ball, a very
//   strong purple on the place fading out round him (two glows in the air and a pool of light on the ground), and a dome
//   of energy round him (white middle almost clear, a lilac ring, a purple rim torn into points that crackle) growing
//   with the charge; it flares, swells and goes as the beam leaves it.
// - Big Bang Attack: the ball born tiny and growing, five thin wisps of aura circling it, an electric blue rim; near the
//   end straight rays leave it in a crown and turn, and burst as it is thrown.
// - Final Flash: thick, long yellow lightning of very random shapes leaving the balls in every direction (some down to
//   the ground), rocks rising from the ground round him; fired, a yellow flash and blue lightning running round the beam
//   the whole time it lasts.
// - Explosão Final: the Kaioken's liquid outline in yellow, stars rising off him (evaporating), four wide yellow trails
//   circling him, threads closing in at the very end, beats getting closer, the world going dark; the explosion's light
//   swallows everything and leaves the place orange far out.
final class CargaVegeta {
    private CargaVegeta() {
    }

    private static final class Arc {
        Vec3 a;
        Vec3 b;
        int life;
        int age;
        int seed;
        float w;
    }

    private static final class Spark {
        Vec3 p;
        Vec3 v;
        int age;
        int life;
    }

    private static Arc arc(Vec3 a, Vec3 b, int life, float w) {
        Arc r = new Arc();
        r.a = a;
        r.b = b;
        r.life = life;
        r.seed = rndInt(1000000);
        r.w = w;
        return r;
    }

    private static void drawArcs(List<Arc> arcs, Vec3 camera, float partial, float[] col) {
        for (Arc a : arcs) {
            float fade = 1 - smooth((a.age + partial - a.life + 1) / 1.2f);
            bolt(rel(a.a, camera), rel(a.b, camera), a.seed, a.w, col, fade, 0.9f);
        }
    }

    private static void tickArcs(List<Arc> arcs) {
        for (Arc a : arcs) {
            a.age++;
            a.seed++;
        }
        arcs.removeIf(a -> a.age >= a.life);
    }

    // ===================================== C: Galick Gun =====================================

    static final class Galick extends CargaFx.Fx {
        private static final float[] EDGE = {0.72f, 0.32f, 1f};
        private static final float[] AMB = {0.62f, 0.28f, 1f};
        private static final float[] AIR = {0.5f, 0.2f, 1f};
        private static final float[] AIR2 = {0.62f, 0.32f, 1f};
        private static final float[] POOL = {0.6f, 0.25f, 1f};
        private static final float[] BALL = {0.55f, 0.22f, 1f};
        private static final float[] TINT = {0.78f, 0.5f, 1f};

        private Vec3 pos;
        private Vec3 prev;
        private Vec3 axis = new Vec3(0, 0, 1);
        private float k;
        private int fireAge = -1;
        private boolean lost;
        private float amb;
        private float ambPrev;
        private final List<Arc> arcs = new ArrayList<>();
        private final List<Spark> sparks = new ArrayList<>();
        // the dome
        private float dR;
        private float dRPrev;
        private float dA;
        private float dAPrev;
        private float burst;
        private float burstPrev;
        private int step;

        @Override
        void receive(Vec3 p, Vec3 dir, float a, float b, float c) {
            if (c >= 2) {
                lost = true;
                return;
            }
            if (pos == null) {
                prev = p;
            }
            pos = p;
            if (dir.lengthSqr() > 1.0E-6) {
                axis = dir.normalize();
            }
            if (c < 1) {
                k = Mth.clamp(a, 0, 1);
            } else if (fireAge < 0) {
                fire(b >= 0.5f);
            }
        }

        private void fire(boolean big) {
            fireAge = age;
            for (int i = 0; i < (big ? 9 : 4); i++) {
                Vec3 d = axis.add(randomVec().scale(0.55)).normalize();
                double len = (big ? 2.5 : 1.4) + RANDOM.nextFloat() * (big ? 3 : 1.5);
                arcs.add(arc(pos, pos.add(d.scale(len)), 4 + rndInt(3), big ? 0.07f : 0.045f));
            }
        }

        private Vec3 bodyPoint(LivingEntity c) {
            Vec3 l = flatLook(c), s = sideOf(l);
            return c.position().add(s.scale((RANDOM.nextFloat() - 0.5) * 0.9)).add(l.scale((RANDOM.nextFloat() - 0.5) * 0.5)).add(0, 0.3 + RANDOM.nextFloat() * 1.6, 0);
        }

        @Override
        boolean tick() {
            if (pos == null) {
                return true;
            }
            prev = pos;
            boolean fired = fireAge >= 0;
            int since = fired ? age - fireAge : 0;
            float e = k * k;
            if (!lost && !fired && ScreenFx.now() - heard > 6) {
                lost = true;
            }
            LivingEntity c = body();
            if (!fired && !lost && c != null) {
                // few sparks at first, up to 7 alive at full charge; each crackles 2 to 4 ticks and goes
                int want = 1 + Math.round(6 * e);
                int tries = 3;
                while (arcs.size() < want && tries-- > 0) {
                    if (RANDOM.nextFloat() > 0.45f + 0.55f * e) {
                        continue;
                    }
                    float r = RANDOM.nextFloat(), w = (0.03f + 0.035f * k) * (0.6f + 0.4f * RANDOM.nextFloat());
                    Vec3 a, b;
                    if (r < 0.45f) {
                        a = pos;
                        b = bodyPoint(c);
                    } else if (r < 0.8f || k < 0.45f) {
                        a = bodyPoint(c);
                        b = a.add(randomVec().scale(0.5 + RANDOM.nextFloat() * 0.9));
                    } else {
                        a = pos;
                        Vec3 fl = randomVec();
                        fl = new Vec3(fl.x, 0, fl.z);
                        fl = fl.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : fl.normalize();
                        Vec3 g = c.position().add(fl.scale(0.9 + RANDOM.nextFloat() * 0.9));
                        b = new Vec3(g.x, groundBelow(g) + 0.05, g.z);
                    }
                    arcs.add(arc(a, b, 2 + rndInt(3), w));
                }
                // sparks leaping from the ball
                if (RANDOM.nextFloat() < 0.25f + 0.75f * e) {
                    for (int i = 0; i < 1 + rndInt(2 + Math.round(2 * e)); i++) {
                        Spark s = new Spark();
                        s.p = pos;
                        s.v = randomVec().scale(0.12 + 0.18 * RANDOM.nextFloat());
                        s.life = 5 + rndInt(7);
                        sparks.add(s);
                    }
                }
            }
            tickArcs(arcs);
            for (Spark s : sparks) {
                s.age++;
                s.p = s.p.add(s.v);
                s.v = s.v.add(0, -0.025, 0).scale(0.92);
            }
            sparks.removeIf(s -> s.age >= s.life);
            ambPrev = amb;
            // a very strong purple round him, spreading out in a fade: up to 1.7 (it saturates near the body)
            float target = fired ? Math.max(0, 1 - since / 8f) * (0.6f + 1.1f * k) : lost ? 0 : clamp(age / 8f, 0, 1) * (0.25f + 1.45f * k);
            amb += (target - amb) * 0.35f;
            domeTick(fired, since);
            if (fired) {
                return since > 12;
            }
            return lost && amb < 0.01f && arcs.isEmpty() && dA < 0.01f;
        }

        // vg_dome.js domeTick
        private void domeTick(boolean fired, int since) {
            dRPrev = dR;
            dAPrev = dA;
            burstPrev = burst;
            if (age % 2 == 0) {
                step = (step + 1) % 997;
            }
            if (!fired) {
                // born weak, already round the body, growing and lighting up with the charge
                float want = 0.95f + 0.8f * smooth(k);
                dR += (want - dR) * 0.3f;
                dA += ((lost ? 0 : clamp(age / 5f, 0, 1) * (0.3f + 0.7f * k)) - dA) * 0.4f;
                burst *= 0.5f;
            } else {
                // the beam leaves it: it flares 2 ticks, swells and goes
                burst = since < 2 ? 1 : burst * 0.6f;
                dR *= since < 3 ? 1.08f : 1.04f;
                dA = since < 2 ? 1 : Math.max(0, dA - 0.18f);
            }
        }

        private float domeA(float partial) {
            return dAPrev + (dA - dAPrev) * partial;
        }

        @Override
        float fill(float partial) {
            return 0.3f * domeA(partial);
        }

        @Override
        float[] fillColor() {
            return TINT;
        }

        private Vec3 bodyAt(float partial) {
            LivingEntity c = body();
            return c != null ? c.getPosition(partial).add(0, 0.9, 0) : pos;
        }

        @Override
        GokuFx.Light light(float partial) {
            if (pos == null) {
                return null;
            }
            Vec3 p = prev.lerp(pos, partial);
            return new GokuFx.Light(bodyAt(partial).lerp(p, 0.3), AMB, ambPrev + (amb - ambPrev) * partial, 13, 0.3f, 0);
        }

        @Override
        void draw(Vec3 camera, float partial, boolean render) {
            if (!render || pos == null) {
                return;
            }
            boolean fired = fireAge >= 0;
            float e = k * k, a = ambPrev + (amb - ambPrev) * partial;
            Vec3 bw = bodyAt(partial);
            Vector3f p = lerp(prev, pos, partial, camera), body = rel(bw, camera);
            drawDome(camera, partial, bw);
            // the purple light in the air round him (glow layer only), strong at the body and fading away
            blob(body, 9 + 3 * k, AIR, 0.22f * a);
            blob(body, 4.5f, AIR2, 0.3f * a);
            // and on the ground: a pool of purple light lying under him
            LivingEntity c = body();
            if (c != null) {
                Vec3 g = c.getPosition(partial);
                Vec3 floor = new Vec3(g.x, groundBelow(g) + 0.04, g.z);
                flatBlob(rel(floor, camera), 5 + 2.5f * k, POOL, 0.55f * Math.min(1.2f, a));
            }
            drawArcs(arcs, camera, partial, EDGE);
            for (Spark s : sparks) {
                float kk = (s.age + partial) / s.life;
                Vector3f q = rel(s.p.add(s.v.scale(partial)), camera);
                Vector3f v = new Vector3f((float) s.v.x, (float) s.v.y, (float) s.v.z);
                if (v.lengthSquared() > 1.0E-8f) {
                    band(q, at(q, v.normalize(), -0.18f), 0.02f, 0.008f, EDGE, 1 - kk, BOLT);
                }
            }
            // a purple glow round the ball, growing with the charge
            if (!fired) {
                blob(p, 0.7f + 1.1f * e, BALL, 0.12f + 0.28f * e);
            }
        }

        // The dome: a disc facing the camera round him (shape 75), its middle almost clear; brought forward to the front
        // of his body so he shows through it, as the preview draws it over him.
        private void drawDome(Vec3 camera, float partial, Vec3 bw) {
            float R = dRPrev + (dR - dRPrev) * partial, a = domeA(partial);
            if (a <= 0.01f || R <= 0.05f) {
                return;
            }
            Vec3 center = bw.lerp(prev.lerp(pos, partial), 0.25);
            Vector3f c = rel(center, camera);
            float dist = c.length();
            if (dist < 0.3f) {
                return;
            }
            Vector3f toCam = new Vector3f(c).negate().normalize();
            c.add(new Vector3f(toCam).mul(Math.min(0.6f, dist * 0.5f)));
            float H = R / 0.62f;
            Vector3f x = new Vector3f(FxDraw.left()).mul(H), y = new Vector3f(FxDraw.up()).mul(H);
            float b = burstPrev + (burst - burstPrev) * partial;
            float param = (step % 256) / 255f;
            Vector3f q0 = new Vector3f(c).sub(x).sub(y), q1 = new Vector3f(c).sub(x).add(y), q2 = new Vector3f(c).add(x).add(y), q3 = new Vector3f(c).add(x).sub(y);
            FxDraw.quadAt(q0, q1, q2, q3, 0, 1, DOME, param, new float[] {k, b, 0}, a, a, false);
            FxDraw.quadAt(q0, q1, q2, q3, 0, 1, DOME, param, new float[] {k, b, 1}, a, a, true);
        }
    }

    // ===================================== X: Big Bang Attack =====================================

    static final class BigBang extends CargaFx.Fx {
        private static final float[] EDGE = {0.08f, 0.32f, 1f};
        private static final float[] AMB = {0.1f, 0.32f, 1f};
        private static final float[] WISP = {0.2f, 0.45f, 1f};
        private static final float RAYS_AT = 0.55f;

        private static final class Wisp {
            Vector3f n;
            float ph;
            float speed;
            float arc;
            float rk;
            int born;
        }

        private static final class Ray {
            Vector3f dir;
            int age;
            int life;
            boolean wedge;
            float w0;
            float len;
        }

        private Vec3 pos;
        private Vec3 prev;
        private Vec3 axis = new Vec3(0, 0, 1);
        private float k;
        private int fireAge = -1;
        private boolean lost;
        private float spin = RANDOM.nextFloat() * TAU;
        private float amb;
        private float ambPrev;
        private final List<Wisp> wisps = new ArrayList<>();
        private final List<Ray> rays = new ArrayList<>();

        BigBang() {
            // wisps: crooked orbits, each with its own speed and turn
            for (int i = 0; i < 5; i++) {
                Wisp w = new Wisp();
                w.n = randomDir();
                w.ph = RANDOM.nextFloat() * TAU;
                w.speed = (0.38f + 0.14f * RANDOM.nextFloat()) * (i % 2 == 1 ? -1 : 1);
                w.arc = 1.6f + RANDOM.nextFloat() * 1.1f;
                w.rk = 1.25f + 0.35f * RANDOM.nextFloat();
                w.born = i * 2;
                wisps.add(w);
            }
        }

        @Override
        void receive(Vec3 p, Vec3 dir, float a, float b, float c) {
            if (c >= 2) {
                lost = true;
                return;
            }
            if (pos == null) {
                prev = p;
            }
            pos = p;
            if (dir.lengthSqr() > 1.0E-6) {
                axis = dir.normalize();
            }
            if (c < 1) {
                k = Mth.clamp(a, 0, 1);
            } else if (fireAge < 0) {
                fireAge = age;
            }
        }

        private float ballR() {
            return 0.05f + 0.65f * k;
        }

        // the rays leave in a crown round the aim (Goku's crown)
        private Vector3f crownDir() {
            Vector3f ax = axis.toVector3f().normalize();
            Vector3f u = new Vector3f(ax).cross(Math.abs(ax.y) < 0.95f ? new Vector3f(0, 1, 0) : new Vector3f(1, 0, 0)).normalize();
            Vector3f w = new Vector3f(ax).cross(u);
            float a = RANDOM.nextFloat() * TAU;
            if (Mth.sin(a) < -0.35f && RANDOM.nextFloat() < 0.6f) {
                a = -a;
            }
            return new Vector3f(u).mul(Mth.cos(a)).add(new Vector3f(w).mul(Mth.sin(a))).add(new Vector3f(ax).mul((RANDOM.nextFloat() - 0.5f) * 1.1f)).normalize();
        }

        @Override
        boolean tick() {
            if (pos == null) {
                return true;
            }
            prev = pos;
            boolean fired = fireAge >= 0;
            int since = fired ? age - fireAge : 0;
            if (!lost && !fired && ScreenFx.now() - heard > 6) {
                lost = true;
            }
            spin += 0.08f + 0.1f * k + (fired ? 0.15f : 0);
            if (!fired && !lost && k >= RAYS_AT) {
                float e = (k - RAYS_AT) / (1 - RAYS_AT);
                int want = 3 + Math.round(9 * e);
                for (int i = 0; i < 3 && rays.size() < want; i++) {
                    Ray r = new Ray();
                    r.wedge = RANDOM.nextFloat() < 0.45f;
                    r.dir = crownDir();
                    r.life = 6 + rndInt(6);
                    r.w0 = (r.wedge ? 0.045f + 0.05f * RANDOM.nextFloat() : 0.018f + 0.017f * RANDOM.nextFloat()) * (0.6f + 0.4f * e);
                    r.len = (3 + RANDOM.nextFloat() * 5) * (0.6f + 0.4f * e);
                    rays.add(r);
                }
            }
            for (Ray r : rays) {
                r.age++;
            }
            rays.removeIf(r -> fired ? since >= 5 : r.age >= r.life);
            ambPrev = amb;
            float target = fired ? Math.max(0, 1 - since / 6f) : lost ? 0 : 0.1f + 0.9f * k * k;
            amb += (target - amb) * 0.45f;
            if (fired) {
                return since > 8;
            }
            return lost && amb < 0.01f;
        }

        @Override
        GokuFx.Light light(float partial) {
            return pos == null ? null : new GokuFx.Light(prev.lerp(pos, partial), AMB, ambPrev + (amb - ambPrev) * partial, 8, 0.38f, 0);
        }

        @Override
        void draw(Vec3 camera, float partial, boolean render) {
            if (!render || pos == null || lost && fireAge < 0) {
                return;
            }
            Vector3f p = lerp(prev, pos, partial, camera);
            Vector3f ax = axis.toVector3f().normalize();
            boolean fired = fireAge >= 0;
            float since = fired ? age - fireAge + partial : 0;
            float R = ballR(), t = age + partial, sp = spin + (0.08f + 0.1f * k) * partial;
            // wisps of aura circling the ball (thin, thinning to the tail), gone at the throw
            float wa = fired ? Math.max(0, 1 - since / 3) : 1;
            if (wa > 0) {
                for (Wisp w : wisps) {
                    float grow = smooth((t - w.born) / 4);
                    if (grow <= 0) {
                        continue;
                    }
                    Vector3f[] uv = frame(w.n);
                    float rad = Math.max(0.18f, R * w.rk + 0.1f) * (fired ? 1 + since * 0.4f : 1), head = w.ph + t * w.speed;
                    int seg = 14;
                    Vector3f prevP = null;
                    for (int i = 0; i <= seg; i++) {
                        float s = i / (float) seg, ang = head - Math.signum(w.speed) * s * w.arc;
                        // the tail opens out a little, like a flame
                        float rr = rad * (1 + 0.25f * s * s);
                        Vector3f q = new Vector3f(p).add(new Vector3f(uv[0]).mul(Mth.cos(ang) * rr)).add(new Vector3f(uv[1]).mul(Mth.sin(ang) * rr));
                        if (prevP != null) {
                            float s0 = (i - 1) / (float) seg;
                            float wd0 = (0.012f + 0.05f * R) * (float) Math.pow(1 - s0, 1.3) + 0.004f, wd1 = (0.012f + 0.05f * R) * (float) Math.pow(1 - s, 1.3) + 0.004f;
                            band(prevP, q, wd0, wd1, WISP, 0.85f * grow * wa * (1 - s0 * 0.8f), BOLT, 0.85f * grow * wa * (1 - s * 0.8f));
                        }
                        prevP = q;
                    }
                }
            }
            // straight rays of light round the ball, turning (only at the end of the charge), bursting at the throw
            Quaternionf turn = new Quaternionf().fromAxisAngleRad(ax, sp);
            for (Ray r : rays) {
                float a = r.age + partial;
                Vector3f dir = turn.transform(new Vector3f(r.dir));
                float g = smooth(a / 2), die = fired ? 1 : smooth((r.life - a) / 3);
                float w0 = r.w0 * die, len = r.len * (0.4f + 0.6f * g);
                if (fired) {
                    float kf = since < 1.5f ? 1 + 0.9f * smooth(since / 1.5f) : 1.9f * Math.max(0, 1 - (since - 1.5f) / 3.5f);
                    w0 *= kf;
                    len *= 1 + 0.4f * smooth(since / 2);
                }
                if (w0 <= 0.002f) {
                    continue;
                }
                band(at(p, dir, R * 0.7f), at(p, dir, R * 0.7f + len), w0, w0 * (r.wedge ? 2.6f : 1.4f), EDGE, Math.min(1, g * 1.5f), BAND);
            }
            if (!fired) {
                blob(p, 0.4f + 1.5f * k, AMB, 0.08f + 0.16f * k);
                // the ball's electric blue rim: a full ring facing the camera, crackling a little
                if (R > 0.08f) {
                    ring(p, R * (1.4f + 0.05f * Mth.sin(t * 3.1f)), EDGE, 1, 0.42f);
                }
            }
        }
    }

    // ===================================== V: Final Flash =====================================

    static final class FinalFlash extends CargaFx.Fx {
        private static final float[] AMB = {1f, 0.9f, 0.18f};
        private static final float[] YELLOW = {1f, 0.9f, 0.1f};
        private static final float[] BLUE = {0.02f, 0.16f, 1f};

        private static final class Bolt {
            Vector3f[] pts;
            int n;
            List<Vector3f[]> branches = new ArrayList<>();
            float w;
            float[] col;
            int age;
            int life;
        }

        private static final class Rock {
            BlockState state;
            Vec3 base;
            Vec3 pos;
            Vec3 prev;
            float size;
            float top;
            float speed;
            Vector3f spin;
            Vector3f rot;
            Vector3f rotPrev;
            float ph;
            float lift;
            boolean free;
            Vec3 vel;
            double ground;
            boolean dead;
        }

        private Vec3 pr;
        private Vec3 prPrev;
        private Vec3 pl;
        private Vec3 plPrev;
        private boolean joined;
        private float k;
        private int fireAge = -1;
        private boolean lost;
        private Vec3 bFrom;
        private Vec3 bTo;
        private float amb;
        private float ambPrev;
        private Vec3 feet;
        // (world positions, as the preview's: the bolts don't follow him once drawn)
        private final List<Bolt> bolts = new ArrayList<>();
        private final List<Rock> rocks = new ArrayList<>();

        @Override
        void receive(Vec3 p, Vec3 dir, float a, float b, float c) {
            if (c >= 2) {
                lost = true;
                return;
            }
            if (c >= 1) {
                bFrom = p;
                bTo = p.add(dir);
                if (fireAge < 0) {
                    fire();
                }
                return;
            }
            prPrev = pr == null ? p : pr;
            pr = p;
            if (b < 0.5f) {
                Vec3 l = p.add(dir);
                plPrev = pl == null ? l : pl;
                pl = l;
            } else {
                joined = true;
                pl = null;
            }
            k = Mth.clamp(a, 0, 1);
        }

        private void fire() {
            fireAge = age;
            bolts.clear();
            // the rocks are swept away from the beam and fall
            LivingEntity c = body();
            Vec3 o = c != null ? c.position() : feet;
            for (Rock r : rocks) {
                Vec3 d = o == null ? Vec3.ZERO : new Vec3(r.pos.x - o.x, 0, r.pos.z - o.z);
                d = d.lengthSqr() < 1.0E-6 ? Vec3.ZERO : d.normalize();
                r.vel = d.scale(0.35 + 0.5 * RANDOM.nextFloat()).add(0, 0.15 + 0.35 * RANDOM.nextFloat(), 0);
                r.free = true;
            }
        }

        private void addRock(Vec3 c) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                return;
            }
            float ang = RANDOM.nextFloat() * TAU, rad = 2.2f + RANDOM.nextFloat() * 8;
            double x = c.x + Mth.cos(ang) * rad, z = c.z + Mth.sin(ang) * rad;
            double h = groundBelow(new Vec3(x, c.y + 2, z));
            BlockState st = mc.level.getBlockState(BlockPos.containing(x, h - 0.5, z));
            if (st.isAir() || !st.getFluidState().isEmpty()) {
                return;
            }
            if (st.is(Blocks.GRASS_BLOCK) && RANDOM.nextFloat() < 0.5f) {
                st = Blocks.DIRT.defaultBlockState();
            }
            Rock r = new Rock();
            r.state = st;
            r.size = 0.16f + RANDOM.nextFloat() * (0.14f + 0.22f * k);
            r.base = new Vec3(x, h - r.size * 0.5, z);
            r.pos = r.prev = r.base;
            r.ground = h;
            r.top = 1.2f + RANDOM.nextFloat() * (2 + 3.5f * k);
            r.speed = 0.025f + 0.05f * RANDOM.nextFloat();
            r.spin = new Vector3f((RANDOM.nextFloat() - 0.5f) * 0.12f, (RANDOM.nextFloat() - 0.5f) * 0.12f, (RANDOM.nextFloat() - 0.5f) * 0.12f);
            r.rot = new Vector3f(RANDOM.nextFloat() * TAU, RANDOM.nextFloat() * TAU, 0);
            r.rotPrev = new Vector3f(r.rot);
            r.ph = RANDOM.nextFloat() * TAU;
            rocks.add(r);
        }

        // A bolt: a broken path of points (each stretch turned at random round the general direction) and 1 to 3 branches.
        private void bolt(Vec3 a, Vector3f dir, float len, float w, float[] col, int life) {
            List<Vector3f> pts = new ArrayList<>();
            Vector3f d0 = new Vector3f(dir).normalize();
            Vector3f p = new Vector3f((float) a.x, (float) a.y, (float) a.z);
            pts.add(new Vector3f(p));
            float went = 0;
            while (went < len && pts.size() < 64) {
                float st = 0.35f + RANDOM.nextFloat() * 0.9f;
                Vector3f d = new Vector3f(d0).add(randomDir().mul(0.75f + 0.5f * RANDOM.nextFloat())).normalize();
                p = at(p, d, st);
                pts.add(new Vector3f(p));
                went += st;
            }
            Bolt b = new Bolt();
            b.pts = pts.toArray(new Vector3f[0]);
            b.n = b.pts.length;
            int nb = 1 + rndInt(3);
            for (int i = 0; i < nb && b.n > 3; i++) {
                Vector3f from = b.pts[1 + rndInt(b.n - 2)];
                Vector3f bd = new Vector3f(d0).add(randomDir().mul(1.3f)).normalize();
                float bl = len * (0.2f + 0.3f * RANDOM.nextFloat());
                List<Vector3f> bp = new ArrayList<>();
                bp.add(new Vector3f(from));
                Vector3f q = new Vector3f(from);
                float gone = 0;
                while (gone < bl && bp.size() < 32) {
                    float st = 0.3f + RANDOM.nextFloat() * 0.6f;
                    q = at(q, new Vector3f(bd).add(randomDir().mul(0.9f)).normalize(), st);
                    bp.add(new Vector3f(q));
                    gone += st;
                }
                b.branches.add(bp.toArray(new Vector3f[0]));
            }
            b.w = w;
            b.col = col;
            b.life = life;
            bolts.add(b);
        }

        @Override
        boolean tick() {
            if (pr == null) {
                return true;
            }
            boolean fired = fireAge >= 0;
            int since = fired ? age - fireAge : 0;
            if (!lost && !fired && ScreenFx.now() - heard > 6) {
                lost = true;
            }
            for (Bolt b : bolts) {
                b.age++;
            }
            bolts.removeIf(b -> b.age >= b.life);
            LivingEntity c = body();
            if (c != null) {
                feet = c.position();
            }
            if (!fired && !lost) {
                int want = Math.round(4 + 30 * k + (joined ? 6 : 0));
                if (feet != null && rocks.size() < want && RANDOM.nextFloat() < 0.5f + 0.5f * k) {
                    addRock(feet);
                }
                // yellow lightning leaving the balls: many, thick and long, each crackling 2-3 ticks
                int j = joined ? 1 : 0;
                float rate = 0.35f + 1.6f * k + 1.2f * j;
                int n = (int) Math.floor(rate) + (RANDOM.nextFloat() < rate % 1 ? 1 : 0);
                for (int i = 0; i < n; i++) {
                    Vec3 o = pl != null && RANDOM.nextBoolean() ? pl : pr;
                    Vector3f d = randomDir();
                    // now and then a thunderbolt down to the ground
                    if (RANDOM.nextFloat() < 0.18f) {
                        d = new Vector3f(0, -1.4f, 0).add(randomDir().mul(0.6f)).normalize();
                    }
                    float len = (3.5f + RANDOM.nextFloat() * 8) * (0.5f + 0.8f * k) * (1 + 0.5f * j);
                    bolt(o, d, len, (0.08f + 0.12f * RANDOM.nextFloat()) * (0.55f + 0.6f * k) * (1 + 0.4f * j), YELLOW, 2 + rndInt(2));
                }
            } else if (fired && bFrom != null && since < 60 && beamOn()) {
                // blue lightning running round the yellow beam
                Vec3 ax = bTo.subtract(bFrom);
                double L = ax.length();
                if (L > 1) {
                    Vector3f dn = ax.toVector3f().div((float) L);
                    Vector3f[] uv = frame(dn);
                    for (int i = 0; i < 5 + rndInt(5); i++) {
                        float s = (float) (RANDOM.nextFloat() * L), ang = RANDOM.nextFloat() * TAU, rr = 2.1f + RANDOM.nextFloat() * 0.9f;
                        Vector3f off = new Vector3f(uv[0]).mul(Mth.cos(ang) * rr).add(new Vector3f(uv[1]).mul(Mth.sin(ang) * rr)).add(new Vector3f(dn).mul(s));
                        Vec3 o = bFrom.add(off.x, off.y, off.z);
                        Vector3f along = new Vector3f(dn).mul(RANDOM.nextBoolean() ? 1 : -1)
                                .add(new Vector3f(uv[0]).mul(-Mth.sin(ang) * 0.6f)).add(new Vector3f(uv[1]).mul(Mth.cos(ang) * 0.6f)).normalize();
                        bolt(o, along, 2.5f + RANDOM.nextFloat() * 5, 0.15f + 0.12f * RANDOM.nextFloat(), BLUE, 2 + rndInt(2));
                    }
                }
            }
            Minecraft mc = Minecraft.getInstance();
            for (Rock r : rocks) {
                r.prev = r.pos;
                r.rotPrev.set(r.rot);
                r.rot.add(r.spin);
                if (!r.free) {
                    // rises slowly to its height and floats there; shakes once the hands come together
                    r.lift = Math.min(r.top, r.lift + r.speed * (0.4f + 0.9f * k) * (1 - 0.7f * smooth(r.lift / r.top)));
                    float shake = joined ? 0.04f : 0.008f;
                    r.pos = new Vec3(r.base.x + (RANDOM.nextFloat() - 0.5f) * shake, r.base.y + r.lift + 0.08f * Mth.sin(age * 0.12f + r.ph),
                            r.base.z + (RANDOM.nextFloat() - 0.5f) * shake);
                } else {
                    r.vel = r.vel.add(0, -0.04, 0);
                    r.pos = r.pos.add(r.vel);
                    r.vel = r.vel.scale(0.98);
                    if (r.pos.y < r.ground) {
                        r.dead = true;
                        if (mc.level != null) {
                            mc.level.addDestroyBlockEffect(BlockPos.containing(r.pos.x, r.ground - 0.5, r.pos.z), r.state);
                        }
                    }
                }
            }
            rocks.removeIf(r -> r.dead);
            ambPrev = amb;
            // strong yellow: grows with the charge; fired, the big yellow (1.9), held while the beam lasts
            float e = k * k;
            float target = fired ? (since < 3 ? 1.9f : since < 60 && beamOn() ? 1.25f : Math.max(0, 1.25f - (since - 60) / 8f) * (beamOn() ? 1 : 0))
                    : lost ? 0 : clamp(age / 10f, 0, 1) * (0.1f + 1.1f * e) + (joined ? 0.35f : 0);
            amb += (target - amb) * (fired && since < 3 ? 0.8f : 0.3f);
            if (fired) {
                return since > 70 || since > 3 && !beamOn() && amb < 0.01f && bolts.isEmpty() && rocks.isEmpty();
            }
            if (lost) {
                for (Rock r : rocks) {
                    if (!r.free) {
                        r.free = true;
                        r.vel = Vec3.ZERO;
                    }
                }
                return amb < 0.01f && rocks.isEmpty() && bolts.isEmpty();
            }
            return false;
        }

        // the beam is still being heard (a boss's short beam stops before the 60 ticks)
        private boolean beamOn() {
            return ScreenFx.now() - heard <= 2;
        }

        private Vec3 mid(float partial) {
            Vec3 r = prPrev.lerp(pr, partial);
            return pl != null ? r.add(plPrev.lerp(pl, partial)).scale(0.5) : r;
        }

        @Override
        GokuFx.Light light(float partial) {
            if (pr == null) {
                return null;
            }
            boolean fired = fireAge >= 0;
            float since = fired ? age - fireAge + partial : 0;
            Vec3 at = fired && bFrom != null ? bFrom.lerp(bTo, 0.15) : mid(partial);
            return new GokuFx.Light(at, AMB, ambPrev + (amb - ambPrev) * partial, fired ? 26 : 9 + 8 * k, fired ? (since < 3 ? 0.5f : 0.12f) : 0.16f,
                    fired ? 6 : k * 2);
        }

        @Override
        void draw(Vec3 camera, float partial, boolean render) {
            if (!render || pr == null) {
                return;
            }
            boolean fired = fireAge >= 0;
            float e = k * k;
            Vector3f cam = new Vector3f((float) camera.x, (float) camera.y, (float) camera.z);
            // the bolts (yellow on the charge, blue round the beam): white core, strong edge
            for (Bolt b : bolts) {
                float fade = b.age < b.life - 1 ? 1 : 1 - partial, flick = 0.85f + 0.15f * RANDOM.nextFloat();
                for (int i = 0; i < b.n - 1; i++) {
                    float s0 = i / (float) (b.n - 1), s1 = (i + 1) / (float) (b.n - 1);
                    band(new Vector3f(b.pts[i]).sub(cam), new Vector3f(b.pts[i + 1]).sub(cam), b.w * (1 - 0.65f * s0) * flick, b.w * (1 - 0.65f * s1) * flick, b.col, fade,
                            BOLT);
                }
                for (Vector3f[] bp : b.branches) {
                    for (int i = 0; i < bp.length - 1; i++) {
                        band(new Vector3f(bp[i]).sub(cam), new Vector3f(bp[i + 1]).sub(cam), b.w * 0.55f * (1 - i / (float) bp.length),
                                b.w * 0.55f * (1 - (i + 1) / (float) bp.length), b.col, fade * 0.9f, BOLT);
                    }
                }
            }
            if (!fired && !lost) {
                Vector3f r = lerp(prPrev, pr, partial, camera);
                blob(r, 0.8f + (pl != null ? 1.4f : 3) * e, AMB, 0.2f + 0.35f * e);
                if (pl != null) {
                    blob(lerp(plPrev, pl, partial, camera), 0.8f + 1.4f * e, AMB, 0.2f + 0.35f * e);
                }
            }
        }

        @Override
        void blocks(Vec3 camera, float partial, PoseStack pose, MultiBufferSource source, BlockRenderDispatcher blocks) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) {
                return;
            }
            for (Rock r : rocks) {
                Vec3 p = r.prev.lerp(r.pos, partial).subtract(0, r.size * 0.5, 0);
                Vector3f rot = new Vector3f(r.rotPrev).lerp(r.rot, partial);
                pose.pushPose();
                pose.translate(p.x - camera.x, p.y - camera.y, p.z - camera.z);
                pose.mulPose(new Quaternionf().rotationXYZ(rot.x, rot.y, rot.z));
                pose.scale(r.size, r.size, r.size);
                pose.translate(-0.5, -0.5, -0.5);
                WorldBlocks.single(blocks, r.state, pose, source, LevelRenderer.getLightColor(mc.level, BlockPos.containing(p)));
                pose.popPose();
            }
        }
    }

    // ===================================== Shift+V: Explosão Final =====================================

    static final class Explosion extends CargaFx.Fx {
        private static final float[] AMB = {1f, 0.86f, 0.3f};
        private static final float[] GLOW = {1f, 0.93f, 0.55f};
        private static final float[] SPARK = {1f, 0.95f, 0.6f};
        private static final float[] TRAIL = {1f, 0.82f, 0.15f};
        private static final float[] FIO = {1f, 0.97f, 0.8f};
        private static final float[] ORANGE_SKY = {0xFF / 255f, 0x8A / 255f, 0x2A / 255f};
        private static final float[][] OUTLINE = {{1f, 0.62f, 0.02f}, {1f, 0.86f, 0.2f}, {1f, 0.98f, 0.82f}};
        private static final float FIOS_AT = 0.72f;

        private static final class Beat {
            int age;
            float k;
        }

        private static final class Star {
            Vec3 p;
            Vec3 prev;
            Vec3 v;
            int age;
            int life;
            float s;
            float tw;
        }

        private static final class Orbit {
            Vector3f n;
            float ph;
            float speed;
            float arc;
            float r;
            float h;
        }

        private Vec3 center;
        private Vec3 centerPrev;
        private float k;
        private int fireAge = -1;
        private boolean lost;
        private Vec3 boomAt;
        private float glow;
        private float glowPrev;
        private float amb;
        private float ambPrev;
        private float dark;
        private float darkPrev;
        private float orange;
        private float orangePrev;
        private float line;
        private float linePrev;
        private final List<Beat> beats = new ArrayList<>();
        private final List<Star> stars = new ArrayList<>();
        private final List<Orbit> trails = new ArrayList<>();
        private final List<Orbit> fios = new ArrayList<>();

        Explosion() {
            for (int i = 0; i < 4; i++) {
                Orbit o = new Orbit();
                o.n = new Vector3f(0, 1, 0).add(randomDir().mul(0.55f)).normalize();
                o.ph = i / 4f * TAU;
                o.speed = (0.2f + 0.08f * RANDOM.nextFloat()) * (i % 2 == 1 ? -1 : 1);
                o.arc = 2.2f + RANDOM.nextFloat();
                o.r = 1.05f + 0.35f * RANDOM.nextFloat();
                o.h = -0.3f + 0.9f * RANDOM.nextFloat();
                trails.add(o);
            }
            for (int i = 0; i < 5; i++) {
                Orbit o = new Orbit();
                o.n = randomDir();
                o.ph = RANDOM.nextFloat() * TAU;
                o.speed = (0.45f + 0.25f * RANDOM.nextFloat()) * (i % 2 == 1 ? -1 : 1);
                o.r = 1.5f + 0.22f * i;
                fios.add(o);
            }
        }

        @Override
        void receive(Vec3 p, Vec3 dir, float a, float b, float c) {
            if (c >= 2) {
                lost = true;
                return;
            }
            centerPrev = center == null ? p : center;
            center = p;
            if (c >= 1) {
                if (fireAge < 0) {
                    fireAge = age;
                    boomAt = p;
                }
                return;
            }
            k = Mth.clamp(a, 0, 1);
            if (b > 0.5f) {
                // a beat: each one closer to the last (the server keeps the clock)
                Beat bt = new Beat();
                bt.k = k;
                beats.add(bt);
            }
        }

        private float beatK() {
            float b = 0;
            for (Beat x : beats) {
                b = Math.max(b, (float) Math.exp(-x.age * 0.55f));
            }
            return b;
        }

        private Vec3 bodyPoint(LivingEntity c) {
            Vec3 l = flatLook(c), sd = sideOf(l);
            return c.position().add(sd.scale((RANDOM.nextFloat() - 0.5) * 0.8)).add(l.scale((RANDOM.nextFloat() - 0.5) * 0.45)).add(0, 0.1 + RANDOM.nextFloat() * 1.85, 0);
        }

        @Override
        boolean tick() {
            if (center == null) {
                return true;
            }
            boolean fired = fireAge >= 0;
            int since = fired ? age - fireAge : 0;
            if (!lost && !fired && ScreenFx.now() - heard > 6) {
                lost = true;
            }
            for (Beat b : beats) {
                b.age++;
            }
            beats.removeIf(b -> b.age >= 14);
            // stars rising off the body (him evaporating in yellow light)
            LivingEntity c = body();
            if (!fired && !lost && c != null) {
                float rate = 1 + 5 * k;
                int n = (int) Math.floor(rate) + (RANDOM.nextFloat() < rate % 1 ? 1 : 0);
                for (int i = 0; i < n; i++) {
                    Star s = new Star();
                    s.p = s.prev = bodyPoint(c);
                    s.v = randomVec().scale(0.02).add(0, 0.035 + 0.05 * RANDOM.nextFloat(), 0);
                    s.life = 10 + rndInt(12);
                    s.s = 0.12f + 0.16f * RANDOM.nextFloat();
                    s.tw = RANDOM.nextFloat() * TAU;
                    stars.add(s);
                }
            }
            for (Star s : stars) {
                s.prev = s.p;
                s.age++;
                s.p = s.p.add(s.v);
                s.v = s.v.scale(0.97);
            }
            stars.removeIf(s -> s.age >= s.life);
            float bk = beatK();
            glowPrev = glow;
            ambPrev = amb;
            darkPrev = dark;
            orangePrev = orange;
            linePrev = line;
            float gT = fired || lost ? 0 : 0.06f + 0.22f * k + 0.15f * bk;
            // the world goes darker and darker until he blows up (Stark 2026-11-29 "fica chave"); he and the light stay lit
            float dT = fired || lost ? 0 : clamp(age / 12f, 0, 1) * (0.25f + 0.65f * k);
            // the light: strong on the charge, far stronger at the explosion (it swallows everything), then going down
            float aT = fired ? (since < 30 ? 3.2f : Math.max(0, 3.2f * (1 - (since - 30) / 150f))) : lost ? 0 : 0.5f + 1.2f * k + 0.35f * bk;
            float oT = fired ? (since < 40 ? smooth(since / 4f) : Math.max(0, 1 - (since - 40) / 140f)) : 0;
            glow += (gT - glow) * 0.5f;
            dark += (dT - dark) * (fired ? 0.5f : 0.25f);
            amb += (aT - amb) * (fired ? 0.6f : 0.4f);
            orange += (oT - orange) * 0.5f;
            boolean on = !fired && !lost;
            line += ((on ? 1 : 0) - line) * (on ? 0.35f : 0.25f);
            if (fired) {
                return since > 190;
            }
            return lost && amb < 0.01f && dark < 0.01f && line < 0.01f;
        }

        @Override
        float outline(float partial) {
            return linePrev + (line - linePrev) * partial;
        }

        @Override
        float[][] outlineColors() {
            return OUTLINE;
        }

        @Override
        float fill(float partial) {
            return glowPrev + (glow - glowPrev) * partial;
        }

        @Override
        float[] fillColor() {
            return GLOW;
        }

        private Vec3 c(float partial) {
            return fireAge >= 0 ? boomAt : centerPrev.lerp(center, partial);
        }

        @Override
        GokuFx.Light light(float partial) {
            if (center == null) {
                return null;
            }
            float a = ambPrev + (amb - ambPrev) * partial, d = darkPrev + (dark - darkPrev) * partial, o = orangePrev + (orange - orangePrev) * partial;
            if (fireAge < 0) {
                return new GokuFx.Light(c(partial), AMB, a, 9 + 9 * k, 0.32f, 1 + 2 * k, d, ORANGE_SKY, 0);
            }
            // the explosion: yellow-white near and orange far out (outside the blow's radius too)
            float since = age - fireAge + partial, near = smooth(1 - (since - 8) / 30);
            float[] col = {1f, 0.86f - 0.36f * (1 - near), 0.3f - 0.18f * (1 - near)};
            return new GokuFx.Light(boomAt, col, a, 70, 0.5f * near + 0.3f * (1 - near), 12, d, ORANGE_SKY, o * 0.6f);
        }

        @Override
        void draw(Vec3 camera, float partial, boolean render) {
            if (!render || center == null || fireAge >= 0 || lost) {
                return;
            }
            Vec3 cw = c(partial);
            Vector3f c = rel(cw, camera);
            float g = glowPrev + (glow - glowPrev) * partial, t = age + partial;
            blob(c, 3 + 3 * k, GLOW, 0.2f + 0.35f * g);
            // the stars: little four-point stars twinkling as they rise
            for (Star s : stars) {
                float a = (s.age + partial) / s.life, tw = 0.6f + 0.4f * Mth.sin(t * 1.7f + s.tw);
                star(rel(s.prev.lerp(s.p, partial), camera), s.s * tw * (1 - 0.4f * a), s.s * 0.16f, s.tw, SPARK, smooth(a * 5) * (1 - smooth((a - 0.6f) / 0.4f)));
            }
            // energy trails circling him (wide, thinning to the tail)
            float tk = smooth(age / 8f) * (0.35f + 0.65f * k);
            for (Orbit tr : trails) {
                Vector3f[] uv = frame(tr.n);
                Vector3f ctr = new Vector3f(c).add(0, tr.h, 0);
                float head = tr.ph + t * tr.speed, rad = tr.r * (0.9f + 0.25f * k);
                int seg = 16;
                Vector3f prevP = null;
                for (int i = 0; i <= seg; i++) {
                    float s = i / (float) seg, ang = head - Math.signum(tr.speed) * s * tr.arc;
                    Vector3f q = new Vector3f(ctr).add(new Vector3f(uv[0]).mul(Mth.cos(ang) * rad)).add(new Vector3f(uv[1]).mul(Mth.sin(ang) * rad));
                    if (prevP != null) {
                        float s0 = (i - 1) / (float) seg;
                        float w0 = (0.05f + 0.13f * k) * (float) Math.pow(1 - s0, 1.2) + 0.005f, w1 = (0.05f + 0.13f * k) * (float) Math.pow(1 - s, 1.2) + 0.005f;
                        band(prevP, q, w0, w1, TRAIL, 0.9f * tk * (1 - 0.7f * s0), BOLT, 0.9f * tk * (1 - 0.7f * s));
                    }
                    prevP = q;
                }
            }
            // the threads circling him just before he blows (thin, closing in and speeding up)
            if (k > FIOS_AT) {
                float fk = smooth((k - FIOS_AT) / 0.12f);
                for (Orbit f : fios) {
                    Vector3f[] uv = frame(f.n);
                    float rad = f.r * (1.25f - 0.35f * fk), head = f.ph + t * f.speed * (1 + 1.5f * fk);
                    int seg = 36;
                    Vector3f prevP = null;
                    for (int i = 0; i <= seg; i++) {
                        float s = i / (float) seg, ang = head - Math.signum(f.speed) * s * TAU * 0.85f;
                        Vector3f q = new Vector3f(c).add(new Vector3f(uv[0]).mul(Mth.cos(ang) * rad)).add(new Vector3f(uv[1]).mul(Mth.sin(ang) * rad));
                        if (prevP != null) {
                            float s0 = (i - 1) / (float) seg;
                            band(prevP, q, 0.022f * (1 - 0.8f * s0) + 0.004f, 0.022f * (1 - 0.8f * s) + 0.004f, FIO, fk * (1 - 0.6f * s0), BOLT, fk * (1 - 0.6f * s));
                        }
                        prevP = q;
                    }
                }
            }
            // each beat: a thin golden shell opening round him
            for (Beat b : beats) {
                float kk = (b.age + partial) / 14;
                KiMesh.P w = KiMesh.p(KiMesh.AURA_SHOCK);
                w.color = AMB;
                w.seed = 1.7f;
                w.time = (b.age + partial) / 20;
                w.alpha = (1 - kk) * (1 - kk) * (0.12f + 0.2f * b.k);
                KiMesh.queue(KiMesh.Mesh.BALL, KiMesh.sphere(c, 0.5f + (1.4f + 2.6f * b.k) * easeOut(kk)), w, KiMesh.BOTH, 13);
            }
        }
    }
}
