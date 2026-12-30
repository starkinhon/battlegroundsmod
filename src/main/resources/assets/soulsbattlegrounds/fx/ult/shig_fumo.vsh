#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Puffs of drawn dust, two tones, that swell, tear and shrink to nothing (from forja/shigaraki-remake by extrair-shig.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
in vec4 aA,aB; in vec2 aC; uniform float uK; out vec3 vW,vD; out float vF; flat out float vS; void main(){ float q=uK-aB.w, k=q/aC.x, s=aA.w; vS=s; vF=clamp(k,0.,1.); if(k<=0.||k>=1.){ gl_Position=vec4(2.,2.,2.,1.); return; } vec3 d=normalize(position); vD=d; float n=.5-abs(gn(d*1.5+s*31.+vec3(0.,-q*.35,0.))); float n2=.5-abs(gn(d*3.1+s*17.-q*.2)); float R=(k>0.&&k<1.?1.:0.)*aC.y*(1.-exp(-vF*9.))*(1.-pot(vF,2.6)); vec3 p=aA.xyz+aB.xyz*(1.-exp(-q*1.6))/1.6; p.y+=R*.35; vW=p+d*vec3(1.,.82,1.)*R*(.55+.62*n+.26*n2); gl_Position=projectionMatrix*viewMatrix*vec4(vW,1.); }
