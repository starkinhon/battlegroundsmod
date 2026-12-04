#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Sukuna's Fuga v27 "nível cinema" (the preview's fieldFS, forja/sukuna-fuga/big.js): the big fire volumes, one shader,
// five shapes (Mode):
//   0 the ring of fire on the ground round his feet while he draws the bow
//   1 the burning furrow the arrow tears in the ground (S to E, the tip at P blocks from S)
//   2 the giant dome of the burst
//   3 the fire tornado that climbs out of it (P: dying, its foot leaving the ground, holes burning through)
//   4 what the dome leaves: a wall of fire on the crater's rim leaning in, patches on its floor, spiral arms sucked
//     into the tornado's foot
// Stark (2026-12-04): the SAME skin as the arrow and the ribbons, never a soft realistic volume: five hard bands (white
// core, yellow, orange, red, wine edge), white streaks running up, dark pockets, redrawn at 12 frames a second. Every shape
// is a distance (negative inside); the colour comes from how deep the view goes into it.
// Coordinates are relative to a reference point (the burst's centre, or his feet): Cam is the camera there, Bmin/Bmax the
// box. It writes the depth of the point it hit, so the fire hides behind walls and the shapes take turns instead of
// drawing over each other (Stark: "os efeitos estão se comendo").
uniform vec3 Cam;
uniform float FTime;
uniform float Mode;
uniform float R;
uniform float H;
uniform float P;
uniform float A;
uniform float Hot;
uniform float CrR;
uniform float CrD;
uniform vec3 C;
uniform vec3 S;
uniform vec3 E;
uniform vec3 Bmin;
uniform vec3 Bmax;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;

in vec3 vW;
out vec4 fragColor;

float h31(vec3 p) { p = fract(p * 0.3183099 + 0.1); p *= 17.0; return fract(p.x * p.y * p.z * (p.x + p.y + p.z)); }
float vn3(vec3 x) { vec3 i = floor(x), f = fract(x); f = f * f * (3.0 - 2.0 * f);
    return mix(mix(mix(h31(i), h31(i + vec3(1, 0, 0)), f.x), mix(h31(i + vec3(0, 1, 0)), h31(i + vec3(1, 1, 0)), f.x), f.y),
               mix(mix(h31(i + vec3(0, 0, 1)), h31(i + vec3(1, 0, 1)), f.x), mix(h31(i + vec3(0, 1, 1)), h31(i + vec3(1, 1, 1)), f.x), f.y), f.z); }
float fb3(vec3 p) { float a = 0.0, w = 0.5; for (int i = 0; i < 4; i++) { a += w * vn3(p); p = p * 2.07 + vec3(3.1, 1.7, 5.3); w *= 0.5; } return a; }
float sat(float x) { return clamp(x, 0.0, 1.0); }
vec3 pal(float h) { return h > 0.66 ? vec3(1.0, 0.97, 0.84) : h > 0.46 ? vec3(1.0, 0.84, 0.28) : h > 0.26 ? vec3(1.0, 0.52, 0.1) : h > 0.1 ? vec3(0.88, 0.2, 0.05) : vec3(0.5, 0.05, 0.03); }
float depthOf(vec3 rel) { vec4 c = ProjMat * ModelViewMat * vec4(rel, 1.0); return c.z / c.w * 0.5 + 0.5; }

// The ground's height under p: flat at C.y, the crater's bowl when there is one.
float groundY(vec3 p) { float r = length(p.xz - C.xz); return C.y + (CrR > 0.0 ? -CrD * max(0.0, 1.0 - r * r / (CrR * CrR)) : 0.0); }
// The furrow's ground: from S's height to E's along it.
float trenchY(vec3 p) {
    vec2 ab = E.xz - S.xz; float L = max(length(ab), 0.01);
    return mix(S.y, E.y, sat(dot(p.xz - S.xz, ab / L) / L));
}

