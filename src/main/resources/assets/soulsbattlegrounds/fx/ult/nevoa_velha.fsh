#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// nevoa for the fire and smoke from before the remakes (EpicFx), whose depth is the screen's own: uVolta takes it back to blocks from the camera.
uniform sampler2D uE,uProf; uniform mat4 uVolta; uniform float uDono; in vec2 vT; out vec4 o;
void main(){ float a=texture(uE,vT).a; if(a<.02) discard; vec4 p=uVolta*vec4(vec3(vT,texture(uProf,vT).r)*2.-1.,1.); float d=length(p.xyz/p.w)/1000.; if(d>=.9999) discard; gl_FragDepth=d; o=vec4(d*1000.,min(a,1.),uDono,1.); }
