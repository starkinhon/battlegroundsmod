// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.IntConsumer;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GLCapabilities;
import org.lwjgl.opengl.KHRParallelShaderCompile;

import net.minecraft.client.Minecraft;

// Shaders are built here, away from the render thread. The first time the game opens after an update the card has to build every
// one of them again, about 50 ms each, and it only did it when asked for the result: the first fights ran at 11 to 19 FPS while
// the render thread waited (Stark 2026-12-31). Each thread here has an invisible window of its own that shares its programs with
// the game's. An attack that needs a shader nobody has begun builds it at once, so nothing is ever drawn without its own.
// Where such a window can't be made, the render thread builds them as before.
public final class Forno {
    private static final LinkedBlockingQueue<Pedido> FILA = new LinkedBlockingQueue<>();
    private static final List<Thread> FIOS = new ArrayList<>();
    private static final List<Long> JANELAS = new ArrayList<>();
    private static boolean aberto;
    private static long marca;
    private static volatile boolean fim;

    private Forno() {
    }

    // One program, asked for.
    public static final class Pedido {
        private final String vert, frag;
        private final IntConsumer antes;
        private final AtomicBoolean dono = new AtomicBoolean(), apagado = new AtomicBoolean();
        private final CountDownLatch feito = new CountDownLatch(1);
        private volatile int id;
        private volatile String erro;
        private volatile boolean largado;
        // built by the render thread itself: the card was not asked how it went yet
        private boolean aqui;

        private Pedido(String vert, String frag, IntConsumer antes) {
            this.vert = vert;
            this.frag = frag;
            this.antes = antes;
        }

        // Whether taking it now would not wait.
        public boolean pronto() {
            return aqui ? !aoLado() || GL20.glGetProgrami(id, KHRParallelShaderCompile.GL_COMPLETION_STATUS_KHR) != GL11.GL_FALSE : feito.getCount() == 0;
        }

        // The program, waiting for it if it must. Render thread only.
        public int pega() {
            if (dono.compareAndSet(false, true)) {
                FILA.remove(this);
                monta(this);
                aqui = true;
            }
            if (aqui) {
                confere(this);
                aqui = false;
            }
            boolean parou = false;
            while (true) {
                try {
                    feito.await();
                    break;
                } catch (InterruptedException e) {
                    parou = true;
                }
            }
            if (parou) {
                Thread.currentThread().interrupt();
            }
            if (erro != null) {
                throw new IllegalStateException(erro);
            }
            return id;
        }

        // Nobody wants it any more.
        public void larga() {
            largado = true;
            if (dono.compareAndSet(false, true)) {
                FILA.remove(this);
            } else if (aqui || feito.getCount() == 0) {
                apaga();
            }
        }

        private void apaga() {
            if (id != 0 && apagado.compareAndSet(false, true)) {
                GL20.glDeleteProgram(id);
            }
        }
    }

    // What was asked for so far, in a number, whatever the order.
    static String marca() {
        return Long.toHexString(marca);
    }

    // antes: what has to be said to the program before it is linked (the places of its attributes).
    public static Pedido pede(String vert, String frag, IntConsumer antes) {
        Pedido p = new Pedido(vert, frag, antes);
        marca += (long) vert.hashCode() * 31 + frag.hashCode() * 0x9E3779B97F4A7C15L + frag.length();
        if (abre()) {
            FILA.add(p);
        } else {
            p.dono.set(true);
            monta(p);
            p.aqui = true;
        }
        return p;
    }

    private static void monta(Pedido p) {
        int v = compila(GL20.GL_VERTEX_SHADER, p.vert), f = compila(GL20.GL_FRAGMENT_SHADER, p.frag), id = GL20.glCreateProgram();
        GL20.glAttachShader(id, v);
        GL20.glAttachShader(id, f);
        p.antes.accept(id);
        GL20.glLinkProgram(id);
        p.id = id;
    }

    // This is the question that waits for the card.
    private static void confere(Pedido p) {
        int id = p.id;
        boolean bom = GL20.glGetProgrami(id, GL20.GL_LINK_STATUS) != 0;
        int[] n = new int[1], s = new int[2];
        GL20.glGetAttachedShaders(id, n, s);
        StringBuilder log = bom ? null : new StringBuilder(GL20.glGetProgramInfoLog(id));
        for (int i = 0; i < n[0]; i++) {
            if (!bom) {
                log.append('\n').append(GL20.glGetShaderInfoLog(s[i]));
            }
            GL20.glDetachShader(id, s[i]);
            GL20.glDeleteShader(s[i]);
        }
        if (!bom) {
            GL20.glDeleteProgram(id);
            p.id = 0;
            p.erro = log.toString();
        }
        p.feito.countDown();
    }

