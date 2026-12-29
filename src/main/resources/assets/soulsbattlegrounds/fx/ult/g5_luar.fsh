#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Wide soft beams behind him. uRa = how strong, how far.
uniform float uT; uniform sampler3D uN3; in vec2 vP; out vec4 o;
float ss(float a,float b,float x){ return smoothstep(a,b,x); } float qd(float x){ return x*x; }
uniform vec3 uRa;
void main(){ float r=length(vP); if(r<.93) discard; vec2 n=vP/r; float a=texture(uN3,vec3(n*.30+.3,uT*.008)).r*.72+texture(uN3,vec3(n*.85+.1,.4-uT*.012)).g*.28;
 float f1=ss(.40,.62,a), f2=ss(.50,.68,a), q=r-1., al=exp(-q*mix(1.7,.55,uRa.y))*(1.-ss(uRa.y*2.2,uRa.y*4.6+.7,q))*ss(.93,1.02,r)*(1.-ss(3.0,4.4,r)); vec3 col=mix(vec3(.04,.34,.95),vec3(.45,.95,1.25),exp(-q*1.6)); o=vec4(col*(f1*.55+f2*.75+.10)*al*uRa.x,0.); }
