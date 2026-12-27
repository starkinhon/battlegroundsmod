// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

// Jinwoo himself: his body follows the recording exactly where it was (the player's own model, moved part by part), the two
// daggers sit in his hands whatever he is doing, and he leaves copies of shadow behind.
public final class JwBody {
    private static final float PX = .9375f / 16;
    private static final int NONE = 99, TORSO = 0, HEAD = 1, ARM_R = 2, ARM_L = 3, LEG_R = 4, LEG_L = 5;
    // how far the wrist opens the blade from square to the arm (90: in line with it), when no recording says so
    private static final float REST = 25 * Mth.DEG_TO_RAD;
    private static final int WRIST = 46;

    static final class Hands {
        int state = JwNet.SMOKE;
        float v = 1; // how much of them is smoke
        float hot, grow = 1;
        double seen;
        final JwFita.Live[] trail = {new JwFita.Live(false, .34f), new JwFita.Live(true, .34f)};
        double trailUntil;
        float reach = 1.9f;
        final Vec3[] base = new Vec3[2], tip = new Vec3[2];
        final Matrix4f[] seen1 = new Matrix4f[2]; // where he last saw each himself
        final float[] wrist = {REST, REST};
    }

    private static final class Ghost {
        Matrix4f[] parts;
        Vec3 at;
        float t, seconds, seed;
        Vec3 v;
    }

    private static final Map<Integer, Hands> HANDS = new HashMap<>();
    private static final List<Ghost> GHOSTS = new ArrayList<>();
    // the pose each one had when last drawn, from the feet: what an afterimage copies
    private static final Map<Integer, Matrix4f[]> POSES = new HashMap<>();
    private static JwGl.Mat vulto;

    private JwBody() {
    }

    static Hands hands(int id) {
        return HANDS.computeIfAbsent(id, i -> new Hands());
    }

    static boolean active() {
        return !HANDS.isEmpty() || !GHOSTS.isEmpty();
    }

    static void clear() {
        HANDS.clear();
        GHOSTS.clear();
        POSES.clear();
    }

    // the bones of the preview's figure at one moment of a recording, in the scene
    static Matrix4f[] figure(JwPlay p, ClientLevel level, float f) {
        JwClip.Actor a = p.c.actors.get("J");
        Vec3 at = p.place(level, a, f);
        Matrix4f g = new Matrix4f().rotateY(p.s.yaw).rotateXYZ(a.get(4, f), a.get(3, f), a.get(5, f));
        Matrix4f hip = joint(g, a, f, 6, 28, 0, 12), torso = joint(hip, a, f, 9, NONE, 0, 0);
        Matrix4f[] m = {torso, joint(torso, a, f, 12, 31, 0, 12), joint(torso, a, f, 15, 34, -6, 10), joint(torso, a, f, 18, 37, 6, 10),
                joint(hip, a, f, 21, 40, -2, 0), joint(hip, a, f, 24, 43, 2, 0)};
        Matrix4f move = new Matrix4f().translation((float) (at.x - p.s.x), (float) (at.y - p.s.y), (float) (at.z - p.s.z));
        for (int i = 0; i < 6; i++) {
            m[i] = new Matrix4f(move).mul(m[i]);
        }
        return m;
    }

    // k: the first number of its turn. o: the first of how far it is from its place, in pixels, which only the clips made from a
    // pose sheet have (tools/jinwoo/adagas): the hips sink, the feet stay on the ground, a bent shoulder comes down.
    private static Matrix4f joint(Matrix4f up, JwClip.Actor a, float f, int k, int o, float x, float y) {
        return new Matrix4f(up).translate((x + a.get(o, f)) * PX, (y + a.get(o + 1, f)) * PX, a.get(o + 2, f) * PX).rotateXYZ(a.get(k, f), a.get(k + 1, f), a.get(k + 2, f));
    }

