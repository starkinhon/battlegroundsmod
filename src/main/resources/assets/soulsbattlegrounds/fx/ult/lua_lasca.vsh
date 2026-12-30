#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// What the cuts throw off when they are born and drip when they tear (from forja/kokushibo-remake by extrair-lua.js: change the page, not this file).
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
in vec4 aA; in vec4 aB; in vec2 aC; out vec2 vC; out vec3 vW; flat out vec2 vK; float inv(float x){ return x<.5?pot(x/4.,.33333):1.-pot(2.*(1.-x),.33333)*.5; }
void main(){ int y=int(aA.x+.5)*2; vec4 H=texelFetch(uFita,ivec2(128,y),0), L=texelFetch(uFita,ivec2(129,y),0), K=texelFetch(uFita,ivec2(130,y),0); float s=aA.y, tin=step(.5,aA.z), tb=tin>.5?K.z+K.w*inv(s):K.x+K.y*(1.-pot(1.-min(s,.999),.33333)), q=uF-tb, vi=tin>.5?.40+.55*aB.x:.16+.38*aB.x; vC=aC; vK=vec2(tin,0.); vW=vec3(0.); float k=q/vi; if(H.z<=0.||q<0.||k>1.||s>H.x+.02){ gl_Position=vec4(2.,2.,2.,1.); return; } vK.y=k;
 vec3 p,tg,ac,nn; base(s,y,p,tg,ac,nn); vec4 H0=vec4(1.2,-.3,H.zw); float w=larg(s,H0,L)*H.z, S=sqrt(H.z); p+=ac*(aA.w*2.-1.)*w; float e=1.-exp(-q*(tin>.5?3.:7.)); vec3 ve=tin>.5?ac*(aA.w*2.-1.)*(.6+aB.y)+nn*(aB.z-.5)*1.6+tg*.7*aB.w:(ac*(.4+1.4*aB.y)*(aB.z>.35?1.:-1.)+tg*(1.2+1.8*aB.w)+nn*(aB.z-.5)*1.4)*1.3; p+=ve*e*S*1.15; if(tin>.5) p.y-=q*q*(1.6+4.*aB.y);
 float sz=(tin>.5?.055+.20*aB.w*aB.w:.05+.15*aB.w*aB.w)*S*longe(p,.0)*pot(1.-k,.55)*ss(0.,.06,k+.02); vec3 X=normalize(tin>.5?mix(tg,ve+vec3(0.,-q*5.,0.),min(1.,q*4.)):ve), Y=normalize(cross(X,normalize(nn+.7*vec3(sin(aB.x*40.+q*6.),cos(aB.y*40.+q*5.),sin(aB.z*40.))))); p+=(X*position.x*(tin>.5?1.9:2.3)+Y*position.y)*sz; vW=p; gl_Position=projectionMatrix*viewMatrix*vec4(p,1.); }
