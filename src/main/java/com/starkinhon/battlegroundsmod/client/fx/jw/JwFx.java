// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;
import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.FxPost;
import com.starkinhon.battlegroundsmod.client.fx.FxShaders;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo;
import com.starkinhon.battlegroundsmod.power.powers.jinwoo.JwNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

// Everything the clients show of Sung Jinwoo: takes what the server says (JwNet) and draws it each frame.
public final class JwFx {
    private static final List<JwPlay> PLAYS = new ArrayList<>();
    // the one each body is following, by entity
    private static final Map<Integer, JwPlay> BODY = new HashMap<>();
    private static final List<Neon> NEONS = new ArrayList<>();
    private static final List<Slash> SLASHES = new ArrayList<>();
    private static final List<Ring> RINGS = new ArrayList<>();
    private static final List<Pool> POOLS = new ArrayList<>();
    private static final Set<Integer> KNOWN = new HashSet<>();
    private static ClientLevel world;
    private static double last = -1;
    private static float partial;

    private static final class Neon {
        int target;
        Vec3 at;
        Vec3 off, d;
        float L, w, t, dur = .55f;
        boolean red;
    }

    private static final class Slash {
        Vec3 at;
        float R, A, W, seed, t, dur, rx, ry, rz;
        boolean red;
    }

    private static final class Ring {
        Vec3 at;
        float R, w, t, dur;
        int color;
    }

    // a pool of shadow on the ground
    private static final class Pool {
        int lord;
        Vec3 at;
        float R, t, dur, grow, seed;
    }

    private JwFx() {
    }

    static double clock() {
        return (ScreenFx.now() + partial) / 20.0;
    }

    static float partial() {
        return partial;
    }

    static ClientLevel level() {
        return world;
    }

    // Somebody whose body this may pose.
    static boolean known(LivingEntity e) {
        return KNOWN.contains(e.getId()) || BODY.containsKey(e.getId());
    }

    static JwPlay body(int id) {
        JwPlay p = BODY.get(id);
        return p != null && p.c != null ? p : null;
    }

    // He is not there to be seen: inside the shadow, or faster than the eye.
    public static boolean hidden(int id) {
        if (JwRush.hidden(id) || JwTroca.hidden(id)) {
            return true;
        }
        JwPlay p = body(id);
        if (p == null || p.stop >= 0) {
            return false;
        }
        JwClip.Actor a = p.c.actors.get("J");
        return a != null && p.acting(clock()) && a.get(27, p.at(clock())) < .5f;
    }

    public static void onRenderLiving(net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        if (hidden(event.getEntity().getId())) {
            event.setCanceled(true);
        }
    }

    // ---------- from the server ----------

