// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The Extraction as it is seen: the soul bursts out of each body he may call and stands over it, as tall as who died, black smoke
// with lit eyes and a heart that beats, burning in the shadows' cyan (Stark 2026-12-26: "poderia ser mais WOOOW"). It stretches
// its arms up while he gives the order, and the word itself stands in the air.
final class JwAlma {
    // the word's own picture in the recordings
    private static final int WORD = 63;

    private static final class Soul {
        Vec3 at;
        int kind;
        int lord;
        float h, t, seed = JwParts.rr(0, 40), called = -1, arms, shake, out = -1;
        boolean taken, burst;
        double seen;
    }

    private static final class Word {
        String clip;
        Vec3 at;
        float yaw, t, z;
    }

    private static final Map<Integer, Soul> SOULS = new HashMap<>();
    private static final List<Word> WORDS = new ArrayList<>();

    // the pool opens first, then the soul breaks out of it, in seconds
    private static final float OPENS = .35f, BURST = .65f;
    private static final float[] CYAN = {.22f, .74f, 1};

    // The soul: smoke in the shape of somebody, marched inside a box. uS: its size, uL: how far the order stretches it, uA: its arms, up,
    // uK: how much of it there is, uB: its heart, uV: the violet of the Decree.
    private static final JwGl.Mat SPIRIT = spirit();

