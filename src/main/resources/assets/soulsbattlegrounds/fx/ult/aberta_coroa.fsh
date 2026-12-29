#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
uniform float uVerm,uNanq,uCw[12]; uniform vec4 uCa[12],uCb[12]; uniform int uNC; uniform float uMaos,uInv;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 vermelho(float l){ vec3 r=mix(vec3(.03,.0,.01),vec3(.34,.006,.026),ss(.05,.4,l)); r=mix(r,vec3(.78,.05,.045),ss(.34,.74,l)); return mix(r,vec3(1.,.5,.4),ss(.8,1.06,l)); }
vec3 tinta(float l){ return mix(mix(vec3(.018),vec3(.42),ss(.2,.25,l)),vec3(.95),ss(.44,.5,l)); }
vec3 grada(vec3 c, float k){ float l=dot(c,vec3(.3,.55,.15)); c=mix(c,vermelho(l),uVerm*k); return mix(c,tinta(l),uNanq*ss(0.,.3,k)); }
// linha preta de contorno branco fino onde o corte passa
vec3 cortes(vec3 c, vec3 p){ if(uNC<1) return c; float px=distance(p,uCam)*.0011; for(int i=0;i<12;i++){ if(i>=uNC) break; float w=uCw[i]; if(w<.001) continue; float q=length(p-uCb[i].xyz)/uCb[i].w; if(q>1.) continue; float s=abs(dot(uCa[i].xyz,p)-uCa[i].w), k=(1.-q*q)*w; float a=k+px*1.1, b=a+px*1.25; float vv=ss(.004,.03,k); c=mix(c,vec3(1.),ss(b+px*.5,b-px*.5,s)*vv); c=mix(c,vec3(.01),ss(a+px*.5,a-px*.5,s)*vv); } return c; }
// tracinhos de nanquim: cada casa tem o seu, com rumo, tamanho e lugar próprios
float traco(vec2 p, float sem, float an){ float s=sin(an), k=cos(an); vec2 q=vec2(k*p.x+s*p.y,-s*p.x+k*p.y)*vec2(.62,3.1); q.x+=h1(vec3(floor(q.y),sem,2.))*7.; vec2 c=floor(q), f=q-c; float l=.25+.7*h1(vec3(c,sem)), o=(1.-l)*h1(vec3(c,sem+3.)), u=(f.x-o)/l; if(u<0.||u>1.) return 0.; float w=(.08+.26*h1(vec3(c,sem+5.)))*pot(max(4.*u*(1.-u),0.),.6); float y=abs(f.y-.5-.3*(h1(vec3(c,sem+7.))-.5)-(u-.5)*.25*(h1(vec3(c,sem+8.))-.5)); return ss(w+.05,w-.05,y)*step(.22,h1(vec3(c,sem+9.))); }
// quando a frente do golpe chega neste bloco: 0 = bola abrindo, 1 = Decadência correndo pelo chão e subindo, 2 = ao longo do tiro
float frente(vec3 bl){ if(uForma==3){ float n=(texture(uN3,vec3(bl.xz*.017,.3)).r-.5)*38.+(texture(uN3,vec3(bl.xz*.05,bl.y*.03+.6)).g-.5)*30.+h1(bl)*2.5; return max(length(bl.xz-uImp.xz)+n*ss(10.,40.,length(bl.xz-uImp.xz)),1.); } if(uForma==1){ float n=(texture(uN3,bl*.1125+.9).r-.5)*2.2, v=1.-abs(texture(uN3,bl*.0275+.4).g-.5)*2.4; return length(bl.xz-uImp.xz)*(.93+.2*n-.16*v*v)+max(bl.y-uImp.y,0.)*2.; } if(uForma==2) return dot(bl-uImp,uEixo)+h1(bl)*1.5; return length((vec3(bl.x,max(bl.y,uRaso),bl.z)-uImp)*vec3(1.,uEsc,1.))+h1(bl)*1.6; }
uniform float uK,uNeg; uniform vec4 uCo; in vec3 vP,vW; out vec4 o; void main(){ vec3 q=vec3(cos(vP.x),sin(vP.x),0.)*uCo.z*.1; float h=vP.y; float n=texture(uN3,q*2.6+vec3(0.,0.,h*.55-uT*.9)).r*.5+texture(uN3,q*7.+vec3(0.,0.,h*1.5-uT*1.6)).g*.32+texture(uN3,q*17.+vec3(0.,0.,h*3.4-uT*2.2)).b*.18; float corte=.36+.3*h+.24*uK*uK; float d=n-corte; if(d<0.) discard; float g=ss(0.,.022,d); vec3 c=mix(vec3(.04),vec3(.98),g); float s2=texture(uN3,q*5.+vec3(.3,.1,h*1.2-uT*1.2)).b; c=mix(c,vec3(.62),ss(.52,.55,s2)*g*.8); if(uNeg>.5){ c=mix(vec3(.97),vec3(.03),ss(.012,.03,d)); c=mix(c,vec3(.97),ss(.022,.008,abs(s2-.52))*g); } o=vec4(grada(c,1.),1.); }
