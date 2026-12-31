#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// Positions are relative to the camera (uCam: where it is). uPK > 0: only what shows through the tear at uPA is drawn above it.
in vec3 vW, vN;
in vec2 vU;
in vec4 vK;
uniform vec3 uCam, uPA, uLuz, uAmb, uFog;
uniform float uPK, uFogK;
out vec4 fragColor;
float h3(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float vn(vec3 p){ vec3 i=floor(p), f=fract(p); f=f*f*(3.-2.*f); return mix(mix(mix(h3(i),h3(i+vec3(1,0,0)),f.x),mix(h3(i+vec3(0,1,0)),h3(i+vec3(1,1,0)),f.x),f.y),
 mix(mix(h3(i+vec3(0,0,1)),h3(i+vec3(1,0,1)),f.x),mix(h3(i+vec3(0,1,1)),h3(i+vec3(1,1,1)),f.x),f.y),f.z); }
float hf(float n){ return fract(sin(n*91.7+3.1)*4375.5); }

void main(){
 vec3 w=vW+uCam; float alto=w.y-uPA.y;
 if(uPK>=0.&&alto>0.){ vec2 p=uCam.xz+(w.xz-uCam.xz)*((uPA.y-uCam.y)/(w.y-uCam.y))-uPA.xz; float s=(atan(p.y,p.x)/6.28318+.5)*17., i=floor(s);
  if(length(p)>uPK*(66.+40.*mix(hf(i),hf(mod(i+1.,17.)),s-i))) discard; }
 vec3 n=normalize(vN); vec2 px=floor(vU*8.+.001), bl=floor(vU+.0001);
 vec3 c=vK.rgb*(.84+.22*h3(vec3(px,1.))+.10*(h3(vec3(bl,5.))-.5)); vec2 q=fract(vU); c*=1.-.16*step(min(q.x,q.y),.07);
 float brilha=step(.9,vK.a);
 vec3 l=uAmb*(.80+.20*n.y)+uLuz*max(dot(n,normalize(vec3(.42,.66,.62))),0.);
 c=mix(c*l,vK.rgb*1.25,brilha*step(.95,vK.r));
 if(uPK>=0.) c=mix(c,vec3(.13,.17,.24),clamp(alto/55.,0.,.92));
 c=mix(c,uFog,clamp((length(vW)-120.)*uFogK,0.,.7));
 fragColor=vec4(c,1.);
}
