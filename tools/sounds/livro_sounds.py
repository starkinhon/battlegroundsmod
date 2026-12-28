# Prepara os sons do livro a partir dos mp3 do soundeffect-lab.info: python3 -I tools/sounds/livro_sounds.py <pasta dos mp3>
# Licenca: uso livre em app e jogo, sem credito, pode converter; proibido redistribuir como pacote de sons.
import sys,subprocess,os,json,numpy as np
O=sys.argv[1];A=os.path.join(os.path.dirname(os.path.abspath(__file__)),"../../src/main/resources/assets/soulsbattlegrounds/sounds/livro");R=44100
def le(n,hp=0):
    return np.frombuffer(subprocess.run(['ffmpeg','-v','error','-i',f'{O}/{n}.mp3',*(['-af',f'highpass=f={hp}'] if hp else []),'-ac','1','-ar',str(R),'-f','f32le','-'],capture_output=True).stdout,np.float32).copy()
def rms(a,w=2205): c=np.cumsum(np.r_[0,a.astype(float)**2]);return np.sqrt(((c[w:]-c[:-w])/w).max()) if len(a)>w else np.sqrt(np.mean(a**2))
def corta(a,i=0,f=None,fi=.003,fo=.06):
    a=a[int(i*R):int(f*R) if f else None].copy();on=np.argmax(abs(a)>abs(a).max()*.03);a=a[max(0,on-60):];n=min(len(a),int(fi*R));a[:n]*=np.linspace(0,1,n);n=min(len(a),int(fo*R));a[-n:]*=np.linspace(1,0,n)**2;return a
def nivel(a,alvo=-16): g=10**(alvo/20)/rms(a);p=abs(a).max()*g;return a*g*min(1,.84/p)
S=dict(
 folha1=corta(le('page1',150),.5,.88),folha2=corta(le('card-turn-over1',150)),folha3=corta(le('newspaper-turn-over1',150),.15,.75,fo=.2),
 leque=corta(le('card-shuffle2',100)),abre=corta(le('paper-take1',120)),fecha=corta(le('book-close1'),0,.48),
 passa=corta(le('cursor6'),0,.14),clica=corta(le('cursor12'),0,.2),liga=corta(le('decision31'),0,.25),tranca=corta(le('key-in1'),0,.5),
 puxa=corta(le('magic-drain1'),0,1.9,fi=.05,fo=.3),solta=corta(le('magic-worp1'),0,1.2,fo=.3),
 forca=corta(le('text-impact1'),0,1.6,fo=.5),forcadv=corta(le('text-impact2'),0,2.1,fo=.6),grave=corta(le('don-1'),0,2.4,fo=1),
 aco=corta(le('shakin3'),0,2.0,fo=.6),brilha=corta(le('shine4'),0,3.0,fo=1.6),sagrado=corta(le('magic-attack-holy1'),0,2.8,fo=1.2),
 skill=corta(le('decision10'),0,1.6,fo=.5),faisca=corta(le('kira2'),0,1.3,fo=.4),nevoa=corta(le('wind3'),2.6,5.6,fi=.5,fo=1.0))
# a subida e o proprio som da revelacao ao contrario: termina exatamente na pancada
# tira o agudo que machuca: corta acima de fc (24 dB por oitava) e desce o tom
def macio(a,fc,tom=1):
    a=np.interp(np.arange(0,len(a)-1,tom),np.arange(len(a)),a);F=np.fft.rfftfreq(len(a),1/R);return np.fft.irfft(np.fft.rfft(a)/np.sqrt(1+(F/fc)**8),len(a))
def soma(a,b,g):
    n=max(len(a),len(b));o=np.zeros(n);o[:len(a)]+=a/rms(a);o[:len(b)]+=b/rms(b)*g;return o
def sobe(a,dur): a=a[:int(dur*R)][::-1].copy();n=int(.25*R);a[:n]*=np.linspace(0,1,n);return a
S['sobe']=sobe(corta(le('decision36')),1.15);S['sobedv']=sobe(corta(le('magic-attack-holy1')),1.7)
S['puxa']=soma(macio(corta(le('magic-drain1'),0,1.5,fi=.05,fo=.3),900,.62),corta(le('buun1'),0,2.2,fi=.3,fo=.4),.8)[:int(2.1*R)];S['puxa'][-R//3:]*=np.linspace(1,0,R//3)
for n,a in S.items():
    a=nivel(a);subprocess.run(['ffmpeg','-v','error','-y','-f','f32le','-ar',str(R),'-ac','1','-i','-','-c:a','libvorbis','-q:a','5','-map_metadata','-1',f'{A}/{n}.ogg'],input=a.astype(np.float32).tobytes(),check=True)
    P=abs(np.fft.rfft(a))**2;F=np.fft.rfftfreq(len(a),1/R);print(f'{n:9s} acima de 2,5 kHz {P[F>2500].sum()/P.sum():6.1%} centro {(P*F).sum()/P.sum():5.0f}',round(len(a)/R,2),'rms',round(20*np.log10(rms(a)),1),'pico',round(20*np.log10(abs(a).max()),1))
