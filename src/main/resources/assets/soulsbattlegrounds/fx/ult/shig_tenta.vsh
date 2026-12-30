#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The tentacles made of hands: bent along forty points, each hand moving by itself (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal;
#define KK 40
uniform vec3 uP[KK],uN[KK],uB[KK]; uniform float uL,uGrow,uK; uniform vec3 uRad; in vec4 aAnc,aQ; out vec3 vN,vW,vP; out vec4 vQ; out float vAO; flat out float vS; float ss(float a,float b,float x){ x=clamp((x-a)/(b-a),0.,1.); return x*x*(3.-2.*x); }
void main(){ float au=aAnc.x, sd=aAnc.y, g=clamp((uGrow-au)*uL/2.6,0.,1.), ge=g-1., s=max(1.+ge*ge*(2.7*ge+1.7),0.); vec3 r=position, n=normal; s*=mix(.62,1.,ss(0.,5.5,(uGrow-au)*uL)); if(sd>=0.){ float a=.16*sin(uK*(1.7+sd*1.9)+sd*41.)+.05*sin(uK*7.3+sd*90.), b=.14*sin(uK*(1.3+sd*1.4)+sd*67.); mat2 A=mat2(cos(a),sin(a),-sin(a),cos(a)), B=mat2(cos(b),sin(b),-sin(b),cos(b)); r.yz=A*r.yz; n.yz=A*n.yz; r.xy=B*r.xy; n.xy=B*n.xy; }
 vec3 F=vec3(au*uL,aAnc.zw*s)+r*s; float x=clamp(F.x/uL,0.,1.)*float(KK-1), fi=min(floor(x),float(KK-2)), f=x-fi; int i=int(fi); vec3 P0=uP[i], P1=uP[i+1], T=normalize(P1-P0+1e-5), p=mix(P0,P1,f)+T*(F.x-clamp(F.x,0.,uL)), N=normalize(mix(uN[i],uN[i+1],f)), B=normalize(mix(uB[i],uB[i+1],f)); p+=N*F.y+B*F.z; float R=mix(uRad.x,uRad.y,ss(1.5,10.5,F.x))*(1.+(uRad.z-1.)*pot(clamp(F.x/uL,0.,1.),1.3));
 vN=normalize(T*n.x+N*n.y+B*n.z); vW=p; vP=position; vQ=aQ; vS=max(sd,0.); vAO=ss(.28,1.02,length(F.yz)/max(R,.1)); gl_Position=s<.003?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(p,1.); }