    public static void receive(int kind, int id, Vec3 pos, float[] f) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        if (level != world) {
            clear();
            world = level;
        }
        double T = ScreenFx.now() / 20.0;
        switch (kind) {
            case JwNet.PLAY -> {
                int[] foes = new int[f.length - JwNet.PLAY_HEAD - (int) f[9]];
                for (int i = 0; i < foes.length; i++) {
                    foes[i] = (int) f[JwNet.PLAY_HEAD + i];
                }
                JwPlay p = new JwPlay(JwNet.CLIPS.get((int) f[0]), id, pos, f[1], f[2], (int) f[4], f[5], f[6], foes, T - f[3]);
                p.skip = f[3] * JwClip.FPS;
                p.back = f[7];
                p.halt = f[8];
                if (f[9] > 0) {
                    p.way(java.util.Arrays.copyOfRange(f, f.length - (int) f[9], f.length));
                }
                start(p);
            }
            case JwNet.STOP -> {
                for (JwPlay p : PLAYS) {
                    if (p.owner == id && p.stop < 0 && (f.length < 2 || f[1] < 0 ? (p.flags & JwNet.BODY) != 0 && p.acting(T) : p.name.equals(JwNet.CLIPS.get((int) f[1])))) {
                        p.stop = T;
                    }
                }
            }
            case JwNet.CUT -> {
                for (int i = 0; i + JwNet.CUTS <= f.length; i += JwNet.CUTS) {
                    neon(id, pos, new Vec3(f[i], f[i + 1], f[i + 2]), f[i + 3], f[i + 4], f[i + 5] > .5f, f[i + 6]);
                }
            }
            case JwNet.DAGGERS -> JwBody.hands(id).state = (int) f[0];
            case JwNet.HAND -> JwMao.receive(id, pos, f);
            case JwNet.RUSH -> JwRush.receive(id, pos, f);
            case JwNet.BLADES -> JwSoltas.receive(id, pos, f);
            case JwNet.SWAP -> JwTroca.receive(level, id, pos, f);
            case JwNet.DOMAIN -> JwDominio.receive(id, pos, f);
            case JwNet.DECREE -> JwDominio.decree(id, pos, f);
            case JwNet.GHOST -> {
                Entity e = level.getEntity(id);
                if (e != null) {
                    JwBody.ghost(e, null, 0, f[0], new Vec3(f[1], f[2], f[3]));
                }
            }
            case JwNet.BOOM -> {
                // id: whose shadow it comes from, if from one
                JwLamps.boom(pos, f[0], f[1], f[2] > .5f ? JwLamps.RED : JwDominio.light(id));
                JwParts.lord = id;
                sparks(pos, (int) f[4], 6 + f[0] * 1.6f);
                JwParts.lord = -1;
                if (f[3] > 0) {
                    BnFx.shakeSure(f[3], pos);
                }
            }
            case JwNet.DUST -> dust(level, pos, (int) f[0], f[1], f[2], f[3], f.length < 5);
            case JwNet.SLASHES -> {
                for (int i = 0; i < (int) f[0]; i++) {
                    slash(pos.add(JwParts.rr(-f[1], f[1]), JwParts.rr(-f[1], f[1]) * .7, JwParts.rr(-f[1], f[1])), f[2] * JwParts.rr(.75, 1.25), i * .03f, JwParts.RND.nextFloat() < f[3]);
                }
            }
            case JwNet.RING -> ring(pos, f[0], f[1], f[2], (int) f[3]);
            case JwNet.CALM -> com.starkinhon.battlegroundsmod.client.ScreenShake.calm((int) f[0]);
            case JwNet.HANDS -> JwMao.army(id, pos, f);
            default -> JwSombras.receive(kind, id, pos, f);
        }
    }

    static void start(JwPlay p) {
        if ((p.flags & JwNet.BODY) != 0) {
            JwPlay old = BODY.put(p.owner, p);
            if (old != null && old.acting(p.t0)) {
                old.stop = p.t0;
            }
            JwBody.Hands h = JwBody.hands(p.owner);
            h.hot = 1;
            JwBody.follows(p);
        }
        if ((p.flags & JwNet.SHADOW) != 0) {
            JwSombras.acting(p);
        }
        while (PLAYS.size() > 90) {
            PLAYS.remove(0);
        }
        PLAYS.add(p);
    }

    static void neon(int target, Vec3 at, Vec3 d, float L, float w, boolean red, float delay) {
        Neon n = new Neon();
        n.target = target;
        n.at = at;
        Entity e = world == null || target <= 0 ? null : world.getEntity(target);
        n.off = e == null ? null : at.subtract(e.position());
        n.d = d.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : d.normalize();
        n.L = L;
        n.w = w;
        n.t = -delay;
        n.red = red;
        if (NEONS.size() < 160) {
            NEONS.add(n);
        }
    }

    static void slash(Vec3 at, float R, float delay, boolean red) {
        Slash s = new Slash();
        s.at = at;
        s.R = R;
        s.A = JwParts.rr(1.6, 2.8);
        s.W = JwParts.rr(.24, .44);
        s.seed = JwParts.rr(0, 30);
        s.t = -delay;
        s.dur = JwParts.rr(.28, .5);
        s.rx = JwParts.rr(-1.3, 1.3);
        s.ry = JwParts.rr(0, 6.28);
        s.rz = JwParts.rr(0, 6.28);
        s.red = red;
        if (SLASHES.size() < 140) {
            SLASHES.add(s);
        }
    }

    static void ring(Vec3 at, float R, float dur, float w, int color) {
        Ring r = new Ring();
        r.at = at;
        r.R = R;
        r.dur = dur;
        r.w = w;
        r.color = color;
        RINGS.add(r);
    }

    static void pool(Vec3 at, float R, float dur, float grow) {
        pool(at, R, dur, grow, -1);
    }

    // lord: whose shadow comes out of it, or goes in (its colour is theirs)
    static void pool(Vec3 at, float R, float dur, float grow, int lord) {
        Pool p = new Pool();
        p.lord = lord;
        p.at = at;
        p.R = R;
        p.dur = dur;
        p.grow = grow;
        p.seed = JwParts.rr(0, 40);
        if (POOLS.size() < 60) {
            POOLS.add(p);
        }
    }

    // one frame of a pool
    static void puddle(Vec3 at, float R, float k, float seed, int lord) {
        float e = R * 1.7f + .8f, H = .7f;
        JwGl.Draw d = JwGl.add("poca", JwDominio.scene(lord));
        float[] q = v3(at);
        d.model.translation(q[0], q[1], q[2]).scale(e * 2, H * 2 + .1f, e * 2);
        d.set("uE", q);
        d.set("uR", R);
        d.set("uK", k);
        d.set("uSeed", seed);
        d.set("uH", H);
        d.set("uTm", (float) (clock() % 3600));
    }

    static void sparks(Vec3 p, int n, float speed) {
        for (int i = 0; i < n; i++) {
            JwParts.wisp(p, new Vec3(JwParts.rr(-1, 1), JwParts.rr(-.4, 1), JwParts.rr(-1, 1)).scale(speed * JwParts.rr(.2, .7)), JwParts.rr(.08, .22), JwParts.rr(.25, .6), JwParts.rr(.5, 1));
        }
    }

    static void dust(ClientLevel level, Vec3 at, int n, float radius, float speed, float size) {
        dust(level, at, n, radius, speed, size, true);
    }

    // chips: with little bits of ground in it
    static void dust(ClientLevel level, Vec3 at, int n, float radius, float speed, float size, boolean chips) {
        for (int i = 0; i < n; i++) {
            float a = JwParts.rr(0, 6.283), r = radius * JwParts.rr(.5, 1.1), q = speed * JwParts.rr(.5, 1.1);
            JwParts.dust(at.add(Mth.cos(a) * r, JwParts.rr(.1, .5), Mth.sin(a) * r), new Vec3(Mth.cos(a) * q, JwParts.rr(.4, 1.6), Mth.sin(a) * q), size * JwParts.rr(.7, 1.3), JwParts.rr(.7, 1.5),
                    (i & 1) == 0 ? 0x8F7A62 : 0x5E544C, .42f);
            if (chips && i % 3 == 0) {
                JwParts.chunk(level, at.add(Mth.cos(a) * r, .2, Mth.sin(a) * r), new Vec3(Mth.cos(a) * q * .7, JwParts.rr(4, 9), Mth.sin(a) * q * .7), JwParts.rr(.1, .26), 1.8f, false);
            }
        }
    }

    // ---------- each tick ----------

    public static void tick() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != world) {
            clear();
            world = level;
        }
        if (level == null) {
            return;
        }
        KNOWN.clear();
        boolean someone = false;
        for (Entity e : level.entitiesForRendering()) {
            if (Jinwoo.is(e)) {
                KNOWN.add(e.getId());
                someone = true;
            }
        }
        if (someone && FxShaders.flat() == false) {
            JwGl.ready();
        }
        JwSombras.tick(level);
        double T = ScreenFx.now() / 20.0;
        BODY.values().removeIf(p -> p.over(T) || p.c != null && T - p.t0 > p.body() || p.stop >= 0 && T > p.stop + .2);
        carry(T);
        JwRush.tick(level);
        JwMao.tick(level);
        JwDominio.tick(level);
    }

    // His own player walks the recording's way on his own screen, so nothing jumps: the server walks it too.
    private static void carry(double T) {
        LocalPlayer me = Minecraft.getInstance().player;
        JwPlay p = me == null ? null : body(me.getId());
        if (p == null || p.stop >= 0 || (p.flags & JwNet.FOLLOW) != 0 || !p.load() || !p.acting(T)) {
            return;
        }
        JwClip.Actor a = p.c.actors.get("J");
        Vec3 to = p.place(world, a, p.at(T));
        if (to.distanceTo(me.position()) > 40) {
            return;
        }
        me.setPos(to.x, Math.max(to.y, p.s.y - 8), to.z);
        me.setDeltaMovement(Vec3.ZERO);
        me.fallDistance = 0;
    }

    public static boolean active() {
        return !PLAYS.isEmpty() || !NEONS.isEmpty() || !SLASHES.isEmpty() || !RINGS.isEmpty() || !POOLS.isEmpty() || JwParts.active() || JwBody.active() || JwLamps.active() || JwRush.active()
                || JwMao.active() || JwSoltas.active() || JwTroca.active() || JwDominio.active() || JwSombras.active();
    }

    public static void clear() {
        PLAYS.clear();
        BODY.clear();
        NEONS.clear();
        SLASHES.clear();
        RINGS.clear();
        POOLS.clear();
        KNOWN.clear();
        JwParts.clear();
        JwBody.clear();
        JwLamps.clear();
        JwRush.clear();
        JwMao.clear();
        JwSoltas.clear();
        JwTroca.clear();
        JwDominio.clear();
        JwSombras.clear();
        last = -1;
    }

    // Whoever rides Kaisel or Tank sits on the back that is drawn, and leans with it (client/VimanaView).
    public static void seat(net.minecraft.world.entity.LivingEntity rider, com.mojang.blaze3d.vertex.PoseStack pose, float partialTick) {
        JwSombras.seat(rider, pose, partialTick);
    }

    public static void lightPass(RenderLevelStageEvent event) {
        if (world != null && active()) {
            partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
            JwLamps.pass(event, clock());
        }
    }

    public static void render(RenderLevelStageEvent event, Vec3 cam, float partialTick) {
        if (world == null || !active() || FxShaders.flat() || !JwGl.ready()) {
            last = -1;
            return;
        }
        partial = partialTick;
        double T = clock();
        float dt = last < 0 ? 0 : (float) Mth.clamp(T - last, 0, .1);
        last = T;
        JwGl.begin(cam);
        JwSombras.before(dt);
        PLAYS.removeIf(p -> p.over(T) || p.stop >= 0 && T > p.stop + 2.5);
        for (JwPlay p : List.copyOf(PLAYS)) {
            if (p.load() && T >= p.t0) {
                p.emit(world, T);
                p.draw(world, T, cam);
            }
        }
        JwRush.frame(world, T, dt, cam);
        JwMao.frame(world, T, dt, cam);
        JwSoltas.frame(world, T, dt, cam);
        JwTroca.frame(T, dt);
        JwDominio.frame(world, T, dt, cam);
        JwSombras.frame(world, T, dt, cam);
        JwBody.frame(world, dt, T, cam, partial);
        small(dt);
        JwParts.step(world, dt, (float) (T % 3600));
        JwParts.draw(world);
        JwLamps.frame(T);
        if (!JwGl.any()) {
            return;
        }
        float time = (float) (T % 3600);
        JwGl.flush(event.getModelViewMatrix(), event.getProjectionMatrix(), cam, time, false);
        if (FxConfig.get(FxConfig.BLOOM) && FxPost.beginBleachGlow()) {
            JwGl.flush(event.getModelViewMatrix(), event.getProjectionMatrix(), cam, time, true);
            FxPost.endBleachGlow();
        }
    }

    private static float[] v3(Vec3 p) {
        JwGl.Scene o = JwGl.WORLD;
        return new float[] {(float) (p.x - o.x), (float) (p.y - o.y), (float) (p.z - o.z)};
    }

    private static void small(float dt) {
        NEONS.removeIf(n -> (n.t += dt) >= n.dur);
        for (Neon n : NEONS) {
            if (n.t < 0) {
                continue;
            }
            Vec3 p = n.at;
            Entity e = n.off == null ? null : world.getEntity(n.target);
            if (e != null) {
                n.at = p = e.getPosition(partial).add(n.off);
            }
            float f = 1 - Mth.clamp((n.t - .15f) / (n.dur - .15f), 0, 1), o = 1 - Mth.clamp(n.t / .075f, 0, 1);
            JwGl.Draw d = JwGl.add("neon", JwGl.WORLD);
            d.set("uC", v3(p));
            d.set("uD", (float) n.d.x, (float) n.d.y, (float) n.d.z);
            d.set("uL", n.L * .5f * Math.max(.02f, 1 - o * o * o));
            d.set("uW", .25f * n.w * (.35f + .65f * f));
            d.set("uF", f);
            d.set("uFl", Math.max(0, 1 - n.t / .15f));
            d.set("uCr", n.red ? 1 : 0);
            JwLamps.add(p, 4, .9f * f, n.red ? JwLamps.RED : JwLamps.BLUE);
        }
        SLASHES.removeIf(s -> (s.t += dt) >= s.dur);
        for (Slash s : SLASHES) {
            if (s.t < 0) {
                continue;
            }
            JwGl.Draw d = JwGl.add("risco", JwGl.WORLD);
            float[] p = v3(s.at);
            d.model.translation(p[0], p[1], p[2]).rotateXYZ(s.rx, s.ry, s.rz);
            d.set("uK", s.t / s.dur);
            d.set("uR", s.R);
            d.set("uA", s.A);
            d.set("uW", s.W);
            d.set("uSeed", s.seed);
            d.set("uCr", s.red ? 1 : 0);
            JwLamps.add(s.at, 5, .5f * (1 - s.t / s.dur), s.red ? JwLamps.RED : JwLamps.BLUE);
        }
        POOLS.removeIf(p -> (p.t += dt) >= p.dur);
        for (Pool p : POOLS) {
            float g = 1 - (float) Math.pow(1 - Mth.clamp(p.t / p.grow, 0, 1), 2.4), o = Mth.clamp((p.dur - p.t) / Math.min(.8f, p.dur * .6f), 0, 1);
            o = o * o * (3 - 2 * o);
            puddle(p.at, p.R * g * (.08f + .92f * o), Math.min(1, o * 2.4f), p.seed, p.lord);
        }
        RINGS.removeIf(r -> (r.t += dt) >= r.dur);
        for (Ring r : RINGS) {
            float k = r.t / r.dur, R = r.R * (1 - (float) Math.pow(1 - k, 2.4)), M = R + r.w * 3;
            JwGl.Draw d = JwGl.add("anel", JwGl.WORLD);
            float[] p = v3(r.at);
            d.model.translation(p[0], p[1] + .3f, p[2]).rotateX(-Mth.HALF_PI).scale(M, M, 1);
            d.set("uR", R);
            d.set("uMax", M);
            d.set("uLife", k);
            d.set("uW", r.w * (1 + k));
            d.set("uFogN", 4000);
            d.set("uFogF", 5000);
            d.set("uA", r.color == 1 ? new float[] {.04f, .002f, .006f} : r.color == 2 ? new float[] {.12f, .01f, .42f} : new float[] {.003f, .098f, .686f});
            d.set("uB", r.color == 1 ? new float[] {.87f, .05f, .11f} : r.color == 2 ? new float[] {.52f, .10f, 1f} : new float[] {.014f, .20f, .913f});
        }
    }
}
