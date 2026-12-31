#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
uniform float uDia;

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }

float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
const mat3 ROT=mat3(0.00,0.80,0.60,-0.80,0.36,-0.48,-0.60,-0.48,0.64);
float fbm3(vec3 p){ float s=0.,w=.5; for(int q=0;q<3;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
float fbm4(vec3 p){ float s=0.,w=.5; for(int q=0;q<4;q++){ s+=w*gn(p); p=ROT*p*2.03; w*=.5; } return s; }
uniform int uPal; vec3 cMi(){ return uPal==1?vec3(1.42,1.52,1.52):uPal==2?vec3(1.55,1.38,.85):uPal==3?vec3(.98,.92,.82):vec3(1.36,1.52,1.62); } vec3 cCo(){ return uPal==1?vec3(.55,.90,1.02):uPal==2?vec3(1.0,.56,.10):uPal==3?vec3(.80,.70,.57):vec3(.22,.68,1.04); } vec3 cFu(){ return uPal==1?vec3(.16,.50,.82):uPal==2?vec3(.62,.24,.02):uPal==3?vec3(.50,.41,.32):vec3(.03,.30,.92); }
vec3 lado(vec3 d){ return normalize(cross(abs(d.y)>.93?vec3(1.,0.,0.):vec3(0.,1.,0.),d)); }
float cr(float n,float k,float e){ return pot(clamp(1.-abs(n)*k,0.,1.),e); }
float noi(){ return uPal==3?mix(1.,.42,(1.-uDia)):1.; }
uniform mat4 projectionMatrix,viewMatrix; uniform vec4 uO; uniform float uH,uK,uFor,uSo,uBa; in vec3 vW; out vec4 o;
float fios(vec3 n,vec3 ax,float g,float f,float s){ vec3 a=lado(ax),b=cross(ax,a); float la=dot(n,ax),an=atan(dot(n,b),dot(n,a))-g-la*1.7; vec2 c=vec2(cos(an),sin(an)); return cr(gn(vec3(la*f+s,c*.62)+s),3.4,2.6)*ss(1.,.72,abs(la)); }
void main(){ if(gl_FrontFacing) discard; vec3 rd=normalize(vW-uCam), oc=uO.xyz-uCam; float r=uO.w, tb=dot(oc,rd); if(tb<0.) discard; vec3 q=(rd*tb-oc)/r; float p=length(q); if(p>uH) discard; float g=uK;
 vec3 X=lado(rd), Y=cross(rd,X); float an=atan(dot(q,Y),dot(q,X)); vec4 c=vec4(0.);
 float px=max(fwidth(p),.004), den=ss(1.+px,1.-px,p); if(den>0.){ float z=sqrt(max(1.-p*p,0.)); vec3 nf=q-rd*z, nb=q+rd*z; float zi=sqrt(max(.42-p*p,0.)); vec3 ni=(q-rd*zi)/.65;
  float f=fios(nf,normalize(vec3(.3,1.,.2)),g*9.,5.5,1.)+fios(nf,normalize(vec3(1.,.25,-.4)),-g*11.,6.5,7.)*.8, b=fios(nb,normalize(vec3(-.5,.6,.7)),g*10.,5.,3.)*.55, d=p<.648?fios(ni,normalize(vec3(.1,-.8,.6)),-g*14.,4.2,5.)*.75:0.;
  float mi=exp(-pot(p/(.40+.05*sin(g*23.)),2.4)), be=ss(.45,.0,z), li=ss(.26,.05,z); float s=clamp(f+b+d,0.,1.4);
  vec3 k=mix(cCo()*(.88+.25*z),cFu()*1.12,be*.55)+cMi()*(mi*1.05+s*.72*(1.-mi*.7)+li*.50); float al=clamp(.50+.28*be+.55*mi+.45*s+.3*li,0.,1.); c=vec4(k*al,al)*den; }
 if(p>1.-px){ float d=(p-1.)/(uH-1.), lg=log(p); float a1=an+lg*3.2-g*13., a2=an+lg*2.1-g*8.+2.; float w=cr(gn(vec3(vec2(cos(a1),sin(a1))*1.25,lg*1.1+3.)),3.0,2.)*.85+cr(gn(vec3(vec2(cos(a2),sin(a2))*2.6,lg*1.8+9.)),3.2,2.4)*.6; float ha=pot(max(1.-d,0.),3.2), he=ha*ss(1.,.55,d); float e=he*.62*(.75+.25*uBa)+w*pot(max(1.-d,0.),1.7)*uBa*.8; vec3 k=mix(cFu(),cCo(),.45+.4*ha)*(he*.72)+mix(cCo(),cMi(),.55)*w*pot(max(1.-d,0.),1.7)*uBa*.85; c+=vec4(k,clamp(e*.62,0.,1.))*(1.-c.a); }
 c*=uFor*(1.-uSo); if(c.a<.004) discard; vec4 cp=projectionMatrix*viewMatrix*vec4(uCam+rd*max(tb-r*.9,.1),1.); gl_FragDepth=clamp(cp.z/cp.w*.5+.5,0.,1.); o=c; }
