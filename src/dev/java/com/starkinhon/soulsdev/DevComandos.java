// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.starkinhon.battlegroundsmod.ModAttachments;
import com.starkinhon.battlegroundsmod.combat.Stun;
import com.starkinhon.battlegroundsmod.combat.Tasks;
import com.starkinhon.battlegroundsmod.power.Power;
import com.starkinhon.battlegroundsmod.power.PowerData;
import com.starkinhon.battlegroundsmod.power.PowerLogic;
import com.starkinhon.battlegroundsmod.power.Powers;

import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// /dev: comandos de teste do lado do servidor (precisa de cheats / op). Ajuda: /dev ajuda.
public final class DevComandos {
    private static final List<String> TECLAS = List.of("z", "x", "c", "v", "b");

    // Comandos agendados por /dev repetir e /dev depois.
    private static final List<Agendado> AGENDA = new ArrayList<>();

    private record Agendado(CommandSourceStack source, String comando, int cada, int[] falta, int[] vezes) {
    }

    private DevComandos() {
    }

    private static final String[] AJUDA = {
            "/dev travar <alvos>  - parado no lugar, sem IA, sem atacar (ainda anima e toma dano)",
            "/dev estatua <alvos>  - congelado total (nem o tick roda)",
            "/dev passivo <alvos>  - anda normal mas nunca ataca",
            "/dev imortal <alvos>  - toma dano e volta com vida cheia, nunca morre",
            "/dev soltar [alvos]  - tira tudo (sem alvos: todos do mundo)",
            "/dev invocar <entidade> [distancia] [solto]  - nasce na sua frente, olhando pra você, já travado",
            "/dev skill <z|x|c|v|b> [shift] [quem]  - solta a skill (boss/mob: pelo poder dele; jogador: igual à tecla)",
            "/dev mirar <alvo>  - vira você pro peito do alvo (a mira vai pro cliente também)",
            "/dev acertar <z|x|c|v|b> [shift] <alvo>  - mira no alvo e solta a skill na hora",
            "/dev atordoar <alvos> [ticks]  - stun do mod (padrão 60)   /dev selar <alvos> [ticks]  - sem skills",
            "  (efeito comum do jogo ou do mod: /effect give <alvo> <efeito> <segundos> <nível>)",
            "/dev fx <efeito> [a] [b] [c] [distancia] [altura] [ticks]  - efeito das almas PARADO na sua frente",
            "  ex.: /dev fx genki 3 0 0 10 3 400 (Genkidama). a/b/c: ver SubNet.java. ticks 0 = uma vez. /dev fx parar",
            "/dev repetir <ticks> <comando>  - roda o comando a cada N ticks (/dev repetir parar)",
            "/dev depois <ticks> <comando>  - roda o comando uma vez daqui N ticks",
            "/dev preparar  - dia fixo, sem chuva, sem mobs nascendo",
            "/dev info <alvos>  - vida, posição, recargas, alvo, travas (também vai pro latest.log)",
            "/dev tecnica <id> [tirar]  - ensina (ou tira) uma técnica de universo pra você (ex.: voo, sennin, reversao)",
            "/dev irbioma <bioma> [vez]  - vai pro ponto mais alto de um pedaço do bioma (panoramas do menu)",
            "/dev voo  - modo de jogo, mayfly, voando, velocidade do voo, posição e velocidade (vai pro latest.log)",
            "Cliente: /devc ajuda (roteiro, teclas, câmera, print, gravar)"};

