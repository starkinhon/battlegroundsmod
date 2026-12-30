#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// Kokushibo's cuts: thin blades, a wedge with a crease in the middle and a white edge that goes to nothing (from forja/kokushibo-remake by extrair-lua.js: change the page, not this file).
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform mat4 projectionMatrix,viewMatrix; in vec3 position;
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
out vec4 vS; out vec3 vN,vW,vX; out float vG; flat out vec4 vH,vL; void main(){ int y=gl_InstanceID*2; vec4 H=texelFetch(uFita,ivec2(128,y),0), L=texelFetch(uFita,ivec2(129,y),0); float s=mix(H.y,min(H.x,1.),position.x), q=cos(position.y), h=sin(position.y); vec3 p,tg,ac,nn; base(s,y,p,tg,ac,nn);
 float lon=s*L.x*4.5, lg=longe(p,H.z), w=lg*larg(s,H,L)*H.z, on=L.y>1.5?1.:0.; float th=w*mix(.043,.15,on)*gro(q), sg=abs(h)<.01?0.:sign(h); th=max(th,distance(p,uCam)*.0009*gro(q)); float cu=(H.w-floor(H.w)>.5?1.:-1.)*w*.07*pot(.5-.5*q,2.); vec3 n=normalize(ac*q+nn*sg*.6+1e-5); p+=ac*(q*w+desl(s,H,L)*lg)+nn*(sg*th+cu); if(L.y>1.5){ p-=ac*(H.z-w+.7); float u=max(q,0.); u*=u; float cr=crista(s,H,L); p+=ac*u*w*1.9*cr+tg*u*w*.9*cr; }

 vS=vec4(s,q,lon,w/max(H.z,1e-4)); vH=H; vL=L; vN=ac; vX=nn; vG=sg; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
