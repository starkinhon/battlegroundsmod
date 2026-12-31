#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Where a volume begins on each pixel, how much it hides and whose it is: r = blocks from the camera, g = 0 to 1, b = owner (UltCena.nevoa).
uniform sampler2D uE,uProf; uniform float uDono; in vec2 vT; out vec4 o;
void main(){ float d=texture(uProf,vT).r; if(d>=.9999) discard; gl_FragDepth=d; o=vec4(d*1000.,clamp(texture(uE,vT).a,0.,1.),uDono,1.); }
