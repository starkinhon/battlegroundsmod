#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The real blocks a blow throws out: each falls to its own floor, rolls to a stop and shrinks away.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position; in vec3 normal; in vec2 uv;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
mat3 gira(vec3 a,float g){ float c=cos(g),s=sin(g),d=1.-c; return mat3(d*a.x*a.x+c,d*a.x*a.y+s*a.z,d*a.x*a.z-s*a.y,d*a.x*a.y-s*a.z,d*a.y*a.y+c,d*a.y*a.z+s*a.x,d*a.x*a.z+s*a.y,d*a.y*a.z-s*a.x,d*a.z*a.z+c); }
in vec4 aP; in vec3 aV; out vec2 vT,vL; out vec3 vC,vB,vW; in vec4 aK,iQ; uniform vec2 uVo;
void main(){ vT=uv; vC=aP.rgb; vL=aV.xy; vB=vec3(0.); float s=iQ.w, dura=uVo.y*(.75+.5*fract(normal.y*7.3)), t=uVo.x-aK.w, h=max(aK.y-normal.x-s*.5,0.), cai=(iQ.y+sqrt(iQ.y*iQ.y+48.*h))/24.;
 float tt=min(t,cai), q=max(t-cai,0.), rola=.22*(1.-exp(-q*4.)); vec3 c=aK.xyz+vec3(iQ.x*(tt+rola),iQ.y*tt-12.*tt*tt,iQ.z*(tt+rola));
 vec3 e=normalize(vec3(sin(normal.y*31.),.35,cos(normal.y*47.))); float k=s*ss(0.,.04,t)*(1.-ss(dura-.45,dura,t))*ss(1.,4.5,length(c-uCam));
 vec4 w=vec4(c+gira(e,normal.y*6.+(tt+rola)*(3.+5.*fract(normal.y*3.7)))*(position*k),1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; if(t<=0.||k<=.002) gl_Position=vec4(2.,2.,2.,1.); }
