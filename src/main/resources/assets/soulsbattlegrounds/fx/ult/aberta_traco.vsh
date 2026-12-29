#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
// Splinters torn off as the front eats, and the spray of the first cut.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;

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
in vec4 aA,aB; uniform float uFr,uQt,uIda,uModo; uniform vec3 uOr; out float vH; void main(){ float vi=.5+.8*aB.x, ph=uT/vi+aB.y, c=floor(ph), s=fract(ph); vec3 p,D; float L,w; vH=aB.z;
 if(uModo<.5){ float a=(aA.x+h1(vec3(c,aA.y*9.,1.)))*6.2832, r=uFr+8.-26.*h1(vec3(c,aA.z*7.,2.))*s-8.*aA.w, h=(2.+46.*h1(vec3(c,aA.w*5.,3.)))*(1.-.35*s); vec3 e=vec3(cos(a),0.,sin(a)); D=normalize(-e*(1.+aA.z)+vec3(aA.y-.5,-.5+aB.w*.4,aA.w-.5)*1.1); p=uImp+e*r+vec3(0.,h,0.)+D*s*9.; L=(.25+1.1*aB.w*aB.w)*sin(s*3.1416)*step(aB.z,uQt)*ss(14.,26.,r); w=.05+.07*aA.z; }
 else { float e=1.-exp(-uIda*(2.+4.*aB.x)); D=normalize(vec3(aA.x-.5,aA.y*.9-.12,aA.z-.5)); p=uOr+D*(3.+22.*aA.w*aA.w+4.*aB.y)*e-vec3(0.,9.*uIda*uIda*(.4+aB.x),0.); D=normalize(D-vec3(0.,uIda*1.3,0.)); L=(.12+.7*aB.w*aB.w)*(1.-ss(.25+.5*aB.x,.5+.8*aB.x,uIda))*step(0.0001,uIda); w=.06+.2*aB.z*aB.z; }
 vec3 N=normalize(cross(D,vec3(.3,.8,.5))), B=cross(D,N); float t=1.-position.x*position.x; p+=D*position.x*L+(N*position.y+B*position.z)*w*t*step(.01,L); gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
