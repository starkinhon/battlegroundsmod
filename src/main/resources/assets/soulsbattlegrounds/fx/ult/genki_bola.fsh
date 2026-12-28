#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uAp; in vec3 vW,vO; out vec4 o; float gn(vec3 p){ return texture(uN3,p*.125).r*2.-1.; }
void main(){ vec3 rd=normalize(vW-uCam), C=uBola-uCam; float b=length(cross(rd,C))/uBr; float fz=sqrt(clamp(1.-b*b*.985,0.,1.)); float a=uT*.35; vec3 q=vO; q.xz=mat2(cos(a),-sin(a),sin(a),cos(a))*q.xz; q=q*2.6+vec3(0.,-uT*.25,0.);
 float w=gn(q*.9+4.); vec3 z=q+vec3(w,-w,w)*1.2; float pl=(gn(z)*.55+gn(z*2.1+3.)*.3+gn(z*4.3)*.15)*.5+.5; float ve=pot(1.-abs(gn(q*2.2+w*2.)),9.); float k=fz+(pl-.5)*.3;
 vec3 c=mix(vec3(.08,.46,.98),vec3(.26,.78,1.),ss(0.,.42,k)); c=mix(c,vec3(.94,1.,1.)*1.45,ss(.56,.95,k)); c+=vec3(.8,.97,1.)*ve*.4*(1.-fz); c+=vec3(.3,.8,1.)*pot(1.-fz,6.)*.5; o=vec4(c*uAp,1.); }
