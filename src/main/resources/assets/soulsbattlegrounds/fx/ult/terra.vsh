#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The skin of the ground, lifted by the wave that runs under it (uLeque: only inside a fan, its way x z and the cosine of half of it).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
uniform vec3 uOla,uCentro,uLeque; in vec4 aP; in vec3 aV; out vec2 vT; out vec4 vC; out vec2 vL; out float vS;
void main(){ float d=length(position.xz-uCentro.xz)-uOla.x, y=uOla.y*exp(-d*d/(uOla.z*uOla.z)*(d>0.?2.2:.8)); if(uLeque.z>0.&&dot(normalize(position.xz-uCentro.xz+1e-4),uLeque.xy)<uLeque.z) y=0.; vT=uv; vC=aP; vL=aV.xy; vS=y<.03||(aV.z>.5&&d<uCentro.y)?1.:0.; gl_Position=projectionMatrix*viewMatrix*vec4(position+vec3(0.,y,0.),1.); }
