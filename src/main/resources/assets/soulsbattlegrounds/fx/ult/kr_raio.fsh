#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uFor; in vec3 vN,vW; in float vU; flat in float vI; out vec4 o; void main(){ float f=abs(dot(normalize(vN),normalize(uCam-vW))); float a=pot(f,1.6)*ss(1.,.55,vI)*uFor*ss(.5,2.2,length(uCam-vW)); vec3 c=mix(vec3(1.06,1.05,1.02),vec3(.86,.88,1.06),vU); o=vec4(c*a,a*.75); }
