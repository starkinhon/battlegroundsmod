// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The way out of the ground of every shadow (a ring of light on the floor and a glow that rises with it), and the cape: with
// more than thirty at once his own shadow spreads behind him as a triangle and the army comes out of it.
final class JwCapa {
    private static final String NOISE = """
            vec3 h33(vec3 p){ p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
            float gn(vec3 p){ vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
              float a = dot(h33(i), f), b = dot(h33(i + vec3(1,0,0)), f - vec3(1,0,0)), c = dot(h33(i + vec3(0,1,0)), f - vec3(0,1,0)), d = dot(h33(i + vec3(1,1,0)),
            f - vec3(1,1,0));
              float e = dot(h33(i + vec3(0,0,1)), f - vec3(0,0,1)), g = dot(h33(i + vec3(1,0,1)), f - vec3(1,0,1)), k = dot(h33(i + vec3(0,1,1)), f - vec3(0,1,1)),
            l = dot(h33(i + vec3(1,1,1)), f - vec3(1,1,1));
              return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6; }
            const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
            float fbm3(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
            float fbm4(vec3 p){ float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
            """, COLD = """
            vec3 frio(float k){ return mix(mix(vec3(.004, .022, .10), vec3(.030, .30, 1.02), smoothstep(0., .55, k)), vec3(.34, .80, 1.45), smoothstep(.55, 1., k)); }
            """, SHAPE = """
            float meia(float a){ float L = uL * uAb; return L * .884 * pow(clamp(a / max(L, .01), 0., 1.3), 1.27); }
            vec2 capa(vec2 q){ float L = max(uL * uAb, .01), u = clamp(q.x / L, 0., 1.4), fo = smoothstep(.12, .8, u) * clamp(uL / 20., .4, 1.);
            float on = sin(q.x * .62 - uTm * 1.5 + sign(q.y) * 1.3) * .30 + gn(vec3(q.x * .35 - uTm * .5, sign(q.y) * 3., 2.)) * .85; float h = meia(q.x) + on * fo;
            float fi = q.y / max(h, .05), do_ = gn(vec3(fi * 2.6, u * .9 - uTm * .10, 5.)) * 1.5 + fi * (6. + uL * .22);
            float ba = L * (1.02 - .055 * fi * fi) + (abs(sin(do_)) * 1.5 - .9 + gn(vec3(fi * 9., uTm * .4, 1.)) * .8) * fo; float d = min(h - abs(q.y), ba - q.x);
            d = min(d, q.x + .1); d = max(d, .62 - length(q * vec2(1., 1.15))); return vec2(d, do_); }
            """;
    // the cape itself, painted on whatever ground is there
    private static final String CAPE = """
            uniform vec3 uE, uF, uCamF; uniform float uL, uAb, uK, uTm, uHot, uWv, uNear, uFar; uniform sampler2D uDepth, uTopo; uniform vec2 uRes; uniform vec4 uQ[24];
            varying vec3 vW;
            %SHAPE%
            vec3 alt(vec2 p){ vec2 c = floor(p + .5) + 100.; return texture2D(uTopo, (c.yx + .5) / 201.).rgb; }
            void main(){ vec3 rd = normalize(vW - cameraPosition); float zb = texture2D(uDepth, gl_FragCoord.xy / uRes).x; if (zb >= 1.) discard;
            float t = uNear * uFar / (uFar - zb * (uFar - uNear)) / max(dot(rd, uCamF), 1e-3); vec3 w = cameraPosition + rd * t;
            vec2 e = w.xz - uE.xz, q = vec2(-dot(e, uF.xz), e.x * uF.z - e.y * uF.x); if (q.x < -2.5 || q.x > uL + 4. || abs(q.y) > uL * .884 + 4.) discard;
              vec3 h = alt(w.xz); float tol = .05 + t * .0012, top = 1. - smoothstep(tol, tol * 2., min(abs(w.y - h.x), abs(w.y - h.y)));
            vec3 N = normalize(cross(dFdx(w), dFdy(w))); if (dot(N, rd) > 0.) N = -N; vec3 hp = alt(w.xz - N.xz * .3);
            float par = (1. - top) * max(hp.z * step(w.y, hp.x + .02), h.z * step(w.y, h.x + .02)), m = max(top, par); if (m < .02) discard;
              vec2 g = capa(q); float d = g.x, L = max(uL * uAb, .01), u = clamp(q.x / L, 0., 1.2), k = smoothstep(-.02, .34, d), be = exp(-pow(d / (.11 + .10 * uHot), 2.)),
            fora = exp(min(d, 0.) * 1.15) * (1. - k);
              float s = sin(g.y), cr = pow(max(s, 0.), 5.), va = pow(max(-s, 0.), 2.), cor = gn(vec3(g.y * .8, q.x * .32 - uTm * 1.15, 3.)),
            fio = pow(clamp(1. - abs(gn(vec3(q * .55, uTm * .22)) + gn(vec3(q * 1.5, uTm * .3)) * .35) * 4.6, 0., 1.), 5.);
              vec3 c = vec3(.0022, .0036, .010); c += vec3(.004, .042, .165) * pow(s * .5 + .5, 2.6) * (.40 + .60 * smoothstep(-.3, .5, cor)) * smoothstep(0., .22, u);
            c += frio(.42) * pow(max(s, 0.), 22.) * smoothstep(-.25, .5, cor) * .50 * smoothstep(.03, .3, u); c *= 1. - va * .75;
              float on = exp(-pow((q.x - uWv) / 1.1, 2.)); c += frio(.50) * on * (.22 + .5 * max(s, 0.)) * .8;
              float ab = 0.; if (d > -1.) for (int i = 0; i < 24; i++) { vec4 Q = uQ[i]; if (Q.w <= .003) continue;
            float r = length(w.xz - Q.xy) / Q.z, n = gn(vec3((w.xz - Q.xy) * 1.5, uTm * .9 + float(i))); if (r > 2.6) continue;
            float an = exp(-pow((r - .92 + n * .22) / .10, 2.)), on2 = pow(max(0., sin(r * 9. - uTm * 5.)), 6.) * smoothstep(2.4, 1., r) * smoothstep(.9, 1.1, r);
            c += (frio(.62) * an * .85 + frio(.44) * on2 * .16 + vec3(.004, .055, .22) * exp(-r * 1.6)) * Q.w; ab = max(ab, Q.w * smoothstep(1.05, .75, r + n * .2)); }
              c = mix(c, c * .45, ab); c *= k; c += frio(.60) * be * (.62 + .5 * uHot) * (.55 + .45 * smoothstep(-.4, .4, cor));
            c += vec3(.004, .070, .25) * fora * (.55 + .5 * uHot); float al = max(k * .955, max(be * .7, fora * .34)); float am = m * uK * (1. - par * .15);
            if (al * am < .005) discard; gl_FragColor = vec4(c * am, al * am); }
            """;
    private static final String VEIL_V = """
            uniform vec3 uE, uF; uniform float uL, uAb, uTm; varying vec3 vU;
            %SHAPE%
             void main(){ float L = uL * uAb, a = position.x * L, l = position.z, u = position.x, fo = smoothstep(.12, .8, u) * clamp(uL / 20., .4, 1.);
            float on = sin(a * .62 - uTm * 1.5 + l * 1.3) * .30 + gn(vec3(a * .35 - uTm * .5, l * 3., 2.)) * .85; float b = (meia(a) + on * fo) * l, y = position.y;
            vec3 p = uE - uF * a + vec3(uF.z, 0., -uF.x) * (b + l * y * y * .35) + vec3(0., y * (.9 + 1.7 * u), 0.); vU = vec3(a, y, l);
            gl_Position = projectionMatrix * viewMatrix * vec4(p, 1.); }
            """;
    private static final String VEIL_F = """
            uniform float uK, uTm, uHot, uAb, uL; varying vec3 vU;
            void main(){ float a = vU.x, y = vU.y, n = gn(vec3(a * .9 + vU.z * 7., y * .7 - uTm * .8, uTm * .3)), f = gn(vec3(a * 3.2, y * 1.1 - uTm * 1.7, vU.z * 5.));
            float h = .55 + n * .75, g = pow(max(0., 1. - y / max(h, .05)), 1.6) * (.35 + .9 * smoothstep(-.1, .55, f));
            float am = g * uK * (.30 + .45 * uHot) * smoothstep(0., .9, a) * smoothstep(1., .93, a / max(uL * uAb, .01)); if (am < .004) discard;
            gl_FragColor = vec4(frio(.50) * am, am * .06); }
            """;
    private static final int MOST = 24;
    private static JwGl.Mat cape, veil;
    private static JwGl.Geo box, strip, tube, floor;