    private static JwGl.Mat spirit() {
        JwGl.Mat m = JwGl.make("""
                varying vec3 vW;
                void main(){ vec4 w = modelMatrix * vec4(position, 1.); vW = w.xyz; gl_Position = projectionMatrix * viewMatrix * w; }
                """, """
                #define PESO .5
                uniform vec3 uE; uniform vec2 uF; uniform float uS, uL, uA, uK, uB, uV, uSd, uTm, uX;
                uniform sampler2D uDepth; uniform vec2 uRes; uniform float uNear, uFar; uniform vec3 uCamF; varying vec3 vW;
                vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
                float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * (3. - 2. * f);
                  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
                  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
                  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
                float limb(vec3 p, vec3 a, vec3 b, float ra, float rb){ vec3 q = p - a, d = b - a; float h = clamp(dot(q, d) / dot(d, d), 0., 1.); return length(q - d * h) - mix(ra, rb, h); }
                float join(float a, float b, float k){ float h = max(k - abs(a - b), 0.) / k; return min(a, b) - h * h * k * .25; }
                float body(vec3 p){
                  float low = clamp(1.2 - p.y, 0., 1.2); p.x += sin(p.y * 3.4 + uTm * 2.1 + uSd) * .10 * low; p.z += low * low * .10;
                  vec3 c = p - vec3(0., 1.64, .10); c.z += max(c.y, 0.) * .5; float d = length(c * vec3(1. + max(c.y, 0.) * 2.2, .74, .92)) - .150;
                  d = join(d, limb(p * vec3(.62, 1., 1.), vec3(0., 1.27, 0.), vec3(0., .72, 0.), .155, .075), .10);
                  d = join(d, limb(p, vec3(0., .8, 0.), vec3(0., .0, 0.), .11, .20), .16);
                  vec3 q = vec3(abs(p.x), p.y, p.z), e = mix(vec3(.47, .98, .06), vec3(.50, 1.52, .10), uA), h = mix(vec3(.38, .82, .40), vec3(.36, 2.02, .22), uA);
                  d = join(d, min(limb(q, vec3(.27, 1.32, 0.), e, .062, .042), limb(q, e, h, .042, .022)), .07);
                  return d; }
                vec3 lit(float k){ vec3 c = mix(mix(vec3(.01, .13, .50), vec3(.10, .62, 1.), smoothstep(0., .5, k)), vec3(.58, .96, 1.08), smoothstep(.5, 1., k));
                  vec3 v = mix(mix(vec3(.12, .02, .42), vec3(.42, .08, 1.), smoothstep(0., .5, k)), vec3(.86, .52, 1.08), smoothstep(.5, 1., k)); return mix(c, v, uV); }
                // a small light on the way of the look: how near it passes
                float spot(vec3 ro, vec3 rd, vec3 c, float r){ vec3 q = c - ro; float d = dot(q, q) - pow(dot(q, rd), 2.); return exp(-d / (r * r)); }
                void main(){
                  vec3 sz = vec3(uS, uS * uL, uS); mat3 turn = mat3(uF.y, 0., uF.x, 0., 1., 0., -uF.x, 0., uF.y);
                  vec3 ro = turn * (cameraPosition - uE) / sz, rd = turn * (vW - cameraPosition) / sz; float len = length(rd); rd /= len;
                  float world = length(vW - cameraPosition) / len; // one unit in here, in blocks along the look
                  vec3 iv = 1. / rd, a0 = (vec3(-.95, -.02, -.95) - ro) * iv, a1 = (vec3(.95, 2.75, .95) - ro) * iv, mn = min(a0, a1), mx = max(a0, a1);
                  float t0 = max(max(max(mn.x, mn.y), mn.z), .05), t1 = min(min(mx.x, mx.y), mx.z), zb = texture2D(uDepth, gl_FragCoord.xy / uRes).x;
                  if (zb < 1.) t1 = min(t1, uNear * uFar / (uFar - zb * (uFar - uNear)) / max(dot(normalize(vW - cameraPosition), uCamF), 1e-3) / world);
                  if (t1 <= t0) discard;
                  float dt = .055 * (1. + .6 * smoothstep(10., 34., length(cameraPosition - uE))), t = t0 + dt * fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(.06711056, .00583715)))), Tr = 1.; vec3 acc = vec3(0.);
                  vec3 eye = vec3(.062, 1.645, .255), heart = vec3(0., 1.20, .20); float eyes = max(spot(ro, rd, eye, .030), spot(ro, rd, eye * vec3(-1., 1., 1.), .030)), te = dot(eye - ro, rd), beat = spot(ro, rd, heart, .085 + .05 * uB), th = dot(heart - ro, rd);
                  bool e = te > t0 && te < t1, h = th > t0 && th < t1;
                  for (int i = 0; i < 90; i++) {
                    if (e && t > te) { acc += Tr * mix(lit(.9), vec3(1.05), smoothstep(.5, .95, eyes)) * eyes * 2.6 * uK; e = false; }
                    if (h && t > th) { acc += Tr * lit(.45 + .55 * beat) * beat * (.55 + 1.1 * uB) * uK; h = false; }
                    if (t > t1 || Tr < .02) break;
                    vec3 p = ro + rd * t; float sd = body(p), r = length(p.xz), y = clamp(p.y / 2.7, 0., 1.);
                    float fire = mix(.50, .66, smoothstep(.0, .35, y)) * sqrt(max(0., 1. - y)) + .14 * exp(-p.y * 5.) - r, near = min(sd - .16, -fire - .22);
                    if (near > .06) { t += dt * max(1., floor(near * .8 / dt)); continue; }
                    vec3 np = vec3(p.x, p.y * .55 - uTm * 1.25, p.z) * 1.9 + uSd; float w = gn(np * .7), n = gn(np + vec3(w * 1.3, -w * .6, w)) * .62 + gn(np * 2.6 + w * 1.7) * .34;
                    // who it was, black, with its edge lit
                    float d = -sd + n * (.15 + .22 * smoothstep(1.1, 0., p.y)) + .02 - uX * .7;
                    // and the fire it burns in
                    float f = fire + n * .66 - .10 - uX * .9, veil = exp(-pow((f - .07) / .060, 2.)) * smoothstep(-.02, .05, p.y) * mix(.16, 1., smoothstep(.10, .34, sd));
                    // smaller steps where an edge is, or it shows as rings
                    float st = dt * min(mix(.34, 1., smoothstep(.05, .16, abs(d - .02))), mix(.5, 1., smoothstep(.08, .2, abs(f - .07))));
                    float a = 1. - exp(-smoothstep(0., .07, d) * st * 26. * uK), rim = exp(-pow((d - .015) / .024, 2.));
                    if (rim > .05) { vec2 o = vec2(.02, 0.); vec3 g = normalize(vec3(body(p + o.xyy), body(p + o.yxy), body(p + o.yyx)) - sd); rim *= .06 + 1.1 * pow(1. - abs(dot(g, rd)), 2.2) * smoothstep(-.35, .35, w + n * .6); }
                    acc += Tr * (vec3(.002, .004, .010) * a + lit(.55 + .45 * rim) * rim * st * 9. * uK + lit(.24 + .62 * veil * (1. - .7 * y)) * veil * st * (6.2 - 2.2 * y) * uK * (1. + .5 * uB));
                    Tr *= (1. - a * .95) * (1. - smoothstep(0., .25, f) * st * 1.5 * uK); t += st; }
                  float al = 1. - Tr; if (al < .004 && acc.b < .004) discard;
                  if (uGlow > 0.) acc = mix(vec3(.03, .34, 1.), vec3(.24, .02, .62), uV) * min(acc.b, 1.);
                  gl_FragColor = vec4(acc, al); }
                """, 1, 1, "uE", 3, 1, "uF", 2, 1, "uS", 1, 1, "uL", 1, 1, "uA", 1, 1, "uK", 1, 1, "uB", 1, 1, "uV", 1, 1, "uSd", 1, 1, "uX", 1, 1);
        m.depth = true;
        m.depthTest = false;
        return m;
    }

