// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.starkinhon.soulsdev.SoulsDev;

import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

// /devc: comandos de teste do lado do cliente (não precisam de cheats). Ajuda: /devc ajuda.
public final class DevCliente {
    private static final String[] AJUDA = {
            "/devc roteiro <nome|caminho>  - roda soulsdev/roteiros/<nome>.txt (/devc roteiro parar)",
            "/devc tecla <tecla> [ticks]  - aperta de verdade: z x c v b, shift, alt, espaco, ataque, usar, frente...",
            "/devc camera lado|frente|tras <dist> [altura]  /  cima <dist>  - segue e olha pro jogador",
            "/devc camera duelo <dist> [altura]  - de lado, centrada entre você e o mob/boss mais perto",
            "/devc camera ponto <x> <y> <z>  /  fixa <x> <y> <z> <yaw> <pitch>  /  congelar  /  jogador",
            "/devc vista primeira|terceira|frente  - câmera normal do Minecraft (F5)",
            "/devc olhar <yaw> <pitch>  - gira o jogador",
            "/devc mirar  /  mirar seguir  /  mirar parar  - mira no mob/boss mais perto (seguir = todo tick)",
            "/devc forja <skill> [momento] [distancia]  - efeitos da Forja da skill, parados na sua frente",
            "/devc hud on|off   /devc chat on|off   /devc fov <30-110>   /devc janela <largura> <altura>",
            "/devc print <nome>  - PNG em _claude_shots (subpastas valem: luffy/z1)",
            "/devc gravar <nome> [cada N quadros]  /  gravar parar  - um PNG por quadro",
            "/devc marca <texto>  - escreve no latest.log (pra achar o momento depois)",
            "/devc anim [skill] [novo|mod]  - editor de animação (F7 abre na última skill usada); novo = do zero, mod = a do jogo",
            "/devc fechar  - fecha a tela aberta   /devc sair  - fecha o jogo",
            "/devc mouse <x> <y>  - põe o mouse nesse ponto da tela (pixels de GUI)",
            "/devc alvo <alma <id>|cap <n>|skill <n>|botao|previa|clipe <i>|video|baixaAlma|baixaTudo|pele|roupa|minha|sorte|swap>  - mouse em cima disso no Livro das Almas",
            "/devc clique  /  segurar  /  soltar  - botão esquerdo na tela aberta"};

    private DevCliente() {
    }

