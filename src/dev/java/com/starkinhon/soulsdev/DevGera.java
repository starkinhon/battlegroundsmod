// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.core.QuartPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Gera pedaços de cada bioma num mundo novo e mede (só teste, servidor dedicado): -Dsoulsdev.gera=tudo ou
// shibuya,floresta_da_folha,minecraft:forest... (tudo = todos os do gerador, menos caverna), -Dsoulsdev.geraRaio=5
// (chunks pra cada lado) e -Dsoulsdev.geraLugares=3 (lugares por bioma). Escreve soulsdev_gera.csv (uma linha por bioma:
// tempo por chunk no total, na linha única das decorações, pior chunk, blocos postos longe demais) e
// soulsdev_gera_etapas.csv (cada etapa e feature), e soulsdev_gera_blocos.txt com a soma dos blocos de cada chunk (varia
// sozinha, pela ordem das decorações). Depois fecha o servidor. -Dsoulsdev.gera=prova só escreve no log as somas das
// alturas, colunas e biomas, que têm que dar iguais antes e depois de uma mudança só de velocidade.
public final class DevGera {
    private static final TicketType<ChunkPos> BILHETE = TicketType.create("soulsdev_gera", Comparator.comparingLong(ChunkPos::toLong));
    private static final int PASSO = 64, ALCANCE = 9000;

    private record Lugar(String bioma, int x, int z, int cheio) {
    }

    private static final List<Lugar> FILA = new ArrayList<>();
    private static final Map<String, double[]> TOTAL = new LinkedHashMap<>();
    private static final Map<String, Map<String, long[]>> ETAPAS = new LinkedHashMap<>();
    private static final Map<String, String> SOMA = new LinkedHashMap<>();
    private static int raio = 5;
    private static int indice = -1;
    private static int espera;
    private static long inicio, antesTick, piorTick;
    private static boolean ativo;
    private static Path pasta;

    private DevGera() {
    }

    private static String nome(String s) {
        return s.contains(":") ? s : "soulsbattlegrounds:" + s;
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent event) {
        String quais = System.getProperty("soulsdev.gera");
        if ("prova".equals(quais)) {
            prova(event.getServer().overworld());
            event.getServer().halt(false);
            return;
        }
        if ("mapa".equals(quais)) {
            mapa(event.getServer().overworld(), event.getServer().getServerDirectory());
            event.getServer().halt(false);
            return;
        }
        if ("terra".equals(quais)) {
            terra(event.getServer().overworld(), event.getServer().getServerDirectory());
            event.getServer().halt(false);
            return;
        }
        if (quais == null || quais.isBlank()) {
            return;
        }
        raio = Integer.getInteger("soulsdev.geraRaio", 5);
        int lugares = Integer.getInteger("soulsdev.geraLugares", 3);
        pasta = event.getServer().getServerDirectory();
        ServerLevel level = event.getServer().overworld();
        var source = level.getChunkSource().getGenerator().getBiomeSource();
        var sampler = level.getChunkSource().randomState().sampler();
        int n = ALCANCE / PASSO;
        String[][] mapa = new String[2 * n + 1][2 * n + 1];
        long t = System.nanoTime();
        for (int i = -n; i <= n; i++) {
            for (int j = -n; j <= n; j++) {
                mapa[i + n][j + n] = source.getNoiseBiome(QuartPos.fromBlock(i * PASSO), QuartPos.fromBlock(160), QuartPos.fromBlock(j * PASSO), sampler)
                        .unwrapKey().map(k -> k.location().toString()).orElse("?");
            }
        }
        SoulsDev.log(String.format(Locale.ROOT, "gera: mapa de %d pontos em %.0f ms", (2 * n + 1) * (2 * n + 1), (System.nanoTime() - t) / 1e6));
        Map<String, List<Lugar>> por = new TreeMap<>();
        for (int i = 2; i <= 2 * n - 2; i++) {
            for (int j = 2; j <= 2 * n - 2; j++) {
                int cheio = 0;
                for (int a = -2; a <= 2; a++) {
                    for (int b = -2; b <= 2; b++) {
                        cheio += mapa[i + a][j + b].equals(mapa[i][j]) ? 1 : 0;
                    }
                }
                por.computeIfAbsent(mapa[i][j], k -> new ArrayList<>()).add(new Lugar(mapa[i][j], (i - n) * PASSO, (j - n) * PASSO, cheio));
            }
        }
        // "inicio" mede em volta de onde o mundo começa
        if (List.of(quais.split(",")).contains("inicio")) {
            FILA.add(new Lugar("inicio", level.getSharedSpawnPos().getX(), level.getSharedSpawnPos().getZ(), 0));
        }
        // "shibuya@2464@1440" mede naquele ponto, e nao onde o bioma e mais cheio
        for (String q : quais.split(",")) {
            String[] em = q.split("@");
            if (em.length == 3) {
                FILA.add(new Lugar(nome(em[0]), Integer.parseInt(em[1]), Integer.parseInt(em[2]), 0));
            }
        }
        List<String> pedidos = List.of(quais.split(",")).contains("tudo") ? new ArrayList<>(por.keySet())
                : java.util.Arrays.stream(quais.split(",")).filter(q -> !q.contains("@") && !q.equals("inicio")).map(DevGera::nome).toList();
        for (String b : pedidos) {
            List<Lugar> l = por.get(b);
            if (l == null) {
                SoulsDev.log("gera: sem " + b + " em " + ALCANCE + " blocos");
                continue;
            }
            // os mais cheios do bioma primeiro, e entre eles os mais perto; longe um do outro
            l.sort(Comparator.comparingInt((Lugar q) -> -q.cheio).thenComparingLong(q -> (long) q.x * q.x + (long) q.z * q.z));
            List<Lugar> escolhidos = new ArrayList<>();
            for (Lugar q : l) {
                if (escolhidos.size() < lugares && escolhidos.stream().allMatch(e -> Math.hypot(e.x - q.x, e.z - q.z) > (2 * raio + 20) * 16)) {
                    escolhidos.add(q);
                }
            }
            FILA.addAll(escolhidos);
        }
        SoulsDev.log("gera: " + FILA.size() + " lugares");
        espera = 100;
        ativo = true;
    }

