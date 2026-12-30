#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The rubble the typhoon drags along the ground, lifts round him and throws at the end (from forja/toji-remake by mod/extrair-toji.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position; in vec3 normal; in vec2 uv;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
mat3 gira(vec3 a,float g){ float c=cos(g),s=sin(g),d=1.-c; return mat3(d*a.x*a.x+c,d*a.x*a.y+s*a.z,d*a.x*a.z-s*a.y,d*a.x*a.y-s*a.z,d*a.y*a.y+c,d*a.y*a.z+s*a.x,d*a.x*a.z+s*a.y,d*a.y*a.z-s*a.x,d*a.z*a.z+c); }
in vec4 aP; in vec3 aV; out vec2 vT,vL; out vec3 vC,vB,vW; in vec4 aK,iQ; uniform vec4 uTu; uniform vec3 uTc; void main(){ vT=uv; vC=aP.rgb; vL=aV.xy; vB=vec3(0.); float t=uTu.x, tt=min(t,uTu.z), k=clamp((t-aK.z)/1.05,0.,1.), l=k*k*k*(k*(k*6.-15.)+10.), q=max(0.,t-uTu.z), R=mix(aK.y,iQ.x+aK.w*.45,l)+iQ.w*q, a=aK.x+uTu.y*.30*l+.25*(tt-aK.z), y=mix(.4,aK.w,k*k)+sin(t*5.+iQ.y)*.4+normal.x*q-12.*q*q; float s=iQ.z*ss(0.,.15,t-aK.z)*(y<.3&&q>.1?max(0.,1.-(.3-y)*.25):1.); vec3 p=gira(normalize(vec3(.5,.7,.4)),iQ.y+t*6.)*gira(vec3(0.,1.,0.),iQ.y*2.+t*3.)*(position*s); vec4 w=vec4(uTc+vec3(cos(a)*R,max(y,-30.),sin(a)*R)+p,1.); vW=w.xyz; gl_Position=projectionMatrix*viewMatrix*w; if(s<=.002) gl_Position=vec4(2.,2.,2.,1.); }
