"""python3 junta.py <folder with out/<place>> <dest>: one page with the mission places of Jujutsu (src holds o_<place>, each written by lugar/monta.py); a button changes the place, the engine (lugar/pagina.html) starts again on a new canvas."""
import os, re, shutil, sys
A = os.path.dirname(os.path.abspath(__file__)); src, dst = sys.argv[1:3]; os.makedirs(dst, exist_ok=True)
ORD = [('tumbas', 'Tumbas do Corredor Estelar', 'O poço gigante debaixo da cúpula quebrada, com a vila em volta da árvore.'), ('zenin', 'Casa do Clã Zenin', 'O casarão de Kyoto e o que fica debaixo do depósito.'), ('portas', 'Depósito das Mil Portas', 'Mil portas de verdade, e só uma é a certa.'), ('yasohachi', 'Ponte Yasohachi', 'A ponte no desfiladeiro e a toca debaixo dela.'), ('detencao', 'Centro de Detenção', 'O presídio vazio e o que cresceu embaixo dele.'), ('escola', 'Escola Abandonada', 'Três andares largados no mato, com o telhado lá em cima.')]; ORD = [o for o in ORD if os.path.isdir(src + '/o_' + o[0])]
pg = open(A + '/../lugar/pagina.html').read().replace('/*BASE*/', open(A + '/../pagina/base.glsl').read()); i = pg.index('<script type="module">') + 22; j = pg.index('</script>', i); cab, mot, fim = pg[:i], pg[i:j], pg[j:]
def troca(a, b, n=1):
    global mot
    assert mot.count(a) >= 1, a; mot = mot.replace(a, b)
imp = mot.strip().split('\n')[0]; troca(imp, ''); troca("const $=s=>document.querySelector(s),canvas=$('#c'),", "const canvas=$('#c'),"); troca("fetch('cidade.json')", "fetch(P+'cidade.json')"); troca('await fetch(u)', 'await fetch(P+u,{signal:fim.signal})'); troca('i.src=u;', 'i.src=P+u;'); troca('+.018;}', '+.034;}')
troca('function loop(t){requestAnimationFrame(loop);', 'function loop(t){if(fim.signal.aborted)return;requestAnimationFrame(loop);'); troca('passo(20);$(', 'if(fim.signal.aborted)return;passo(20);$('); troca("catch(e){console.error(e);", "catch(e){if(fim.signal.aborted)return;console.error(e);")
L = []
for s, n, m in ORD: js = open(A + '/../lugar/' + s + '.js').read().strip(); assert js.startswith('const L='); L.append(s + ':()=>(' + js[8:].rstrip(';') + ')'); shutil.copytree(src + '/o_' + s, dst + '/' + s, dirs_exist_ok=True, ignore=shutil.ignore_patterns('index.html'))
troca('/*LUGAR*/', 'const L={\n' + ',\n'.join(L) + '\n}[lugar]();\nfim.signal.addEventListener("abort",()=>{controls.dispose();scene.traverse(o=>{o.geometry?.dispose();o.material?.dispose?.()});renderer.dispose();renderer.forceContextLoss();});')
mot = imp + "\nconst $=s=>document.querySelector(s);\nasync function motor(lugar,fim){const P=lugar+'/',addEventListener=(t,f)=>window.addEventListener(t,f,{signal:fim.signal});\n" + mot + """
}
const LUGARES=""" + repr([list(o) for o in ORD]) + """;
let atual=null,qual='';
function abre(k){const o=LUGARES.find(l=>l[0]===k)||LUGARES[0];if(o[0]===qual)return;qual=o[0];atual?.abort();atual=new AbortController();window.__pronto=0;const c=$('#c'),n=c.cloneNode(false);c.replaceWith(n);$('#load').hidden=false;$('#load b').textContent='Carregando…';$('h1').textContent=o[1];$('#missao').textContent=o[2];document.querySelectorAll('[data-l]').forEach(b=>{const s=b.dataset.l===qual;b.setAttribute('aria-pressed',s);if(s)b.scrollIntoView({block:'nearest',inline:'center'});});motor(qual,atual).catch(e=>{console.error(e);$('#load b').textContent='Não carregou. Atualize a página.';});}
$('#lugares').innerHTML=LUGARES.map(l=>`<button data-l="${l[0]}">${l[1]}</button>`).join('');document.querySelectorAll('[data-l]').forEach(b=>b.onclick=()=>{abre(b.dataset.l);try{history.replaceState(null,'','#'+b.dataset.l)}catch{}});
addEventListener('hashchange',()=>abre(location.hash.slice(1)));abre(location.hash.slice(1));
"""
T = 'Estruturas de missão de Jujutsu'; cab = cab.replace('@TITULO@', T).replace('@BUSCA@', 'Prévia 3D em blocos das estruturas de missão de Jujutsu do mod Souls: ' + ', '.join(o[1] for o in ORD) + '. A pessoa escolhe a estrutura, a câmera e a hora do dia.')
cab = cab.replace('</style>', '#lugares{position:absolute;top:calc(10px + env(safe-area-inset-top,0px));left:50%;transform:translateX(-50%);display:flex;gap:3px;overflow-x:auto;max-width:calc(100vw - 24px);box-sizing:border-box;background:var(--panel);border:1px solid var(--line);border-radius:10px;padding:6px}#lugares button{flex:none}#info{top:calc(68px + env(safe-area-inset-top,0px))}#missao{font-weight:600}@media (max-width:720px){#cams{flex-wrap:nowrap;overflow-x:auto;justify-content:flex-start;max-width:100%}#cams button{flex:none}}\n</style>').replace('<div id="info">', '<nav id="lugares" aria-label="Estrutura"></nav>\n<div id="info">').replace('<p id="sub">', '<p id="missao"></p><p id="sub">')
open(dst + '/index.html', 'w').write(cab + mot + fim); print(sum(len(f) for _, _, f in os.walk(dst)), 'files')
