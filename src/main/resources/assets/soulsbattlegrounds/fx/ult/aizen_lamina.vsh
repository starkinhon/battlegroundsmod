#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The thin blade of the One Finger (from forja/aizen-remake by mod/extrair-aizen.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
   uniform sampler3D uN3;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform vec4 uO,uQ; uniform float uGi; out vec3 vL,vN,vW; void main(){ float u=position.x, v=position.y, s=position.z, k=pot(max(sin(3.14159*u),0.),.72), a=(u-.5)*2.5; float r=uO.w, w=r*.40*k; vec3 e=vec3(sin(a)*r,0.,(cos(a)-1.)*r), i=vec3(-sin(a),0.,-cos(a)); float g=v<.34?v/.34:1.-(v-.34)/.66; vec3 p=e+i*w*v; p.z+=.0; p.y=s*r*.020*g*k; vL=vec3(u,v,s); vN=vec3(0.,s,0.)+(v<.34?-i*.75:i*.45); float c=cos(uGi), z=sin(uGi); p.xy=mat2(c,z,-z,c)*p.xy; vN.xy=mat2(c,z,-z,c)*vN.xy; { float k=cos(.62), j=sin(.62); p.yz=mat2(k,-j,j,k)*p.yz; vN.yz=mat2(k,-j,j,k)*vN.yz; } p.z*=uQ.x; vN.z*=uQ.x; vec3 q=uO.xyz+p; vW=q; gl_Position=projectionMatrix*viewMatrix*vec4(q,1.); }
