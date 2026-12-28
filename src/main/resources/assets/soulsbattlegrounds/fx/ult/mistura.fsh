#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 uniform sampler2D uE; uniform float uGan; in vec2 vT; out vec4 o; void main(){ vec2 p=1./vec2(textureSize(uE,0)); o=texture(uE,vT)*.28; for(int i=0;i<4;i++){ vec2 d=vec2(i<2?-1.:1.,i%2==0?-1.:1.); o+=texture(uE,vT+d*p*.75)*.18; } o.rgb*=uGan; }
