#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia; uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform vec3 uC,uN,uX,uY; uniform float uTam,uGi,uFo,uVo,uAl,uSe; vec3 roda(float a){ return uX*cos(a)+uY*sin(a); }
in vec3 vN,vW; in float vA; out vec4 o; void main(){ if(gl_FrontFacing) discard; float f=abs(dot(normalize(vN),normalize(uCam-vW))); float n=.75+.6*gn(vec3(cos(vA-uGi)*1.6,sin(vA-uGi)*1.6,uSe)); float arco=fract(vA/6.28318+uSe); float k=pot(f,2.6)*.62*n*uAl*(uFo>.995?1.:ss(uFo*1.06,uFo*1.06-.08,arco)); o=vec4(vec3(1.,.80,.30)*k*mix(.95,1.,(1.-uDia)),k*.45); }
