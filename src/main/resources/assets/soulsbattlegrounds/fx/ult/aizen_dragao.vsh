#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The dragons of Hado 99, the sculpted ones of the mod painted anew (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec4 aM,aH; in vec3 aN; uniform mat4 uO[30]; uniform vec4 uD; out vec3 vN,vW,vO; out vec4 vM; flat out float vT; void main(){ int a=int(aH.x+.5), b=int(aH.y+.5); mat4 M=uO[a]*(1.-aM.w)+uO[b]*aM.w; float id=aH.w; vec3 q=position; vO=q; vT=aH.z; vM=aM; vec4 w=M*vec4(q,1.); vN=mat3(M)*aN; vW=w.xyz; bool fora=(id>.5&&id<5.5&&abs(id-1.-uD.x)>.5)||(id>5.5&&abs(id-6.-mod(uD.x,3.))>.5); gl_Position=fora?vec4(2.,2.,2.,0.):projectionMatrix*viewMatrix*vec4(w.xyz,1.); }
