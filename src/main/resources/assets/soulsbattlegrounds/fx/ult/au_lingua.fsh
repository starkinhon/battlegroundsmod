#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform vec3 cA,cB,cC; uniform float uG; in float vy,vL,vP; in vec3 vN,vV; out vec4 o; void main(){ float f=max(dot(normalize(vN),normalize(vV)),0.), q=f*f*(1.05-.35*vy); vec3 c=mix(cC,cB,ss(.15,.5,q)); c=mix(c,cA,ss(.5,.82,q)); float a=ss(.05,.75,f)*(1.-.35*vy)*(1.-.6*vL)*ss(.02,.40,vy)*.62*uG*vP; if(a<.004) discard; o=vec4(c*a,a*.35); }
