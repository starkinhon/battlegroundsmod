#version 150
// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
// GENERATED from the approved preview by forja/sukuna-aberta-v2/mod/extrair-aberta.js: change it there, not here.
float pot(float a,float b){ return pow(max(abs(a),1e-7),b); } vec2 pot(vec2 a,vec2 b){ return pow(max(abs(a),1e-7),b); } vec3 pot(vec3 a,vec3 b){ return pow(max(abs(a),1e-7),b); }

uniform float uT,uBr,uLuz,uAlc,uDark,uRedem,uFrente,uOnda,uOndaF,uBrasa,uR,uBuraco,uVento; uniform vec3 uCam,uBola,uCorL,uImp,uGoku; uniform vec2 uFog; uniform sampler3D uN3; uniform sampler2D uAlt;
uniform int uForma; uniform vec3 uEixo,uAmb,uFogD,uFogE,uBola2,uCorL2,uSombD,uOndaC,uQ1,uQ2; uniform vec4 uSomb; uniform float uRacha,uRachaF,uRaso,uEsc,uDes,uTinge,uCinza,uLuz2,uAlc2,uSombF,uTreme;
uniform float uVerm,uNanq,uCw[12]; uniform vec4 uCa[12],uCb[12]; uniform int uNC; uniform float uMaos,uInv;
float h1(vec3 p){ p=fract(p*.1031); p+=dot(p,p.zyx+31.32); return fract((p.x+p.y)*p.z); }
float ss(float a,float b,float x){ return smoothstep(a,b,x); }
vec3 vermelho(float l){ vec3 r=mix(vec3(.03,.0,.01),vec3(.34,.006,.026),ss(.05,.4,l)); r=mix(r,vec3(.78,.05,.045),ss(.34,.74,l)); return mix(r,vec3(1.,.5,.4),ss(.8,1.06,l)); }
vec3 tinta(float l){ return mix(mix(vec3(.018),vec3(.42),ss(.2,.25,l)),vec3(.95),ss(.44,.5,l)); }
vec3 grada(vec3 c, float k){ float l=dot(c,vec3(.3,.55,.15)); c=mix(c,vermelho(l),uVerm*k); return mix(c,tinta(l),uNanq*ss(0.,.3,k)); }
// linha preta de contorno branco fino onde o corte passa
vec3 cortes(vec3 c, vec3 p){ if(uNC<1) return c; float px=distance(p,uCam)*.0011; for(int i=0;i<12;i++){ if(i>=uNC) break; float w=uCw[i]; if(w<.001) continue; float q=length(p-uCb[i].xyz)/uCb[i].w; if(q>1.) continue; float s=abs(dot(uCa[i].xyz,p)-uCa[i].w), k=(1.-q*q)*w; float a=k+px*1.1, b=a+px*1.25; float vv=ss(.004,.03,k); c=mix(c,vec3(1.),ss(b+px*.5,b-px*.5,s)*vv); c=mix(c,vec3(.01),ss(a+px*.5,a-px*.5,s)*vv); } return c; }
// tracinhos de nanquim: cada casa tem o seu, com rumo, tamanho e lugar próprios
float traco(vec2 p, float sem, float an){ float s=sin(an), k=cos(an); vec2 q=vec2(k*p.x+s*p.y,-s*p.x+k*p.y)*vec2(.62,3.1); q.x+=h1(vec3(floor(q.y),sem,2.))*7.; vec2 c=floor(q), f=q-c; float l=.25+.7*h1(vec3(c,sem)), o=(1.-l)*h1(vec3(c,sem+3.)), u=(f.x-o)/l; if(u<0.||u>1.) return 0.; float w=(.08+.26*h1(vec3(c,sem+5.)))*pot(max(4.*u*(1.-u),0.),.6); float y=abs(f.y-.5-.3*(h1(vec3(c,sem+7.))-.5)-(u-.5)*.25*(h1(vec3(c,sem+8.))-.5)); return ss(w+.05,w-.05,y)*step(.22,h1(vec3(c,sem+9.))); }
// quando a frente do golpe chega neste bloco: 0 = bola abrindo, 1 = Decadência correndo pelo chão e subindo, 2 = ao longo do tiro
float frente(vec3 bl){ if(uForma==3){ float n=(texture(uN3,vec3(bl.xz*.017,.3)).r-.5)*38.+(texture(uN3,vec3(bl.xz*.05,bl.y*.03+.6)).g-.5)*30.+h1(bl)*2.5; return max(length(bl.xz-uImp.xz)+n*ss(10.,40.,length(bl.xz-uImp.xz)),1.); } if(uForma==1){ float n=(texture(uN3,bl*.1125+.9).r-.5)*2.2, v=1.-abs(texture(uN3,bl*.0275+.4).g-.5)*2.4; return length(bl.xz-uImp.xz)*(.93+.2*n-.16*v*v)+max(bl.y-uImp.y,0.)*2.; } if(uForma==2) return dot(bl-uImp,uEixo)+h1(bl)*1.5; return length((vec3(bl.x,max(bl.y,uRaso),bl.z)-uImp)*vec3(1.,uEsc,1.))+h1(bl)*1.6; }

