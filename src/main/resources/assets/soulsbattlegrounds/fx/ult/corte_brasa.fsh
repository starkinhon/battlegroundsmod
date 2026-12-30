#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uK; in vec3 vW; in float vI_; flat in float vC_; out vec4 o; void main(){ float ag=uK-vI_; if(ag<0.) discard; float q=h1(floor(vW+.001)+7.), v=texture(uN3,floor(vW*4.+.01)/4.*.085).g, veio=pot(1.-abs(v-.5)*2.,9.);
 if(vC_<.5){ float k=.9*exp(-ag*(1.1+.7*q)); float a=k*(.3+.35*q); vec3 c=mix(vec3(.05,.05,.06),vec3(1.,1.,1.04),k)*a+vec3(.62,.62,.65)*veio*k*1.2+vec3(1.,1.,1.04)*exp(-ag*9.)*.3; o=vec4(c,clamp(a+k*.25*veio,0.,1.)); if(a<.01) discard; return; }
 if(vC_>3.5){ float k=exp(-ag*(1.1+.7*q)), a=k*(.3+.35*q); vec3 q1=vec3(.80,.05,.48), q2=vec3(1.1,.62,.98); vec3 c=mix(q1,q2,k)*a+mix(q1,q2,.6)*veio*k*1.2+q2*exp(-ag*9.)*.3; o=vec4(c,clamp(a+k*.25*veio,0.,1.)); if(a<.01) discard; return; }
 if(vC_>2.5){ float k=.9*exp(-ag*(1.1+.7*q)), a=k*(.3+.35*q); vec3 c=mix(vec3(.05,.03,.02),mix(vec3(.95,.34,.04),vec3(1.12,.84,.36),k),k)*a+vec3(1.,.55,.12)*veio*k*1.3+vec3(1.1,.95,.6)*exp(-ag*9.)*.3; o=vec4(c,clamp(a+k*.25*veio,0.,1.)); if(a<.01) discard; return; }
 vec3 q1=vC_<1.5?vec3(.80,.30,.03):vec3(.34,.10,.80), q2=vC_<1.5?vec3(1.1,.80,.36):vec3(.80,.60,1.12); ag*=vC_<1.5?2.:1.55; float k=.55*exp(-ag*(1.1+.7*q)), a=k*(.3+.35*q); vec3 c=mix(q1,q2,k)*a+mix(q1,q2,.6)*veio*k*1.2+q2*exp(-ag*9.)*.165; o=vec4(c,clamp(a+k*.25*veio,0.,1.)); if(a<.01) discard; }
