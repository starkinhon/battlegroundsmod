#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.

// The remade mobs' blows (client/luta/LutaFx), written from the approved preview by tools/mobs/remake/mod/shaders.py.

in vec2 p;
in vec4 D;
in vec3 c;
out vec4 fragColor;
float hh(vec2 p){p=fract(p*vec2(123.34,345.45));p+=dot(p,p+34.345);return fract(p.x*p.y);}
float n2(vec2 p){vec2 i=floor(p),f=fract(p);f=f*f*(3.-2.*f);return mix(mix(hh(i),hh(i+vec2(1,0)),f.x),mix(hh(i+vec2(0,1)),hh(i+1.),f.x),f.y);}
float fb(vec2 p){return n2(p)*.53+n2(p*2.13+7.7)*.29+n2(p*4.3+3.1)*.18;}
void main() {
    float r=length(p);
    if(r>1.)discard;
    float s=D.y*3.7,f=D.x;
if(D.z>.5){float n=n2(p*2.4+s),h=1.-r-(n-.3)*.7-f*.5,A=smoothstep(0.,.14,h);
    if(A<.02)discard;
    vec3 o=mix(c*.8,c*1.12+.03,smoothstep(.05,.5,h+p.y*.25));fragColor=vec4(o*A,A*(D.w>.5?.45:1.));return;}
float w=D.y*.25,k=cos(w),q=sin(w);
    vec2 z=vec2(p.x*k-p.y*q,p.x*q+p.y*k);
    float n=fb(z*1.9+s),n3=fb(z*1.9+s+vec2(p.x*0.-.17,-.30)),h=(1.-r)*1.25+(n-.5)*1.3-f*.75,A=smoothstep(.02,.5,h)*.84*(1.-f*f);
    if(A<.01)discard;
vec3 o=c*clamp(.88+(n-n3)*.95+p.y*.14+p.x*.06,.64,1.15);
    if(D.w>.5){o=mix(c*.55,c*1.25,smoothstep(.1,.8,h));o+=vec3(.25,.18,.05)*smoothstep(.6,1.,h);}fragColor=vec4(o*A,A*(D.w>.5?.62:1.));}
