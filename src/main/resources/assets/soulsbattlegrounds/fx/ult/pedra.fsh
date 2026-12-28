#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform vec3 uMd; uniform vec4 uP; uniform float uAp; in vec3 vO,vW; out vec4 o; float hs(vec3 n,float c,float k){ return fract(sin(dot(floor(n*c)+k,vec3(12.9898,78.233,37.719)))*43758.5453); }
void main(){ vec3 n=normalize(vO), w=normalize(vW-uP.xyz); vec3 g=normalize(cross(dFdx(vW),dFdy(vW))); float a=hs(n,10.,0.), b=hs(n,4.,3.1); float sh=.5+.6*a*b+.35*b; vec3 c=vec3(.11,.063,.07)*sh*2.1*(.55+.6*max(dot(g,normalize(vec3(-.4,.8,-.3))),0.)); float v=pot(1.-abs(texture(uN3,n*.34).r-.5)*2.,14.); float q=ss(-.05,.85,dot(w,uMd)); c+=vec3(1.,.3,.06)*v*(.35+.9*ss(-.7,.4,dot(w,uMd))); c=mix(c,vec3(1.12,.93,.82),q*(.72+.28*b)); c+=vec3(1.,.42,.1)*pot(1.-abs(dot(g,normalize(uCam-vW))),2.)*ss(-.6,.5,dot(w,uMd))*.7; o=vec4(c,1.); }
