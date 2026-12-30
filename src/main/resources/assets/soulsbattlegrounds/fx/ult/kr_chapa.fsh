#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
uniform float uT,uDia; uniform vec3 uCam; uniform sampler3D uN3;
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 ki(float h){ vec3 k=mix(vec3(.98,.46,.05),vec3(1.02,.80,.20),ss(.12,.30,h)); k=mix(k,vec3(1.05,.97,.60),ss(.38,.56,h)); return mix(k,vec3(1.10,1.08,1.03),ss(.66,.84,h)); }
mat2 gi2(float a){ float c=cos(a), s=sin(a); return mat2(c,-s,s,c); }
uniform vec3 uC,uN,uX,uY; uniform float uTam,uGi,uFo,uVo,uAl,uSe; vec3 roda(float a){ return uX*cos(a)+uY*sin(a); }
in vec3 vQ,vW; out vec4 o; void main(){ if(!gl_FrontFacing) discard; float r=vQ.x, a=vQ.y; vec2 q=r*vec2(cos(a-uGi),sin(a-uGi)); vec2 e=gi2(r*2.6)*q; float n=gn(vec3(e*2.7,uSe+uT*.35)), m=gn(vec3(gi2(r*5.)*q*7.,uSe+3.)); float br=gn(vec3(cos(a)*1.3,sin(a)*1.3,uSe*3.+uGi*.13));
 float l=.58+n*.34+m*.12+br*.40*r; vec3 c=mix(vec3(.80,.79,.95),vec3(.90,.89,1.01),ss(.30,.42,l)); c=mix(c,vec3(1.01,1.,1.05),ss(.66,.76,l)); c*=mix(1.,.90,(1.-uDia));
 float fio=ss(.90,.975,r); c=mix(c,ki(.52+.4*fio),fio); float al=mix(.74+.14*ss(.4,.8,l),1.,ss(.86,.95,r));
 float arco=fract(a/6.28318+uSe), po=ss(uFo*1.06,uFo*1.06-.05,arco); float cheia=ss(.0,.16,r-(1.02-1.35*ss(.25,1.,uFo))); al*=uFo>.995?1.:po*mix(cheia,1.,fio);
 float ra=n*.5+m*.6+.55; al*=ss(-.02,.05,ra+.35*(1.-r)-(1.-uAl)*1.5); if(al<.01) discard; al*=ss(.25,.9,length(uCam-vW)); o=vec4(c*al,al); }
