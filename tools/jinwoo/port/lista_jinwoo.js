// As tecnicas do proprio Jinwoo. Os golpes do slot 1 sao gravados no ar: quem apanha, sangra e leva a linha neon e do jogo.
const so = 'foes.forEach(F => scene.remove(F.g)); foes = []; evs.length = 0; ups.length = 0;';
const L = module.exports = [];
for (let i = 0; i < 5; i++) L.push({ nome: 'lam_c' + (i + 1), cena: 'laminas', ato: 'ver', antes: so + `T = 0; gil.g.position.set(0, groundY(0, 0), 0); gil.g.rotation.set(0, 0, 0); anim([[0, ${i ? 'LP.GUARDA' : 'LP.PARADO'}]], 0); at(.05, () => lmGolpe(${i}, null));`, de: .05, ate: i === 4 ? 1.35 : .85 });
L.push({ nome: 'lam_dash', cena: 'laminas', ato: 'dash', de: 0, ate: 3.2 }, { nome: 'lam_barragem', cena: 'laminas', ato: 'barragem', de: 0, ate: 3.6 });
L.push({ nome: 'lam_forte', cena: 'laminas', ato: 'ver', antes: so + 'T = 0; gil.g.position.set(0, groundY(0, 0), 0); gil.g.rotation.set(0, 0, 0); anim([[0, LP.PARADO]], 0); lmForte(null, .02, 1.18);', de: 0, ate: 3.2 });
for (const n of [1, 2, 3, 5]) L.push({ nome: 'z_toque' + n, cena: 'adagas', ato: 'usar', pre: 'zN = ' + n, de: 0, ate: 7.2 });
L.push({ nome: 'x_mao', cena: 'mao', ato: 'usar', de: 0, ate: 6.4 });
L.push({ nome: 'troca', cena: 'troca', ato: 'usar', de: 0, ate: 4.6, sem: ['sombras', 'legiao'] });
L.push({ nome: 'c_maos', cena: 'maosc', ato: 'usar', de: 0, ate: 6.8 });
L.push({ nome: 'queima', cena: 'queima', ato: 'usar', de: 0, ate: 4.8 }, { nome: 'queima_grupo', cena: 'queima', ato: 'grupo', de: 0, ate: 5.2 });
L.push({ nome: 'extr_alma', cena: 'extr', ato: 'alma', de: 0, ate: 11.2 }, { nome: 'extr_falha', cena: 'extr', ato: 'falha', de: 0, ate: 15 }, { nome: 'extr_comuns', cena: 'extr', ato: 'comuns', de: 0, ate: 9.8, sem: ['legiao'] });
L.push({ nome: 'soltas', cena: 'soltas', ato: 'usar', de: 0, ate: 5.6 });
L.push({ nome: 'roxo', cena: 'roxo', ato: 'usar', de: 0, ate: 14, sem: ['sombras', 'legiao'] }, { nome: 'dominio', cena: 'dominio', ato: 'usar', de: 0, ate: 25.5, sem: ['sombras', 'legiao'] });
