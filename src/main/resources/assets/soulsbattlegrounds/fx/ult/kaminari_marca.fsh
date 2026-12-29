#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uA,uP; in vec3 vO,vW; out vec4 o; void main(){ vec2 p=vO.xz; float r=length(p), a=atan(p.y,p.x); float w=fwidth(r)*1.4+.004; float bo=.93+.035*sin(a*9.+uT*7.)*(.4+uP); float an=ss(w+.022,.012,abs(r-bo)); float r2=mix(.92,.12,uP); float an2=ss(w+.014,.006,abs(r-r2-.02*sin(a*5.-uT*9.)));
 // zigue-zague correndo por dentro do anel
 float z=abs(fract(a*2.8648+uT*.55)*2.-1.); float zz=ss(w+.018,.008,abs(r-.74-.08*(z-.5)*2.))*step(r2,r); float v=max(max(an,an2),zz*.85); float dentro=ss(1.,.2,r)*.10*step(r,bo); vec3 c=vec3(1.,.82,.25)*v*1.15+vec3(1.,.8,.3)*dentro; float al=max(v*.9,dentro); if(al<.004) discard; o=vec4(c*uA,al*uA); }
