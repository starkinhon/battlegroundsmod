// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.soulsdev.client;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;

import com.starkinhon.soulsdev.SoulsDev;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

// Quanto cada trecho do roteiro pesa: /devc fps <nome> começa um trecho (e fecha o de antes), /devc fps parar fecha o último.
// Cada trecho vira uma linha em <pasta do jogo>/soulsdev_fps/<rodada>.csv: FPS, tempo do quadro (média, 1% pior, o pior), tempo
// da placa e do servidor, coleta de lixo e quantos engasgos. O .txt ao lado diz o que estava rodando nos engasgos e onde o
// tempo vai em geral (a pilha das duas threads, olhada de fora a cada 2 ms).
public final class Medidor {
    private static final double ENGASGO = 30; // ms
    private static final int CONSULTAS = 6;

    private static final class Trecho {
        final String nome;
        final long inicio = System.nanoTime(), lixo = lixo();
        final List<Double> quadros = new ArrayList<>(), placa = new ArrayList<>(), servidor = new ArrayList<>();
        final Map<String, Integer> tela = new HashMap<>(), mundo = new HashMap<>(), engasgo = new HashMap<>();
        final List<String> piores = new ArrayList<>(), presos = java.util.Collections.synchronizedList(new ArrayList<>());
        int olhadasTela, olhadasMundo;

        Trecho(String nome) {
            this.nome = nome;
        }
    }

    private static volatile Trecho atual;
    private static Path arquivo;
    private static long ultimo;
    private static volatile long tickDesde;
    private static long ultimoPreso;
    private static volatile Thread tela, servidor;
    private static final List<StackTraceElement[]> NO_QUADRO = new ArrayList<>();

    private static int[] consultas;
    private static final ArrayDeque<int[]> ESPERANDO = new ArrayDeque<>();
    private static int proxima;
    private static boolean aberta;

    private Medidor() {
    }

    // Sem limite de FPS nem sincronia com o monitor, só nesta sessão (não grava as opções do jogador).
    public static String livre() {
        var o = Minecraft.getInstance().options;
        o.enableVsync().set(false);
        o.framerateLimit().set(260);
        return "fps sem limite";
    }

    public static String comecar(String nome) {
        fechar();
        if (arquivo == null) {
            arquivo = Minecraft.getInstance().gameDirectory.toPath().resolve("soulsdev_fps").resolve(System.getProperty("soulsdev.rodada", "rodada") + ".csv");
            try {
                Files.createDirectories(arquivo.getParent());
                Files.writeString(arquivo, "trecho;segundos;fps;quadro_ms;pior1_ms;pior_ms;placa_ms;placa_pior1_ms;servidor_ms;servidor_pior_ms;lixo_ms;engasgos\n");
                Files.deleteIfExists(texto());
            } catch (java.io.IOException e) {
                return "não gravou: " + e;
            }
            Thread t = new Thread(Medidor::olhar, "soulsdev-medidor");
            t.setDaemon(true);
            t.start();
        }
        tela = Thread.currentThread();
        ultimo = 0;
        LuzTempo.zera();
        atual = new Trecho(nome);
        SoulsDev.log("fps inicio " + nome);
        return "medindo " + nome;
    }

