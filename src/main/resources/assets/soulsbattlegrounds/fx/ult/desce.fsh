#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 uniform sampler2D uA; uniform vec2 uPx; uniform float uLim,uAz; in vec2 vT; out vec4 o; void main(){ vec3 c=limpa(texture(uA,vT).rgb)*.5; for(int i=0;i<4;i++){ vec2 d=vec2(i<2?-1.:1.,i%2==0?-1.:1.); c+=limpa(texture(uA,vT+d*uPx).rgb)*.125; } if(uLim>0.){ c=min(c,vec3(3.)); float m=max(c.r,max(c.g,c.b)); float mi=min(c.r,min(c.g,c.b)); float s=(m-mi)/max(m,.001); c*=smoothstep(uLim,uLim+.35,m*(.72+.5*s*uAz)); } o=vec4(c,1.); }
