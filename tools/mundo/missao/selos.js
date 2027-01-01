const L={titulo:'Selos do Vale do Fim',busca:'Prévia 3D em blocos do Vale do Fim novo do mod Souls: as duas estátuas maiores, a cachoeira de 70 blocos, o lago com a laje da luta no meio, a caverna atrás da água, a escada no paredão e a ponte de corda. A pessoa escolhe a câmera e a hora do dia.',
horas:{dia:{n:'Dia',luz:[1.02,1.02,.98],fog:[.66,.80,.90],a:[.10,.34,.78],b:[.66,.84,.96],c:[1,1,1],s:[.62,.74,.88],est:0,noite:0,fr:[140,620],m1:[.36,.54,.66],m2:[.26,.44,.46],chao:[.34,.50,.52]},tarde:{n:'Pôr do sol',luz:[1.0,.78,.60],fog:[.84,.56,.42],a:[.26,.24,.48],b:[1.0,.64,.36],c:[1.0,.76,.58],s:[.56,.34,.40],est:.1,noite:.35,fr:[130,580],m1:[.42,.30,.38],m2:[.28,.22,.30],chao:[.36,.28,.30]},noite:{n:'Noite',luz:[.27,.32,.48],fog:[.07,.11,.20],a:[.01,.03,.10],b:[.08,.14,.27],c:[.20,.27,.42],s:[.07,.10,.20],est:1,noite:1,fr:[120,520],m1:[.05,.09,.16],m2:[.03,.06,.11],chao:[.04,.07,.11]},chuva:{n:'Chuva da luta',luz:[.56,.62,.72],fog:[.44,.50,.58],a:[.22,.26,.34],b:[.42,.48,.56],c:[.54,.58,.66],s:[.26,.30,.38],est:0,noite:.4,nuvens:.24,fr:[80,420],m1:[.30,.36,.42],m2:[.24,.30,.34],chao:[.26,.32,.36]}},
nuvens:.52,grama:[.56,.86,.34],folha:[.46,.80,.32],agua:[.88,.95,.98],clima:[{n:260,cor:[.86,.93,.97],vel:[.5,.4,1.6],tam:.06,danca:1.4,alfa:.5,redondo:1}],
horizonte:'a1=.05+.07*abs(sin(an*3.+.6))*(.6+.4*sin(an*11.))+.012*abs(sin(an*29.));a2=.02+.045*abs(sin(an*5.+2.))+.01*abs(sin(an*41.));',
cams:[['Selo Senju',[27.5,80.4,-41],[37,79.6,-47.5],'No alto da estátua do Hashirama. Tocar aqui no pôr do sol escolhe o lado Senju.',1],
['Selo Uchiha',[-27.5,80.4,-41],[-37,79.6,-47.5],'No alto da estátua do Madara, a mesma coisa pelo lado Uchiha.',1],
['Ponte de corda',[62,88,-28],[38,76,-48],'Agora dá pra chegar andando: uma ponte liga o paredão até cada cabeça.'],
['De frente',[0.5,26,66],[0,37,-60],'As estátuas são as do lugar novo do Vale. Só existe um Vale.'],
['Raízes brancas',[-34,6,20],[-58,8,26],'Na praia, de noite, os Zetsus brancos saem daqui.'],
['Outra praia',[36,7,24],[58,9,34],'Do outro lado do lago tem mais raízes.'],
['Do alto',[70,118,40],[-4,40,-30],'O vale inteiro com as duas pontes.']],
monta(){this.q=[...Array(70).keys()].map(()=>[R(),R(),R()]);},
move(T){for(const [a,b,c] of this.q){const k=(T*.22*(.6+b)+a*7)%1,s=(.5+k*2.6)*Math.min(1,k*6)*Math.min(1,(1-k)*3),v=.90+.1*c;peca((a*2-1)*13+Math.sin(T*.3+b*9)*k*3,-.6+k*7*(1-k*.4),-75+c*4+k*14,a*6,[[s,s*.5,s,0,0,0,[v,v*1.01,v*1.02,0]]]);}
for(let b=0;b<7;b++){const a=T*.10+b*.9,r=26+b*9;peca(Math.cos(a)*r,64+b*5+Math.sin(T*.4+b)*3,-20+Math.sin(a)*r,-a,URUBU(Math.sin(T*4+b)));}}};
