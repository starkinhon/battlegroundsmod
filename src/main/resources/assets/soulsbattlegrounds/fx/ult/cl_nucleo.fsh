#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; uniform vec3 uCo,uFu;  vec3 cMi(){ return uPal==9?min(vec3(1.45)+uCo*.28,vec3(1.75)):uPal==1?vec3(1.62,1.12,.88):uPal==3?vec3(1.72,1.45,1.80):uPal==4?vec3(1.75,1.62,1.05):uPal==5?vec3(1.70,1.20,.62):vec3(1.42,1.62,1.70); } vec3 cCo(){ return uPal==9?uCo:uPal==1?vec3(.92,.085,.04):uPal==3?vec3(.66,.12,1.05):uPal==4?vec3(1.05,.70,.04):uPal==5?vec3(1.02,.28,.03):uPal==2?vec3(.24,.70,.98):vec3(.03,.60,.98); } vec3 cFu(){ return uPal==9?uFu:uPal==1?vec3(.72,.015,.015):uPal==3?vec3(.34,.01,.86):uPal==4?vec3(.95,.42,.0):uPal==5?vec3(.80,.06,.01):vec3(.01,.20,.90); }
vec4 luz(float e,float fo,float fio){ float mi=exp(-pot(e/.50,3.)), co=exp(-pot(e/.98,2.6)), ha=pot(max(1.-e/fo,0.),2.6); float ve=uPal==1?1.:uPal==9?.5:uPal>=3?.62:0.; mi=mix(mi,exp(-pot(e/.40,2.6)),ve); vec3 c=cMi()*mi*1.5+cCo()*co*(.62+.95*fio)*(1.-.55*mi)+cMi()*fio*fio*co*mix(.55,.22,ve)+mix(cFu(),cCo(),.45)*ha*.60; return vec4(c,clamp(mi*.95+co*(mix(.50,.88,ve)+.25*fio)+ha*mix(.26,.52,ve),0.,1.)); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
uniform mat4 projectionMatrix,viewMatrix; uniform vec4 uO; uniform vec3 uDi,uCA,uCB,uFA,uFB; uniform float uK,uM,uFo,uAp; in vec3 vW; out vec4 o; void main(){ if(gl_FrontFacing) discard; vec3 rd=normalize(vW-uCam), oc=uO.xyz-uCam; float r=uO.w, tb=dot(oc,rd); if(tb<0.) discard; vec3 q=(rd*tb-oc)/r; float p=length(q); if(p>3.36) discard; vec3 n=normalize(q-rd*sqrt(max(1.-p*p,.02)));
 float g1=gn(n*1.8+vec3(uK*1.3,-uK*1.7,uK)), g2=gn(n*4.2-vec3(0.,uK*2.6,uK*1.2)); float al=dot(p<1.?n:q,uDi), dv=al-uM*.55+.32*g1+.16*g2, m=ss(-.10,.10,dv); vec3 co=mix(uCA,uCB,m), fu=mix(uFA,uFB,ss(-.7,.7,dot(q,uDi)-uM*.5+.2*g1));
 float f=pot(clamp(1.-abs(g1)*2.6,0.,1.),2.4)*.7+pot(clamp(1.-abs(g2)*2.7,0.,1.),3.)*.5, e=p/(1.+.12*g1+.05*g2); float mi=exp(-pot(e/(.42+.10*uAp),2.6)), cp2=exp(-pot(e/.96,3.2)), ha=pot(max(1.-e/3.2,0.),2.8); float bo=exp(-pot(dv*7.,2.))*cp2; vec3 br=vec3(1.62,1.60,1.66); vec3 c=br*(mi*1.45+bo*.8)+co*cp2*(.60+.95*f)*(1.-.5*mi)+br*f*f*cp2*.4+fu*ha*(.62+.4*uAp); float a=clamp(mi*.95+cp2*(.62+.25*f)+bo*.4+ha*.34,0.,1.);
 float w=atan(dot(q,normalize(cross(rd,uDi)+1e-4)),dot(q,normalize(uDi-rd*dot(uDi,rd)+1e-4))); float ra=pot(max(gn(vec3(w*2.6,uK*.9,3.)),0.),2.)*2.6*pot(max(1.-e/3.2,0.),1.5)*ss(.7,1.2,e); c+=fu*ra*.55; a=max(a,ra*.22); vec4 k=vec4(c,a)*ss(3.36,2.4,p)*uFo; if(k.a<.003) discard; vec4 z=projectionMatrix*viewMatrix*vec4(uCam+rd*max(tb-r*.9,.1),1.); gl_FragDepth=clamp(z.z/z.w*.5+.5,0.,1.); o=k; }
