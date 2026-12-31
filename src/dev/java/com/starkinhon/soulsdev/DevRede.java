// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Medidor de rede e de tick do servidor (lag do convidado na LAN, Stark 2026-12-24). A cada 5 s escreve no log:
// tick médio e pior tick, entidades, KB/s que saíram pro convidado (depois da compressão) e os pacotes que mais pesaram.
// Só conta conexão de rede de verdade: o host da LAN não passa pelo codificador. Liga com -Dsoulsdev.rede=sim.
public final class DevRede {
    public static final boolean LIGADO = System.getProperty("soulsdev.rede") != null;
    private static final int JANELA = 100;

    private static final class Conta {
        final LongAdder n = new LongAdder();
        final LongAdder bytes = new LongAdder();
    }

    private static final Map<String, Conta> PACOTES = new ConcurrentHashMap<>();
    private static final Map<String, Integer> NASCERAM = new ConcurrentHashMap<>();
    private static final Map<String, Integer> BLOCOS = new ConcurrentHashMap<>();
    private static final Map<String, String> LUGARES = new ConcurrentHashMap<>();
    private static final LongAdder NA_REDE = new LongAdder();
    private static long inicioTick;
    private static long somaTick;
    private static long piorTick;
    private static int ticks;
    private static int ultimoId;
    private static long inicioJanela = System.nanoTime();

    private DevRede() {
    }

    public static void pacote(Packet<?> packet, int bytes) {
        String nome = packet instanceof ClientboundCustomPayloadPacket custom ? custom.payload().type().id().toString()
                : packet.type().id().getPath();
        Conta conta = PACOTES.computeIfAbsent(nome, k -> new Conta());
        conta.n.increment();
        conta.bytes.add(bytes);
        if (DevTrecho.contando()) {
            DevTrecho.pacote(nome, bytes);
        }
        if (packet instanceof net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket b) {
            bloco(b.getPos(), b.getBlockState());
        } else if (packet instanceof net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket b) {
            b.runUpdates(DevRede::bloco);
        }
    }

    // que blocos mudaram (e um lugar, pra achar quem mexe neles)
    private static void bloco(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        DevTrecho.bloco();
        String nome = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
        BLOCOS.merge(nome, 1, Integer::sum);
        LUGARES.put(nome, pos.toShortString());
    }

    public static void naRede(int bytes) {
        NA_REDE.add(bytes);
        DevTrecho.naRede(bytes);
    }

    private static String maiores(Map<String, Integer> contas) {
        StringBuilder s = new StringBuilder();
        contas.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(6)
                .forEach(e -> s.append(e.getKey()).append(' ').append(e.getValue()).append(", "));
        return s.toString();
    }

    @SubscribeEvent
    public static void nasceu(EntityJoinLevelEvent event) {
        if (LIGADO && !event.getLevel().isClientSide) {
            NASCERAM.merge(EntityType.getKey(event.getEntity().getType()).getPath(), 1, Integer::sum);
        }
    }

    @SubscribeEvent
    public static void antes(ServerTickEvent.Pre event) {
        inicioTick = System.nanoTime();
    }

    @SubscribeEvent
    public static void depois(ServerTickEvent.Post event) {
        if (!LIGADO) {
            return;
        }
        long agora = System.nanoTime();
        long gasto = agora - inicioTick;
        somaTick += gasto;
        piorTick = Math.max(piorTick, gasto);
        if (++ticks < JANELA) {
            return;
        }
        double seg = (agora - inicioJanela) / 1e9;
        int entidades = 0;
        Map<String, Integer> tipos = new java.util.HashMap<>();
        for (ServerLevel level : event.getServer().getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                entidades++;
                tipos.merge(EntityType.getKey(e.getType()).getPath(), 1, Integer::sum);
            }
        }
        StringBuilder s = new StringBuilder(String.format(java.util.Locale.ROOT,
                "[rede] %.1fs tick medio %.1f ms pior %.0f ms | entidades %d | na rede %.1f KB/s |", seg, somaTick / 1e6 / ticks,
                piorTick / 1e6, entidades, NA_REDE.sumThenReset() / 1024.0 / seg));
        PACOTES.entrySet().stream()
                .sorted(Comparator.comparingLong((Map.Entry<String, Conta> e) -> -e.getValue().bytes.sum())).limit(9)
                .forEach(e -> s.append(String.format(java.util.Locale.ROOT, " %s %.1f KB/s (%.0f/s);", e.getKey(),
                        e.getValue().bytes.sum() / 1024.0 / seg, e.getValue().n.sum() / seg)));
        PACOTES.clear();
        for (net.minecraft.server.level.ServerPlayer p : event.getServer().getPlayerList().getPlayers()) {
            var saida = p.connection.getConnection().channel().unsafe().outboundBuffer();
            s.append(String.format(java.util.Locale.ROOT, " || %s ping %d ms, fila %.0f KB", p.getScoreboardName(),
                    p.connection.latency(), saida == null ? 0 : saida.totalPendingWriteBytes() / 1024.0));
        }
        // cada entidade criada gasta um id: quantas o servidor cria por segundo, contando as que nem chegam a nascer
        int id = new net.minecraft.world.entity.Marker(EntityType.MARKER, event.getServer().overworld()).getId();
        s.append(String.format(java.util.Locale.ROOT, " || ids %.0f/s", (id - ultimoId) / seg));
        ultimoId = id;
        s.append(" || vivos: ").append(maiores(tipos)).append(" || nasceram: ").append(maiores(NASCERAM));
        NASCERAM.clear();
        s.append(" || blocos: ").append(maiores(BLOCOS)).append(LUGARES);
        BLOCOS.clear();
        LUGARES.clear();
        SoulsDev.log(s.toString());
        somaTick = piorTick = 0;
        ticks = 0;
        inicioJanela = System.nanoTime();
    }
}
