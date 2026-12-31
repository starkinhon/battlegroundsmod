#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The light of Ino's moves on the world and the flower of light of the Teatro Mental on the ground (from forja/ino-remake by mod/extrair-ino.js: change the page, not this file). The sky is never touched.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt; uniform float uAltY;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uCena,uProf; uniform mat4 uIP,uIV; uniform vec4 uAltR,uCorpo[8]; uniform vec2 uLonge; uniform float uDia,uGanho,uNuvem; uniform int uCorpos; vec3 gCena;


// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
float tapa(vec3 p, vec3 b){ vec3 d=b-p; float L=length(d); d/=L; float s=1., t=.55, raio=max(uBr,.6)/L, fim=min(L-uBr*.5,(uAltR.w-p.y)/max(d.y,.015)); for(int i=0;i<13;i++){ if(t>fim||s<.02) break; vec3 q=p+d*t; vec2 m=(q.xz-uAltR.xy)/uAltR.z; if(m.x<0.||m.y<0.||m.x>1.||m.y>1.) break; float h=(texture(uAlt,m).r+uAltY); s=min(s,smoothstep(-1.,1.,(q.y-h)/(t*raio+.05))); t+=.5+t*.21; } return s; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark*uDia); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL*f*w; base*=uGanho; float br=dot(base,vec3(.3,.55,.15)); if(uTinge>.5){ float k=clamp(f*w*1.05,0.,.9), lu=mix(br*face*ao,dot(c,vec3(.3,.55,.15)),uDia); c=mix(c,uCorL*(lu*1.15+.16)+uCorL*uCorL*.12+c*.12,k); } else c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }

uniform vec4 uMand; uniform vec2 uMandC;
in vec2 vT; out vec4 o;
vec3 lugar(ivec2 p, float z){ vec4 a=uIP*vec4((vec2(p)+.5)/vec2(textureSize(uProf,0))*2.-1.,z*2.-1.,1.); return (uIV*vec4(a.xyz/a.w,1.)).xyz; }
// the face's direction, from the neighbours on the same surface (the closest in depth on each side), so the edges stay clean
vec3 face(ivec2 p, vec3 w, float z){ ivec2 T=textureSize(uProf,0)-1; float a=texelFetch(uProf,max(p-ivec2(1,0),ivec2(0)),0).r, b=texelFetch(uProf,min(p+ivec2(1,0),T),0).r, c=texelFetch(uProf,max(p-ivec2(0,1),ivec2(0)),0).r, d=texelFetch(uProf,min(p+ivec2(0,1),T),0).r;
 vec3 x=abs(a-z)<abs(b-z)?w-lugar(p-ivec2(1,0),a):lugar(p+ivec2(1,0),b)-w; vec3 y=abs(c-z)<abs(d-z)?w-lugar(p-ivec2(0,1),c):lugar(p+ivec2(0,1),d)-w; vec3 n=normalize(cross(x,y)); if(dot(n,w-uCam)>0.) n=-n; vec3 q=abs(n); if(q.x>.96) n=vec3(sign(n.x),0.,0.); else if(q.y>.96) n=vec3(0.,sign(n.y),0.); else if(q.z>.96) n=vec3(0.,0.,sign(n.z)); return n; }