    // Called for every player model that is posed (mixin/PlayerModelMixin).
    public static void apply(LivingEntity e, PlayerModel<?> model, float age) {
        if (age == 0 || !(e.level() instanceof ClientLevel level) || !JwFx.known(e) && !JwVeste.hidden(e.getId())) {
            return;
        }
        float partial = Mth.clamp(age - e.tickCount, 0, 1);
        boolean own = Minecraft.getInstance().screen instanceof net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen<?> && e == Minecraft.getInstance().player;
        JwPlay p = own ? null : JwFx.body(e.getId());
        if (p == null) {
            if (!own) {
                JwMao.pose(e, model, partial);
                keep(e, model, partial);
            }
            return;
        }
        if (JwBolso.is(p)) {
            JwBolso.pose(model, JwBolso.in(e.getId()));
            keep(e, model, partial);
            return;
        }
        double T = JwFx.clock();
        float w = p.from == null ? share(p, T) : leaving(p, T);
        if (w <= .001f) {
            return;
        }
        p.follow(level, partial, T);
        Matrix4f[] m = figure(p, level, p.at(T));
        Vec3 feet = e.getPosition(partial);
        if (e instanceof Player && e.isCrouching()) {
            feet = feet.add(0, -.125 * e.getScale(), 0);
        }
        // when the server has him somewhere else (lag, a wall), the figure goes with him
        JwClip.Actor a = p.c.actors.get("J");
        Vec3 off = e.getPosition(partial).subtract(p.place(level, a, p.at(T)));
        double far = off.length();
        double k = far < 1.6 ? 0 : Math.min(1, (far - 1.6) / 2);
        Matrix4f into = new Matrix4f().rotateY((180 - Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot)) * Mth.DEG_TO_RAD).scale(e.getScale()).scale(-.9375f, -.9375f, .9375f)
                .translate(0, -1.501f, 0).invert()
                .translate((float) (p.s.x - feet.x + off.x * k), (float) (p.s.y - feet.y + off.y * k), (float) (p.s.z - feet.z + off.z * k));
        float in = coming(p, T);
        if (p.from != null && in < 1) {
            Vector3f d = new Vector3f((float) (p.s.x - feet.x + off.x * k), (float) (p.s.y - feet.y + off.y * k), (float) (p.s.z - feet.z + off.z * k)).negate();
            for (int i = 0; i < 6; i++) {
                m[i] = blend(new Matrix4f().translation(d).mul(p.from[i]), m[i], in);
            }
        }
        part(model.body, into, m[TORSO], 0, 12, w);
        part(model.head, into, m[HEAD], 0, 0, w);
        part(model.rightArm, into, m[ARM_R], 1, 0, w);
        part(model.leftArm, into, m[ARM_L], -1, 0, w);
        part(model.rightLeg, into, m[LEG_R], 0, 0, w);
        part(model.leftLeg, into, m[LEG_L], 0, 0, w);
        model.hat.copyFrom(model.head);
        keep(e, model, partial);
    }

    // How much of the recording he is in now: it comes in and lets go in a moment.
    private static float share(JwPlay p, double T) {
        return Math.min(coming(p, T), leaving(p, T));
    }

    private static float coming(JwPlay p, double T) {
        return smooth((T - p.t0 - p.skip / JwClip.FPS) / .08);
    }

    private static float leaving(JwPlay p, double T) {
        return smooth(Math.min(1, (p.body() - T + p.t0) / .16) * (p.stop >= 0 ? Mth.clamp(1 - (T - p.stop) / .16, 0, 1) : 1));
    }

    private static float smooth(double t) {
        float w = (float) Mth.clamp(t, 0, 1);
        return w * w * (3 - 2 * w);
    }

    // A blow of the daggers goes on from wherever the one before left him: without this he stood up straight for a moment between
    // them, and a strong let go early jumped to the full charge.
    static void follows(JwPlay p) {
        if (p.name.startsWith("lam_c") || p.name.equals("lam_forte") || p.name.equals("lam_barragem")) {
            p.wrist = hands(p.owner).wrist.clone();
            p.from = POSES.get(p.owner);
            p.from1 = hands(p.owner).seen1.clone();
        }
    }

    // The same arm of the recording as he sees it himself: from his eyes, whichever way he looks meanwhile (x right, y up, -z ahead;
    // the shoulder, y up the arm). Null: he is in none.
    private static Matrix4f swung(LivingEntity e, boolean right) {
        JwPlay p = JwFx.body(e.getId());
        if (p == null || JwBolso.is(p) || !(e.level() instanceof ClientLevel level) || leaving(p, JwFx.clock()) <= .001f) {
            return null;
        }
        Matrix4f[] m = figure(p, level, p.at(JwFx.clock()));
        Vector3f eye = m[HEAD].transformPosition(new Vector3f(0, 4 * PX, 2 * PX));
        // a little up and ahead of where they really are, or most of a cut would go by under what he sees
        return new Matrix4f().translate(0, .36f, -.42f).rotateY(Mth.PI - p.s.yaw).translate(-eye.x, -eye.y, -eye.z).mul(m[right ? ARM_R : ARM_L]).translate((right ? 1 : -1) * PX, 0, 0);
    }

    private static Matrix4f blend(Matrix4f a, Matrix4f b, float w) {
        Vector3f s = a.getScale(new Vector3f());
        return new Matrix4f().translate(a.getTranslation(new Vector3f()).lerp(b.getTranslation(new Vector3f()), w))
                .rotate(a.getNormalizedRotation(new Quaternionf()).slerp(b.getNormalizedRotation(new Quaternionf()), w)).scale(s);
    }

    private static void part(ModelPart q, Matrix4f into, Matrix4f world, float px, float py, float w) {
        Matrix4f m = new Matrix4f(into).mul(world).translate(px * PX, py * PX, 0).rotateX(Mth.PI);
        Vector3f p = m.getTranslation(new Vector3f()).mul(16);
        Quaternionf r = m.getUnnormalizedRotation(new Quaternionf()).normalize();
        if (w < 1) {
            r = new Quaternionf().rotationZYX(q.zRot, q.yRot, q.xRot).slerp(r, w);
            p = new Vector3f(q.x, q.y, q.z).lerp(p, w);
        }
        q.x = p.x;
        q.y = p.y;
        q.z = p.z;
        // not JOML's own getEulerAnglesZYX: once the turn to the side is wide it gives another tilt, and the chest came off the
        // body in the first cuts (Stark 2026-12-25)
        Matrix3f t = r.get(new Matrix3f());
        q.xRot = (float) Math.atan2(t.m12(), t.m22());
        q.yRot = (float) Math.asin(Mth.clamp(-t.m02(), -1, 1));
        q.zRot = (float) Math.atan2(t.m01(), t.m00());
    }

    // Remembers the pose as the preview's six bones, from the feet.
    private static void keep(LivingEntity e, PlayerModel<?> model, float partial) {
        if (POSES.size() > 64) {
            POSES.clear();
        }
        Matrix4f out = new Matrix4f().rotateY((180 - Mth.rotLerp(partial, e.yBodyRotO, e.yBodyRot)) * Mth.DEG_TO_RAD).scale(e.getScale()).scale(-.9375f, -.9375f, .9375f)
                .translate(0, -1.501f, 0);
        POSES.put(e.getId(), new Matrix4f[] {bone(out, model.body, 0, 12), bone(out, model.head, 0, 0), bone(out, model.rightArm, 1, 0), bone(out, model.leftArm, -1, 0),
                bone(out, model.rightLeg, 0, 0), bone(out, model.leftLeg, 0, 0)});
    }

    // The six bones a body was last drawn with, from its feet (null: not drawn yet).
    static Matrix4f[] pose(int id) {
        return POSES.get(id);
    }

    private static Matrix4f bone(Matrix4f out, ModelPart q, float px, float py) {
        return new Matrix4f(out).translate(q.x / 16, q.y / 16, q.z / 16).rotate(new Quaternionf().rotationZYX(q.zRot, q.yRot, q.xRot)).rotateX(Mth.PI).scale(1 / .9375f)
                .translate(-px * PX, -py * PX, 0);
    }

    // ---------- the daggers ----------

    // The blade's curve, in pixels (preview 24adaga.js).
    private static float curve(float k) {
        return 4.3f * k * k - 1.5f * Mth.sin(k * 3);
    }

    // Where a dagger is in the world: its matrix from a point of the world.
    static Matrix4f held(LivingEntity e, boolean right, float partial, Vec3 feet, Vec3 cam) {
        Minecraft mc = Minecraft.getInstance();
        if (e == mc.cameraEntity && mc.options.getCameraType().isFirstPerson() && !com.starkinhon.battlegroundsmod.client.VimanaView.behind()) {
            lens = com.mojang.blaze3d.systems.RenderSystem.getProjectionMatrix().m11();
            Vec3 d = cam.subtract(feet);
            Matrix4f m = com.starkinhon.battlegroundsmod.client.FirstPersonAnimation.arm(right);
            m = m != null ? inFist(m, right, REST) : eyes(e, right, partial);
            return new Matrix4f().translate((float) d.x, (float) d.y, (float) d.z).rotate(new Quaternionf(mc.gameRenderer.getMainCamera().rotation())).mul(m);
        }
        Matrix4f arm = HandTrack.held(e, right, partial);
        return arm == null ? null : inFist(arm, right, wrist(e, right));
    }

    // Held like any sword, out of the front of the fist, the curve going up (Stark 2026-12-26).
    private static Matrix4f inFist(Matrix4f arm, boolean right, float wrist) {
        float s = right ? 1 : -1;
        return arm.translate(-s * PX, -9.05f * PX, .3f * PX).rotateX(Mth.HALF_PI + wrist).rotateY(s * Mth.HALF_PI);
    }

    // How open his wrist is now: the clips made from a pose sheet say it (tools/jinwoo/adagas).
    private static float wrist(LivingEntity e, boolean right) {
        Hands h = hands(e.getId());
        int i = right ? 0 : 1;
        float to = REST;
        JwPlay p = JwFx.body(e.getId());
        if (p != null) {
            double T = JwFx.clock();
            JwClip.Actor a = p.c.actors.get("J");
            if (a != null && a.c.length > WRIST + 1) {
                to = a.get(WRIST + i, p.at(T));
            }
            to = Mth.lerp(leaving(p, T), REST, Mth.lerp(coming(p, T), p.wrist == null ? REST : p.wrist[i], to));
        }
        return h.wrist[i] = to;
    }

    // How wide the world is seen, so that the arms, which the game always draws with the same lens, stay on the daggers.
    public static float lens = 1;

    // Seen by himself (client/FirstPersonAnimation draws the arms on these): from the eye, x right, y up, -z ahead. Low at each
    // side, blades up and ahead, swinging with the arm.
    public static Matrix4f eyes(LivingEntity e, boolean right, float partial) {
        Matrix4f m = still(e, right, partial), go = swung(e, right);
        Matrix4f[] seen = hands(e.getId()).seen1;
        int i = right ? 0 : 1;
        if (go != null) {
            JwPlay p = JwFx.body(e.getId());
            double T = JwFx.clock();
            Matrix4f was = p.from1 == null || p.from1[i] == null ? m : p.from1[i];
            // after the last rip his arms stay wide open, where he can't see them: to him the daggers come back sooner
            float back = p.name.equals("lam_c5") ? smooth((.75 - T + p.t0) / .2) : 1;
            if (p.name.equals("lam_forte")) {
                // charging, his arms are wide open behind him, where he can't see them: to him the daggers only draw back and shake
                float k = smooth((T - p.t0) / .5), z = .006f * k * Mth.sin((float) (T * 70) + i);
                m = new Matrix4f().translate((right ? 1 : -1) * .07f * k + z, .05f * k - z, .16f * k).mul(m);
                back = smooth((T - p.t0 - 1.16) / .02);
            }
            m = blend(m, blend(was, inFist(go, right, wrist(e, right)), coming(p, T)), Math.min(back, leaving(p, T)));
        }
        seen[i] = new Matrix4f(m);
        return m;
    }

    private static Matrix4f still(LivingEntity e, boolean right, float partial) {
        float s = right ? 1 : -1, sw = e.getAttackAnim(partial), k = Mth.sin(sw * sw * Mth.PI), h = Mth.sin(Mth.sqrt(sw) * Mth.PI);
        Matrix4f m = new Matrix4f();
        if (e instanceof net.minecraft.client.player.LocalPlayer p) {
            // the game's own lag of the hands behind the look
            m.rotateX((p.getViewXRot(partial) - Mth.lerp(partial, p.xBobO, p.xBob)) * .1f * Mth.DEG_TO_RAD)
                    .rotateY((p.getViewYRot(partial) - Mth.lerp(partial, p.yBobO, p.yBob)) * .1f * Mth.DEG_TO_RAD);
        }
        return m.translate(s * (.5f - h * .42f), -.46f + h * .16f, -.9f - k * .22f).rotateY(s * (.25f + h * .7f)).rotateX(-.85f - k * .9f).rotateZ(s * (-.1f + h * .5f)).rotateY(-s * 1.1f);
    }

    // How much of them is smoke now, 1 when they are not in his hands.
    public static float smoke(LivingEntity e) {
        Hands h = HANDS.get(e.getId());
        return h == null ? 1 : h.v;
    }

    static void frame(ClientLevel level, float dt, double T, Vec3 cam, float partial) {
        HANDS.entrySet().removeIf(q -> level.getEntity(q.getKey()) == null);
        for (var q : HANDS.entrySet()) {
            if (level.getEntity(q.getKey()) instanceof LivingEntity e) {
                daggers(level, e, q.getValue(), dt, T, cam, partial);
            }
        }
        GHOSTS.removeIf(g -> (g.t += dt) >= g.seconds);
        for (Ghost g : GHOSTS) {
            draw(g);
        }
    }

    private static void daggers(ClientLevel level, LivingEntity e, Hands h, float dt, double T, Vec3 cam, float partial) {
        // they go in smoke when his hands go in his pockets
        boolean show = h.state == JwNet.IN_HAND && !JwBolso.busy(e) && !e.isInvisible() && !e.isSpectator() && e.isAlive() && !JwFx.hidden(e.getId());
        float to = show ? 0 : 1, old = h.v;
        h.v = Mth.clamp(h.v + (show ? -dt / .32f : dt / .55f), 0, 1);
        h.hot = Math.max(0, h.hot - h.hot * dt * 9);
        for (JwFita.Live l : h.trail) {
            l.step(dt);
        }
        if (JwFx.hidden(e.getId())) {
            h.v = old < 1 ? .999f : 1;
            h.trail[0].cut();
            h.trail[1].cut();
        }
        Vec3 feet = e.getPosition(partial);
        if (h.v < 1 && !JwFx.hidden(e.getId())) {
            boolean moving = h.v != to;
            for (int i = 0; i < 2; i++) {
                boolean right = i == 0;
                Matrix4f m = held(e, right, partial, feet, cam);
                if (m == null) {
                    continue;
                }
                float q = right ? 1 : -1;
                Vec3 base = point(m, feet, 0, 3), tip = point(m, feet, curve(1) * q, 19.5f);
                h.base[i] = base;
                h.tip[i] = tip;
                piece(m, feet, right, h.v, h.hot, h.grow);
                if (T < h.trailUntil) {
                    Vec3 far = base.add(tip.subtract(base).scale(h.reach));
                    h.trail[i].add(base.lerp(far, .1), far, feet, 1);
                }
                JwLamps.add(tip, 2.6f, .16f * (1 - h.v) * (1 + h.hot), right ? JwLamps.BLUE : JwLamps.RED);
                if (moving && old != h.v) {
                    smoke(m, feet, q, h.v, !show, dt);
                }
            }
            if (old > 0 && h.v == 0) {
                h.hot = 1.5f;
                for (int i = 0; i < 2; i++) {
                    if (h.base[i] != null) {
                        JwLamps.boom(h.base[i], 1.5f, .3f, i == 0 ? JwLamps.BLUE : JwLamps.RED);
                    }
                }
            }
        } else {
            h.trail[0].cut();
            h.trail[1].cut();
        }
        h.trail[0].draw(0);
        h.trail[1].draw(7.7f);
    }

    private static Vec3 point(Matrix4f m, Vec3 feet, float x, float y) {
        Vector3f p = m.transformPosition(new Vector3f(x * PX, y * PX, 0));
        return feet.add(p.x, p.y, p.z);
    }

    // The smoke a dagger becomes, or comes back from, along the blade where it is right now.
    private static void smoke(Matrix4f m, Vec3 feet, float q, float v, boolean leaving, float dt) {
        float u = Mth.clamp(1.05f - v * 1.15f, 0, 1);
        int n = Math.max(1, Math.round(dt * 300));
        for (int i = 0; i < n; i++) {
            float k = Mth.clamp(u + JwParts.rr(-.1, .13), 0, 1), y = -5 + k * 24;
            Vec3 p = point(m, feet, curve(Mth.clamp((y - 2) / 17.5f, 0, 1)) * q + JwParts.rr(-.8, .8), y);
            if (leaving) {
                JwParts.wisp(p, new Vec3(JwParts.rr(-.35, .35), JwParts.rr(.5, 1.5), JwParts.rr(-.35, .35)), JwParts.rr(.10, .24), JwParts.rr(.45, .95), JwParts.RND.nextFloat() < .3f ? 1 : .35f);
            } else {
                Vec3 o = new Vec3(JwParts.rr(-1, 1), JwParts.rr(-.7, .7), JwParts.rr(-1, 1)).scale(.34);
                JwParts.wisp(p.add(o), o.scale(-3.4), JwParts.rr(.08, .2), JwParts.rr(.22, .36), .7f);
            }
        }
    }

    // Out of his hands and back without the smoke: they are the ones flying.
    static void taken(int id, boolean out) {
        Hands h = hands(id);
        h.v = out ? 1 : 0;
        h.hot = out ? 0 : 2;
        h.trail[0].cut();
        h.trail[1].cut();
    }

    static void piece(Matrix4f m, Vec3 at, boolean right, float smoke, float hot, float grow) {
        JwGl.Scene o = JwGl.WORLD;
        Matrix4f w = new Matrix4f().translation((float) (at.x - o.x), (float) (at.y - o.y), (float) (at.z - o.z)).mul(m);
        for (String s : new String[] {right ? "adagaR" : "adagaL", right ? "adagaR_luz" : "adagaL_luz"}) {
            JwGl.Draw d = JwGl.add(s, o);
            d.model.set(w);
            d.set("uDs", smoke);
            d.set("uHot", hot);
            d.set("uGr", grow);
        }
    }

    // ---------- the copies he leaves ----------

    static void warm() {
        ghostMat();
    }

    private static JwGl.Mat ghostMat() {
        if (vulto == null) {
            JwGl.Mat m = JwGl.piece("vulto").mat;
            String vs = m.vs.replace("void main(){ vN = normal; vec3 p = position;",
                    "attribute float aJ; uniform mat4 uJ[6]; void main(){ mat4 J = uJ[int(aJ + .5)]; vN = mat3(J) * normal; vec3 p = (J * vec4(position, 1.)).xyz;")
                    .replace("vP = position;", "vP = p;");
            vulto = JwGl.make(vs, m.fs, 0, 2, "uK", 1, 1, "uSd", 1, 1, "uV", 3, 1, "uJ", 16, 6);
        }
        return vulto;
    }

    static void ghost(JwPlay p, float f, float seconds, Vec3 v) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null && p.c.actors.containsKey("J")) {
            Ghost g = new Ghost();
            g.parts = figure(p, level, f);
            g.at = new Vec3(p.s.x, p.s.y, p.s.z);
            start(g, seconds, v);
        }
    }

    // A copy of how he looks right now, somewhere (null: where he is).
    static void ghost(Entity e, Vec3 at, float turn, float seconds, Vec3 v) {
        Matrix4f[] m = POSES.get(e.getId());
        if (m != null) {
            Ghost g = new Ghost();
            g.parts = new Matrix4f[6];
            for (int i = 0; i < 6; i++) {
                g.parts[i] = new Matrix4f().rotateY(turn).mul(m[i]);
            }
            g.at = at == null ? e.getPosition(JwFx.partial()) : at;
            start(g, seconds, v);
        }
    }

    private static void start(Ghost g, float seconds, Vec3 v) {
        while (GHOSTS.size() >= 24) {
            GHOSTS.remove(0);
        }
        g.seconds = Math.max(.1f, seconds);
        g.v = v;
        g.seed = JwParts.rr(0, 30);
        GHOSTS.add(g);
    }

    private static void draw(Ghost g) {
        JwGl.Scene s = new JwGl.Scene().at(g.at.x, g.at.y, g.at.z, 0);
        JwGl.Draw d = JwGl.add(ghostMat(), JwGl.piece("vulto").geo, s, 0);
        float[] j = new float[96];
        for (int i = 0; i < 6; i++) {
            g.parts[i].get(j, i * 16);
        }
        d.set("uJ", j);
        d.set("uK", g.t / g.seconds);
        d.set("uSd", g.seed);
        d.set("uV", (float) g.v.x, (float) g.v.y, (float) g.v.z);
    }
}
