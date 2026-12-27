#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Barba Negra's look (client/fx/BnFx), the approved preview's shaders (forja/barba-negra-kit fx3.js and base.js, v4.1) line
// by line. Mode:
//   0 the Reticula particle (PF_DOTS): a black smoke blob that comes apart in big halftone dots at its edge and shrinks
//     away to nothing (vC.r = its age 0-1, vC.g = its seed).
//   1 the smoky pool on the ground (POOLS_F): near black, dark smoke moving slowly, a soft edge (Rings = how far it grew).
//   2 the light bubble of the tremor (GLOW_F at half, the preview's makeQuake): white-blue, the rim lit, a milky middle.
//   3 the dark core (DARK_F): absolute black in the middle, a ragged smoke rim boiling inward.
//   4 the light disk running on the ground (AIRR_F): a ragged band with cracks (Seed).
//   5 the cracked-glass plate (the preview's crackTex drawn here): white lines, a thin light-blue glow, a bright middle.
//   6 a glass shard (lit flat, a white-blue glass).
//   7 the halo (a radial white-blue glow, vC.a = how strong).
//   8 dust (a soft round puff of vC's colour).
in vec2 vUv;
in vec3 vW;
in vec3 vN;
in vec4 vC;
flat in vec2 vOwn;

uniform float T;
uniform float A;
uniform float Mode;
uniform float Rings;
uniform float Seed;
uniform vec3 Col;

out vec4 fragColor;