    // -Dsoulsdev.gera=mapa: o mundo visto de cima sem gerar nada, em soulsdev_mapa.txt (nomes dos biomas, uma linha) e
    // soulsdev_mapa.bin (por ponto, x depois z: 1 byte do bioma, 2 da altura do chão). -Dsoulsdev.geraRaio = blocos pra cada
    // lado e -Dsoulsdev.geraLugares = passo.
    private static void mapa(ServerLevel level, Path pasta) {
        int lado = Integer.getInteger("soulsdev.geraRaio", 4096), passo = Integer.getInteger("soulsdev.geraLugares", 16);
        int n = 2 * lado / passo;
        var gen = level.getChunkSource().getGenerator();
        var state = level.getChunkSource().randomState();
        java.util.concurrent.ConcurrentHashMap<String, Integer> nomes = new java.util.concurrent.ConcurrentHashMap<>();
        byte[] out = new byte[n * n * 3];
        java.util.stream.IntStream.range(0, n).parallel().forEach(i -> {
            for (int j = 0; j < n; j++) {
                int x = -lado + i * passo, z = -lado + j * passo;
                String nome = gen.getBiomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(160), QuartPos.fromBlock(z), state.sampler())
                        .unwrapKey().map(k -> k.location().getPath()).orElse("?");
                int b;
                synchronized (nomes) {
                    b = nomes.computeIfAbsent(nome, k -> nomes.size());
                }
                int y = com.starkinhon.battlegroundsmod.world.TerrainHeight.spot(gen, level, state, x, z);
                int o = (i * n + j) * 3;
                out[o] = (byte) b;
                out[o + 1] = (byte) (y >> 8);
                out[o + 2] = (byte) y;
            }
        });
        String[] lista = new String[nomes.size()];
        nomes.forEach((k, v) -> lista[v] = k);
        try {
            Files.write(pasta.resolve("soulsdev_mapa.bin"), out);
            Files.writeString(pasta.resolve("soulsdev_mapa.txt"), n + " " + passo + "\n" + String.join(" ", lista) + "\n");
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        SoulsDev.log("gera: mapa de " + n + " x " + n);
    }

