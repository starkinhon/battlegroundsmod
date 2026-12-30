#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform float uT,uDia; uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 ener(float h){ vec3 k=mix(vec3(1.05,.62,.04),vec3(1.50,1.12,.16),ss(.05,.38,h)); k=mix(k,vec3(1.95,1.80,.86),ss(.40,.70,h)); return mix(k,vec3(2.70,2.66,2.40),ss(.70,1.05,h))*mix(.60,.80,(1.-uDia)); }
uniform vec3 uC,uRu[14]; uniform float uTam,uBro,uSe,uCas; float casca(vec3 d){ float b=0.; for(int i=0;i<14;i++) b+=exp((dot(d,uRu[i])-1.)*13.); return uTam*(1.+.10*gn(d*1.8+vec3(uT*2.2,uSe,0.))*(1.+2.*uBro)+min(b,1.2)*uBro*.75); }
in vec3 vN,vW; out vec4 o; void main(){ if(gl_FrontFacing==(uCas>.01)) discard; float f=abs(dot(normalize(vN),normalize(uCam-vW))); if(uCas>.01){ float k=pot(f,2.6)*.80; o=vec4(mix(vec3(1.16,.86,.06),vec3(1.30,.92,.12),(1.-uDia))*k,k*mix(.86,.45,(1.-uDia))); return; } vec3 q=(vW-uC)/max(uTam,.05); float n=gn(q*1.9+vec3(0.,-uT*5.,uSe)), m=gn(q*4.3+vec3(uT*6.,0.,uSe)); float h=f*f*.62+.42+.26*n+.16*m, a=ss(.02,.44,f+.14*n)*(.86+.14*ss(.35,.80,h)); o=vec4(ener(h)*a,a); }