float gSw = 0.0;
float SZ;   // the shape's reference size (the thickness that turns into the white core)
float shape(vec3 p, float t) {
    if (Mode < 0.5) {
        vec3 q = p - C; float r = length(q.xz); float an = atan(q.z, q.x); SZ = 0.35;
        float n = fb3(vec3(cos(an) * 2.4 + q.x * 0.4, q.y * 1.3 - t * 3.0, sin(an) * 2.4 + q.z * 0.4));
        float lick = n * n * n * 1.6 * A; float h = (0.35 + lick) * A;
        return max(max(abs(r - R * (0.92 + 0.16 * n)) - (0.35 + 0.55 * n), q.y - h), -q.y) + (1.0 - A) * 0.6;
    }
    if (Mode < 1.5) {
        vec2 ab = E.xz - S.xz; float L = max(length(ab), 0.01); vec2 d = ab / L; vec2 rel = p.xz - S.xz;
        float u = dot(rel, d), side = dot(rel, vec2(-d.y, d.x)); SZ = 0.3;
        float py = p.y - trenchY(p);
        float age = P - u; float life = sat(1.0 - age / (A + 0.01));
        if (u < 0.0 || u > P) return 9.0;
        float n = fb3(vec3(u * 0.35 - t * 0.4, py * 1.3 - t * 3.2, side * 1.1)); float gap = fb3(vec3(u * 0.14, t * 0.25, 1.7));
        float h = (0.5 + 7.0 * n * n * n) * life * smoothstep(0.22, 0.48, gap) * sat((age - 2.5) / 3.0);
        float wob = fb3(vec3(u * 0.22, 1.3, t * 0.2)); float w0 = (0.25 + 1.1 * n) * (0.5 + wob);
        float yy = sat((py + 1.6) / max(h + 1.6, 0.01));   // tongues that thin out going up: no box
        return max(abs(side + (wob - 0.5) * 1.4) - w0 * pow(1.0 - yy, 0.7), -(py + 1.6)) + (1.0 - life) * 0.4;
    }
    if (Mode < 2.5) {
        vec3 q = p - C; vec3 w = q / max(R, 1.0); SZ = R * 0.1;
        float n = fb3(w * 3.0 + vec3(0.0, -t * 0.9, 0.0)), n3 = fb3(w * 9.0 + vec3(t * 0.3, -t * 2.4, 0.0));
        float lick = n * n * n * R * 0.5 * sat(q.y / R + 0.4); vec3 ql = q - vec3(0.0, lick, 0.0);   // tongues licking up out of the skin
        return length(ql * vec3(1.0, 1.08, 1.0)) - R * (0.84 + 0.18 * n + 0.06 * n3) + lick * 0.2 + (1.0 - A) * R * 0.5;
    }
    if (Mode > 3.5) {
        vec3 q = p - C; float r = length(q.xz); float an = atan(q.z, q.x); float hy = p.y - groundY(p); SZ = 0.9;
        float n = fb3(vec3(q.x * 0.18, hy * 0.9 - t * 3.0, q.z * 0.18)), n2 = fb3(vec3(q.x * 0.4 + t * 0.3, hy * 1.4 - t * 3.6, q.z * 0.4));
        float rl = r + hy * 0.45;   // the rim's flames lean inwards, pulled
        float rim = max(abs(rl - R * (1.0 + 0.04 * n)) - (1.0 + 2.0 * n), hy - (1.5 + 13.0 * n * n * n) * A);
        float ph = an + log(r + 1.0) * 2.1 + t * 1.6; float sa = abs(fract(ph * 3.0 / 6.2832) - 0.5) * 2.0;
        float arm = max(max(sa * 3.1416 * r / 3.0 - (0.7 + 1.6 * n2) * sat(r / R + 0.2), hy - (1.0 + 7.0 * n2 * n2 * n2) * A * sat(r / 6.0)), r - R * 0.98);
        float m = fb3(vec3(q.x * 0.22, 1.7, q.z * 0.22)); float pat = max(max((0.56 - m) * 7.0, hy - (0.6 + 6.0 * n2 * n2 * n2) * A), r - R * 0.9);
        float d = min(rim, min(arm, pat)); d = max(d, max(4.5 - r, -hy - 0.2)); return d + (1.0 - A) * 0.6;
    }
    vec3 q = p - C; float y = q.y; float yy = sat(y / max(H, 1.0)); float an = atan(q.z, q.x), rad = length(q.xz);
    float sw = an + y * 0.11 - t * 2.4; gSw = sw; float R0 = R * (0.5 + 1.1 * yy * yy); SZ = R0 * 0.12;
    float n = fb3(vec3(cos(sw) * 1.7 + rad * 0.1, y * 0.07 - t * 1.1, sin(sw) * 1.7));
    float d = rad - R0 * (0.75 + 0.6 * n) * (1.0 - 0.45 * P); d = max(d, max(-y - 2.0, y - H * (0.85 + 0.2 * n)));
    // dying (P 0..1): the foot leaves the ground and climbs, holes burn through and it thins out, never from one frame to the next
    float n2b = fb3(vec3(cos(sw) * 3.0, y * 0.14 - t * 1.8, sin(sw) * 3.0));
    d = max(d, (P * H * 1.15 - y) * 0.5 - n * R0 * 0.6); d = max(d, (P * 1.35 - n2b - 0.15) * R0 * 1.2);
    return d + (1.0 - A) * R0 * 0.6;
}