    private static int compila(int tipo, String texto) {
        int id = GL20.glCreateShader(tipo);
        GL20.glShaderSource(id, texto);
        GL20.glCompileShader(id);
        return id;
    }

    private static boolean aoLado() {
        GLCapabilities c = GL.getCapabilities();
        return c.GL_KHR_parallel_shader_compile || c.GL_ARB_parallel_shader_compile;
    }

    // ---------- the threads ----------

    // Windows can only be made by the render thread. The first request comes with the loading screen up.
    private static boolean abre() {
        if (aberto || fim) {
            return !FIOS.isEmpty() && !fim;
        }
        aberto = true;
        if (Minecraft.ON_OSX) {
            return false;
        }
        long jogo = Minecraft.getInstance().getWindow().getWindow();
        // most of the processor stays for the game
        int quantos = Math.max(1, Math.min(3, Runtime.getRuntime().availableProcessors() / 4));
        try {
            GLFW.glfwDefaultWindowHints();
            for (int igual : new int[] {GLFW.GLFW_CLIENT_API, GLFW.GLFW_CONTEXT_VERSION_MAJOR, GLFW.GLFW_CONTEXT_VERSION_MINOR, GLFW.GLFW_OPENGL_PROFILE,
                    GLFW.GLFW_OPENGL_FORWARD_COMPAT, GLFW.GLFW_CONTEXT_NO_ERROR, GLFW.GLFW_CONTEXT_CREATION_API}) {
                GLFW.glfwWindowHint(igual, GLFW.glfwGetWindowAttrib(jogo, igual));
            }
            GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, GLFW.GLFW_FALSE);
            GLFW.glfwWindowHint(GLFW.GLFW_FOCUSED, GLFW.GLFW_FALSE);
            for (int i = 0; i < quantos; i++) {
                long janela = GLFW.glfwCreateWindow(1, 1, "Souls", 0, jogo);
                if (janela == 0) {
                    break;
                }
                JANELAS.add(janela);
                Thread t = new Thread(() -> trabalha(janela), "Souls shaders " + (i + 1));
                t.setDaemon(true);
                t.setPriority(Thread.MIN_PRIORITY + 1);
                FIOS.add(t);
            }
        } catch (RuntimeException e) {
            BattlegroundsMod.LOGGER.warn("No window to build the shaders on", e);
        } finally {
            GLFW.glfwDefaultWindowHints();
        }
        FIOS.forEach(Thread::start);
        BattlegroundsMod.LOGGER.info("Shaders are built on {} threads of their own", FIOS.size());
        return !FIOS.isEmpty();
    }

    private static void trabalha(long janela) {
        boolean minha = false;
        try {
            while (!fim) {
                Pedido p = FILA.poll(1, TimeUnit.SECONDS);
                if (p == null) {
                    // nothing to do: the context is let go, so that the game can close without waiting
                    if (minha) {
                        GLFW.glfwMakeContextCurrent(0);
                        GL.setCapabilities(null);
                        minha = false;
                    }
                    continue;
                }
                if (!p.dono.compareAndSet(false, true)) {
                    continue;
                }
                try {
                    if (!minha) {
                        GLFW.glfwMakeContextCurrent(janela);
                        GL.createCapabilities();
                        minha = true;
                    }
                    monta(p);
                    // (the game only sees it whole after this)
                    int id = p.id;
                    GL20.glGetProgrami(id, GL20.GL_LINK_STATUS);
                    GL11.glFinish();
                    confere(p);
                    if (p.largado) {
                        p.apaga();
                    }
                } catch (RuntimeException | LinkageError e) {
                    p.erro = String.valueOf(e);
                    p.feito.countDown();
                }
            }
        } catch (InterruptedException e) {
            // the game is closing
        } finally {
            if (minha) {
                GLFW.glfwMakeContextCurrent(0);
                GL.setCapabilities(null);
            }
        }
    }

    // The game is closing: no context may be in use by another thread when its windows go.
    public static void fecha() {
        fim = true;
        FILA.clear();
        long ate = System.nanoTime() + 3_000_000_000L;
        boolean todos = true;
        for (Thread t : FIOS) {
            try {
                t.join(Math.max(1, (ate - System.nanoTime()) / 1_000_000));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            todos &= !t.isAlive();
        }
        if (todos) {
            JANELAS.forEach(GLFW::glfwDestroyWindow);
        }
        JANELAS.clear();
        FIOS.clear();
    }
}
