#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Low soft puffs in the colour of the ground (from forja/kuririn-remake by mod/extrair-kuririn.js: change the page, not this file).
uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
in vec4 aA,aB; in vec3 aC; uniform float uK;
flat out vec3 vC; vec3 cor(float c){ return vec3(floor(c/65536.),mod(floor(c/256.),256.),mod(c,256.))/255.; }
 out vec3 vO,vN,vW; flat out vec2 vI; void main(){ vC=mix(cor(aC.z),vec3(.90,.80,.68),.40); float q=uK-aA.w, k=q/aB.w, s=aC.y*19.; vI=vec2(k,s); vO=vN=vW=vec3(0.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 n=normalize(position); vO=n; float g=gn(n*1.2+s+vec3(0.,-k,0.))*.55; vec3 e=vec3(.18,0.,0.); vN=normalize(n-(vec3(gn((n+e.xyy)*1.2+s),gn((n+e.yxy)*1.2+s),gn((n+e.yyx)*1.2+s))-gn(n*1.2+s))*2.2); float R=aC.x*(.35+.65*(1.-exp(-k*5.)))*(1.+.7*k)*ss(1.,.55,k); vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*2.6))/2.6+vec3(0.,.35*q,0.)+n*(1.+g)*R*vec3(1.25,.72,1.25); vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
