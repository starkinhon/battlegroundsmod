#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The raymarched volume of this attack (half size, then laid over the picture).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }
uniform vec4 uM[2]; uniform vec3 uMd; uniform vec2 uCa; uniform vec4 uE[2]; uniform vec2 uTb,uRE;
void cauda(vec3 p, vec4 m, float f, inout float D, inout vec3 C){ if(f<.01) return; vec3 v=p-m.xyz; float a=dot(v,-uMd)/m.w; if(a<-.9||a>13.) return; vec3 pe=v+uMd*a*m.w; float q=length(pe)/m.w; if(q>2.6) return; vec3 k=vec3(pe/m.w*.24-uMd*(a*.085-uT*.55));
 float n=nz(k).r*.55+nz(k*2.3+.3).g*.3+nz(k*5.+.7).b*.15; float w=1.2-.17*a+.1*sin(a*1.7-uT*6.); float g=w-q+(n-.5)*(1.1+a*.16)-ss(.35,-.35,a)*1.3; float d=ss(0.,.16,g)*ss(6.6,3.4,a+n*2.5);
 if(d>.003){ float cal=clamp(g*1.15+.72-a*.13+(n-.5)*.95-.34,0.,1.3); vec3 c=mix(vec3(.42,.07,.03),vec3(1.,.26,.05),ss(.08,.24,cal)); c=mix(c,vec3(1.1,.56,.13),ss(.38,.5,cal)); c=mix(c,vec3(1.35,1.1,.62),ss(.72,.84,cal)); float e=d*.2*f; C=(C*D+c*e)/(D+e); D+=e; }
 float r=ss(2.2,4.5,a)*ss(13.,8.,a); if(r>.01){ vec3 u=p*.012+vec3(0.,-uT*.012,0.); float s=nz(u).g*.6+nz(u*2.6+.4).r*.4; float h=.72+.1*a-q+(s-.5)*1.7; float e=ss(0.,.3,h)*r*.05*f; if(e>.0006){ vec3 c=mix(vec3(.09,.06,.07),vec3(.42,.2,.13),ss(.5,.72,s)); C=(C*D+c*e)/(D+e); D+=e; } } }
void estouro(vec3 w, vec4 b, float tb, float R, inout float D, inout vec3 C){ if(tb<=0.||tb>8.) return; vec3 p=(w-b.xyz)/R; float rho=length(p.xz); if(rho>3.2||p.y>3.2) return;
 float ab=1.-pot(1.-clamp(tb/.42,0.,1.),2.5), ve=1.-exp(-tb*.75);
 // cogumelo: base que se arrasta, tronco e copa de fumaça em gomos, com o fogo por dentro
 vec3 k=vec3(p.x,p.y*.8-tb*.16,p.z); vec3 g3=nz(k*.13+.2).rgb-.5; k+=g3*.7; float n=nz(k*.2).r, n2=nz(k*.47+.3).g, n3=nz(k*1.1+.6).b; float gomo=1.-(abs(n-.5)*1.1+abs(n2-.5)*.75+abs(n3-.5)*.4)*1.5;
 float topo=.25+1.75*ve, copa=(.3+.72*ve)*ab; float dc=copa-length(vec3(p.x,(p.y-topo)*1.35,p.z)); float tr=(.42+.2*ss(.6,0.,p.y)-.12*ve)*ab-rho-max(p.y-topo,0.)*3.; float bs=(.62+.55*ve)*ab-length(vec3(p.x,p.y*(1.25+1.5*ve),p.z)); float f=max(max(dc,tr),bs)+(gomo-.62)*.5; float morre=ss(2.6,7.6,tb); f-=morre*(.35+.8*n2);
 float d=ss(0.,.12,f); if(d>.003){ float quente=1.32*exp(-tb*.62)-.12*p.y; float cal=clamp(quente+f*.7-(gomo-.55)*.95,0.,1.5); vec3 fu=mix(vec3(.13,.1,.1),vec3(.45,.35,.31),floor(clamp(gomo*1.25-.2+p.y*.12,0.,1.)*3.+.4)/3.); fu*=mix(vec3(1.),vec3(1.,.72,.6),uDark); vec3 c=mix(fu,vec3(.62,.13,.04),ss(.22,.36,cal)); c=mix(c,vec3(1.,.36,.07),ss(.42,.55,cal)); c=mix(c,vec3(1.15,.68,.2),ss(.68,.8,cal)); c=mix(c,vec3(1.45,1.25,.85),ss(1.,1.14,cal)); float e=d*mix(3.4,1.5,morre)/R*2.4; C=(C*D+c*e)/(D+e); D+=e; }
 // poeira empurrada pela onda, rente ao chão
 float ro=length(w.xz-b.xz)/R, an=min((3.+38.*tb)/R,2.9), pa=ss(0.,.25,tb)*(1.-ss(1.6,4.2,tb)); if(pa>.01&&p.y<.6){ float m=nz(vec3(w.x,w.y*1.3-tb*3.,w.z)*.013).g*.6+nz(w*.034+.4).r*.4; float cx=length(vec2((ro-an)*(ro>an?1.6:.42),max(p.y,0.)*2.3)); float q=.24+.12*ss(0.,1.5,tb)-cx+(m-.5)*.42-(1.-pa)*.3; float e=ss(0.,.12,q)*pa*2.6/R*2.; if(e>.0006){ vec3 c=mix(vec3(.3,.2,.16),vec3(.86,.62,.44),floor(ss(0.,.34,p.y+(m-.5)*.4)*3.+.5)/3.); c+=vec3(.9,.3,.05)*exp(-tb*2.5)*.5; C=(C*D+c*e)/(D+e); D+=e; } } }
void ponto(vec3 p, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); cauda(p,uM[0],uCa.x,D,C); cauda(p,uM[1],uCa.y,D,C); estouro(p,uE[0],uTb.x,uRE.x,D,C); estouro(p,uE[1],uTb.y,uRE.y,D,C); D*=ss(1.5,9.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
