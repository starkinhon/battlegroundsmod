// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.starkinhon.battlegroundsmod.universe.GuidedPath;
import com.starkinhon.battlegroundsmod.world.Build;
import com.starkinhon.battlegroundsmod.world.MapPlaces;
import com.starkinhon.battlegroundsmod.world.NarutoSites;
import com.starkinhon.battlegroundsmod.world.WorldSites;

import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.level.GameType;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Voa por terreno novo e mede as travadas do servidor (só teste, servidor dedicado, sem cliente nenhum): um jogador de mentira passa
// a 22 blocos/s por cima de cada lugar de Dragon Ball pedido, vindo de longe. -Dsoulsdev.voo=capsula,karin,kame,goku (ou tudo) e
// -Dsoulsdev.vooVezes=2 (lugares de cada tipo). Escreve no log o tempo dos ticks de cada voo e, de cada tick acima de 80 ms, onde a
// thread do servidor estava (as pilhas mais vistas), e o que ficou construído. Depois fecha o servidor. -Dsoulsdev.vooCaminho=jujutsu
// liga a missão que procura um bioma, e o log diz pra onde a seta aponta. -Dsoulsdev.vooCaminho=corta fecha o servidor com o primeiro
// lugar pela metade, =semlugares voa sem construção nenhuma (o que sobrar é do jogo), e -Dsoulsdev.voo=retoma no mesmo mundo diz se ele terminou sozinho.
public final class DevVoo {
    // o jogador de mentira não tem cliente: nada do que o servidor manda pra ele sai (VooSemClienteMixin)
    public static UUID falso;

    private static final List<String> NARUTO = List.of("folha", "morte", "covil", "deserto", "nevoa", "myoboku", "pico", "chuva");
    private static final String CAMINHO = System.getProperty("soulsdev.vooCaminho", "");
    private static final double PASSO = 1.1;
    private static final int LONGE = 420, ALTO = 60, LENTO = 80, ASSENTA = 60;

    private record Voo(String nome, BlockPos alvo) {
    }

    private static final List<Voo> FILA = new ArrayList<>();
    private static final List<Double> TICKS = new ArrayList<>();
    private static final Map<String, Integer> PILHAS = new HashMap<>();
    private static ServerPlayer jogador;
    private static int indice = -1, espera, esperou, andou;
    private static double x, y, z;
    private static double piorMs;
    private static int piorOnde;
    private static Integer pronto;
    private static int retoma, andouCorta;
    private static boolean ativo;
    private static volatile long comeco;
    private static volatile Thread servidor;