    private static float size(Soul s) {
        return s.kind == 0 ? Mth.clamp(s.h / 1.9f, .6f, 1.5f) : s.kind == 1 ? 1.35f : 2;
    }

    private JwAlma() {
    }

    static void receive(ClientLevel level, int id, Vec3 pos, float[] f) {
        int how = (int) f[0];
        if (how == 10) {
            Word w = new Word();
            w.clip = f[1] > 1 ? "extr_comuns" : "extr_alma";
            w.at = pos;
            w.yaw = f[2];
            WORDS.add(w);
            return;
        }
        Soul s = SOULS.get(id);
        if (s == null) {
            if (how > 1) {
                return;
            }
            SOULS.put(id, s = new Soul());
            s.at = pos;
            s.kind = (int) f[1];
            s.h = f[2];
            s.lord = (int) f[3];
        }
        s.seen = JwFx.clock();
        float z = size(s);
        JwParts.lord = s.lord;
        switch (how) {
            case 1 -> s.called = 0;
            case 2 -> {
                s.called = -1;
                s.shake = 1;
                JwFx.pool(s.at, 1.9f * z, 1.8f, .3f, s.lord);
                JwLamps.boom(s.at.add(0, z, 0), 3 + z, .7f, color(s));
                JwFx.sparks(s.at.add(0, z, 0), 20, 8);
                BnFx.shakeSure(.35f, s.at);
            }
            case 3, 4 -> {
                s.out = 0;
                s.taken = how == 4;
                if (s.taken) {
                    JwFx.pool(s.at, 1.6f * z, 5, .4f, s.lord);
                    JwLamps.boom(s.at.add(0, z, 0), s.kind > 0 ? 6 : 3, 1, color(s));
                    leap(s, s.kind > 0 ? 30 : 12, 9 * z);
                    BnFx.shakeSure(s.kind > 0 ? .5f : .2f, s.at);
                }
            }
            default -> {
            }
        }
        JwParts.lord = -1;
    }

    private static float[] color(Soul s) {
        return JwDominio.violet(s.lord) ? JwLamps.PURPLE : CYAN;
    }

