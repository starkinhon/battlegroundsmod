#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The soul's cuts: thin wedges, dark with a white edge (from forja/makima-remake by extrair-makima.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT,uNoite,uLuz,uAlc; uniform vec3 uCam,uAmb,uBola,uCorL; const float uDark=0.; const vec3 LUAR=vec3(.25,.31,.50);
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){ float br=dot(base,vec3(.3,.55,.15)); base=mix(base,vec3(br),.35*uNoite); vec3 c=base*face*ao*uAmb;
 if(uLuz>.003){ vec3 L=uBola-wp; float d=max(length(L),.5), nl=dot(n,normalize(L)), f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6); f/=1.+f*.8; c+=mix(base,vec3(br),.74)*uCorL*f*(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*.95*ao; } return c; }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const vec3 SOL=vec3(-.6566,.6566,-.3707);
uniform float uK; in vec4 iP,iA,iN; in vec2 iQ; out vec3 vN,vW; out vec3 vU; void main(){ float q=uK-iP.w, k=q/iQ.y; if(k<0.||k>1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float s=position.x, w=position.y; vec3 d=iA.xyz, n=normalize(cross(d,iN.xyz)), a=cross(n,d); float ab=ss(0.,.16,k), fe=1.-ss(.28,1.,k); float s2=mix(.0,s,ab); float la=iN.w*pot(max(sin(s*3.14159),0.),.75)*fe; float arc=iQ.x*(1.-pot(2.*s2-1.,2.)); vec3 p=iP.xyz+d*(s2-.5)*iA.w+a*(w*la+arc)+n*position.z*la*.10*(1.-abs(w)); vN=normalize(n*position.z+a*w*.6); vW=p; vU=vec3(s2,w,k); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
