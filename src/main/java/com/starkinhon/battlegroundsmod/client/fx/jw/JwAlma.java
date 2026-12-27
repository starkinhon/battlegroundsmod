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

// The Extraction as it is seen: the soul bursts out of each body he may call and burns over it, as tall as who died, a black flame
// with a heart that beats, in the shadows' cyan (Stark 2026-12-26: "poderia ser mais WOOOW", and then no figure of anybody in it, nor
// the word in the air). A strong one that held on and then gives in goes off like a bomb.
final class JwAlma {
    private static final class Soul {
        Vec3 at;
        int kind;
        int lord;
        float h, t, seed = JwParts.rr(0, 40), called = -1, shake, out = -1;
        // held: it resisted him before giving in, and it is a strong one
        boolean taken, burst, held, blown;
        double seen;
    }

    private static final class Blast {
        Vec3 at;
        float R, t, dur, seed = JwParts.rr(0, 40);
        int lord;
    }

    private static final Map<Integer, Soul> SOULS = new HashMap<>();
    private static final List<Blast> BLASTS = new ArrayList<>();

    // the pool opens first, then the soul breaks out of it, in seconds
    private static final float OPENS = .35f, BURST = .65f;
    // how long it is crushed before it bursts (Extracao.BLOWS, in ticks)
    private static final float BLOWS = .6f;
    private static final float[] CYAN = {.22f, .74f, 1};

    private static final String BOX = """
                varying vec3 vW;
                void main(){ vec4 w = modelMatrix * vec4(position, 1.); vW = w.xyz; gl_Position = projectionMatrix * viewMatrix * w; }
                """;
    // what the two of them are made of: the noise and the fire's own colours (uV: the violet of the Decree)
    private static final String FIRE = """
                uniform float uV, uSd, uTm, uNear, uFar; uniform sampler2D uDepth; uniform vec2 uRes; uniform vec3 uCamF; varying vec3 vW;
                vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
                float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * (3. - 2. * f);
                  float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)), f - vec3(1,1,0));
                  float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)), l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
                  return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
                vec3 lit(float k){ vec3 c = mix(mix(vec3(.01, .13, .50), vec3(.10, .62, 1.), smoothstep(0., .5, k)), vec3(.58, .96, 1.08), smoothstep(.5, 1., k));
                  vec3 v = mix(mix(vec3(.12, .02, .42), vec3(.42, .08, 1.), smoothstep(0., .5, k)), vec3(.86, .52, 1.08), smoothstep(.5, 1., k)); return mix(c, v, uV); }
                // how far along the look the world stands, in blocks
                float wall(){ float zb = texture2D(uDepth, gl_FragCoord.xy / uRes).x; return zb < 1. ? uNear * uFar / (uFar - zb * (uFar - uNear)) / max(dot(normalize(vW - cameraPosition), uCamF), 1e-3) : 1e6; }
                float grain(){ return fract(52.9829189 * fract(dot(gl_FragCoord.xy, vec2(.06711056, .00583715)))); }
                """;

    // The soul: a flame, black at its middle, marched inside a box. uS: its size, uL: how far the order stretches it,
    // uK: how much of it there is, uB: its heart, uV: the violet of the Decree.
    private static final JwGl.Mat SPIRIT = spirit();
    // What bursts when a strong one gives in after having held on: a dome of the same fire opening along the ground, black inside, and a
    // column out of its middle. uS: how wide it gets, uP: how far it has gone, 0 to 1.
    private static final JwGl.Mat BLAST = blast();

    // Naming the class makes its shaders.
    static void warm() {
    }

