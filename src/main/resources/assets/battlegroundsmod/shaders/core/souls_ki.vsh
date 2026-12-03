#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The Dragon Ball kits' 3D effects (client/fx/KiMesh), the approved pages' shaders (forja/goku-kit, freeza-kit,
// vegeta-kit, piccolo-kit, kuririn-kit, kame-kit) carried over line by line. The mesh comes in as a unit shape (sphere,
// open tube with y from 0 to 1, or a flat square in x/z) and is bent here exactly as on the pages; Model places it
// (relative to the camera). Kind says which effect: 0 blast/smoke, 1 Genki core, 2 halo (Genki), 3 beam, 4 dust ring,
// 5 aura shell, 6 hit flash, 7 sun core, 8 sun halo, 9 saw disc, 10 Kienzan disc, 11 Makankosappo spirals, 12 wind,
// 13 Sasuke's Katon shell (forja/sasuke-chidori/katon.js), 14 its wall of fire on the ground, 15 Shikamaru's shadow running
// on the ground, 16 his Xeque-mate's flood of shadow (forja/shikamaru/shika.js; both flat squares), 17 the Dragon Ball flight's
// boost shell and 18 its ki ring (forja voo/voo.html: a cone from the nose back, a flat square), 30 the Rasengan's glass
// core, 31 its shell of wind streaks, 32 the Rasenshuriken's disc of four saw blades (forja/naruto-kit/naruto.js, naruto2.js), 33 Kakashi's Kamui
// vortex (a sphere; Size = the axis), 34 his ninken seal of blood on the ground (flat square; forja/kakashi-kit), 35 Gaara's quicksand (flat
// square; forja/gaara-kit), 40 Inumaki's voice (a cone of ink rings) and 41 the rings that hold the one he stopped
// (forja/inumaki-kit/inumaki.js VOICE_F / BIND_F); 42-45 Nobara's nail sheath, Resonance thorn, Hairpin burst and the ult's
// thread (forja/nobara-kit/nobara.js); 46-50 Miwa's sword arc, the cut that opens on the body, the Simple Domain on the
// ground, its wall of streaks and the Line Cut's trail (forja/miwa-kit/miwa.js), 60-68 Ino (forja/ino-kit/ino.js):
// a box of her spirit's body, a mind thread, the diamond seal, the scrambled mind's spiral, the Shinranshin's cone, a piece
// of the spirit's trail, the Teatro Mental's dome, its sky, a lit solid (the flowers); 70 the aura's light on the ground (flat square) and 71 the aura's birth shockwave (forja/auras-db-v2);
// 25-29 and 36-38 the Mini Genki Dama Senhor Kaioh teaches Goku (mestres/mini-genki.html v3): 25 the spiral of the ground's
// energy rising to the hand (tube), 26 the floor of light waves under it (flat), 27 the guided throw's trail (tube), 28 a ring
// on the ground (flat: the dust closing in, the shock), 29 the column of light (tube), 36 the ball, 37 its halo, 38 the cel smoke;
// 72-74 the Clash de poderes (forja/clash-poderes): 72 the point's bicolor sphere, 73 its halo of rays, 74 its flattened crown;
// 86-88 Babidi's mark (forja/majin-marca): 86 the ink aura, 87 the ink pool under the feet, 88 the ink wave on the ground (flat).
in vec3 Position;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 Model;
uniform float Kind;
uniform float Life;
uniform float Seed;
uniform float Time;
uniform float Flat;
uniform float Len;
uniform float W;
uniform float Flow;
// aura shell
uniform float Phase;
uniform float Growth;
uniform float FlashAmt;
uniform float Tongue;
uniform float Spike;
uniform float SpikeFreq;
uniform float SpikeSharp;
uniform float Crown;
uniform float Up;
uniform vec3 Size;
// wind
uniform float R0;
uniform float R1;
uniform float Flare;
uniform float Bend;
uniform float Pulse;

