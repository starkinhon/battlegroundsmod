// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.starkinhon.soulsdev.SoulsDev;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

// Roteiro de teste: um .txt com um comando por linha, rodado sozinho pelo cliente. Linhas:
//   # comentário (e linha vazia) - ignorada
//   espera <ticks>                - espera (20 ticks = 1 s de relógio, mesmo com /tick rate lento)
//   espera arena <id> <max>       - espera o jogador entrar na arena de desafio <id> (ela fica pronta e ele é levado
//                                   pra lá), no máximo <max> ticks
//   espera bioma <id> <max>       - espera o jogador estar no bioma <id> (ex.: soulsbattlegrounds:vale_do_fim; o /dev irbioma
//                                   leva vários segundos achando o lugar), no máximo <max> ticks
//   espera area <tipo> <valor|-> <max> - espera a área aparecer na tela aberta (a do /devc alvo, com o mouse já nela),
//                                   no máximo <max> ticks; sem placa de vídeo a tela anda devagar
//   espera gente <n> <max>        - espera ter n jogadores no servidor: os dois clientes de um teste saem daqui juntos
//   sair                          - fecha o jogo (salva o mundo)
//   qualquer outra coisa          - comando, com ou sem "/" (/dev..., /devc..., /soul..., /tp, /tick rate 5...)
// Cada linha vai pro latest.log com [soulsdev] e o tick, pra casar com os quadros gravados.
//
// Onde fica: /devc roteiro <nome> procura <pasta do jogo>/soulsdev/roteiros/<nome>.txt e <repo>/tools/roteiros/<nome>.txt;
// também aceita caminho completo.
// Automático: gradle runClient -Proteiro=<nome ou caminho> roda ao entrar no mundo (veja AutoMundo).
public final class Roteiro {
    private static final int ESPERA_INICIAL = 60;

    private static List<String> linhas = List.of();
    private static int proxima;
    private static int espera;
    private static String esperaArena;
    private static String esperaAlvo;
    private static boolean esperaBando;
    private static int bandosVistos;
    private static String esperaBioma;
    private static String[] esperaArea;
    private static int esperaGente;
    private static String nome;
    private static boolean pendenteAuto;

    private Roteiro() {
    }

    public static Path achar(String nomeOuCaminho) {
        Path direto = Path.of(nomeOuCaminho);
        if (direto.isAbsolute() && Files.isRegularFile(direto)) {
            return direto;
        }
        Path pasta = Minecraft.getInstance().gameDirectory.toPath().resolve("soulsdev").resolve("roteiros");
        // No runClient a pasta do jogo é <repo>/run, então os roteiros do repo (tools/roteiros) também valem.
        Path doRepo = Minecraft.getInstance().gameDirectory.toPath().toAbsolutePath().normalize().getParent().resolve("tools").resolve("roteiros");
        for (Path p : List.of(pasta.resolve(nomeOuCaminho + ".txt"), pasta.resolve(nomeOuCaminho), doRepo.resolve(nomeOuCaminho + ".txt"),
                Minecraft.getInstance().gameDirectory.toPath().resolve(nomeOuCaminho))) {
            if (Files.isRegularFile(p)) {
                return p;
            }
        }
        return null;
    }

    public static String iniciar(String nomeOuCaminho, int esperaAntes) throws IOException {
        Path arquivo = achar(nomeOuCaminho);
        if (arquivo == null) {
            throw new IOException("roteiro não encontrado: " + nomeOuCaminho + " (procurei em soulsdev/roteiros/ e tools/roteiros/)");
        }
        linhas = new ArrayList<>(Files.readAllLines(arquivo, StandardCharsets.UTF_8));
        proxima = 0;
        espera = esperaAntes;
        nome = arquivo.getFileName().toString();
        SoulsDev.log("roteiro inicio " + arquivo + " (" + linhas.size() + " linhas)");
        return nome;
    }

    public static String parar() {
        String r = nome == null ? "nenhum roteiro rodando" : "roteiro parado: " + nome + " na linha " + proxima;
        linhas = List.of();
        nome = null;
        Teclas.soltarTodas();
        SoulsDev.log(r);
        return r;
    }

    public static boolean rodando() {
        return nome != null;
    }

    // Roteiro automático (gradle -Proteiro=...): começa quando o jogador entrar no mundo.
    public static void agendarAuto() {
        pendenteAuto = true;
    }

    private static boolean menu;

