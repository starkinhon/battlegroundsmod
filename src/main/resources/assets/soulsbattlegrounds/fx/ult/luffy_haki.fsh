#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); }
uniform vec3 uCam;
uniform sampler3D uN3; uniform float uT,uNoite,uEscuro;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
float gn(vec3 p){ return (texture(uN3,p*.125).r-.5)*2.47; }
vec3 hk4(vec3 n, vec3 w, vec3 q, float s, float g){ vec3 L=normalize(vec3(-.4,.85,-.3)), vi=normalize(uCam-w); float d=dot(n,L); vec3 c=d>.4?vec3(.125,.028,.04):d>-.1?vec3(.058,.016,.024):vec3(.020,.007,.011); float ve=1.-ss(.012,.05,abs(gn(q*2.6+s))); c=mix(c,vec3(.62,.06,.09),ve*.7); c=mix(c,vec3(.92,.07,.13),g); float sp=pot(max(dot(n,normalize(L+vi)),0.),38.); c=mix(c,vec3(.9,.28,.32),step(.4,sp)*.75); c=mix(c,vec3(1.,.90,.90),step(.85,sp)); float r=1.-max(dot(n,vi),0.); c=mix(c,vec3(.72,.05,.09),ss(.66,.76,r)*.9); return c*mix(1.,.62,uNoite); }
uniform float uSe,uQe; in vec3 vW,vN,vO; in float vG; out vec4 o; uniform float uPerto; void perto(vec3 w){ if(uPerto<=0.) return; ivec2 b=ivec2(gl_FragCoord.xy)&3; int m=(b.x^b.y); float d=(float(((m&1)<<3)|((b.y&1)<<2)|((m&2))|((b.y&2)>>1))+.5)/16.; if(d>smoothstep(uPerto*.45,uPerto,length(w-uCam))) discard; }
void main(){ perto(vW); vec3 n=normalize(vN); if(!gl_FrontFacing) n=-n; o=vec4(hk4(n,vW,vO*uQe,uSe,ss(.45,.8,vG)),1.); }
