#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// A rat of boxes that runs, wags and looks around (from forja/makima-remake by extrair-makima.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec3 normal;
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
in vec2 aP; in vec3 aC; in vec4 iP,iQ,iA; out vec3 vN,vW,vC; vec3 gi(vec4 q,vec3 p){ return p+2.*cross(q.xyz,cross(q.xyz,p)+q.w*p); } void main(){ vec3 p=position; float s=iA.z, f=iA.x; p.xz*=.86+.34*fract(s*17.); p.y*=.86+.30*fract(s*29.); if(aP.x>2.5) p.z+=.05*sin(f+aP.y)*iA.y, p.y+=.02*max(0.,cos(f+aP.y))*iA.y; else p.y+=.018*abs(sin(f))*iA.y; if(aP.x>1.5&&aP.x<2.5){ float k=aP.y*aP.y; p.x+=.16*k*sin(f*.45-aP.y*3.5+s*30.)+.12*k*(fract(s*7.)-.5)*2.; p.y+=.10*k*(fract(s*13.)-.2); } if(aP.x>.5&&aP.x<1.5){ p.x+=.03*sin(f*.21+s*20.); } vec3 col=aC; float t=fract(s*41.); col*=aP.x<.5||aP.x>.5&&aP.x<1.5&&aC.r<.42?mix(vec3(.78,.76,.80),vec3(1.45,1.28,1.12),t):vec3(1.); vC=col; vN=gi(iQ,normal); vW=iP.xyz+gi(iQ,p)*iP.w; gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