    static void noMenu() {
        menu = true;
        pendenteAuto = false;
        try {
            iniciar(System.getProperty("soulsdev.roteiro"), 60);
        } catch (IOException e) {
            SoulsDev.LOGGER.error("[soulsdev] {}", e.getMessage());
        }
    }

    // Os comandos que valem sem mundo aberto.
    private static void semMundo(String comando) {
        String[] p = comando.split("\\s+");
        SoulsDev.log(switch (p[1]) {
            case "print" -> "print " + Gravador.print(p[2]);
            case "alvo" -> TelaMouse.alvo(p[2], p.length > 3 ? p[3] : "");
            case "clique" -> TelaMouse.clicar(true, true);
            case "segurar" -> TelaMouse.clicar(true, false);
            case "soltar" -> TelaMouse.clicar(false, true);
            case "mouse" -> {
                TelaMouse.mover(Double.parseDouble(p[2]), Double.parseDouble(p[3]));
                yield "mouse";
            }
            case "interface" -> {
                DevCliente.escala(Integer.parseInt(p[2]));
                yield "interface " + p[2];
            }
            case "janela" -> {
                DevCliente.tamanho(Integer.parseInt(p[2]), Integer.parseInt(p[3]));
                yield "janela " + p[2] + "x" + p[3];
            }
            case "tecla" -> {
                Teclas.apertar(p[2], 2);
                yield "tecla " + p[2];
            }
            case "fps" -> p[2].equals("parar") ? Medidor.fechar() : p[2].equals("livre") ? Medidor.livre() : Medidor.comecar(p[2]);
            default -> "ERRO sem mundo: " + comando;
        });
    }