out vec3 vN;
out vec3 vV;
out vec3 vO;
out float vD;
out float vU;
out vec2 vQ;
out float vH;
out vec2 vUv;
out vec2 vDir;
out vec3 vNv;
out vec4 vC;

vec3 h33(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float gn(vec3 p) {
    vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
    float a = dot(h33(i), f), b = dot(h33(i + vec3(1, 0, 0)), f - vec3(1, 0, 0)), c = dot(h33(i + vec3(0, 1, 0)), f - vec3(0, 1, 0)), d = dot(h33(i + vec3(1, 1, 0)), f - vec3(1, 1, 0));
    float e = dot(h33(i + vec3(0, 0, 1)), f - vec3(0, 0, 1)), g = dot(h33(i + vec3(1, 0, 1)), f - vec3(1, 0, 1)), k = dot(h33(i + vec3(0, 1, 1)), f - vec3(0, 1, 1)), l = dot(h33(i + vec3(1, 1, 1)), f - vec3(1, 1, 1));
    return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6;
}
const mat3 ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float fbm3(vec3 p) { float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * gn(p); p = ROT * p * 2.03; w *= 0.5; } return s; }

// ---- aura shell (the approved "casca"; Style 1 = the 2026-11-14 remake, forja/auras-db-v2) ----
// Style 0 is the shell exactly as before. Style 1 adds: born all at once (no front rising from the feet), Burst (the
// explosion it is born in: thicker tongues and spikes), aggressive crests running along the flames, Pulse (the
// Kamehameha's syllables, the Kaioken's heart), TailDir (where the flames run, in the shell's own space: the sky when
// still, against the velocity in flight), Comet (the tail behind the body in flight), PullPos/PullAmt (flames bent to the
// cupped hands while charging), Blow (the recoil of the release).
uniform float Style;
uniform float Comet;
uniform float PullAmt;
uniform float Burst;
uniform vec3 TailDir;
uniform vec3 PullPos;
uniform vec3 Blow;
float hgt(vec3 p) { return clamp(p.y * 0.5 + 0.5, 0., 1.); }
vec3 egg(vec3 p) { float h = hgt(p), k = 0.9 + 0.28 * pow(1. - h, 1.4) * (1. - min(Comet, 1.)); return vec3(p.x * k, p.y, p.z * k); }
vec3 shape(vec3 p, out float disp) {
    float h = hgt(p); vec3 base = egg(p) * Size;
    vec3 T = TailDir; float cm = min(Comet, 1.);
    float c = dot(p, T), hN = clamp(-c * 0.5 + 0.5, 0., 1.), hU = c * 0.5 + 0.5, tb = clamp(c, 0., 1.);
    float alongS = dot(abs(T), Size);
    float bt = dot(base, T); vec3 perp = base - T * bt;
    base = T * bt + perp * (1. - 0.68 * cm * pow(tb, 1.8));
    base += T * (tb * tb * Comet * 1.7 * alongS + max(-c, 0.) * 0.22 * max(Comet - 1., 0.) * alongS);
    float swell = Growth * Growth * (3. - 2. * Growth); base.xz *= mix(0.35, 1.0, swell) * (1. + 0.1 * Pulse); base.y *= 1. + 0.05 * Pulse;
    float front = Growth * 1.5, lit = mix(1. - smoothstep(front - 0.35, front, h), 1., Style), grow = Growth * Growth * lit;
    vec3 q = vec3(p.x * 1.7, c * 1.25 * (1. + 0.6 * Comet) - Phase, p.z * 1.7) + Seed;
    vec2 w = vec2(fbm3(q * 0.7 + 3.1), fbm3(q * 0.7 + 7.7)) * 0.7;
    float n = fbm3(q + vec3(w.x, 0., w.y)) * 0.5 + 0.5;
    float tongues = smoothstep(0.38, 0.95, n) * (1. + 0.9 * Pulse + 1.6 * Burst);
    float lag = gn(vec3(p.x * 2.2, 0.37, p.z * 2.2) + Seed) * 5.0 + gn(vec3(p.x * 4.1, 1.9, p.z * 4.1)) * 1.2;
    tongues += pow(0.5 + 0.5 * sin(c * 7.5 - Time * 9. + lag), 6.) * Style * (0.35 + 0.65 * n);
    vec3 sq = vec3(p.x * SpikeFreq, c * SpikeFreq * 0.55 - Phase * 1.8, p.z * SpikeFreq) + vec3(Time * 0.83, 0., -Time * 0.61) + Seed * 2.;
    float spikes = pow(min(max(gn(sq) * 0.9 + 0.1 * gn(sq * 2.7 + 5.), 0.) * 1.7, 1.), SpikeSharp) * (1. + 1.4 * FlashAmt + 0.8 * Pulse + 2. * Burst);
    float env = smoothstep(0.02, 0.22, h) * (1. - 0.25 * smoothstep(0.92, 1., h));
    env = mix(env, 0.35 + 0.65 * (1. - smoothstep(0.75, 1., hN)), cm);
    float spikeEnv = smoothstep(0.18, 0.5, h) * (1. - 0.5 * smoothstep(0.85, 1., h));
    spikeEnv = mix(spikeEnv, smoothstep(0.85, 0.35, hN), cm);
    float crown = smoothstep(0.55, 1., hU) * (1. - cm);
    disp = tongues * Tongue * env + spikes * Spike * spikeEnv;
    vec3 out1 = normalize(vec3(p.x, p.y * 0.35, p.z) + 1e-4);
    vec3 dir = normalize(mix(out1, T, clamp(Up * smoothstep(0.1, 0.7, hU) + crown * 0.55, 0., 0.95)));
    vec3 sdir = normalize(mix(out1, T, 0.62 + 0.3 * hU));
    float back = cm * (0.55 + 0.4 * (1. - hN));
    dir = normalize(mix(dir, normalize(out1 * 0.35 + T), back));
    sdir = normalize(mix(sdir, normalize(out1 * 0.25 + T), back));
    vec3 pos = base + (dir * tongues * Tongue * env + sdir * spikes * Spike * spikeEnv) * grow;
    float pt = dot(pos, T); vec3 pp = pos - T * pt;
    pos = T * pt + pp * (1. - 0.38 * crown * crown * (0.4 + 0.6 * tongues));
    pos += T * crown * crown * (0.22 + 0.6 * tongues) * Crown * grow;
    pos.xz += vec2(gn(vec3(0.3, h * 0.6 - Phase * 0.18, 1.7)), gn(vec3(2.1, h * 0.6 - Phase * 0.16, 0.4))) * (0.12 + 0.1 * Style) * h * h * grow;
    vec3 toP = PullPos - pos; float dd = dot(toP, toP);
    pos += toP * min(0.55, PullAmt * exp(-dd * 1.8) * (0.35 + 2.2 * disp)) * grow;
    pos += Blow * (0.25 + 2.4 * disp) * (0.4 + 0.6 * h) * grow;
    disp *= grow; return pos;
}

