# Souls: Battlegrounds - port pra Forge 1.20.1

Este branch NUNCA vai pra `main`. O jar sai na release `forge-1.20.1` do GitHub.

Como funciona:

- `src/main/java` e `src/main/resources` ficam IGUAIS aos da `main` (NeoForge 1.21.1). Pra atualizar o port,
  basta fazer merge da `main` aqui.
- `port1201/convert.py` gera o código 1.20.1 em `build/port/` antes de compilar: troca as APIs que mudaram
  (regras no próprio script) e aplica os arquivos de `port1201/overrides/` (arquivos portados à mão).
- `port1201/compat/java` = camada de compatibilidade: classes com a cara da API da NeoForge 1.21 por cima do
  Forge 1.20.1 (eventos, rede, attachments, registros) e utilitários de render/codec.
- `port1201/overrides/overrides.json` guarda o hash do arquivo original de cada override. Se a `main` mudar
  um arquivo que tem override, o convert.py avisa (o override tem que ser refeito com a mudança).

Pacotes `net.minecraft.*` que JÁ EXISTEM no 1.20.1 não podem receber classes nossas (o Java recusa pacote
dividido entre dois módulos). Shims só vão em pacotes `net.neoforged.*` ou em pacotes que não existem no 1.20.1
(ex.: `net.minecraft.network.codec`); o resto vai em `com.starkinhon.battlegroundsmod.port`.
