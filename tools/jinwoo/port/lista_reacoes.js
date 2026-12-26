// As reacoes das 8 sombras com nome (tools/jinwoo/reacoes/99reacoes.js), um clipe cada. O primeiro segundo da cena so aquece.
const LONGO = 2 * Math.PI / 1.7, S = ['igris', 'beru', 'tank', 'iron', 'tusk', 'kaisel', 'greed', 'bellion'];
const lento = { tank: 1.2, iron: 1.2 }, plana = { tusk: 1, bellion: 1 };
const L = module.exports = [];
for (const k of S) {
  const K = k === 'kaisel', l = lento[k] || 1, D = { guarda: LONGO, olha: LONGO, anda: K ? 1.5 : plana[k] ? LONGO / 2 : 1.0 * l, ronda: K ? 0 : plana[k] ? LONGO / 2 : .84 * l, dano1: K ? .62 : k === 'tusk' ? .54 : .52, dano2: K ? .62 : k === 'tusk' ? .54 : .52, dano3: K ? .62 : .56, tonto: LONGO, voa: 1, pulo: K ? .8 : .62, queda: K ? 2 : .9, pouso: K ? .7 : .52, derrota: 1, voodano: K ? .62 : 0 };
  // o _parado entra junto so pra conferir malhas e materiais com os que o jogo ja tem
  L.push({ nome: k + '_parado', cena: k, ato: 'ver', de: 3, ate: 9, sombra: k.toUpperCase(), fixo: true });
  for (const n in D) if (D[n]) L.push({ nome: k + '_' + n, cena: k, ato: 'reac', pre: "REQ = ['" + k + "', '" + n + "']", de: 1, ate: 1 + D[n], sombra: k.toUpperCase(), fixo: true });
}
