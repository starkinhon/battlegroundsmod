// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.power.powers.uchiha.Susanoo;
import com.starkinhon.battlegroundsmod.skill.SkillSpecs;
import com.starkinhon.battlegroundsmod.skill.SusanooSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// The Susanoo's arm: the sculpted model (EscModel "braco_madara", made by tools/escultura/braco_madara.py), one giant
// armored arm of translucent blue chakra: skirts of plates on the shoulder, a splinted gauntlet, a clawed hand, a shield
// with the three magatama and a wavy blade coming out of the fist. Queued while FxWorld's effects run, drawn by flush.
// The arm is posed with a two-bone reach (shoulder to hand, elbow pointing at a pole) every frame.
//
// It shows in two skills: the C counter (driven by the server through update: guard with the shield up, grab,
// crush, throw) and the Shift + C slash (the bracoEspada vfx, drawn from FxWorld through sword).
public final class SusanooArm {
    private static final float L1 = 2.1f;
    private static final float L2 = 2.0f;
    private static final float[] COR = FxDraw.rgb(0x2F8FFF);
    private static final float[] RIM = FxDraw.rgb(0xBFEAFF);
    private static final float[] MIST = FxDraw.rgb(0x7A6AD8);

    private static final String MODEL = "braco_madara";
    // The functions of previa/braco_madara.glsl, in order.
    private static final int BODY = 0, INK = 1, FLAME = 2;
    // Materials: the lit gems have no ink outline; the elbow's spikes would stick out through the shield.
    private static final int GEM = 5, SPIKES = 8, AURA = 11;
    // The shield is sculpted off to the side, at x = 12, on its own bone.
    private static final float SHIELD_X = 12;
    private static boolean broken;

    // One arm to draw this frame.
    private record Queued(Pose p, Shield sh, float reach, float opacity, float hit, float time) {
    }

    private static final List<Queued> QUEUE = new ArrayList<>();

    // ---------------------------------------------------------------- the C counter, as the server tells it
    // Phases sent by the server (ModPayloads.SusanooArm).
    public static final int GUARD = 0, GRAB = 1, HIT = 2, THROW = 3, END = 4;

    private static final class Counter {
        int caster;
        int target = -1;
        long guardStart;
        long grabStart = -1;
        int reach = 4;
        int crush = 60;
        long lastHit = -100;
        long throwStart = -1;
        long endStart = -1;
    }

    private static final Map<Integer, Counter> COUNTERS = new HashMap<>();

    public static void update(int caster, int target, int phase, int a, int b) {
        long now = ScreenFx.now();
        Counter c = COUNTERS.get(caster);
        if (phase == GUARD || c == null) {
            if (phase != GUARD && phase != GRAB) {
                return;
            }
            c = new Counter();
            c.caster = caster;
            c.guardStart = now;
            COUNTERS.put(caster, c);
        }
        switch (phase) {
            case GRAB -> {
                c.target = target;
                c.grabStart = now;
                c.reach = Math.max(1, a);
                c.crush = Math.max(1, b);
                c.endStart = -1;
            }
            case HIT -> c.lastHit = now;
            case THROW -> c.throwStart = now;
            case END -> {
                if (c.endStart < 0) {
                    c.endStart = now;
                }
            }
            default -> {
            }
        }
    }

    public static boolean active() {
        return !COUNTERS.isEmpty();
    }

    public static void clear() {
        COUNTERS.clear();
        QUEUE.clear();
    }

