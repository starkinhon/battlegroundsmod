#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The auras' picture back on the screen (sai with the page's uCru: how much a light over 1 keeps its own colour instead of going white).
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }
uniform sampler2D uA,uB,uC; uniform float uK,uCru; in vec2 vT; out vec4 o;
void main(){ vec3 c=limpa(texture(uA,vT).rgb)+texture(uB,vT).rgb*uK, w=texture(uC,vT).rgb, cru=min(c,vec3(1.)); float m=max(c.r,max(c.g,c.b)), j=clamp(max(w.r,max(w.g,w.b)),.82,1.);
 if(m>j){ float n=j+(1.-j)*(1.-exp(-(m-j)/.42)); vec3 k=c*n/m; c=mix(k,vec3(n),smoothstep(1.,2.6,m)*.75); } o=vec4(mix(c,cru,uCru*smoothstep(1.02,1.4,m)),1.); }
