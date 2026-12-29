#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform sampler3D uN3; uniform vec3 uCam; uniform float uAl; in float vU; in vec3 vN,vW,vQ; out vec4 o; void main(){ float n=texture(uN3,vQ*.9+.2).r*.6+texture(uN3,vQ*2.1).b*.4; float cut=vU*.95-.2+(1.-uAl); if(n<cut) discard; float f=abs(dot(normalize(vN),normalize(uCam-vW))); float h=f*.8+(n-cut)*.9-vU*.55; vec3 c=mix(vec3(.85,.10,.04),vec3(1.25,.42,.05),smoothstep(.28,.34,h)); c=mix(c,vec3(1.5,1.0,.22),smoothstep(.55,.62,h)); c=mix(c,vec3(1.6,1.55,1.2),smoothstep(.88,.95,h)); o=vec4(c,1.); }