    // Called from FxWorld while its buffers are open.
    static void render(Vec3 camera, double now, float partial) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            COUNTERS.clear();
            return;
        }
        COUNTERS.values().removeIf(c -> level.getEntity(c.caster) == null || now - c.guardStart > 20 * 30
                || c.endStart >= 0 && now - c.endStart > 14 || c.throwStart >= 0 && now - c.throwStart > 36);
        for (Counter c : COUNTERS.values()) {
            counter(c, camera, now, partial);
        }
    }

    private static void counter(Counter c, Vec3 camera, double now, float partial) {
        Entity caster = FxAnchor.entity(c.caster);
        if (caster == null) {
            return;
        }
        SusanooSpec spec = SkillSpecs.get(Susanoo.SKILL, SusanooSpec.class, false);
        Vec3 feetW = caster.getPosition(partial);
        Vec3 look = caster.getViewVector(partial);
        Vector3f f = new Vector3f((float) look.x, 0, (float) look.z);
        if (f.lengthSquared() < 1.0E-4f) {
            f.set(0, 0, 1);
        }
        f.normalize();
        Vector3f left = new Vector3f(f.z, 0, -f.x);
        Vector3f feet = feetW.subtract(camera).toVector3f();
        Frame fr = new Frame(feet, left, f);
        float s = 1.15f;
        Vector3f shoulder = fr.at(-1.5f, 3.4f, -1.0f);
        Vector3f guard = fr.at(0.5f, 2.1f, 2.5f);
        Vector3f hold = fr.at(0, (float) spec.agarrar().altura(), (float) spec.agarrar().frente());

        float sinceGuard = (float) (now - c.guardStart);
        float form = smooth(sinceGuard / 12f);
        if (c.endStart >= 0) {
            form *= 1 - smooth((float) (now - c.endStart) / 12f);
        }
        if (c.throwStart >= 0) {
            form *= 1 - smooth(((float) (now - c.throwStart) - 22) / 12f);
        }
        Vector3f hand;
        float grip;
        float bend = 0.2f;
        float wave = 0;
        // how far the shoulder goes with the blow
        float weight = 0;
        float hit = 0;
        Vector3f pole = fr.dir(-1, -0.6f, 0);
        Vector3f facing = fr.dir(0, 0.1f, 1);
        if (c.grabStart < 0) {
            // Guard: the shield across the front, rising out of the ground behind him while it forms.
            // It comes up in an arc, thrusts out and locks.
            float k = smooth(sinceGuard / 9f);
            float lock = sinceGuard > 9 ? (float) Math.exp(-0.28f * (sinceGuard - 9)) * Mth.sin((sinceGuard - 9) * 0.75f) : 0;
            float breath = Mth.sin((float) now * 0.06f) * 0.04f * k;
            hand = lerp(fr.at(-1.6f, 0.8f, 0.4f), guard, k).add(fr.dir(0, 0.9f * Mth.sin(k * Mth.PI) - 0.10f * lock + breath, 0.42f * lock));
            facing = fr.dir(-0.9f * (1 - k), 0.1f + 0.5f * (1 - k), 1);
            grip = 0.85f;
        } else {
            float g = (float) (now - c.grabStart);
            Entity target = FxAnchor.entity(c.target);
            Vector3f held = target == null ? hold
                    : target.getPosition(partial).add(0, target.getBbHeight() / 2, 0).subtract(camera).toVector3f();
            float recoil = g < 4 ? Mth.sin(g / 4 * Mth.PI) * 0.45f : 0;
            facing = fr.dir(-1, 0.25f, -0.2f);
            pole = fr.dir(-1, -0.6f, -0.5f);
            bend = -0.2f;
            float throwAt = c.reach + c.crush;
            Vector3f cocked = fr.at(-1.5f, 4.3f, 0.7f);
            if (c.throwStart >= 0) {
                // Wound back, then flung forward with the whole shoulder, the claw snapping open.
                float t = (float) (now - c.throwStart);
                hand = lerp(cocked, fr.at(0.4f, 3.0f, 6.0f), smooth(t / 4f));
                hand = lerp(hand, fr.at(0.2f, 2.6f, 4.6f), smooth((t - 6) / 20f));
                grip = t < 2 ? 1.15f : -0.25f * (1 - smooth((t - 6) / 12f)) + 0.15f * smooth((t - 6) / 12f);
                weight = -0.5f * (1 - smooth(t / 3f)) + 0.7f * smooth(t / 3f) * (1 - smooth((t - 8) / 14f));
            } else if (g > throwAt - 6) {
                hand = lerp(held, cocked, smooth((g - (throwAt - 6)) / 6f));
                grip = 1.15f;
                weight = -0.5f * smooth((g - (throwAt - 6)) / 6f);
            } else {
                // Reaching: the open hand shoots out to the attacker, then closes around them and holds them up.
                hand = g < 1 ? lerp(guard, held, 0.5f) : held;
                hand.add(fr.dir(0, 0, -recoil));
                float pulse = Math.max(0, 1 - (float) (now - c.lastHit) / 4f);
                hit = pulse;
                if (pulse > 0) {
                    hand.add(fr.dir(hash(c.caster, (int) now, 1) - 0.5f, hash(c.caster, (int) now, 2) - 0.5f, 0).mul(0.25f * pulse));
                }
                // the claw opens wide on the way, then the fingers close one by one, harder than they need to
                float shut = g - c.reach;
                grip = shut < 0 ? -0.22f * smooth(g / 2) : -0.22f * (1 - smooth(shut / 1.5f)) + 1.5f * smooth(shut / 4) - 0.5f * smooth((shut - 4) / 3) + 0.35f * pulse;
                wave = 1 - smooth((shut - 3) / 4) + 0.8f * pulse;
                weight = 0.45f * smooth(g / 3) * (1 - smooth((g - 8) / 8));
                if (pulse > 0) {
                    FxDraw.billboard(held, 2.2f + pulse, 0, FxDraw.SOFT, 0.4f, COR, (0.35f + 0.3f * pulse) * form, true);
                }
            }
        }
        float opacity = FxAnchor.firstPersonSelf(c.caster) ? 0.35f : 1;
        shoulder.add(fr.dir(0, 0, weight));
        Pose p = pose(shoulder, hand, pole, s, grip, bend, wave);
        Shield sh = shield(p, facing, s);
        queue(p, sh, form, opacity, hit, (float) now);
        flames(points(p, sh), (float) now, s, form * opacity, c.caster * 31 + 9);
        mist(feet, (float) now, form * opacity);
    }

    // ---------------------------------------------------------------- Shift + C: the arm with the blade
    // feet: camera-relative; look: where the caster faces. Swings like the old ribbon arm: pulls back until golpe,
    // sweeps from right to left in 4 ticks, then fades by life. The blade lights up on the swing and dies in 6 ticks.
    static void sword(Vector3f feet, Vector3f look, float age, int life, float golpe, float scale, float opacity,
            int seed) {
        Vector3f f = new Vector3f(look.x, 0, look.z);
        if (f.lengthSquared() < 1.0E-4f) {
            return;
        }
        f.normalize();
        Vector3f left = new Vector3f(f.z, 0, -f.x);
        float s = 1.2f * scale;
        Vector3f shoulder = new Vector3f(feet).add(0, 4.2f * s, 0).add(new Vector3f(f).mul(-0.6f * s)).add(new Vector3f(left).mul(-1.6f * s));
        // the shoulder draws back with the blade, then goes in with it
        float weight = -0.45f * smooth(age / golpe) * (1 - smooth((age - golpe) / 1.5f)) + 0.75f * smooth((age - golpe) / 2.5f) * (1 - 0.5f * smooth((age - golpe - 7) / 10));
        shoulder.add(new Vector3f(f).mul(weight * s));
        float th = swordAngle(age, golpe);
        float form = smooth(age / 5) * (1 - smooth((age - life + 6) / 10)) * opacity;
        if (form <= 0.001f) {
            return;
        }
        float swing = age - golpe;
        Pose p = pose(shoulder, swordHand(shoulder, f, left, th, s), swordPole(f, left, th), s, 1, -0.15f);
        // The swing leaves a fan of the Susanoo's marbled chakra over all it swept (souls_vfx shape 48, u = age), its old
        // side torn into flame, gone 10 ticks after the swing (Stark 2026-11-22, option B of forja raios-rastro-lamina;
        // it was two straight BEAM strips on the blade and six copies of them behind).
        float glow = swing >= 0 ? Math.max(0, 1 - swing / 10) : 0;
        if (glow > 0) {
            int n = 14;
            float span = Math.min(4, swing + 0.001f);
            Pose prev = null;
            float prevU = 0;
            for (int k = 0; k <= n; k++) {
                float ta = swordAngle(Math.max(golpe, age - span * k / n), golpe);
                Pose g = pose(shoulder, swordHand(shoulder, f, left, ta, s), swordPole(f, left, ta), s, 1, -0.15f);
                float u = k / (float) n;
                if (prev != null) {
                    FxDraw.quadAt(prev.bladeBase, g.bladeBase, g.tip, prev.tip, prevU, u, FxDraw.LAMINA, Math.floorMod(seed, 64) / 255f, COR, glow * form,
                            glow * form, true);
                }
                prev = g;
                prevU = u;
            }
        }
        queue(p, null, form, form, swing >= 0 && swing < 3 ? 1 : 0, age);
        List<Vector3f> pts = points(p, null);
        pts.add(lerp(p.bladeBase, p.tip, 0.35f));
        pts.add(lerp(p.bladeBase, p.tip, 0.7f));
        flames(pts, age, s, form, seed);
        mist(feet, age, form);
    }

    // Back over the shoulder with a last pull before the blow, across in 4 ticks, a little past the end and back.
    private static float swordAngle(float a, float golpe) {
        if (a < golpe) {
            return Mth.lerp(FxWorld.easeOut(a / golpe), -1.0f, -2.1f) - 0.16f * smooth((a - golpe + 4) / 4);
        }
        return Mth.lerp(FxWorld.easeOut(Math.min(1, (a - golpe) / 4)), -2.26f, 1.4f) + 0.12f * Mth.sin(Mth.PI * smooth((a - golpe - 4) / 7));
    }

    // The cut comes down across: high behind the shoulder, level in front, low at the end.
    private static Vector3f swordHand(Vector3f shoulder, Vector3f f, Vector3f left, float th, float s) {
        float el = th < 0 ? -0.30f * th : -0.20f * th;
        Vector3f d = new Vector3f(f).mul(Mth.cos(th) * Mth.cos(el)).add(new Vector3f(left).mul(Mth.sin(th) * Mth.cos(el))).add(0, Mth.sin(el), 0);
        return d.mul(3.85f * s).add(shoulder).add(0, -0.5f, 0);
    }

    private static Vector3f swordPole(Vector3f f, Vector3f left, float th) {
        Vector3f d = new Vector3f(f).mul(Mth.cos(th)).add(new Vector3f(left).mul(Mth.sin(th)));
        return d.negate().add(0, 0.3f, 0);
    }

    // ---------------------------------------------------------------- posing
    // A point or direction in the caster's frame: x to his left, y up, z ahead.
    private record Frame(Vector3f feet, Vector3f left, Vector3f fwd) {
        Vector3f at(float x, float y, float z) {
            return new Vector3f(feet).add(dir(x, y, z));
        }

        Vector3f dir(float x, float y, float z) {
            return new Vector3f(left).mul(x).add(0, y, 0).add(new Vector3f(fwd).mul(z));
        }
    }

    // turn: the whole arm; a1, flex, wrist: the shoulder's, elbow's and wrist's turns round x.
    private record Pose(Matrix4f turn, float a1, float flex, float wristBend, float grip, float wave, Vector3f shoulder, Vector3f elbow, Vector3f wrist, Vector3f bladeBase,
            Vector3f tip, float scale) {
    }

    private record Shield(Matrix4f turn, Vector3f center, Vector3f up, Vector3f side) {
    }

    // Shoulder at shoulder, hand reaching for hand (two bones), the elbow bent toward pole. grip 0 = open hand,
    // 1 = fist (more squeezes harder).
    private static Pose pose(Vector3f shoulder, Vector3f hand, Vector3f pole, float scale, float grip, float wristBend) {
        return pose(shoulder, hand, pole, scale, grip, wristBend, 0);
    }

    // wave: the fingers close one after the other; grip below 0 opens the claw past straight.
    private static Pose pose(Vector3f shoulder, Vector3f hand, Vector3f pole, float scale, float grip, float wristBend, float wave) {
        Vector3f to = new Vector3f(hand).sub(shoulder);
        Vector3f d = new Vector3f(to).normalize();
        float dist = Mth.clamp(to.length() / scale, 0.6f, (L1 + L2) * 0.995f);
        Vector3f pz = new Vector3f(pole).sub(new Vector3f(d).mul(pole.dot(d)));
        if (pz.lengthSquared() < 1.0E-6f) {
            pz.set(0, 1, 0).sub(new Vector3f(d).mul(d.y));
        }
        pz.normalize().negate();
        Vector3f y = new Vector3f(d).negate();
        Vector3f x = new Vector3f(y).cross(pz);
        float a1 = (float) Math.acos(Mth.clamp((L1 * L1 + dist * dist - L2 * L2) / (2 * L1 * dist), -1, 1));
        float inner = (float) Math.acos(Mth.clamp((L1 * L1 + L2 * L2 - dist * dist) / (2 * L1 * L2), -1, 1));
        Matrix4f turn = new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, pz.x, pz.y, pz.z, 0, 0, 0, 0, 1);
        Matrix4f upper = new Matrix4f().translate(shoulder).mul(turn).scale(scale).rotateX(a1);
        float flex = -(Mth.PI - inner);
        Matrix4f elbow = new Matrix4f(upper).translate(0, -L1, 0).rotateX(flex);
        Matrix4f wrist = new Matrix4f(elbow).translate(0, -L2, 0).rotateX(wristBend);
        return new Pose(turn, a1, flex, wristBend, grip, wave, new Vector3f(shoulder), elbow.transformPosition(new Vector3f()), wrist.transformPosition(new Vector3f()),
                wrist.transformPosition(new Vector3f(0, -1.05f, 0)), wrist.transformPosition(new Vector3f(0, -10.45f, 0)), scale);
    }

    // The shield on the forearm, turned to face facing.
    private static Shield shield(Pose p, Vector3f facing, float scale) {
        Vector3f fd = new Vector3f(p.wrist).sub(p.elbow).normalize();
        Vector3f n = new Vector3f(facing).sub(new Vector3f(fd).mul(facing.dot(fd))).normalize();
        Vector3f x = new Vector3f(fd).cross(n);
        Vector3f at = lerp(p.elbow, p.wrist, 0.5f).add(new Vector3f(n).mul(0.70f * scale));
        return new Shield(new Matrix4f(x.x, x.y, x.z, 0, fd.x, fd.y, fd.z, 0, n.x, n.y, n.z, 0, 0, 0, 0, 1), at, fd.mul(scale), x.mul(scale));
    }

    // ---------------------------------------------------------------- drawing
    static boolean pending() {
        return !QUEUE.isEmpty();
    }

    // reach: how far from the shoulder the arm has formed (the model's units). hit: white flash of a squeeze or swing.
    // Without a shield it holds the blade.
    private static void queue(Pose p, Shield sh, float form, float opacity, float hit, float now) {
        if (opacity > 0.002f && form > 0.001f) {
            QUEUE.add(new Queued(p, sh, form * (sh == null ? 17 : 9), opacity, hit, now / 20f));
        }
    }

    // FxWorld, once into the frame and once into the glow layer; last = nothing draws after this one.
    static void flush(boolean glow, boolean last) {
        EscModel m = broken || QUEUE.isEmpty() ? null : EscModel.get(MODEL);
        if (m != null) {
            try {
                for (Queued q : QUEUE) {
                    draw(m, q, glow);
                }
            } catch (RuntimeException e) {
                broken = true;
                m.fail(e);
            }
        }
        if (last) {
            QUEUE.clear();
        }
    }

    private static void draw(EscModel m, Queued q, boolean glow) {
        Pose p = q.p;
        m.rest();
        EscModel.Bone arm = m.bone("om");
        arm.move.set(p.shoulder).div(p.scale);
        p.turn.getNormalizedRotation(arm.turn).rotateX(p.a1);
        m.bone("co").turn.rotationX(p.flex);
        m.bone("pu").turn.rotationX(p.wristBend);
        for (int k = 0; k < 4; k++) {
            float g = p.grip < 0 ? p.grip : Math.max(0, p.grip - p.wave * 0.16f * k);
            m.bone("n" + k).turn.rotationX(0.15f + g * (1.35f + 0.05f * k));
            m.bone("j" + k).turn.rotationX(0.1f + Math.max(g, g * 0.3f) * 1.5f);
        }
        m.bone("po").turn.rotationXYZ(p.grip * 0.9f, 0, 0.5f - p.grip * 0.9f);
        boolean shield = q.sh != null;
        if (shield) {
            EscModel.Bone b = m.bone("es");
            b.move.set(q.sh.center).div(p.scale).sub(SHIELD_X, 0, 0);
            q.sh.turn.getNormalizedRotation(b.turn);
        }
        m.solve();
        m.place(new Matrix4f().scaling(p.scale));
        m.set("Time", q.time);
        m.set("A", q.opacity);
        m.set("Alcance", q.reach);
        m.set("Bate", q.hit);
        m.ghost(BODY, INK, FLAME, 0.016f, AURA, mat -> mat != GEM, (mat, bone) -> switch (bone) {
            case "es" -> shield;
            case "la" -> !shield;
            default -> !(shield && mat == SPIKES);
        }, glow);
    }

    // Blue chakra flames rising off the joints and the shield corners.
    private static void flames(List<Vector3f> pts, float now, float scale, float form, int seed) {
        if (form <= 0.01f) {
            return;
        }
        for (int k = 0; k < pts.size(); k++) {
            for (int j = 0; j < 2; j++) {
                float life = 14 + 8 * hash(seed, k * 2 + j, 1);
                float u = ((now + hash(seed, k * 2 + j, 2) * life) % life) / life;
                Vector3f at = FxWorld.sphere(seed + j, k).mul(0.35f * scale).add(pts.get(k)).add(0, u * 1.6f * scale, 0);
                FxDraw.billboard(at, scale * (1.1f - 0.5f * u), hash(seed, k, 3) * 6, FxDraw.FIRE, 0.15f + u * 0.7f, FxDraw.mix(RIM, COR, u),
                        0.55f * form * (1 - u * 0.6f), true);
            }
        }
    }

    // Purple mist low around the caster's feet, like the reference.
    private static void mist(Vector3f feet, float now, float form) {
        if (form <= 0.01f) {
            return;
        }
        for (int k = 0; k < 7; k++) {
            float a = hash(71, k, 1) * Mth.TWO_PI + now * 0.004f;
            float r = 1.2f + 1.6f * hash(71, k, 2);
            Vector3f at = new Vector3f(feet).add(Mth.cos(a) * r, 0.5f + 0.4f * hash(71, k, 3), Mth.sin(a) * r);
            FxDraw.billboard(at, 2.4f + hash(71, k, 4), now * 0.01f + k, FxDraw.SMOKE, 0.3f, MIST, 0.28f * form, false);
        }
    }

    private static List<Vector3f> points(Pose p, Shield sh) {
        List<Vector3f> pts = new ArrayList<>(List.of(p.shoulder, lerp(p.shoulder, p.elbow, 0.5f), p.elbow, lerp(p.elbow, p.wrist, 0.5f), p.wrist));
        if (sh != null) {
            for (int s = -1; s <= 1; s += 2) {
                pts.add(new Vector3f(sh.center).add(new Vector3f(sh.up).mul(1.6f * s)).add(new Vector3f(sh.side).mul(1.05f)));
                pts.add(new Vector3f(sh.center).add(new Vector3f(sh.up).mul(1.6f * s)).add(new Vector3f(sh.side).mul(-1.05f)));
            }
        }
        return pts;
    }

    // ---------------------------------------------------------------- small math
    private static Vector3f lerp(Vector3f a, Vector3f b, float t) {
        return new Vector3f(a).lerp(b, Mth.clamp(t, 0, 1));
    }

    private static float smooth(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static float hash(int seed, int k, int salt) {
        return FxWorld.hash(seed, k, salt);
    }
}