    public static String fechar() {
        Trecho t = atual;
        atual = null;
        if (t == null || t.quadros.isEmpty()) {
            return "não estava medindo";
        }
        double s = (System.nanoTime() - t.inicio) / 1e9;
        SoulsDev.log(LuzTempo.linha(t.nome));
        String linha = String.format(Locale.ROOT, "%s;%.1f;%.0f;%.2f;%.2f;%.1f;%.2f;%.2f;%.2f;%.1f;%d;%d", t.nome, s, t.quadros.size() / s, media(t.quadros), pior(t.quadros, .99), pior(t.quadros, 1),
                media(t.placa), pior(t.placa, .99), media(t.servidor), pior(t.servidor, 1), lixo() - t.lixo, t.quadros.stream().filter(q -> q > ENGASGO).count());
        StringBuilder b = new StringBuilder("== ").append(linha).append('\n');
        t.piores.forEach(p -> b.append(p).append('\n'));
        t.presos.forEach(p -> b.append(p).append('\n'));
        lista(b, "nos engasgos", t.engasgo, t.engasgo.values().stream().mapToInt(i -> i).max().orElse(1));
        lista(b, "tela", t.tela, t.olhadasTela);
        lista(b, "servidor", t.mundo, t.olhadasMundo);
        try {
            Files.writeString(arquivo, linha + "\n", StandardOpenOption.APPEND);
            Files.writeString(texto(), b, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (java.io.IOException e) {
            SoulsDev.LOGGER.warn("[soulsdev] fps", e);
        }
        SoulsDev.log("fps fim " + linha);
        return linha;
    }

    private static Path texto() {
        return arquivo.resolveSibling(arquivo.getFileName().toString().replace(".csv", ".txt"));
    }

    private static void lista(StringBuilder b, String nome, Map<String, Integer> m, int total) {
        if (m.isEmpty()) {
            return;
        }
        b.append("  ").append(nome).append(":\n");
        m.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(14)
                .forEach(e -> b.append(String.format(Locale.ROOT, "    %5.1f%% %s%n", e.getValue() * 100. / Math.max(1, total), e.getKey())));
    }

    private static double media(List<Double> l) {
        return l.stream().mapToDouble(d -> d).average().orElse(0);
    }

    private static double pior(List<Double> l, double q) {
        double[] a = l.stream().mapToDouble(d -> d).toArray();
        Arrays.sort(a);
        return a.length == 0 ? 0 : a[Math.min(a.length - 1, (int) (a.length * q))];
    }

    private static long lixo() {
        long n = 0;
        for (GarbageCollectorMXBean g : ManagementFactory.getGarbageCollectorMXBeans()) {
            n += Math.max(0, g.getCollectionTime());
        }
        return n;
    }

    // ---------- de fora: o que cada thread está fazendo ----------

    private static void olhar() {
        while (true) {
            try {
                Thread.sleep(2);
            } catch (InterruptedException e) {
                return;
            }
            Trecho t = atual;
            if (t == null) {
                continue;
            }
            Thread a = tela, s = servidor;
            if (a != null) {
                StackTraceElement[] p = a.getStackTrace();
                t.olhadasTela++;
                conta(t.tela, p);
                synchronized (NO_QUADRO) {
                    NO_QUADRO.add(p);
                }
            }
            long desde = tickDesde;
            if (s != null && desde != 0) {
                t.olhadasMundo++;
                StackTraceElement[] p = s.getStackTrace();
                conta(t.mundo, p);
                long preso = (System.nanoTime() - desde) / 1_000_000;
                if (preso > 150 && t.presos.size() < 12 && preso > ultimoPreso * 2) {
                    // o servidor parado num tick só: a pilha inteira, de vez em quando
                    ultimoPreso = preso;
                    StringBuilder b = new StringBuilder("  servidor preso ha " + preso + " ms:");
                    for (int i = 0; i < Math.min(40, p.length); i++) {
                        b.append("\n      ").append(p[i]);
                    }
                    t.presos.add(b.toString());
                }
            } else {
                ultimoPreso = 0;
            }
        }
    }

    // Conta uma vez cada método nosso da pilha.
    private static void conta(Map<String, Integer> m, StackTraceElement[] p) {
        java.util.Set<String> vistos = new java.util.HashSet<>();
        for (StackTraceElement e : p) {
            String c = e.getClassName();
            if (c.startsWith("com.starkinhon.battlegroundsmod") && vistos.size() < 12) {
                vistos.add(c.substring(c.lastIndexOf('.') + 1) + "." + e.getMethodName());
            }
        }
        if (vistos.isEmpty()) {
            for (StackTraceElement e : p) {
                if (e.getClassName().startsWith("net.minecraft") || e.getClassName().startsWith("com.mojang")) {
                    vistos.add("(jogo) " + e.getClassName().substring(e.getClassName().lastIndexOf('.') + 1) + "." + e.getMethodName());
                    break;
                }
            }
        }
        vistos.forEach(v -> m.merge(v, 1, Integer::sum));
    }

    private static String resumo(StackTraceElement[] p) {
        StringBuilder b = new StringBuilder();
        int n = 0;
        for (StackTraceElement e : p) {
            String c = e.getClassName();
            boolean nosso = c.startsWith("com.starkinhon.battlegroundsmod");
            if (n < 2 || nosso && n < 7) {
                b.append(n++ == 0 ? "" : " < ").append(c.substring(c.lastIndexOf('.') + 1)).append('.').append(e.getMethodName()).append(':').append(e.getLineNumber());
            }
        }
        return b.toString();
    }

    // ---------- de dentro: quadro, placa e tick ----------

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void antes(RenderFrameEvent.Pre event) {
        LuzTempo.quadro();
        Trecho t = atual;
        long agora = System.nanoTime();
        if (t != null && ultimo != 0) {
            double ms = (agora - ultimo) / 1e6;
            t.quadros.add(ms);
            synchronized (NO_QUADRO) {
                if (ms > ENGASGO && !NO_QUADRO.isEmpty()) {
                    Map<String, Integer> q = new HashMap<>();
                    for (StackTraceElement[] p : NO_QUADRO) {
                        conta(t.engasgo, p);
                        q.merge(resumo(p), 1, Integer::sum);
                    }
                    if (t.piores.size() < 25) {
                        StringBuilder b = new StringBuilder(String.format(Locale.ROOT, "  engasgo de %.0f ms aos %.2f s:", ms, (agora - t.inicio) / 1e9));
                        q.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(3).forEach(e -> b.append("\n    ").append(e.getValue()).append("x ").append(e.getKey()));
                        t.piores.add(b.toString());
                    }
                }
                NO_QUADRO.clear();
            }
        }
        ultimo = agora;
        if (t == null) {
            return;
        }
        if (GL.getCapabilities().GL_ARB_timer_query || GL.getCapabilities().OpenGL33) {
            if (consultas == null) {
                consultas = new int[CONSULTAS * 2];
                GL15.glGenQueries(consultas);
            }
            while (!ESPERANDO.isEmpty() && GL15.glGetQueryObjecti(ESPERANDO.peek()[1], GL15.GL_QUERY_RESULT_AVAILABLE) != 0) {
                int[] q = ESPERANDO.poll();
                t.placa.add((GL33.glGetQueryObjecti64(q[1], GL15.GL_QUERY_RESULT) - GL33.glGetQueryObjecti64(q[0], GL15.GL_QUERY_RESULT)) / 1e6);
            }
            if (ESPERANDO.size() < CONSULTAS) {
                GL33.glQueryCounter(consultas[proxima * 2], GL33.GL_TIMESTAMP);
                aberta = true;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void depois(RenderFrameEvent.Post event) {
        if (aberta) {
            aberta = false;
            GL33.glQueryCounter(consultas[proxima * 2 + 1], GL33.GL_TIMESTAMP);
            ESPERANDO.add(new int[] {consultas[proxima * 2], consultas[proxima * 2 + 1]});
            proxima = (proxima + 1) % CONSULTAS;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tickAntes(ServerTickEvent.Pre event) {
        servidor = Thread.currentThread();
        tickDesde = System.nanoTime();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tickDepois(ServerTickEvent.Post event) {
        long d = tickDesde;
        tickDesde = 0;
        Trecho t = atual;
        if (t != null && d != 0) {
            double ms = (System.nanoTime() - d) / 1e6;
            Minecraft.getInstance().execute(() -> t.servidor.add(ms));
        }
    }
}
