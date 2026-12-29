#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// What moves through the void: threads of thought with their stars, wind, mist on the water, light spiralling into the hole.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
in vec4 aA,aB; uniform vec3 uHb; uniform float uOn,uEsp; out vec2 vS; out vec4 vC; out float vT,vK;
float g(float a){ return fract(sin(a*91.7+3.1)*4317.3); }
vec3 em(float x, float u, float c){ float a0=g(c+aA.x*37.)*6.2832; if(aA.w<.5){ float r=4.5+27.*pot(g(c*1.3+aA.y*11.),1.2), an=a0+(u*(17.+14.*aB.x)-x*(4.+15.*aB.y))/r; float h=.7+11.*pot(g(c*2.1+aA.z*7.),1.5); return vec3(cos(an)*r*(1.+.07*sin(an*3.+aB.z*6.)),h+(.35+.05*r)*sin(an*2.+aB.w*6.)*.8,10.+sin(an)*r*(1.+.09*sin(an*2.+aB.x*6.))); }
 if(aA.w<1.5){ float r=13.+24.*aB.x, an=a0+u*(.55+.5*aB.y)-x*(1.+1.3*aB.z); r*=1.+.12*sin(an*3.+aB.w*9.)+.05*sin(an*7.+uT*.3); return vec3(cos(an)*r,0.,10.+sin(an)*r); }
 vec3 X=normalize(cross(uHb,vec3(0.,1.,0.))), Y=cross(X,uHb); float q=clamp(u-x*(.1+.16*aB.y),0.,1.), r=mix(4.6+2.4*aB.x,.98,pot(q,.8+.5*aB.z)), an=a0+(2.2+1.8*aB.w)*q*q; return uCam+(uHb+(X*cos(an)+Y*sin(an))*r*.153)*95.; }
// 5 = fio de pensamento, 6 = estrela na ponta dos fios
vec3 cu(float x){ vec3 m=(aA.xyz+aB.xyz)*.5, e=aB.xyz-aA.xyz; vec3 l=normalize(cross(e,vec3(.3,1.,.2))+vec3(0.,.4,0.)); float k=fract(aB.w*7.77)-.5; return mix(aA.xyz,aB.xyz,x)+l*length(e)*k*.9*4.*x*(1.-x)+vec3(sin(uT*.3+x*2.+aA.x),cos(uT*.27+aA.z+x),0.)*.25; }
void ceuVivo(){ float x=position.x; vS=vec2(x,position.y); vK=aA.w; vec3 p; float al=uOn;
 float ci=fract(aB.w)*10., ps=floor(aB.w), ph=fract(uT/9.5+ps*.171), od=fract(ci)*.42; float vi=ss(od,od+.05,ph)*ss(1.,.8,ph); if(aA.w<5.5){ p=cu(x); vec3 f=cu(x+.03); vec4 w=viewMatrix*vec4(p*vec3(1.,uEsp,1.),1.), v=viewMatrix*vec4(f*vec3(1.,uEsp,1.),1.); vec3 s=normalize(cross(normalize(v.xyz-w.xyz+vec3(1e-5)),normalize(w.xyz))); w.xyz+=s*position.y*(.04+length(w.xyz)*.005); vT=(ph-od)*11.; vC=vec4(.5+.5*sin(ps*2.4),ps,0.,vi*al); vC.a*=ss(4.,9.,-w.z); gl_Position=projectionMatrix*w; return; }
  vec4 w=viewMatrix*vec4((aA.xyz+vec3(sin(uT*.3+aA.x),cos(uT*.27+aA.z),0.)*.25)*vec3(1.,uEsp,1.),1.); vS=vec2(x*2.-1.,position.y); w.xy+=vS*(.8+.7*aB.x); vC=vec4(.5+.5*sin(ps*2.4),aB.x,0.,vi*al*ss(4.,9.,-w.z)); gl_Position=projectionMatrix*w; }
void main(){ if(aA.w>2.5){ ceuVivo(); return; } if(uEsp<0.&&aA.w>.5&&aA.w<1.5){ gl_Position=vec4(2.,2.,2.,1.); return; } float vi=aA.w<.5?1.5+2.2*aB.z:aA.w<1.5?7.+5.*aB.w:2.2+2.6*aB.y, ph=uT/vi+aA.y, c=floor(ph), u=fract(ph), x=position.x; vec3 p=em(x,u,c); vS=vec2(x,position.y); vK=aA.w; vT=aA.x*57.+c*3.1; float vd=sin(u*3.1416); p.y*=uEsp; vec4 w=viewMatrix*vec4(p,1.);
 if(aA.w>.5&&aA.w<1.5){ float al=(2.6+6.5*aB.y)*(.7+.3*sin(x*5.+aA.x*20.+uT*.4)); p.y=(position.y*.5+.5)*al; w=viewMatrix*vec4(p,1.); vC=vec4(mix(vec3(.3,.42,.62),vec3(.72,.8,.95),aB.x),(.34+.2*aB.z)*vd*uOn); }
 else { vec4 v=viewMatrix*vec4(em(x+.03,u,c)*vec3(1.,uEsp,1.),1.); vec3 d=normalize(w.xyz-v.xyz+vec3(1e-5)), s=normalize(cross(d,normalize(w.xyz))); float la=aA.w<.5?.012+.05*aB.w*aB.w:.09+.2*aB.x; w.xyz+=s*position.y*(la+length(w.xyz)*.0016)*3.; float e=aA.z; vec3 co=e<.45?vec3(.92,.96,1.):e<.75?vec3(.45,.75,1.):e<.9?vec3(.6,.95,.85):vec3(1.,.82,.52); vC=vec4(co,(aA.w<.5?.95:.8*ss(0.,.25,u)*ss(1.,.93,u))*(aA.w<.5?vd:1.)*uOn); }
 vC.a*=ss(1.4,4.,-w.z); gl_Position=projectionMatrix*w; }
