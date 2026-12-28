#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The pillars of light.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix,modelViewMatrix; in vec3 position; in vec3 normal; in vec2 uv;
in vec4 aL; in vec3 aT; out vec2 vP; out vec2 vL; out float vK; uniform float uTp; uniform vec3 uCam; void main(){ float q=(uTp-aT.x)/aT.y; float k=q<0.||q>1.?0.:smoothstep(0.,.12,q)*smoothstep(1.,.72,q); vK=k; vP=vec2(position.x,position.y); vL=vec2(aT.z,aL.w); vec3 b=aL.xyz; vec2 d=normalize(uCam.xz-b.xz); vec2 s=vec2(-d.y,d.x); float w=aL.w*(.35+.65*k)*(1.+.5*exp(-position.y*26.)); vec3 p=b+vec3(s.x*position.x*w,(position.y)*(160.*smoothstep(0.,.2,q)+.1),s.y*position.x*w); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); if(k<=0.) gl_Position=vec4(2.,2.,2.,1.); }
