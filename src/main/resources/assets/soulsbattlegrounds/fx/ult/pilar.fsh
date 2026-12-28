#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
  uniform sampler3D uN3; uniform float uT; in vec2 vP; in vec2 vL; in float vK; out vec4 o; void main(){ float x=abs(vP.x), h=vP.y*160.; float n=texture(uN3,vec3(vP.x*.35+vL.x*9.,h*.022-uT*1.7,vL.x*5.)).r-.5, n2=texture(uN3,vec3(vP.x*.9,h*.07-uT*3.,vL.x*3.)).g-.5; float b=x+n*.55+n2*.25; float nuc=smoothstep(.34,.16,b), co=smoothstep(.72,.4,b), ha=pot(max(0.,1.-x),2.4)*.5; float al=smoothstep(1.,.45,vP.y); vec3 c=vec3(1.,.55,.02)*ha+mix(vec3(1.,.67,.05),vec3(1.,.95,.7),nuc)*co*(.75+.5*nuc); o=vec4(c*vK*al,co*.55*vK*al); }
