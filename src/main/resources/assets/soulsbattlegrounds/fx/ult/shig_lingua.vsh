#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Tongues of fire standing on something (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA,aB; uniform float uK,uForca,uTam; uniform vec3 uAlvo; out vec3 vQ; flat out float vS,vK; void main(){ float s=aA.w, k=fract(uK*aB.z+s), u=position.x, a=position.y, f=ss(0.,1.,uForca*1.7-s*.7), z=pot(max(sin(3.1416*pot(k,.62)),0.),.8)*f; vS=s; vK=k; vec3 b=aA.xyz; vec2 o=normalize(b.xz+1e-4); float ge=floor(uK*aB.z+s); b.xz+=(vec2(h1(vec3(ge,s*71.,1.)),h1(vec3(ge,s*71.,2.)))-.5)*.16;
 vec3 p=b+vec3(o.x*(.10*u+.10*k),k*.55+u*aB.y*z,o.y*(.10*u+.10*k)); p.xz+=vec2(gn(vec3(u*1.7-uK*2.6,s*40.,1.)),gn(vec3(u*1.7-uK*2.6,s*40.,9.)))*u*.55*aB.y; float w=aB.x*z*pot(u+.03,.42)*pot(1.-u,.85)*1.9*(1.+.5*gn(vec3(a*.8,u*3.-uK*4.,s*30.))); p+=vec3(cos(a),0.,sin(a))*w; vQ=vec3(u,cos(a),sin(a)); gl_Position=z<.01?vec4(2.,2.,2.,1.):projectionMatrix*viewMatrix*vec4(uAlvo+p*uTam,1.); }
