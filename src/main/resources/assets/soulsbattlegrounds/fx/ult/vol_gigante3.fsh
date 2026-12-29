#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The roof of thunder cloud over the Dawn Thor Rifle; the shot tears it open in a straight line.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
float raio(out vec3 rd){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; if(z>=1.) return 1e4; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); return length((uIV*vec4(v.xyz/v.w,1.)).xyz-uCam); }
float grao(){ return fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); }
void sai(vec3 acc, float T){ o=vec4(mix(acc,vec3(dot(acc,vec3(.3,.55,.15))),uCinza),1.-T); }
uniform vec4 uCh; uniform vec4 uRl[4];
float corpo(vec3 p, out float n){ n=texture(uN3,p*vec3(.0048,.0085,.0048)+vec3(uT*.006,0.,uT*.010)).r*.62+texture(uN3,p*.0135+vec3(0.,-uT*.012,uT*.018)).g*.27+texture(uN3,p*.034+vec3(uT*.02)).b*.11;
 float ba=64.+(texture(uN3,vec3(p.xz*.0062,.3+uT*.006)).b-.5)*46.; return ss(ba,ba+9.,p.y)*ss(108.,86.,p.y); }
// uNuvem0 = under the middle of the roof (his feet), uRumo = the way of the shot and how much farther than on the page it goes
uniform vec3 uNuvem0,uRumo; vec3 gira(vec3 v){ return vec3(dot(v.xz,vec2(uRumo.y,-uRumo.x)),v.y,dot(v.xz,uRumo.xy)-uRumo.z); }
void main(){ vec3 rd; float cena=raio(rd); vec3 cam=uCam-uNuvem0, bola=uBola-uNuvem0; o=vec4(0.); if(uCh.x<.01||abs(rd.y)<.012) return; float a=(46.-cam.y)/rd.y, b=(108.-cam.y)/rd.y; float t0=max(min(a,b),0.), t1=min(min(max(a,b),cena),t0+260.); if(t1<=t0||t0>430.) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*grao(), T=1.; vec3 acc=vec3(0.); float lim=mix(.86,.33,uCh.x);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; vec3 p=cam+rd*t; t+=dt; float n; float h=corpo(p,n); if(h<.01) continue; float D=ss(lim,lim+.15,n)*h; if(D<.01) continue;
  vec3 l=gira(p); float bo=(n-.5)*15.+sin(l.z*.11)*2.2, ax=abs(l.x)+bo, W=uCh.y*ss(4.,46.,l.z)*ss(uCh.z+8.,uCh.z-16.,l.z), be=0.;
  if(W>.4){ D*=ss(W-1.5,W+5.,ax); be=exp(-pot(max(ax-W-3.,0.)/7.,2.))*ss(0.,8.,W); } if(uCh.w>1.){ float f=length(l.xz-vec2(0.,112.))+bo; D*=ss(uCh.w-2.,uCh.w+6.,f); be=max(be,exp(-pot(max(f-uCh.w-3.,0.)/8.,2.))); } if(D<.01) continue;
  float n2=texture(uN3,(p+vec3(-7.,13.,-5.))*.0135+vec3(0.,-uT*.012,uT*.018)).g-texture(uN3,p*.0135+vec3(0.,-uT*.012,uT*.018)).g; float lu=clamp(.5-n2*2.8+(n-.5)*1.2,0.,1.); lu=mix(floor(lu*4.+.5)/4.,lu,.6);
  vec3 c=mix(vec3(.030,.032,.075),vec3(.24,.24,.40),lu*(.45+.55*ss(58.,96.,p.y))); c+=vec3(.78,.62,.38)*be*(.25+.75*lu);
  float ri=abs(texture(uN3,p*.0095+vec3(.1,0.,.6)).a-.5+(texture(uN3,p*.036).r-.5)*.24), ra=ss(.040,.008,ri);
  for(int k=0;k<4;k++){ float d=length((p-uRl[k].xyz)*vec3(1.,1.3,1.)); c+=mix(vec3(.34,.24,.95),vec3(1.15,.86,.42),exp(-d/24.))*uRl[k].w*exp(-d/30.)*(.10+.62*lu*lu)*.8; c+=vec3(1.3,1.15,.75)*ra*max(uRl[k].w-.35,0.)*exp(-d/52.); }
  c+=uCorL*uLuz*exp(-length(p-bola)/46.)*(.12+.4*lu); float fa=ss(430.,210.,t); c=mix(vec3(.135,.135,.22),c,fa); float al=1.-exp(-D*.16*dt); acc+=T*al*c; T*=1.-al; }
 sai(acc,T); }
