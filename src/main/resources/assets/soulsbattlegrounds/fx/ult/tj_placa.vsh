#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The slabs of the street that jump one by one as the wave passes under them and settle crooked (from forja/toji-remake by mod/extrair-toji.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position; in vec2 uv;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
mat3 gira(vec3 a,float g){ float c=cos(g),s=sin(g),d=1.-c; return mat3(d*a.x*a.x+c,d*a.x*a.y+s*a.z,d*a.x*a.z-s*a.y,d*a.x*a.y-s*a.z,d*a.y*a.y+c,d*a.y*a.z+s*a.x,d*a.x*a.z+s*a.y,d*a.y*a.z-s*a.x,d*a.z*a.z+c); }
in vec4 aP; in vec3 aV,aH; out vec2 vT,vL; out vec3 vC,vB,vW; in vec4 aK; uniform vec4 uPl; void main(){ vT=uv; vC=aP.rgb; vL=aV.xy; vB=aH; float x=uPl.x-(aK.x-uPl.w)/uPl.y, y=0., g=0., s=0.; if(x>0.){ float k=clamp(x/.34,0.,1.); y=aK.y*(sin(3.14159*k)+.14*ss(0.,.3,x)); g=aK.z*ss(0.,.16,x)*(.3+.7*exp(-x*3.)); s=1.-ss(uPl.z-.7,uPl.z-.1,x); y-=.5*(1.-s); } vec3 p=gira(normalize(vec3(sin(aK.w),.4,-cos(aK.w))),g*1.077)*((position-aH)*s*1.004); vec4 w=vec4(aH+vec3(0.,y,0.)+p,1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; if(s<=.002) gl_Position=vec4(2.,2.,2.,1.); }