    @SubscribeEvent
    public static void entrou(ClientPlayerNetworkEvent.LoggingIn event) {
        String auto = System.getProperty("soulsdev.roteiro");
        if (pendenteAuto && auto != null && !auto.isBlank()) {
            pendenteAuto = false;
            try {
                iniciar(auto, ESPERA_INICIAL);
            } catch (IOException e) {
                SoulsDev.LOGGER.error("[soulsdev] {}", e.getMessage());
            }
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (nome == null || mc.player == null && !menu) {
            return;
        }
        if (mc.screen instanceof net.minecraft.client.gui.screens.ReceivingLevelScreen) {
            // Ainda carregando o mundo.
            return;
        }
        if (com.starkinhon.battlegroundsmod.client.PanoramaCapture.busy()) {
            // /souls panorama esperando os chunks carregarem: o roteiro para até a foto sair (Stark 03/12, panoramas furados)
            return;
        }
        if (espera > 0) {
            espera--;
            if (esperaArea != null) {
                boolean chegou = !TelaMouse.alvo(esperaArea[0], esperaArea[1].equals("-") ? "" : esperaArea[1]).startsWith("ERRO");
                if (chegou || espera == 0) {
                    SoulsDev.log("roteiro " + nome + ": area " + esperaArea[0] + " " + esperaArea[1] + (chegou ? " na tela" : " NAO apareceu a tempo"));
                    esperaArea = null;
                    espera = 0;
                }
            }
            if (esperaGente > 0) {
                boolean chegou = mc.player.connection.getOnlinePlayers().size() >= esperaGente;
                if (chegou || espera == 0) {
                    SoulsDev.log("roteiro " + nome + ": " + esperaGente + " jogadores" + (chegou ? "" : " NAO entraram a tempo"));
                    esperaGente = 0;
                    espera = 0;
                }
            }
            int respostas = com.starkinhon.battlegroundsmod.universe.Bandos.respostas;
            if (esperaBando && respostas != bandosVistos) {
                espera = 0;
            }
            if (esperaBando && espera == 0) {
                esperaBando = false;
                bandosVistos = respostas;
            }
            if (esperaBioma != null) {
                boolean chegou = mc.level.getBiome(mc.player.blockPosition()).unwrapKey()
                        .map(k -> k.location().toString().equals(esperaBioma)).orElse(false);
                if (chegou) {
                    SoulsDev.log("roteiro " + nome + ": bioma " + esperaBioma + " alcançado");
                    esperaBioma = null;
                    espera = 0;
                } else if (espera == 0) {
                    SoulsDev.log("roteiro " + nome + ": bioma " + esperaBioma + " NAO alcançado a tempo");
                    esperaBioma = null;
                }
            }
            if (esperaAlvo != null) {
                boolean chegou = esperaAlvo.startsWith("fase:") ? TelaMouse.faseX1() == Integer.parseInt(esperaAlvo.substring(5)) : TelaMouse.tem(esperaAlvo);
                if (chegou || espera == 0) {
                    SoulsDev.log("roteiro " + nome + ": " + esperaAlvo + (chegou ? " chegou" : " NAO chegou a tempo"));
                    esperaAlvo = null;
                    espera = 0;
                    if (!chegou) {      // o resto não faria sentido (e o outro cliente espera por este)
                        linhas = List.of("devc print naochegou", "espera 5", "sair");
                        proxima = 0;
                    }
                }
            }
            if (esperaArena != null) {
                if (com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.isArena(mc.player.level().dimension())
                        && esperaArena.equals(com.starkinhon.battlegroundsmod.challenge.ChallengeArenas.arenaAt(mc.player.getX(), mc.player.getZ()))) {
                    SoulsDev.log("roteiro " + nome + ": arena " + esperaArena + " pronta");
                    esperaArena = null;
                    espera = 0;
                } else if (espera == 0) {
                    SoulsDev.log("roteiro " + nome + ": arena " + esperaArena + " NAO ficou pronta a tempo");
                    esperaArena = null;
                }
            }
            return;
        }
        while (nome != null && proxima < linhas.size()) {
            int numero = proxima + 1;
            String linha = linhas.get(proxima++).trim();
            if (linha.isEmpty() || linha.startsWith("#")) {
                continue;
            }
            SoulsDev.log("roteiro " + nome + ":" + numero + " > " + linha);
            if (linha.startsWith("espera arena ")) {
                String[] p = linha.substring(13).trim().split("\\s+");
                try {
                    esperaArena = p[0];
                    espera = Integer.parseInt(p[1]);
                } catch (RuntimeException e) {
                    esperaArena = null;
                    erro(numero, "espera arena <id> <max>: " + linha);
                }
                return;
            }
            if (linha.startsWith("espera gente ")) {
                String[] p = linha.substring(13).trim().split("\\s+");
                esperaGente = Integer.parseInt(p[0]);
                espera = Integer.parseInt(p[1]);
                return;
            }
            if (linha.startsWith("espera area ")) {
                String[] p = linha.substring(12).trim().split("\\s+");
                try {
                    espera = Integer.parseInt(p[2]);
                    esperaArea = p;
                } catch (RuntimeException e) {
                    erro(numero, "espera area <tipo> <valor|-> <max>: " + linha);
                }
                return;
            }
            // espera bando <max>: até o /soul bando aqui responder
            if (linha.startsWith("espera bando ")) {
                esperaBando = true;
                espera = Integer.parseInt(linha.substring(13).trim());
                return;
            }
            // espera alvo <id de um botão da tela, ou convite> <max>; espera fase <n do X1> <max>
            if (linha.startsWith("espera alvo ") || linha.startsWith("espera fase ")) {
                String[] p = linha.substring(12).trim().split("\\s+");
                esperaAlvo = (linha.startsWith("espera fase ") ? "fase:" : "") + p[0];
                espera = Integer.parseInt(p[1]);
                return;
            }
            if (linha.startsWith("espera bioma ")) {
                String[] p = linha.substring(13).trim().split("\\s+");
                try {
                    esperaBioma = p[0];
                    espera = Integer.parseInt(p[1]);
                } catch (RuntimeException e) {
                    esperaBioma = null;
                    erro(numero, "espera bioma <id> <max>: " + linha);
                }
                return;
            }
            if (linha.startsWith("espera ")) {
                try {
                    espera = Integer.parseInt(linha.substring(7).trim());
                } catch (NumberFormatException e) {
                    erro(numero, "espera sem número: " + linha);
                }
                return;
            }
            if (linha.equals("sair")) {
                Gravador.parar();
                SoulsDev.log("roteiro sair: fechando o jogo");
                nome = null;
                mc.stop();
                return;
            }
            String comando = linha.startsWith("/") ? linha.substring(1) : linha;
            if (mc.player == null) {
                semMundo(comando);
                continue;
            }
            try {
                mc.player.connection.sendCommand(comando);
            } catch (RuntimeException e) {
                erro(numero, comando + ": " + e.getMessage());
            }
        }
        if (nome != null) {
            SoulsDev.log("roteiro fim " + nome);
            if (mc.player != null) mc.player.displayClientMessage(Component.literal("[devc] roteiro " + nome + " terminou"), false);
            nome = null;
        }
    }

    private static void erro(int numero, String texto) {
        SoulsDev.LOGGER.warn("[soulsdev] roteiro {}:{} ERRO {}", nome, numero, texto);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal("[devc] roteiro linha " + numero + ": " + texto), false);
        }
    }
}
