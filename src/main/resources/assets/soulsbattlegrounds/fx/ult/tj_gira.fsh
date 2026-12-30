#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform sampler2D uAtlas,uLuzes; in vec2 vT; in vec3 vC,vB,vW; in vec2 vL; out vec4 o; void main(){ vec4 t=texture(uAtlas,vT); if(t.a<.3) discard; t.rgb=mix(vec3(.16,.19,.24),t.rgb,t.a); o=vec4(t.rgb*vC*texture(uLuzes,vL).rgb*(gl_FrontFacing?1.:.72),1.); }
