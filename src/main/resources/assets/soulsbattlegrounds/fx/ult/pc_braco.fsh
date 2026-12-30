#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uLm; uniform sampler2D uSkin; in vec2 vUv; in vec3 vW,vN; out vec4 o; void main(){ vec4 t=texture(uSkin,vUv); if(t.a<.5) discard; vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; o=vec4(t.rgb*(.76+.24*n.y+.05*abs(n.z))*uLm,1.); }
