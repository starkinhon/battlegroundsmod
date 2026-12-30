#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Impact frame: for a tick or two the frame is redrawn in two or three flat colors, anime style.
// Mode 0 white: cream paper, hot spots in the attack color, thin colored outlines.
// Mode 1 color: shadows go black, everything lit takes the attack color, hot spots almost white, black outlines.
// Mode 2 inverted: lit goes black, shadows take the attack color, hot spots white.
// Mode 3 manga: black ink on paper where a shape is darker than around it or where the depth breaks, plus speed
// lines shot out of Center. Mode 4 is mode 3 with black paper and ink in the attack color.
// Mode 5 ink (Gojo's domain, the killing blow): sumi-e. White paper, whatever is near drawn as black ink silhouettes,
// a ragged red brush stroke sweeping across (Tint) and a jet of black ink with droplets thrown out of Center; Age (0 to
// 1, how far through the impact) spreads the strokes.
// Modes 6 to 9: the Black Flash's frames (Gojo, Shift+Z), diffuse and shaking instead of flat cartoon colors: the frame
// itself in hard contrast, a zoom blur pulled into Center (the fist), slices torn sideways, a red ghost out of place,
// blurred impact lines, smeared ink and grain, all re-rolled with Seed (three times a tick). 6 inverted manga, 7 manga,
// 8 red, 9 inverted red.
// Modes 12 and 13: Makima's grades (mkGrade below). Mode 14: Saitama's silence. Mode 15: the Black Flash's still impact
// frame (bfHold), Age = how much of it.
// Modes 10 and 11 are not frames but a grade over the real frame, Age being how strong (0 to 1): 10 the slow motion
// (dark, washed out, blue), 11 the Black Flash's red (saturated, red, the screen's edges sinking into dark red).
// Reduced 1 keeps it calm for people sensitive to flashing: a grey, low contrast version over the real frame.
uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;
uniform vec2 Screen;
uniform vec2 Center;
uniform vec3 Tint;
uniform float Mode;
uniform float Seed;
uniform float DepthOn;
uniform vec2 DepthRange;
uniform float Reduced;
uniform float Age;

in vec2 uv;
out vec4 fragColor;

float lum(vec3 c) {
    return dot(c, vec3(0.299, 0.587, 0.114));
}

float lumAt(vec2 offset) {
    return lum(texture(DiffuseSampler, uv + offset / Screen).rgb);
}

float linearDepth(vec2 at) {
    float d = texture(DepthSampler, at).r * 2.0 - 1.0;
    float n = DepthRange.x;
    float f = DepthRange.y;
    return 2.0 * n * f / (f + n - d * (f - n));
}

float hash(float x) {
    return fract(sin(x * 91.17 + Seed * 17.31) * 47453.271);
}

float inkHash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
}

float inkNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(inkHash(i), inkHash(i + vec2(1.0, 0.0)), f.x), mix(inkHash(i + vec2(0.0, 1.0)), inkHash(i + vec2(1.0, 1.0)), f.x), f.y);
}

float inkFbm(vec2 p) {
    float v = 0.0;
    float a = 0.5;
    for (int i = 0; i < 5; i++) {
        v += inkNoise(p) * a;
        p = p * 2.07 + vec2(3.1, 7.7);
        a *= 0.5;
    }
    return v;
}

float segment(vec2 p, vec2 a, vec2 b) {
    vec2 ab = b - a;
    float t = clamp(dot(p - a, ab) / max(dot(ab, ab), 1e-5), 0.0, 1.0);
    return length(p - a - ab * t);
}

