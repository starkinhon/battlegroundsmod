#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform float uT; uniform sampler3D uN3;
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
uniform float uForc,uSe; uniform vec3 uCo; in vec2 vQ; out vec4 o; void main(){ float r=length(vQ); if(r>1.) discard; vec2 d=vQ/max(r,.001); float n=gn(vec3(d*2.1,uSe+uT*.6))*.8+gn(vec3(d*7.,uSe-uT*.9))*.6; float g=pot(1.-r,3.2)*1.5+pot(1.-r,1.6)*max(n+.05,0.)*.55+exp(-r*r*160.)*1.2; g*=uForc; vec3 c=mix(uCo,vec3(1.08),clamp(g*1.2,0.,1.)); float a=1.-exp(-g*1.7); o=vec4(c*a,a*.9); }