    private static JwGl.Mat spirit() {
        JwGl.Mat m = JwGl.make(BOX, FIRE + """
                #define PESO .5
                uniform vec3 uE; uniform vec2 uF; uniform float uS, uL, uK, uB, uX;
                // the dense flame in the middle: round at the foot, one tongue at the top, leaning as fire does
                float body(vec3 p){
                  p.xz += vec2(sin(p.y * 2.7 - uTm * 3.1 + uSd), cos(p.y * 2.2 - uTm * 2.6 + uSd * 1.7)) * .085 * max(p.y, 0.);
                  float y = clamp(p.y / 2.05, 0., 1.), r = .38 * smoothstep(-.12, .22, y) * pow(1. - y, 1.35);
                  return max((length(p.xz) - r) * .85, p.y - 2.05); }
                // a small light on the way of the look: how near it passes
                float spot(vec3 ro, vec3 rd, vec3 c, float r){ vec3 q = c - ro; float d = dot(q, q) - pow(dot(q, rd), 2.); return exp(-d / (r * r)); }
                void main(){
                  vec3 sz = vec3(uS, uS * uL, uS); mat3 turn = mat3(uF.y, 0., uF.x, 0., 1., 0., -uF.x, 0., uF.y);
                  vec3 ro = turn * (cameraPosition - uE) / sz, rd = turn * (vW - cameraPosition) / sz; float len = length(rd); rd /= len;
                  float world = length(vW - cameraPosition) / len; // one unit in here, in blocks along the look
                  vec3 iv = 1. / rd, a0 = (vec3(-.95, -.02, -.95) - ro) * iv, a1 = (vec3(.95, 2.75, .95) - ro) * iv, mn = min(a0, a1), mx = max(a0, a1);
                  float t0 = max(max(max(mn.x, mn.y), mn.z), .05), t1 = min(min(mx.x, mx.y), mx.z);
                  t1 = min(t1, wall() / world);
                  if (t1 <= t0) discard;
                  float dt = .055 * (1. + .6 * smoothstep(10., 34., length(cameraPosition - uE))), t = t0 + dt * grain(), Tr = 1.; vec3 acc = vec3(0.);
                  vec3 heart = vec3(0., .78, 0.); float beat = spot(ro, rd, heart, .15 + .08 * uB), core = spot(ro, rd, heart, .06 + .03 * uB), th = dot(heart - ro, rd) - .30; bool h = th > t0 && th < t1;
                  for (int i = 0; i < 90; i++) {
                    if (h && t > th) { acc += Tr * (lit(.35 + .6 * beat) * beat * (.75 + .8 * uB) + vec3(.9, 1., 1.1) * core * (.7 + .7 * uB)) * uK; h = false; }
                    if (t > t1 || Tr < .02) break;
                    vec3 p = ro + rd * t; float sd = body(p), r = length(p.xz), y = clamp(p.y / 2.7, 0., 1.);
                    float fire = mix(.50, .66, smoothstep(.0, .35, y)) * sqrt(max(0., 1. - y)) + .14 * exp(-p.y * 5.) - r, near = min(sd - .16, -fire - .22);
                    if (near > .06) { t += dt * max(1., floor(near * .8 / dt)); continue; }
                    float tw = p.y * 1.15 - uTm * .9; vec3 np = vec3(p.x * cos(tw) - p.z * sin(tw), p.y * .55 - uTm * 1.35, p.x * sin(tw) + p.z * cos(tw)) * 1.9 + uSd; float w = gn(np * .7), n = gn(np + vec3(w * 1.3, -w * .6, w)) * .62 + gn(np * 2.6 + w * 1.7) * .34;
                    // what was left of who died, black, with its edge lit
                    float d = -sd + n * (.24 + .16 * smoothstep(.2, 1.6, p.y)) + .02 - uX * .7;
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
                """, 1, 1, "uE", 3, 1, "uF", 2, 1, "uS", 1, 1, "uL", 1, 1, "uK", 1, 1, "uB", 1, 1, "uV", 1, 1, "uSd", 1, 1, "uX", 1, 1);
        m.depth = true;
        m.depthTest = false;
        return m;
    }