vec3 inkFrame(vec3 c, float l, float edge, float depth) {
    float aspect = Screen.x / Screen.y;
    vec2 p = (uv - 0.5) * vec2(aspect, 1.0);
    vec2 cen = (Center - 0.5) * vec2(aspect, 1.0);
    float grow = smoothstep(0.0, 0.35, Age);

    // Rice paper: warm white with fibers.
    float grain = inkFbm(uv * vec2(aspect, 1.0) * 140.0);
    vec3 paper = vec3(0.97, 0.955, 0.92) * (0.93 + 0.07 * grain);

    // Silhouettes: everything near (the people in the void), plus dark shapes and edges, in brushed black.
    float near = DepthOn > 0.5 ? 1.0 - smoothstep(18.0, 40.0, depth) : 0.0;
    float sil = max(near, max(edge, step(l, 0.12)));
    float rough = inkFbm(uv * vec2(aspect, 1.0) * 60.0);
    sil = smoothstep(0.35, 0.55, sil * (0.75 + 0.5 * rough));

    // The red stroke: a wide ragged band across the screen, swept in by the brush, with dry streaks along it.
    float ang = -0.42;
    vec2 q = vec2(cos(ang) * p.x - sin(ang) * p.y, sin(ang) * p.x + cos(ang) * p.y);
    float wob = (inkFbm(vec2(q.x * 2.5, 1.7)) - 0.5) * 0.22;
    float bandD = abs(q.y - 0.06 + wob);
    float width = 0.16 + 0.06 * inkFbm(vec2(q.x * 4.0, 9.0));
    float sweep = smoothstep(-0.05, 0.05, (-1.2 + 3.2 * grow) - q.x);
    float bristles = 0.6 + 0.4 * inkNoise(vec2(q.x * 3.0, q.y * 70.0));
    float band = smoothstep(width, width - 0.025, bandD) * sweep;
    float dry = smoothstep(0.25, 0.55, inkNoise(vec2(q.x * 1.5, q.y * 55.0)) + (1.0 - bandD / width) * 0.5);
    band *= dry;
    vec3 red = mix(Tint, Tint * 0.55, 1.0 - bristles);

    // The black ink jet: a tapering stroke thrown out of Center, plus droplets and splatter around it.
    vec2 jetDir = normalize(vec2(0.85, 0.5));
    float len = 0.75 * grow;
    float d = segment(p, cen, cen + jetDir * len);
    float along = clamp(dot(p - cen, jetDir) / max(len, 1e-3), 0.0, 1.0);
    float jetW = mix(0.07, 0.012, along) * (0.7 + 0.6 * inkFbm(p * 18.0));
    float jet = smoothstep(jetW, jetW * 0.6, d) * step(0.001, len);
    float drops = 0.0;
    for (int i = 0; i < 14; i++) {
        float fi = float(i);
        float a = atan(jetDir.y, jetDir.x) + (inkHash(vec2(fi, 3.0)) - 0.5) * 1.6;
        float dist = (0.1 + 0.8 * inkHash(vec2(fi, 7.0))) * grow;
        vec2 at = cen + vec2(cos(a), sin(a)) * dist;
        float r = (0.006 + 0.03 * inkHash(vec2(fi, 11.0)) * inkHash(vec2(fi, 13.0))) * (0.85 + 0.3 * inkFbm(p * 40.0 + fi));
        drops = max(drops, smoothstep(r, r * 0.7, length(p - at)));
    }
    // A blot where it came out.
    float blot = smoothstep(0.09 * grow + 0.01, 0.06 * grow, length(p - cen) * (0.8 + 0.5 * inkFbm(p * 9.0)));

    vec3 outc = paper;
    outc = mix(outc, red, band * 0.95);
    outc = mix(outc, vec3(0.03, 0.025, 0.03), clamp(max(sil, max(jet, max(drops, blot))), 0.0, 1.0));
    // The red shows through thin ink at the stroke's edge.
    outc = mix(outc, red * 0.4, band * sil * 0.25);
    return outc;
}

float bfLum(vec2 at) {
    return lum(texture(DiffuseSampler, clamp(at, vec2(0.001), vec2(0.999))).rgb);
}

// Hard black and white of the night scene (it is dark, so lifted first).
float bfInk(vec2 at) {
    return smoothstep(0.2, 0.5, bfLum(at) * 2.4);
}