    private static final class Exit {
        int lord;
        Vec3 p;
        float r, h, dur, peak, t, k;
        int seat = -1;
    }

    private static final class Cape {
        JwTopo topo;
        Vec3 at, f;
        float L, dur, t, open, hot = 1, k;
        final Exit[] seats = new Exit[MOST];
        int seat;
    }

    private static final List<Exit> EXITS = new ArrayList<>();
    private static final List<Cape> CAPES = new ArrayList<>();

    private JwCapa() {
    }

    // peak: when the body itself comes up; before that the light is weak.
    static void exit(Vec3 p, float r, float dur, float h, float peak, float delay, int lord) {
        Exit e = new Exit();
        e.lord = lord;
        e.p = p;
        e.r = r;
        e.dur = dur;
        e.h = h;
        e.peak = peak;
        e.t = -delay;
        if (EXITS.size() < 400) {
            EXITS.add(e);
        }
        for (Cape c : CAPES) {
            if (p.distanceTo(c.at) < c.L + 4) {
                e.seat = c.seat++ % MOST;
                c.seats[e.seat] = e;
            }
        }
    }

    static void open(ClientLevel level, Vec3 at, float back, float L, float dur) {
        Cape c = new Cape();
        c.at = at;
        c.L = Math.min(27, L);
        c.f = new Vec3(-Math.sin(back), 0, -Math.cos(back));
        c.dur = dur;
        c.topo = new JwTopo(level, at, (int) (c.L * 1.45f) + 4);
        CAPES.add(c);
        BnFx.shakeSure(.5f, at);
        JwLamps.boom(at.add(0, 1.5, 0), 2.6f, .5f, JwLamps.BLUE);
    }