    private static JwGl.Mat blast() {
        JwGl.Mat m = JwGl.make(BOX, FIRE + """
                uniform vec3 uE, uJ; uniform float uS, uP;
                void main(){
                  vec3 ro = (cameraPosition - uE) / uS, rd = normalize(vW - cameraPosition), iv = 1. / rd, a0 = (vec3(-1.35, -.03, -1.35) - ro) * iv, a1 = (vec3(1.35, 2.9, 1.35) - ro) * iv, mn = min(a0, a1), mx = max(a0, a1);
                  float t0 = max(max(max(mn.x, mn.y), mn.z), .01), t1 = min(min(min(mx.x, mx.y), mx.z), wall() / uS); if (t1 <= t0) discard;
                  float P = uP, R = .10 + .95 * (1. - exp(-5.5 * P)), H = 2.8 * (1. - exp(-9. * P)), cold = smoothstep(.10, .60, P), thin = smoothstep(.22, 1., P);
                  // it parts round him, and behind him
                  vec2 away = normalize(uJ.xz + vec2(1e-4)); float keep = 1.5 / uS;
                  float dt = .042, t = t0 + dt * grain(), Tr = 1.; vec3 acc = vec3(0.);
                  for (int i = 0; i < 84; i++) {
                    if (t > t1 || Tr < .02) break;
                    vec3 p = ro + rd * t; float q = length(p.xz), r = length(p * vec3(1., 1.25 + .5 * P, 1.)), w0 = .30 * pow(1. - P, .8) * (1. + 1.1 * exp(-p.y * 3.2)) * smoothstep(0., .25, H - p.y);
                    float near = min(r - R * 1.32, q - w0 - .22); if (near > .05) { t += dt * max(1., floor(near * .8 / dt)); continue; }
                    // it rolls outwards as it opens, and climbs in the column
                    vec3 np = vec3(p.x, p.y - uTm * .55 - 2.2 * P * smoothstep(.5, .0, q), p.z) * 2.5 / sqrt(.35 + R) + uSd; float w = gn(np * .8), n = gn(np * 1.5 + vec3(w * 1.5, -w, w * 1.2)) * .60 + gn(np * 3.4 - w * 1.6) * .34 + gn(np * 7.6 + w * 2.) * .17;
                    float s = R * (1. + .34 * n) - r, in1 = 1. - s / R, ball = smoothstep(0., .10, s) * mix(1., smoothstep(.15, .85, in1), smoothstep(.0, .35, P)), c = w0 + n * .19 - q, pil = smoothstep(0., .10, c);
                    // it comes apart in holes, not all at once
                    float eat = smoothstep(thin * 1.5 - .75, thin * 1.5 - .35, n + .1), sm = 1. - .75 * cold;
                    vec3 j = p - uJ; float al = max(dot(j.xz, away), 0.); j.xz -= away * al; eat *= smoothstep(.75, 1.35, length(j * vec3(1., .72, 1.)) / (keep * (1. + .30 * al / keep)) + n * .5);
                    float d = max(ball, pil) * eat;
                    float edge = exp(-pow((s - .035) / .045, 2.)) * (1. - thin), vein = exp(-pow((n + .04) / (.05 + .10 * sm), 2.)) * ball * sm, heat = (edge * .75 + vein * .9) * eat * smoothstep(-.02, .05, p.y) + pil * eat * (.4 + .9 * smoothstep(0., .22, c)) * (1. - cold * .8);
                    heat += 3. * exp(-r * r / (.012 + R * R * .22)) * exp(-P * 16.);
                    float a = 1. - exp(-d * dt * (7. + 5. * cold) * (1. - .75 * thin));
                    acc += Tr * (mix(vec3(.004, .010, .022), vec3(.012, .004, .026), uV) * a + (lit(min(1., .25 + heat * .55)) + vec3(.5, .55, .5) * smoothstep(1.1, 2.4, heat)) * heat * dt * 6.5);
                    Tr *= 1. - a; t += dt; }
                  float al = 1. - Tr; if (al < .004 && acc.b < .004) discard;
                  if (uGlow > 0.) acc = mix(vec3(.03, .34, 1.), vec3(.24, .02, .62), uV) * min(acc.b, 1.);
                  gl_FragColor = vec4(acc, al); }
                """, 1, 1, "uE", 3, 1, "uJ", 3, 1, "uS", 1, 1, "uP", 1, 1, "uV", 1, 1, "uSd", 1, 1);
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
        // his alone: what is left of his tries, or that there are none
        if (how == 2 && f.length > 4 || how == 3 && f.length > 4 && f[4] > 0) {
            if (Minecraft.getInstance().player != null && Minecraft.getInstance().player.getId() == (int) f[3]) {
                JwAviso.failed(how == 2 ? (int) f[4] : 0);
            }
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
                s.held = s.taken && f.length > 4 && f[4] > 0 && s.kind > 0;
                if (s.held) {
                    BnFx.shakeSure(.3f, s.at);
                } else if (s.taken) {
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

    // everything round it is pulled into it
    private static void crush(Soul s, float out, float dt, float z) {
        if (out >= BLOWS) {
            return;
        }
        for (int i = JwParts.RND.nextFloat() < dt * 60 ? 3 : 0; i > 0; i--) {
            float a = JwParts.rr(0, 6.283), r = JwParts.rr(2, 5.5) * z;
            Vec3 p = s.at.add(Mth.cos(a) * r, JwParts.rr(.05, 2.2) * z, Mth.sin(a) * r);
            JwParts.wisp(p, s.at.add(0, .7 * z, 0).subtract(p).scale(2.6), JwParts.rr(.2, .5) * z, .42f, .9f);
        }
    }

    // Stark, 2026-12-26: "se depois de falhar, der, ele dá bem mais impacto, tipo uma explosão, isso nos mais poderosos"
    private static void blow(ClientLevel level, Soul s) {
        boolean divine = s.kind > 1;
        Blast b = new Blast();
        b.at = s.at;
        b.R = divine ? 9 : 5;
        b.dur = divine ? 2.6f : 2;
        b.lord = s.lord;
        BLASTS.add(b);
        Vec3 mid = s.at.add(0, b.R * .35, 0);
        JwLamps.boom(mid, b.R * 2.6f, 1.5f, color(s));
        JwFx.ring(s.at.add(0, .3, 0), b.R * 2.1f, 1.1f, b.R * .16f, JwDominio.violet(s.lord) ? 2 : 0);
        JwFx.dust(level, s.at, divine ? 46 : 26, b.R * .5f, b.R * 1.9f, 1.5f, true);
        for (int i = divine ? 90 : 50; i > 0; i--) {
            float a = JwParts.rr(0, 6.283), o = JwParts.rr(.6, 1.9) * b.R;
            JwParts.wisp(s.at.add(0, JwParts.rr(.2, 1.5), 0), new Vec3(Mth.cos(a) * o, JwParts.rr(.3, 2.2) * b.R, Mth.sin(a) * o), JwParts.rr(.15, .5), JwParts.rr(.6, 1.5), 1);
        }
        if (divine && BnFx.near(mid) > .3f) {
            com.starkinhon.battlegroundsmod.client.fx.ScreenFx.impactFrame(new int[] {2, 1}, 1, 0xDCE8FF, mid, 0);
        }
        BnFx.shakeSure(divine ? 1.6f : .9f, s.at);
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
            // a strong one that had held on is crushed down to nothing first, and bursts
            if (s.held) {
                s.shake = Math.max(s.shake, JwCapa.smooth(out / BLOWS) * .9f);
                crush(s, out, dt, z);
                if (!s.blown && out >= BLOWS) {
                    s.blown = true;
                    blow(level, s);
                }
            }
            float in2 = s.held ? JwCapa.smooth(out / BLOWS) : 0;
            float leap = s.held ? 0 : s.taken ? JwCapa.smooth(out / .22f) : 0, fall = s.held ? 0 : s.taken ? JwCapa.smooth((out - .22f) / .45f) : 0;
            float tall = up * (1 + .22f * call + .12f * s.shake + .75f * leap) * (1 - .97f * fall) * (1 - .72f * in2), wide = z * (.35f + .65f * in) * (1 + .10f * s.shake - .22f * leap + .5f * fall) * (1 - .45f * in2);
            float gone = s.held ? JwCapa.smooth((out - BLOWS) / .06f) : s.taken ? JwCapa.smooth((out - .45f) / .25f) : JwCapa.smooth(out / .8f);
            Vec3 p = s.at.add(Math.sin(T * 47) * .10 * s.shake, 0, Math.cos(T * 41) * .10 * s.shake);
            if (in > 0 && tall > .02f && gone < 1) {
                draw(s, p, wide, tall * z / wide, gone, Math.min(1 + in2, beat + call * .5f + s.shake), T, cam);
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
        BLASTS.removeIf(b -> (b.t += dt) >= b.dur);
        for (Blast b : BLASTS) {
            JwGl.Scene w = JwGl.WORLD;
            JwGl.Draw d = JwGl.add(BLAST, JwGl.piece("poca").geo, w, 32);
            float x = (float) (b.at.x - w.x), y = (float) (b.at.y - w.y), z = (float) (b.at.z - w.z), high = b.R * 3;
            d.model.translation(x, y + high * .48f, z).scale(b.R * 2.8f, high, b.R * 2.8f);
            d.set("uE", x, y, z);
            net.minecraft.world.entity.Entity e = level.getEntity(b.lord);
            Vec3 j = e == null ? new Vec3(0, -99, 0) : e.getPosition(JwFx.partial()).add(0, .9, 0).subtract(b.at).scale(1 / b.R);
            d.set("uJ", (float) j.x, (float) j.y, (float) j.z);
            d.set("uS", b.R);
            d.set("uP", b.t / b.dur);
            d.set("uV", JwDominio.violet(b.lord) ? 1 : 0);
            d.set("uSd", b.seed);
            d.far = (float) b.at.distanceTo(cam);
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
        d.set("uK", 1);
        d.set("uB", beat);
        d.set("uV", JwDominio.violet(s.lord) ? 1 : 0);
        d.set("uSd", s.seed);
        d.set("uX", gone);
        d.far = (float) p.distanceTo(cam);
    }

    static boolean active() {
        return !SOULS.isEmpty() || !BLASTS.isEmpty();
    }

    static void clear() {
        SOULS.clear();
        BLASTS.clear();
        JwAviso.clear();
    }
}
