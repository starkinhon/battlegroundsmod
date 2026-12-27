// modo comparar: o modelo antigo e o novo no jogo, mesma técnica, mesma câmera (prints feitos com tools/roteiros nas duas versões)
{ const $ = i => document.getElementById(i), F = window.FOTOS || {}; let id = '', k = 0, on = !!Object.keys(F).length;
  const mostra = () => { const L = F[id], v = on && !!L; document.body.classList.toggle('cmp', v); $('b3').hidden = !L; $('b3').textContent = v ? 'Ver em 3D' : 'Ver o antigo'; if (!v) return; k = Math.min(k, L.length - 1);
    for (const q of ['antigo', 'novo']) { const im = $(q); im.src = `${q}_${L[k][1]}.jpg`; im.alt = `${q == 'antigo' ? 'Modelo antigo' : 'Modelo novo'}: ${L[k][0]}`; }
    $('fs').replaceChildren(...L.map(([t], i) => { const b = document.createElement('button'); b.textContent = t; b.className = i == k ? 'on' : ''; b.onclick = () => { k = i; mostra(); }; return b; })); };
  window.comparaAbre = n => { id = n; k = 0; mostra(); }; $('b3').onclick = () => { on = !on; mostra(); };
  addEventListener('keydown', e => { const L = F[id], p = { ArrowRight: 1, ArrowLeft: -1 }[e.key]; if (p && L && document.body.classList.contains('cmp')) { k = (k + p + L.length) % L.length; mostra(); } }); }
