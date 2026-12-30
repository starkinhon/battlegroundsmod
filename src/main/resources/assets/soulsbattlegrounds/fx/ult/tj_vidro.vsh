#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The shell of an expansion breaking into glass, no two shards alike (from forja/toji-remake by mod/extrair-toji.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform vec3 uMeio; uniform vec2 uRo; uniform float uPiso; in vec3 aC; in vec2 aS; uniform float uQ; out vec3 vW,vN; out float vS,vK; mat3 gira(vec3 a,float g){ float c=cos(g),s=sin(g),d=1.-c; return mat3(d*a.x*a.x+c,d*a.x*a.y+s*a.z,d*a.x*a.z-s*a.y,d*a.x*a.y-s*a.z,d*a.y*a.y+c,d*a.y*a.z+s*a.x,d*a.x*a.z+s*a.y,d*a.y*a.z-s*a.x,d*a.z*a.z+c); }
void main(){ float q=max(uQ-aS.x,0.); vec3 n=normalize(aC), ax=normalize(vec3(sin(aS.y*91.),cos(aS.y*57.),sin(aS.y*33.+1.))); float en=1.-smoothstep(1.1+aS.y*.5,1.7+aS.y*.7,q); mat3 g=gira(ax,q*(2.+7.*aS.y)); float v=5.+15.*fract(aS.y*7.31); vec3 p=aC+n*v*(1.-exp(-q*1.8))+vec3(0.,3.*q-9.*q*q,0.)+g*(position-aC)*en*(q>0.?.94:1.); p.xz=vec2(p.x*uRo.y+p.z*uRo.x,p.z*uRo.y-p.x*uRo.x); vec4 w=vec4(p+uMeio,1.); w.y=max(w.y,uPiso+.06+.3*fract(aS.y*3.)*en); vW=w.xyz; vN=g*n; vN.xz=vec2(vN.x*uRo.y+vN.z*uRo.x,vN.z*uRo.y-vN.x*uRo.x); vS=aS.y; vK=q; gl_Position=projectionMatrix*viewMatrix*w; }
