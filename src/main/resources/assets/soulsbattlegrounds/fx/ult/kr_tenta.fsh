#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform float uT,uDia; uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 ener(float h){ vec3 k=mix(vec3(1.05,.62,.04),vec3(1.50,1.12,.16),ss(.05,.38,h)); k=mix(k,vec3(1.95,1.80,.86),ss(.40,.70,h)); return mix(k,vec3(2.70,2.66,2.40),ss(.70,1.05,h))*mix(.60,.80,(1.-uDia)); }
uniform float uCas; in vec3 vN,vW; in float vU; flat in vec2 vI; out vec4 o; void main(){ if(gl_FrontFacing==(uCas>.01)) discard; float f=abs(dot(normalize(vN),normalize(uCam-vW))); if(uCas>.01){ float k=pot(f,2.6)*(.62+.22*gn(vec3(vU*.8+uT*9.,vI.y,uT*2.))); o=vec4(mix(vec3(1.16,.86,.06),vec3(1.30,.92,.12),(1.-uDia))*k,k*mix(.86,.45,(1.-uDia))); return; }
 float co=vU/max(vI.x,.02); float n=gn(vec3(normalize(vN).xy*1.7+vI.y,co*.55+uT*13.)), m=gn(vec3(normalize(vN).yz*3.6+vI.y,co*1.1+uT*21.)); float h=f*f*.84+.20+.34*n+.20*m; float a=ss(.02,.44,f+.14*n)*(.66+.34*ss(.35,.80,h)); o=vec4(ener(h)*a,a*.86); }
