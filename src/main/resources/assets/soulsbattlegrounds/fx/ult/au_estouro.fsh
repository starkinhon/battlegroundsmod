#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform vec3 cA,cB; uniform float uA; in vec3 vN,vV; in float vK; out vec4 o; void main(){ float r=1.-abs(dot(normalize(vN),normalize(vV))), b=ss(.45,.95,r)*(.7+.6*vK), a=b*uA*ss(.9,3.,length(vV)); if(a<.003) discard; o=vec4(mix(cB,cA,.3+.4*b)*a,a*.4); }
