# The fights' lines (hud.fala in the preview's sources) into the mod's language files. The key is the Portuguese text itself
# (Luta.chave does the same); run again after adding a line, with its English here.
import glob, json, re, unicodedata, os
R = os.path.join(os.path.dirname(os.path.abspath(__file__)), '../../../../')
EN = dict(l.split(' = ') for l in '''Devolvida! = Sent back!
O chefe caiu! O bando fugiu. = The leader fell! The pack ran away.
O chefe caiu! Largaram o saque e correram. = The boss fell! They dropped the loot and ran.
Sargento derrotado! Os recrutas se renderam. = Sergeant down! The recruits gave up.
Strike! = Strike!
Você viu! = You saw it!
Você não respondeu! = You didn't answer!
Viraram um gigante! = They became a giant!
Veneno! Você ficou lento. = Poison! You are slowed.
Um derrubou o outro! = One knocked the other down!
Técnica: teleporte! = Technique: teleport!
Técnica: puxão! = Technique: pull!
Técnica: explosão! = Technique: explosion!
Tá puxando! = It's pulling you!
Tá mudando! = It's changing!
Tombou! = It toppled!
Superaqueceu! = Overheated!
Subiu no vento! = You rode the wind!
Subiu de nível! = Level up!
Soltou! = You broke free!
Separou! = They split up!
Saiu da ilusão! = You broke the illusion!
Quebrou o núcleo! = Core broken!
Qual delas é a raposa? = Which one is the fox?
Puxou o sapo! = You pulled the toad!
Perdeu a espada! = It lost its sword!
Pegou fogo! = It caught fire!
Partiu em dois! = Cut in half!
Parede de som! = Wall of sound!
O som pegou o parceiro! = The sound hit its partner!
O feitiço voltou nele! = The curse turned back on it!
O cardume encalhou! = The school is stranded!
O bico cravou no chão! = Its beak is stuck in the ground!
Nasceu! = It was born!
Mordeu sua perna! = It bit your leg!
Mediram você! = They took your measure!
Levantou com outro núcleo! = It got up with another core!
Grudou em você! = It's stuck to you!
Ficou preso! = It got stuck!
Espuma! Você ficou lento. = Foam! You are slowed.
Esfriou! Chuta agora! = It cooled down! Kick it now!
Era um tronco! = It was a log!
Era só pedra! = It was only stone!
Enxame! = Swarm!
Entupiu! = Clogged!
Engoliu de volta! = It swallowed it back!
Engasgou! = It choked!
Encalhou! = Stranded!
Ele vai chocar! = It's about to hatch!
Ele tá sugando sua energia! = It's draining your energy!
Ele tá se curando! = It's healing!
Ele se juntou de novo! = It pulled itself together!
Ela se distraiu! = She got distracted!
Ela comeu e cresceu! = It ate and grew!
Doença! Você ficou lento. = Disease! You are slowed.
Desmontou o enxame! = You broke up the swarm!
Desarmado! = Disarmed!
Crescendo o braço! = Its arm is growing back!
Cortou os fios! = You cut the strings!
Cortou o braço! = You cut its arm off!
Congelou o pé! = Your foot froze!
Chuva de agulhas! = Rain of needles!
Cegou o parceiro! = It blinded its partner!
Carregando... = Charging...
Caiu em cima dele! = It fell on him!
Caiu de costas! = It fell on its back!
Boneco de palha! = Straw doll!
Barriga aberta! = Its belly is open!
Arrancou o ferrão! = You tore the stinger off!
Areia no olho! = Sand in your eyes!
Achou o verdadeiro! = You found the real one!
Achou o tigre! = You found the tiger!
Achou a raposa! = You found the fox!
Acertou o parceiro! = It hit its partner!
A flor abriu! = The flower opened!
A espada prendeu! = The sword is stuck!
"Eu sou bonita?" = "Am I pretty?"
A mãe da ninhada caiu! Os outros fugiram. = The brood mother fell! The others ran away.
O capitão caiu! O pelotão fugiu. = The captain fell! The squad ran away.
O capitão caiu! Os piratas pularam no mar. = The captain fell! The pirates jumped into the sea.
O chefe dos ladrões caiu! Largaram tudo e correram. = The head thief fell! They dropped everything and ran.
O cão líder caiu! A matilha foi embora. = The lead dog fell! The pack left.
O líder caiu! Os outros sumiram na chuva. = The leader fell! The others vanished into the rain.
O líder caiu! Os renegados sumiram na fumaça. = The leader fell! The rogues vanished into the smoke.
O líder do trio caiu! O som parou. = The trio's leader fell! The sound stopped.
O peixe-guia caiu! O cardume se desfez. = The lead fish fell! The school broke up.'''.split('\n'))

def chave(t):
    s = unicodedata.normalize('NFD', t.lower())
    return re.sub(r'[^a-z0-9]+', '_', ''.join(c for c in s if not unicodedata.combining(c))).strip('_')

src = ''.join(open(f).read() for f in glob.glob(R + 'tools/mobs/remake/previa/*.js') + [R + 'tools/mobs/remake/mod/luta_mod.js'])
usa = set(re.findall(r"fala\('([^']+)'\)", src)) | set(re.findall(r"\bfim: '([^']+)'", src))
# the preview page's own
falta = usa - set(EN) - {'Área limpa!'}
if falta: raise SystemExit('no English for: %s' % falta)
for lang in ('pt_br', 'en_us'):
    f = R + 'src/main/resources/assets/soulsbattlegrounds/lang/%s.json' % lang
    s = open(f).read(); s = re.sub(r'  "luta\.soulsbattlegrounds\.[^\n]*\n', '', s)
    t = ''.join('  %s: %s,\n' % (json.dumps('luta.soulsbattlegrounds.' + chave(p)), json.dumps(p if lang == 'pt_br' else e, ensure_ascii=False)) for p, e in EN.items())
    a = '  "message.soulsbattlegrounds.bando_vencido"'
    assert a in s; s = s.replace(a, t + a, 1); json.loads(s); open(f, 'w').write(s)
print(len(EN), 'lines')
