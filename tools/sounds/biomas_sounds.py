# Corta, nivela e fecha em loop os sons ambiente dos biomas (fontes em biomas_fontes.md).
# uso: python3 biomas_sounds.py <pasta dos mp3 originais> <pasta de saida>
import subprocess,sys,os,json,numpy as np
from concurrent.futures import ThreadPoolExecutor as T
SRC,OUT=sys.argv[1:3]; SR=44100
def rd(n,ch):
    a=np.frombuffer(subprocess.run(['ffmpeg','-v','quiet','-i',f'{SRC}/{n}.mp3','-ac',str(ch),'-ar',str(SR),'-f','s16le','-'],capture_output=True).stdout,np.int16)
    return a.reshape(-1,ch).astype(np.float32)/32768
def eq(a,hp=0,lp=0,shelf=0):
    n=len(a);F=np.fft.rfft(a,axis=0);f=np.fft.rfftfreq(n,1/SR)[:,None];g=np.ones_like(f)
    if hp: g=g*(f**4/(f**4+hp**4))
    if lp: g=g/(1+(f/lp)**4)
    if shelf: g=g*10**(-shelf/20/(1+(2800/np.maximum(f,1))**4))
    return np.fft.irfft(F*g,n,axis=0).astype(np.float32)
def lim(a,c=.5):
    # so os picos acima de c sao dobrados
    x=np.abs(a);return np.where(x>c,np.sign(a)*(c+(.72-c)*np.tanh((x-c)/(.72-c))),a)
def wr(name,a,q):
    subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(SR),'-ac',str(a.shape[1]),'-i','-','-c:a','libvorbis','-q:a',str(q),'-map_metadata','-1',f'{OUT}/{name}.ogg'],input=a.astype(np.float32).tobytes(),check=True)