vec3 bfFrame(float variant) {
    float aspect = Screen.x / Screen.y;
    float s = Seed * 0.37 + 1.3;
    // The whole frame shakes.
    vec2 p = uv + (vec2(inkHash(vec2(s, 1.0)), inkHash(vec2(s, 2.0))) - 0.5) * 0.035;
    // Slices torn sideways.
    float row = floor(p.y * 38.0 + inkHash(vec2(s, 3.0)) * 5.0);
    if (inkHash(vec2(row, s)) > 0.78) {
        p.x += (inkHash(vec2(row, s + 7.0)) - 0.5) * 0.16;
    }
    // Zoom blur into the fist: the sharp frame under copies pulled out from Center.
    float zoom = 0.06 + 0.06 * inkHash(vec2(s, 4.0));
    float acc = 0.0;
    float total = 0.0;
    for (int i = 0; i < 10; i++) {
        float fi = float(i);
        vec2 q = Center + (p - Center) * (1.0 - fi * zoom * 0.11);
        float w = i == 0 ? 2.5 : 1.0 - fi / 10.0;
        acc += bfInk(q) * w;
        total += w;
    }
    float v = acc / total;
    // The ghost: the same frame a little out of place.
    float ghost = bfInk(p + vec2(0.022 * sign(inkHash(vec2(s, 5.0)) - 0.5), -0.009));
    bool inverted = variant < 6.5 || variant > 8.5;
    if (inverted) {
        v = 1.0 - v;
        ghost = 1.0 - ghost;
    }
    vec3 col;
    if (variant < 7.5) {
        col = vec3(v);
        col = mix(col, Tint, abs(ghost - v) * 0.75);
    } else {
        col = mix(vec3(0.02, 0.0, 0.005), Tint, v);
        col = mix(col, vec3(1.0, 0.85, 0.87), max(0.0, ghost - v) * 0.6);
        col = mix(col, vec3(0.0), max(0.0, v - ghost) * 0.6);
    }
    // Smeared ink out of the fist: a ragged soft blot and a burst of soft spikes.
    vec2 d = (uv - Center) * vec2(aspect, 1.0);
    float dist = length(d);
    float r = 0.08 + 0.32 * inkHash(vec2(s, 6.0));
    float blot = 1.0 - smoothstep(r * 0.55, r * 1.3, dist * (0.7 + 0.6 * inkFbm(d * 5.0 + s)));
    float ang = atan(d.y, d.x) / 6.28318 + 0.5;
    float cell = floor(ang * 48.0);
    float spike = step(0.55, inkHash(vec2(cell, s))) * (1.0 - smoothstep(0.0, 0.5, abs(fract(ang * 48.0) - 0.5) * 2.0))
            * (1.0 - smoothstep(r * 0.8, r * (1.6 + 1.6 * inkHash(vec2(cell, s + 1.0))), dist));
    col = mix(col, vec3(0.0), clamp(max(blot, spike) * 0.9, 0.0, 1.0));
    // Impact lines: blurred wedges, the color flipped under them so they always show.
    float lc = floor(ang * 180.0);
    float h = inkHash(vec2(lc, s + 9.0));
    float across = abs(fract(ang * 180.0) - 0.5);
    float line = step(0.62, h) * (1.0 - smoothstep(0.0, (h - 0.55) * 0.9 * smoothstep(0.05, 0.8, dist) + 0.02, across))
            * smoothstep(0.1 + 0.25 * inkHash(vec2(lc, 3.0)), 0.35 + 0.3 * inkHash(vec2(lc, 5.0)), dist);
    col = mix(col, vec3(1.0) - col, line * 0.85);
    // Grain.
    col += (inkHash(floor(uv * Screen * 0.5) + s) - 0.5) * 0.22;
    return clamp(col, 0.0, 1.0);
}

vec3 bfGrade(vec3 c, float k, float red) {
    if (red < 0.5) {
        float g = lum(c);
        vec3 out1 = mix(c, vec3(g), 0.65 * k) * (1.0 - 0.2 * k);
        out1 = (out1 - 0.5) * (1.0 + 0.15 * k) + 0.5;
        return clamp(out1 * mix(vec3(1.0), vec3(0.10, 0.23, 0.54), 0.55 * k), 0.0, 1.0);
    }
    float g = lum(c);
    vec3 sat = mix(vec3(g), c, 1.0 + 0.8 * k);
    sat = (sat - 0.5) * (1.0 + 0.35 * k) + 0.5;
    vec3 outc = clamp(sat, 0.0, 1.0) * mix(vec3(1.0), Tint, 0.5 * k);
    // No more black ink blots (re-rolled every two ticks, they flickered; Stark 2026-11-25: the 3D bolts do that job
    // now): the edges of the screen sink into dark red instead.
    float aspect = Screen.x / Screen.y;
    vec2 p = (uv - Center) * vec2(aspect, 1.0);
    float vig = smoothstep(0.35, 1.1, length(p));
    return mix(outc, outc * vec3(0.35, 0.0, 0.02), vig * 0.6 * k);
}

