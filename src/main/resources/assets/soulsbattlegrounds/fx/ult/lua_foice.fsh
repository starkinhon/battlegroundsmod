#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform sampler3D uN3; uniform float uT;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
/* o que chega na cara da câmera afina até sumir, em vez de tapar a visão */ float longe(vec3 p,float h){ return ss(1.1+h*.35,3.9+h*1.3,distance(p,uCam)); } uniform sampler2D uFita; uniform vec3 uC[5],uL[4]; uniform float uF; const float PI=3.14159265;
vec3 lin(float s,int y){ float x=clamp(s,0.,1.)*127.; int i=int(min(floor(x),126.)); return mix(texelFetch(uFita,ivec2(i,y),0).xyz,texelFetch(uFita,ivec2(i+1,y),0).xyz,x-float(i)); }
// largura do corte ao longo dele: H = cabeça, cauda, meia largura, semente | L = comprimento, forma, branco de nascer, tinta | K = nasce, varre, morre, dura
float larg(float s, vec4 H, vec4 L){ if(L.y>1.5) return .62*pot(clamp((H.x-s)/.34,0.,1.),.9)*pot(ss(0.,.30,s-H.y),.7); float a=pot(clamp((H.x-s)/.36,0.,1.),.9), b=pot(clamp((s-H.y)/.52,0.,1.),1.05); a=mix(a,ss(0.,1.,a),.35); return L.y>.5?a*b*pot(max(sin(clamp(s,0.,1.)*PI),0.),.6)*1.60:a*b*1.40; }
// o corte afina só por trás: o fio de fora segue liso no arco dele até a ponta. gro = grossura da cunha: zero no fio, vinco no meio
float desl(float s,vec4 H,vec4 L){ float l=1.-larg(s,H,L); return L.y>1.5?0.:l*H.z*(l<0.?1.:.72); } float gro(float q){ return q>0.?1.-q:.12+.88*(1.+q); }
// crista da onda de chão: pontas tortas que crescem pra frente, cada uma da sua altura
float crista(float s,vec4 H,vec4 L){ float k=s*max(L.x*1.7,5.)+H.w*3., i=floor(k), f=k-i, b=.55+.3*h1(vec3(i,H.w,8.)); return (.35+.65*h1(vec3(i,H.w,5.)))*pot(f<b?f/b:(1.-f)/(1.-b),1.7); }
void base(float s,int y,out vec3 p,out vec3 tg,out vec3 ac,out vec3 nn){ p=lin(s,y); tg=normalize(lin(s+.012,y)-lin(s-.012,y)+1e-6); ac=lin(s,y+1); nn=normalize(cross(tg,ac)+1e-6); ac=normalize(cross(nn,tg)); vec4 G=texelFetch(uFita,ivec2(131,y),0); float up=texelFetch(uFita,ivec2(128,y+1),0).x; mat2 g=mat2(cos(G.z),sin(G.z),-sin(G.z),cos(G.z)); p.xz=G.xy+g*(p.xz-G.xy); p.y+=up; tg.xz=g*tg.xz; ac.xz=g*ac.xz; nn.xz=g*nn.xz; }
vec3 tom(float h,vec3 c[5]){ float f=max(fwidth(h),.012); vec3 k=mix(c[0],c[1],ss(.10-f,.10+f,h)); k=mix(k,c[2],ss(.30-f,.30+f,h)); k=mix(k,c[3],ss(.56-f,.56+f,h)); return mix(k,c[4],ss(.80-f,.80+f,h)); }
in vec4 vS; in vec3 vN,vW,vX; flat in vec4 vM; out vec4 o; void main(){ float px=fwidth(vS.y), u=vS.x,q=vS.y,se=vM.w,k=vM.z; float n1=gn(vec3(u*3.1+se,q*1.6-uT*.25,se*3.)), n2=gn(vec3(u*6.+se,q*4.4,se*5.+2.)); float ti=0.; if(k>0.){ if(abs(u)+n1*.5+n2*.25>1.75-1.95*ss(.25,1.,k)) discard; ti=ss(0.,.18,k*3.2+abs(u)*.6-1.+n1*.4); }
 vec3 L0=normalize(vec3(-.35,.85,-.3)), N=normalize(normalize(vX)*sign(vS.w)+normalize(vN)*(q>0.?.6:-.45)), V=normalize(uCam-vW); float lu=.5+.5*dot(N,L0), sp=pot(max(dot(reflect(-V,N),L0),0.),14.), ri=gn(vec3(u*1.3+se,q*11.,se*3.)); float h=(q>0.?.56+.22*q:.34+.16*q)+.34*(lu-.5)+ri*.30+n1*.12; vec3 c=mix(uL[1],uL[2],ss(.22,.62,h)); c=mix(c,uL[3],ss(.60,.95,h)); c=mix(c,uL[1]*.85,.75*ss(-.1,-1.,q-ri*.5)); c+=uL[2]*sp*.6; c=mix(c,uL[3]*1.2,max(1.-ss(.10,.17+px*1.5,1.-q),.5*ss(.45,.1,1.-q))); c=mix(c,uL[1]*.8,ti*.8); c+=uL[1]*ti*(1.-ti)*1.6; o=vec4(c,1.); }
