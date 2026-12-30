#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// His weight falling from the sky (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
in vec4 aA,aB; uniform float uK; out vec3 vN,vW; out float vY; flat out float vS; void main(){ float q=uK-aA.w, s=aB.z, L=aB.x, w=aB.y; vec3 p=position; vY=p.y; vS=s; float topo=aA.y, cai=q*70.*(.8+.4*s), pe=topo-cai; float ba=max(pe,0.), pre=clamp(-pe/L,0.,1.); float z=step(0.,q)*step(pre,.999); float a=s*40.; vec2 h=mat2(cos(a),sin(a),-sin(a),cos(a))*(p.xz*vec2(1.,.45)); float af=p.y>0.?1.:1.; vec3 c=vec3(aA.x+h.x*w*(1.+pre*1.4),ba+(p.y*.5+.5)*L*(1.-pre),aA.z+h.y*w*(1.+pre*1.4)); vN=vec3(h.x,.15,h.y); vW=c; gl_Position=z>.5?projectionMatrix*viewMatrix*vec4(c,1.):vec4(2.,2.,2.,0.); }
