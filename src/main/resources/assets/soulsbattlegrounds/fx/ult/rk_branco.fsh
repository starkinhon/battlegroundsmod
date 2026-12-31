#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;
uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
const vec3 SOLD=vec3(-.669,.669,-.322);
vec3 noite(vec3 c){ return c*mix(vec3(1.),vec3(.40,.52,.80),(1.-uDia)*.85); }
uniform sampler2D uSkin; uniform float uBranco; in vec2 vUv; in vec3 vW,vN,vO; out vec4 o;
void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.3||uBranco*2.35-vO.y/17.07<-.12) discard; vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; float face=.72+.28*n.y+.06*abs(n.z);
 if(uBranco>.003){ float l=dot(t.rgb,vec3(.3,.55,.15)); float olho=step(.18,max(t.r,max(t.g,t.b))-min(t.r,min(t.g,t.b)))*step(t.r,t.b); vec3 b=mix(vec3(.72,.84,.97),vec3(1.,1.,1.),ss(.0,.6,l)); b=mix(b,mix(vec3(.22,.45,.80),b,.25),olho*.7); t.rgb=mix(t.rgb,b*1.05,ss(0.,.16,uBranco*2.35-vO.y/17.07+(h1(floor(vO*2.))-.5)*.22)); }
 o=vec4(noite(t.rgb*face),1.); }