    // -Dsoulsdev.gera=terra: a conta do relevo do Mundo Souls novo em pontos sorteados, em soulsdev_terra.txt (o número do mundo, e por
    // linha x z bioma altura): tools/mundo/confere_geracao.py compara com a da prévia. Também anda pelos lugares e pelo começo do mundo.
    private static void terra(ServerLevel level, Path pasta) {
        StringBuilder s = new StringBuilder();
        java.util.Random r = new java.util.Random(5);
        com.starkinhon.battlegroundsmod.world.SoulsLandCheck.write(level, r, 40000, s);
        try {
            Files.writeString(pasta.resolve("soulsdev_terra.txt"), s);
            StringBuilder l = new StringBuilder();
            com.starkinhon.battlegroundsmod.world.SoulsLandCheck.places(level, Integer.getInteger("soulsdev.geraRaio", 5000), l);
            Files.writeString(pasta.resolve("soulsdev_lugares.txt"), l);
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        SoulsDev.log("gera: terra escrita, comeco do mundo " + level.getSharedSpawnPos());
    }

    // -Dsoulsdev.gera=prova: a altura do chão e o bioma em milhares de pontos sorteados, num número só. Tem que dar igual
    // antes e depois de mexer na velocidade.
    private static void prova(ServerLevel level) {
        var gen = level.getChunkSource().getGenerator();
        var state = level.getChunkSource().randomState();
        java.util.Random r = new java.util.Random(7);
        long h = 17, t = System.nanoTime();
        int areas = 500, erros = 0;
        long[] ns = {0};
        for (int i = 0; i < areas; i++) {
            int x = (r.nextInt(2 * ALCANCE) - ALCANCE) & ~15, z = (r.nextInt(2 * ALCANCE) - ALCANCE) & ~15;
            long a = System.nanoTime();
            for (int k = 0; k < 256; k++) {
                h = h * 31 + com.starkinhon.battlegroundsmod.world.TerrainHeight.at(gen, level, state, 99, x + (k >> 4), z + (k & 15));
            }
            ns[0] += System.nanoTime() - a;
            int q = r.nextInt(256);
            erros += gen.getBaseHeight(x + (q >> 4), z + (q & 15), net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, state)
                    == com.starkinhon.battlegroundsmod.world.TerrainHeight.at(gen, level, state, 99, x + (q >> 4), z + (q & 15)) ? 0 : 1;
        }
        // colunas inteiras, do fundo ao céu (água e lava do subsolo e minérios incluídos), em grupos de vizinhas
        long hc = 17, tc = System.nanoTime();
        for (int i = 0; i < 120; i++) {
            int x = r.nextInt(2 * ALCANCE) - ALCANCE, z = r.nextInt(2 * ALCANCE) - ALCANCE;
            for (int k = 0; k < 9; k++) {
                net.minecraft.world.level.NoiseColumn c = gen.getBaseColumn(x + (k / 3) * 13, z + (k % 3) * 13, level, state);
                for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y++) {
                    hc = hc * 31 + net.minecraft.world.level.block.Block.getId(c.getBlock(y));
                }
            }
        }
        SoulsDev.log(String.format(Locale.ROOT, "prova: colunas %x em %.2f ms por coluna", hc, (System.nanoTime() - tc) / 1e6 / 1080));
        r = new java.util.Random(13);
        long bNs = 0, sNs = 0;
        int sErros = 0;
        for (int i = 0; i < areas; i++) {
            int x = r.nextInt(2 * ALCANCE) - ALCANCE, z = r.nextInt(2 * ALCANCE) - ALCANCE;
            long a = System.nanoTime();
            int s = com.starkinhon.battlegroundsmod.world.TerrainHeight.spot(gen, level, state, x, z);
            long b = System.nanoTime();
            int g = gen.getBaseHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, level, state);
            bNs += System.nanoTime() - b;
            sNs += b - a;
            sErros += s == g && s == com.starkinhon.battlegroundsmod.world.TerrainHeight.at(gen, level, state, 99, x, z) ? 0 : 1;
        }
        r = new java.util.Random(11);
        SoulsDev.log(String.format(Locale.ROOT, "prova: ponto solto em %.2f ms (o do jogo %.2f), %d diferentes", sNs / 1e6 / areas, bNs / 1e6 / areas, sErros));
        SoulsDev.log(String.format(Locale.ROOT, "prova: alturas %x em %.2f ms por area, %d diferentes do jogo", h, ns[0] / 1e6 / areas, erros));
        h = 17;
        t = System.nanoTime();
        int pontos = 60000;
        StringBuilder pontosTxt = new StringBuilder();
        for (int i = 0; i < pontos; i++) {
            // colunas inteiras juntas, como o jogo pede, e pontos soltos
            int x = (r.nextInt(2 * ALCANCE) - ALCANCE) >> 2, z = (r.nextInt(2 * ALCANCE) - ALCANCE) >> 2, y = r.nextInt(80) - 16;
            String b = gen.getBiomeSource().getNoiseBiome(x, y, z, state.sampler()).unwrapKey().orElseThrow().location().getPath();
            h = h * 31 + b.hashCode();
            pontosTxt.append(x).append(' ').append(y).append(' ').append(z).append(' ').append(b).append('\n');
        }
        // (dois biomas à mesma distância do clima do ponto: o jogo fica com o último que achou, então um ou outro ponto
        // muda de uma rodada pra outra; o arquivo mostra quantos)
        try {
            Files.writeString(level.getServer().getServerDirectory().resolve("soulsdev_prova.txt"), pontosTxt);
        } catch (IOException e) {
            SoulsDev.log("prova: " + e);
        }
        SoulsDev.log(String.format(Locale.ROOT, "prova: biomas soltos %x em %.4f ms por ponto", h, (System.nanoTime() - t) / 1e6 / pontos));
        h = 17;
        t = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            int x = (r.nextInt(2 * ALCANCE) - ALCANCE) >> 4 << 2, z = (r.nextInt(2 * ALCANCE) - ALCANCE) >> 4 << 2;
            for (int k = 0; k < 1536; k++) {
                h = h * 31 + gen.getBiomeSource().getNoiseBiome(x + (k >> 2 & 3), (k >> 4) - 16, z + (k & 3), state.sampler()).unwrapKey().orElseThrow()
                        .location().hashCode();
            }
        }
        SoulsDev.log(String.format(Locale.ROOT, "prova: biomas por chunk %x em %.2f ms por chunk", h, (System.nanoTime() - t) / 1e6 / 100));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPre(ServerTickEvent.Pre event) {
        antesTick = System.nanoTime();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onTick(ServerTickEvent.Post event) {
        if (!ativo) {
            return;
        }
        piorTick = Math.max(piorTick, System.nanoTime() - antesTick);
        if (espera-- > 0) {
            return;
        }
        espera = 0;
        ServerLevel level = event.getServer().overworld();
        if (indice >= 0) {
            if (!pronto(level, FILA.get(indice))) {
                return;
            }
            fechar(level, FILA.get(indice));
        }
        indice++;
        if (indice >= FILA.size()) {
            ativo = false;
            escrever();
            SoulsDev.log("gera: FIM");
            event.getServer().halt(false);
            return;
        }
        Lugar l = FILA.get(indice);
        GeraTempo.tirar();
        piorTick = 0;
        inicio = System.nanoTime();
        bilhetes(level, l, true);
    }

    private static boolean pronto(ServerLevel level, Lugar l) {
        for (int i = -raio; i <= raio; i++) {
            for (int j = -raio; j <= raio; j++) {
                if (level.getChunkSource().getChunkNow((l.x >> 4) + i, (l.z >> 4) + j) == null) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void fechar(ServerLevel level, Lugar l) {
        double ms = (System.nanoTime() - inicio) / 1e6;
        Map<String, GeraTempo.Soma> somas = GeraTempo.tirar();
        int chunks = (2 * raio + 1) * (2 * raio + 1);
        GeraTempo.Soma decora = somas.getOrDefault("etapa 5 decoracao", new GeraTempo.Soma());
        long longe = somas.values().stream().mapToLong(s -> s.longe.get()).sum();
        double[] t = TOTAL.computeIfAbsent(l.bioma, k -> new double[7]);
        t[0] += 1;
        t[1] += chunks;
        t[2] += ms;
        t[3] += decora.ns.get() / 1e6;
        t[4] = Math.max(t[4], decora.pior.get() / 1e6);
        t[5] += longe;
        t[6] = Math.max(t[6], piorTick / 1e6);
        Map<String, long[]> e = ETAPAS.computeIfAbsent(l.bioma, k -> new TreeMap<>());
        somas.forEach((k, s) -> {
            long[] v = e.computeIfAbsent(k, q -> new long[4]);
            v[0] += s.ns.get();
            v[1] += s.vezes.get();
            v[2] = Math.max(v[2], s.pior.get());
            v[3] += s.longe.get();
        });
        impressao(level, l);
        StringBuilder furos = new StringBuilder();
        int n = 0;
        for (int i = -raio; i <= raio; i++) {
            for (int j = -raio; j <= raio; j++) {
                n += com.starkinhon.battlegroundsmod.world.SoulsLandCheck.holes(level, level.getChunk((l.x >> 4) + i, (l.z >> 4) + j), furos);
            }
        }
        SoulsDev.log("gera: " + n + " colunas com o topo aberto" + furos.substring(0, Math.min(900, furos.length())));
        SoulsDev.log(String.format(Locale.ROOT, "gera: %s @ %d %d cheio %d: %.1f ms por chunk, decoracao %.1f (pior %.0f), longe %d, pior tick %.0f",
                l.bioma, l.x, l.z, l.cheio, ms / chunks, decora.ns.get() / 1e6 / Math.max(1, decora.vezes.get()), decora.pior.get() / 1e6, longe, piorTick / 1e6));
        SoulsDev.log("gera: bichos que nasceram com o chao de " + l.bioma + ": " + bichos(level, l));
        bilhetes(level, l, false);
        espera = 40;
    }

    private static Map<String, Integer> bichos(ServerLevel level, Lugar l) {
        int x = l.x >> 4 << 4, z = l.z >> 4 << 4;
        Map<String, Integer> quantos = new TreeMap<>();
        for (Animal a : level.getEntitiesOfClass(Animal.class, new AABB(x - raio * 16, level.getMinBuildHeight(), z - raio * 16,
                x + raio * 16 + 16, level.getMaxBuildHeight(), z + raio * 16 + 16))) {
            quantos.merge(EntityType.getKey(a.getType()).getPath(), 1, Integer::sum);
        }
        return quantos;
    }

    // Um bilhete por chunk, só até ficar inteiro: sem tick, a água não corre e nada cresce, e a soma dos blocos se repete.
    private static void bilhetes(ServerLevel level, Lugar l, boolean on) {
        for (int i = -raio; i <= raio; i++) {
            for (int j = -raio; j <= raio; j++) {
                ChunkPos c = new ChunkPos((l.x >> 4) + i, (l.z >> 4) + j);
                if (on) {
                    level.getChunkSource().addRegionTicket(BILHETE, c, 0, c);
                } else {
                    level.getChunkSource().removeRegionTicket(BILHETE, c, 0, c);
                }
            }
        }
    }

    // Um número dos blocos de cada chunk do meio (os da borda ainda podem receber coisa do vizinho).
    private static void impressao(ServerLevel level, Lugar l) {
        Map<BlockState, Integer> ids = new HashMap<>();
        for (int i = -raio + 1; i <= raio - 1; i++) {
            for (int j = -raio + 1; j <= raio - 1; j++) {
                LevelChunk chunk = level.getChunk((l.x >> 4) + i, (l.z >> 4) + j);
                long h = 1469598103934665603L;
                for (LevelChunkSection s : chunk.getSections()) {
                    if (s.hasOnlyAir()) {
                        h = h * 1099511628211L + 7;
                        continue;
                    }
                    for (int k = 0; k < 4096; k++) {
                        BlockState b = s.getBlockState(k & 15, k >> 8, k >> 4 & 15);
                        h = (h ^ ids.computeIfAbsent(b, q -> q.toString().hashCode())) * 1099511628211L;
                    }
                }
                SOMA.put(l.bioma + " " + chunk.getPos().x + " " + chunk.getPos().z, Long.toHexString(h));
            }
        }
    }

    private static void escrever() {
        StringBuilder a = new StringBuilder("bioma;lugares;chunks;msPorChunk;decoracaoMsPorChunk;piorDecoracaoMs;longe;piorTickMs\n");
        TOTAL.forEach((b, t) -> a.append(String.format(Locale.ROOT, "%s;%.0f;%.0f;%.2f;%.2f;%.1f;%.0f;%.1f%n", b, t[0], t[1], t[2] / t[1],
                ETAPAS.get(b).getOrDefault("etapa 5 decoracao", new long[] {0, 1, 0, 0})[0] / 1e6 / Math.max(1, ETAPAS.get(b).getOrDefault("etapa 5 decoracao", new long[] {0, 1, 0, 0})[1]),
                t[4], t[5], t[6])));
        StringBuilder e = new StringBuilder("bioma;etapa;totalMs;vezes;mediaMs;piorMs;longe\n");
        ETAPAS.forEach((b, m) -> m.forEach((k, v) -> e.append(String.format(Locale.ROOT, "%s;%s;%.1f;%d;%.3f;%.1f;%d%n", b, k, v[0] / 1e6, v[1],
                v[0] / 1e6 / Math.max(1, v[1]), v[2] / 1e6, v[3]))));
        StringBuilder s = new StringBuilder();
        SOMA.forEach((k, v) -> s.append(k).append(' ').append(v).append('\n'));
        try {
            Files.writeString(pasta.resolve("soulsdev_gera.csv"), a);
            Files.writeString(pasta.resolve("soulsdev_gera_etapas.csv"), e);
            Files.writeString(pasta.resolve("soulsdev_gera_blocos.txt"), s);
        } catch (IOException x) {
            SoulsDev.log("gera: csv " + x);
        }
    }
}
