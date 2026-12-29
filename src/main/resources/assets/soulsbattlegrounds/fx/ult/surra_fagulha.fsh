#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
 uniform vec3 uC1,uC2; in vec2 vP; in float vL,vH; out vec4 o; void main(){ float t=vP.x*.5+.5, y=abs(vP.y); float w=pot(t,.7)*(1.-pot(t,9.)); float b=1.-smoothstep(w*.55,w,y); float c=1.-smoothstep(0.,w*.5,y); float a=b*vL; if(a<.01) discard; vec3 k=mix(uC1,uC2,c*(.4+.6*t)); o=vec4(k*a,a*.35); }
