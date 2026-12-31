// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Clash de poderes: o corpo de quem perde (t em ticks do clipe, 20 = 1 s). As poses são as da prévia aprovada em 31/12/2026
// (forja/clash-v2/site/jogo.js); os tempos são os de combat/clash/Clash.java.
(function (root) {
const PA = { hip: [0, 12, 0], lean: 0, ra: [0, -86], la: [0, -86], hp: 0, fr: [-2.2, 0, 0], fl: [2.2, 0, 0] };
// ---- arrastado pelo golpe: dobrado em volta dele, de costas pro caminho, os braços e as pernas pra frente ----
const puxa = i => ({ t: 3 + i * 3, hip: [0, 10, 0], lean: 36 + (i % 2 ? 2 : -2), ra: [26, i % 2 ? 16 : 0], la: [-26, i % 2 ? -4 : 12], hp: 30, fr: [-2.8, 3 + (i % 2 ? .8 : 0), 8], fl: [2.8, 5 - (i % 2 ? .8 : 0), 9] });
const arrasto = [{ t: 0, ...PA }, ...Array.from({ length: 12 }, (_, i) => puxa(i))];
// ---- desintegrado: vê a luz chegar e protege o rosto; depois ela abre os braços dele e o leva pra trás ----
const medo = { hip: [0, 10.6, 0], lean: 10, ra: [-34, -4], la: [34, 2], hp: 4, fr: [-2.8, 0, -4], fl: [2.8, 0, 3.5] };
const desintegra = [{ t: 0, ...PA }, { t: 3, ...medo, ease: 'out' }, { t: 27, ...medo }, { t: 59, hip: [0, 10.6, 0], lean: -16, ra: [62, 14], la: [-62, 22], hp: -26, fr: [-2.8, 0, 2], fl: [2.8, 1.5, 4] }, { t: 90, ease: 'linear' }];
// ---- jogado pra dentro da cratera: voa, cai de costas, fica no chão e levanta apoiado num joelho ----
const caido = [{ t: 0, ...PA, ra: [-24, 30], la: [24, 30], hp: -28 }, { t: 1.4, hip: [0, 11, 0], lean: 30, ra: [20, 10], la: [-20, 10], hp: 26, fr: [-2.4, 2, 6], fl: [2.4, 3, 6], ease: 'out' },
  { t: 12, hip: [0, 8, 0], lean: -50, ra: [50, 60], la: [-40, 70], hp: -30, fr: [-3, 7, 8], fl: [3, 5, 9] }, { t: 26, hip: [0, 3, 0], lean: -78, ra: [76, 20], la: [-84, 14], hp: -50, fr: [-3, 3, 11], fl: [3, 2, 11.4] },
  { t: 33, hip: [0, 2.3, 0], lean: -86, ra: [84, 6], la: [-84, 6], hp: -66, fr: [-3, 2, 11.6], fl: [3, 2, 11.6], ease: 'in' }, { t: 43, ease: 'linear' },
  { t: 53, hip: [0, 2.6, 0], lean: -44, ra: [26, -62], la: [-30, -58], hp: 6, fr: [-3, 1, 11.4], fl: [3, 1, 11] }, { t: 67, hip: [0, 6.4, 0], lean: 34, ra: [14, -74], la: [-22, -58], hp: 34, fr: [-2.6, .6, -9.5], fl: [2.6, 0, 3.6] }, { t: 74, ease: 'linear' }];
const SKILLS = [{ id: 'clash.arrasto', nome: 'Arrastado', chaves: arrasto, fim: 36 }, { id: 'clash.desintegra', nome: 'Desintegrado', chaves: desintegra, fim: 90 }, { id: 'clash.caido', nome: 'Caído', chaves: caido, fim: 74 }];
const EXPORTA = grava => { for (const k of SKILLS) grava(k.id, k.chaves, k.fim, { mira: false, enxuga: true }); };
if (typeof module !== 'undefined') module.exports = { SKILLS, EXPORTA };
else root.Clash = { SKILLS };
})(typeof window !== 'undefined' ? window : this);
