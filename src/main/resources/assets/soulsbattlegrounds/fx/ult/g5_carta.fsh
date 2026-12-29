#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform sampler2D uAtlas; uniform vec4 uQ; uniform float uA; in vec2 vU; out vec4 o; void main(){ vec4 c=texture(uAtlas,vec2((uQ.x+vU.x)/uQ.z,(uQ.y+1.-vU.y)/uQ.w)); if(c.a<.02) discard; o=vec4(c.rgb*c.a,c.a)*uA; }
