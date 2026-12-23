#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Gilgamesh: at night everything of his that is light lights the world like a yellow lantern (preview src/47luz.js).
// Each pixel's place comes back from the depth; up to 28 lamps, four to a matrix (Lp = place and radius, Lc = color).
uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;
uniform mat4 InverseProj;
uniform mat4 ViewToWorld;
uniform vec2 Texel;
uniform float Count;
uniform float Amount;
uniform mat4 Lp0;
uniform mat4 Lp1;
uniform mat4 Lp2;
uniform mat4 Lp3;
uniform mat4 Lp4;
uniform mat4 Lp5;
uniform mat4 Lp6;
uniform mat4 Lc0;
uniform mat4 Lc1;
uniform mat4 Lc2;
uniform mat4 Lc3;
uniform mat4 Lc4;
uniform mat4 Lc5;
uniform mat4 Lc6;
in vec2 uv;
out vec4 fragColor;
vec3 at(vec2 u) { vec4 v = InverseProj * vec4(vec3(u, texture(DepthSampler, u).r) * 2. - 1., 1.); return (ViewToWorld * vec4(v.xyz / v.w, 1.)).xyz; }
vec3 lamp(vec4 lp, vec3 lc, vec3 P, vec3 N, vec3 V) { vec3 L = lp.xyz - P; float d = length(L), k = max(0., 1. - d / max(lp.w, .01)); if (k <= 0.) return vec3(0.); L /= max(d, .01); float df = max(0., (dot(N, L) + .18) / 1.18); float sp = pow(max(dot(N, normalize(L + V)), 0.), 24.) * .35; return lc * k * k * (df + sp); }
vec3 four(mat4 p, mat4 c, vec3 P, vec3 N, vec3 V) { return lamp(p[0], c[0].rgb, P, N, V) + lamp(p[1], c[1].rgb, P, N, V) + lamp(p[2], c[2].rgb, P, N, V) + lamp(p[3], c[3].rgb, P, N, V); }
void main() {
    vec3 c = texture(DiffuseSampler, uv).rgb;
    fragColor = vec4(c, 1.);
    if (texture(DepthSampler, uv).r >= .99999) return;
    vec3 P = at(uv), dx0 = at(uv + vec2(Texel.x, 0.)) - P, dx1 = P - at(uv - vec2(Texel.x, 0.)), dy0 = at(uv + vec2(0., Texel.y)) - P, dy1 = P - at(uv - vec2(0., Texel.y));
    vec3 dx = dot(dx0, dx0) < dot(dx1, dx1) ? dx0 : dx1, dy = dot(dy0, dy0) < dot(dy1, dy1) ? dy0 : dy1, N = normalize(cross(dx, dy)), V = normalize(-P);
    if (dot(N, V) < 0.) N = -N;
    vec3 sum = four(Lp0, Lc0, P, N, V);
    if (Count > 4.5) sum += four(Lp1, Lc1, P, N, V);
    if (Count > 8.5) sum += four(Lp2, Lc2, P, N, V);
    if (Count > 12.5) sum += four(Lp3, Lc3, P, N, V);
    if (Count > 16.5) sum += four(Lp4, Lc4, P, N, V);
    if (Count > 20.5) sum += four(Lp5, Lc5, P, N, V);
    if (Count > 24.5) sum += four(Lp6, Lc6, P, N, V);
    float lu = dot(c, vec3(.3, .59, .11));
    // the night of the game is darker than the preview's: the color of the block comes from what is left of it, lifted
    vec3 alb = clamp(c / max(lu, .02) * clamp(lu * 2.6 + .16, 0., .62), 0., 1.);
    float own = 1. - smoothstep(.60, .92, lu);
    sum *= Amount * .55;
    float m = max(sum.r, max(sum.g, sum.b));
    sum *= (1. - exp(-m)) / max(m, 1e-3);
    fragColor = vec4(c + alb * sum * 1.05 * own, 1.);
}