// The Black Flash's impact frame, remade (Mode 15, Age = how much of it shows): the red manga frame of mode 8, but
// still: no shaking, no torn slices, no ghost, nothing re-rolled while it holds (BlackFlashRenderer holds it 3 ticks and
// fades it in 4, at most one every 2 s). Safe for people sensitive to flashing.
vec3 bfHold() {
    float aspect = Screen.x / Screen.y;
    float s = 7.0 * 0.37 + 1.3;
    float acc = 0.0;
    float total = 0.0;
    for (int i = 0; i < 10; i++) {
        float fi = float(i);
        vec2 q = Center + (uv - Center) * (1.0 - fi * 0.09 * 0.11);
        float w = i == 0 ? 2.5 : 1.0 - fi / 10.0;
        acc += bfInk(q) * w;
        total += w;
    }
    float v = acc / total;
    vec3 col = mix(vec3(0.02, 0.0, 0.005), Tint, v);
    vec2 d = (uv - Center) * vec2(aspect, 1.0);
    float dist = length(d);
    float r = 0.08 + 0.32 * inkHash(vec2(s, 6.0));
    float blot = 1.0 - smoothstep(r * 0.55, r * 1.3, dist * (0.7 + 0.6 * inkFbm(d * 5.0 + s)));
    float ang = atan(d.y, d.x) / 6.28318 + 0.5;
    float cell = floor(ang * 48.0);
    float spike = step(0.55, inkHash(vec2(cell, s))) * (1.0 - smoothstep(0.0, 0.5, abs(fract(ang * 48.0) - 0.5) * 2.0))
            * (1.0 - smoothstep(r * 0.8, r * (1.6 + 1.6 * inkHash(vec2(cell, s + 1.0))), dist));
    col = mix(col, vec3(0.0), clamp(max(blot, spike) * 0.9, 0.0, 1.0));
    float lc = floor(ang * 180.0);
    float h = inkHash(vec2(lc, s + 9.0));
    float across = abs(fract(ang * 180.0) - 0.5);
    float line = step(0.62, h) * (1.0 - smoothstep(0.0, (h - 0.55) * 0.9 * smoothstep(0.05, 0.8, dist) + 0.02, across))
            * smoothstep(0.1 + 0.25 * inkHash(vec2(lc, 3.0)), 0.35 + 0.3 * inkHash(vec2(lc, 5.0)), dist);
    // the lines: black on the red, pale on the black (no more cyan from flipping the red)
    col = mix(col, lum(col) > 0.2 ? vec3(0.02, 0.0, 0.01) : vec3(1.0, 0.86, 0.88), line * 0.85);
    col += (inkHash(floor(uv * Screen * 0.5) + s) - 0.5) * 0.12;
    return clamp(col, 0.0, 1.0);
}

// Makima's grades (power/powers/makima): 12 the world losing its color when she speaks (a faint warm paper tone stays),
// 13 seeing through her rats: gray and dark round a vignette, but her red ghosts and the yellow rings over the rats keep
// their color (a strongly red or yellow pixel is left alone).
vec3 mkGrade(vec3 c, float k, float rats) {
    float g = lum(c);
    if (rats < 0.5) {
        return mix(c, vec3(g) * vec3(1.02, 0.97, 0.97), 0.82 * k);
    }
    float keepRed = smoothstep(0.22, 0.42, c.r - max(c.g, c.b));
    float keepGold = smoothstep(0.22, 0.42, min(c.r, c.g) - c.b) * step(0.45, c.r);
    float keep = max(keepRed, keepGold);
    float vig = smoothstep(0.25, 0.75, length((uv - 0.5) * vec2(1.6, 1.0)));
    vec3 col = mix(c, vec3(g), 0.92 * k);
    col *= 1.0 - 0.75 * k * (0.45 + 0.5 * vig);
    col += vec3(0.06, 0.045, 0.0) * 0.75 * k * (1.0 - vig);
    return mix(col, c, keep);
}

