#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Madara's Mangekyo, drawn into the pixels of the eyes of whatever skin is on (from forja/madara-remake by extrair-madara.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
uniform mat4 modelMatrix; uniform sampler2D uSkin; uniform vec4 uOl; out vec2 vP; out vec3 vW,vN; flat out vec3 vC;
vec3 tx(float c, float r, float k){ return texelFetch(uSkin,ivec2((vec2(8.+c,8.+r)+.5)*k),0).rgb; }
float par(vec3 a, vec3 b){ return length(a-b)*(.12+smoothstep(.74,.86,max(min(a.r,min(a.g,a.b)),min(b.r,min(b.g,b.b))))); }
void main(){ float k=float(textureSize(uSkin,0).x)/64., m=0., q=4., x=uOl.w>0.?1.:5.; for(int i=3;i<7;i++){ float r=float(i), d=par(tx(1.,r,k),tx(2.,r,k))+par(tx(5.,r,k),tx(6.,r,k)); if(d>m*1.25+.02){ m=d; q=r; } } q=min(q,6.); vC=vec3(x,q,k);
 vP=position.xy; vec4 w=modelMatrix*vec4(position.x+x-3.,position.y+7.-q,4.03,1.); vW=w.xyz; vN=normalize(mat3(modelMatrix)*vec3(0.,0.,1.)); gl_Position=projectionMatrix*viewMatrix*w; }
