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
in vec3 vW,vN; in float vS,vK; out vec4 o; void main(){ vec3 n=normalize(vN), V=normalize(uCam-vW); if(dot(n,V)<0.) n=-n; float f=pot(1.-abs(dot(n,V)),3.); vec3 r=reflect(-V,n), sol=normalize(vec3(-.62,.62,-.35)); float s=pot(max(dot(r,sol),0.),30.); vec3 c=mix(vec3(.030,.030,.045),vec3(.075,.07,.105),fract(vS*5.7)); float so=ss(0.,.06,vK); c+=(vec3(.42,.47,.56)*f+vec3(1.,.98,.94)*s*1.2+vec3(.20,.24,.31)*ss(.1,.9,r.y)*.6)*so*mix(1.,.35,(1.-uDia)); float a=mix(.975,.62+.3*f+.4*s,so); a=min(a,1.); o=vec4(neblina(c,vW)*a,a); }
