// Tudo que as 8 sombras fazem, cada coisa num clipe: parada, corrida, os 3 golpes do combo, os 2 ataques e a saida do chao.
const S = { igris: [3.04, 4.90, 7.4], beru: [5.70, 6.88, 9.0], tank: [4.67, 4.35, 9.6], iron: [5.16, 4.12, 8.4], tusk: [6.62, 5.75, 9.1], kaisel: [6.30, 5.22, 11.4], greed: [6.07, 5.36, 9.1], bellion: [4.76, 4.96, 9.7] };
const VEL = { igris: 1.15 * 21, beru: 34, tank: 23, iron: .95 * 12.5, tusk: 13, kaisel: 20, greed: 15, bellion: 24 };
const L = module.exports = [];
for (const k in S) {
  const K = k.toUpperCase();
  L.push({ nome: k + '_parado', cena: k, ato: 'ver', de: 3, ate: 9, sombra: K, fixo: true });
  const T0 = 2 * Math.PI / VEL[k]; const per = T0 * Math.max(1, Math.round(.9 / T0));
  L.push({ nome: k + '_corre', cena: k, ato: 'basico', pre: 'globalThis.__t = TRES[0][1]; TRES[0][1] = 42', antes: 'TRES[0][1] = globalThis.__t', de: .75, ate: .75 + per, sombra: K, fixo: true });
  for (let i = 0; i < 3; i++) L.push({ nome: k + '_b' + (i + 1), cena: k, ato: 'basico', de: 'cur.marcas[' + i + ']', ate: 'cur.fins[' + i + '] + .9', corpo: 'cur.fins[' + i + ']', sombra: K });
  L.push({ nome: k + '_a1', cena: k, ato: 'atacar', de: 0, ate: S[k][0] + .9, corpo: String(S[k][0]), sombra: K });
  L.push({ nome: k + '_a2', cena: k, ato: 'atacar2', de: 0, ate: S[k][1] + .9, corpo: String(S[k][1]), sombra: K });
  L.push({ nome: k + '_surge', cena: k, ato: 'surgir', de: 0, ate: S[k][2], sombra: K });
}
