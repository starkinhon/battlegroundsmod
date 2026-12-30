#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The violet flame with a white heart (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform vec4 uO; uniform vec3 uDi; uniform vec2 uQ; out vec3 vN,vW; out float vR,vT; void main(){ vec3 n=normalize(position); vec3 z=normalize(uDi), x=normalize(cross(vec3(.01,1.,.02),z)), y=cross(z,x); float tr=max(-n.z,0.); vec3 g=vec3(n.xy*1.9,n.z*1.2+uQ.x*2.6); float a=gn(g)*.9, b=abs(gn(g*2.3+a))*.9; float ra=.72+.34*a+.26*b; float cau=pot(tr,1.6)*(1.35+1.7*uQ.y)*(.65+.9*b+.5*a); vec3 p=vec3(n.xy*ra*(1.-.45*tr*tr),n.z*ra-cau); vR=a+b; vT=tr; vN=normalize(x*n.x+y*n.y+z*n.z); vec3 w=uO.xyz+(x*p.x+y*p.y+z*p.z)*uO.w; vW=w; gl_Position=projectionMatrix*viewMatrix*vec4(w,1.); }
