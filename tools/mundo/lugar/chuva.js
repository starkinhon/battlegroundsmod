const L={titulo:'Vila da Chuva do zero',busca:'Prévia 3D em blocos da Vila da Chuva nova do mod Souls: as torres de ferro no meio do lago, a torre do Pain, a praça da luta e os telhados ligados por passarelas. A pessoa escolhe a câmera e a hora do dia.',
horas:{dia:{n:'Dia de chuva',luz:[.60,.66,.78],fog:[.50,.55,.66],a:[.30,.34,.44],b:[.50,.55,.66],c:[.62,.66,.76],s:[.34,.37,.48],est:0,noite:.55,fr:[60,330],m1:[.46,.50,.61],m2:[.40,.44,.55],chao:[.33,.40,.50]},tarde:{n:'Anoitecer',luz:[.36,.38,.54],fog:[.25,.27,.40],a:[.12,.13,.24],b:[.28,.28,.42],c:[.36,.36,.50],s:[.15,.16,.27],est:0,noite:.85,fr:[55,310],m1:[.22,.24,.36],m2:[.18,.19,.31],chao:[.12,.14,.24]},noite:{n:'Noite',luz:[.17,.20,.33],fog:[.09,.11,.20],a:[.03,.04,.10],b:[.10,.12,.22],c:[.16,.18,.30],s:[.05,.06,.13],est:0,noite:1,fr:[50,300],m1:[.08,.09,.17],m2:[.06,.07,.14],chao:[.04,.05,.10]}},
nuvens:.30,grama:[.5,.62,.5],folha:[.45,.58,.48],agua:[1.0,.62,.58],clima:[{n:5200,cor:[.78,.84,.96],vel:[2.2,-30,1],tam:.035,risco:1.5,alfa:.42},{n:500,cor:[.80,.85,.95],vel:[1.5,-.3,.8],tam:.5,danca:1.5,alfa:.05,redondo:1}],
horizonte:'float k=floor(an*44.),f=fract(an*44.),h=fract(sin(k*12.99)*43758.5),w=.18+.25*fract(h*7.);a1=.012+step(abs(f-.5),w)*(.03+.15*h*h)+step(abs(f-.5),w*.3)*(.05+.17*h*h);float k2=floor(an*27.+.3),f2=fract(an*27.+.3),h2=fract(sin(k2*7.17)*43758.5);a2=.006+step(abs(f2-.5),.16+.2*fract(h2*5.))*(.02+.11*h2)+step(abs(f2-.5),.05)*(.03+.16*h2);',
cams:[['Do alto',[-96,92,112],[0,24,-30],'As torres de ferro saem do lago. A torre do Pain é a mais alta.'],
['Praça da luta',[3,6,33],[0,34,-60],'Chão plano de 35 blocos de raio, com a torre do Pain na frente.'],
['Torre do Pain',[34,40,-40],[0,62,-92],'Dá pra subir por dentro até a sacada vermelha.'],
['Sacada do Pain',[0.5,87.5,-76],[0,60,0],'A vista de cima. A sacada é plana e dá pra lutar nela.',1],
['Telhados',[52,17,24],[20,14,58],'Os telhados em volta da praça são ligados por passarelas.',1],
['Rua',[2,4,74],[0,9,30],'Cinco ruas saem da praça e passam por cima dos canais.',1],
['Canal',[-33,1.5,67],[-70,6,24],'O canal dá a volta entre os prédios.',1],
['Letreiros',[56,5,45],[46,10,20],'As lojas com letreiro aceso na chuva.',1],
['Dentro de uma loja',[52.3,2.9,4.6],[60,1.6,-3],'Todo prédio perto da praça tem interior e escada.',1],
['No lago',[-120,7,70],[-70,30,-10],'As torres de fora ficam no meio da água.'],
['Pé da torre',[0.5,3.5,-58],[0,30,-92],'A entrada da torre.',1]],
monta(){this.r1=volta(arco(PO+40.5,0,6.27));this.r2=volta(arco(73,0,6.27));this.pap=[...Array(70).keys()].map(i=>[R()*6.28,R()*6.28,R()]);},
move(T){for(let i=0;i<5;i++){const o=onde(this.r2,i*92+T*1.6);peca(o[0],-1.9+.05*Math.sin(T+i),o[1],o[2],BARCO(0x3a3f4a));}
for(const [a,b,c] of this.pap){const w=a+T*.25*(.6+c),r=9+c*9+2*Math.sin(T*.7+b),y=86+14*Math.sin(b+T*.12*(1+c)),f=Math.sin(T*9+b*9);peca(Math.cos(w)*r,y+Math.sin(T+b)*.6,-80+Math.sin(w)*r,-w,[[.36,.03,.3,-.17,f*.12,0,hx(0xf2f4fa)],[.36,.03,.3,.17,f*.12,0,hx(0xe2e6f0)]]);}
for(let b=0;b<4;b++){const a=T*.11+b*1.7,r=40+b*16;peca(Math.cos(a)*r,58+b*9+Math.sin(T*.4+b)*2,-50+Math.sin(a)*r,-a,URUBU(Math.sin(T*4+b)));}}};