# cama: nome=(fonte, inicio, duracao, corta grave, corta agudo, abaixa agudo dB)
CAMAS={
'brisa':('wind1',10,34,60,0,0),'ventania':('wind2',8,36,60,0,0),'vento_uivo':('wind3',0,17,50,0,0),'tornado':('wind4',1,18,40,0,0),
'nevasca':('snow-storm1',.5,20,50,0,0),'capim':('plants-swaying2',.5,14,120,0,9),'folhas':('plants-swaying1',1,33,120,0,7),
'praia':('beach-seagull1',5,36,60,0,3),'mar_calmo':('wave4',10,40,50,0,3),'mar_ondas':('wave1',1,27,50,0,4),'mar_pedra':('wave2',.5,18,40,0,4),
'mar_bravo':('sea-storm1',8,34,40,0,3),'fundo_mar':('underwater1',.3,8.5,30,0,0),'cais':('ferry1',10,36,70,0,0),
'riacho':('creek1',5,32,100,0,7),'corrego_sapo':('mountain-stream1',5,34,100,0,3),'cachoeira':('waterfall-small1',5,30,40,0,5),'cachoeira_perto':('waterfall-small2',5,24,60,0,7),
'lagoa':('pond1',12,38,80,0,5),'sapos':('toad1',5,36,150,0,3),
'aves_primavera':('spring-mountain1',10,42,150,0,6),'aves_manha':('karuizawa-birds-1',20,44,200,0,8),'aves_mata':('karuizawa-birds-2',30,44,200,0,8),
'mata_fechada':('amami-nature1',2,44,150,0,5),'mata_noite':('amami-nature-night1',20,44,150,0,3),
'cigarra':('summer-mountain1',5,34,150,0,12),'entardecer':('summer-mountain2',5,38,120,0,8),'grilos':('summer-night-country1',1,20,300,0,12),
'corvos_tarde':('evening-crow1',1,33,150,0,2),'chuva':('rain1',1,25,60,0,5),'garoa':('rain2',5,34,60,0,5),
'caverna':('cave1',3,40,80,0,3),'almas':('after-death-word1',4,40,40,0,0),'alem':('different-dimension1',1,26,30,0,5),
'magma':('magma-lake1',4,34,25,0,0),'fogueira':('fire1',5,30,50,0,2),
'cidade_dia':('intersection1',20,44,60,0,0),'cidade_noite':('downtown-night1',8,40,60,0,0),'metro_tunel':('subway-passage1',6,38,50,0,0)}
# solto: nome=(fonte, quantos trechos, nivel, duracao max)
SOLTOS={
'cotovia':('alauda-arvensis-cry1',3,5),'gaviao':('milvus-migrans-cry1',2,4),'aguia':('bird10',1,2),'gaivota':('bird13',3,4),'pombo_mato':('streptopelia-orientalis-cry1',1,5),
'cuco':('cuculus-canorus-cry1',1,3),'rouxinol':('horornis-diphone-twitter1',1,3),'rouxinol_longe':('horornis-diphone-twitter2',2,4),'azulao':('cyanoptila-cyanomelana-twitter1',3,5),
'papa_moscas':('terpsiphone-atrocaudata1',2,4),'martim':('halcyon-coromanda-cry1',1,3),'coruja':('ninox-scutulata-cry-1',3,3),'grilo':('teleogryllus-emma-cry1',3,4),
'higurashi':('higurashi-cry1',3,7),'corvo':('corvus-macrorhynchos-cry1',1,2),'corvo_rouco':('corvus-corone-cry1',1,2),'revoada':('crows1',2,9),
'pombos_voo':('pigeon-take-off2',1,2),'lobo':('wolf-howling1',1,4),'pterossauro':('pterosaur-cry1',1,2),'pterossauro2':('pterosaur-cry2',1,2),'grasnado':('bird26',1,3),
'rajada':('gust-wind1',1,5),'pedras':('cliff-stone-falls1',1,6),'pedra_rola':('stone-rolls1',1,1),'avalanche':('avalanche1',1,14),
'sino_templo':('temple-bell1',1,4),'sino_vento':('furin1',1,5),'guizo':('shrine-bell1',1,3),'shishi':('threatened-lion1',1,2),'hansho':('hansyo1',1,7),
'gota':('water-drop2',1,1),'pingos':('water-drop-potapota1',1,7),'bolhas':('water-bukubuku1',1,4),'peixe':('fish-rampage-water1',1,2.2),
'trovao':('thunder2',1,12),'trovao_longe':('thunder3',1,15),'raio':('thunder1',1,9),'apito_navio':('ship-big-whistle1',1,8),
'mato':('bush1',1,2),'arvore_cai':('timber-fall1',1,4),'fantasma':('ghost1',1,3),'coracao':('heart1',1,4),
'desaba':('building-collapse2',1,7),'desaba_pouco':('building-collapse-little1',1,2.5),'explosao_longe':('bomb4',1,4),'erupcao':('big-explosion1',1,10),'vapor':('water-evaporation1',1,2),
'carro':('car-pass1',1,6),'faisca':('electricity1',1,3),
'trem_passa':('train-pass1',1,7),'trem_chega':('train-stop1',1,18),'trem_sai':('train-start1',1,22),'trem_porta':('train-door1',1,2),'trem_sinal':('train-bell1',1,3)}
def db(m):
    n=2205;k=len(m)//n;return 20*np.log10(np.sqrt((m[:k*n].reshape(-1,n)**2).mean(1))+1e-6)
def cama(it):
    n,(s,i,d,hp,lp,sh)=it;a=rd(s,2);X=int(3*SR) if d>12 else int(1.2*SR)
    a=a[int(i*SR):int((i+d)*SR)+X]; L=len(a)-X; a=eq(a,hp,lp,sh)
    t=np.linspace(0,np.pi/2,X)[:,None]; o=a[:L].copy(); o[:X]=a[:X]*np.sin(t)+a[L:L+X]*np.cos(t)
    r=db(o.mean(1)); ref=np.percentile(r,85); g=10**(min(-23-ref,-13-r.max(),24)/20); o=lim(o*g)
    wr(n,o,2); return n,round(L/SR,1),1