    @SubscribeEvent
    public static void registrar(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        CommandBuildContext context = event.getBuildContext();
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("dev").requires(s -> s.hasPermission(2));
        root.executes(c -> ajuda(c.getSource()));
        root.then(Commands.literal("ajuda").executes(c -> ajuda(c.getSource())));
        root.then(modo("travar", DevTravas.PRENDER));
        root.then(modo("prender", DevTravas.PRENDER));
        root.then(modo("estatua", DevTravas.ESTATUA));
        root.then(modo("passivo", DevTravas.PASSIVO));
        root.then(modo("imortal", DevTravas.IMORTAL));
        root.then(Commands.literal("soltar")
                .executes(c -> soltarTudo(c.getSource()))
                .then(Commands.argument("alvos", EntityArgument.entities())
                        .executes(c -> soltar(c.getSource(), EntityArgument.getEntities(c, "alvos")))));
        root.then(Commands.literal("invocar")
                .then(Commands.argument("entidade", ResourceArgument.resource(context, Registries.ENTITY_TYPE))
                        .suggests(net.minecraft.commands.synchronization.SuggestionProviders.SUMMONABLE_ENTITIES)
                        .executes(c -> invocar(c, 5, true))
                        .then(Commands.argument("distancia", DoubleArgumentType.doubleArg(0, 64))
                                .executes(c -> invocar(c, DoubleArgumentType.getDouble(c, "distancia"), true))
                                .then(Commands.literal("solto")
                                        .executes(c -> invocar(c, DoubleArgumentType.getDouble(c, "distancia"), false))))));
        root.then(Commands.literal("trecho").then(Commands.argument("nome", StringArgumentType.word()).executes(c -> {
            String linha = DevTrecho.comeca(StringArgumentType.getString(c, "nome"));
            c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(linha), false);
            return 1;
        })));
        root.then(Commands.literal("luz").then(Commands.argument("raio", IntegerArgumentType.integer(1, 80)).executes(c -> {
            String linha = DevLuz.confere(c.getSource().getLevel(), BlockPos.containing(c.getSource().getPosition()), IntegerArgumentType.getInteger(c, "raio"));
            SoulsDev.LOGGER.info("[soulsdev] {}", linha);
            c.getSource().sendSuccess(() -> Component.literal(linha), false);
            return 1;
        })));
        // o próximo sorteio de 0 a 39 das SubAlmas dá n: a carga do mob na skill pedida na linha de baixo (Galick = 6 + n ticks)
        root.then(Commands.literal("carga").then(Commands.argument("n", IntegerArgumentType.integer(0, 39)).executes(c -> {
            int n = IntegerArgumentType.getInteger(c, "n");
            long semente = 0;
            while (net.minecraft.util.RandomSource.create(semente).nextInt(40) != n) {
                semente++;
            }
            com.starkinhon.battlegroundsmod.power.powers.sub.SubCommon.RANDOM.setSeed(semente);
            return 1;
        })));
        root.then(Commands.literal("skill")
                .then(Commands.argument("tecla", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(TECLAS, b))
                        .executes(c -> skill(c, false, null))
                        .then(Commands.literal("shift")
                                .executes(c -> skill(c, true, null))
                                .then(Commands.argument("quem", EntityArgument.entities())
                                        .executes(c -> skill(c, true, EntityArgument.getEntities(c, "quem")))))
                        .then(Commands.argument("quem", EntityArgument.entities())
                                .executes(c -> skill(c, false, EntityArgument.getEntities(c, "quem"))))));
        // uma ult direto, sem precisar da forma, da arma ou da barra (pra testar o visual): /dev ult <nome> [quem]
        root.then(Commands.literal("ult")
                .then(Commands.argument("nome", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(ULTS, b))
                        .executes(c -> ult(c, List.of(c.getSource().getEntityOrException())))
                        .then(Commands.argument("quem", EntityArgument.entities())
                                .executes(c -> ult(c, EntityArgument.getEntities(c, "quem"))))));
        // o próximo X ou C destes (chefe Hashirama) é o gigante: /dev epico <quem> e /dev skill <x|c> <quem>
        root.then(Commands.literal("epico")
                .then(Commands.argument("quem", EntityArgument.entities())
                        .executes(c -> {
                            for (net.minecraft.world.entity.Entity e : EntityArgument.getEntities(c, "quem")) {
                                if (e instanceof net.minecraft.world.entity.LivingEntity vivo) {
                                    com.starkinhon.battlegroundsmod.power.BossOrder.give(vivo, com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNew.epicOrder());
                                }
                            }
                            return 1;
                        })));
        // o próximo Shift+C destes (chefe Gilgamesh, que não tem barra) é a Porta dos Deuses: /dev porta <quem> e /dev skill c shift <quem>
        root.then(Commands.literal("porta")
                .then(Commands.argument("quem", EntityArgument.entities())
                        .executes(c -> {
                            for (net.minecraft.world.entity.Entity e : EntityArgument.getEntities(c, "quem")) {
                                if (e instanceof net.minecraft.world.entity.LivingEntity vivo) {
                                    com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Porta.plan(vivo);
                                }
                            }
                            return 1;
                        })));
        root.then(Commands.literal("mirar")
                .then(Commands.argument("alvo", EntityArgument.entity())
                        .executes(c -> mirar(c.getSource(), EntityArgument.getEntity(c, "alvo")) ? 1 : 0)));
        root.then(Commands.literal("acertar")
                .then(Commands.argument("tecla", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(TECLAS, b))
                        .then(Commands.literal("shift")
                                .then(Commands.argument("alvo", EntityArgument.entity())
                                        .executes(c -> acertar(c, true))))
                        .then(Commands.argument("alvo", EntityArgument.entity())
                                .executes(c -> acertar(c, false)))));
        // o alvo "usou" o golpe (0 a 4) dessa alma: todo Sharingan perto viu, pra testar a cópia do Kakashi sozinho
        root.then(Commands.literal("mostrar").then(Commands.argument("alvo", EntityArgument.entity())
                .then(Commands.argument("alma", StringArgumentType.word())
                        .then(Commands.argument("golpe", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 4)).executes(c -> {
                            if (!(EntityArgument.getEntity(c, "alvo") instanceof net.minecraft.world.entity.LivingEntity e)) {
                                return 0;
                            }
                            com.starkinhon.battlegroundsmod.power.powers.sub.nr.NrCommon.recordCast(e, StringArgumentType.getString(c, "alma"),
                                    com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "golpe"));
                            return 1;
                        })))));
        root.then(Commands.literal("atordoar")
                .then(Commands.argument("alvos", EntityArgument.entities())
                        .executes(c -> atordoar(c.getSource(), EntityArgument.getEntities(c, "alvos"), 60))
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(1))
                                .executes(c -> atordoar(c.getSource(), EntityArgument.getEntities(c, "alvos"),
                                        IntegerArgumentType.getInteger(c, "ticks"))))));
        root.then(Commands.literal("selar")
                .then(Commands.argument("alvos", EntityArgument.entities())
                        .executes(c -> selar(c.getSource(), EntityArgument.getEntities(c, "alvos"), 100))
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(1))
                                .executes(c -> selar(c.getSource(), EntityArgument.getEntities(c, "alvos"),
                                        IntegerArgumentType.getInteger(c, "ticks"))))));
        root.then(fx());
        root.then(aura());
        root.then(Commands.literal("repetir")
                .then(Commands.literal("parar").executes(c -> parar(c.getSource())))
                .then(Commands.argument("ticks", IntegerArgumentType.integer(1))
                        .then(Commands.argument("comando", StringArgumentType.greedyString())
                                .executes(c -> agendar(c, IntegerArgumentType.getInteger(c, "ticks"), -1)))));
        root.then(Commands.literal("depois")
                .then(Commands.argument("ticks", IntegerArgumentType.integer(0))
                        .then(Commands.argument("comando", StringArgumentType.greedyString())
                                .executes(c -> agendar(c, IntegerArgumentType.getInteger(c, "ticks"), 1)))));
        // o que sobra de um round do Modo X1 pro outro (ProvaX1): /dev provax1 <arena> a,b;c,d ("gojo;inteira": destruição desligada)
        root.then(Commands.literal("provax1").then(Commands.argument("arena", StringArgumentType.string())
                .then(Commands.argument("pares", StringArgumentType.greedyString()).executes(c -> {
                    ProvaX1.comeca(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "arena"), StringArgumentType.getString(c, "pares"));
                    return 1;
                }))));
        // uma luta de equipe do Modo X1 (ProvaTime): /dev x1time <arena> a,b,c;d,e,f (o primeiro e o jogador)
        root.then(Commands.literal("x1time").then(Commands.argument("arena", StringArgumentType.string())
                .then(Commands.argument("times", StringArgumentType.greedyString()).executes(c -> {
                    ProvaTime.comeca(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "arena"), StringArgumentType.getString(c, "times"));
                    return 1;
                }))));
        root.then(Commands.literal("preparar").executes(c -> preparar(c.getSource())));
        // o modo combate ligado pra ficar, como a tecla dele: /dev combate
        root.then(Commands.literal("combate").executes(c -> {
            net.minecraft.server.level.ServerPlayer p = c.getSource().getPlayerOrException();
            if (!com.starkinhon.battlegroundsmod.combat.CombatMode.in(p)) {
                com.starkinhon.battlegroundsmod.combat.CombatMode.toggle(p);
            }
            return 1;
        }));
        // o mesmo do Ctrl 2x (o toque duplo pela tecla falha em máquina lenta)
        root.then(Commands.literal("teleporte").executes(c -> {
            com.starkinhon.battlegroundsmod.movement.Movement.teleport(c.getSource().getPlayerOrException());
            return 1;
        }));
        root.then(Commands.literal("info")
                .then(Commands.argument("alvos", EntityArgument.entities())
                        .executes(c -> info(c.getSource(), EntityArgument.getEntities(c, "alvos")))));
        // clique direito na marca de uma estrutura do Naruto por perto (sino, altar, espada, flor...), pra testar as missões
        root.then(Commands.literal("usarmarca").then(Commands.argument("tipo", StringArgumentType.word())
                .then(Commands.argument("marca", StringArgumentType.word()).executes(c -> usarMarca(c.getSource(),
                        StringArgumentType.getString(c, "tipo"), StringArgumentType.getString(c, "marca"))))));
        root.then(Commands.literal("tecnica")
                .then(Commands.argument("id", StringArgumentType.word())
                        .executes(c -> tecnica(c.getSource(), StringArgumentType.getString(c, "id"), false))
                        .then(Commands.literal("tirar")
                                .executes(c -> tecnica(c.getSource(), StringArgumentType.getString(c, "id"), true)))));
        // o Arsenal do Jinwoo sem precisar extrair: quais das 8 (bits), soldados e magos; 0 0 0 guarda todas
        root.then(Commands.literal("sombras").then(Commands.argument("quais", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 255))
                .then(Commands.argument("soldados", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 100))
                        .then(Commands.argument("magos", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 100)).executes(c -> {
                            var p = c.getSource().getPlayerOrException();
                            int q = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "quais"), so = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "soldados");
                            int ma = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "magos");
                            if (q + so + ma == 0) {
                                com.starkinhon.battlegroundsmod.power.powers.jinwoo.Sombras.recall(p);
                                return 1;
                            }
                            var a = p.getData(com.starkinhon.battlegroundsmod.ModAttachments.ARSENAL);
                            a.putInt("s", Math.max(a.getInt("s"), so));
                            a.putInt("m", Math.max(a.getInt("m"), ma));
                            return com.starkinhon.battlegroundsmod.power.powers.jinwoo.Sombras.call(p, c.getSource().getLevel(), q, so, ma);
                        })))));
        // quanto pesa o tick do servidor agora, e quantas sombras tem
        root.then(Commands.literal("peso").executes(c -> {
            int n = 0;
            for (var e : c.getSource().getLevel().getAllEntities()) {
                n += e instanceof com.starkinhon.battlegroundsmod.power.powers.jinwoo.SombraEntity ? 1 : 0;
            }
            SoulsDev.log("peso ms=" + c.getSource().getServer().getAverageTickTimeNanos() / 1e6 + " sombras=" + n);
            return 1;
        }));
        // uma SubAlma ou alma divina no Arsenal (uma de cada tipo), chamada na hora; arsenal: o que esta salvo nele
        root.then(Commands.literal("alma").then(Commands.argument("tipo", StringArgumentType.greedyString()).executes(c -> {
            var p = c.getSource().getPlayerOrException();
            String tipo = StringArgumentType.getString(c, "tipo");
            var t = p.getData(ModAttachments.ARSENAL);
            var l = t.getList("almas", net.minecraft.nbt.Tag.TAG_COMPOUND);
            int u = 0;
            for (int i = 0; i < l.size(); i++) {
                u = l.getCompound(i).getString("t").equals(tipo) ? l.getCompound(i).getInt("u") : u;
            }
            if (u == 0) {
                u = t.getInt("u") + 1;
                t.putInt("u", u);
                var a = new net.minecraft.nbt.CompoundTag();
                a.putInt("u", u);
                a.putString("t", tipo);
                a.putString("n", tipo.substring(tipo.indexOf(':') + 1));
                l.add(a);
                t.put("almas", l);
            }
            com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.asked(p, 1, new float[] {0, 0, 0, u}, "");
            return u;
        })));
        // quem das 8 esta na vez, quem rodeia e a que distancia do alvo
        root.then(Commands.literal("cerco").then(Commands.argument("quem", EntityArgument.entity()).executes(c -> {
            if (EntityArgument.getEntity(c, "quem") instanceof net.minecraft.world.entity.LivingEntity vivo) {
                SoulsDev.log("cerco " + com.starkinhon.battlegroundsmod.power.powers.jinwoo.Sombras.fight(vivo));
            }
            return 1;
        })));
        // Makima: as almas que ela guarda pro V (/dev makima almas gojo,sukuna) e o Ritual já escrito, sem abrir a folha
        // (/dev makima ritual <quem> [linhas])
        root.then(Commands.literal("makima")
                .then(Commands.literal("almas").then(Commands.argument("quais", StringArgumentType.greedyString()).executes(c -> {
                    com.starkinhon.battlegroundsmod.power.powers.makima.Almas.give(c.getSource().getPlayerOrException(),
                            List.of(StringArgumentType.getString(c, "quais").split(",")));
                    return 1;
                })))
                .then(Commands.literal("ritual").then(Commands.argument("quem", EntityArgument.entity())
                        .executes(c -> ritual(c, 1))
                        .then(Commands.argument("linhas", IntegerArgumentType.integer(1, 3))
                                .executes(c -> ritual(c, IntegerArgumentType.getInteger(c, "linhas")))))));
        root.then(Commands.literal("arsenal").executes(c -> {
            SoulsDev.log("arsenal " + c.getSource().getPlayerOrException().getData(ModAttachments.ARSENAL));
            return 1;
        }));
        // o botao Seguir da janela do Arsenal
        root.then(Commands.literal("seguir").then(Commands.argument("sim", com.mojang.brigadier.arguments.BoolArgumentType.bool()).executes(c -> {
            com.starkinhon.battlegroundsmod.power.powers.jinwoo.Jinwoo.asked(c.getSource().getPlayerOrException(), 7,
                    new float[] {com.mojang.brigadier.arguments.BoolArgumentType.getBool(c, "sim") ? 1 : 0}, "");
            return 1;
        })));
        root.then(Commands.literal("voo").executes(c -> voo(c.getSource())));
        // /dev shibuya x y z yaw pitch: contado do meio do cruzamento da cidade mais perto (a altura, da rua), em qualquer seed
        root.then(Commands.literal("shibuya").then(Commands.argument("onde", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
            var p = c.getSource().getPlayerOrException();
            int[] o = com.starkinhon.battlegroundsmod.world.ShibuyaCity.origin(p.serverLevel(), p.getBlockX(), p.getBlockZ());
            String[] v = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "onde").trim().split(" +");
            if (o == null || v.length != 5) {
                SoulsDev.log("shibuya: sem cidade perto, ou faltou numero");
                return 0;
            }
            p.teleportTo(p.serverLevel(), o[0] + Double.parseDouble(v[0]), o[1] + Double.parseDouble(v[1]), o[2] + Double.parseDouble(v[2]),
                    Float.parseFloat(v[3]), Float.parseFloat(v[4]));
            SoulsDev.log("shibuya: meio em " + o[0] + " " + o[1] + " " + o[2]);
            return 1;
        })));
        // /dev lugar folha x y z yaw pitch: contado do meio do lugar feito do zero mais perto do começo do mundo (world/Lugar)
        root.then(Commands.literal("lugar").then(Commands.argument("onde", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
            var p = c.getSource().getPlayerOrException();
            String[] v = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "onde").trim().split(" +");
            var l = com.starkinhon.battlegroundsmod.world.Lugar.named(v[0]);
            int[] o = l == null ? null : l.find(p.serverLevel(), 0, 0);
            if (o == null || v.length != 6) {
                SoulsDev.log("lugar: nao tem, ou faltou numero");
                return 0;
            }
            // g5: cinco blocos acima do chão dali
            int cx = (int) Math.floor(o[0] + Double.parseDouble(v[1])), cz = (int) Math.floor(o[2] + Double.parseDouble(v[3]));
            double y = v[2].startsWith("g") ? p.serverLevel().getChunk(cx >> 4, cz >> 4).getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR, cx & 15, cz & 15) + 1
                    + Double.parseDouble(v[2].substring(1)) : o[1] + Double.parseDouble(v[2]);
            p.teleportTo(p.serverLevel(), o[0] + Double.parseDouble(v[1]), y, o[2] + Double.parseDouble(v[3]),
                    Float.parseFloat(v[4]), Float.parseFloat(v[5]));
            SoulsDev.log("lugar " + v[0] + ": meio em " + o[0] + " " + o[1] + " " + o[2]);
            return 1;
        })));
        root.then(Commands.literal("jjolha").executes(c -> ProvaJj.olha(c.getSource().getPlayerOrException())));
        root.then(Commands.literal("jjprova").then(Commands.argument("nomes", StringArgumentType.greedyString())
                .executes(c -> ProvaJj.comeca(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "nomes")))));
        // /dev missao <tipo>: as marcas, os baús e os mobs da estrutura de Naruto mais perto; "<tipo> usa|quebra <marca> [n]" mexe no bloco da marca como o jogador; "<tipo> prova" diz se dá pra completar a pé (DevCaminho)
        root.then(Commands.literal("missao").then(Commands.argument("o", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
            missao(c.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.StringArgumentType.getString(c, "o").trim().split(" +"));
            return 1;
        })));
        root.then(Commands.literal("irbioma")
                .then(Commands.argument("bioma", net.minecraft.commands.arguments.ResourceLocationArgument.id())
                        .executes(c -> irBioma(c.getSource(), net.minecraft.commands.arguments.ResourceLocationArgument.getId(c, "bioma"), 0))
                        .then(Commands.argument("vez", IntegerArgumentType.integer(0, 20))
                                .executes(c -> irBioma(c.getSource(), net.minecraft.commands.arguments.ResourceLocationArgument.getId(c, "bioma"),
                                        IntegerArgumentType.getInteger(c, "vez"))))));
        dispatcher.register(root);
    }

    private static void missao(ServerPlayer p, String[] v) {
        var level = p.serverLevel();
        var site = com.starkinhon.battlegroundsmod.world.NarutoSites.near(level, v[0], p.blockPosition(), 400);
        if (site == null) {
            SoulsDev.log("missao " + v[0] + ": NAO ACHADA");
            return;
        }
        String[] todas = {"center", "bell", "loot", "target", "wall", "glyph", "altar", "chest", "pit", "flower", "nest", "mouth", "hall", "boulder", "boulder_seal", "seal",
                "grave", "blade", "hunter", "stone", "top", "senju", "uchiha", "roots"};
        if (v.length == 2) {
            switch (v[1]) {
                case "prova" -> DevCaminho.prova(level, site, true, todas);
                // sem contar como aberto o que a missão ainda não abriu
                case "agora" -> DevCaminho.prova(level, site, false, todas);
                // a tecla M segurada e solta
                case "medita", "solta" -> p.getData(ModAttachments.POWER).meditateHeld = v[1].equals("medita");
                default -> SoulsDev.log("missao: prova, agora, medita ou solta");
            }
            return;
        }
        if (v.length > 2) {
            var marks = site.mark(v[2]);
            int n = v.length > 3 ? Integer.parseInt(v[3]) : 0;
            if (n >= marks.size()) {
                SoulsDev.log("missao " + v[0] + ": sem a marca " + v[2] + " " + n);
                return;
            }
            net.minecraft.core.BlockPos at = marks.get(n);
            String was = level.getBlockState(at).toString();
            if (v[1].equals("usa")) {
                p.gameMode.useItemOn(p, level, p.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND,
                        new net.minecraft.world.phys.BlockHitResult(at.getCenter(), net.minecraft.core.Direction.UP, at, false));
            } else {
                p.gameMode.destroyBlock(at);
            }
            SoulsDev.log("missao " + v[0] + " " + v[1] + " " + v[2] + " " + n + ": " + was + " > " + level.getBlockState(at));
            return;
        }
        StringBuilder t = new StringBuilder("missao " + v[0] + " " + site + "\n");
        for (String m : todas) {
            var marks = site.mark(m);
            for (int i = 0; i < Math.min(marks.size(), 5); i++) {
                var at = marks.get(i);
                t.append("  ").append(m).append(' ').append(i).append('/').append(marks.size()).append(' ').append(at.toShortString()).append(' ').append(level.getBlockState(at));
                // o baú do covil fica em cima da marca do ninho
                if (level.getBlockEntity(m.equals("nest") ? at.above() : at) instanceof net.minecraft.world.Container box) {
                    for (int k = 0; k < box.getContainerSize(); k++) {
                        if (!box.getItem(k).isEmpty()) {
                            t.append(" | ").append(box.getItem(k));
                        }
                    }
                }
                t.append('\n');
            }
        }
        t.append("  mobs:");
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(70), e -> e.isAlive())) {
            t.append(' ').append(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath()).append('@').append(e.blockPosition().subtract(site.pos()).toShortString().replace(" ", ""));
        }
        t.append("\n  bolsa:");
        for (var i : p.getInventory().items) {
            if (!i.isEmpty()) {
                t.append(' ').append(i);
            }
        }
        SoulsDev.log(t.toString());
    }

    // Técnicas de universo (ModAttachments.TECHNIQUES) sem precisar achar o NPC que ensina.
    private static int tecnica(CommandSourceStack source, String id, boolean tirar) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        List<String> lista = new ArrayList<>(player.getData(ModAttachments.TECHNIQUES));
        if (tirar) {
            lista.remove(id);
        } else if (!lista.contains(id)) {
            lista.add(id);
        }
        player.setData(ModAttachments.TECHNIQUES, List.copyOf(lista));
        dizer(source, "técnicas: " + lista);
        return 1;
    }

    // Estado do voo (o do Minecraft e o voo DB), pra roteiros que testam voo e troca de modo de jogo.
    // /dev irbioma <bioma> [vez]: pros panoramas do menu (roteiro panoramas). Acha o bioma (como o /locate, saindo de um
    // ponto diferente a cada "vez", pra cada tentativa cair num pedaço diferente), olha 25 pontos em volta (até 48 blocos)
    // e leva você pro mais alto que for chão de verdade do bioma (sem água, sem tronco nem folha), 4 blocos acima, voando.
    private static int irBioma(CommandSourceStack source, net.minecraft.resources.ResourceLocation id, int vez) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = source.getLevel();
        net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> key =
                net.minecraft.resources.ResourceKey.create(Registries.BIOME, id);
        BlockPos origem = new BlockPos(vez * 1700, 64, vez * -900);
        var achou = level.findClosestBiome3d(h -> h.is(key), origem, 6400, 32, 64);
        if (achou == null) {
            falhar(source, "irbioma: " + id + " não achado (vez " + vez + ")");
            return 0;
        }
        BlockPos centro = achou.getFirst();
        BlockPos melhor = null;
        for (int dx = -48; dx <= 48; dx += 24) {
            for (int dz = -48; dz <= 48; dz += 24) {
                int x = centro.getX() + dx;
                int z = centro.getZ() + dz;
                var chunk = level.getChunk(x >> 4, z >> 4);
                int y = chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15) + 1;
                BlockPos chao = new BlockPos(x, y - 1, z);
                var bloco = level.getBlockState(chao);
                if (!level.getBiome(new BlockPos(x, y, z)).is(key) || !bloco.getFluidState().isEmpty()
                        || bloco.is(net.minecraft.tags.BlockTags.LOGS) || bloco.is(net.minecraft.tags.BlockTags.LEAVES)) {
                    continue;
                }
                if (melhor == null || y > melhor.getY()) {
                    melhor = new BlockPos(x, y, z);
                }
            }
        }
        if (melhor == null) {
            var chunk = level.getChunk(centro.getX() >> 4, centro.getZ() >> 4);
            melhor = new BlockPos(centro.getX(), chunk.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                    centro.getX() & 15, centro.getZ() & 15) + 1, centro.getZ());
        }
        player.teleportTo(level, melhor.getX() + 0.5, melhor.getY() + 4, melhor.getZ() + 0.5, player.getYRot(), 0.0F);
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        dizer(source, "irbioma " + id + " vez " + vez + " -> " + melhor.getX() + " " + melhor.getY() + " " + melhor.getZ());
        return 1;
    }

    private static int voo(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        var ab = player.getAbilities();
        Vec3 pos = player.position();
        Vec3 vel = player.getDeltaMovement();
        dizer(source, String.format(java.util.Locale.ROOT, "voo: modo=%s mayfly=%s voando=%s flySpeed=%.4f pos=%.2f %.2f %.2f vel=%.3f %.3f %.3f",
                player.gameMode.getGameModeForPlayer().getName(), ab.mayfly, ab.flying, ab.getFlyingSpeed(),
                pos.x, pos.y, pos.z, vel.x, vel.y, vel.z));
        return 1;
    }

    private static int ajuda(CommandSourceStack source) {
        for (String linha : AJUDA) {
            source.sendSuccess(() -> Component.literal(linha), false);
        }
        return AJUDA.length;
    }

    private static void dizer(CommandSourceStack source, String texto) {
        SoulsDev.log(texto);
        source.sendSuccess(() -> Component.literal("[dev] " + texto), false);
    }

    private static void falhar(CommandSourceStack source, String texto) {
        SoulsDev.log("FALHOU: " + texto);
        source.sendFailure(Component.literal("[dev] " + texto));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> modo(String nome, String tag) {
        return Commands.literal(nome)
                .then(Commands.argument("alvos", EntityArgument.entities())
                        .executes(c -> aplicar(c.getSource(), EntityArgument.getEntities(c, "alvos"), tag, nome)));
    }

    private static int aplicar(CommandSourceStack source, Collection<? extends Entity> alvos, String tag, String nome) {
        int n = 0;
        for (Entity e : alvos) {
            if (e instanceof Player) {
                falhar(source, "jogador não pode ser travado: " + e.getName().getString());
                continue;
            }
            if (e instanceof LivingEntity living) {
                DevTravas.aplicar(living, tag);
                n++;
            }
        }
        int total = n;
        dizer(source, nome + ": " + total + " entidade(s)");
        return total;
    }

    private static int soltar(CommandSourceStack source, Collection<? extends Entity> alvos) {
        int n = 0;
        for (Entity e : alvos) {
            if (DevTravas.soltar(e)) {
                n++;
            }
        }
        int total = n;
        dizer(source, "soltar: " + total + " entidade(s)");
        return total;
    }

    private static int soltarTudo(CommandSourceStack source) {
        int n = 0;
        for (ServerLevel level : source.getServer().getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                if (DevTravas.temAlguma(e) && DevTravas.soltar(e)) {
                    n++;
                }
            }
        }
        int total = n;
        dizer(source, "soltar tudo: " + total + " entidade(s)");
        return total;
    }

    private static int invocar(CommandContext<CommandSourceStack> c, double distancia, boolean travar) throws CommandSyntaxException {
        CommandSourceStack source = c.getSource();
        EntityType<?> type = ResourceArgument.getSummonableEntityType(c, "entidade").value();
        ServerLevel level = source.getLevel();
        Vec3 origem = source.getPosition();
        float yaw = source.getRotation().y;
        Vec3 frente = Vec3.directionFromRotation(0, yaw);
        Vec3 pos = origem.add(frente.scale(distancia));
        Entity e = type.create(level);
        if (e == null) {
            falhar(source, "não deu pra criar " + type.getDescriptionId());
            return 0;
        }
        float olhando = yaw + 180;
        e.moveTo(pos.x, pos.y, pos.z, olhando, 0);
        if (e instanceof Mob mob) {
            mob.setYHeadRot(olhando);
            mob.setYBodyRot(olhando);
            EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(BlockPos.containing(pos)), MobSpawnType.COMMAND, null);
        }
        if (!level.tryAddFreshEntityWithPassengers(e)) {
            falhar(source, "entidade repetida (UUID)");
            return 0;
        }
        if (travar && e instanceof LivingEntity living) {
            DevTravas.aplicar(living, DevTravas.PRENDER);
        }
        dizer(source, "invocar: " + e.getName().getString() + " id=" + e.getId() + (travar ? " (travado)" : " (solto)")
                + String.format(" em %.1f %.1f %.1f", pos.x, pos.y, pos.z));
        return e.getId();
    }

    private static final List<String> ULTS = List.of("enuma", "terremoto", "hado", "soco", "kong", "kaminari", "dominio", "lua", "vila", "fim", "genki");

    private static int ult(CommandContext<CommandSourceStack> c, Collection<? extends Entity> quem) {
        String nome = StringArgumentType.getString(c, "nome");
        String base = "com.starkinhon.battlegroundsmod.power.powers.";
        int n = 0;
        for (Entity e : quem) {
            if (!(e instanceof LivingEntity vivo) || !(e.level() instanceof ServerLevel level)) {
                continue;
            }
            try {
                switch (nome) {
                    case "enuma" -> chama(base + "gilgamesh.Enuma", "use", vivo, level);
                    case "terremoto" -> chama(base + "barbanegra.Terremoto", "use", vivo, level);
                    case "hado" -> com.starkinhon.battlegroundsmod.power.powers.aizen.Hado99.use(vivo, level, () -> {
                    });
                    case "soco" -> chama(base + "opm.OpmSerious", "soco", vivo, level);
                    case "kong" -> {
                        java.lang.reflect.Method m = Class.forName(base + "luffy.LuffyMoves").getDeclaredMethod("fire", LivingEntity.class, ServerLevel.class, int.class, int.class);
                        m.setAccessible(true);
                        m.invoke(null, vivo, level, 3, 3);
                    }
                    case "kaminari" -> {
                        java.lang.reflect.Method m = Class.forName(base + "luffy.LuffyMoves").getDeclaredMethod("fire", LivingEntity.class, ServerLevel.class, int.class, int.class);
                        m.setAccessible(true);
                        m.invoke(null, vivo, level, 3, 4);
                    }
                    case "dominio" -> chama(base + "jinwoo.Dominio", "use", vivo, level);
                    case "lua" -> com.starkinhon.battlegroundsmod.power.powers.kokushibo.MoonFormSkill.sixteenth(vivo, level);
                    case "vila" -> chama(base + "pain.ShinraVila", "use", vivo, level);
                    case "fim" -> chama(base + "shigaraki.FimDoMundo", "use", vivo, level);
                    case "genki" -> chama(base + "sub.db.Goku", "genki", vivo, level);
                    default -> {
                        falhar(c.getSource(), "ult desconhecida: " + nome);
                        return 0;
                    }
                }
                n++;
            } catch (ReflectiveOperationException erro) {
                falhar(c.getSource(), nome + ": " + (erro.getCause() == null ? erro : erro.getCause()));
            }
        }
        return n;
    }

    private static int ritual(CommandContext<CommandSourceStack> c, int linhas) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (!(EntityArgument.getEntity(c, "quem") instanceof LivingEntity alvo)) {
            return 0;
        }
        try {
            java.lang.reflect.Method m = com.starkinhon.battlegroundsmod.power.powers.makima.Ritual.class.getDeclaredMethod("run",
                    LivingEntity.class, ServerLevel.class, List.class);
            m.setAccessible(true);
            Tasks.as(p, () -> {
                try {
                    m.invoke(null, p, p.serverLevel(), java.util.Collections.nCopies(linhas, alvo));
                } catch (ReflectiveOperationException erro) {
                    falhar(c.getSource(), "ritual: " + erro);
                }
            });
        } catch (ReflectiveOperationException erro) {
            falhar(c.getSource(), "ritual: " + erro);
        }
        return 1;
    }

    private static void chama(String classe, String metodo, LivingEntity quem, ServerLevel level) throws ReflectiveOperationException {
        java.lang.reflect.Method m = Class.forName(classe).getDeclaredMethod(metodo, LivingEntity.class, ServerLevel.class);
        m.setAccessible(true);
        m.invoke(null, quem, level);
    }

    private static int skill(CommandContext<CommandSourceStack> c, boolean shift, Collection<? extends Entity> quem) throws CommandSyntaxException {
        CommandSourceStack source = c.getSource();
        String tecla = StringArgumentType.getString(c, "tecla").toLowerCase();
        int key = TECLAS.indexOf(tecla);
        if (key < 0) {
            falhar(source, "tecla inválida: " + tecla + " (use z, x, c, v ou b)");
            return 0;
        }
        Collection<? extends Entity> alvos = quem != null ? quem : List.of(source.getEntityOrException());
        int n = 0;
        for (Entity e : alvos) {
            if (!(e instanceof LivingEntity living)) {
                continue;
            }
            PowerData data = living.getData(ModAttachments.POWER);
            Power power = Powers.get(data.power);
            if (power == null) {
                falhar(source, e.getName().getString() + " não tem poder");
                continue;
            }
            int slot = power.keySlot(key, shift && !power.shiftSlots().isEmpty());
            if (slot < 0 || slot >= PowerData.SLOT_COUNT) {
                falhar(source, power.id() + " não tem " + (shift ? "Shift+" : "") + tecla.toUpperCase());
                continue;
            }
            String nome = power.abilityName(slot).getString();
            if (living instanceof ServerPlayer player) {
                Tasks.as(player, () -> PowerLogic.tryUse(player, slot));
                dizer(source, "skill " + (shift ? "Shift+" : "") + tecla.toUpperCase() + " (" + nome + ") pedida por " + player.getName().getString());
                n++;
            } else {
                boolean[] ok = {false};
                // Travado não solta nada (sem IA); a skill pedida aqui roda mesmo assim, mas o dano dele continua
                // bloqueado se estiver travado/passivo. Pra ver o boss acertar, solte antes.
                Tasks.as(living, () -> ok[0] = PowerLogic.cast(living, slot));
                dizer(source, "skill " + (shift ? "Shift+" : "") + tecla.toUpperCase() + " (" + nome + ") de " + e.getName().getString()
                        + (ok[0] ? ": soltou" : ": não soltou (recarga, ocupado, sem alvo?)"));
                if (ok[0]) {
                    n++;
                }
            }
        }
        return n;
    }

    // Vira quem mandou o comando pro peito do alvo, no servidor e no cliente (teleporte só de rotação).
    private static boolean mirar(CommandSourceStack source, Entity alvo) throws CommandSyntaxException {
        Entity eu = source.getEntityOrException();
        Vec3 peito = alvo.position().add(0, alvo.getBbHeight() * 0.6, 0);
        eu.lookAt(EntityAnchorArgument.Anchor.EYES, peito);
        if (eu instanceof ServerPlayer player) {
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        }
        dizer(source, String.format("mirar %s: yaw=%.1f pitch=%.1f dist=%.1f", alvo.getName().getString(), eu.getYRot(), eu.getXRot(),
                eu.distanceTo(alvo)));
        return true;
    }

    private static int acertar(CommandContext<CommandSourceStack> c, boolean shift) throws CommandSyntaxException {
        mirar(c.getSource(), EntityArgument.getEntity(c, "alvo"));
        return skill(c, shift, null);
    }

    private static int atordoar(CommandSourceStack source, Collection<? extends Entity> alvos, int ticks) {
        int n = 0;
        for (Entity e : alvos) {
            if (e instanceof LivingEntity living) {
                Stun.apply(living, ticks, true);
                n++;
            }
        }
        dizer(source, "atordoar " + ticks + " ticks: " + n + " entidade(s)");
        return n;
    }

    private static int selar(CommandSourceStack source, Collection<? extends Entity> alvos, int ticks) {
        int n = 0;
        for (Entity e : alvos) {
            if (e instanceof LivingEntity living) {
                PowerLogic.seal(living, ticks);
                n++;
            }
        }
        dizer(source, "selar " + ticks + " ticks: " + n + " entidade(s)");
        return n;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> fx() {
        float[] padrao = {2, 0, 0, 6, 1.6f, 200};
        String[] nomes = {"a", "b", "c", "distancia", "altura", "ticks"};
        com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> ultimo = null;
        // Monta de trás pra frente: tipo [a [b [c [distancia [altura [ticks]]]]]].
        for (int i = nomes.length; i >= 0; i--) {
            final int n = i;
            com.mojang.brigadier.builder.ArgumentBuilder<CommandSourceStack, ?> arg = i == 0
                    ? Commands.argument("efeito", StringArgumentType.word())
                            .suggests((c, b) -> SharedSuggestionProvider.suggest(DevFx.nomes(), b))
                    : i == nomes.length ? Commands.argument(nomes[i - 1], IntegerArgumentType.integer(0))
                    : Commands.argument(nomes[i - 1], com.mojang.brigadier.arguments.FloatArgumentType.floatArg());
            arg.executes(c -> fx(c, n, padrao, nomes));
            if (ultimo != null) {
                arg.then(ultimo);
            }
            ultimo = arg;
        }
        return Commands.literal("fx")
                .then(Commands.literal("parar").executes(c -> {
                    dizer(c.getSource(), "fx parar: " + DevFx.parar() + " efeito(s)");
                    return 1;
                }))
                .then(ultimo);
    }

    // A aura de ki de verdade em alguém: cor (Db), força, tamanho, ticks (0 = apaga).
    private static LiteralArgumentBuilder<CommandSourceStack> aura() {
        var num = com.mojang.brigadier.arguments.FloatArgumentType.floatArg();
        return Commands.literal("aura").then(Commands.argument("cor", IntegerArgumentType.integer(0, 13)).then(Commands.argument("forca", num)
                .then(Commands.argument("tam", num).then(Commands.argument("ticks", IntegerArgumentType.integer(0)).then(Commands.argument("alvos", EntityArgument.entities()).executes(c -> {
                    int ticks = IntegerArgumentType.getInteger(c, "ticks");
                    for (Entity e : EntityArgument.getEntities(c, "alvos")) {
                        com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.send(c.getSource().getLevel(), com.starkinhon.battlegroundsmod.power.powers.sub.SubNet.KI_AURA, e.getId(), e.position(),
                                new Vec3(ticks == 0 ? 0 : com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "forca"), 0, 0), ticks, IntegerArgumentType.getInteger(c, "cor"),
                                com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, "tam"));
                    }
                    return 1;
                }))))));
    }

    private static int fx(CommandContext<CommandSourceStack> c, int dados, float[] padrao, String[] nomes) throws CommandSyntaxException {
        CommandSourceStack source = c.getSource();
        String nome = StringArgumentType.getString(c, "efeito");
        int kind = DevFx.tipo(nome);
        if (kind < 0) {
            falhar(source, "efeito desconhecido: " + nome);
            return 0;
        }
        float[] v = padrao.clone();
        for (int i = 0; i < dados; i++) {
            v[i] = i == nomes.length - 1 ? IntegerArgumentType.getInteger(c, nomes[i])
                    : com.mojang.brigadier.arguments.FloatArgumentType.getFloat(c, nomes[i]);
        }
        Entity eu = source.getEntityOrException();
        Vec3 frente = Vec3.directionFromRotation(0, eu.getYRot());
        Vec3 pos = eu.position().add(frente.scale(v[3])).add(0, v[4], 0);
        int id = DevFx.tocar(source.getLevel(), kind, pos, frente, v[0], v[1], v[2], (int) v[5]);
        dizer(source, String.format("fx %s (%d) id=%d a=%s b=%s c=%s em %.1f %.1f %.1f por %d ticks", nome, kind, id, v[0], v[1], v[2],
                pos.x, pos.y, pos.z, (int) v[5]));
        return id;
    }

    private static int agendar(CommandContext<CommandSourceStack> c, int ticks, int vezes) {
        String comando = StringArgumentType.getString(c, "comando");
        if (comando.startsWith("/")) {
            comando = comando.substring(1);
        }
        CommandSourceStack source = c.getSource();
        AGENDA.add(new Agendado(source, comando, ticks, new int[] {ticks}, new int[] {vezes}));
        dizer(source, (vezes == 1 ? "depois " + ticks + " ticks: " : "a cada " + ticks + " ticks: ") + comando);
        return 1;
    }

    private static int parar(CommandSourceStack source) {
        int n = AGENDA.size();
        AGENDA.clear();
        dizer(source, "repetir parar: " + n + " comando(s) cancelado(s)");
        return n;
    }

    private static int usarMarca(CommandSourceStack source, String tipo, String marca) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = source.getPlayerOrException();
        var lugar = com.starkinhon.battlegroundsmod.world.NarutoSites.near(p.serverLevel(), tipo, p.blockPosition(), 400);
        BlockPos onde = lugar == null ? null : lugar.first(marca);
        if (onde == null) {
            falhar(source, "sem marca " + tipo + " " + marca + " por perto");
            return 0;
        }
        p.gameMode.useItemOn(p, p.serverLevel(), p.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(onde), net.minecraft.core.Direction.UP, onde, false));
        dizer(source, "usou " + tipo + " " + marca + " em " + onde.toShortString());
        return 1;
    }

    private static int preparar(CommandSourceStack source) {
        MinecraftServer server = source.getServer();
        CommandSourceStack quieto = source.withSuppressedOutput().withPermission(4);
        for (String cmd : List.of("time set 6000", "weather clear 1000000", "gamerule doDaylightCycle false",
                "gamerule doWeatherCycle false", "gamerule doMobSpawning false", "gamerule doPatrolSpawning false",
                "gamerule doTraderSpawning false", "gamerule doInsomnia false")) {
            server.getCommands().performPrefixedCommand(quieto, cmd);
        }
        dizer(source, "preparar: meio-dia fixo, sem chuva, sem mobs nascendo");
        return 1;
    }

    private static int info(CommandSourceStack source, Collection<? extends Entity> alvos) {
        for (Entity e : alvos) {
            StringBuilder s = new StringBuilder();
            s.append(e.getName().getString()).append(" id=").append(e.getId())
                    .append(String.format(" pos=%.2f %.2f %.2f", e.getX(), e.getY(), e.getZ()));
            if (e instanceof LivingEntity living) {
                s.append(String.format(" vida=%.1f/%.1f", living.getHealth(), living.getMaxHealth()));
                PowerData data = living.getData(ModAttachments.POWER);
                if (!data.power.isEmpty()) {
                    s.append(" poder=").append(data.power).append(" ocupado=").append(data.busyTicks);
                    s.append(" recargas=").append(java.util.Arrays.toString(data.cooldowns));
                }
            }
            if (e instanceof Mob mob) {
                LivingEntity alvo = mob.getTarget();
                s.append(" alvo=").append(alvo == null ? "-" : alvo.getName().getString()).append(" semIA=").append(mob.isNoAi());
            }
            if (e instanceof com.starkinhon.battlegroundsmod.power.powers.gilgamesh.Vimana nave) {
                s.append(String.format(" nave=%.1f estado=%d piloto=%s", nave.hp(), nave.state(),
                        nave.getFirstPassenger() == null ? "-" : nave.getFirstPassenger().getName().getString()));
            }
            s.append(" travas=").append(DevTravas.descrever(e));
            dizer(source, s.toString());
        }
        return alvos.size();
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        ProvaJj.tick(event);
        if (AGENDA.isEmpty()) {
            return;
        }
        MinecraftServer server = event.getServer();
        // Cópia: um comando agendado pode agendar outro (ou parar todos).
        List<Agendado> agora = new ArrayList<>();
        for (Agendado a : AGENDA) {
            if (--a.falta()[0] <= 0) {
                agora.add(a);
                a.falta()[0] = a.cada();
            }
        }
        for (Agendado a : agora) {
            if (a.vezes()[0] > 0) {
                a.vezes()[0]--;
            }
            server.getCommands().performPrefixedCommand(a.source(), a.comando());
        }
        for (Iterator<Agendado> it = AGENDA.iterator(); it.hasNext();) {
            if (it.next().vezes()[0] == 0) {
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void parou(ServerStoppingEvent event) {
        AGENDA.clear();
    }
}
