#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The light of a charging attack (GokuFx: the Kamehameha's charge, the Genki Dama), the approved preview's own math.
// Stage 0, before the effects are drawn: the ground and the bodies near the ball take its color (each pixel's place
// comes back from the depth; the sky is left alone). Stage 1, after them: the whole screen leans to that color.
uniform sampler2D DiffuseSampler;
uniform sampler2D DepthSampler;
uniform mat4 InverseProj;
uniform mat4 ViewToWorld;
uniform vec3 LightPos;
uniform vec3 LightCol;
uniform float LightAmt;
uniform float LightRadius;
uniform float Stage;
uniform float GradeAmt;

in vec2 uv;
out vec4 fragColor;

void main() {
    vec3 c = texture(DiffuseSampler, uv).rgb;
    if (Stage < 0.5) {
        float depth = texture(DepthSampler, uv).r;
        if (depth < 1.0) {
            vec4 v = InverseProj * vec4(uv * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
            vec3 wp = (ViewToWorld * vec4(v.xyz / v.w, 1.0)).xyz;
            float d = distance(wp, LightPos);
            float f = LightAmt * pow(max(0.0, 1.0 - d / LightRadius), 2.0);
            vec3 lit = c * mix(vec3(1.0), LightCol * 1.5, 0.6) + LightCol * 0.16;
            c = mix(c, lit, clamp(f * 1.1, 0.0, 0.85));
        }
    } else {
        float l = dot(c, vec3(0.3, 0.55, 0.15));
        vec3 g = l * LightCol * 1.25 + LightCol * 0.08;
        c = mix(c, mix(c * LightCol * 1.2, g, 0.45), GradeAmt);
    }
    fragColor = vec4(c, 1.0);
}