// luz da bola: cai com a distância, respeita a face do bloco e é tapada pelo que estiver no caminho (mapa de alturas)
float tapa(vec3 p, vec3 b){ return 1.; }
vec3 ilumina(vec3 base, vec3 wp, vec3 n, float face, float ao, float sombra){
  vec3 amb=mix(vec3(1.),uAmb,uDark); base=mix(base,vec3(dot(base,vec3(.3,.55,.15))),uDes*uDark);
  if(uSombF>.003){ vec3 v=wp-uSomb.xyz; float a=dot(v,uSombD); float q=length(v-uSombD*a); amb*=mix(vec3(1.),vec3(.2,.17,.22),uSombF*step(0.,a)*(1.-ss(uSomb.w*.6,uSomb.w*(1.05+a*.004),q))); }
  vec3 c=base*face*ao*amb;
  if(uLuz>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola-p; float d=max(length(L)-uBr*.7,.5); float nl=dot(n,normalize(L)); float f=uLuz/(1.+d*d/(uAlc*uAlc)*2.6)*ss(uAlc*4.2,uAlc*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL*f*w; float br=dot(base,vec3(.3,.55,.15)); if(uTinge>.5){ float k=clamp(f*w*1.05,0.,.9), lu=dot(c,vec3(.3,.55,.15)); c=mix(c,uCorL*(lu*1.15+.16)+uCorL*uCorL*.12+c*.12,k); } else c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  if(uLuz2>.003){ vec3 p=(floor(wp*16.+n*.5)+.5)/16.; vec3 L=uBola2-p; float d=max(length(L)-.4,.5); float nl=dot(n,normalize(L)); float f=uLuz2/(1.+d*d/(uAlc2*uAlc2)*2.6)*ss(uAlc2*4.2,uAlc2*1.2,d); if(sombra>1.5||(sombra>.1&&sombra<.5)) f/=1.+f*.8; else if(f>.8) f=.8+.4*(1.-exp(-(f-.8)/.4)); float s=sombra>.5&&f>.03?tapa(p+n*.12,uBola2):1.; float w=(max(nl,0.)*.85+.15*ss(-.6,.4,nl))*mix(.16,1.,s); vec3 e=uCorL2*f*w; float br=dot(base,vec3(.3,.55,.15)); c+=mix(base,vec3(br),.74)*e*(sombra>1.5||(sombra>.1&&sombra<.5)?.95:2.1)*ao+e*.055*ao; }
  return c; }
vec3 neblina(vec3 c, vec3 wp, float cz){ float d=length(wp-uCam); float f=ss(uFog.x,uFog.y,d); vec3 v=normalize(wp-uCam); vec3 fg=mix(uFogD,uFogE,uDark); fg+=uCorL*.16*uLuz*uDark*pot(max(dot(v,normalize(uBola-uCam)),0.),6.); c=mix(c,fg,f); return grada(c,cz); }
// o preto do Sukuna invadindo: pinta o mundo por distância dele, com a frente em espinhos correndo no chão e subindo parede. Gente não passa por aqui
float invEsp(float a, float N, float se){ float x=(a/6.28318+.5)*N, i=floor(x), f=fract(x)-.5; float c=(h1(vec3(i,se,1.))-.5)*.5, w=.2+.3*h1(vec3(i,se,2.)), k=h1(vec3(i,se,3.)); return pot(clamp(1.-abs(f-c)/w,0.,1.),1.8)*(.1+k*k); }
vec3 invade(vec3 c, vec3 wp){ if(uInv<.01) return c; vec3 q=wp-vec3(0.,.6,0.); float r=length(q), x=r/uInv, a=atan(q.z,q.x)+.16*sin(x*2.6+1.)+.05*sin(x*7.); a=mod(a+3.14159,6.28318)-3.14159; float e=max(invEsp(a,19.,3.)*1.25,invEsp(a,41.,9.)*.7); float l=uInv*(.86+e)-r, w=.004+distance(wp,uCam)*.0022; if(r<uInv*.8||distance(uCam,vec3(0.,1.2,0.))<uInv*mix(.46,1.,ss(5.,32.,uInv))) l=9.; float red=w*2.2+.006*min(r,20.); c=mix(c,vec3(1.,.09,.05),ss(-w,0.,l)); return mix(c,vec3(0.),ss(red-w,red+w,l)); }
vec3 neblina(vec3 c, vec3 wp){ return invade(neblina(c,wp,1.),wp); }
uniform float uSant,uMolha,uTampa,Lampada,Claro; uniform vec3 LuzDir,Chave,Cima,Baixo,Rim,RimDir; float Tinta; in vec3 vW,vN,vV,vO; in vec4 vC; in vec2 vF; flat in int vM; out vec4 o;
#define Mat float(vM)
// ruído e luz comuns a todos os modelos esculpidos (o mesmo texto entra na prévia e no jogo)
vec3 e_h33(vec3 p) { p = fract(p * vec3(.1031, .1030, .0973)); p += dot(p, p.yxz + 33.33); return fract((p.xxy + p.yxx) * p.zyx) * 2. - 1.; }
float e_gn(vec3 p) {
    vec3 i = floor(p), f = fract(p), u = f * f * f * (f * (f * 6. - 15.) + 10.);
    float a = dot(e_h33(i), f), b = dot(e_h33(i + vec3(1, 0, 0)), f - vec3(1, 0, 0)), c = dot(e_h33(i + vec3(0, 1, 0)), f - vec3(0, 1, 0)), d = dot(e_h33(i + vec3(1, 1, 0)), f - vec3(1, 1, 0));
    float e = dot(e_h33(i + vec3(0, 0, 1)), f - vec3(0, 0, 1)), g = dot(e_h33(i + vec3(1, 0, 1)), f - vec3(1, 0, 1)), k = dot(e_h33(i + vec3(0, 1, 1)), f - vec3(0, 1, 1)), l = dot(e_h33(i + vec3(1, 1, 1)), f - vec3(1, 1, 1));
    return mix(mix(mix(a, b, u.x), mix(c, d, u.x), u.y), mix(mix(e, g, u.x), mix(k, l, u.x), u.y), u.z) * 1.6;
}
const mat3 e_ROT = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);
float e_fbm3(vec3 p) { float s = 0., w = 0.5; for (int o = 0; o < 3; o++) { s += w * e_gn(p); p = e_ROT * p * 2.03; w *= 0.5; } return s; }
float e_fbm4(vec3 p) { float s = 0., w = 0.5; for (int o = 0; o < 4; o++) { s += w * e_gn(p); p = e_ROT * p * 2.03; w *= 0.5; } return s; }
vec3 e_rampa(float x, vec3 a, vec3 b, vec3 c, vec3 d) { x = clamp(x, 0., 1.); return x < .34 ? mix(a, b, smoothstep(0., .34, x)) : x < .70 ? mix(b, c, smoothstep(.34, .70, x)) : mix(c, d, smoothstep(.70, 1., x)); }

// Santuário Malevolente. vC = (luz que entra, quina, eixo do veio ou racha, ao longo da peça), vF.x = sorte da peça
vec3 e_S_B(vec3 a, vec3 b, float x) { return mix(a, b, clamp(x, 0., 1.)); }
vec4 santuario() {
    int m = int(Mat + .5); vec3 N = normalize(vN), V = normalize(vV), o = vO; if (dot(N, V) < 0.) N = -N; float ao = vC.x, qu = vC.y * 2. - 1., li = vC.z, w = vC.w, so = vF.x, occ = ao * ao * .55 + ao * .45, sp = .10, du = 18., re = 0.; vec3 b, e = vec3(0.);
    float px = length(fwidth(o)), lod = smoothstep(.30, .03, px), lod2 = smoothstep(.09, .01, px), g1 = e_gn(o * 1.1 + 3.), g2 = e_gn(o * 4.3 + 7.) * lod, g3 = e_gn(o * 13.) * lod2, bp = 0.;
    float pinga = smoothstep(.05, .5, e_gn(vec3(o.x * 2.3, o.y * .28, o.z * 2.3) + 11.)) * lod;                                  // sujeira escorrida
    if (m == 0) {   // telha de barro azul-cinza, cada uma de um tom
        b = mix(vec3(.135, .170, .205), vec3(.275, .325, .360), so); b = e_S_B(b, vec3(.31, .33, .31), g1 * .6 + g2 * .35); b *= .80 + .32 * smoothstep(0., .35, w) ; b = e_S_B(b, vec3(.235, .115, .085), smoothstep(.18, .55, g1 + g2 * .5) * .55);
        b = e_S_B(b, vec3(.58, .65, .69), max(qu, 0.) * .50); b *= 1. - max(-qu, 0.) * .60; sp = .45; du = 26.; bp = g2 * .3 + g3 * .3;
    } else if (m == 1 || m == 2) {   // madeira velha: laca vermelha gasta (1) ou nua e escura (2)
        vec3 q = li < .25 ? o.xyz : li < .75 ? o.yxz : o.zxy; q += so * 17.; float v = e_fbm3(vec3(q.x * .35, q.y * 5.5, q.z * 5.5)) * lod, f = e_gn(vec3(q.x * .9, q.y * 19., q.z * 19.)) * lod2, r = smoothstep(.06, .0, abs(e_gn(vec3(q.x * .33, q.y * 2.3, q.z * 2.3) + 5.))) * smoothstep(-.1, .25, e_gn(q * .4)) * lod;
        vec3 nua = mix(vec3(.205, .115, .080), vec3(.330, .205, .140), v + .5); if (m == 2) nua *= .52;
        b = nua; if (m == 1) { float laca = smoothstep(-.34, .02, g1 * .7 + g2 * .45 + v * .5 - max(qu, 0.) * .75 - smoothstep(4.2, 1.5, o.y) * .35); b = mix(nua, mix(vec3(.330, .052, .045), vec3(.470, .090, .065), so * .7 + v * .5), laca); sp = .10 + .22 * laca; }
        b *= 1. - r * .72; b *= .86 + .28 * so; b *= 1. - pinga * .42; b += b * f * .35; b = e_S_B(b, nua * 1.75 + .03, max(qu, 0.) * .55); bp = v * .55 + f * .35 - r * .8;
    } else if (m == 3 || m == 4) {   // osso, e chifre que escurece pra ponta
        float mancha = smoothstep(-.1, .5, g1 + g2 * .4), po = smoothstep(.12, .40, e_gn(o * 8.5)) * lod; b = mix(vec3(.700, .655, .560), vec3(.560, .480, .370), mancha * .75 + so * .25);
        if (m == 4) { float a = fract(w * (o.y > 9. ? 18. : 7.) + g1 * .3), s = smoothstep(.15, .95, w + g1 * .10); b = mix(vec3(.560, .485, .390), vec3(.110, .080, .072), s); b = mix(b, b * .62, smoothstep(.72, .98, a) * lod * .8); b *= .82 + .36 * smoothstep(-.4, .4, e_gn(vec3(w * 5., so * 30., 0.) + o * vec3(6., 1.5, 6.)) * lod); sp = .40; du = 30.; }
        else { b *= 1. - li * .62; b = mix(b, b * .68, po * .35); b = e_S_B(b, vec3(.240, .130, .085), smoothstep(2.4, .1, o.y) * .35 * (o.y < 6. ? 1. : 0.)); sp = .16; }
        b = e_S_B(b, vec3(.90, .87, .78), max(qu, 0.) * (m == 4 ? .22 : .42)); b *= 1. - max(-qu, 0.) * .55; bp = g2 * .35 + g3 * .4 - li * .6; re = .10;
    } else if (m == 5) {   // gengiva: carne escura, úmida, com veias
        float ve = smoothstep(.055, .0, abs(e_gn(o * vec3(1.7, 1.1, 1.7) + 4.))) * lod; b = mix(vec3(.300, .048, .070), vec3(.520, .120, .135), g1 * .7 + .45 + g2 * .4); b = e_S_B(b, vec3(.120, .018, .040), ve * .65 + max(-qu, 0.) * .85); b = e_S_B(b, vec3(.720, .300, .290), max(qu, 0.) * .45); sp = 1.05; du = 34.; bp = g2 * .8 + g3 * .3; re = .16;
    } else if (m == 6) {   // dente: marfim, amarelo e manchado na raiz
        b = mix(vec3(.500, .355, .215), vec3(.840, .800, .690), smoothstep(-.08, .42, w + g1 * .12)); b = mix(b, vec3(.900, .885, .820), smoothstep(.55, 1., w) * .7); b = mix(b, vec3(.330, .185, .110), li * .75); b *= .90 + .14 * so; b *= 1. - pinga * .22; b *= 1. - max(-qu, 0.) * .45; sp = .85; du = 46.; bp = g3 * .10; re = .12;
    } else if (m == 7) { b = mix(vec3(.110, .072, .060), vec3(.250, .185, .150), g1 * .8 + .5 + g2 * .5); b = e_S_B(b, vec3(.50, .45, .37), smoothstep(.25, .45, e_gn(o * 5.5 + 2.)) * lod * .8); bp = g2 * 1.2 + g3 * .8; sp = .10; }
    else if (m == 8) { float v = e_fbm3(vec3(o.x * 4.5, o.y * .8, o.z * 4.5)) * lod; b = mix(vec3(.070, .048, .045), vec3(.235, .165, .140), v + .45 + max(qu, 0.) * .5); b *= 1. - max(-qu, 0.) * .5; bp = v; sp = .10; }
    else if (m == 9) { b = mix(vec3(.130, .012, .028), vec3(.004, .001, .003), smoothstep(-.05, .42, w)) * (.75 + .5 * g2); sp = .5 * smoothstep(.35, 0., w); }
    else if (m == 10) { float ra = e_gn(o * vec3(9., 1.5, 9.)); b = vec3(.9, .5, .3); e = mix(vec3(1.30, .34, .14), vec3(1.55, .95, .55), smoothstep(-.4, .5, ra) * .5 + .3) * Lampada; }
    else if (m == 11) { b = mix(vec3(.300, .185, .085), vec3(.125, .200, .170), smoothstep(-.05, .30, g1 + g2 * .5)); b = e_S_B(b, vec3(.80, .58, .30), max(qu, 0.) * .7); sp = 1.1; du = 22.; }
    else return vec4(vec3(.004, .002, .004), 1.);
    if (bp != 0.) { vec3 X = dFdx(o), Y = dFdy(o); float hx = dFdx(bp), hy = dFdy(bp); vec3 r1 = cross(Y, N), r2 = cross(N, X); float dt = dot(X, r1); vec3 gr = sign(dt) * (hx * r1 + hy * r2) / max(abs(dt), 1e-7); N = normalize(N - clamp(gr * (m == 5 ? .045 : m == 1 || m == 2 ? .035 : .016), -.40, .40)); }
    vec3 L = normalize(LuzDir), R = reflect(-V, N); float nl = dot(N, L), d1 = smoothstep(-.10 - re, .92, nl), ceu = N.y * .5 + .5, fr = pot(1. - clamp(dot(N, V), 0., 1.), 3.5), rim = max(dot(N, normalize(RimDir)), 0.);
    vec3 luz = Chave * d1 * (.30 + .70 * smoothstep(.10, .75, ao)) + mix(Baixo, Cima, ceu) * occ + Rim * rim * rim * occ; vec3 c = b * luz + Chave * pot(max(dot(R, L), 0.), du) * sp * .42 * occ + mix(Baixo, Cima, R.y * .5 + .5) * sp * fr * .55 * occ + Rim * fr * .32 * occ; c += e;
    if (Tinta > .5) {   // nanquim: branco, cinza e preto, como na cena da expansão aberta
        float lu = dot(c, vec3(.4, .4, .2)) * 1.6, cl = (m == 3 || m == 4 || m == 6) ? .15 : m == 5 ? .06 : 0.; lu = lu + cl * occ; float k = smoothstep(.10, .14, lu) * .34 + smoothstep(.26, .30, lu) * .30 + smoothstep(.46, .52, lu) * .34; if (m == 10) k = 1.; return vec4(vec3(k) * vec3(1., .985, .97), 1.); }
    c *= Claro; float mx = max(c.r, max(c.g, c.b)); c *= mx > .75 ? (.75 + .45 * (1. - exp(-(mx - .75) / .45))) / mx : 1.; return vec4(c, 1.);
}

void main(){ if(vW.y<uTampa) discard; vec3 k=vec3(0.),c=vec3(0.); if(uSant<.995){ Tinta=0.; c=neblina(santuario().rgb,vW); }
 // nanquim: a água ainda escorre em riscos claros logo que ele sai da poça
 if(uSant>.005){ Tinta=1.; k=santuario().rgb; if(uMolha>.01){ float ag=texture(uN3,vec3(vW.xz*.42,vW.y*.03+uT*.5)).r*.62+texture(uN3,vec3(vW.xz*1.1,vW.y*.05+uT*.8)).g*.38; k=mix(k,vec3(.97),ss(.6,.63,ag)*uMolha*(vM==9||vM==12?0.:1.)); } k=mix(k,mix(k,vermelho(k.r),.55),uVerm*.35*(1.-uNanq)); }
 o=vec4(mix(c,k,uSant),1.); }
