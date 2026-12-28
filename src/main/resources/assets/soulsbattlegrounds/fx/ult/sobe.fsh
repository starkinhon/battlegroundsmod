#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 uniform sampler2D uA,uB; uniform vec2 uPx; uniform float uK; in vec2 vT; out vec4 o; void main(){ vec3 c=texture(uA,vT).rgb*4.; for(int i=-1;i<2;i++) for(int j=-1;j<2;j++){ if(i==0&&j==0) continue; c+=texture(uA,vT+vec2(i,j)*uPx).rgb*(abs(i)+abs(j)==2?1.:2.); } o=vec4(texture(uB,vT).rgb+c/16.*uK,1.); }
