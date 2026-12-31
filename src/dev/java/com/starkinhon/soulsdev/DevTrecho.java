// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Peso de cada golpe no servidor e na rede (LAN, Stark 2026-12-30): /dev trecho <nome> começa a contar, outro nome ou
// "fim" fecha o anterior e escreve no log uma linha "[trecho] nome;ticks;media;p95;pior;ms de cada método nosso;KB na rede;
// pior KB num tick;pacotes que mais pesaram;blocos". Um olheiro lê a pilha da thread do servidor a cada 1 ms, só dentro do tick.
public final class DevTrecho {
    private static volatile String nome;
    private static volatile Thread servidor;
    private static volatile boolean dentro;
    private static long desde;
    private static final double[] MS = new double[20000];
    // o tempo de processador da própria thread: não sofre com outro jogo aberto na mesma máquina
    private static final double[] CPU = new double[20000];
    private static final java.lang.management.ThreadMXBean RELOGIO = java.lang.management.ManagementFactory.getThreadMXBean();
    private static long cpuDesde;
    private static int n;
    private static final Map<String, Integer> METODOS = new ConcurrentHashMap<>();
    // o que estava rodando nos ticks pesados (mais de 25 ms)
    private static final Map<String, Integer> NESTE = new ConcurrentHashMap<>();
    private static final Map<String, Integer> PESADOS = new ConcurrentHashMap<>();
    private static final Map<String, long[]> PACOTES = new ConcurrentHashMap<>();
    private static final LongAdder TICK_BYTES = new LongAdder();
    private static final LongAdder BLOCOS = new LongAdder();
    private static long total;
    private static long pior;
    private static Thread olheiro;

    private DevTrecho() {
    }

    public static boolean contando() {
        return nome != null;
    }

    public static void naRede(int bytes) {
        TICK_BYTES.add(bytes);
    }

    public static void pacote(String tipo, int bytes) {
        long[] c = PACOTES.computeIfAbsent(tipo, k -> new long[2]);
        synchronized (c) {
            c[0]++;
            c[1] += bytes;
        }
    }

    public static void bloco() {
        BLOCOS.increment();
    }

    public static String comeca(String novo) {
        String linha = fecha();
        METODOS.clear();
        NESTE.clear();
        PESADOS.clear();
        PACOTES.clear();
        TICK_BYTES.reset();
        BLOCOS.reset();
        total = pior = 0;
        n = 0;
        if (!novo.equals("fim")) {
            nome = novo;
            if (olheiro == null) {
                olheiro = new Thread(DevTrecho::olha, "soulsdev trecho");
                olheiro.setDaemon(true);
                olheiro.start();
            }
        }
        return linha;
    }

    private static String fecha() {
        if (nome == null || n == 0) {
            nome = null;
            return "nada medido";
        }
        double[] a = Arrays.copyOf(MS, n);
        Arrays.sort(a);
        StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "[trecho] %s;%d;%.2f;%.1f;%.1f;%.1f;%.1f;%d", nome, n,
                Arrays.stream(a).average().orElse(0), a[(int) (n * 0.95)], a[n - 1], total / 1024.0, pior / 1024.0, BLOCOS.sum()));
        s.append(";PAC ");
        PACOTES.entrySet().stream().sorted((x, y) -> Long.compare(y.getValue()[1], x.getValue()[1])).limit(5)
                .forEach(e -> s.append(String.format(Locale.ROOT, "%s %.1fKB/%d, ", e.getKey(), e.getValue()[1] / 1024.0, e.getValue()[0])));
        s.append(";MET ").append(maiores(METODOS, 8)).append(";PES ").append(maiores(PESADOS, 10));
        double[] c = Arrays.copyOf(CPU, n);
        Arrays.sort(c);
        s.append(String.format(Locale.ROOT, ";CPU %.2f;%.1f;%.1f", Arrays.stream(c).average().orElse(0), c[(int) (n * 0.95)], c[n - 1]));
        nome = null;
        SoulsDev.log(s.toString());
        return s.toString();
    }

    private static String maiores(Map<String, Integer> m, int quantos) {
        StringBuilder s = new StringBuilder();
        m.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(quantos).forEach(e -> s.append(e.getKey()).append(' ').append(e.getValue()).append(", "));
        return s.toString();
    }

    private static void olha() {
        while (true) {
            try {
                Thread.sleep(1);
            } catch (InterruptedException e) {
                return;
            }
            Thread t = servidor;
            if (nome == null || !dentro || t == null) {
                continue;
            }
            StackTraceElement[] p = t.getStackTrace();
            if (!dentro) {
                continue;
            }
            Set<String> vistos = new HashSet<>();
            String jogo = null;
            for (StackTraceElement e : p) {
                String c = e.getClassName();
                if (c.startsWith("com.starkinhon.battlegroundsmod") && vistos.size() < 10) {
                    vistos.add(c.substring(c.lastIndexOf('.') + 1) + "." + e.getMethodName() + ":" + e.getLineNumber());
                } else if (jogo == null && (c.startsWith("net.minecraft") || c.startsWith("com.mojang"))) {
                    jogo = "(jogo)" + c.substring(c.lastIndexOf('.') + 1) + "." + e.getMethodName();
                }
            }
            if (jogo != null) {
                vistos.add(jogo);
            }
            vistos.forEach(v -> {
                METODOS.merge(v, 1, Integer::sum);
                NESTE.merge(v, 1, Integer::sum);
            });
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void antes(ServerTickEvent.Pre event) {
        servidor = Thread.currentThread();
        NESTE.clear();
        desde = System.nanoTime();
        cpuDesde = RELOGIO.getCurrentThreadCpuTime();
        dentro = true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void depois(ServerTickEvent.Post event) {
        dentro = false;
        if (nome == null || n >= MS.length) {
            return;
        }
        double ms = (System.nanoTime() - desde) / 1e6;
        CPU[n] = (RELOGIO.getCurrentThreadCpuTime() - cpuDesde) / 1e6;
        MS[n++] = ms;
        if (ms > 25) {
            NESTE.forEach((k, v) -> PESADOS.merge(k, v, Integer::sum));
        }
        long b = TICK_BYTES.sumThenReset();
        total += b;
        pior = Math.max(pior, b);
    }
}
