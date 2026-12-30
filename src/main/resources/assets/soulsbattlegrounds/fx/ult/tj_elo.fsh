#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform vec3 uLum; vec3 ilumina(vec3 b,vec3 p,vec3 n,float f,float ao,float s){ return b*f*ao*uLum; } vec3 neblina(vec3 c,vec3 p){ return c; }
in vec3 vUv,vW,vN; out vec4 o; void main(){ vec3 n=normalize(vN), V=normalize(uCam-vW); vec3 c=ilumina(vec3(.50,.525,.56),vW,n,.62+.38*n.y,1.,1.); vec3 r=reflect(-V,n), sol=normalize(vec3(-.62,.62,-.35)); c+=vec3(.95,.97,1.)*(pot(max(dot(r,sol),0.),18.)*.8+.22*ss(.1,.9,r.y))*mix(1.,.45,(1.-uDia)); o=vec4(neblina(c,vW),1.); }