void main(){ ivec2 px=ivec2(gl_FragCoord.xy); gCena=texelFetch(uCena,px,0).rgb; float z=texelFetch(uProf,px,0).r; vec3 longe=lugar(px,1.); vec3 d=normalize(longe-uCam); vec3 vW=z<1.?lugar(px,z):uCam+d*1e4; float dist=length(vW-uCam);
 bool vazio=z>=1.; float fo=.05+dist*dist*8e-6; if(!vazio&&vW.y>uNuvem-fo&&vW.y<uNuvem+4.6+fo){ vec2 m=(vW.xz-uAltR.xy)/uAltR.z; vazio=m.x<0.||m.y<0.||m.x>1.||m.y>1.||(texture(uAlt,m).r+uAltY)<vW.y-1.5; }
 if(vazio){ o=vec4(gCena,1.); return; }
 vec3 vN=face(px,vW,z); float corpo=0.; for(int i=0;i<uCorpos;i++){ vec3 q=vW-uCorpo[i].xyz; if(q.y>-.02&&q.y<uCorpo[i].w+.45&&length(q.xz)<.95&&!(q.y<.06&&vN.y>.9)) corpo=1.; }
 vec3 bl=floor(vW-vN*.5)+.5; vec3 c=ilumina(gCena,vW+vN*.01,vN,1.,1.,corpo>.5?.25:1.); if(corpo>.5) c+=gCena*uGanho*uDark*.34*(.72+.28*vN.y)+uCorL*uLuz*.05;
 float dw=length(vW.xz-uImp.xz); if(uOndaF>.003&&corpo<.5){ float k=dw-uOnda; float a=exp(-abs(k)*(k>0.?1.6:.34))*uOndaF; a*=.55+.9*texture(uN3,vec3(vW.xz*.09,uT*.2)).r; c+=uOndaC*a*1.3+vec3(1.)*a*a*.5; }
 if(uBrasa>.003&&corpo<.5&&bl.y<uImp.y+1.&&vW.y>uImp.y-uR){ float q=h1(bl+7.); float m=ss(uR*1.02,uR*.2,dw)*ss(uImp.y+1.2,uImp.y-.6,vW.y); float v=texture(uN3,floor(vW*4.)/4.*.085).g; float veio=pot(1.-abs(v-.5)*2.,10.); float a=ss(q*.75+.02,q*.75+.24,uBrasa*(.45+.75*m))*m; c=mix(c,mix(uQ1,uQ2,uBrasa*.8),a*(.42+.4*q)); c+=mix(uQ1,uQ2,.75)*veio*m*uBrasa*1.1; }

 if(uMand.y>.003&&corpo<.5&&vN.y>.5&&abs(vW.y-uImp.y)<9.){ vec2 v=(floor(vW.xz*16.-vN.xz*.5)+.5)/16.-uMandC; float r=length(v), a=atan(v.y,v.x)+uMand.w, R=uMand.z; if(r<uMand.x+3.){ float n=texture(uN3,vec3(v*.05,.2+uT*.02)).r-.5, m=texture(uN3,vec3(v*.21,uT*.05)).g-.5; float q=9.;
  { float p=abs(cos(a*2.5+.10*n)), f=R*(.30+.68*pot(p,.55)); q=min(q,abs(r-f)*(.45+.55*p)); float v1=abs(sin(a*2.5+.12*n))*r*.4; q=min(q,v1+.10+max(r-R*.80,0.)*3.+max(R*.30-r,0.)*3.); float g=abs(cos(a*2.5+1.5708)), f2=R*(.22+.42*pot(g,.7)); q=min(q,abs(r-f2)*(.5+.5*g)+.05); float d=abs(v.x*cos(uMand.w)-v.y*sin(uMand.w))+abs(v.x*sin(uMand.w)+v.y*cos(uMand.w)); q=min(q,abs(d-R*.17)*.8); q=min(q,abs(d-R*.10)*.8+.06); q=min(q,abs(r-R*1.02)+.10*(1.+3.*n)); }
  float vv=ss(uMand.x,uMand.x-2.5,r+n*3.), fr=exp(-abs(uMand.x-r-n*3.)*.8); float l=ss(.24,.07,q+m*.08), h=exp(-q*1.5); { float p=abs(cos(a*2.5+.10*n)), f=R*(.30+.68*pot(p,.55)), g=abs(cos(a*2.5+1.5708)), f2=R*(.22+.42*pot(g,.7)); h+=ss(f,f-R*.42,r)*0.+.9*ss(f-R*.38,f,r)*ss(f+.2,f-.2,r)*(.55+.9*n)+.6*ss(f2-R*.22,f2,r)*ss(f2+.2,f2-.2,r)*(.55+.9*n); } float pul=.62+.38*sin(uT*2.2-r*.7+n*4.); c=mix(c,vec3(.93,.74,1.25)*mix(1.,.8,(1.-uDia)),l*vv*uMand.y*.9*pul); c=mix(c,vec3(.50,.26,.92),min(h,1.)*vv*uMand.y*.30); c+=vec3(.36,.13,.86)*(h*vv*.30*pul+fr*.55*ss(uMand.z*1.15,uMand.z*.9,r))*uMand.y; } }
 c=mix(c,gCena,ss(uLonge.x,uLonge.y,length(vW.xz-uCam.xz)));
 o=vec4(max(c,vec3(0.)),1.); }
