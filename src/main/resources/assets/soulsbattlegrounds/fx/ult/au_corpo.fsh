#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform sampler2D uSkin; uniform float uK,uA; uniform vec3 cA,cB; in vec4 vB; in vec2 vUv; in vec3 vW,vN; out vec4 o; void main(){ if(texture(uSkin,vUv).a<.3) discard; vec2 e=floor(vB.xy*vB.zw)+.5; float dx=min(e.x,vB.z-e.x), dy=min(e.y,vB.w-e.y), be=max(exp(-(dx-.5)*1.15),.55*exp(-(dy-.5)*1.3)), la=1.-abs(dot(normalize(vN),normalize(uCam-vW))), on=.78+.40*gn(vec3(vW.x*1.6,vW.y*1.9-uK*4.6,vW.z*1.6)), b=clamp((be*(.70+.5*la)+.22*ss(.35,1.,la))*on,0.,1.15)*uA, k=clamp(b*b*1.15,0.,.82); o=vec4(mix(cB,cA,ss(.5,1.,b))*k+cB*.05*uA,k); }
