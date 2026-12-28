#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 in vec3 vN2,vW; in float vK; uniform vec3 uCam; out vec4 o; void main(){ vec3 v=normalize(uCam-vW); float f=1.-abs(dot(normalize(vN2),v)), b=pot(abs(dot(reflect(-v,normalize(vN2)),normalize(vec3(.4,.8,-.3)))),14.); o=vec4((vec3(.5,.74,.95)*(.2+.6*f)+vec3(1.)*b*1.6)*vK,.22*vK); }
