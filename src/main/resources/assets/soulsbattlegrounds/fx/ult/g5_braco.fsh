#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
float tapa(vec3 p, vec3 b){ return 1.; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }
vec3 neblina(vec3 c, vec3 wp, float cz){ float d=length(wp-uCam); float f=ss(uFog.x,uFog.y,d); vec3 v=normalize(wp-uCam); vec3 fg=mix(uFogD,uFogE,uDark); fg+=uCorL*.16*uLuz*uDark*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f); return mix(c,vec3(dot(c,vec3(.3,.55,.15)))*vec3(.95,.94,1.),uCinza*cz); }
vec3 neblina(vec3 c, vec3 wp){ return neblina(c,wp,1.); }
float faixa(float l,float n){ return mix(floor(l*n+.5)/n,l,.22); }
vec3 haki(vec3 n, vec3 w, vec3 q){ vec3 vi=normalize(uCam-w); float l=.5+.5*dot(n,normalize(vec3(-.4,.85,-.3))); l=faixa(l,3.); float gr=texture(uN3,floor(q*9.)/9.*.33+.2).r-.5; vec3 c=mix(vec3(.022,.016,.036),vec3(.17,.135,.27),l*l)*(1.+gr*.5); vec3 h=normalize(normalize(vec3(-.4,.85,-.3))+vi); c+=vec3(.62,.56,.85)*ss(.955,.97,dot(n,h))*.75; float fr=pot(1.-abs(dot(n,vi)),2.6); c+=vec3(1.05,.13,.10)*fr*.75; return c; }
vec3 pele(vec3 n, vec3 q){ float l=faixa(.5+.5*dot(n,normalize(vec3(-.4,.85,-.3))),3.); float gr=texture(uN3,floor(q*9.)/9.*.33+.2).r-.5; return mix(vec3(.83,.55,.40),vec3(1.,.835,.66),l)*(1.+gr*.12); }
// em primeira pessoa, o que está colado na câmera do dono some em pontinhos pra não tapar a visão
uniform float uPerto; void perto(vec3 w,float resta){ if(uPerto<=0.) return; ivec2 b=ivec2(gl_FragCoord.xy)&3; int m=(b.x^b.y); float d=(float(((m&1)<<3)|((b.y&1)<<2)|((m&2))|((b.y&2)>>1))+.5)/16.; if(d>mix(resta,1.,smoothstep(uPerto*.45,uPerto,length(w-uCam)))) discard; }
uniform sampler2D uAtlas; uniform float uHk,uBri; in vec2 vUv; in vec3 vW,vN,vO; in float vU; out vec4 o; 
// uSom = how much of it is only a shape against the light
uniform float uSom; void main(){ perto(vW,0.); vec4 t=texture(uAtlas,vUv); vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; vec3 c=ilumina(t.rgb,vW,n,.76+.24*n.y,1.,2.); float e=vU-uHk+(texture(uN3,vW*.55).r-.5)*.10; float k=step(0.,e); c=mix(c,haki(n,vW,vO),k); c+=vec3(1.,.2,.12)*exp(-abs(e)*70.)*.9*step(uHk,.99); c+=vec3(1.,.3,.15)*uBri*k*.25; o=vec4(neblina(c,vW,.25),1.); o.rgb=mix(o.rgb,vec3(.004,.005,.014),uSom); }