    // what is torn out of the ground with it
    private static void leap(Soul s, int n, float speed) {
        float z = size(s);
        for (int i = 0; i < n; i++) {
            float a = JwParts.rr(0, 6.283), r = JwParts.rr(.1, .55) * z, o = JwParts.rr(.4, 1.3) * z;
            JwParts.wisp(s.at.add(Mth.cos(a) * r, .1, Mth.sin(a) * r), new Vec3(Mth.cos(a) * o, speed * JwParts.rr(.35, 1), Mth.sin(a) * o), JwParts.rr(.12, .34) * z, JwParts.rr(.4, .9), JwParts.rr(.6, 1));
        }
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
        SOULS.values().removeIf(s -> s.out > .9f || T - s.seen > 8);
        for (Soul s : SOULS.values()) {
            JwParts.lord = s.lord;
            s.t += dt;
            s.shake = Math.max(0, s.shake - dt * 1.4f);
            if (s.out >= 0) {
                s.out += dt;
            }
            float z = size(s), out = Math.max(0, s.out);
            if (!s.burst && s.t > OPENS) {
                s.burst = true;
                JwLamps.boom(s.at.add(0, z, 0), s.kind > 0 ? 7 : 3.5f, 1.1f, color(s));
                leap(s, s.kind == 0 ? 14 : 34, 8 * z);
            }
            s.arms += ((s.called >= 0 || s.taken ? 1 : 0) - s.arms) * Math.min(1, dt * 5);
            // out of the ground past its own height, and back to it
            float in = Mth.clamp((s.t - OPENS) / BURST, 0, 1), up = 1 - (float) (Math.exp(-6 * in) * Math.cos(in * 7.5)) * (1 - in * in);
            float call = s.called < 0 ? 0 : JwCapa.smooth(s.called / 1.2f);
            if (s.called >= 0) {
                s.called += dt;
                float a = JwParts.rr(0, 6.283), r = JwParts.rr(1.8, 4) * z;
                if (JwParts.RND.nextFloat() < dt * 60 * .8f) {
                    Vec3 p = s.at.add(Mth.cos(a) * r, JwParts.rr(.05, .9), Mth.sin(a) * r);
                    JwParts.wisp(p, s.at.add(0, z, 0).subtract(p).scale(1.6), JwParts.rr(.15, .4), .6f, .7f);
                }
            }
            // two beats and a rest, faster when it is called
            double q = (T * (s.called >= 0 ? 2.2 : 1.05) + s.seed) % 1;
            float beat = (float) (Math.exp(-Math.pow((q - .12) / .07, 2)) + .7 * Math.exp(-Math.pow((q - .36) / .08, 2)));
            // his: it shoots up and falls into the pool his shadow comes out of; lost: it comes apart where it stands
            float leap = s.taken ? JwCapa.smooth(out / .22f) : 0, fall = s.taken ? JwCapa.smooth((out - .22f) / .45f) : 0;
            float tall = up * (1 + .22f * call + .12f * s.shake + .75f * leap) * (1 - .97f * fall), wide = z * (.35f + .65f * in) * (1 + .10f * s.shake - .22f * leap + .5f * fall);
            float gone = s.taken ? JwCapa.smooth((out - .45f) / .25f) : JwCapa.smooth(out / .8f);
            Vec3 p = s.at.add(Math.sin(T * 47) * .10 * s.shake, 0, Math.cos(T * 41) * .10 * s.shake);
            if (in > 0 && tall > .02f && gone < 1) {
                draw(s, p, wide, tall * z / wide, gone, Math.min(1, beat + call * .5f + s.shake), T, cam);
            }
            float on = JwCapa.smooth(s.t / OPENS) * (1 - (s.taken ? gone : JwCapa.smooth((out - .3f) / .6f)));
            JwFx.puddle(s.at, 1.05f * z * on * (1 + .05f * beat + .25f * call), Math.min(1, on * 2.4f), s.seed, s.lord);
            JwLamps.add(s.at.add(0, 1.1 * z, 0), 4.5f + 2.5f * z, (.75f + .35f * beat + .5f * call) * in * (1 - gone), color(s));
            if (JwParts.RND.nextFloat() < dt * 60 * (.10f + .05f * z) * in * (1 - gone)) {
                float a = JwParts.rr(0, 6.283), r = JwParts.rr(.2, .6) * z;
                JwParts.wisp(p.add(Mth.cos(a) * r, JwParts.rr(.1, 1.7) * z, Mth.sin(a) * r), new Vec3(JwParts.rr(-.2, .2), JwParts.rr(.8, 1.9) * z, JwParts.rr(-.2, .2)), JwParts.rr(.06, .16) * z,
                        JwParts.rr(.5, 1), 1);
            }
        }
        JwParts.lord = -1;
        for (Word w : List.copyOf(WORDS)) {
            w.t += dt;
            boolean one = w.clip.equals("extr_alma");
            JwClip c = JwClip.get(w.clip);
            if (w.t > 5) {
                WORDS.remove(w);
                continue;
            }
            if (c == null) {
                continue;
            }
            // whoever reads it has it facing them
            w.yaw = (float) Math.atan2(w.at.x - cam.x, w.at.z - cam.z);
            // his order starts here in each recording
            float f = (w.t + (one ? 3.6f : 2.35f)) * JwClip.FPS;
            JwClip.Actor a = c.actors.get("F0");
            JwGl.Scene s = new JwGl.Scene().at(w.at.x, w.at.y, w.at.z, w.yaw);
            float z = one && a != null ? a.get(2, f) : 7.4f;
            Vec3 o = s.turn(0, 0, -z);
            s.at(w.at.x + o.x, w.at.y, w.at.z + o.z, w.yaw);
            for (int i = 0; i < c.tracks.length; i++) {
                JwClip.Track t = c.tracks[i];
                if (t.mat == WORD && f >= t.from && f < t.from + t.frames) {
                    JwPlay.track(null, level, t, i, s, f - t.from, cam, null);
                }
            }
        }
    }

    private static void draw(Soul s, Vec3 p, float size, float tall, float gone, float beat, double T, Vec3 cam) {
        JwGl.Scene w = JwGl.WORLD;
        JwGl.Draw d = JwGl.add(SPIRIT, JwGl.piece("poca").geo, w, 31);
        float x = (float) (p.x - w.x), y = (float) (p.y - w.y), z = (float) (p.z - w.z), high = size * tall * 2.8f;
        d.model.translation(x, y + high * .5f, z).scale(size * 2.8f, high, size * 2.8f);
        // it looks at whoever may call it
        net.minecraft.world.entity.Entity e = Minecraft.getInstance().level.getEntity(s.lord);
        Vec3 to = (e == null ? cam : e.getPosition(JwFx.partial())).subtract(p);
        double l = Math.max(.01, Math.hypot(to.x, to.z));
        d.set("uE", x, y, z);
        d.set("uF", (float) (to.x / l), (float) (to.z / l));
        d.set("uS", size);
        d.set("uL", tall);
        d.set("uA", s.arms);
        d.set("uK", 1);
        d.set("uB", beat);
        d.set("uV", JwDominio.violet(s.lord) ? 1 : 0);
        d.set("uSd", s.seed);
        d.set("uX", gone);
        d.far = (float) p.distanceTo(cam);
    }

    static boolean active() {
        return !SOULS.isEmpty() || !WORDS.isEmpty();
    }

    static void clear() {
        SOULS.clear();
        WORDS.clear();
    }
}