LONGE={'explosao_longe':500,'erupcao':600,'trovao_longe':900,'desaba':1500,'avalanche':700}  # ja sai abafado, como quem ouve de longe
def solto(it):
    n,(s,k,mx)=it;a=rd(s,1)
    if a.shape[0]<100: return n,0,0
    a=eq(a,40 if n in('coracao','trovao','trovao_longe','explosao_longe','erupcao','avalanche') else 90,LONGE.get(n,0),4 if s in('alauda-arvensis-cry1','cyanoptila-cyanomelana-twitter1','higurashi-cry1','teleogryllus-emma-cry1','furin1','electricity1') else 0)
    r=db(a[:,0]);th=r.max()-(24 if k>1 else 45);on=r>th;seg=[];st=None;gap=0
    G=9 if k>1 else 10**6
    for j,v in enumerate(on):
        if v: st=j if st is None else st;last=j;gap=0
        elif st is not None:
            gap+=1
            if gap>G: seg.append((st,last+1));st=None
    if st is not None: seg.append((st,last+1))
    seg=[(p,min(q,p+int(mx*20))) for p,q in seg if q-p>=(4 if k>1 else 1)]
    if k>1 and len(seg)<k and len(r)>mx*20*1.5:  # canto sem pausa: tira janelas espalhadas
        w=int(min(mx*20,len(r)/k*.9));seg=[(int(j*(len(r)-w)/(k-1)),int(j*(len(r)-w)/(k-1))+w) for j in range(k)]
    seg=sorted(sorted(seg,key=lambda z:-(10**(r[z[0]:z[1]]/10)).sum())[:k])
    for c,(p,q) in enumerate(seg):
        o=a[max(0,p*2205-1100):q*2205+3300].copy();f=min(int(.004*SR),len(o)//4);o[:f]*=np.linspace(0,1,f)[:,None]
        cut=(q-p)>=mx*20-1 or k>1 and q-p>40; f=min(int((1.2 if cut and mx>4 else .06)*SR),len(o)//2);o[-f:]*=(np.linspace(1,0,f)**1.5)[:,None]
        b=db(o[:,0]) if len(o)>2205 else np.array([20*np.log10(o.std()+1e-6)]);o=lim(o*10**((-17-np.percentile(b,92))/20))
        wr(f'{n}{c+1}',o,2)
    return n,round(sum(q-p for p,q in seg)/20,1),len(seg)
# presos a um efeito do bioma: nome=(fonte, [(inicio, fim)...], grave cortado em Hz)
PRESOS={'onda':('wave1',[(4.8,8.0),(17.4,21.4)],50),'coracao_batida':('heart1',[(0,.95)],35),'bolha_solta':('water-bukubuku1',[(0,.42),(1.15,1.6),(3.0,3.5)],90),
'gota_solta':('water-drop2',[(0,1)],90),'gota_solta_b':('water-drop3',[(0,1)],90),'faisca_curta':('electricity1',[(0,.45),(.8,1.35),(4.5,4.95)],150)}
def preso(it):
    n,(s,ts,hp)=it;a=eq(rd(s,1),hp,0,4 if s=='electricity1' else 0)
    for c,(i,f) in enumerate(ts):
        o=a[int(i*SR):int(f*SR)].copy();L=len(o);e=int((.6 if n=='onda' else .004)*SR);x=int((1.2 if n=='onda' else .1)*SR);x=min(x,L//2)
        o[:e]*=np.linspace(0,1,e)[:,None];o[-x:]*=(np.linspace(1,0,x)**1.5)[:,None]
        wr(f'{n}{c+1}',lim(o*10**((-17-np.percentile(db(o[:,0]),92))/20)),2)
    return n,len(ts)
def fogo_mono():  # a fogueira que toca presa a um lugar tem de ser mono
    n,(s,i,d,hp,lp,sh)='fogo_perto',CAMAS['fogueira'];a=eq(rd(s,1),hp,lp,sh);X=3*SR
    a=a[int(i*SR):int((i+d)*SR)+X];L=len(a)-X;t=np.linspace(0,np.pi/2,X)[:,None];o=a[:L].copy();o[:X]=a[:X]*np.sin(t)+a[L:L+X]*np.cos(t)
    r=db(o[:,0]);wr(n,lim(o*10**(min(-20-np.percentile(r,85),-11-r.max())/20)),2)
if __name__=='__main__':
    os.makedirs(OUT,exist_ok=True)
    with T(4) as t:
        c=list(t.map(cama,CAMAS.items()));s=list(t.map(solto,SOLTOS.items()));print(list(t.map(preso,PRESOS.items())));fogo_mono()
    print(c);print(s)
    json.dump({'camas':[x[0] for x in c],'soltos':{x[0]:x[2] for x in s}},open(f'{OUT}/lista.json','w'))