// ---- Babidi's mark: the ink aura of the moment it burns in (forja/majin-marca AURA_V, line by line; Growth = uGrow,
// Bend = uTear). A single shell, alpha, never added.
vec3 shapeMajin(vec3 p, out float disp) {
    float h = clamp(p.y * 0.5 + 0.5, 0., 1.); float tq = floor(Time * 12.) / 12.;
    float k = 0.9 + 0.3 * pow(1. - h, 1.5); vec3 base = vec3(p.x * 0.66 * k, p.y * 1.25, p.z * 0.56 * k);
    vec3 q = vec3(p.x * 1.6, p.y * 1.15 - tq * 1.05, p.z * 1.6) + Seed;
    float tong = smoothstep(0.3, 0.9, fbm3(q) * 0.5 + 0.5); float env = smoothstep(0.08, 0.5, h);
    disp = tong * env;
    vec3 dir = normalize(mix(normalize(vec3(p.x, 0., p.z) + 1e-4), vec3(0., 1., 0.), 0.5 + 0.4 * h));
    vec3 pos = base + dir * tong * 1.0 * env;
    float crown = smoothstep(0.7, 1., h); pos.y += crown * (0.12 + 0.75 * tong) + Bend * h * 0.6; pos.xz *= 1. - 0.32 * crown;
    return pos * Growth;
}

