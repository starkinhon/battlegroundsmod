#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The belly stretched out of their back with the fist inside, in their own shirt.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix,modelMatrix; in vec3 position;
uniform float uL,uTr; out vec2 vU; out vec3 vW; void main(){ float s=position.x, f=position.y; vec2 c=vec2(cos(f),sin(f)); vec2 q=c/max(abs(c.x),abs(c.y)); float corpo=1.-smoothstep(0.,.42,s); float cap=sqrt(max(0.,1.-pot(max(0.,(s-.86)/.14),4.))); vec2 tubo=mix(c,q,.45)*(.40+.05*sin(s*20.-uTr*30.)*(1.-s)); float pu=smoothstep(.70,.80,s)*smoothstep(1.2,3.,uL); vec2 nos=mix(tubo,q*(.60+.05*cos(f*8.)),pu); vec2 xy=mix(nos,q*vec2(.235,.35),corpo)*cap; float z=uL*pot(s,mix(1.,.8,.5)); vU=vec2(36.,26.)+q*vec2(3.9,5.9)*(1.-s*.92)*vec2(1.,-1.); vec4 w=modelMatrix*vec4(xy,z,1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; }
