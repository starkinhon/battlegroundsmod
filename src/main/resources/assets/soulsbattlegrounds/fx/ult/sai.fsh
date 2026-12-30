#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
 uniform sampler2D uA,uB,uE; uniform float uK,uForca,uFica; uniform sampler2D uC; in vec2 vT; out vec4 o; void main(){ vec3 c=limpa(texture(uA,vT).rgb)+texture(uB,vT).rgb*uK; float m=max(c.r,max(c.g,c.b)); vec3 w=texture(uC,vT).rgb; float f=min(uFica,1.); if(uFica>1.5){ vec3 e=abs(c-w); f=1.-smoothstep(.08,.40,max(e.r,max(e.g,e.b))); } float j=mix(.82,clamp(max(w.r,max(w.g,w.b)),.82,1.),f); if(m>j){ float n=j+(1.-j)*(1.-exp(-(m-j)/.42)); vec3 k=c*n/m; c=mix(k,vec3(n),smoothstep(1.,2.6,m)*.75); } o=vec4(mix(w,c,uForca),1.); }
