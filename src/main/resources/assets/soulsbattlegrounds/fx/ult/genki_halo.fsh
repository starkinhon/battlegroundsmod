#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uTam,uAp,uRaios; in vec2 vP; out vec4 o; float gn(vec3 p){ return texture(uN3,p*.125).g; }
void main(){ float r=length(vP)*uTam; if(r<.9||r>uTam) discard; vec2 a=normalize(vP); float ry=pot(gn(vec3(a*4.5,uT*.45)),2.2)*1.3+.35*pot(gn(vec3(a*11.,uT*.9+3.)),3.); float x=r-1.; float hal=exp(-x*3.1)*(.82+.2*ry); float cas=exp(-abs(x-.13-.03*(gn(vec3(a*5.,uT*.5))-.5))*34.)*(.45+.22*gn(vec3(a*4.,uT*.7+8.)));
 float th=uT*.12; mat2 R=mat2(cos(th),-sin(th),sin(th),cos(th)); float fx=pot(ss(.47,.8,gn(vec3(R*a*3.4,uT*.05))),1.4)*exp(-x*.62)*uRaios; float fim=ss(uTam,uTam*.55,r);
 vec3 c=vec3(.13,.62,1.)*hal+vec3(.55,.92,1.)*hal*hal*.7+vec3(.5,.93,1.)*cas+vec3(.24,.66,.95)*fx*.42; o=vec4(c*fim*uAp,0.); }