void main() {
    float t = floor(FTime * 12.0) / 12.0;
    vec3 ro = Cam, rd = normalize(vW);
    vec3 i0 = (Bmin - ro) / rd, i1 = (Bmax - ro) / rd;
    vec3 tn = min(i0, i1), tf = max(i0, i1);
    float a = max(max(tn.x, tn.y), max(tn.z, 0.0)), b = min(tf.x, min(tf.y, tf.z));
    if (b <= a) discard;
    const int N = 72;
    float dt = (b - a) / float(N);
    float s = a;
    float got = 0.0, deep = 0.0, ss = 0.0;
    vec3 hp = vec3(0.0);
    bool trench = Mode > 0.5 && Mode < 1.5;
    for (int k = 0; k < N; k++) {
        vec3 p = ro + rd * s;
        s += dt;
        if (p.y < (trench ? trenchY(p) - 1.7 : groundY(p) - 0.05)) continue;
        float d = shape(p, t);
        if (got < 0.5) {
            if (d < 0.0) { got = 1.0; hp = p; ss = SZ; deep = -d; }
        } else {
            deep = max(deep, -d);   // how deep the view goes in: white core where it is thick
            if (s - length(hp - ro) > ss * 3.0) break;
        }
    }
    if (got < 0.5) discard;
    vec3 sp = (hp - C) / max(ss * 4.0, 0.5);
    float st = fb3(vec3(sp.x * 1.2, sp.y * 0.6 - t * 2.2, sp.z * 1.2) + vec3(3.1, 0.0, 7.7));   // white streaks running up
    float pk = fb3(sp * vec3(0.9, 0.7, 0.9) + vec3(7.1, -t * 1.4, 1.7));                          // dark pockets
    float n2 = vn3(sp * 2.3 + vec3(0.0, -t * 3.0, 0.0));
    float de = sat(deep / max(ss * 6.0, 0.05));
    if (Mode > 2.5 && Mode < 3.5) {   // the tornado: streaks and pockets follow its turn
        st = vn3(vec3(gSw * 3.0, hp.y * 0.12 - t * 3.0, 0.0));
        pk = vn3(vec3(gSw * 1.6 + 1.3, hp.y * 0.07 - t * 1.2, 4.0));
    }
    float hot = 0.1 + de * 0.68 + (n2 - 0.5) * 0.22 + Hot;
    if (st > 0.74 && de > 0.25) hot = 0.9;
    if (de > 0.2 && pk < 0.32) hot = min(hot, pk < 0.26 ? 0.18 : 0.38);
    if (de < 0.07) hot = 0.05;   // wine edge
    gl_FragDepth = depthOf(hp - Cam);
    fragColor = vec4(pal(hot), 1.0);
}