void main() {
    vec3 P = Position;
    vec3 n = vec3(0., 1., 0.);
    vD = 0.; vU = 0.; vQ = vec2(0.); vH = 0.; vUv = vec2(0.); vDir = vec2(1., 0.); vO = vec3(0.);
    int kind = int(Kind + 0.5);
    if (kind == 0) {                                                   // blast / smoke: the shell that tears into tongues
        n = normalize(Position);
        float d = (fbm3(n * 2.4 + vec3(0., -Time * 0.7, 0.) + Seed) * 0.16 + gn(n * 6.3 + Seed * 2. + vec3(Time * 0.5)) * 0.05) * (0.5 + Life);
        P = n * (1. + d); P.y *= mix(1., 0.72, Flat);
        vO = n; vD = d;
    } else if (kind == 1 || kind == 7) {                               // Genki core / sun core: a softly breathing ball
        n = normalize(Position);
        float b = gn(n * 3.5 + vec3(0., -Time * 0.7, Time * 0.3)) * 0.03 + gn(n * 9. + Time * 1.1) * 0.01;
        P = n * (1. + b); vO = n;
    } else if (kind == 2 || kind == 6 || kind == 8 || kind == 30 || kind == 33) {    // plain spheres (halos, hit flash, the Rasengan's glass core)
        n = normalize(Position); P = Position; vO = n;
    } else if (kind == 3) {                                            // ki beam: one tube, twisted and swollen
        float along = Position.y * Len; vec2 d = normalize(Position.xz + 1e-5); float ang = atan(d.y, d.x);
        float tw = ang + along * 0.45 - Time * 2.2;
        vec3 q = vec3(cos(tw) * 1.3, sin(tw) * 1.3, along * 0.8 - Flow);
        float tg = smoothstep(0.35, 0.95, fbm3(q) * 0.5 + 0.5);
        float prof = mix(0.42, 1., smoothstep(0., 1.6, along)) * (1. + 0.1 * sin(along * 1.3 - Time * 9.));
        float r = W * prof * (1. + 0.4 * tg);
        P = vec3(d.x * r, along, d.y * r); n = vec3(d.x, 0., d.y);
        vU = along; vD = tg; vQ = vec2(tw, along);
    } else if (kind == 31) {                                           // Rasengan: the shell of wind round the core, swelling a little
        n = normalize(Position); P = n * (1. + gn(n * 3. + vec3(Time * 2., 0., -Time * 1.6)) * 0.08); vO = n;
    } else if (kind == 4 || kind == 20 || kind == 24 || kind == 9 || kind == 10 || kind == 15 || kind == 16 || kind == 18 || kind == 32 || kind == 34 || kind == 35 || kind == 46 || kind == 47 || kind == 48 || kind == 50 || kind == 70 || kind == 26 || kind == 28 || kind == 87 || kind == 88) {   // (70: the aura's light on the ground)   // flat square: dust ring, discs, shadows, Rasenshuriken, Miwa's cuts
        P = Position; n = vec3(0., 1., 0.); vUv = Position.xz * 0.5 + 0.5;
        vQ = Position.xz * vec2(length(Model[0].xyz), length(Model[2].xyz));   // in blocks, across and along the square
    } else if (kind == 5 || kind == 85) {                              // aura shell (85: Itadori's cursed energy, same shell)
        vec3 p = normalize(Position); float d0, d1, d2; P = shape(p, d0);
        vec3 t1 = normalize(cross(p, abs(p.y) > 0.99 ? vec3(1, 0, 0) : vec3(0, 1, 0))), t2 = cross(p, t1);
        vec3 Pa = shape(normalize(p + t1 * 0.012), d1), Pb = shape(normalize(p + t2 * 0.012), d2);
        n = normalize(cross(Pa - P, Pb - P));
        if (dot(n, P - vec3(0., P.y, 0.) + vec3(0., 0.001, 0.)) < 0. && hgt(p) > 0.05 && hgt(p) < 0.95) n = -n;
        vO = p; vH = hgt(p); vD = d0;
    } else if (kind == 86) {                                           // Babidi's mark: the ink aura (shapeMajin; normal from two neighbors)
        vec3 p = normalize(Position); float d0, d1, d2; P = shapeMajin(p, d0);
        vec3 t1 = normalize(cross(p, abs(p.y) > 0.99 ? vec3(1, 0, 0) : vec3(0, 1, 0))), t2 = cross(p, t1);
        vec3 Pa = shapeMajin(normalize(p + t1 * 0.012), d1), Pb = shapeMajin(normalize(p + t2 * 0.012), d2);
        n = normalize(cross(Pa - P, Pb - P));
        if (dot(n, vec3(P.x, 0., P.z)) < 0.) n = -n;
        vO = p; vH = p.y * 0.5 + 0.5; vD = d0;
    } else if (kind == 71) {                                           // the aura's birth: one bent shockwave (taller than wide)
        vec3 p = normalize(Position); float k = gn(p * 2.6 + Seed + Time * 3.) * 0.5 + gn(p * 6.1 - Seed) * 0.2;
        P = p * vec3(1., 1.25, 1.) * (1. + 0.22 * k); n = p; vO = p; vD = k;
    } else if (kind == 11) {                                           // Makankosappo: the tube the two spirals ride on
        float along = Position.y * Len; vec2 d = normalize(Position.xz + 1e-5);
        float r = W * (0.55 + 0.45 * smoothstep(0., 0.7, along)) * (1. + 0.06 * sin(along * 5. - Time * 30.));
        P = vec3(d.x * r, along, d.y * r); n = vec3(d.x, 0., d.y); vDir = d; vU = along;
    } else if (kind == 12) {                                           // wind: the gale's cone, the tornado's funnel
        float h = Position.y; vec2 d = normalize(Position.xz + 1e-5);
        float r = mix(R0, R1, pow(h, Flare)) * (1. + 0.1 * sin(h * 11. - Time * 8. + d.x * 3.));
        P = vec3(d.x * r + Bend * h * h, h * Len, d.y * r); n = vec3(d.x, 0., d.y); vDir = d; vH = h;
    } else if (kind == 17) {                                           // flight boost shell: a cone opening back from the nose (tube, y 0..1)
        float s = Position.y; vec2 d = normalize(Position.xz + 1e-5);
        float r = 0.3 + 1.45 * pow(s, 0.6), dr = 0.87 * pow(max(s, 0.02), -0.4) / max(Len, 0.01);
        P = vec3(d.x * r, s * Len, d.y * r); n = normalize(vec3(d.x, -dr, d.y)); vDir = d; vH = s;
    } else if (kind == 13) {                                           // Katon: ONE fire shell (the ball with its tail, the blast dome turning to smoke)
        vec3 nr = normalize(Position), ax = normalize(vec3(0.25, 1., 0.15));
        float ca = cos(-Phase), sa = sin(-Phase);                       // Phase = how far the drawing has turned (with the ball)
        vec3 q = nr * ca + cross(ax, nr) * sa + ax * dot(ax, nr) * (1. - ca);
        float nn = fbm3(q * 2.1 + vec3(0., -Time * 0.55, 0.) + Seed);
        float sp = pow(clamp(gn(q * 4.7 + Seed * 2. + vec3(0., -Time * 0.8, 0.)) * 0.5 + 0.5, 0., 1.), 3.);   // tongues of the shell itself
        vec3 td = normalize(Size + vec3(1e-5));                         // Size = where the tail runs, Len = how long
        float tl = Len * pow(max(0., dot(nr, td)), 2.6);
        P = nr * (1. + Spike * (nn * 0.55 + sp * 1.4)) + td * tl * (0.85 + 0.35 * nn);
        P.y += Up * smoothstep(-0.1, 0.5, nr.y) * (0.7 + 0.6 * nn);    // the dome rising as smoke
        P.xz *= 1. + Growth * (0.6 + 0.5 * nn);
        n = normalize(nr + vec3(0., 0.4 * Up, 0.)); vO = q; vD = Len > 0. ? tl / Len : 0.;
    } else if (kind == 14) {                                           // Katon: the wall of fire running round on the ground (tube, y 0..1)
        vec2 d = normalize(Position.xz + 1e-5); float ang = atan(d.y, d.x), h = Position.y;
        vec3 c = vec3(cos(ang) * 2.6, sin(ang) * 2.6, Time * 0.7 + Seed);
        float nn = fbm3(c) * 0.5 + 0.5, n2 = gn(c * 2.3 + 4.) * 0.5 + 0.5;
        float top = 0.35 + 1.25 * nn * nn + 0.5 * n2;                   // each flame its own height
        float rr = 1. + 0.05 * (nn - 0.5) - 0.08 * h;
        P = vec3(d.x * rr, h * top, d.y * rr); n = normalize(vec3(d.x, 0.3, d.y));
        vH = h; vO = vec3(cos(ang) * 4., P.y * 2.2 - Time * 2.2, sin(ang) * 4.) + Seed;
    } else if (kind == 40 || kind == 41) {                             // Inumaki: the voice's open cone (R0 at the mouth, R1 at the end) / the rings' cylinder (W)
        float h = Position.y; vec2 d = normalize(Position.xz + 1e-5);
        float r = kind == 40 ? mix(R0, R1, h) : W;
        P = vec3(d.x * r, h * Len, d.y * r); n = vec3(d.x, 0., d.y); vDir = d; vH = h;
    } else if (kind == 42 || kind == 43 || kind == 45) {               // Nobara's tubes (forja/nobara-kit/nobara.js TRAIL_V / THORN_V / LINK_V, line by line):
        float h = Position.y; vec2 d = normalize(Position.xz + 1e-5); // 19 the nail's sheath (W = width), 20 Resonance's barbed thorn (W, Growth, Bend),
        float r, L = Len;                                              // 22 the ult's thread (W, Growth)
        if (kind == 42) {
            // a flame of ink, not a stiff cone (Stark 2026-11-28, "uma lingona dura"): tongues running back along it make
            // it swell and thin, and its tail whips from side to side while the nail flies
            float fl = gn(vec3(d * 1.4, h * Len * 2.2 - Time * 16. + Seed)) * 0.5 + 0.5;
            r = W * (0.3 + 0.7 * smoothstep(0., 0.1, h)) * pow(1. - h, 0.8) * (0.7 + 0.6 * fl);
        } else if (kind == 43) {
            L = Len * Growth;
            float barb = 1. + 0.4 * pow(fract(h * (3. + Len * 0.8) + Seed), 3.);    // barbs: each segment swells and thins
            // sharper than the preview (1.15): a spike, not a lump (Stark 2026-11-28)
            r = W * pow(1. - h, 1.45) * (0.72 + 0.56 * (gn(vec3(d * 1.7, h * 5. + Seed)) * 0.5 + 0.5)) * barb;
        } else {
            L = Len * Growth;
            r = W * (0.8 + 0.4 * (gn(vec3(d, h * Len * 1.2 - Time * 2. + Seed)) * 0.5 + 0.5));
        }
        if (kind == 42) {
            float amp = W * 1.8 * h * h;
            vec2 whip = vec2(sin(h * Len * 2.6 - Time * 18. + Seed), cos(h * Len * 2.1 - Time * 14. + Seed * 1.3));
            whip += 0.4 * vec2(sin(h * Len * 5.3 - Time * 27. + Seed * 2.), cos(h * Len * 4.4 - Time * 23. + Seed));
            P = vec3(d.x * r + whip.x * amp, h * L, d.y * r + whip.y * amp); n = vec3(d.x, 0., d.y); vDir = d; vH = h;
        } else {
            P = vec3(d.x * r + (kind == 43 ? Bend * h * h * L : 0.), h * L, d.y * r); n = vec3(d.x, 0., d.y); vDir = d; vH = h;
        }
    } else if (kind == 49) {                                           // Miwa's Simple Domain: the wall of streaks at its edge (tube, y 0..1; WALL_F reads vDir / vH)
        float h = Position.y; vec2 d = normalize(Position.xz + 1e-5);
        P = Position; n = vec3(d.x, 0., d.y); vDir = d; vH = h;
    } else if (kind == 44) {                                           // Nobara's Hairpin: ONE sphere bursting into spikes (BURST_V; Life = age 0..1, radius = Model)
        vec3 d = normalize(Position);
        float ri = 1. - abs(gn(d * 3.1 + Seed)), sp = pow(ri, 7.);
        float lump = fbm3(d * 2. + Seed * 1.7) * 0.5 + 0.5;
        float grow = 1. - pow(1. - clamp(Life * 4., 0., 1.), 3.);
        P = d * grow * (0.5 + 0.35 * lump + 1.25 * sp); n = d; vO = d; vD = sp;
    } else if (kind == 60 || kind == 68) {                             // Ino: a box of the spirit / a lit solid piece (flowers)
        P = Position; n = kind == 68 ? normalize(Position) : vec3(0., 1., 0.);
    } else if (kind == 61 || kind == 65) {                             // Ino: a mind thread (sags and sways) / a piece of the spirit's trail
        vec2 d = normalize(Position.xz + 1e-5); float u = Position.y;
        vec3 c = vec3(0., u * Len, 0.); float r = W;
        if (kind == 61) {
            vec3 down = transpose(mat3(Model)) * vec3(0., -1., 0.); down.y = 0.;
            float env = sin(3.14159 * u);
            if (length(down) > 0.05) c += normalize(down) * Bend * env;
            c.x += env * sin(Time * 2.1 + Seed + u * 4.) * 0.08; c.z += env * cos(Time * 1.7 + Seed * 1.3 + u * 3.) * 0.08;
            vU = u;
        } else {
            r = mix(R0, R1, u); vU = mix(Pulse, Flow, u);
        }
        P = c + vec3(d.x * r, 0., d.y * r); n = vec3(d.x, 0., d.y); vDir = d;
    } else if (kind == 62 || kind == 63) {                             // Ino: flat squares (the seal, the spiral)
        P = Position; n = vec3(0., 1., 0.); vUv = Position.xz * 0.5 + 0.5;
    } else if (kind == 64) {                                           // Ino: the Shinranshin's cone (y 0 at the forehead)
        float h = Position.y; vec2 d = normalize(Position.xz + 1e-5);
        float r = mix(R0, R1, h);
        P = vec3(d.x * r, h * Len, d.y * r); n = normalize(vec3(d.x, -(R1 - R0) / max(Len, 0.01), d.y)); vDir = d; vH = h;
    } else if (kind == 66 || kind == 67) {                             // Ino: the dome and the sky of the Teatro Mental
        n = normalize(Position); P = Position; vO = n;
    } else if (kind == 19) {                                           // the combat flight page's hit star (forja db-voo-mobs STAR_VS): a spiky ball
        vec3 d = normalize(Position);
        float sp = pow(max(gn(d * 2.6 + Seed), 0.), 1.7) * 3.2 + fbm3(d * 4. + Seed) * .35;
        P = d * (.35 + sp * (.4 + Life * .9)); n = d; vD = sp;
    } else if (kind == 21 || kind == 22) {                             // the page's ki ball core / its halo (plain spheres; vO = the page's vP)
        n = normalize(Position); P = Position; vO = Position;
    } else if (kind == 25) {                                           // Mini Genki: the spiral rising from the ground to the hand (Len = the hand's height)
        float v = Position.y; vec2 d = normalize(Position.xz + 1e-5);
        float ang = atan(d.y, d.x) + v * 5.5 - Time * 3.2, rad = mix(3.0, 0.16, pow(v, 0.6));
        P = vec3(cos(ang) * rad, mix(0.05, Len, pow(v, 1.25)), sin(ang) * rad);
        P += vec3(gn(P * 0.8 + Time), gn(P * 0.8 - Time + 4.) * 0.5, gn(P * 0.8 + 9.)) * 0.19 * (1. - v);
        n = vec3(cos(ang), 0., sin(ang)); vDir = d; vH = v;
    } else if (kind == 27) {                                           // Mini Genki: the trail, head (W wide) at y 0 thinning to the tail at Len
        float h = Position.y; vec2 d = normalize(Position.xz + 1e-5); float r = W * mix(1., 0.15, h);
        P = vec3(d.x * r, h * Len, d.y * r); n = vec3(d.x, 0., d.y); vDir = d; vH = h;
    } else if (kind == 29) {                                           // Mini Genki: the column of light (1.35 at the foot, 1 at the top; Model = its size)
        float h = Position.y; vec2 d = normalize(Position.xz + 1e-5);
        vec3 p = vec3(d * mix(1.35, 1., h), h).xzy;
        p.xz *= 1. + 0.16 * gn(vec3(p.xz * 2., p.y * 0.4 - Time * 3.));
        P = p; n = vec3(d.x, 0., d.y); vDir = d; vH = h;
    } else if (kind == 36 || kind == 37) {                             // Mini Genki: the ball (breathing) / its halo (back faces)
        n = normalize(Position); P = kind == 36 ? n * (1. + 0.04 * gn(n * 3. + Time * 2.)) : Position; vO = n;
    } else if (kind == 38) {                                           // Mini Genki: the smoke, a squashed lumpy dome sitting on the ground
        vec3 p = normalize(Position); float k = gn(p * 1.6 + vec3(0., -Time * 0.8, 0.)) * 0.62;
        P = p * (1. + 0.35 * k); P.y *= 0.55; P.y = max(P.y, -0.05); n = p; vO = P; vD = k;
    } else if (kind == 72) {                                           // Clash: the point's sphere, boiling (CLASH_V; Pulse = a press)
        n = normalize(Position);
        float b = fbm3(n * 2.5 + vec3(0., 0., -Time * 1.6)) * 0.1 + gn(n * 7. + Time * 2.6) * 0.035 + 0.06 * Pulse * gn(n * 4. + Time * 9.);
        P = n * (1. + b); vO = n;
    } else if (kind == 73) {                                           // Clash: its halo (a plain sphere, back faces)
        n = normalize(Position); P = Position; vO = n;
    } else if (kind == 74) {                                           // Clash: the flattened crown (the blast shell; Model squashes it)
        n = normalize(Position);
        float d = (fbm3(n * 2.4 + vec3(0., -Time * 0.7, 0.) + Seed) * 0.16 + gn(n * 6.3 + Seed * 2. + vec3(Time * 0.5)) * 0.05) * (0.5 + Life);
        P = n * (1. + d); vO = n; vD = d;
    } else if (kind == 23) {                                           // the page's beam: an open tube (y 0..1), vUv = the cylinder's uv
        vec2 d = normalize(Position.xz + 1e-5); P = Position; n = vec3(d.x, 0., d.y);
        vUv = vec2(atan(d.x, d.y) / 6.2831853 + .5, Position.y);
    }
    vec4 w = Model * vec4(P, 1.0);
    vN = kind == 68 ? transpose(inverse(mat3(Model))) * n : mat3(Model) * n;   // (68: squashed petals keep their normals)
    vNv = mat3(ModelViewMat) * vN;                                     // the normal as the camera sees it (halo rays)
    vV = -w.xyz;
    vC = vec4((Model * vec4(0., 0., 0., 1.)).xyz, length(Model[0].xyz));   // the piece's center (camera-relative) and size
    gl_Position = ProjMat * ModelViewMat * w;
}
