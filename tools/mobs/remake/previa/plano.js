const REGRAS = ['Ataque tem vez: 1 ou 2 batem, o resto roda em volta e provoca. Acabou a pancadaria de todo mundo junto.', 'Todo golpe avisa com o corpo e deixa uma brecha. Na brecha o dano é dobrado.', 'Cada mob tem um truque só dele que você aprende e usa contra ele.', 'Grupo tem chefe. Derrubar o chefe primeiro acaba a luta mais cedo.', 'Limpou a área, ela descansa alguns minutos. Hoje nasce mob novo a cada 5 segundos.', 'O prêmio sai em almas que voam pra você, com um bônus grande quando o grupo todo cai.', 'Os mobs acompanham o seu Tier, e aparece a versão alfa, mais forte e pagando mais. Hoje os comuns de Dragon Ball e Naruto param de pagar no Tier 5.', 'Cada bioma tem elenco próprio. Hoje o mesmo dinossauro aparece em cinco.'];
const PLANO = [['Dragon Ball', [
  ['Terras do Dragão', ['Raptores: um pula de cada vez, e quem erra capota.', 'Tiranossauro: faça ele bater a cabeça na pedra.', 'Saibamen: jogue o que brilha em cima dos outros.', 'Patrulha da Fita Vermelha: devolva a granada.']],
  ['Deserto Vermelho', ['Bandidos de moto: derrube o piloto na curva.', 'Verme da areia: a areia treme antes de ele subir.', 'Chifrudo: investe de cabeça, bata no lado sem armadura.']],
  ['Monte Paozu', ['Tigre-dente-de-sabre: some no mato e volta por trás.', 'Ladrão urso (noite): a espada dele prende no chão.', 'Peixe gigante: puxe pra fora do rio.']],
  ['Norte Gelado', ['Só o Yeti, com três jeitos de lutar: rola na neve, arremessa gelo e congela o chão.']],
  ['Mar do Sul', ['Piratas: um atira do canhão, dá pra rebater a bala.', 'Caranguejo-canhão: vire de barriga pra cima.']],
  ['Terra Sagrada', ['Fita Vermelha de elite, com escudo e robô de combate. Perto da torre, só eles e o Bora.']],
  ['Picos', ['Pterodáctilos: agarre o que mergulha e monte.', 'Androide do Gero: agarra e suga, quebre a mão dele antes.']],
  ['Namek', ['Soldados do Freeza: o visor marca você, quebre o visor.', 'Sapo de Namek: engole e cospe os colegas.', 'Guerreiro namekiano: estica o braço, corte e ele recua.']]]],
 ['Naruto', [
  ['Vila da Folha', ['Ninjas renegados: um é o verdadeiro, os outros são clones.', 'Ninken: cão e dono atacam em dupla.']],
  ['Floresta da Morte', ['Centopeia gigante: suba nas costas.', 'Trio do Som: a parede de som só abre por trás.', 'Tigre da floresta: segue quem está ferido.']],
  ['Deserto do Vento', ['Marionetista: corte os fios e a marionete cai.', 'Escorpião da areia: o ferrão fica preso no chão.', 'Ninja do leque: voe com o vento dele.']],
  ['Mar da Névoa', ['Espadachim da névoa: some, o chapinhar entrega onde está.', 'Tubarão de água: seque com golpe forte.', 'Caranguejo gigante: quebre a pinça grande.']],
  ['Vila da Chuva', ['Ninjas da chuva: guarda-chuva vira escudo e chove agulha.', 'Garças de papel: molhadas, param de voar.']],
  ['Vale do Fim', ['Zetsu branco (noite): copia a sua cara e o seu combo.', 'Clone de madeira: brota dos pedaços, queime a raiz.', 'Corvos: viram um só ninja quando acertam.']],
  ['Monte Myoboku', ['Sapos ninjas: a língua puxa, dá pra puxar de volta.', 'Inseto gigante: comida de sapo, leve até eles.']]]],
 ['Jujutsu', [
  ['Shibuya', ['Transfigurados: se fundem em um grandão se você demorar.', 'Mosca: carrega os menores.', 'Maldição do metrô: vem pelo trilho, saia da linha.']],
  ['Floresta Negra', ['Mil olhos: só anda quando você não olha.', 'Verme: engole, bata por dentro.', 'Rastejante (noite): foge da luz.']],
  ['Templos', ['Sino amaldiçoado: cada badalada acorda um boneco.', 'Kitsune: a cauda certa é a verdadeira.']],
  ['Aldeia', ['Kuchisake: faz a pergunta e a sua resposta muda a luta.', 'Espantalho: parado até você virar as costas.', 'Poço: puxa pra dentro, segure na borda.']],
  ['Mar de Dagon', ['Embrião: estoura em cardume.', 'Afogado: segura o seu pé na maré.']],
  ['Campos de Hanami', ['Javali de raiz: bate na árvore e fica preso.', 'Broto: cresce se ninguém bater.', 'Guardião: a flor nas costas é o ponto fraco.']],
  ['Terras do Jogo', ['Golem de lava: esfria e racha depois do golpe.', 'Vulcãozinho: tampe antes de explodir.']],
  ['Kyoto', ['Lanternas: apague a certa e o resto some.', 'Oni: o porrete fica cravado no chão.', 'Boneco mecânico: perde peça a peça e muda de golpe.']],
  ['Colônia', ['Jogadores do abate: cada um com técnica própria e placar.', 'Larvas: comem os caídos e crescem.']]]]];