float hs(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float vn(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hs(i), hs(i + vec2(1.0, 0.0)), f.x), mix(hs(i + vec2(0.0, 1.0)), hs(i + vec2(1.0, 1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    float a = 0.5, s = 0.0;
    for (int i = 0; i < 5; i++) {
        s += a * vn(p);
        p = p * 2.03 + 7.1;
        a *= 0.5;
    }
    return s;
}

vec3 smokeCol(vec2 q, float seed) {
    float s1 = fbm(q * 2.2 + seed * 7.0 + vec2(T * 0.15, -T * 0.1)), s2 = fbm(q * 5.0 - T * 0.25 + seed * 3.0);
    return mix(vec3(0.010, 0.010, 0.013), vec3(0.085, 0.086, 0.10), smoothstep(0.35, 0.8, s1 * 0.7 + s2 * 0.3));
}

// distance to one ray of the crack web: its angle wanders a little with the radius
float crackLine(vec2 q, float r, float ang, float a0, float len, float ph) {
    float a = a0 + 0.035 * sin(r * 7.0 + ph) + 0.02 * sin(r * 19.0 + ph * 2.0);
    float d = abs(mod(ang - a + 3.14159265, 6.2831853) - 3.14159265) * r;
    return r > len ? 9.0 : d;
}

void main() {
    if (Mode < 0.5) {
        // 0, PF_DOTS
        vec2 q = vUv * 2.0 - 1.0;
        float r = length(q);
        float vK = vC.r, vSeed = vC.g;
        float n = fbm(q * 2.0 + vSeed * 11.0 + T * 0.4);
        float fade = 1.0 - smoothstep(0.35, 1.0, vK);
        float dens = smoothstep(1.0, 0.15, r + (n - 0.5) * 0.6) * fade;
        if (dens <= 0.004) {
            discard;
        }
        vec2 cell = gl_FragCoord.xy / 3.0;
        vec2 f = fract(cell) - 0.5;
        float dotR = sqrt(dens) * 0.62;
        float dotv = step(length(f), dotR);
        float solid = step(0.55 + smoothstep(0.3, 0.8, vK) * 0.4 + (fbm(q * 3.0 + vSeed * 5.0) - 0.5) * 0.25 * vK, dens);
        vec3 c = solid > 0.5 ? smokeCol(q, vSeed) : vec3(0.012, 0.012, 0.016);
        float a = max(solid, dotv);
        if (a <= 0.0) {
            discard;
        }
        fragColor = vec4(c, a * vC.a);
        return;
    }
    if (Mode < 1.5) {
        // 1, POOLS_F
        float t = T + vOwn.x;
        vec2 q = (vUv - 0.5) * 2.0;
        float r = length(q), a = atan(q.y, q.x);
        float n = fbm(vec2(a * 3.0, t * 0.5));
        float edge = Rings * (0.86 + n * 0.2 + pow(fbm(vec2(a * 8.0, t * 0.8)), 3.0) * 0.2);
        float sh = edge - r + (fbm(q * 5.0 + t * 0.35) - 0.5) * 0.1;
        float soft = smoothstep(-0.12, 0.14, sh);
        if (soft <= 0.003) {
            discard;
        }
        float s1 = fbm(q * 2.2 + vec2(t * 0.12, -t * 0.08)), s2 = fbm(q * 5.0 - t * 0.2);
        vec3 c = mix(vec3(0.010, 0.010, 0.013), vec3(0.085, 0.086, 0.10), smoothstep(0.35, 0.8, s1 * 0.7 + s2 * 0.3));
        c = mix(c, vec3(0.09, 0.09, 0.105), (1.0 - smoothstep(0.0, 0.16, sh)) * 0.45);
        fragColor = vec4(c, soft * (A - vOwn.y));
        return;
    }
    if (Mode < 2.5) {
        // 2, GLOW_F at half (additive)
        float f = 1.0 - abs(dot(normalize(vN), normalize(-vW)));
        float a = (pow(f, 2.3) * 0.7 + 0.1) * A * 0.5;
        vec3 c = mix(vec3(0.62, 0.86, 0.95), vec3(0.95, 1.0, 1.0), pow(f, 3.0));
        fragColor = vec4(c * a, a);
        return;
    }
    if (Mode < 3.5) {
        // 3, DARK_F (the object normal is the sphere's normal)
        vec3 o = normalize(vN);
        float f = 1.0 - abs(dot(o, normalize(-vW)));
        float n = fbm(vec2(atan(o.z, o.x) * 2.0 + T * 0.8, o.y * 3.0 - T * 1.3));
        float edge = smoothstep(0.55 + n * 0.35, 0.2, f);
        vec3 c = mix(vec3(0.11, 0.07, 0.05), vec3(0.0), smoothstep(0.0, 0.6, 1.0 - f));
        float emb = step(0.97, hs(floor(o.xy * 60.0 + T * 3.0))) * smoothstep(0.4, 0.8, f);
        c += vec3(0.9, 0.45, 0.12) * emb * 0.8;
        if (edge * A <= 0.003) {
            discard;
        }
        fragColor = vec4(c, edge * A);
        return;
    }
    if (Mode < 4.5) {
        // 4, AIRR_F (additive)
        vec2 q = (vUv - 0.5) * 2.0;
        float r = length(q), a = atan(q.y, q.x);
        float band = exp(-pow((r - 0.74 - (fbm(vec2(a * 4.0 + Seed, T)) - 0.5) * 0.18) / 0.17, 2.0)) * (0.55 + 0.45 * fbm(vec2(a * 9.0 + Seed, r * 5.0)));
        float cracks = smoothstep(0.08, 0.0, abs(fract(a * 3.2 + fbm(vec2(r * 6.0, Seed)) * 0.6) - 0.5) * 2.0 - (1.0 - r) * 0.1)
                * smoothstep(0.95, 0.55, r) * smoothstep(0.2, 0.5, r) * 0.8;
        float al = (band * 0.9 + cracks * band * 2.0) * A;
        fragColor = vec4(vec3(0.95, 0.99, 1.0) * al, al);
        return;
    }
    if (Mode < 5.5) {
        // 5, the cracked-glass plate: 14 rays out of the middle (some with a branch), 4 broken rings between neighbours,
        // each line a white core, a thin light-blue glow round it and a faint outer one; a bright middle.
        vec2 q = (vUv - 0.5) * 2.0;
        float r = length(q);
        if (r > 1.0) {
            discard;
        }
        float ang = atan(q.y, q.x);
        float d = 9.0, wAt = 0.012;
        for (int i = 0; i < 14; i++) {
            float fi = float(i);
            float h1 = hs(vec2(fi, Seed)), h2 = hs(vec2(fi + 31.0, Seed)), h3 = hs(vec2(fi + 77.0, Seed));
            float a0 = (fi + (h1 - 0.5) * 0.6) / 14.0 * 6.2831853;
            float len = 0.55 + 0.42 * h2;
            float dd = crackLine(q, r, ang, a0, len, h3 * 9.0);
            float w = (5.5 - 2.5 * len) / 256.0;
            if (dd - w < d - wAt) {
                d = dd;
                wAt = w;
            }
            if (h3 < 0.6) {
                // a branch off the ray
                float br = (0.25 + 0.45 * hs(vec2(fi + 5.0, Seed))) * len;
                float ba = a0 + (hs(vec2(fi + 9.0, Seed)) - 0.5) * 1.4;
                vec2 o = vec2(cos(a0), sin(a0)) * br;
                vec2 bd = vec2(cos(ba), sin(ba));
                vec2 rel = q - o;
                float along = dot(rel, bd);
                float bl = (30.0 + 50.0 * hs(vec2(fi + 13.0, Seed))) / 256.0;
                if (along > 0.0 && along < bl) {
                    float bdist = abs(rel.x * bd.y - rel.y * bd.x);
                    if (bdist - 2.0 / 256.0 < d - wAt) {
                        d = bdist;
                        wAt = 2.0 / 256.0;
                    }
                }
            }
        }
        for (int k = 0; k < 4; k++) {
            float rk = 0.13 + 0.2 * float(k);
            float seg = floor(mod(ang / 6.2831853 * 14.0 + 14.0, 14.0));
            if (hs(vec2(seg + float(k) * 17.0, Seed + 3.0)) < 0.3) {
                continue;
            }
            float wob = (hs(vec2(seg, float(k) + Seed)) - 0.5) * 0.06;
            float rr = rk * (1.0 + wob * sin(fract(ang / 6.2831853 * 14.0) * 3.14159265));
            float dd = abs(r - rr);
            float w = (2.6 - float(k) * 0.4) / 256.0;
            if (dd - w < d - wAt) {
                d = dd;
                wAt = w;
            }
        }
        float core = 1.0 - smoothstep(wAt * 0.45, wAt * 0.62, d);
        float glow = 1.0 - smoothstep(wAt * 0.62, wAt * 0.85, d);
        float outer = 1.0 - smoothstep(wAt * 0.85, wAt * 1.2, d);
        vec3 c = vec3(1.0);
        float a = core;
        a = max(a, glow * 0.65);
        a = max(a, outer * 0.25);
        c = mix(vec3(0.55, 0.82, 1.0), vec3(1.0), core + glow * 0.4);
        float mid = (1.0 - smoothstep(0.0, 0.16, r));
        c = mix(c, vec3(0.94, 0.98, 1.0), mid * (1.0 - a));
        a = max(a, mid * 0.9 * (1.0 - r / 0.16));
        if (a * A <= 0.003) {
            discard;
        }
        fragColor = vec4(c, a * A);
        return;
    }
    if (Mode < 6.5) {
        // 6, a glass shard: the preview's phong glass (0xeaf8ff, emissive 0x6b8fa0, a strong white highlight)
        vec3 n = normalize(vN);
        vec3 l = normalize(vec3(0.4, 0.8, 0.3));
        float dif = max(dot(n, l), 0.0);
        vec3 h = normalize(l + normalize(-vW));
        float spec = pow(max(dot(n, h), 0.0), 90.0);
        vec3 c = vec3(0.92, 0.97, 1.0) * (0.35 + 0.65 * dif) + vec3(0.42, 0.56, 0.63) + vec3(spec);
        fragColor = vec4(min(c, vec3(1.0)), 0.85 * vC.a);
        return;
    }
    if (Mode < 7.5) {
        // 7, the halo sprite (additive)
        float r = length(vUv - 0.5) * 2.0;
        if (r > 1.0) {
            discard;
        }
        vec4 a = mix(vec4(220.0 / 255.0, 245.0 / 255.0, 1.0, 0.9), vec4(190.0 / 255.0, 235.0 / 255.0, 1.0, 0.35), smoothstep(0.0, 0.35, r));
        a = mix(a, vec4(190.0 / 255.0, 235.0 / 255.0, 1.0, 0.0), smoothstep(0.35, 1.0, r));
        float al = a.a * vC.a;
        fragColor = vec4(a.rgb * al, al);
        return;
    }
    // 8, dust
    vec2 q = vUv - 0.5;
    float d = length(q) * 2.0;
    if (d > 1.0) {
        discard;
    }
    float a = (1.0 - d * d) * vC.a;
    float lit = 0.82 + 0.25 * (q.y);
    fragColor = vec4(vC.rgb * lit, a);
}