    private DevVoo() {
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        String quais = System.getProperty("soulsdev.voo");
        if (quais == null || quais.isBlank()) {
            return;
        }
        MinecraftServer server = event.getServer();
        ServerLevel level = server.overworld();
        if (quais.equals("retoma")) {
            retoma = 400;
            return;
        }
        int vezes = Integer.getInteger("soulsdev.vooVezes", 1);
        for (String nome : quais.equals("tudo") ? List.of("capsula", "karin", "kame", "goku", "cell", "buu", "babidi", "nave", "raditz") : Arrays.asList(quais.split(","))) {
            // procura em volta de pontos bem separados, pra cada voo cair em terra nunca gerada
            for (int k = 0, achou = 0; k < 40 && achou < vezes; k++) {
                double a = k * 2.4;
                BlockPos daqui = BlockPos.containing(Math.cos(a) * k * 900, 64, Math.sin(a) * k * 900);
                BlockPos at = NARUTO.contains(nome) ? NarutoSites.locate(level, nome, daqui, 4) : WorldSites.locate(level, nome, daqui, 4);
                if (at != null && FILA.stream().noneMatch(v -> Math.hypot(v.alvo.getX() - at.getX(), v.alvo.getZ() - at.getZ()) < 1600)) {
                    FILA.add(new Voo(nome, at));
                    achou++;
                }
            }
        }
        if (CAMINHO.equals("semlugares")) {
            level.getGameRules().getRule(com.starkinhon.battlegroundsmod.power.Progression.RULE).set(false, server);
        }
        falso = UUID.nameUUIDFromBytes("soulsdev.voo".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        GameProfile perfil = new GameProfile(falso, "Voador");
        jogador = new ServerPlayer(server, level, perfil, ClientInformation.createDefault());
        Connection conexao = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(conexao);
        server.getPlayerList().placeNewPlayer(conexao, jogador, CommonListenerCookie.createInitial(perfil, false));
        jogador.setGameMode(GameType.CREATIVE);
        jogador.getAbilities().flying = true;
        // o caminho das missões ligado, no passo que cada voo pede: a seta procura o lugar enquanto ele voa
        jogador.getPersistentData().putBoolean("souls_cam_on", true);
        jogador.getPersistentData().putString("souls_cam_ativo", "jujutsu".equals(CAMINHO) ? "jujutsu" : "dragonball");
        jogador.getPersistentData().putInt("souls_cam_jujutsu", 3);
        SoulsDev.log("voo: " + FILA.size() + " voos " + FILA);
        servidor = Thread.currentThread();
        Thread vigia = new Thread(DevVoo::vigia, "soulsdev-vigia");
        vigia.setDaemon(true);
        vigia.start();
        espera = 100;
        ativo = true;
    }

    // Olha a thread do servidor a cada 5 ms; passou do limite, conta onde ela está.
    private static void vigia() {
        while (true) {
            try {
                Thread.sleep(5);
            } catch (InterruptedException e) {
                return;
            }
            long c = comeco;
            if (c == 0 || System.nanoTime() - c < LENTO * 1_000_000L) {
                continue;
            }
            StringBuilder b = new StringBuilder();
            int n = 0;
            StackTraceElement[] pilha = servidor.getStackTrace();
            boolean esperando = Arrays.stream(pilha).anyMatch(e -> e.getMethodName().equals("managedBlock"));
            for (StackTraceElement e : pilha) {
                boolean nosso = e.getClassName().startsWith("com.starkinhon.battlegroundsmod");
                if (nosso && n++ < 5 || !nosso && n == 0 && (e.getClassName().startsWith("net.minecraft.world.level") || e.getClassName().startsWith("net.minecraft.world.entity")) && b.length() < 260) {
                    b.append(e.getClassName().substring(e.getClassName().lastIndexOf('.') + 1)).append('.').append(e.getMethodName()).append(':').append(e.getLineNumber()).append(" < ");
                }
            }
            String chave = (esperando ? "ESPERA CHUNK " : "") + (b.isEmpty() ? Arrays.stream(pilha).limit(12).map(e -> e.getClassName().substring(e.getClassName().lastIndexOf('.') + 1) + "." + e.getMethodName()).toList() : b);
            synchronized (PILHAS) {
                PILHAS.merge(chave, 1, Integer::sum);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void antes(ServerTickEvent.Pre event) {
        if (!ativo) {
            return;
        }
        comeco = System.nanoTime();
        if (indice >= 0 && indice < FILA.size() && espera <= 0) {
            z += PASSO;
            andou++;
        }
        if (indice >= 0) {
            jogador.absMoveTo(x, y, z, 0, 10);
            jogador.serverLevel().getChunkSource().move(jogador);
        }
        jogador.setHealth(jogador.getMaxHealth());
        jogador.doTick();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void depois(ServerTickEvent.Post event) {
        ServerLevel terra = event.getServer().overworld();
        if (retoma > 0 && --retoma == 0) {
            SoulsDev.log("voo: retomado " + WorldSites.known(terra).stream().map(s -> s.kind() + "="
                    + MapPlaces.built(terra, "mundo/" + s.kind() + "@" + s.x() + "," + s.z())).toList());
            event.getServer().halt(false);
        }
        if (ativo && CAMINHO.equals("corta") && WorldSites.known(terra).stream().anyMatch(s -> !MapPlaces.built(terra, "mundo/" + s.kind() + "@" + s.x() + "," + s.z()))
                && ++andouCorta > 10) {
            ativo = false;
            SoulsDev.log("voo: cortado com " + WorldSites.known(terra));
            event.getServer().halt(false);
        }
        if (!ativo) {
            return;
        }
        double ms = (System.nanoTime() - comeco) / 1e6;
        comeco = 0;
        if (espera > 0) {
            // só sai com a terra em volta pronta: chegar por teleporte prende o servidor em qualquer Minecraft
            if (espera > 1 || indice < 0 || emVolta(7) || ++esperou > 1200) {
                espera--;
            }
            if (espera == 0) {
                TICKS.clear();
                synchronized (PILHAS) {
                    PILHAS.clear();
                }
                if (indice < 0) {
                    proximo(event.getServer());
                }
            }
            return;
        }
        TICKS.add(ms);
        if (ms > piorMs) {
            piorMs = ms;
            piorOnde = (int) (FILA.get(indice).alvo.getZ() - z);
        }
        if (pronto == null && MapPlaces.built(jogador.serverLevel(), id(FILA.get(indice)))) {
            pronto = (int) (FILA.get(indice).alvo.getZ() - z);
        }
        // passa por cima, segue reto e para um pouco: o que ficou na fila de construir termina
        if (andou * PASSO > 2 * LONGE) {
            fecha();
            proximo(event.getServer());
        }
    }

    private static boolean emVolta(int r) {
        for (int i = -r; i <= r; i++) {
            for (int k = -r; k <= r; k++) {
                if (jogador.serverLevel().getChunkSource().getChunkNow(((int) x >> 4) + i, ((int) z >> 4) + k) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void proximo(MinecraftServer server) {
        if (++indice >= FILA.size()) {
            ativo = false;
            SoulsDev.log("voo: fim");
            server.halt(false);
            return;
        }
        Voo voo = FILA.get(indice);
        jogador.getPersistentData().putInt("souls_cam_dragonball", switch (voo.nome) {
            case "kame" -> 0;
            case "goku" -> 2;
            case "capsula" -> 3;
            case "cell" -> 5;
            default -> 5;
        });
        x = voo.alvo.getX() + 20;
        z = voo.alvo.getZ() - LONGE;
        y = server.overworld().getChunkSource().getGenerator().getBaseHeight(voo.alvo.getX(), voo.alvo.getZ(),
                net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE_WG, server.overworld(), server.overworld().getChunkSource().randomState()) + ALTO;
        andou = 0;
        pronto = null;
        piorMs = 0;
        espera = ASSENTA;
        esperou = 0;
    }

    private static String id(Voo voo) {
        return (NARUTO.contains(voo.nome) ? "naruto/" : "mundo/") + voo.nome + "@" + voo.alvo.getX() + "," + voo.alvo.getZ();
    }

    // Quantos blocos da planta do lugar não estão no mundo como a planta manda (o último de cada posição vale).
    private static String planta(ServerLevel level, Voo voo) {
        try {
            for (WorldSites.Site site : WorldSites.known(level)) {
                if (site.x() != voo.alvo.getX() || site.z() != voo.alvo.getZ()) {
                    continue;
                }
                var faz = WorldSites.class.getDeclaredMethod("buildOf", WorldSites.Site.class);
                faz.setAccessible(true);
                Build build = (Build) faz.invoke(null, site);
                return conta(level, build);
            }
            for (NarutoSites.Site site : NarutoSites.known(level)) {
                if (site.x() == voo.alvo.getX() && site.z() == voo.alvo.getZ()) {
                    var faz = NarutoSites.class.getDeclaredMethod("buildOf", ServerLevel.class, NarutoSites.Site.class);
                    faz.setAccessible(true);
                    return conta(level, (Build) faz.invoke(null, level, site));
                }
            }
        } catch (ReflectiveOperationException e) {
            return e.toString();
        }
        return "sem planta";
    }

    private static String conta(ServerLevel level, Build build) throws ReflectiveOperationException {
        var campo = Build.class.getDeclaredField("puts");
        campo.setAccessible(true);
        Map<BlockPos, net.minecraft.world.level.block.state.BlockState> quer = new HashMap<>();
        for (Object o : (List<?>) campo.get(build)) {
            Build.Put put = (Build.Put) o;
            if (!put.column() && !put.fill() && !put.down() && !put.turf()) {
                quer.put(put.pos(), put.state());
            }
        }
        long fora = quer.entrySet().stream().filter(e -> !level.getBlockState(e.getKey()).equals(e.getValue())).count();
        Map<String, Integer> quais = new java.util.TreeMap<>();
        Map<String, Integer> onde = new java.util.TreeMap<>();
        quer.forEach((p, b) -> {
            var tem = level.getBlockState(p);
            if (!tem.equals(b)) {
                onde.merge((p.getX() >> 4) + "," + (p.getY() >> 2) * 4 + "," + (p.getZ() >> 4), 1, Integer::sum);
                quais.merge((b.is(tem.getBlock()) ? "estado de " : "") + b.getBlock().getDescriptionId() + (b.is(tem.getBlock()) ? "" : ">" + tem.getBlock().getDescriptionId()), 1, Integer::sum);
            }
        });
        return fora + " blocos diferentes da planta em " + quer.size() + " " + quais + onde;
    }

    private static void fecha() {
        double[] t = TICKS.stream().mapToDouble(d -> d).sorted().toArray();
        Voo voo = FILA.get(indice);
        ServerLevel level = jogador.serverLevel();
        String perto = WorldSites.known(level).stream().filter(s -> Math.hypot(s.x() - voo.alvo.getX(), s.z() - voo.alvo.getZ()) < 900)
                .map(s -> s.kind() + (MapPlaces.built(level, "mundo/" + s.kind() + "@" + s.x() + "," + s.z()) ? "=pronto" : "=FALTA")).toList().toString();
        SoulsDev.log(String.format(Locale.ROOT, "voo %s %d,%d: %d ticks, media %.1f ms, p95 %.1f, piores %.0f %.0f %.0f, acima de 100 ms %d, acima de 300 ms %d, %s, pronto a %s blocos dele, %s",
                voo.nome, voo.alvo.getX(), voo.alvo.getZ(), t.length, Arrays.stream(t).average().orElse(0), t[t.length * 95 / 100],
                t[t.length - 1], t[t.length - 2], t[t.length - 3], Arrays.stream(t).filter(d -> d > 100).count(), Arrays.stream(t).filter(d -> d > 300).count(), perto, pronto, planta(level, voo)));
        GuidedPath.Hud seta = GuidedPath.hud(jogador);
        SoulsDev.log("voo   seta: " + seta + ", pior tick a " + piorOnde + " blocos do lugar");
        synchronized (PILHAS) {
            PILHAS.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(8)
                    .forEach(e -> SoulsDev.log("voo   " + e.getValue() * 5 + " ms: " + e.getKey()));
        }
    }
}
