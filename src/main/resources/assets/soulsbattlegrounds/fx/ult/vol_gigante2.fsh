#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// The stomp: a crown of earth and fire that opens up and out, and a wave of dust along the ground.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }
vec3 limpa(vec3 c){ return vec3(isnan(c.r)||isinf(c.r)?0.:c.r,isnan(c.g)||isinf(c.g)?0.:c.g,isnan(c.b)||isinf(c.b)?0.:c.b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uCinza,uLuz2,uAlc2,uSombF,uTreme;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
uniform sampler2D uProf; uniform mat4 uIP,uIV; uniform vec4 uVS; uniform float uPiso; uniform int uPassos; in vec2 vT; out vec4 o;
vec4 nz(vec3 p){ return texture(uN3,p); }
uniform float uTb; uniform vec3 uImp0; float eoo(float x){ x=1.-clamp(x,0.,1.); return 1.-x*x*x; }
void ponto(vec3 w, float t, out float D, out vec3 C){ D=0.; C=vec3(0.); float tb=uTb; vec3 p=w-uImp0; if(p.y<-9.) return; float rho=length(p.xz), an=atan(p.z,p.x); vec2 di=p.xz/max(rho,.01);
 vec3 k=vec3(p.x-di.x*tb*16.,p.y-tb*15.,p.z-di.y*tb*16.)*.0125; k+=(nz(k*.7+.2).rgb-.5)*.30; float a=nz(k).r, b=nz(k*2.2+.3).g, e=nz(k*4.9+.6).b; float bo=1.-(abs(a-.5)*1.3+abs(b-.5)*.95+abs(e-.5)*.45)*1.5;
 float de=nz(vec3(di*.21,.35)).g+.6*nz(vec3(di*.62,.8)).r; float ab=eoo(tb/.75), H=(12.+50.*ss(.55,1.05,de))*eoo(tb/.55)*(1.-.45*ss(.7,1.8,tb)); float mor=ss(.55,1.75,tb);
 float rc=5.+19.*ab+max(p.y,0.)*(.36+.18*tb), co=1.-length(vec2((rho-rc)/(5.+3.5*ab+p.y*.06),max(p.y-H*.62,0.)/(H*.38+.01)))+(bo-.60)*1.5-mor*1.5;
 float fr=16.+62.*eoo(tb/1.5), x=(rho-fr)/(rho>fr?4.:15.), h=(p.y-2.)/(6.+4.*b), po=1.-length(vec2(x,max(h,0.)))+(bo-.62)*1.4-ss(.8,2.1,tb)*1.5;
 float g=max(co,po); float q=ss(0.,.2,g); if(q<.004) return; float lu=clamp(.42+(bo-.55)*1.9+p.y*.008,0.,1.); lu=floor(lu*4.+.5)/4.; C=mix(vec3(.24,.19,.20),vec3(.98,.86,.68),lu);
 // quente por dentro, em faixas: branco, amarelo, laranja, brasa e aí vira poeira
 float ca=ss(.05,.75,g+(bo-.6)*.9)*(1.25-tb*1.15)+.35*exp(-tb*5.)-max(p.y,0.)*.006; ca=floor(clamp(ca,0.,1.)*5.+.5)/5.; vec3 fo=mix(vec3(.46,.10,.07),vec3(1.,.34,.07),ss(.1,.4,ca)); fo=mix(fo,vec3(1.,.70,.20),ss(.4,.7,ca)); fo=mix(fo,vec3(1.1,1.02,.80),ss(.7,1.,ca)); C=mix(C*.9,fo,ss(.08,.25,ca)); C+=vec3(.05,.30,.50)*exp(-tb*1.8)*ss(.25,.0,g)*.5; D=q*.30*ss(1.5,8.,t); }
void main(){ vec4 a=uIP*vec4(vT*2.-1.,1.,1.); vec3 rd=normalize(mat3(uIV)*(a.xyz/a.w)); float z=texture(uProf,vT).r; vec4 v=uIP*vec4(vT*2.-1.,z*2.-1.,1.); vec3 wp=(uIV*vec4(v.xyz/v.w,1.)).xyz; float cena=z>=1.?1e4:length(wp-uCam);
 vec3 oc=uCam-uVS.xyz; float b=dot(oc,rd), c=dot(oc,oc)-uVS.w*uVS.w, h=b*b-c; o=vec4(0.); if(h<0.) return; h=sqrt(h); float t0=max(-b-h,0.), t1=min(-b+h,cena); if(rd.y<0.) t1=min(t1,(uCam.y-uPiso)/-rd.y); if(rd.y>0.&&uCam.y<uPiso) t0=max(t0,(uPiso-uCam.y)/rd.y); if(t1<=t0) return;
 float dt=(t1-t0)/float(uPassos), t=t0+dt*fract(52.98*fract(dot(gl_FragCoord.xy,vec2(.0671,.00584)))); float T=1.; vec3 acc=vec3(0.);
 for(int i=0;i<110;i++){ if(i>=uPassos||T<.03) break; float D=0.; vec3 C=vec3(0.); ponto(uCam+rd*t,t,D,C); t+=dt; if(D>.0004){ float al=1.-exp(-D*dt); acc+=T*al*C; T*=1.-al; } }
 o=vec4(acc,1.-T); o=vec4(mix(o.rgb,vec3(dot(o.rgb,vec3(.3,.55,.15))),uCinza),o.a); }
