#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// See souls_ki.vsh. Every effect comes out premultiplied (color * alpha, alpha); in the glow pass (GlowPass 1) the same
// light goes into the bloom layer instead, added (alpha 0), dimmer.
uniform float Kind;
uniform float Life;
uniform float Seed;
uniform float Time;
uniform float Smoke;
uniform float Skirt;
uniform vec3 Color;
uniform vec3 Color2;
uniform vec3 LightDir;
uniform float Alpha;
uniform float Tail;
uniform float Len;
uniform float Flow;
uniform float Pulse;
uniform float Thresh;
uniform float Growth;
uniform float Phase;
uniform float RingR;
uniform float RingMax;
uniform vec3 Dust;
uniform float Rot;
uniform float Teeth;
uniform float Pitch;
uniform float Twist;
uniform float GlowPass;
uniform float W;
uniform vec3 Size;
uniform float Style;
uniform float Comet;
uniform float Burst;
uniform float Flicker;
uniform float Outline;
uniform vec3 TailDir;

in vec3 vN;
in vec3 vV;
in vec3 vO;
in float vD;
in float vU;
in vec2 vQ;
in float vH;
in vec2 vUv;
in vec2 vDir;
in vec3 vNv;
in vec4 vC;

out vec4 fragColor;

vec3 h33(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p) {
    vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
    float a = dot(h33(i), f), b = dot(h33(i + vec3(1, 0, 0)), f - vec3(1, 0, 0)), c = dot(h33(i + vec3(0, 1, 0)), f - vec3(0, 1, 0)), d = dot(h33(i + vec3(1, 1, 0)), f - vec3(1, 1, 0));
    float e = dot(h33(i + vec3(0, 0, 1)), f - vec3(0, 0, 1)), g = dot(h33(i + vec3(1, 0, 1)), f - vec3(1, 0, 1)), k = dot(h33(i + vec3(0, 1, 1)), f - vec3(0, 1, 1)), l = dot(h33(i + vec3(1, 1, 1)), f - vec3(1, 1, 1));
    return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6;
}
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p) { float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
float fbm4(vec3 p) { float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }
vec3 bright(vec3 c) { return c / max(max(c.r, max(c.g, c.b)), 1e-4); }

// Balls, halos and blast domes glow like the pages' bloom (threshold 0.6): only their white-hot parts spill light, so the
// colored body keeps its color (all of it in the glow layer washed the Genki Dama and the Supernova out). The rest (aura,
// beams, discs, wind) keeps the full glow.
uniform float HighPass;

void emit(vec3 premul, float a) {
    if (GlowPass > 0.5) {
        if (HighPass > 0.5) {
            float k = smoothstep(0.55, 0.7, dot(premul, vec3(0.299, 0.587, 0.114)));
            if (k < 0.003) discard;
            fragColor = vec4(premul * k * 0.5, 0.);
            return;
        }
        fragColor = vec4(premul * 0.45, 0.);
    } else {
        fragColor = vec4(premul, a);
    }
}

// How much a ball faces the camera: 0 on its outline, 1 in the middle of the disc it makes on the screen. On the pages
// the camera is always far, so dot(N, V) does that; here the ball can hang right over a third-person camera, and then
// every point seen is at a grazing angle (dot(N, V) near 0 all over), so the whole ball took the outline's dark color.
// Measured instead from where the pixel sits in the ball's disc on the screen, the ball looks like the page's ball at
// any distance, only bigger.
// Sasuke's Katon: the Supernova's fire ramp (approved) cut in flat anime bands.
vec3 katonRamp(float t) {
    float x = clamp(t, 0., 1.) * 4.; float fl = floor(x); x = fl + smoothstep(0.3, 0.7, fract(x));
    vec3 c0 = vec3(0.09, 0.03, 0.02), c1 = vec3(0.62, 0.06, 0.01), c2 = vec3(1., 0.24, 0.02), c3 = vec3(1., 0.58, 0.08), c4 = vec3(1., 0.95, 0.72);
    return x < 1. ? mix(c0, c1, x) : x < 2. ? mix(c1, c2, x - 1.) : x < 3. ? mix(c2, c3, x - 2.) : mix(c3, c4, clamp(x - 3., 0., 1.));
}

float facing() {
    float d = length(vC.xyz), s = clamp(vC.w / max(d, 1e-4), 0., 0.999);
    float c = clamp(dot(normalize(-vV), vC.xyz / max(d, 1e-4)), 1e-3, 1.);
    float rho = (sqrt(1. - c * c) / c) / (s / sqrt(1. - s * s));
    return sqrt(clamp(1. - rho * rho, 0., 1.));
}

float spiralBand(float s, float w, out float core) {
    float d = abs(fract(s) - 0.5); float aa = clamp(fwidth(s), 1e-3, 0.05);
    core = 1. - smoothstep(0., w * 0.32, d); return 1. - smoothstep(w * 0.5 - aa, w * 0.5 + aa, d);
}

// Babidi's mark (forja/majin-marca NOISE inkCol): ink in two flat bands, a violet lip on the edge of the tear.
vec3 inkCol(float tone, float edge) { vec3 c = mix(vec3(0.018, 0.010, 0.028), vec3(0.105, 0.048, 0.150), tone); return mix(c, vec3(0.66, 0.33, 0.95), edge); }

void main() {
    vec3 N = normalize(vN), V = normalize(vV);
    float f = abs(dot(N, V)), rim = 1. - f;
    int kind = int(Kind + 0.5);
    if (kind == 15 || kind == 16) {                                    // Shikamaru's shadow: ONE flat shape on the ground (an SDF), opaque, no glow
        if (GlowPass > 0.5) discard;
        vec2 q = vQ; float d;
        if (kind == 15) {
            // Len = the whole way to the target, Growth = how far it ran (0..1), Thresh = the blot that catches it, W = width,
            // Twist 1 = his own shadow stretched by the flare (no fingers, thinning out), Pulse = his own round shadow.
            q.y += Len * 0.5;                                          // from his feet (the square sits on the middle of the way)
            float L = max(Len, 0.01), tip = L * Growth;
            float h = clamp(q.y / max(tip, 1e-3), 0., 1.);
            float wob = gn(vec3(h * L * 0.35, Seed, Time * 0.25)) * 0.18;   // the way snakes a little
            float s = abs(q.x - wob * (1. - h) * h * 4.);
            float w = W * (1.05 - 0.45 * sin(3.1416 * h));             // thinner in the middle, like ink running
            // ALIVE (1st update, forja/shikamaru/shika-vivo.js): it swallows in waves that run to the target
            w *= 1. + 1.1 * pow(0.5 + 0.5 * sin(h * L * 0.9 - Time * 7.), 4.) * smoothstep(0.05, 0.2, h);
            if (Twist > 0.5) w = W * (1. - 0.35 * h) - gn(vec3(h * tip * 0.5, 9., Time * 0.3)) * 0.06;
            if (q.y > tip) { s = length(q - vec2(0., tip)); w = W * 0.9; }
            if (q.y < 0.) s = length(q);
            vec2 t = q - vec2(0., tip); float ang = atan(t.y, t.x);
            float fing = Twist > 0.5 ? 0. : smoothstep(0.8, 0., length(t)) * (gn(vec3(ang * 2.2, Seed + 3., Time * 1.6)) * 0.5 + 0.5) * 0.45 * (1. - Thresh);
            d = length(q) - 0.62 * Pulse;
            if (Growth > 0.) d = min(d, s - w - fing);                // the fingers at the tip feel ahead as it runs
            if (Growth > 0. && Twist < 0.5) {
                // ALIVE: short arms come out of the sides, feel the ground and go back (each its own time, side and size)
                for (int k = 0; k < 5; k++) {
                    float fk = float(k), hk = 0.15 + 0.17 * fk + 0.04 * sin(Seed + fk);
                    if (hk > Growth) continue;
                    float side = mod(fk, 2.) < 0.5 ? 1. : -1., life = max(0., sin(Time * (1.1 + 0.23 * fk) + fk * 1.9 + Seed));
                    vec2 base = vec2(0., L * hk), out2 = normalize(vec2(-side, 0.35 * sin(fk * 3.1 + Time * 0.7)));
                    vec2 tipk = base + out2 * (0.9 + 1.9 * life) * (0.6 + 0.4 * W / 0.3);
                    vec2 bend = vec2(-out2.y, out2.x) * sin(Time * 3.1 + fk * 2.3) * 0.35 * length(tipk - base);   // it bends in the middle, like a finger
                    vec2 midk = mix(base, tipk, 0.5) + bend, tipb = tipk + bend * 0.6;
                    vec2 pa = q - base, ba = midk - base; float h1 = clamp(dot(pa, ba) / max(dot(ba, ba), 1e-4), 0., 1.); float s1 = length(pa - ba * h1);
                    vec2 pb = q - midk, bb = tipb - midk; float h2 = clamp(dot(pb, bb) / max(dot(bb, bb), 1e-4), 0., 1.); float s2 = length(pb - bb * h2);
                    float wk = W * 0.65 * (0.4 + 0.6 * life);
                    d = min(d, min(s1 - wk * (1. - 0.25 * h1), s2 - wk * (0.75 - 0.4 * h2) - 0.04 * smoothstep(0.8, 1., h2) * life));   // a round tip that feels
                }
            }
            {   // ALIVE: the blot opens fingers that crawl round the target
                vec2 q2 = q - vec2(0., L); float a2 = atan(q2.y, q2.x);
                float lob = pow(gn(vec3(cos(a2) * 1.6, sin(a2) * 1.6, Time * 0.9 + Seed)) * 0.5 + 0.5, 2.) * 1.5;
                d = min(d, length(q2) - Thresh * (0.75 + lob * (0.6 + 0.4 * sin(Time * 2.3 + a2 * 3.))));
            }
        } else {
            // RingR = the flood's radius: its edge licks forward in tongues of its own.
            float ang = atan(q.y, q.x);
            float lick = (gn(vec3(cos(ang) * 3.2, sin(ang) * 3.2, Time * 0.5)) * 0.5 + 0.5) * 1.6 + fbm3(vec3(q * 0.35, Time * 0.2)) * 0.8;
            d = min(length(q) - 0.62, length(q) - RingR - lick * min(1., RingR / 4.));
        }
        d += fbm3(vec3(q * 2.4, Time * 1.1)) * 0.09 + gn(vec3(q * 7., Time * 2.2)) * 0.025;   // a boiling edge (ALIVE)
        float aa = max(fwidth(d), 0.01), a = smoothstep(aa, -aa, d) * Alpha * 0.93;
        if (a < 0.003) discard;
        float edge = smoothstep(-0.09, -0.02, d);                      // a lighter thread on the edge, to read the shape
        fragColor = vec4(mix(vec3(0.018, 0.015, 0.024), vec3(0.09, 0.08, 0.11), edge * 0.6) * a, a);
        return;
    }
    if (kind == 40 || kind == 41) {                                    // Inumaki's Cursed Speech: ink rings (forja/inumaki-kit VOICE_F / BIND_F, line by line)
        float ang = atan(vDir.y, vDir.x), a, rm, w;
        if (kind == 40) {
            // Flow = speed (blocks/s), Life = how long a ring lives (s), Pitch = ring density, Time in seconds
            float s = vH * Len;
            float k = (Time - s / Flow) / Life;                        // each ring born as the front passes
            if (k < 0. || k > 1.) discard;
            w = fbm3(vec3(cos(ang) * 1.4, sin(ang) * 1.4, s * 0.3 + Seed));
            float ph = (s + w * 0.9) * Pitch - Time * Flow * Pitch * 0.18;
            float r = fract(ph);
            float body = smoothstep(0.0, 0.05, r) * (1. - smoothstep(0.26 + 0.12 * w, 0.36 + 0.12 * w, r));
            rm = smoothstep(0.22 + 0.12 * w, 0.28 + 0.12 * w, r) * (1. - smoothstep(0.3 + 0.12 * w, 0.36 + 0.12 * w, r));
            float tear = fbm3(vec3(cos(ang) * 3., sin(ang) * 3., s * 0.8 + Seed * 2.)) * 0.5 + 0.5;
            a = body * smoothstep(k * 0.95, k * 0.95 + 0.12, tear);   // tears instead of fading
            a *= (0.55 + 0.45 * rim) * smoothstep(0., 0.6, s) * Alpha;
        } else {
            // Growth = how closed (0..1)
            w = fbm3(vec3(cos(ang) * 1.6, sin(ang) * 1.6, vH * 3. + Seed));
            float r = fract(vH * 4.3 + w * 0.22 + floor(Time * 12.) * 0.013);
            float body = smoothstep(0., 0.04, r) * (1. - smoothstep(0.16, 0.24, r));
            rm = smoothstep(0.13, 0.17, r) * (1. - smoothstep(0.19, 0.24, r));
            float tear = fbm3(vec3(cos(ang) * 4., sin(ang) * 4., vH * 9. + Seed)) * 0.5 + 0.5;
            a = body * smoothstep(1. - Growth, 1.12 - Growth, tear) * smoothstep(0., 0.08, vH) * smoothstep(1., 0.9, vH) * Alpha;
        }
        if (a < 0.01) discard;
        vec3 c = mix(Color, Color2, rm);
        if (kind == 40) c = mix(c, vec3(1.), rm * smoothstep(0.6, 1., w * 0.5 + 0.5) * 0.7);
        if (GlowPass > 0.5) {                                          // only the violet edge glows (the ink stays ink)
            if (rm * a < 0.02) discard;
            fragColor = vec4(Color2 * rm * a * 0.35, 0.);
            return;
        }
        fragColor = vec4(c * a, a);
        return;
    }
    if (kind >= 46 && kind <= 50) {                                    // Miwa, Realista+Anime (forja/miwa-kit SLASH_F / CUT_F / DOMAIN_F / WALL_F / STREAK_F, line by line)
        vec3 c; float a;
        if (kind == 46) {                                              // the draw's arc: Life = uK, Thresh = uFade, RingR = uArc, W = uW, Pitch = uDir, Tail = uTail
            vec2 p = (vUv * 2. - 1.) * 1.25; float r = length(p), ang = atan(p.y, p.x) * Pitch;
            float e = 1. - pow(1. - clamp(Life, 0., 1.), 3.);
            float a0 = -RingR * .5, head = a0 + RingR * e, tail = max(a0, head - RingR * Tail);
            float s = (ang - tail) / max(head - tail, 1e-3);
            if (ang < a0 - 0.02 || s < 0. || s > 1.) discard;
            float w = W * pow(s, 0.7);
            float d = (r - 1.) / max(w, 1e-4);
            if (d > 1.5 || d < -1.3) discard;
            float px = max(fwidth(d), 1e-4), u = clamp(-d, 0., 1.);
            float tear = fbm3(vec3(ang * 2.2, r * 3., Seed)) * .5 + .5;
            float live = smoothstep(Thresh * 1.2 - 0.15, Thresh * 1.2, tear * 0.85 + s * 0.15);
            float outer = 1. - smoothstep(0., px * 1.5, d);
            float streak = pow(gn(vec3(ang * 2.5, r * 38., Seed)) * .5 + .5, 1.5);
            a = outer * pow(1. - u, 1.3) * (0.55 + 0.6 * streak) * smoothstep(0., 0.12, s) * live;
            c = mix(vec3(0.17, 0.45, 1.), vec3(0.6, 0.87, 1.), smoothstep(0.8, 0.25, u));
            c = mix(c, vec3(0.97, 0.99, 1.), smoothstep(0.22, 0.02, u) * smoothstep(0.2, 0.8, s));
        } else if (kind == 47) {                                       // the cut on the body: Len = uL, W = uH, Life = uDraw, Growth = uOpen, Thresh = uFade, Pulse = uMark
            float x = vUv.x, y = (vUv.y - .5) * 2. * W;
            if (x > Life) discard;
            float env = pow(sin(3.14159 * x), .5), fr = gn(vec3(x * Len * 6., Seed, Time * 2.));
            float g = Growth * 0.075 * env * (0.8 + 0.4 * fr), d = abs(y) - g, px = fwidth(y) * 1.2;
            float tear = fbm3(vec3(x * Len * 3., y * 8., Seed)) * .5 + .5, live = smoothstep(Thresh - 0.1, Thresh + 0.05, tear * 0.9 + 0.1);
            float ma = mix(1., 0.45, Pulse);
            float edge = exp(-pow(d / (px + 0.005), 2.)) * env, inside = step(d, 0.) * step(0.001, g), q = clamp(abs(y) / max(g, 1e-4), 0., 1.);
            float halo = exp(-max(d, 0.) * 22.) * 0.5 * Growth * env;
            vec3 ci = mix(vec3(0.97, 0.99, 1.), vec3(0.55, 0.85, 1.), q), co = mix(vec3(0.16, 0.48, 1.), vec3(0.96, 0.99, 1.), clamp(edge, 0., 1.));
            a = max(max(edge, inside), halo) * live * ma; c = mix(co, ci, inside);
        } else if (kind == 48) {                                       // the domain on the ground: RingMax = uR, Life = uK, Thresh = uFade, Rot = uFA, Phase = uFT
            vec2 p = (vUv * 2. - 1.) * RingMax * 1.15; float r = length(p), ang = atan(p.y, p.x);
            float R = RingMax * (1. - pow(1. - clamp(Life, 0., 1.), 3.)); if (R < 0.01) discard;
            float px = fwidth(r), lv = 1. - Thresh;
            float fd = abs(mod(ang - Rot + 3.14159, 6.28318) - 3.14159), fl = exp(-fd * fd * 8.) * exp(-Phase * 5.);
            float e = r - R, edge = exp(-pow(e / (px + 0.025), 2.)), band = smoothstep(-0.55, 0., e) * step(e, 0.) * 0.55;
            float sw = gn(vec3(ang * 3. - Time * 1.6 + r * 1.1, r * 2.2, Seed)) * .5 + .5;
            float swirl = pow(sw, 4.) * 1.3 * step(r, R) * smoothstep(0.2, R, r);
            float dash = pow(gn(vec3(cos(ang - Time * 2.) * R * 2., sin(ang - Time * 2.) * R * 2., Seed + 3.)) * .5 + .5, 6.) * 3. * exp(-e * e * 40.);
            a = clamp(edge + band * (0.5 + 0.5 * sw) + swirl * 0.5 + dash + fl * (edge * 2. + band), 0., 1.) * lv;
            c = mix(vec3(0.15, 0.45, 1.), vec3(0.62, 0.88, 1.), clamp(band + swirl, 0., 1.));
            c = mix(c, vec3(0.97, 0.99, 1.), clamp(edge * 0.9 + fl + dash * 0.5, 0., 1.));
        } else if (kind == 49) {                                       // the wall of streaks: W = the domain's radius, Alpha = uA
            float ang = atan(vDir.y, vDir.x), h = vH;
            float s = pow(gn(vec3(cos(ang) * W * 6., sin(ang) * W * 6., h * 1.2 - Time * 2.2 + Seed)) * .5 + .5, 7.) * 2.2;
            a = s * pow(1. - h, 2.) * Alpha; if (a < .003) discard;
            c = mix(vec3(0.3, 0.65, 1.), vec3(0.9, 0.97, 1.), smoothstep(0.4, 1., s));
            if (GlowPass > 0.5) { fragColor = vec4(c * a * 0.3, 0.); return; }
            fragColor = vec4(c * a, a * 0.6);
            return;
        } else {                                                       // the Line Cut's trail: Len = uL, Life = uK, Thresh = uFade
            float x = vUv.x, y = vUv.y * 2. - 1.;
            float head = 1. - pow(1. - clamp(Life, 0., 1.), 3.); if (x > head) discard;
            float s = x / max(head, 1e-3);
            float tear = fbm3(vec3(x * Len * 1.5, y * 2., Seed)) * .5 + .5, live = smoothstep(Thresh * 1.2 - 0.15, Thresh * 1.2, tear * 0.8 + s * 0.2);
            float w = 0.25 + 0.75 * s, d = abs(y) / w, streak = pow(gn(vec3(x * Len * 0.6, y * 9., Seed)) * .5 + .5, 1.5);
            a = exp(-d * d * 3.) * (0.5 + 0.7 * streak) * live; float core = exp(-d * d * 40.);
            c = mix(vec3(0.17, 0.45, 1.), vec3(0.97, 0.99, 1.), clamp(core + streak * 0.3, 0., 1.));
        }
        a *= Alpha;
        if (a < 0.003) discard;
        if (GlowPass > 0.5) { fragColor = vec4(c * a * 0.45, 0.); return; }
        fragColor = vec4(c * a, a);
        return;
    }
    if (kind >= 42 && kind <= 45) {                                    // Nobara (forja/nobara-kit TRAIL_F / THORN_F / BURST_F / LINK_F, line by line)
        // Color = ink, Color2 = rim; Time in seconds; Life = the preview's uK (age 0..1); Pulse = the thread's pulse
        vec3 c, g = vec3(-1.); float a;                                // g >= 0: what reaches the bloom, if not all of c
        if (kind == 42) {
            float s = vH * Len;
            float n = fbm3(vec3(vDir * 1.3, s * 1.6 + Time * 14. + Seed)) * 0.5 + 0.5;
            // its edge licks in and out like a flame's (Stark 2026-11-28)
            float lick = smoothstep(0.05, 0.4, f + 0.45 * (fbm3(vec3(vDir * 3., s * 3.5 - Time * 20. + Seed)) * 0.5 + 0.5) - vH * 0.15);
            a = smoothstep(vH * 1.05 - 0.12, vH * 1.05 + 0.04, n + (1. - vH) * 0.35) * lick * Alpha;
            if (a < 0.01) discard;
            float rm = 1. - smoothstep(0.12, 0.45, f);
            c = mix(Color, Color2, clamp(rm * 0.9 + smoothstep(0.62, 0.85, n) * 0.5 * (1. - vH), 0., 1.));
            c = mix(c, vec3(0.92, 0.97, 1.), rm * (1. - smoothstep(0., 0.25, vH)) * 0.6);
        } else if (kind == 43) {
            float s = vH * Len, q = floor(Time * 12.);
            float v = abs(gn(vec3(vDir * 2.2, s * 1.3 + q * 0.41 + Seed)));
            float vein = 1. - smoothstep(0.01, 0.03, v);
            float tear = fbm3(vec3(vDir * 2.5, s * 2. + Seed * 3.)) * 0.5 + 0.5;
            float th = Life * 1.15 - 0.1 + vH * 0.35 * Life;
            a = smoothstep(th, th + 0.1, tear) * Alpha;
            if (a < 0.01) discard;
            float rm = 1. - smoothstep(0.12, 0.42, f);
            c = mix(Color, Color2, max(rm * 0.7, vein * 0.9));
            c = mix(c, vec3(0.92, 0.97, 1.), vein * step(0.5, fract(q * 0.5 + vH * 2.)) * 0.6 + rm * (1. - Life) * 0.25);
            g = Color2 * vein * 0.8;                                   // a thin thorn is nearly all rim: only the veins glow, or the bloom paints it light blue
        } else if (kind == 44) {
            float tear = fbm3(vO * 4. + Seed * 2.) * 0.5 + 0.5;
            a = smoothstep(Life - 0.08, Life + 0.06, tear * 0.85 + vD * 0.25) * Alpha;
            if (a < 0.01) discard;
            float rm = 1. - smoothstep(0.08, 0.3, f), hot = 1. - smoothstep(0.04, 0.12, Life), tip = smoothstep(0.55, 0.9, vD);
            c = mix(Color, Color2, clamp(rm * 0.85 + tip * 0.5, 0., 1.));
            c = mix(c, vec3(0.9, 0.96, 1.), max(hot * 0.9, tip * (1. - smoothstep(0., 0.3, Life)) * 0.6));
        } else {
            float s = vH * Len, n = gn(vec3(vDir * 1.5, s * 2. - Time * 3. + Seed)) * 0.5 + 0.5;
            float pulse = exp(-pow((vH - Pulse) * Len * 0.9, 2.));
            float tear = fbm3(vec3(vDir * 2., s * 1.4 + Seed)) * 0.5 + 0.5;
            a = (0.75 + 0.25 * n) * smoothstep(Life - 0.05, Life + 0.08, tear) * Alpha;
            if (a < 0.01) discard;
            c = mix(Color, Color2, clamp(smoothstep(0.55, 0.8, n) * 0.45 + pulse, 0., 1.)); c = mix(c, vec3(1., 0.88, 0.88), pulse * 0.6);
        }
        if (GlowPass > 0.5) {                                          // the ink stays ink: only the lit rim and veins reach the bloom
            fragColor = vec4((g.x >= 0. ? g : c) * a * 0.35, 0.);
            return;
        }
        fragColor = vec4(c * a, a);
        return;
    }
    if (kind >= 60 && kind <= 68) {                                     // Ino (forja/ino-kit/ino.js), the page's shaders line by line
        if (kind == 60) {                                              // GHOST_F: her spirit (Dust = where the camera is, from the spirit's anchor)
            vec3 W3 = -vV + Dust; vec3 Nf = normalize(cross(dFdx(vV), dFdy(vV))); float ff = abs(dot(Nf, V)), rr = 1. - ff;
            float dn = fbm3(W3 * 3.1 + 7.) * 0.5 + 0.5; if (dn < Thresh) discard;
            float n = fbm3(W3 * 2.4 + vec3(0., -Time * 1.3, 0.)) * 0.5 + 0.5;
            float lines = pow(1. - abs(gn(vec3(W3.x * 3., W3.y * 1.2 - Time * 2.2, W3.z * 3.))), 10.);
            vec3 deep = vec3(0.29, 0.09, 0.56), body = vec3(0.64, 0.42, 1.), wht = vec3(0.94, 0.89, 1.);
            vec3 col = mix(deep, body, smoothstep(0.1, 0.8, rr + (n - 0.5) * 0.5));
            col = mix(col, wht, clamp(smoothstep(0.7, 1., rr) * 0.7 + lines * 0.55, 0., 1.));
            float edge = smoothstep(Thresh + 0.06, Thresh, dn) * step(0.001, Thresh); col = mix(col, wht, edge);
            float a = clamp((0.2 + 0.7 * pow(rr, 1.3) + lines * 0.3 + (n - 0.5) * 0.2 + edge) * Alpha, 0., 1.); if (a < 0.003) discard;
            emit(col * a, a * 0.5); return;
        }
        if (kind == 61) {                                              // THREAD_F (Growth = how far it ran, Pulse = where the pulse is, Thresh = snapping)
            if (vU > Growth) discard;
            float n = gn(vec3(vU * 18. - Time * 3., Seed, 0.)) * 0.5 + 0.5;
            float dn = gn(vec3(vU * 9., Seed * 2., 1.)) * 0.5 + 0.5; if (dn < Thresh) discard;
            float tip = smoothstep(Growth, Growth - 0.05, vU);
            float p = exp(-pow((vU - Pulse) * 9., 2.));
            vec3 col = mix(vec3(0.62, 0.38, 1.), vec3(0.96, 0.92, 1.), clamp(f * 0.6 + p + n * 0.25, 0., 1.));
            float a = clamp((0.55 + 0.45 * f) * (0.75 + 0.35 * n) * Alpha * mix(1., 1.6, p) * (0.4 + 0.6 * tip), 0., 1.);
            if (a < 0.003) discard;
            emit(col * a * (1. + 1.4 * p), a * 0.4); return;
        }
        if (kind == 62) {                                              // SEAL_F (Life = how far it opened)
            vec2 p = vUv * 2. - 1.; float d = abs(p.x) + abs(p.y);
            vec2 q = mat2(0.7071, -0.7071, 0.7071, 0.7071) * p; float sq = max(abs(q.x), abs(q.y));
            float grow = smoothstep(0., 1., Life * 2.);
            float aa1 = fwidth(d) * 1.2, aa2 = fwidth(sq) * 1.2;
            float l1 = 1. - smoothstep(0.035 - aa1, 0.035 + aa1, abs(d - 0.86 * grow));
            float l2 = 1. - smoothstep(0.018 - aa1, 0.018 + aa1, abs(d - 0.6 * grow));
            float l3 = 1. - smoothstep(0.015 - aa2, 0.015 + aa2, abs(sq - 0.34 * grow));
            float a = (l1 + l2 * 0.8 + l3 * 0.6 + exp(-d * d * 12.) * 0.6) * Alpha; if (a < 0.003) discard;
            vec3 c = mix(vec3(0.65, 0.4, 1.), vec3(1.), clamp(a * 0.7, 0., 1.)); emit(c * a, a * 0.4); return;
        }
        if (kind == 63) {                                              // SPIRAL_F
            vec2 p = vUv * 2. - 1.; float r = length(p), an = atan(p.y, p.x);
            float arm = sin(an * 3. + log(max(r, 0.02)) * 7. - Time * 7. + Seed + gn(vec3(p * 3., Time * 0.8 + Seed)) * 1.2);
            float w = fwidth(arm) * 1.5; float m = smoothstep(0.55 - w, 0.55 + w, arm) * smoothstep(0.12, 0.25, r) * (1. - smoothstep(0.75, 1., r));
            float a = m * Alpha; if (a < 0.003) discard;
            vec3 c = mix(vec3(0.95, 0.55, 0.95), vec3(0.6, 0.35, 1.), r); emit(c * a, a * 0.6); return;
        }
        if (kind == 64) {                                              // WAVE_F (Growth = where the front is, 0..1)
            float v = vH; if (v > Growth) discard;
            float ux = atan(vDir.y, vDir.x) / 6.2832 + 0.5;
            float n = fbm3(vec3(ux * 9., v * 5. - Time * 2., 0.)) * 0.5 + 0.5;
            float ring = sin((v - Growth) * 46. + n * 3.); float w = max(fwidth(ring) * 1.4, 1e-4);
            float rings = smoothstep(0.6 - w, 0.6 + w, ring) * exp(-(Growth - v) * 3.2);
            float front = exp(-pow((Growth - v) * 22., 2.));
            float a = (rings * 0.9 + front * 1.4 + 0.08) * (0.55 + 0.6 * (1. - f)) * smoothstep(0., 0.08, v) * Alpha * (0.7 + 0.5 * n);
            if (a < 0.003) discard;
            vec3 c = mix(vec3(0.6, 0.35, 1.), vec3(0.97, 0.92, 1.), clamp(front + rings * 0.3, 0., 1.)); emit(c * a, a * 0.4); return;
        }
        if (kind == 65) {                                              // TAIL_F (vU = 0 the oldest end, 1 the spirit)
            float uy = atan(vDir.y, vDir.x) / 6.2832 + 0.5;
            float n = fbm3(vec3(vU * 6. - Time * 2., uy * 3., 0.)) * 0.5 + 0.5;
            float m = smoothstep(0.3, 0.6, n + vU * 0.6 - 0.25); float a = m * (0.15 + 0.6 * (1. - f)) * pow(vU, 1.2) * Alpha; if (a < 0.003) discard;
            vec3 c = mix(vec3(0.5, 0.25, 0.95), vec3(0.95, 0.9, 1.), (1. - f) * vU); emit(c * a, a * 0.5); return;
        }
        if (kind == 66) {                                              // DOME_F
            float n = fbm3(vO * 4. + vec3(0., -Time * 0.4, 0.)) * 0.5 + 0.5;
            float waves = sin(vO.y * 60. - Time * 3. + n * 4.); float w = fwidth(waves) * 1.5; float lines = smoothstep(0.85 - w, 0.85 + w, waves);
            float a = (0.03 + 0.5 * pow(rim, 3.) + lines * 0.12 * (0.4 + rim)) * Alpha * smoothstep(-0.02, 0.05, vO.y); if (a < 0.003) discard;
            vec3 c = mix(vec3(0.45, 0.2, 0.85), vec3(0.95, 0.85, 1.), clamp(pow(rim, 4.) + lines * 0.3, 0., 1.)); emit(c * a, a * 0.5); return;
        }
        if (kind == 67) {                                              // NEB_F: the mind's sky
            vec3 d = normalize(vO); float n = fbm4(d * 2.2 + vec3(Time * 0.03, 0., 0.)) * 0.5 + 0.5, m = fbm3(d * 5. - vec3(0., Time * 0.05, 0.)) * 0.5 + 0.5;
            vec3 c = mix(vec3(0.06, 0.02, 0.14), vec3(0.32, 0.1, 0.5), smoothstep(0.3, 0.75, n)); c = mix(c, vec3(0.85, 0.4, 0.75), smoothstep(0.62, 0.9, n * m * 1.6) * 0.6);
            float star = step(0.995, fract(sin(dot(floor(d * 160.), vec3(12.9, 78.2, 37.7))) * 43758.5)) * (0.5 + 0.5 * sin(Time * 3. + n * 20.));
            float strands = pow(1. - abs(gn(vec3(d.x * 3., d.y * 8. - Time * 0.2, d.z * 3.))), 60.) * 0.35;
            c += vec3(0.9, 0.85, 1.) * (star + strands);
            if (GlowPass > 0.5) discard;
            fragColor = vec4(c * Alpha, Alpha); return;
        }
        // 25: a lit solid (MeshLambertMaterial under the page's hemisphere and sun)
        if (GlowPass > 0.5) discard;
        float l = 0.62 + 0.38 * N.y + 0.5 * max(dot(N, normalize(vec3(4., 8., 3.))), 0.);
        fragColor = vec4(Color * l * 0.75, 1.); return;
    }
    if (kind >= 25 && kind <= 29 || kind >= 36 && kind <= 38) {       // the Mini Genki Dama (mestres/mini-genki.html v3, shader by shader)
        vec3 RIM = vec3(0.18, 0.47, 1.0), BODY = vec3(0.55, 0.86, 1.0), WHT = vec3(1.);
        float ux = atan(vDir.y, vDir.x) / 6.2831853 + 0.5;             // round a tube, measured per pixel (no seam)
        vec3 c = RIM; float a;
        if (kind == 25) {                                              // the spiral: wide wisps, not threads (Life = how strong)
            float v = vH, s = fract(ux * 2. + v * 3. - Time * 1.6), wisp = 1. - abs(s - 0.5) * 2.;
            float n = fbm4(vec3(vDir * 1.1 + vec2(Time * 0.5, 0.), v * 5. - Time * 2.4)) * 0.62;
            float d = wisp * 0.9 + n * 1.1 - 0.7 - (1. - Life) * 1.2;
            float fw = clamp(fwidth(d), 1e-4, 0.08);
            a = smoothstep(0., 1.25 * fw, d) * smoothstep(0., 0.18, v) * (1. - smoothstep(0.93, 1., v)) * Alpha * 0.7;
            c = mix(c, BODY, smoothstep(0.05, 0.08, d)); c = mix(c, WHT, smoothstep(0.3, 0.34, d + v * 0.25));
        } else if (kind == 26) {                                       // the floor: pixel waves of light running in (vQ in blocks)
            vec2 q = floor(vQ * 16.) / 16.; float r = length(q);
            float n = fbm4(vec3(q * 0.9, Time * 0.6)) * 0.62;
            float wave = fract(r / 2.4 + Time * 1.3 + n * 0.6);
            float lit = smoothstep(0.72, 0.78, wave) * (1. - smoothstep(0.92, 1., wave));
            float cell = fract(sin(dot(floor(vQ), vec2(12.9, 78.2))) * 43758.5);
            a = lit * (0.35 + 0.65 * cell) * smoothstep(3.6, 2.2, r) * smoothstep(0.2, 1., r) * Life * Alpha * 0.85;
            c = mix(BODY, WHT, smoothstep(0.82, 0.9, wave));
        } else if (kind == 27) {                                       // the trail: twisted bands, white at the head
            float u = 1. - vH, tw = fract(ux * 2. + u * 4. - Time * 6.);
            float n = fbm4(vec3(vDir * 0.95, u * 8. - Time * 10.)) * 0.62;
            float d = u * 1.1 + (1. - abs(tw - 0.5) * 2.) * 0.35 + n * 0.5 - 0.55;
            a = smoothstep(0., 0.05, d) * Alpha * 0.85;
            c = mix(c, BODY, smoothstep(0.2, 0.24, d)); c = mix(c, WHT, smoothstep(0.5, 0.54, d));
        } else if (kind == 28) {                                       // a ring on the ground (RingR, W; Smoke 1 = dust, 0 = light)
            if (Smoke > 0.5 && GlowPass > 0.5) discard;
            float r = length(vQ), n = fbm4(vec3(vQ * 0.9, Time * 2.)) * 0.62;
            float d = 1. - abs(r - RingR) / max(W, 0.01) + n * 0.5;
            a = smoothstep(0., 0.08, d) * Alpha;
            vec3 dust = mix(vec3(0.62, 0.5, 0.36), vec3(0.86, 0.78, 0.62), smoothstep(0.45, 0.5, d));
            c = mix(mix(BODY, WHT, smoothstep(0.5, 0.55, d)), dust, Smoke);
        } else if (kind == 29) {                                       // the column: tears from the top as it rises (Life = age)
            float n = fbm4(vec3(vDir * 1.27 + vec2(Time * 0.37, 0.), vH * 3. - Time * 4.)) * 0.62;
            float d = 0.75 - vH * 0.55 + n * 0.7 - Life * 1.1;
            float fw = clamp(fwidth(d), 1e-4, 0.08);
            a = smoothstep(0., 1.25 * fw, d) * Alpha * 0.92;
            c = mix(c, BODY, smoothstep(0.1, 0.13, d)); c = mix(c, WHT, smoothstep(0.32, 0.35, d));
        } else if (kind == 36) {                                       // the ball: light body, veins of plasma
            float ndv = facing();
            float vein = 1. - abs(fbm4(vO * 2.6 + vec3(0., Time * 1.5, Time)) * 0.62);
            float heat = ndv * 0.9 + pow(vein, 6.) * 0.5;
            c = mix(c, BODY, smoothstep(0.32, 0.36, heat)); c = mix(c, WHT, smoothstep(0.7, 0.74, heat));
            a = Alpha * (0.75 + 0.25 * ndv);
        } else if (kind == 37) {                                       // its halo with rays (view space)
            vec3 Nv = normalize(vNv); float ang = atan(Nv.y, Nv.x), g = pow(f, 1.6);
            float rays = pow(abs(sin(ang * 5. + Time * 0.9)) * abs(sin(ang * 3. - Time * 1.3)), 3.);
            a = (g * 0.45 + rays * g * 0.5) * Alpha * 0.6;
            c = mix(BODY, WHT, g * 0.6);
        } else {                                                       // the smoke: three bands of light, torn as it ages (Life)
            if (GlowPass > 0.5) discard;
            float n = fbm4(vO * 1.3 + vec3(0., -Time * 0.7, Time * 0.2)) * 0.62;
            float d = 0.3 + n * 1.5 - Life;
            float fw = clamp(fwidth(d), 1e-4, 0.08);
            a = smoothstep(0., 1.25 * fw, d) * Alpha * 0.8;
            float l = dot(N, normalize(vec3(-0.45, 0.8, -0.35)));
            c = vec3(0.52, 0.46, 0.4); c = mix(c, vec3(0.72, 0.66, 0.56), step(0., l)); c = mix(c, vec3(0.9, 0.86, 0.76), step(0.55, l));
        }
        if (a < 0.01) discard;
        emit(c * a, a);
        return;
    }
    if (kind == 13 || kind == 14) {                                    // Sasuke's Katon (RingR = the ground's height, camera-relative)
        if (-vV.y < RingR) discard;
        float fz = kind == 13 ? facing() : f, edge = 1. - fz;
        float n = fbm3(vO * (kind == 13 ? 3.2 : 1.) + vec3(0., -Time * (Smoke > 0.5 ? 0.25 : 1.3), 0.) + Seed * 1.7);
        float dens, heat;
        if (kind == 13) {
            dens = 0.62 + n * 0.9 - smoothstep(0.35, 1., edge) * 0.55 - vD * 0.55 - Thresh;   // the outline and the tail tear into tongues
            heat = Life * (0.55 + n * 0.55 + fz * fz * 0.5 - vD * 0.75);                       // seen face on: the white core
        } else {
            dens = 0.72 + n * 0.7 - smoothstep(0.45, 1., vH) * 0.9 - Thresh;
            heat = Life * (0.95 - vH * 0.7 + n * 0.4);
        }
        float aa = max(fwidth(dens), 1e-3), m = smoothstep(-aa, aa, dens);
        if (m < 0.003) discard;
        vec3 col = katonRamp(heat);
        if (Smoke > 0.5) {
            float lit = 0.5 + N.y * 0.4 + n * 0.5, b = lit > 0.62 ? 1. : lit > 0.4 ? 0.72 : 0.5;   // smoke lit in 3 bands
            col = mix(col * 0.95, vec3(0.21, 0.18, 0.18) * b * 1.2, smoothstep(0., 0.3, 1. - heat * 2.2));
            float a = m * Alpha * mix(1., 0.62, smoothstep(0.3, 0., heat));
            emit(col * a, a);
        } else {
            float a = m * Alpha * mix(0.75, 1., edge);
            emit(col * (0.85 + 0.35 * smoothstep(0.75, 1., heat)) * a, a * 0.85);
        }
        return;
    }
    if (kind == 0) {                                                   // blast / smoke
        vec3 q = vO * 3. + vec3(0., -Time * (Smoke > 0.5 ? 0.22 : 1.1), 0.) + Seed;
        float w = fbm3(q * 0.8 + 7.) * 0.8; float fire = fbm4(q + vec3(w, 0., -w)) * 0.5 + 0.5;
        float dens = fire + (Smoke > 0.5 ? 0.12 : 0.4) * smoothstep(0.2, 0.9, rim) + vD * 2.2;
        float th = mix(0.2, 1.08, pow(Life, 1.25));
        float aa = max(fwidth(dens), 1e-3), m = smoothstep(th - aa, th + aa, dens);
        if (m < 0.003) discard;
        if (Smoke > 0.5) {
            float lit = dot(N, normalize(LightDir)) * 0.5 + 0.5 + (fire - 0.5) * 0.6;
            float band = lit > 0.62 ? 1. : lit > 0.38 ? 0.74 : 0.52;                  // light in 3 bands
            vec3 col = Color * band * mix(0.62, 1., smoothstep(th, th + 0.1, dens));   // darker rim
            float a = m * 0.85 * (1. - smoothstep(0.8, 1., Life)) * mix(1., 1. - smoothstep(-0.05, 0.55, vO.y + (fire - 0.5) * 0.5), Skirt) * Alpha;
            if (a < 0.003) discard;
            emit(col * a, a);
        } else {
            float heat = clamp(1.15 - Life * 1.25 + (fire - 0.5) * 1.3 + 0.3 * f, 0., 1.);
            vec3 b = bright(Color);
            vec3 col = mix(Color * 0.5, Color, smoothstep(0.05, 0.4, heat)); col = mix(col, mix(b, vec3(1.), 0.55), smoothstep(0.45, 0.95, heat));
            float a = m * mix(0.3, 1., pow(rim, 1.1)) * Alpha;
            emit(col * a * (0.8 + 1.1 * heat), a * 0.6);
        }
    } else if (kind == 1) {                                            // Genki core: light ball, white middle, no dark outline
        float fz = facing();
        float a = Time * 0.35; vec3 o = vO; o.xz = mat2(cos(a), -sin(a), sin(a), cos(a)) * o.xz;
        vec3 q = o * 2.6 + vec3(0., -Time * 0.25, 0.);
        float w = fbm3(q * 0.9 + 4.); float pl = fbm4(q + vec3(w, -w, w) * 1.2) * 0.5 + 0.5;
        float veins = pow(1. - abs(gn(q * 2.2 + w * 2.)), 9.);
        float k = fz + (pl - 0.5) * 0.25;
        vec3 edge = vec3(0.1, 0.48, 0.95), body = vec3(0.3, 0.74, 1.0), wht = vec3(0.92, 0.99, 1.);
        vec3 col = mix(edge, body, smoothstep(0.0, 0.5, k)) * 0.78; col = mix(col, wht, smoothstep(0.72, 1.02, k) * 0.9);
        col = mix(col, wht, veins * 0.35 * (1. - fz));
        emit(col * (1. + 0.25 * Pulse) * Alpha, Alpha);
    } else if (kind == 2 || kind == 8) {                               // halo with rays (Genki blue, sun orange)
        vec3 Nv = normalize(vNv); float ang = atan(Nv.y, Nv.x);         // rays round the screen, as on the pages (view space)
        float rays, g; vec3 col; float al;
        if (kind == 2) {
            rays = pow(gn(vec3(cos(ang) * 9., sin(ang) * 9., Time * 0.6)) * 0.5 + 0.5, 2.5) + 0.5 * pow(gn(vec3(cos(ang) * 23., sin(ang) * 23., Time * 0.9 + 3.)) * 0.5 + 0.5, 3.);
            g = pow(smoothstep(0.0, 0.78, f), 1.8) * (0.5 + 0.9 * rays);
            col = mix(vec3(0.15, 0.6, 1.0), vec3(0.6, 0.9, 1.), g * g); al = g * Alpha * 0.5;
        } else {
            rays = pow(gn(vec3(cos(ang) * 8., sin(ang) * 8., Time * 0.5)) * 0.5 + 0.5, 2.5) + 0.5 * pow(gn(vec3(cos(ang) * 21., sin(ang) * 21., Time * 0.8 + 3.)) * 0.5 + 0.5, 3.);
            g = pow(smoothstep(0.0, 0.8, f), 1.7) * (0.55 + 0.9 * rays);
            col = mix(vec3(1.0, 0.22, 0.03), vec3(1.0, 0.7, 0.3), g * g); al = g * Alpha * 0.75;
        }
        if (al < 0.002) discard;
        emit(col * al, al * 0.1);
    } else if (kind == 3) {                                            // ki beam
        vec3 q = vec3(cos(vQ.x) * 1.6, sin(vQ.x) * 1.6, vQ.y * 1.1 - Flow * 1.4);
        float fire = fbm4(q + fbm3(q * 0.7 + 5.) * 0.8) * 0.5 + 0.5;
        float dens = fire + 0.55 * f + 0.45 * vD - 0.08;
        float tail = smoothstep(Tail - 0.4, Tail + 0.6, vU);            // the end of the beam leaves the hand
        dens -= (1. - tail) * 1.2;
        float aa = max(fwidth(dens), 1e-3), m = smoothstep(0.55 - aa, 0.55 + aa, dens);
        if (m < 0.003) discard;
        float heat = clamp(pow(f, 2.) * 1.1 + (fire - 0.5) * 0.9, 0., 1.);
        vec3 b = bright(Color);
        vec3 col = mix(Color * 0.6, Color, smoothstep(0.05, 0.35, heat)); col = mix(col, mix(b, vec3(1.), 0.5), smoothstep(0.55, 0.95, heat));
        float a = m * mix(0.45, 1., f) * Alpha;
        emit(col * a * (0.55 + 0.55 * heat), a * 0.7);
    } else if (kind == 4) {                                            // dust ring running over the ground
        vec2 p = (vUv * 2. - 1.) * RingMax; float r = length(p); vec2 dir = p / max(r, 1e-3);
        float n = fbm3(vec3(dir * 2.2 + Seed, r * 0.55 - Life * 2.5)) * 0.5 + 0.5, n2 = gn(vec3(p * 1.6, Life * 3. + Seed)) * 0.5 + 0.5;
        float w = 0.45 + 1.1 * Life, band = (r - RingR) / w;
        float dens = exp(-band * band * 2.) * (0.55 + 0.9 * n) + 0.3 * smoothstep(0.2, 1., r / max(RingR, 0.01)) * step(r, RingR) * (1. - Life) * n2;
        dens *= 1. - smoothstep(RingMax * 0.82, RingMax, r);
        float a = clamp(dens, 0., 1.) * pow(1. - Life, 1.3) * 0.85 * Alpha; if (a < 0.003) discard;
        vec3 col = mix(Dust, Color, smoothstep(0.4, 1., -band) * (1. - Life));
        if (GlowPass > 0.5) discard;
        emit(col * a, a);
    } else if (kind == 5) {                                            // aura shell (Style 1: the remake, see souls_ki.vsh)
        float face = f, cm = min(Comet, 1.);
        float c = dot(vO, TailDir), hU = c * 0.5 + 0.5, hN = 1. - hU;
        vec3 q = vec3(vO.x * 2.3, c * 1.7 * (1. + 0.6 * Comet) - Phase * 1.35, vO.z * 2.3) + Seed * 3.;
        float warp = fbm3(q * 0.8 + 11.) * 0.9; float big = fbm4(q + vec3(warp, 0., -warp));
        float fine = gn(q * (3.3 + 1.6 * Flicker) + vec3(0., -Phase * (1.9 + 1.5 * Flicker), 0.));
        float fire = (mix(0.68, 0.5, Flicker) * big + mix(0.32, 0.5, Flicker) * fine) * 0.5 + 0.5;
        float lagF = gn(vec3(vO.x * 2.2, 0.37, vO.z * 2.2) + Seed) * 5.0 + gn(vec3(vO.x * 4.1, 1.9, vO.z * 4.1)) * 1.2;
        fire += 0.12 * pow(0.5 + 0.5 * sin(c * 7.5 - Time * 9. + lagF), 6.) * Style;
        float hb = mix(hU, 1. - hN, cm);                               // in flight "low" is the nose
        float dens = fire + 0.42 * smoothstep(0.25, 0.85, rim) + 0.6 * clamp(vD * 1.6, 0., 1.) + 0.18 * (1. - smoothstep(0., 0.3, hb)) - 0.22 * hb * hb
                   + 0.07 * Pulse + 0.08 * Burst;
        float front = Growth * 1.4; dens -= 0.7 * smoothstep(front - 0.3, front, vH) * (1. - Style);
        float aa = max(fwidth(dens), 1e-3), flame = smoothstep(Thresh - aa, Thresh + aa, dens), edge = 1. - smoothstep(Thresh, Thresh + 0.09, dens);
        float heat = clamp(0.25 + 1.2 * (fire - 0.5) + 0.45 * face - 0.3 * hb + 0.35 * clamp(vD, 0., 1.) - 0.25 * edge + 0.1 * Pulse, 0., 1.);
        vec3 b = bright(Color);
        vec3 hot = mix(b, vec3(1.), 0.42 - 0.24 * Style);
        vec3 col; float a;
        if (Style < 0.5) {
            col = mix(Color * 0.55, Color, smoothstep(0.08, 0.45, heat)); col = mix(col, hot, smoothstep(0.5, 0.95, heat));
            a = flame * mix(0.10, 1.0, pow(rim, 1.3));
        } else {
            // anime: 3 hard bands, denser color (less white, more saturated), an outline a few pixels wide on the
            // silhouette only (holes inside get no line: no thin neon strings), Color2 = the outline's color
            float ah = max(fwidth(heat), 1e-3);
            float b1 = smoothstep(0.34 - ah, 0.34 + ah, heat), b2 = smoothstep(0.66 - ah, 0.66 + ah, heat);
            col = mix(mix(Color * 0.8, b * 0.95, b1), hot, b2 * 0.65);
            float lum = dot(col, vec3(0.299, 0.587, 0.114));
            col = max(mix(vec3(lum), col, 1.6), 0.);
            float ol = (1. - smoothstep(0., Outline * aa, dens - Thresh)) * flame * smoothstep(0.45, 0.8, rim);
            col = mix(col, Color2, ol);
            a = flame * mix(0.23 + 0.15 * cm, 0.97, pow(rim, 1.15 - 0.6 * cm));
            a = max(a, ol * 0.95);
        }
        a = max(a, 0.22 * flame * clamp(vD * 2., 0., 1.)); a = max(a, 0.05 * Growth);
        float lo = mix(smoothstep(0., 0.08, hU), smoothstep(0., 0.02, hN), cm);
        a *= lo * (1. - 0.55 * smoothstep(0.82, 1., hU) * (1. - cm)) * Alpha;
        a *= smoothstep(0., 0.15, Growth);                             // off is really off (no thin sliver before the burst)
        if (a < 0.003) discard;
        emit(col * a * (0.75 + 0.9 * heat) * (1. - 0.18 * Style), a * mix(0.55, 0.55, Style));
    } else if (kind == 85) {                                           // Itadori's cursed energy on the fists (forja/itadori-kit shinjuku.js CURSED_F)
        // the Dragon Ball shell (same vertex), but denser, blue inside and a BLACK edge on the flame's outer outline only
        float face = f;
        vec3 q = vec3(vO.x * 2.3, vO.y * 1.7 - Phase * 1.35, vO.z * 2.3) + Seed * 3.;
        float warp = fbm3(q * 0.8 + 11.) * 0.9; float big = fbm4(q + vec3(warp, 0., -warp)); float fine = gn(q * 3.3 + vec3(0., -Phase * 1.9, 0.));
        float fire = (0.88 * big + 0.12 * fine) * 0.5 + 0.5;
        float dens = fire + 0.5 * smoothstep(0.2, 0.8, rim) + 0.6 * clamp(vD * 1.6, 0., 1.) + 0.22 * (1. - smoothstep(0., 0.3, vH)) - 0.22 * vH * vH;
        float front = Growth * 1.4; dens -= 0.7 * smoothstep(front - 0.3, front, vH);
        float aa = max(fwidth(dens), 1e-3);
        float flame = smoothstep(Thresh - aa, Thresh + aa, dens);
        float band = (1. - smoothstep(Thresh + 0.03, Thresh + 0.17, dens)) * smoothstep(0.08, 0.35, rim);
        float heat = clamp(0.2 + 1.3 * (fire - 0.5) + 0.5 * face - 0.3 * vH + 0.35 * clamp(vD, 0., 1.), 0., 1.);
        vec3 col = mix(vec3(0.03, 0.12, 0.7), vec3(0.15, 0.45, 1.) * 1.9, smoothstep(0.1, 0.5, heat));
        col = mix(col, vec3(0.75, 0.9, 1.) * 1.7, smoothstep(0.65, 1., heat) * 0.7);
        col = mix(col, vec3(0.01, 0.01, 0.03), band);
        float a = flame * mix(0.5, 1.0, pow(rim, 0.8)); a = max(a, band * flame);
        a *= smoothstep(0., 0.08, vH) * (1. - 0.5 * smoothstep(0.85, 1., vH)) * Alpha;
        if (a < 0.003) discard;
        emit(col * a, a);
    } else if (kind == 86) {                                           // Babidi's mark: the ink aura (AURA_F; Thresh = uThresh, Alpha = uAlpha)
        vec3 Nv = normalize(vN), Vv = normalize(vV); float rimA = 1. - abs(dot(Nv, Vv)); float tq = floor(Time * 12.) / 12.;
        vec3 q = vec3(vO.x * 2.2, vO.y * 1.6 - tq * 1.35, vO.z * 2.2) + Seed * 3.;
        float w = fbm3(q * 0.8 + 7.) * 0.8; float n = fbm4(q + vec3(w, 0., -w)) * 0.5 + 0.5;
        float dens = n + 0.55 * smoothstep(0.15, 0.85, rimA) + 0.5 * vD + 0.12 * (1. - smoothstep(0., 0.35, vH)) - 0.22 * vH * vH;
        float d = dens - Thresh; if (d < 0.) discard;
        float fw = max(fwidth(d), 1e-3), edge = 1. - smoothstep(0., fw * 2.5, d);
        float tone = step(0.52, fbm3(q * 1.6 + 3.) * 0.5 + 0.5 + 0.25 * vH);
        float a = mix(0.8, 0.97, pow(rimA, 0.85)); a = max(a, edge * 0.95); a = max(a, 0.75 * vD);
        a *= smoothstep(0., 0.1, vH) * Alpha; if (a < 0.01) discard;
        vec3 c = inkCol(tone, edge);
        emit(c * a, a);
    } else if (kind == 87) {                                           // Babidi's mark: the ink pool under the feet (Growth = uGrow, Thresh = uThresh)
        vec2 p = (vUv * 2. - 1.) * 2.2; float r = length(p), ang = atan(p.y, p.x); float tq = floor(Time * 12.) / 12.;
        float n = fbm3(vec3(cos(ang) * 1.4, sin(ang) * 1.4, tq * 0.5 + Seed)) * 0.5 + 0.5;
        float fg = pow(clamp(gn(vec3(cos(ang) * 3.2, sin(ang) * 3.2, tq * 0.35 + Seed + 5.)), 0., 1.), 2.);
        float R = Growth * (0.5 + 0.45 * n + 0.8 * fg);
        float d = (R - r) - Thresh * 1.2 + fbm3(vec3(p * 2., tq * 0.7)) * 0.12; if (d < 0.) discard;
        float fw = max(fwidth(d), 1e-3), edge = 1. - smoothstep(0., fw * 2.2, d);
        float tone = step(0.5, fbm3(vec3(p * 1.5, tq * 0.4 + 9.)) * 0.5 + 0.5);
        float a = 0.9 * Alpha;
        emit(inkCol(tone, edge) * a, a);
    } else if (kind == 88) {                                           // Babidi's mark: the ink wave on the ground (WAVE_F; Life = uAge s, W = uScale)
        vec2 p = (vUv * 2. - 1.) * 10.; float r = length(p), ang = atan(p.y, p.x);
        float e = 1. - pow(1. - clamp(Life / 0.85, 0., 1.), 3.); float R = e * 9. * W;
        float n = gn(vec3(cos(ang) * 2.6, sin(ang) * 2.6, Seed)) * 0.5 + 0.5, n2 = fbm3(vec3(p * 0.9, Seed + 3.)) * 0.5 + 0.5;
        float front = R * (0.86 + 0.24 * n); if (r > front) discard;
        float wd = 0.35 + 1.3 * e * W, v = 1. - (front - r) / wd;
        float d = v + (n2 - 0.5) * 0.7 - Life * 0.6 - 0.12; if (d < 0.) discard;
        float fw = max(fwidth(d), 1e-3), edge = 1. - smoothstep(0., fw * 2., d), lip = smoothstep(front - 0.1 - 0.06 * W, front, r) * (1. - clamp(Life / 1.2, 0., 1.));
        float a = 0.92 * Alpha;
        emit(inkCol(step(0.55, n2), max(edge * 0.8, lip)) * a, a);
    } else if (kind == 70) {                                           // the aura's light leaking over the ground (forja/auras-db-v2 GROUND_F)
        vec2 p = (vUv - 0.5) * 8.; float r = length(p), ang = atan(p.y, p.x);
        vec2 dv = vec2(cos(ang), sin(ang));
        float streak = gn(vec3(dv * 7. + 3., r * 0.45 - Phase * 0.9 - Time * 2.6)) * 0.5 + 0.5;
        streak = smoothstep(0.66, 0.92, streak) * smoothstep(0.45, 0.9, r) * (1. - smoothstep(1.2, 3.3, r));
        float jet = smoothstep(0.5, 0.85, gn(vec3(dv * 2.6 + 7., Time * 3.2)) * 0.5 + 0.5);
        streak *= 0.35 + 1.9 * jet;
        float pool = exp(-r * r * 1.6) * (0.75 + 0.25 * gn(vec3(p * 2., Time * 3.5)));
        float rr = (1. - pow(1. - RingR, 3.)) * 3.9;
        float ring = exp(-pow((r - rr) * 5., 2.)) * (1. - RingR) * (0.6 + 0.4 * (gn(vec3(dv * 3., Time)) * 0.5 + 0.5));
        float a = (pool * 0.55 + streak * 0.45 + ring * 0.9) * Growth * Alpha;
        if (a < 0.003) discard;
        vec3 c = mix(Color, vec3(1.), 0.25 + 0.35 * ring);
        emit(c * a, a * 0.25);
    } else if (kind == 71) {                                           // the aura's birth shockwave: a rim that flies out and fades
        float band = smoothstep(0.55, 0.95, rim) * (0.7 + 0.6 * vD);
        float a = band * Alpha; if (a < 0.003) discard;
        vec3 c = mix(Color, vec3(1.), 0.3 + 0.4 * band);
        emit(c * a, a * 0.5);
    } else if (kind == 6) {                                            // hit flash: a fresnel shell, one per hit
        float n = fbm3(vO * 2.5 + Seed) * 0.5 + 0.5;
        float core = pow(f, 3.) * (0.6 + 0.8 * n); vec3 c = mix(Color, vec3(1.), core); float a = (core * 0.9 + 0.15 * pow(1. - f, 2.)) * Alpha;
        if (a < 0.003) discard;
        emit(c * a * 1.6, a * 0.2);
    } else if (kind == 7) {                                            // the Supernova's red sun
        float fz = facing();
        float a = Time * 0.3; vec3 o = vO; o.xz = mat2(cos(a), -sin(a), sin(a), cos(a)) * o.xz;
        vec3 q = o * 2.4 + vec3(0., -Time * 0.35, 0.);
        float w = fbm3(q * 0.9 + 2.); float pl = fbm4(q + vec3(w, -w, w) * 1.4) * 0.5 + 0.5;
        float cells = pow(1. - abs(gn(q * 2.6 + w * 2.)), 6.);
        float k = fz * 0.75 + (pl - 0.5) * 0.7;
        vec3 deep = vec3(0.32, 0.02, 0.0), mid = vec3(0.95, 0.2, 0.02), hi = vec3(1.0, 0.58, 0.12), wht = vec3(1., 0.9, 0.62);
        vec3 col = mix(deep, mid, smoothstep(0.05, 0.45, k)); col = mix(col, hi, smoothstep(0.45, 0.8, k)); col = mix(col, wht, smoothstep(0.82, 1.05, k + cells * 0.25));
        float aa = fwidth(fz) * 1.5, line = 1. - smoothstep(0.1 - aa, 0.1 + aa, fz);
        col = mix(col, vec3(0.12, 0.0, 0.0), line);
        emit(col * (0.9 + 0.3 * Pulse) * Alpha, Alpha);
    } else if (kind == 9) {                                            // Freeza's saw: 18 slanted teeth
        vec2 p = vUv * 2. - 1.; float r = length(p), a = atan(p.y, p.x) - Rot;
        float u = fract(a / 6.2831853 * 18.);
        float edgeR = 0.78 + 0.15 * u;
        float aa = fwidth(r) * 1.5, body = 1. - smoothstep(edgeR - aa, edgeR + aa, r);
        float spin = fbm3(vec3(cos(a) * r * 3., sin(a) * r * 3., Time * 0.5)) * 0.5 + 0.5;
        float streak = smoothstep(0.5, 0.85, gn(vec3(r * 16., a * 1.5, 1.)) * 0.5 + 0.5);
        float rimD = smoothstep(edgeR - 0.14, edgeR - 0.02, r) * body;
        float hub = (1. - smoothstep(0.14, 0.18, r)) + (1. - smoothstep(0., 0.025, abs(r - 0.42))) * 0.7;
        vec3 b = bright(Color);
        vec3 col = mix(Color * 0.45, Color, spin); col = mix(col, mix(b, vec3(1.), 0.78), clamp(rimD + hub + streak * 0.35, 0., 1.));
        float al = body * (0.3 + 0.7 * clamp(rimD + hub + spin * 0.45 + streak * 0.3, 0., 1.)) * Alpha * (1. - smoothstep(0.95, 1., r));
        if (al < 0.003) discard;
        emit(col * al * 1.15, al * 0.6);
    } else if (kind == 10) {                                           // Kienzan: a thin blade with small saw teeth and rings of ki
        vec2 p = vUv * 2. - 1.; float r = length(p), a = atan(p.y, p.x) - Rot;
        float u = fract(a / 6.2831853 * Teeth), edgeR = 0.86 + 0.1 * pow(u, 1.6);
        float aa = fwidth(r) * 1.5, body = 1. - smoothstep(edgeR - aa, edgeR + aa, r);
        float swirl = fbm3(vec3(r * 9., a * 2.2 + Time * 0.6, Time * 0.4)) * 0.5 + 0.5;
        float rings = smoothstep(0.55, 0.95, sin(r * 38. - Time * 14. + swirl * 4.) * 0.5 + 0.5) * smoothstep(0.2, 0.5, r);
        float rimD = smoothstep(edgeR - 0.1, edgeR - 0.015, r) * body;
        float hub = 1. - smoothstep(0.07, 0.11, r);
        vec3 b = bright(Color);
        vec3 col = mix(Color * 0.55, Color, swirl); col = mix(col, mix(b, vec3(1.), 0.8), clamp(rimD * 1.2 + hub + rings * 0.4, 0., 1.));
        float al = body * clamp(0.12 + rimD + hub + rings * 0.35 + swirl * 0.18, 0., 1.) * Alpha;
        if (al < 0.003) discard;
        emit(col * al * 1.1, al * 0.6);
    } else if (kind == 17) {                                           // flight boost shell (voo.html): flames running back along it, torn back edge
        float s = vH; vec2 cs = vDir;
        float flow = fbm4(vec3(cs * 1.8, s * 3.2 - Time * 7.) + Seed);
        float streak = fbm3(vec3(cs * 7., s * .7 - Time * 4.) + Seed * 2.);
        float fres = pow(1. - f, 1.6);
        float tail = 1. - smoothstep(.55, 1., s + flow * .35 + (streak * .5 + .5) * .2);
        float nose = smoothstep(.03, .2, s);
        float a = (fres * .7 + smoothstep(.15, .6, streak) * .4 + smoothstep(.25, .75, flow) * .15) * tail * nose * Alpha;
        if (a < 0.003) discard;
        vec3 col = mix(Color, vec3(1.), .45 + fres * .4);
        emit(col * a * .9, a * .45);
    } else if (kind == 18) {                                           // flight ki ring (voo.html): one spiky ring blowing out
        vec2 p = vUv * 2. - 1.; float r = length(p); float ang = atan(p.y, p.x); vec2 cs = vec2(cos(ang), sin(ang));
        float spikes = pow(abs(gn(vec3(cs * 5., Seed))), .6) * .5 + fbm3(vec3(cs * 2.2, Seed + Life * 2.)) * .35;
        float outer = .72 + spikes * .32, inner = .5 + spikes * .15 + Life * .25;
        float band = smoothstep(inner - .12, inner, r) * (1. - smoothstep(outer - .03, outer + .02, r));
        float swirl = fbm3(vec3(cs * 4., r * 6. - Life * 5.) + Seed) * .5 + .5;
        float a = band * (.55 + .6 * swirl) * pow(1. - Life, 1.3) * Alpha; if (a < 0.003) discard;
        vec3 col = mix(Color, vec3(1.), .55 + .35 * swirl);
        emit(col * a * 1.6, a * .7);
    } else if (kind == 11) {                                           // Makankosappo: two spirals, yellow and pink, each with its own living thickness
        if (vU < Tail) discard;
        float s = atan(vDir.y, vDir.x) / 6.2832 + vU * Pitch - Time * 5.5;
        float w1 = 0.34 + 0.12 * gn(vec3(vU * 0.8, Time * 3.1, 1.7)), w2 = 0.3 + 0.12 * gn(vec3(vU * 0.9 + 4., Time * 2.6, 7.3));
        float c1, c2; float m1 = spiralBand(s, w1, c1), m2 = spiralBand(s + 0.5 + 0.04 * gn(vec3(vU * 1.3, Time * 4., 3.)), w2, c2);
        float tipFade = smoothstep(0., 0.4, Len - vU);
        float m = max(m1, m2) * tipFade * Alpha; if (m < 0.01) discard;
        vec3 col = m1 >= m2 ? mix(Color, vec3(1.), c1 * 0.75) : mix(Color2, vec3(1., 0.93, 0.97), c2 * 0.6);
        col *= 0.7 + 0.45 * f;
        emit(col * m, m);
    } else if (kind == 12) {                                           // wind: one shell streaked with speed lines
        float s = atan(vDir.y, vDir.x) + vH * Twist;
        float n = gn(vec3(cos(s) * 5.5, sin(s) * 5.5, vH * 2.6 - Flow)) * 0.6 + gn(vec3(cos(s) * 13., sin(s) * 13., vH * 5. - Flow * 1.7)) * 0.4;
        float st = smoothstep(0.18, 0.5, n);
        float ends = smoothstep(0., 0.12, vH) * (1. - smoothstep(0.82, 1., vH));
        float a = st * ends * Alpha * mix(1., 0.55, f); if (a < 0.004) discard;
        vec3 col = mix(Color, vec3(1.), smoothstep(0.45, 0.8, n));
        emit(col * a, a * 0.8);
    } else if (kind == 30) {                                           // Rasengan: glass core, the swirl seen through it (Rot = spin)
        float fz = facing();
        vec3 o = vO; o.xz = mat2(cos(Rot), -sin(Rot), sin(Rot), cos(Rot)) * o.xz;
        float w = fbm3(o * 2.2 + vec3(0., Time * 0.6, 0.)), ang = atan(o.z, o.x);
        float l1 = pow(1. - abs(sin(ang * 3. + o.y * 7. + w * 3.)), 7.), l2 = pow(1. - abs(sin(ang * 5. - o.y * 4. + w * 5. + 1.7)), 9.) * 0.6;
        vec3 rimC = vec3(0.03, 0.26, 0.92), body = vec3(0.22, 0.66, 1.), wh = vec3(0.93, 0.98, 1.);
        vec3 col = mix(rimC, body, smoothstep(0., 0.55, fz)); col = mix(col, wh, smoothstep(0.72, 1.02, fz + (l1 + l2) * 0.3));
        col += wh * (l1 + l2) * 0.45 * (1. - smoothstep(0.4, 0.95, fz));
        float al = mix(1., 0.62, smoothstep(0.3, 0.9, fz)) * Alpha; if (al < 0.003) discard;
        emit(col * al, al);
    } else if (kind == 31) {                                           // Rasengan: three tilted orbits of wind streaks, each streak from the noise
        vec3 o = normalize(vO); float s = 0.;
        for (int i = 0; i < 3; i++) { float fi = float(i);
            vec3 ax = normalize(vec3(sin(fi * 2.1 + 0.3), 1.0 + fi * 0.3, cos(fi * 1.7 + 0.9) * 0.8)); vec3 t1 = normalize(cross(ax, vec3(0.3, 0.1, 1.))), t2 = cross(ax, t1);
            float an = atan(dot(o, t2), dot(o, t1)) - Phase * (1. + fi * 0.37), lat = dot(o, ax);
            float n = gn(vec3(lat * 7. + fi * 5., cos(an) * 1.3, sin(an) * 1.3 + fi * 3.1)) * 0.5 + 0.5;
            s += smoothstep(0.58, 0.8, n) * (1. - smoothstep(0.55, 0.95, abs(lat))); }
        float a = clamp(s, 0., 1.) * (0.35 + 0.65 * pow(rim, 1.2)) * Alpha; if (a < 0.003) discard;
        vec3 col = mix(vec3(0.55, 0.85, 1.), vec3(1.), clamp(s - 0.4, 0., 1.));
        emit(col * a, a * 0.5);
    } else if (kind == 32) {                                           // Rasenshuriken: four saw blades of wind, each its own edge and streaks (Rot = spin)
        vec2 p = vUv * 2. - 1.; float r = length(p), a = atan(p.y, p.x) - Rot;
        float u = fract(a / 6.2831853 * 4.), id = floor(a / 6.2831853 * 4. + 8.);
        float edge = 0.3 + 0.68 * pow(1. - u, 1.35) + 0.07 * gn(vec3(r * 5., u * 4., id * 7.3 + Time * 2.));
        float blade = smoothstep(edge, edge - 0.04, r) * smoothstep(0.16, 0.24, r) * smoothstep(0., 0.05, u);
        float streak = smoothstep(0.35, 0.8, gn(vec3(r * 26., u * 2.5, id * 3.1 + Time * 4.)) * 0.5 + 0.5);
        float blur = smoothstep(1., 0.85, r) * smoothstep(0.15, 0.4, r) * 0.18;
        float hum = exp(-pow((r - 0.98) * 40., 2.)) * 0.5;
        float al = clamp(blade * (0.55 + 0.45 * streak) + blur + hum, 0., 1.) * Alpha; if (al < 0.003) discard;
        vec3 col = mix(vec3(0.55, 0.85, 1.), vec3(1.), blade * streak * 0.8 + smoothstep(0.35, 0.2, r));
        emit(col * al, al * 0.6);
    } else if (kind == 33) {                                           // Kamui: the space turns into a spiral and is swallowed (Size = axis, Rot = spin, Life = how far in)
        vec3 o = normalize(vO); vec3 ax = normalize(Size + vec3(1e-5)); vec3 sx = normalize(cross(ax, abs(ax.y) > 0.9 ? vec3(1., 0., 0.) : vec3(0., 1., 0.))), ux = cross(sx, ax);
        vec2 q = vec2(dot(o, sx), dot(o, ux)); float r = length(q), a = atan(q.y, q.x);
        float arms = sin(a * 4. + log(max(r, 0.03)) * 7. + Rot) * 0.5 + 0.5;
        float n = fbm3(vec3(q * 4., Time * 0.5)) * 0.5 + 0.5;
        float body = smoothstep(0.35, 0.75, arms + (n - 0.5) * 0.6) * (1. - smoothstep(0.92, 1., r));
        float voidc = 1. - smoothstep(0.1 + 0.5 * Life, 0.35 + 0.6 * Life, r);
        vec3 col = mix(Color2, Color, body); col = mix(col, vec3(0.015, 0.01, 0.04), voidc);
        float al = (0.5 * body * smoothstep(0.15, 0.6, r) + 0.95 * voidc) * Alpha * f; if (al < 0.004) discard;
        if (GlowPass > 0.5) { fragColor = vec4(col * al * body * 0.45, 0.); return; }
        fragColor = vec4(col * al, al * 0.85);
    } else if (kind == 34) {                                           // Ninken seal: rings, spokes and writing in dark blood, a stain in the middle (Pulse = it lights up)
        if (GlowPass > 0.5 && Pulse < 0.05) discard;
        vec2 p = vUv * 2. - 1.; float r = length(p);
        float ring = smoothstep(0.035, 0., abs(r - 0.86)) + smoothstep(0.025, 0., abs(r - 0.56)) * 0.8;
        float n = gn(vec3(p * 5., 1.7)) * 0.5 + 0.5;
        float spokes = 0.; for (int i = 0; i < 8; i++) { float ai = float(i) * 0.7854 + 0.2; vec2 d = vec2(cos(ai), sin(ai)); float t = dot(p, d), q2 = abs(dot(p, vec2(-d.y, d.x)));
            float len = 0.62 + 0.2 * fract(sin(float(i) * 12.9898) * 437.5); spokes += smoothstep(0.03, 0.0, q2) * step(0.1, t) * step(t, len); }
        float script = step(0.62, n) * smoothstep(0.62, 0.66, r) * smoothstep(0.84, 0.8, r);
        float blood = smoothstep(0.2, 0., r) * (0.6 + 0.4 * n);
        float m = clamp(ring + spokes * 0.85 + script * 0.7 + blood, 0., 1.) * Alpha; if (m < 0.01) discard;
        vec3 col = mix(vec3(0.32, 0.03, 0.03), vec3(1., 0.35, 0.2), Pulse * (0.6 + 0.4 * sin(Time * 20.)));
        emit(col * m, m * 0.9);
    } else if (kind == 35) {                                           // Gaara's quicksand: a spiral of sand turning into the middle (Rot = spin, Pulse = sinking; Color/Color2/Dust/Size = base/shade/deep/light)
        if (GlowPass > 0.5) discard;
        vec2 p = vUv * 2. - 1.; float r = length(p), a = atan(p.y, p.x);
        float sw = a - Rot + log(max(r, 0.04)) * 2.4;
        float n = fbm3(vec3(cos(sw) * r * 3.2, sin(sw) * r * 3.2, Time * 0.15)) * 0.5 + 0.5;
        float arms = sin(sw * 3. + n * 2.) * 0.5 + 0.5, l = n * 0.65 + arms * 0.35 * smoothstep(1., 0.3, r);
        vec3 col = l > 0.6 ? Color : l > 0.42 ? Color2 : Dust;
        col = mix(col, Dust * 0.55, smoothstep(0.42, 0., r) * (0.45 + 0.4 * Pulse));
        float g = fract(sin(dot(floor((p + vec2(cos(sw), sin(sw)) * 0.02) * 140.), vec2(12.9898, 78.233))) * 43758.5453);
        col = mix(col, Size, step(0.975, g) * 0.3); col *= 0.7;
        float edge = 1. - smoothstep(0.7, 1.0, r + fbm3(vec3(p * 3.4, 2.)) * 0.18);
        float al = edge * Alpha; if (al < 0.003) discard;
        emit(col * al, al);
    } else if (kind == 19) {                                           // combat flight page (forja db-voo-mobs): hit star
        float a = (1. - smoothstep(0., 1., Life)) * (.55 + .45 * smoothstep(.2, 1.4, vD)) * Alpha;
        float core = smoothstep(.9, .2, Life + vD * .15);
        if (a < 0.003) discard;
        vec3 c = mix(Color, vec3(1.), .6 + core * .4);
        emit(c * a, a * .8);
    } else if (kind == 20) {                                           // its dust ring on the ground
        vec2 p = vUv * 2. - 1.; float r = length(p); float ang = atan(p.y, p.x); vec2 cs = vec2(cos(ang), sin(ang));
        float n = fbm4(vec3(cs * 3., r * 4. - Life * 3. + Seed)) * .5 + .5;
        float front = .55 + Life * .45;
        float band = smoothstep(front - .55, front - .1, r) * (1. - smoothstep(front - .05, front + .05 + n * .1, r));
        float a = band * smoothstep(.3, .65, n) * pow(1. - Life, 1.5) * .9 * Alpha;
        if (a < .004 || GlowPass > 0.5) discard;
        vec3 c = mix(vec3(.62, .55, .45), vec3(.95, .92, .86), smoothstep(.5, .9, n));
        emit(c * a, a);
    } else if (kind == 21) {                                           // its ki ball: the core (normal blending there)
        float n = fbm3(vO * 3. + vec3(0., -Time * 6., Seed)) * .5 + .5;
        float core = smoothstep(.45, .95, f + n * .25);
        vec3 c = mix(Color * .85, vec3(1.), core);
        float a = smoothstep(0., .35, f + n * .2) * Alpha;
        if (a < 0.003) discard;
        emit(c * a, a);
    } else if (kind == 22) {                                           // its ki ball: the halo (back faces, 1.9x)
        float n = fbm3(vO * 2.2 + vec3(0., -Time * 5., Seed)) * .5 + .5;
        float a = pow(f, 1.6) * (.35 + .5 * n) * .55 * Alpha;
        if (a < 0.002) discard;
        emit(Color * a, a * .6);
    } else if (kind == 23) {                                           // its beam (Pulse = the page's uK: 1 the body, 0 the halo)
        float n = fbm3(vec3(vUv.y * 60. - Time * 40., vUv.x * 7., Seed)) * .5 + .5;
        float core = smoothstep(.55, .95, f + (n - .5) * .35) * Pulse;
        float a = smoothstep(0., .5, f + (n - .5) * .3) * Alpha * mix(.45, 1., Pulse);
        if (a < 0.003) discard;
        emit(mix(Color, vec3(1.), core) * a, a);
    } else if (kind == 24) {                                           // its crater where someone was slammed
        vec2 p = vUv * 2. - 1.; float r = length(p), n = fbm3(vec3(p * 3.2, Seed)) * .5 + .5, rr = r + (n - .5) * .28;
        float rim = smoothstep(.6, .78, rr) * (1. - smoothstep(.84, 1., rr)), pit = 1. - smoothstep(.5, .72, rr);
        vec3 c = mix(vec3(.16, .13, .1) * (.7 + .5 * rr), vec3(.45, .37, .26), rim);
        float a = max(pit * .9, rim * .95) * (1. - smoothstep(.8, 1., Life)) * Alpha;
        if (a < 0.003 || GlowPass > 0.5) discard;
        emit(c * a, a);
    } else if (kind == 72) {                                           // Clash: the point (CLASH_F): the two colors fighting, a white seam
        // Color = side A (local +z), Color2 = side B, Phase = how far A pushes in (the page's uBias), Pulse = a press
        float f = facing();
        vec3 q = vO * 2.4 + vec3(0., 0., Time * 0.5);
        float w = fbm3(q * 0.9 + 4.); float pl = fbm4(q + vec3(w, -w, w) * 1.3) * 0.5 + 0.5;
        float s = vO.z + (pl - 0.5) * 1.2 + Phase;
        float side = smoothstep(-0.22, 0.22, s);
        float seam = pow(1. - abs(side - 0.5) * 2., 5.);
        float veins = pow(1. - abs(gn(q * 2.6 + w * 2.)), 10.);
        vec3 col = mix(Color2, Color, side);
        float k = f + (pl - 0.5) * 0.3;
        vec3 c = mix(col * 0.55, col, smoothstep(0., 0.45, k));
        c = mix(c, vec3(1.), clamp(smoothstep(0.7, 1.02, k) * 0.9 + seam * 0.5 + veins * 0.3 * (1. - f), 0., 1.));
        emit(c * (0.82 + 0.35 * Pulse) * Alpha, Alpha);
    } else if (kind == 73) {                                           // Clash: its halo with rays (CHALO_F)
        vec3 Nv = normalize(vNv);
        float ang = atan(Nv.y, Nv.x);
        float rays = pow(gn(vec3(cos(ang) * 8., sin(ang) * 8., Time * 1.4)) * 0.5 + 0.5, 2.5) + 0.6 * pow(gn(vec3(cos(ang) * 21., sin(ang) * 21., Time * 2.1 + 3.)) * 0.5 + 0.5, 3.);
        float g = pow(smoothstep(0.0, 0.8, f), 1.7) * (0.45 + 1.0 * rays);
        vec3 col = mix(Color2, Color, smoothstep(-0.5, 0.5, vO.z + Phase)); col = mix(col, vec3(1.), g * g * 0.5);
        float al = g * Alpha * 0.38;
        if (al < 0.002) discard;
        emit(col * al, al * 0.1);
    } else if (kind == 74) {                                           // Clash: the crown tearing into tongues (CROWN_F; Life = 0.62)
        float ang = atan(vO.y, vO.x);
        vec3 q = vec3(cos(ang) * 2.2, sin(ang) * 2.2, length(vO.xy) * 3. - Time * 3.2) + Seed;
        float w = fbm3(q * 0.8 + 7.) * 0.8; float fire = fbm4(q + vec3(w, 0., -w)) * 0.5 + 0.5;
        float dens = fire + 0.4 * smoothstep(0.2, 0.9, rim) + vD * 2.2;
        float th = mix(0.2, 1.08, pow(Life, 1.25));
        float aa = max(fwidth(dens), 1e-3), m = smoothstep(th - aa, th + aa, dens);
        if (m < 0.003) discard;
        float side = smoothstep(-0.6, 0.6, fbm3(vec3(cos(ang) * 1.4, sin(ang) * 1.4, Time * 0.7)) * 1.4 + Phase * 1.5);
        vec3 uc = mix(Color2, Color, side);
        float heat = clamp(1.15 - Life * 1.25 + (fire - 0.5) * 1.3 + 0.3 * f, 0., 1.);
        vec3 b = bright(uc);
        vec3 col = mix(uc * 0.5, uc, smoothstep(0.05, 0.4, heat)); col = mix(col, mix(b, vec3(1.), 0.55), smoothstep(0.45, 0.95, heat));
        float a = m * mix(0.3, 1., pow(rim, 1.1)) * Alpha;
        emit(col * a * (0.45 + 0.75 * heat), a * 0.6);
    } else {
        discard;
    }
}
