#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

#moj_import <soulsbattlegrounds:cidade_cartazes.glsl>

uniform sampler2D Placas;
uniform float Tempo, Noite, Halo;

uniform float FogStart, FogEnd;
uniform vec4 FogColor;

vec3 nevoa(vec3 c, float d) {
    return mix(c, FogColor.rgb, smoothstep(FogStart, FogEnd, d) * FogColor.a);
}

in vec2 q;
in vec3 P;
in float D;
flat in vec4 A;

out vec4 fragColor;

float hh(float n) {
    return fract(sin(n * 12.9898) * 43758.5453);
}

vec3 foto(int k, vec2 u) {
    vec4 c = CZ[k];
    return textureLod(Placas, (c.zw + vec2(u.x, 1.0 - u.y) * c.xy * 16.0) / vec2(textureSize(Placas, 0)), 0.0).rgb;
}

vec3 quadro(float s, float k, vec2 u, vec2 R, float t) {
    float h = hh(s * 1.7 + k * 3.1);
    vec2 px = floor(u * R * 6.0) / (R * 6.0);
    if (h < 0.58) {
        float z = 1.0 - 0.06 * t / 7.0;
        return foto(int(hh(s + k * 7.7) * float(CARTAZES)), (u - 0.5) * z + 0.5);
    }
    vec3 a = 0.55 + 0.45 * cos(6.283 * (hh(s + k) + vec3(0.0, 0.33, 0.67))), b = 0.5 + 0.5 * cos(6.283 * (hh(s + k + 4.0) + vec3(0.1, 0.4, 0.7)));
    vec2 c = (px - 0.5) * vec2(R.x / R.y, 1.0);
    if (h < 0.70) {
        float i = floor(px.x * 14.0), l = 0.15 + 0.75 * abs(sin(t * (2.0 + hh(i) * 3.0) + i));
        return px.y < l && fract(px.x * 14.0) < 0.78 ? mix(a, b, px.y) : b * 0.12;
    }
    if (h < 0.82) {
        float w = length(c) + 0.05 * sin(atan(c.y, c.x) * 5.0 + t * 2.0);
        return mix(a, b * 0.35, step(0.5, fract(w * 5.0 - t * 0.7)));
    }
    if (h < 0.92) {
        float w = sin(px.x * 9.0 + t * 2.0) * 0.12 + sin(px.x * 4.0 - t * 1.3) * 0.1;
        return px.y < 0.5 + w ? mix(b * 0.2, b, px.y * 1.6) : mix(a, vec3(1.0), px.y * 0.4);
    }
    float g = length(c) - fract(t * 0.45) * 1.4;
    return mix(b * 0.18, a, smoothstep(0.12, 0.0, abs(g)) + smoothstep(0.12, 0.0, abs(g + 0.35)));
}

vec3 telao(float s, vec2 u, vec2 R) {
    float T = Tempo + s * 3.7, k = floor(T / 7.0), t = mod(T, 7.0);
    vec3 c = quadro(s, k, u, R, t);
    if (t > 6.4) {
        vec2 b = floor(u * R / 2.0);
        if (hh(dot(b, vec2(3.1, 7.7)) + k) < (t - 6.4) / 0.6) {
            c = quadro(s, k + 1.0, u, R, 0.0);
        }
    }
    // the screen's own dots, only from close
    vec2 l = fract(u * R * 8.0);
    return c * mix(0.86 + 0.2 * step(0.18, l.x) * step(0.18, l.y), 1.0, smoothstep(20.0, 60.0, D));
}

void main() {
    if (Halo > 0.5) {
        vec2 o = max(max(-q, q - A.xy), 0.0);
        float m = min(3.0, 0.9 + min(A.x, A.y) * 0.22), g = pow(max(0.0, 1.0 - length(o) / m), 2.2) * step(0.0001, length(o));
        if (g < 0.004) {
            discard;
        }
        vec2 u = clamp(q / A.xy, 0.06, 0.94);
        vec3 c = A.z < 0.0 ? telao(A.w, u, A.xy) : textureLod(Placas, (A.zw + vec2(u.x * A.x, A.y - u.y * A.y) * 16.0) / vec2(textureSize(Placas, 0)), 4.0).rgb;
        fragColor = vec4(c * g * 0.42 * Noite * (1.0 - smoothstep(FogStart, FogEnd, D) * FogColor.a), 1.0);
        return;
    }
    vec3 c;
    if (A.z < 0.0) {
        c = telao(A.w, q / A.xy, A.xy) * (1.05 + 0.25 * Noite);
    } else {
        c = texture(Placas, (A.zw + vec2(q.x, A.y - q.y) * 16.0) / vec2(textureSize(Placas, 0))).rgb;
        // some tubes are going
        float f = hh(A.z + A.w * 3.0 + floor(P.x * 0.2) * 7.0 + floor(P.z * 0.2));
        float pisca = f > 0.95 ? step(0.08, fract(Tempo * 0.9 + f * 9.0)) * (0.75 + 0.25 * step(0.3, fract(Tempo * 3.7))) : 1.0;
        c *= mix(0.92, 1.22 * pisca, Noite);
    }
    fragColor = vec4(nevoa(c, D * 0.85), 1.0);
}
