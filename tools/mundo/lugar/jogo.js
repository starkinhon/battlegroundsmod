const L={titulo:'Terras do Jogo do zero',busca:'Prévia 3D em blocos das Terras do Jogo novas do mod Souls: a cratera com a ilha da luta em cima do lago de lava, a passagem, as línguas de lava, os órgãos de pedra, o meteoro e a vila das águas quentes. A pessoa escolhe a câmera e a hora do dia.',
horas:{dia:{n:'Dia de cinza',luz:[.92,.80,.74],fog:[.60,.44,.40],a:[.30,.22,.28],b:[.66,.44,.36],c:[.62,.50,.50],s:[.40,.30,.32],est:0,noite:.35,fr:[90,430],m1:[.36,.24,.25],m2:[.28,.18,.20],chao:[.26,.17,.18]},tarde:{n:'Erupção',luz:[.90,.56,.42],fog:[.58,.26,.16],a:[.20,.08,.10],b:[.86,.36,.14],c:[.62,.30,.22],s:[.34,.14,.12],est:0,noite:.65,fr:[80,400],m1:[.30,.12,.10],m2:[.20,.08,.08],chao:[.22,.09,.08]},noite:{n:'Noite',luz:[.28,.22,.30],fog:[.16,.07,.09],a:[.03,.02,.05],b:[.24,.09,.09],c:[.22,.14,.18],s:[.10,.06,.09],est:.3,noite:1,fr:[80,380],m1:[.10,.05,.07],m2:[.07,.03,.05],chao:[.08,.04,.05]}},
nuvens:.78,grama:[.80,.84,.46],folha:[.70,.74,.42],agua:[1.1,1.16,1.05],clima:[{n:520,cor:[1,.55,.16],vel:[.9,2.0,.5],tam:.06,danca:1.5,alfa:.95,brilha:1},{n:420,cor:[.34,.30,.31],vel:[1.3,-.9,.6],tam:.06,danca:1.3,alfa:.6}],
horizonte:'a1=.03+.05*smoothstep(.1,.5,sin(an*4.+1.))*abs(sin(an*23.))+.10*pow(max(0.,sin(an*2.+.6)),14.);a2=.01+.04*pow(max(0.,sin(an*6.+3.)),3.)+.012*abs(sin(an*37.));',
cams:[['Do alto',[-104,104,126],[0,-4,10],'A cratera quebrada no meio, as línguas de lava e a vila das águas quentes no pé.'],
['Ilha da luta',[0.5,9,33],[0,5,-20],'Chão plano de 50 blocos no meio do lago de lava, aberto pro céu. A lava fica 12 blocos embaixo e pode subir.'],
['No meio da ilha',[16,2.8,16],[-30,14,-40],'As paredes da cratera fecham tudo em volta.',1],
['Borda da ilha',[-24,2.8,10],[-60,-10,-4],'A lava lá embaixo e as quedas descendo da parede.',1],
['Passagem',[0.5,4,80],[0,2,20],'O único caminho a pé até a ilha.',1],
['Da beira da cratera',[-52,54,-44],[6,-4,10],'A vista de quem chega por cima.'],
['Portões',[1,4,121],[0,6,80],'Os portões vermelhos sobem da vila pra cratera.',1],
['Vila das águas quentes',[28,20,182],[-10,2,134],'Casas, lojas e quatro piscinas de água quente.'],
['Águas quentes',[-25,3,136],[-38,0.5,144],'Vapor saindo da água.',1],
['Rua da vila',[2.5,2.8,172],[0,4,120],'A rua das lojas.',1],
['Órgãos de pedra',[150,34,34],[112,16,4],'Colunas de pedra gigantes, em degraus.'],
['Meteoro',[-140,44,34],[-118,4,4],'Um dos meteoros dele, ainda quente por dentro.'],
['Língua de lava',[120,20,-96],[92,18,-30],'A lava desce da beira até o pé do vulcão.']],
monta(){this.q=[...Array(9).keys()].map(i=>[R()*6.28,R(),R()]);},
move(T){const puf=(x,y,z,q,c,i,H)=>{const k=(T*.16+i*.37)%1,s=q*(.35+k*1.5)*(k<.08?k*12:1);if(k<.97)peca(x+Math.sin(T*.4+i*3)*k*2+k*3,y+k*H,z+Math.cos(T*.3+i*5)*k*1.6,i+T*.1,[[s,s*.8,s,0,0,0,c]]);};
const M=D;(M.fumarolas||[]).forEach((f,n)=>{for(let i=0;i<5;i++)puf(f[0],f[1],f[2],f[3]*.5,i%2?hx(0x6a6062):hx(0x8c8280),i*.53+n,13);});
(M.termas||[]).forEach((f,n)=>{for(let i=0;i<16;i++)puf(f[0]+Math.sin(i*2.4+n)*f[3]*.8,.8,f[2]+Math.cos(i*2.4)*f[3]*.8,.26,hx(0xe8ecef),i*.53+n,5);});
for(const [a,b,c] of this.q){const P=4.5+b*3,t=(T+a*9)%P,v=11+c*5,y=-12+v*1.6*t-4.2*t*t;if(y>-13){const r=33+b*12,w=a*5+Math.floor((T+a*9)/P)*2.1;peca(Math.cos(w)*(r+t*2),y,Math.sin(w)*(r+t*2),T*3+a,[[.9+c,.9+c,.9+c,0,0,0,[1,.5,.12,1]],[1.1+c,.3,.5,0,0,0,hx(0x2a1a18)]]);}}}};
