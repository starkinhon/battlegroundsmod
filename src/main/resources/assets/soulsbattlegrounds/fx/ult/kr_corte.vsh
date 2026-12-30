#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The cut that stays for an instant on whoever it went through (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform sampler3D uN3;
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA,aB,aC; uniform float uK; out vec3 vQ; flat out float vI; void main(){ float k=(uK-aA.w)/aC.x; vI=k; vQ=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } float u=position.x*2.-1., f=position.y; vec3 d=normalize(aB.xyz), n=normalize(aC.yzw), y=cross(n,d); float ab=1.-exp(-k*14.); float w=pot(max(1.-u*u,0.),1.5)*aB.w*.105*pot(1.-k,1.9)*(1.+.3*gn(vec3(u*3.,aA.x,1.))); vec3 p=aA.xyz+d*u*aB.w*.5*ab*(1.+.25*k)-y*(u*u*aB.w*.13)+y*cos(f)*w+n*sin(f)*w*.42; vQ=vec3(u,cos(f),sin(f)); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
