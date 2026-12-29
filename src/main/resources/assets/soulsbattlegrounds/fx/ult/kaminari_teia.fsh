#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform float uTb,uCheio,uRasga; in vec3 vO,vW; out vec4 o;
float veia(vec3 q, float la){ float a=texture(uN3,q).r-.5; float w=max(fwidth(a),.0006); return clamp(la-abs(a)/w,0.,1.); }
void main(){ vec3 n=normalize(vO); float j=floor(uTb*15.); vec3 sal=vec3(fract(j*.381),fract(j*.617),fract(j*.237)); vec3 q=n*.17+sal*.6; q+=(texture(uN3,n*.31+sal.zxy).rgb-.5)*.10; q+=(texture(uN3,n*.95+sal.yzx).rgb-.5)*.030;
 float a=abs(texture(uN3,q).r-.5), a2=abs(texture(uN3,q*2.3+.37).g-.5); float w=fwidth(a)+.0004, w2=fwidth(a2)+.0004; float corte=texture(uN3,n*.33+vec3(0.,uTb*.1,.6)).b; float vive=ss(uRasga-.10,uRasga+.05,corte+.02);
 float g=.011*vive; float l1=ss(g+w,g*.5,a), h1=ss(g*6.+w,0.,a); float g2=.006*vive; float l2=ss(g2+w2,g2*.4,a2)*ss(.06,.0,a), h2=ss(g2*6.+w2,0.,a2)*ss(.07,.0,a);
 vec3 v=normalize(uCam-vW); float fr=1.-abs(dot(n,v)); float li=max(l1,l2*.9)*vive, ha=max(h1,h2*.6)*vive; vec3 c=vec3(1.4,1.34,1.12)*li+mix(vec3(1.,.74,.2),vec3(.62,.46,1.),ss(.35,.95,fr))*ha*(1.-li)*.8; float al=max(li,ha*.42);
 float bo=ss(.6,.98,fr)*vive*.4*ss(1.,.45,uTb); c+=vec3(1.,.8,.32)*bo*(1.-al); al=max(al,bo*.6); vec3 ch=mix(vec3(1.5,1.42,1.15),vec3(1.1,.84,.3),ss(.2,.9,fr)); c=mix(c,ch,uCheio); al=mix(al,1.,uCheio); if(al<.01) discard; o=vec4(c*1.,al); }