    // How wide the cape is on each side this far back (the server lays the army with the same line: Sombras.cape).
    private static double half(double a, double L) {
        return L * .884 * Math.pow(Math.max(0, a) / Math.max(L, .01), 1.27);
    }

    static float smooth(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    static void warm() {
        meshes();
    }

    private static void meshes() {
        if (tube != null) {
            return;
        }
        int S = 18, R = 8;
        float[] p = new float[(S + 1) * (R + 1) * 3];
        int[] ix = new int[S * R * 6];
        int o = 0, q = 0;
        for (int j = 0; j <= R; j++) {
            for (int i = 0; i <= S; i++) {
                double a = Math.PI * 2 * i / S;
                p[o++] = (float) Math.sin(a);
                p[o++] = j / (float) R - .5f;
                p[o++] = (float) Math.cos(a);
                if (i < S && j < R) {
                    int v = j * (S + 1) + i;
                    for (int w : new int[] {v, v + S + 1, v + 1, v + 1, v + S + 1, v + S + 2}) {
                        ix[q++] = w;
                    }
                }
            }
        }
        tube = JwGl.mesh(ix, JwGl.attr("position", 3, false, p), JwGl.attr("aP", 4, true, null), JwGl.attr("aK", 2, true, null));
        floor = JwGl.mesh(new int[] {0, 1, 2, 2, 1, 3}, JwGl.attr("position", 3, false, new float[] {-.5f, 0, -.5f, .5f, 0, -.5f, -.5f, 0, .5f, .5f, 0, .5f}), JwGl.attr("aP", 4, true, null),
                JwGl.attr("aK", 1, true, null));
        float[] b = new float[24];
        for (int i = 0; i < 8; i++) {
            b[i * 3] = (i & 1) - .5f;
            b[i * 3 + 1] = (i >> 1 & 1) - .5f;
            b[i * 3 + 2] = (i >> 2 & 1) - .5f;
        }
        box = JwGl.mesh(new int[] {0, 2, 1, 1, 2, 3, 4, 5, 6, 5, 7, 6, 0, 1, 4, 1, 5, 4, 2, 6, 3, 3, 6, 7, 0, 4, 2, 2, 4, 6, 1, 3, 5, 3, 7, 5}, JwGl.attr("position", 3, false, b));
        int n = 90;
        float[] s = new float[2 * (n + 1) * 5 * 3];
        int[] si = new int[2 * n * 4 * 6];
        o = q = 0;
        for (int l = 0; l < 2; l++) {
            for (int i = 0; i <= n; i++) {
                int v = o / 3;
                for (int j = 0; j < 5; j++) {
                    s[o++] = i / (float) n;
                    s[o++] = j / 4f;
                    s[o++] = l == 0 ? -1 : 1;
                    if (i < n && j < 4) {
                        for (int w : new int[] {v + j, v + j + 5, v + j + 1, v + j + 1, v + j + 5, v + j + 6}) {
                            si[q++] = w;
                        }
                    }
                }
            }
        }
        strip = JwGl.mesh(si, JwGl.attr("position", 3, false, s));
        cape = JwGl.make("varying vec3 vW; void main(){ vec4 w = modelMatrix * vec4(position, 1.); vW = w.xyz; gl_Position = projectionMatrix * viewMatrix * w; }",
                NOISE + COLD + CAPE.replace("%SHAPE%", SHAPE), 1, 1, "uE", 3, 1, "uF", 3, 1, "uL", 1, 1, "uAb", 1, 1, "uK", 1, 1, "uHot", 1, 1, "uWv", 1, 1, "uTopo", -1, 1, "uQ", 4, MOST);
        cape.depthTest = false;
        veil = JwGl.make(NOISE + VEIL_V.replace("%SHAPE%", SHAPE), NOISE + COLD + VEIL_F, 1, 2, "uE", 3, 1, "uF", 3, 1, "uL", 1, 1, "uAb", 1, 1, "uK", 1, 1, "uHot", 1, 1);
    }

    private static double clock;

    static void frame(ClientLevel level, float dt, double T) {
        // by the clock: on a slow machine the light doesn't outlive the moment
        float real = (float) Mth.clamp(T - clock, 0, 2);
        clock = T;
        if (EXITS.isEmpty() && CAPES.isEmpty()) {
            return;
        }
        meshes();
        EXITS.removeIf(e -> (e.t += real) > e.dur);
        for (Exit e : EXITS) {
            float in = smooth(e.t / .7f), out = smooth((e.dur - e.t) / 1.2f);
            e.k = e.t <= 0 ? 0 : in * Mth.lerp(smooth((e.t - e.peak + .25f) / .6f), .42f, 1) * out;
        }
        JwGl.Scene o = JwGl.WORLD;
        for (int lord : EXITS.stream().map(e -> e.lord).distinct().toList()) {
            int n = EXITS.size();
            float[] a = new float[n * 4], b = new float[n * 2], c = new float[n * 4], d = new float[n];
            int i = 0, m = 0, lamps = 0;
            for (Exit e : EXITS) {
                if (e.k < .01f || e.lord != lord) {
                    continue;
                }
                float x = (float) (e.p.x - o.x), y = (float) (e.p.y - o.y), z = (float) (e.p.z - o.z);
                a[i * 4] = x;
                a[i * 4 + 1] = y + .03f;
                a[i * 4 + 2] = z;
                a[i * 4 + 3] = e.r * .95f;
                b[i * 2] = e.k;
                b[i * 2 + 1] = e.h;
                i++;
                if (e.seat < 0) {
                    c[m * 4] = x;
                    c[m * 4 + 1] = y + .045f;
                    c[m * 4 + 2] = z;
                    c[m * 4 + 3] = e.r;
                    d[m++] = e.k;
                }
                if (lamps++ < 8) {
                    JwLamps.add(e.p.add(0, 1.1, 0), 3.2f + e.r * 1.5f, 1.25f * e.k, JwDominio.light(lord));
                }
            }
            JwGl.Draw q = JwGl.add(JwGl.mat(12), tube, JwDominio.scene(lord), 34);
            q.live = new float[][] {null, a, b};
            q.count = i;
            q.set("uCa", CAPES.isEmpty() ? 0 : 1);
            q = JwGl.add(JwGl.mat(13), floor, JwDominio.scene(lord), 4.5f);
            q.live = new float[][] {null, c, d};
            q.count = m;
        }
        for (Cape c : List.copyOf(CAPES)) {
            c.t += dt;
            if (c.t > c.dur + 1.5f) {
                c.topo.free();
                CAPES.remove(c);
                continue;
            }
            float grow = Mth.lerp(Mth.clamp(c.L / 27, 0, 1), 1.1f, 2.1f), q = Mth.clamp((c.t - .25f) / grow, 0, 1), e = q < .5f ? 2 * q * q : 1 - (2 - 2 * q) * (2 - 2 * q) / 2;
            float shut = Mth.clamp((c.t - c.dur) / .9f, 0, 1);
            c.open = Mth.lerp(e, .02f, 1) * Mth.lerp((float) Math.pow(shut, 2.2), 1, .02f);
            c.k = smooth(c.t / .4f) * (1 - smooth((c.t - c.dur - .95f) / .45f));
            c.hot = q < 1 && q > 0 ? Math.max(c.hot, .9f) : shut > 0 ? Math.max(c.hot, .8f) : c.hot * (float) Math.pow(.97, dt * 60);
            float D = c.L * c.open;
            Vec3 side = new Vec3(c.f.z, 0, -c.f.x);
            if (q > 0 && q < 1) {
                for (int i = 0; i < 2; i++) {
                    float u = JwParts.RND.nextFloat(), s = JwParts.RND.nextBoolean() ? 1 : -1;
                    Vec3 p = c.at.subtract(c.f.scale(D * u)).add(side.scale(half(D * u, D) * s));
                    p = new Vec3(p.x, JwParts.groundY(level, p.x, p.z) > -1e8 ? JwParts.groundY(level, p.x, p.z) + .15 : p.y + .15, p.z);
                    JwParts.wisp(p, c.f.scale(-3).add(side.scale(1.4 * s)).add(0, JwParts.rr(.4, 1.8), 0), JwParts.rr(.4, .9), JwParts.rr(.5, 1), .5f);
                }
            }
            JwGl.Scene s = c.topo.scene;
            float ex = (float) (c.at.x - s.x), ey = (float) (c.at.y - s.y), ez = (float) (c.at.z - s.z), wave = (float) ((c.t - .45 - grow) % 2.6 / 2);
            float[] seats = new float[MOST * 4];
            for (int i = 0; i < MOST; i++) {
                Exit x = c.seats[i];
                boolean on = x != null && x.t < x.dur;
                seats[i * 4] = on ? (float) (x.p.x - s.x) : 0;
                seats[i * 4 + 1] = on ? (float) (x.p.z - s.z) : 0;
                seats[i * 4 + 2] = on ? x.r : 1;
                seats[i * 4 + 3] = on ? x.k : 0;
            }
            for (int i = 0; i < 2; i++) {
                JwGl.Draw d = i == 0 ? JwGl.add(cape, box, s, 3.5f) : JwGl.add(veil, strip, s, 33);
                d.set("uE", ex, ey, ez);
                d.set("uF", (float) c.f.x, 0, (float) c.f.z);
                d.set("uL", c.L);
                d.set("uAb", c.open);
                d.set("uK", c.k);
                d.set("uHot", c.hot);
                if (i == 0) {
                    d.set("uWv", wave < 0 || wave > 1 ? -9 : Mth.lerp(wave, -1, c.L + 3));
                    d.set("uTopo", c.topo.texture());
                    d.set("uQ", seats);
                    d.model.translation(ex - (float) c.f.x * c.L * .5f, ey + 5, ez - (float) c.f.z * c.L * .5f).scale(c.L * 2.2f, 26, c.L * 2.2f);
                }
            }
            if (c.k > .05f) {
                for (float u : new float[] {.35f, .75f}) {
                    for (int i = -1; i < 2; i += 2) {
                        JwLamps.add(c.at.subtract(c.f.scale(D * u)).add(side.scale(half(D * u, D) * i)).add(0, 1, 0), 4 + D * .12f, (.55f + .5f * c.hot) * c.k, JwLamps.BLUE);
                    }
                }
            }
        }
    }

    static boolean active() {
        return !EXITS.isEmpty() || !CAPES.isEmpty();
    }

    static void clear() {
        EXITS.clear();
        CAPES.forEach(c -> c.topo.free());
        CAPES.clear();
    }
}