void main() {
    vec3 c = texture(DiffuseSampler, uv).rgb;
    float l = lum(c);
    // Mode 30: Barba Negra's grade (client/fx/BnFx, the preview's post pass): Tint.x the world losing its color to a warm
    // grey, Tint.y the night of the darkness (Black Hole, the ult): everything sinks to a near black, the edges more.
    if (Mode > 29.5 && Mode < 30.5) {
        vec3 g = mix(c, vec3(l) * vec3(0.62, 0.54, 0.47), Tint.x);
        g = mix(g, g * vec3(0.2, 0.19, 0.24), Tint.y);
        vec2 v = uv - 0.5;
        g *= 1.0 - Tint.y * 0.9 * dot(v, v) * 1.6;
        fragColor = vec4(g, 1.0);
        return;
    }
    // Modes 23 and 24: two flat tones, black and white, and the same turned over (forja/madara-remake/site/fx.js SAI). The
    // cut follows how bright the whole frame is, so a night is not one black sheet.
    if (Mode > 22.5 && Mode < 24.5) {
        float m = 0.0;
        for (int i = 0; i < 25; i++) {
            m += lum(texture(DiffuseSampler, vec2(float(i % 5) + 0.5, float(i / 5) + 0.5) / 5.0).rgb) / 25.0;
        }
        float a = smoothstep(0.36, 0.42, l * clamp(0.42 / max(m, 0.02), 1.0, 9.0));
        vec3 pb = Mode < 23.5 ? mix(vec3(0.02), vec3(1.0), a) : mix(vec3(1.0), vec3(0.02), a);
        fragColor = vec4(Reduced > 0.5 ? mix(c, vec3(0.35 + 0.3 * pb.r), 0.45) : pb, 1.0);
        return;
    }
    // Modes 19-22: the port's second batch (client/fx/Jj2Fx), each a grade over the real frame.
    // 19: Nanami's Overtime, the warm end of the afternoon (preview: sepia 0.35, saturate 1.25, contrast 1.12).
    // 20: Itadori's Marca na Alma blink (forja/itadori-kit/shinjuku.js lids): Tint.x how open the black eyelids are (soft
    // edge), Tint.y how much he sees the soul (edges darken, pale smoke pulls in from them), Tint.z the radius of the two
    // wide waves leaving the soul at Center.
    if (Mode > 19.5 && Mode < 20.5) {
        vec2 vP = uv * 2.0 - 1.0;
        float aspect = Screen.x / max(Screen.y, 1.0);
        float edge = Tint.x * (1.25 - 0.45 * vP.x * vP.x);
        float lid = smoothstep(edge - 0.28, edge + 0.12, abs(vP.y));
        float r = length(vP * vec2(0.85, 1.0));
        float vig = smoothstep(0.25, 1.35, r) * 0.75;
        float tm = Seed / 20.0;
        vec2 q = vP * 2.2 + vec2(0.0, tm * 0.35);
        float n = 0.0;
        float amp = 0.5;
        for (int o = 0; o < 4; o++) {
            vec2 i = floor(q);
            vec2 f = fract(q);
            f = f * f * (3.0 - 2.0 * f);
            float a = inkHash(i), b = inkHash(i + vec2(1.0, 0.0)), c2 = inkHash(i + vec2(0.0, 1.0)), d = inkHash(i + vec2(1.0, 1.0));
            n += amp * mix(mix(a, b, f.x), mix(c2, d, f.x), f.y);
            q = q * 2.03 + vec2(tm * 0.2, 1.7);
            amp *= 0.5;
        }
        float wisp = smoothstep(0.55, 0.85, n) * smoothstep(0.55, 1.25, r);
        vec2 dd = (vP - (Center * 2.0 - 1.0)) * vec2(aspect, 1.0);
        float dc = length(dd);
        float ring = 0.0;
        for (int k2 = 0; k2 < 2; k2++) {
            float rr = Tint.z - float(k2) * 0.35;
            if (rr > 0.0) {
                ring += exp(-pow((dc - rr * 2.2) / 0.09, 2.0)) * (1.0 - clamp(rr, 0.0, 1.0));
            }
        }
        float see = Tint.y;
        float a = max(lid, vig * see);
        float glowA = (wisp * 0.35 + ring * 0.3) * see * (1.0 - lid);
        vec3 col = mix(c * (1.0 - a), vec3(0.75, 0.88, 1.0), clamp(glowA, 0.0, 1.0));
        fragColor = vec4(col, 1.0);
        return;
    }
    if (Mode > 18.5 && Mode < 19.5) {
        float k = clamp(Age, 0.0, 1.0);
        vec3 sep = vec3(dot(c, vec3(0.393, 0.769, 0.189)), dot(c, vec3(0.349, 0.686, 0.168)), dot(c, vec3(0.272, 0.534, 0.131)));
        vec3 w = mix(c, min(sep, vec3(1.0)), 0.35 * k);
        w = mix(vec3(lum(w)), w, 1.0 + 0.25 * k);
        w = (w - 0.5) * (1.0 + 0.12 * k) + 0.5;
        fragColor = vec4(clamp(w, 0.0, 1.0), 1.0);
        return;
    }
    if (Mode > 14.5) {
        vec3 f = bfHold();
        if (Reduced > 0.5) {
            f = mix(c, vec3(0.35 + 0.3 * lum(f)), 0.45);
        }
        fragColor = vec4(mix(c, f, clamp(Age, 0.0, 1.0)), 1.0);
        return;
    }
    if (Mode > 11.5) {
        if (Mode > 13.5) {
            // Saitama's silence (Mode 14, a grade): the world loses its color and the edges go dark (Tint.x how grey, Tint.y
            // how dark), and the manga focus lines close in from the edges (Tint.z), redrawn 9 times a second (Seed).
            float k = clamp(Age, 0.0, 1.0);
            vec3 g = mix(c, vec3(l) * vec3(0.98, 1.0, 1.04), Tint.x * k);
            float e = length((uv - 0.5) * vec2(1.4, 1.0));
            g *= 1.0 - Tint.y * k * smoothstep(0.35, 0.85, e);
            float amt = Tint.z * k * (Reduced > 0.5 ? 0.4 : 1.0);
            if (amt > 0.001) {
                float aspect = Screen.x / Screen.y;
                vec2 p = (uv - 0.5) * 2.0;
                float ee = length(p);
                float ang = atan(p.y, p.x * aspect) / 6.2831853 + 0.5;
                float u = ang * 150.0;
                float kk = floor(u), f = fract(u);
                float sd = kk * 1.7 + floor(Seed / 2.0) * 13.1;
                float line = 0.0;
                if (fract(sin(sd * 12.9898 + 78.233) * 43758.5453) < 0.55) {
                    float inner = mix(0.72, 0.93, fract(sin((sd + 4.1) * 12.9898 + 78.233) * 43758.5453)) + (1.0 - amt) * 0.35;
                    float along = clamp((ee - inner) / 0.35, 0.0, 1.0);
                    float w = mix(0.06, 0.32, fract(sin((sd + 1.3) * 12.9898 + 78.233) * 43758.5453)) * (0.15 + 0.85 * along);
                    float aa = 150.0 / (6.2831853 * max(ee, 0.2) * Screen.y * 0.5);
                    float at = mix(0.3, 0.7, fract(sin((sd + 2.9) * 12.9898 + 78.233) * 43758.5453));
                    line = (1.0 - smoothstep(w - aa, w + aa, abs(f - at))) * smoothstep(0.0, 0.1, along);
                }
                g = mix(g, vec3(1.0), line * 0.8 * amt);
                g *= 1.0 - 0.12 * amt * smoothstep(0.9, 1.4, ee);
            }
            fragColor = vec4(g, 1.0);
            return;
        }
        vec3 mk = mkGrade(c, Age, Mode - 12.0);
        if (Reduced > 0.5) {
            mk = mix(c, mk, 0.6);
        }
        fragColor = vec4(mk, 1.0);
        return;
    }
    if (Mode > 5.5) {
        vec3 bf = Mode > 9.5 ? bfGrade(c, Age, Mode - 10.0) : bfFrame(Mode);
        if (Reduced > 0.5) {
            bf = Mode > 9.5 ? mix(c, bf, 0.5) : mix(c, vec3(0.35 + 0.3 * lum(bf)), 0.45);
        }
        fragColor = vec4(bf, 1.0);
        return;
    }

    // Sobel on brightness, sampled a pixel and a half apart so block edges come out as clean lines.
    float tl = lumAt(vec2(-1.5, 1.5)), t = lumAt(vec2(0.0, 1.5)), tr = lumAt(vec2(1.5, 1.5));
    float ml = lumAt(vec2(-1.5, 0.0)), mr = lumAt(vec2(1.5, 0.0));
    float bl = lumAt(vec2(-1.5, -1.5)), b = lumAt(vec2(0.0, -1.5)), br = lumAt(vec2(1.5, -1.5));
    float gx = (tr + 2.0 * mr + br) - (tl + 2.0 * ml + bl);
    float gy = (tl + 2.0 * t + tr) - (bl + 2.0 * b + br);
    float edge = smoothstep(0.16, 0.4, length(vec2(gx, gy)));

    float depth = 0.0;
    float far = 0.0;
    if (DepthOn > 0.5) {
        depth = linearDepth(uv);
        float around = 0.0;
        around = max(around, abs(linearDepth(uv + vec2(2.0, 0.0) / Screen) - depth));
        around = max(around, abs(linearDepth(uv - vec2(2.0, 0.0) / Screen) - depth));
        around = max(around, abs(linearDepth(uv + vec2(0.0, 2.0) / Screen) - depth));
        around = max(around, abs(linearDepth(uv - vec2(0.0, 2.0) / Screen) - depth));
        // A jump of more than 7% in distance is a silhouette.
        edge = max(edge, step(0.07 * depth, around));
        far = smoothstep(50.0, 110.0, depth);
    }

    // Hot: very bright pixels, or pixels close to the attack's own color (its fire, its light).
    vec3 tintN = Tint / max(max(Tint.r, max(Tint.g, Tint.b)), 0.001);
    vec3 cN = c / max(max(c.r, max(c.g, c.b)), 0.001);
    float sameHue = 1.0 - smoothstep(0.15, 0.45, distance(cN, tintN));
    float hot = max(smoothstep(0.8, 0.96, l), sameHue * smoothstep(0.4, 0.7, l));
    float lit = smoothstep(0.3, 0.38, l);

    vec3 paper = vec3(1.0, 0.97, 0.92);
    vec3 ink = vec3(0.03, 0.02, 0.03);
    vec3 light = mix(Tint, vec3(1.0), 0.65);
    vec3 outc;
    if (Mode > 4.5) {
        outc = inkFrame(c, l, edge, depth);
    } else if (Mode < 0.5) {
        outc = mix(paper, mix(Tint, paper, 0.25), hot * 0.9);
        outc = mix(outc, Tint * 0.8, edge * 0.45);
    } else if (Mode < 1.5) {
        outc = mix(Tint * 0.04, Tint, lit);
        outc = mix(outc, light, hot);
        outc = mix(outc, ink, edge * (1.0 - hot));
    } else if (Mode < 2.5) {
        outc = mix(Tint, ink, lit);
        outc = mix(outc, vec3(1.0), hot);
        outc = mix(outc, light, edge * (1.0 - hot) * 0.85);
    } else {
        // Manga: ink where a pixel is darker than the ring of pixels around it (folds, faces, shading).
        float ring = 0.0;
        for (int i = 0; i < 8; i++) {
            float a = float(i) * 0.7854 + 0.4;
            ring += lumAt(vec2(cos(a), sin(a)) * 16.0);
        }
        ring /= 8.0;
        float inked = max(step(l, ring - 0.05), step(l, 0.09));
        inked = max(inked, edge);
        inked *= 1.0 - far;
        // Speed lines: thin wedges around Center with random widths, none in the middle.
        vec2 p = (uv - Center) * vec2(Screen.x / Screen.y, 1.0);
        float ang = atan(p.y, p.x) / 6.28318 + 0.5;
        float r = length(p);
        float cell = floor(ang * 160.0);
        float h = hash(cell);
        float across = abs(fract(ang * 160.0) - 0.5);
        float line = step(0.7, h) * step(across, (h - 0.6) * 0.9 * smoothstep(0.08, 0.8, r))
                * smoothstep(0.12 + 0.25 * hash(cell + 3.0), 0.4 + 0.3 * hash(cell + 9.0), r);
        float v = max(inked * (1.0 - hot * 0.7), line);
        if (Mode < 3.5) {
            outc = mix(mix(paper, Tint, 0.1), ink, v);
            outc = mix(outc, Tint, hot * (1.0 - v) * 0.6);
        } else {
            outc = mix(vec3(0.02), light, v);
            outc = mix(outc, vec3(1.0), hot * 0.8);
        }
    }

    if (Reduced > 0.5) {
        float g = lum(outc);
        outc = mix(c, vec3(0.35 + 0.3 * g), 0.45);
    }
    fragColor = vec4(outc, 1.0);
}