    @SubscribeEvent
    public static void registrar(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("devc");
        root.executes(c -> ajuda(c.getSource()));
        root.then(Commands.literal("ajuda").executes(c -> ajuda(c.getSource())));
        root.then(Commands.literal("roteiro")
                .then(Commands.literal("parar").executes(c -> ok(c, Roteiro.parar())))
                .then(Commands.argument("nome", StringArgumentType.greedyString()).executes(c -> {
                    try {
                        return ok(c, "roteiro " + Roteiro.iniciar(StringArgumentType.getString(c, "nome"), 0));
                    } catch (Exception e) {
                        return erro(c, e.getMessage());
                    }
                })));
        // editor de animação (também abre com F7 na última skill usada)
        root.then(Commands.literal("anim")
                .executes(c -> ok(c, com.starkinhon.soulsdev.client.anim.AnimEditor.pedir(null, null)))
                .then(Commands.argument("skill", StringArgumentType.word())
                        .executes(c -> ok(c, com.starkinhon.soulsdev.client.anim.AnimEditor.pedir(StringArgumentType.getString(c, "skill"), null)))
                        .then(Commands.literal("novo").executes(c -> ok(c,
                                com.starkinhon.soulsdev.client.anim.AnimEditor.pedir(StringArgumentType.getString(c, "skill"), true))))
                        .then(Commands.literal("mod").executes(c -> ok(c,
                                com.starkinhon.soulsdev.client.anim.AnimEditor.pedir(StringArgumentType.getString(c, "skill"), false))))));
        root.then(Commands.literal("tecla")
                .then(Commands.argument("tecla", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("z", "x", "c", "v", "b", "shift", "alt", "espaco",
                                "ataque", "usar", "frente", "tras", "esquerda", "direita", "g", "r", "f", "k", "h"), b))
                        .executes(c -> tecla(c, 2))
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(1))
                                .executes(c -> tecla(c, IntegerArgumentType.getInteger(c, "ticks"))))));
        LiteralArgumentBuilder<CommandSourceStack> camera = Commands.literal("camera");
        for (String nome : List.of("lado", "frente", "tras", "duelo")) {
            camera.then(Commands.literal(nome)
                    .then(Commands.argument("dist", DoubleArgumentType.doubleArg(0.5, 200))
                            .executes(c -> camera(c, nome, DoubleArgumentType.getDouble(c, "dist"), 0))
                            .then(Commands.argument("altura", DoubleArgumentType.doubleArg(-100, 200))
                                    .executes(c -> camera(c, nome, DoubleArgumentType.getDouble(c, "dist"),
                                            DoubleArgumentType.getDouble(c, "altura"))))));
        }
        camera.then(Commands.literal("cima")
                .then(Commands.argument("dist", DoubleArgumentType.doubleArg(0.5, 300))
                        .executes(c -> camera(c, "cima", DoubleArgumentType.getDouble(c, "dist"), 0))));
        camera.then(Commands.literal("ponto")
                .then(Commands.argument("x", DoubleArgumentType.doubleArg())
                        .then(Commands.argument("y", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("z", DoubleArgumentType.doubleArg()).executes(c -> {
                                    CameraDev.ponto(xyz(c));
                                    return ok(c, "câmera no ponto");
                                })))));
        camera.then(Commands.literal("fixa")
                .then(Commands.argument("x", DoubleArgumentType.doubleArg())
                        .then(Commands.argument("y", DoubleArgumentType.doubleArg())
                                .then(Commands.argument("z", DoubleArgumentType.doubleArg())
                                        .then(Commands.argument("yaw", FloatArgumentType.floatArg())
                                                .then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90)).executes(c -> {
                                                    CameraDev.fixa(xyz(c), FloatArgumentType.getFloat(c, "yaw"), FloatArgumentType.getFloat(c, "pitch"));
                                                    return ok(c, "câmera fixa");
                                                })))))));
        camera.then(Commands.literal("congelar").executes(c -> {
            CameraDev.congelar();
            return ok(c, "câmera congelada");
        }));
        camera.then(Commands.literal("jogador").executes(c -> {
            CameraDev.desligar();
            return ok(c, "câmera normal");
        }));
        root.then(camera);
        root.then(Commands.literal("vista")
                .then(Commands.literal("primeira").executes(c -> vista(c, CameraType.FIRST_PERSON)))
                .then(Commands.literal("terceira").executes(c -> vista(c, CameraType.THIRD_PERSON_BACK)))
                .then(Commands.literal("frente").executes(c -> vista(c, CameraType.THIRD_PERSON_FRONT))));
        root.then(Commands.literal("olhar")
                .then(Commands.argument("yaw", FloatArgumentType.floatArg())
                        .then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90)).executes(c -> {
                            Player p = Minecraft.getInstance().player;
                            float yaw = FloatArgumentType.getFloat(c, "yaw");
                            float pitch = FloatArgumentType.getFloat(c, "pitch");
                            p.setYRot(yaw);
                            p.setXRot(pitch);
                            p.yRotO = yaw;
                            p.xRotO = pitch;
                            p.setYHeadRot(yaw);
                            com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt.yaw(yaw);
                            com.starkinhon.battlegroundsmod.client.ShoulderSurfingUlt.pitch(pitch);
                            return ok(c, "olhar " + yaw + " " + pitch);
                        }))));
        root.then(Commands.literal("mirar")
                .executes(c -> {
                    String alvo = Mira.mirar();
                    return alvo == null ? erro(c, "nenhum mob perto") : ok(c, "mirando " + alvo);
                })
                .then(Commands.literal("seguir").executes(c -> {
                    Mira.seguir(true);
                    return ok(c, "mira seguindo o mais perto");
                }))
                .then(Commands.literal("parar").executes(c -> {
                    Mira.seguir(false);
                    return ok(c, "mira parada");
                })));
        root.then(Commands.literal("forja")
                .then(Commands.argument("skill", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(ForjaFx.skills(), b))
                        .executes(c -> forja(c, null, 4))
                        .then(Commands.argument("momento", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(ForjaFx.momentos(StringArgumentType.getString(c, "skill")), b))
                                .executes(c -> forja(c, StringArgumentType.getString(c, "momento"), 4))
                                .then(Commands.argument("distancia", DoubleArgumentType.doubleArg(0, 64))
                                        .executes(c -> forja(c, StringArgumentType.getString(c, "momento"),
                                                DoubleArgumentType.getDouble(c, "distancia")))))));
        root.then(Commands.literal("hud")
                .then(Commands.literal("on").executes(c -> hud(c, true)))
                .then(Commands.literal("off").executes(c -> hud(c, false))));
        // chat escondido nas gravações (2ª rodada do #318: o chat cobria o personagem em 854x480)
        root.then(Commands.literal("chat")
                .then(Commands.literal("on").executes(c -> chat(c, true)))
                .then(Commands.literal("off").executes(c -> chat(c, false))));
        root.then(Commands.literal("fov")
                .then(Commands.argument("graus", IntegerArgumentType.integer(30, 110)).executes(c -> {
                    int graus = IntegerArgumentType.getInteger(c, "graus");
                    Minecraft.getInstance().options.fov().set(graus);
                    return ok(c, "fov " + graus);
                })));
        root.then(Commands.literal("janela")
                .then(Commands.argument("largura", IntegerArgumentType.integer(320, 7680))
                        .then(Commands.argument("altura", IntegerArgumentType.integer(240, 4320)).executes(c -> {
                            int w = IntegerArgumentType.getInteger(c, "largura");
                            int h = IntegerArgumentType.getInteger(c, "altura");
                            tamanho(w, h);
                            return ok(c, "janela " + w + "x" + h);
                        }))));
        // o tamanho da interface, como em Opções de vídeo (0 = automático)
        root.then(Commands.literal("interface").then(Commands.argument("tamanho", IntegerArgumentType.integer(0, 12)).executes(c -> {
            escala(IntegerArgumentType.getInteger(c, "tamanho"));
            return ok(c, "interface " + Minecraft.getInstance().getWindow().getGuiScale());
        })));
        root.then(Commands.literal("print")
                .then(Commands.argument("nome", StringArgumentType.greedyString())
                        .executes(c -> ok(c, "print " + Gravador.print(StringArgumentType.getString(c, "nome"))))));
        for (boolean liga : new boolean[] {true, false}) {
            root.then(Commands.literal("aura").then(Commands.literal(liga ? "nova" : "antiga").executes(c -> {
                com.starkinhon.battlegroundsmod.client.fx.ult.AuraNova.antiga = !liga;
                return ok(c, "aura " + (liga ? "nova" : "antiga"));
            })));
            root.then(Commands.literal("luzes").then(Commands.literal(liga ? "liga" : "desliga").executes(c -> {
                com.starkinhon.battlegroundsmod.client.fx.ult.Luzes.liga = liga;
                return ok(c, "luz de um ataque no outro " + (liga ? "ligada" : "desligada"));
            })));
            root.then(Commands.literal("mistura").then(Commands.literal(liga ? "liga" : "desliga").executes(c -> {
                com.starkinhon.battlegroundsmod.client.fx.ult.UltCena.mistura = liga;
                return ok(c, "mistura dos efeitos " + (liga ? "ligada" : "desligada"));
            })));
        }
        root.then(Commands.literal("par").executes(c -> {
            Gravador.parLuz = false;
            return ok(c, Gravador.par(true));
        }).then(Commands.literal("luz").executes(c -> {
            Gravador.parLuz = true;
            return ok(c, Gravador.par(true));
        })).then(Commands.literal("parar").executes(c -> ok(c, Gravador.par(false)))));
        // nome com "/" (subpasta) precisa de texto livre: o último pedaço, se for número, é o "cada N quadros".
        root.then(Commands.literal("gravar")
                .then(Commands.literal("parar").executes(c -> ok(c, Gravador.parar())))
                .then(Commands.argument("nome", StringArgumentType.greedyString()).executes(c -> {
                    String[] partes = StringArgumentType.getString(c, "nome").trim().split("\\s+");
                    int cada = 1;
                    String nome = partes[0];
                    if (partes.length > 1 && partes[partes.length - 1].matches("\\d{1,3}fps")) {
                        int fps = Integer.parseInt(partes[partes.length - 1].replace("fps", ""));
                        return ok(c, "gravando em " + Gravador.gravarVideo(nome, Math.max(1, fps)));
                    }
                    if (partes.length > 1) {
                        try {
                            cada = Integer.parseInt(partes[partes.length - 1]);
                        } catch (NumberFormatException e) {
                            return erro(c, "gravar <nome> [cada N quadros]");
                        }
                    }
                    return ok(c, "gravando em " + Gravador.gravar(nome, Math.max(1, Math.min(60, cada))));
                })));
        root.then(Commands.literal("luz").then(Commands.argument("raio", IntegerArgumentType.integer(1, 80)).executes(c -> {
            String linha = LuzCliente.confere(IntegerArgumentType.getInteger(c, "raio"));
            com.starkinhon.soulsdev.SoulsDev.LOGGER.info("[soulsdev] {}", linha);
            return ok(c, linha);
        })));
        root.then(Commands.literal("fps")
                .then(Commands.literal("parar").executes(c -> ok(c, Medidor.fechar())))
                .then(Commands.literal("livre").executes(c -> ok(c, Medidor.livre())))
                .then(Commands.argument("nome", StringArgumentType.greedyString()).executes(c -> ok(c, Medidor.comecar(StringArgumentType.getString(c, "nome"))))));
        root.then(Commands.literal("marca")
                .then(Commands.argument("texto", StringArgumentType.greedyString())
                        .executes(c -> ok(c, "MARCA " + StringArgumentType.getString(c, "texto")))));
        root.then(Commands.literal("mouse")
                .then(Commands.argument("x", DoubleArgumentType.doubleArg(0, 10000))
                        .then(Commands.argument("y", DoubleArgumentType.doubleArg(0, 10000))
                                .executes(c -> {
                                    TelaMouse.mover(DoubleArgumentType.getDouble(c, "x"), DoubleArgumentType.getDouble(c, "y"));
                                    return ok(c, "mouse em " + DoubleArgumentType.getDouble(c, "x") + " " + DoubleArgumentType.getDouble(c, "y"));
                                }))));
        root.then(Commands.literal("alvo")
                .then(Commands.argument("tipo", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("alma", "cap", "skill", "botao", "previa", "clipe", "video", "baixaAlma", "baixaTudo", "pele", "roupa", "minha", "sorte", "swap"), b))
                        .executes(c -> alvo(c, StringArgumentType.getString(c, "tipo"), ""))
                        .then(Commands.argument("valor", StringArgumentType.word())
                                .executes(c -> alvo(c, StringArgumentType.getString(c, "tipo"), StringArgumentType.getString(c, "valor"))))));
        // Escreve na tela aberta, letra por letra.
        root.then(Commands.literal("letras").then(Commands.argument("texto", StringArgumentType.greedyString()).executes(c -> {
            var tela = Minecraft.getInstance().screen;
            if (tela == null) {
                return erro(c, "nenhuma tela aberta");
            }
            for (char l : StringArgumentType.getString(c, "texto").toCharArray()) {
                tela.charTyped(l, 0);
            }
            return ok(c, "letras");
        })));
        // O olho da Makima e o contrato do Ritual sem ter fantoches: /devc makima roda <guardados> <fora> | ritual <linhas>
        root.then(Commands.literal("makima").then(Commands.argument("que", StringArgumentType.greedyString()).executes(c -> {
            String[] a = StringArgumentType.getString(c, "que").split("\\s+");
            int n = Integer.parseInt(a[1]);
            java.util.ArrayList<String> l = new java.util.ArrayList<>();
            if (a[0].equals("roda")) {
                int fora = Integer.parseInt(a[2]);
                String[] fs = {"minecraft:skeleton|Esqueleto", "soulsbattlegrounds:sukuna|Sukuna", "minecraft:creeper|Creeper", "minecraft:pillager|Saqueador"};
                String[] gs = {"minecraft:zombie|Zumbi", "minecraft:husk|Zumbi-múmia", "minecraft:drowned|Afogado", "minecraft:iron_golem|Golem de Ferro", "minecraft:spider|Aranha",
                        "minecraft:enderman|Enderman", "minecraft:witch|Bruxa", "minecraft:wolf|Lobo", "minecraft:ravager|Devastador"};
                for (int i = 0; i < fora; i++) {
                    l.add("@" + (900000 + i) + "|" + (i == 1 ? 1 : 0) + "|" + (i + 1) % 4 + "|" + fs[i]);
                }
                for (int i = 0; i < n; i++) {
                    l.add(gs[i].split("\\|")[1] + "|" + gs[i].split("\\|")[0]);
                }
                com.starkinhon.battlegroundsmod.client.ClientHooks.makimaOpen(0, fora, l);
                try {
                    // ninguém segura o C de verdade
                    var f = com.starkinhon.battlegroundsmod.client.x1.MakimaWheel.class.getDeclaredField("age");
                    f.setAccessible(true);
                    f.setInt(Minecraft.getInstance().screen, -100000);
                } catch (ReflectiveOperationException e) {
                    return erro(c, e.toString());
                }
            } else {
                l.addAll(List.of("Ryomen Sukuna|ratos|sukuna|sukuna,Rei das Maldições|Rei das Maldições", "Son Goku|olhos|goku|goku|Saiyajin da Terra", "Zumbi|olhos|zombie|zombie|",
                        "Esqueleto|golpe|skeleton|skeleton|", "Dev|golpe|player||", "Satoru Gojo|ratos|six_eyes|gojo|O Mais Forte", "Sasuke Uchiha|golpe|sasuke|sasuke|O Vingador"));
                com.starkinhon.battlegroundsmod.client.ClientHooks.makimaOpen(1, n, l);
            }
            return ok(c, "makima " + a[0]);
        })));
        // O Diário em qualquer ponto: /devc diario <db> <naruto> <jujutsu> <fim 0-2> <universo|-> [cheio] (cheio = missões em todo estado)
        root.then(Commands.literal("diario").then(Commands.argument("que", StringArgumentType.greedyString()).executes(c -> {
            String[] a = StringArgumentType.getString(c, "que").split(" ");
            com.starkinhon.battlegroundsmod.client.ClientHooks.path(a[4].equals("-") ? "" : a[4],
                    List.of(Integer.parseInt(a[0]), Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3])), "", false);
            if (a.length > 5) {
                var eu = Minecraft.getInstance().player;
                String w = eu.level().dimension().location().toString();
                List<String> l = new java.util.ArrayList<>();
                int n = 0;
                for (String m : ("kame andamento 1,1,0,0;capsula pronta;goku concluida 1,1;karin pronta;nave feita 120;cell pronta;raditz oculta;babidi oculta;buu pronta;guru oculta;vila oculta;"
                        + "folha andamento 1,24;morte pronta;nevoa oculta;chuva oculta;vale feita 1;myoboku pronta").split(";")) {
                    String[] q = m.split(" ");
                    n++;
                    l.add(q[0] + "|" + q[1] + "|" + (q.length > 2 ? q[2] : "") + "|" + (q[1].equals("oculta") ? 0 : 1) + "|" + (eu.getBlockX() + n * 137 % 900 - 300) + "|" + (eu.getBlockZ() + n * 211 % 1100 - 500) + "|" + w);
                }
                com.starkinhon.battlegroundsmod.client.ui.Journal.apply(l, "kame");
            }
            return ok(c, "diario");
        })));
        // O que aparece por cima do jogo, sem jogar: /devc beira missao <id> <n> <m> | chegada <missao> | feito <missao> <quest|-> <premios,> |
        // intro <kind> <id|-> <a> <b> | momento <kind> <alma> <nivel> <slot> <pontos> | conversa <missao|-> <aceite> | dica <NOME>
        root.then(Commands.literal("beira").then(Commands.argument("que", StringArgumentType.greedyString()).executes(c -> {
            String[] a = StringArgumentType.getString(c, "que").split(" ");
            var eu = Minecraft.getInstance().player;
            switch (a[0]) {
                case "missao" -> com.starkinhon.battlegroundsmod.client.ClientHooks.quest(a[1].equals("-") ? "" : a[1], Integer.parseInt(a[2]), Integer.parseInt(a[3]), eu.getBlockX() + 180,
                        eu.getBlockZ() + 220, 1);
                case "chegada" -> com.starkinhon.battlegroundsmod.client.QuestHud.event(a[1], "", 0, false, List.of());
                case "feito" -> com.starkinhon.battlegroundsmod.client.QuestHud.event(a[1], a[2].equals("-") ? "" : a[2], 0, true, java.util.Arrays.stream(a[3].split(",")).map(q -> q.replace('*', ' ')).toList());
                case "intro" -> com.starkinhon.battlegroundsmod.client.IntroHud.receive(a[1], a[2].equals("-") ? "" : a[2], Integer.parseInt(a[3]), Integer.parseInt(a[4]));
                case "momento" -> com.starkinhon.battlegroundsmod.client.fx.DespertarFx.start(new com.starkinhon.battlegroundsmod.network.ModPayloads.SoulMoment(eu.getId(), Integer.parseInt(a[1]), a[2],
                        Integer.parseInt(a[3]), Integer.parseInt(a[4]), Integer.parseInt(a[5]), false, 0, 0, 0));
                case "conversa" -> {
                    var perto = eu.level().getEntities(eu, eu.getBoundingBox().inflate(12)).stream().filter(e -> e instanceof net.minecraft.world.entity.LivingEntity)
                            .min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(eu)));
                    if (perto.isEmpty()) {
                        return erro(c, "ninguém perto pra conversar");
                    }
                    String sep = com.starkinhon.battlegroundsmod.npc.Talks.SEP;
                    com.starkinhon.battlegroundsmod.client.TalkScreen.open(new com.starkinhon.battlegroundsmod.network.ModPayloads.OpenTalk(perto.get().getId(), "", "\"" + perto.get().getName().getString() + "\"",
                            a[1].equals("-") ? "" : a[1], "\"O diretor te mandou? Então senta aí, que a conversa é longa e o treino é maior ainda.\"", "", a[2],
                            a[2].equals("perguntas") ? List.of("\"Quem é você?\"" + sep + "\"Alguém que já apanhou muito.\"" + sep + "0", "\"Como eu fico forte?\"" + sep + "\"Lutando.\"" + sep + "0",
                                    "\"Vamos treinar\"" + sep + "\"Bora.\"" + sep + "0") : List.of(), false));
                }
                case "responde" -> com.starkinhon.battlegroundsmod.client.TalkScreen.reply(List.of("\"Isso! Vamos começar agora mesmo.\""), true);
                case "dica" -> {
                    try {
                        var k = com.starkinhon.battlegroundsmod.client.FirstTips.class;
                        var f = k.getDeclaredField(a[1]);
                        var m = k.getDeclaredField("shown");
                        var q = k.getDeclaredField("shownAt");
                        f.setAccessible(true);
                        m.setAccessible(true);
                        q.setAccessible(true);
                        m.set(null, f.get(null));
                        q.set(null, System.currentTimeMillis());
                    } catch (ReflectiveOperationException e) {
                        return erro(c, "dica " + e);
                    }
                }
                default -> {
                    return erro(c, "beira " + a[0]);
                }
            }
            return ok(c, "beira " + a[0]);
        })));
        // As telas da Dungeon sem jogar a dungeon: /devc dungeon modo|vitoria|cartas <normal|caos> <chefe> <alma> [cartas] [vencidas]
        root.then(Commands.literal("dungeon").then(Commands.argument("que", StringArgumentType.greedyString()).executes(c -> {
            String[] a = StringArgumentType.getString(c, "que").split("\\s+");
            Minecraft.getInstance().setScreen(null);
            if (a[0].equals("modo")) {
                com.starkinhon.battlegroundsmod.client.x1.DungeonChoiceScreen.mode(new com.starkinhon.battlegroundsmod.network.ModPayloads.DungeonModeAsk(3, 35, 2));
                return ok(c, "dungeon modo");
            }
            boolean caos = a[1].equals("caos");
            List<String> venc = List.of((a.length > 5 ? a[5] : "kuririn,kakashi,goku,rukia,sukuna").split(","));
            com.starkinhon.battlegroundsmod.client.x1.DungeonChoiceScreen.choices(new com.starkinhon.battlegroundsmod.network.ModPayloads.DungeonChoices(caos,
                    List.of((a.length > 4 ? a[4] : caos ? "roubar,roleta,ginyu,kit" : "senzu,acaso,escolhida").split(",")), 3, venc.size() + 1, 35,
                    a[3].equals("-") ? "" : a[3], a[0].equals("vitoria") ? a[2] : "", a[2], venc, false, caos));
            return ok(c, "dungeon " + a[0]);
        })));
        // A tela final do 2v2/3v3 com essas almas, sem lutar: /devc x1fim sukuna,kakashi,gojo,goku
        root.then(Commands.literal("x1fim").then(Commands.argument("almas", StringArgumentType.greedyString()).executes(c -> {
            String[] a = StringArgumentType.getString(c, "almas").split(",");
            var t = new net.minecraft.nbt.CompoundTag();
            t.putInt("fase", com.starkinhon.battlegroundsmod.challenge.X1.END);
            t.putInt("tam", a.length / 2);
            t.putInt("meta", 2);
            t.putInt("vence0", 2);
            t.putString("arena", "gojo");
            t.putInt("ko0", 9);
            for (int i = 0; i < a.length; i++) {
                t.putString("alma" + i, a[i]);
                t.putString("nome" + i, "Dev");
                t.putBoolean("robo" + i, i > 0);
                t.putInt("dano" + i, 1234);
            }
            Minecraft.getInstance().setScreen(null);
            com.starkinhon.battlegroundsmod.client.x1.X1Client.sync(t);
            return ok(c, "fim " + a[0]);
        })));
        root.then(Commands.literal("clique").executes(c -> ok(c, TelaMouse.clicar(true, true))));
        root.then(Commands.literal("direito").executes(c -> ok(c, TelaMouse.direito())));
        root.then(Commands.literal("segurar").executes(c -> ok(c, TelaMouse.clicar(true, false))));
        root.then(Commands.literal("soltar").executes(c -> ok(c, TelaMouse.clicar(false, true))));
        root.then(Commands.literal("pausa").executes(c -> {
            Minecraft.getInstance().pauseGame(false);
            return ok(c, "menu do ESC");
        }));
        root.then(Commands.literal("fechar").executes(c -> {
            Minecraft.getInstance().setScreen(null);
            return ok(c, "tela fechada");
        }).then(Commands.literal("esc").executes(c -> {      // como o jogador fecha, com a animação da tela
            if (Minecraft.getInstance().screen != null) {
                Minecraft.getInstance().screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE, 0, 0);
            }
            return ok(c, "esc");
        })));
        root.then(Commands.literal("renascer").executes(c -> {
            Minecraft.getInstance().player.respawn();
            return ok(c, "renascer");
        }));
        // Two players on this machine: opens this world to LAN without asking Mojang who joins (the runClient has no
        // account). The guest is a second runClient with -PservidorLocal -PclienteDir=run-convidado -Pusuario=Convidado.
        root.then(Commands.literal("lan").executes(c -> {
            net.minecraft.client.server.IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
            if (server == null) {
                return erro(c, "lan: só no mundo de quem hospeda");
            }
            server.setUsesAuthentication(false);
            // (LANPORTA no ambiente: dois pares na mesma máquina)
            String qual = System.getenv("LANPORTA");
            int porta = qual == null ? 25565 : Integer.parseInt(qual);
            return server.publishServer(net.minecraft.world.level.GameType.CREATIVE, true, porta) ? ok(c, "lan aberta na porta " + porta)
                    : erro(c, "lan: a porta " + porta + " não abriu");
        }));
        // Aparência da Alma: the same as the button in the Livro das Almas.
        root.then(Commands.literal("aparencia").executes(c -> {
            String power = Minecraft.getInstance().player.getData(com.starkinhon.battlegroundsmod.ModAttachments.POWER).power;
            com.starkinhon.battlegroundsmod.client.SoulSkins.toggleSelf(power);
            return ok(c, "aparencia " + power + " " + (com.starkinhon.battlegroundsmod.client.SoulSkins.selfOn() ? "ligada" : "desligada"));
        }));
        // The skin this client draws on each player.
        root.then(Commands.literal("skins").executes(c -> {
            Minecraft mc = Minecraft.getInstance();
            for (net.minecraft.client.player.AbstractClientPlayer p : mc.level.players()) {
                ok(c, "skin " + p.getGameProfile().getName() + " id=" + p.getId() + " " + p.getSkin().texture() + " " + p.getSkin().model()
                        + " desenha=" + mc.getEntityRenderDispatcher().getRenderer(p).getTextureLocation(p));
            }
            return 1;
        }));
        root.then(Commands.literal("sair").executes(c -> {
            Gravador.parar();
            SoulsDev.log("devc sair: fechando o jogo");
            Minecraft.getInstance().stop();
            return 1;
        }));
        d.register(root);
    }

    private static int ajuda(CommandSourceStack source) {
        for (String linha : AJUDA) {
            source.sendSuccess(() -> Component.literal(linha), false);
        }
        return AJUDA.length;
    }

    private static int alvo(CommandContext<CommandSourceStack> c, String tipo, String valor) {
        String r = TelaMouse.alvo(tipo, valor);
        return r.startsWith("ERRO") ? erro(c, r) : ok(c, r);
    }

    private static int ok(CommandContext<CommandSourceStack> c, String texto) {
        SoulsDev.log(texto);
        c.getSource().sendSuccess(() -> Component.literal("[devc] " + texto), false);
        return 1;
    }

    private static int erro(CommandContext<CommandSourceStack> c, String texto) {
        SoulsDev.LOGGER.warn("[soulsdev] ERRO {}", texto);
        c.getSource().sendFailure(Component.literal("[devc] " + texto));
        return 0;
    }

    private static Vec3 xyz(CommandContext<CommandSourceStack> c) {
        return new Vec3(DoubleArgumentType.getDouble(c, "x"), DoubleArgumentType.getDouble(c, "y"), DoubleArgumentType.getDouble(c, "z"));
    }

    private static int tecla(CommandContext<CommandSourceStack> c, int ticks) {
        String nome = StringArgumentType.getString(c, "tecla");
        try {
            Teclas.apertar(nome, ticks);
        } catch (IllegalArgumentException e) {
            return erro(c, e.getMessage());
        }
        return ok(c, "tecla " + nome + " " + ticks + " ticks");
    }

    private static int camera(CommandContext<CommandSourceStack> c, String nome, double dist, double altura) {
        CameraDev.relativa(nome, dist, altura);
        return ok(c, "câmera " + nome + " " + dist + (altura != 0 ? " altura " + altura : ""));
    }

    private static int forja(CommandContext<CommandSourceStack> c, String momento, double dist) {
        String skill = StringArgumentType.getString(c, "skill");
        try {
            return ok(c, ForjaFx.tocar(skill, momento, dist));
        } catch (RuntimeException e) {
            return erro(c, "forja " + skill + ": " + e.getMessage());
        }
    }

    private static int vista(CommandContext<CommandSourceStack> c, CameraType tipo) {
        CameraDev.desligar();
        Minecraft.getInstance().options.setCameraType(tipo);
        return ok(c, "vista " + tipo);
    }

    private static int hud(CommandContext<CommandSourceStack> c, boolean on) {
        Minecraft.getInstance().options.hideGui = !on;
        return ok(c, "hud " + (on ? "on" : "off"));
    }

    private static boolean semChat;

    // Esconde só a camada do chat (sem mexer na visibilidade do chat, que no servidor barra os comandos do roteiro).
    @SubscribeEvent
    public static void camada(RenderGuiLayerEvent.Pre event) {
        if (semChat && event.getName().equals(VanillaGuiLayers.CHAT) && Minecraft.getInstance().screen == null) {
            event.setCanceled(true);
        }
    }

    private static int chat(CommandContext<CommandSourceStack> c, boolean on) {
        int r = ok(c, "chat " + (on ? "on" : "off"));
        semChat = !on;
        if (!on) {
            Minecraft.getInstance().gui.getChat().clearMessages(false);
        }
        return r;
    }

    static void escala(int n) {
        Minecraft mc = Minecraft.getInstance();
        mc.options.guiScale().set(n);
        mc.resizeDisplay();
    }

    static void tamanho(int w, int h) {
        GLFW.glfwSetWindowSize(Minecraft.getInstance().getWindow().getWindow(), w, h);
        // num canto: fora da tela o cursor falso bate na borda
        GLFW.glfwSetWindowPos(Minecraft.getInstance().getWindow().getWindow(), 0, 0);
    }
}
