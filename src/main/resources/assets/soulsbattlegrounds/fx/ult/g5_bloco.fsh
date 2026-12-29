#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The light the game itself gives a block there and nothing else: the night of the moon and the ults' light fall on it afterwards,
// with the ground round it (UltCena).
uniform vec3 uCam,uFogD; uniform vec2 uNevoa; uniform float uGira;
// em primeira pessoa, o que está colado na câmera do dono some em pontinhos pra não tapar a visão
uniform float uPerto; void perto(vec3 w,float resta){ if(uPerto<=0.) return; ivec2 b=ivec2(gl_FragCoord.xy)&3; int m=(b.x^b.y); float d=(float(((m&1)<<3)|((b.y&1)<<2)|((m&2))|((b.y&2)>>1))+.5)/16.; if(d>mix(resta,1.,smoothstep(uPerto*.45,uPerto,length(w-uCam)))) discard; }
uniform sampler2D uAtlas,uLuzes; in vec2 vUv,vL; in vec3 vW,vN,vC; out vec4 o; void main(){ perto(vW,.25); vec4 t=texture(uAtlas,vUv); if(t.a<.3) discard; vec3 n=normalize(vN); float c=cos(uGira),s=sin(uGira); n=vec3(n.x*c+n.z*s,n.y,n.z*c-n.x*s);
 vec3 b=t.rgb*vC*dot(n*n,vec3(.6,n.y>0.?1.:.5,.8))*texture(uLuzes,vL).rgb; vec3 d=abs(vW-uCam); o=vec4(mix(b,uFogD,smoothstep(uNevoa.x,uNevoa.y,max(length(d.xz),d.y))),1.); }
