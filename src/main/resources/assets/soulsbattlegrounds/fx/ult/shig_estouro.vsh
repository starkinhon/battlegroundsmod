#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The blast: a shell that opens in lobes, tears and cools (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform int uPal;
in vec4 iP,iQ; in float iN; uniform float uK; out vec3 vD; flat out vec3 vI; out float vE; float forma(vec3 d,float s,float k,out float e){ float n=gn(d*1.7+s)*.9+abs(gn(d*3.6+s*2.-k))*.7; e=pot(clamp(gn(d*3.3+s*3.)*1.05+.44,0.,1.),4.); return .74+.32*n+e*(uPal==7?.35:1.5)*exp(-k*6.)*ss(0.,.05,k); }
void main(){ float k=(uK-iP.w)/iQ.y; vI=vec3(k,iQ.z,iQ.x); vec3 d=normalize(position); vD=d; vE=0.; if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float e, f=forma(d,iQ.z*37.,k,e); vE=e; float R=iQ.x*(1.-exp(-k*11.))*(1.+.10*k)*(1.-.30*ss(.5,1.,k)); vec3 p=d*f*R; p.y*=iN; p.y+=R*.45*ss(.25,1.,k); gl_Position=projectionMatrix*viewMatrix*vec4(iP.xyz+p,1.); }
