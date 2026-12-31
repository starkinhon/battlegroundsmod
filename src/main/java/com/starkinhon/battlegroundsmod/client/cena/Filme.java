// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.cena;

import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.ARBInstancedArrays;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL33;
import org.lwjgl.system.MemoryUtil;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.cena.FilmeDados.Atr;
import com.starkinhon.battlegroundsmod.client.cena.FilmeDados.Corrente;
import com.starkinhon.battlegroundsmod.client.cena.FilmeDados.Geo;
import com.starkinhon.battlegroundsmod.client.cena.FilmeDados.Mat;
import com.starkinhon.battlegroundsmod.client.cena.FilmeDados.No;
import com.starkinhon.battlegroundsmod.client.cena.FilmeDados.Tex;
import com.starkinhon.battlegroundsmod.client.cena.FilmeDados.Trilha;
import com.starkinhon.battlegroundsmod.client.cena.FilmeDados.Uni;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

// Plays a cutscene of the Gauntlet over the whole window (motor.js, the studio of the approved pages, on the game's own card):
// the shadows of the sun, the world, the dust at half size, the glow and the lens. It has a world of its own, so what it
// destroys is only in it. Nothing of the game's graphics state is left changed.
public final class Filme {
    private static final int SOMBRA = 4096, SOMBRA_GENTE = 1024, NIVEIS = 5;
    private static final Map<String, Integer> LUGAR = Map.ofEntries(Map.entry("position", 0), Map.entry("normal", 1), Map.entry("uv", 2), Map.entry("aUv", 3), Map.entry("aN", 4),
            Map.entry("aAo", 5), Map.entry("aCor", 6), Map.entry("aQ", 7), Map.entry("instanceMatrix", 8), Map.entry("aA", 12), Map.entry("aB", 13), Map.entry("aC", 14),
            Map.entry("aR", 3), Map.entry("cor", 3), Map.entry("aG", 4));
    private static final String TRES = "uniform mat4 modelMatrix,modelViewMatrix,projectionMatrix,viewMatrix; uniform mat3 normalMatrix; uniform vec3 cameraPosition;\nin vec3 position; in vec3 normal; in vec2 uv;\n";

    private record U(String nome, int onde, int tipo, int tam) {
    }

    private record Prog(int id, List<U> u) {
    }

    private record Placa(int vao, int vbo, int ebo, int n, float[] raio) {
    }

    // One picture to draw on: its frame, its colours, its depth.
    private static final class Quadro {
        int fbo, cor, fundo, w, h;
        boolean textura;
    }

    private final String id;
    private final CompletableFuture<FilmeDados> lendo;
    private FilmeDados d;
    private boolean pronto, falhou, morto;
    private int subiuGeo, subiuTex, subiuProg;
    private final Map<Integer, String[]> peles = new HashMap<>();

    private int[] texturas;
    private Placa[] placas;
    private Prog[] programas;
    private Prog pSombra, pSombraN, pDesce, pSobe, pFim;
    private final Map<String, Prog> feitos = new HashMap<>();
    private final Map<Integer, Integer> trocaPele = new HashMap<>();
    private final Map<Integer, Integer> trocaGeo = new HashMap<>();
    private final List<Placa> extras = new ArrayList<>();
    private final List<Integer> soltas = new ArrayList<>();
    private int indices, vboInst, triVao, triVbo;
    private int[] estados;
    private Quadro s1, s2, ms, cena, po;
    private final Quadro[] de = new Quadro[NIVEIS], so = new Quadro[NIVEIS];
    private float escala = 1, media = 16;
    private int quadros;
    private long antes;

    private final Vector3f olho = new Vector3f();
    private final Matrix4f vista = new Matrix4f(), lente = new Matrix4f(), m1 = new Matrix4f(), m2 = new Matrix4f(), tmp = new Matrix4f();
    private final float[] n16 = new float[16], n9 = new float[9];
    private int amostra, sombraDe = -1, carimbo;
    private float entre;
    private final Map<String, float[]> meus = new HashMap<>();
    private final Map<String, Integer> minhas = new HashMap<>();
    private FloatBuffer inst;
    private int noise;

    private Filme(String id) {
        this.id = id;
        lendo = CompletableFuture.supplyAsync(() -> {
            try {
                return new FilmeDados(id);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }, Util.ioPool());
    }

    public static Filme abre(String id) {
        return new Filme(id);
    }

    public String id() {
        return id;
    }

    public boolean falhou() {
        return falhou;
    }

    public boolean pronto() {
        return pronto;
    }

    public float fim() {
        return d == null ? 0 : d.fim;
    }

    // Who plays the hero of that name in the film: {the skin, "slim" or ""}. Null: nobody, they are not in it.
    // gente: the order the people come in the film.
    public void elenco(int gente, String[] pele) {
        peles.put(gente, pele);
    }

    // The people of the film, in order.
    public List<String> gente() {
        List<String> l = new ArrayList<>();
        if (d != null) {
            for (No n : d.nos) {
                if (n.gente != null) {
                    l.add(n.gente);
                }
            }
        }
        return l;
    }

    // A sound of the film: when it starts, how loud, and when it fades (0: by itself).
    public record Som(String nome, float em, float volume, float ate) {
    }

    public List<Som> som() {
        return d == null ? List.of() : d.sons;
    }

    // When each line of text comes and goes.
    public List<float[]> falas() {
        return d == null ? List.of() : d.falas;
    }

    // ---------------------------------------------------------------- getting ready, a little in each frame

    // Whether what was read from the file is here (the people of it can be changed now).
    public boolean lido() {
        return d != null;
    }

    public void prepara(long ns) {
        if (pronto || falhou || morto || !lendo.isDone()) {
            return;
        }
        if (d == null) {
            try {
                d = lendo.join();
            } catch (Exception e) {
                erro("reading", e);
                return;
            }
            texturas = new int[d.texs.size()];
            placas = new Placa[d.geos.size()];
            programas = new Prog[d.mats.size()];
            return;
        }
        long t0 = Util.getNanos();
        try {
            comeca();
            do {
                if (subiuProg < d.mats.size()) {
                    programas[subiuProg] = programa(d.mats.get(subiuProg), inst(subiuProg));
                    subiuProg++;
                } else if (subiuTex < d.texs.size()) {
                    texturas[subiuTex] = textura(d.texs.get(subiuTex));
                    subiuTex++;
                } else if (subiuGeo < d.geos.size()) {
                    placas[subiuGeo] = placa(d.geos.get(subiuGeo));
                    subiuGeo++;
                } else {
                    resto();
                    pronto = true;
                }
            } while (!pronto && Util.getNanos() - t0 < ns);
        } catch (Exception e) {
            erro("getting ready", e);
        } finally {
            termina();
        }
    }

    private void erro(String onde, Exception e) {
        falhou = true;
        BattlegroundsMod.LOGGER.warn("Cutscene {}: {}", id, onde, e);
        apaga();
    }

    private boolean inst(int m) {
        for (No n : d.nos) {
            if (n.m == m && n.n > 0) {
                return true;
            }
        }
        return false;
    }

    private void resto() {
        pSombra = programa("void main(){ gl_Position=projectionMatrix*viewMatrix*modelMatrix*vec4(position,1.); }", "out vec4 o; void main(){ o=vec4(1.); }", true, false, false);
        pSombraN = programa("void main(){ gl_Position=projectionMatrix*viewMatrix*modelMatrix*instanceMatrix*vec4(position,1.); }", "out vec4 o; void main(){ o=vec4(1.); }", true, false, true);
        pDesce = programa(d.telaV, d.desce, true, false, false);
        pSobe = programa(d.telaV, d.sobe, true, false, false);
        pFim = programa(d.telaV, d.ultimoF, true, false, false);
        vboInst = GL15.glGenBuffers();
        triVao = GL30.glGenVertexArrays();
        triVbo = GL15.glGenBuffers();
        GlStateManager._glBindVertexArray(triVao);
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, triVbo);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, new float[] {-1, -1, 0, 3, -1, 0, -1, 3, 0}, GL15.GL_STATIC_DRAW);
        GL20.glVertexAttribPointer(0, 3, GL11.GL_FLOAT, false, 0, 0);
        GL20.glEnableVertexAttribArray(0);
        s1 = sombra(SOMBRA);
        s2 = sombra(SOMBRA_GENTE);
        noise = UltGl.noise();
        elenco();
        d.solta();
    }

    // The heroes who are really in the fight take the places of the ones in the page.
    private void elenco() {
        List<Integer> quem = new ArrayList<>();
        for (int i = 0; i < d.nos.size(); i++) {
            if (d.nos.get(i).gente != null) {
                quem.add(i);
            }
        }
        for (var e : peles.entrySet()) {
            if (e.getKey() >= quem.size()) {
                continue;
            }
            int dono = quem.get(e.getKey());
            String[] p = e.getValue();
            if (p == null) {
                d.nos.get(dono).nunca = true;
                continue;
            }
            int t = pele(p[0]);
            if (t == 0) {
                continue;
            }
            int w = p[1].isEmpty() ? 4 : 3;
            int[] vez = new int[6];
            for (int i = 0; i < d.nos.size(); i++) {
                No n = d.nos.get(i);
                if (n.dono != dono || n.parte < 0 || n.parte > 5 || n.g < 0 || vez[n.parte] > 1) {
                    continue;
                }
                int fora = vez[n.parte]++;
                trocaPele.put(i, t);
                if (n.parte == 2 || n.parte == 3) {
                    trocaGeo.put(i, extras.size());
                    extras.add(n.parte == 2 ? braco(1 - w, w, 40, fora == 0 ? 16 : 32, fora * .25f) : braco(-1, w, fora == 0 ? 32 : 48, 48, fora * .25f));
                }
            }
        }
    }

    private int pele(String onde) {
        try (var in = Minecraft.getInstance().getResourceManager().open(ResourceLocation.parse(onde)); NativeImage im = NativeImage.read(in)) {
            Tex t = new Tex();
            t.w = im.getWidth();
            t.h = im.getHeight();
            t.dados = MemoryUtil.memAlloc(t.w * t.h * 4);
            for (int y = t.h - 1; y >= 0; y--) {
                for (int x = 0; x < t.w; x++) {
                    int c = im.getPixelRGBA(x, y);
                    t.dados.put((byte) c).put((byte) (c >> 8)).put((byte) (c >> 16)).put((byte) (c >> 24));
                }
            }
            t.dados.flip();
            int id = imagem(t);
            MemoryUtil.memFree(t.dados);
            soltas.add(id);
            return id;
        } catch (Exception e) {
            BattlegroundsMod.LOGGER.warn("Cutscene {}: no skin {}", this.id, onde, e);
            return 0;
        }
    }

    // An arm of the page's people (cena.js caixa), as wide as this skin wants it.
    private Placa braco(int x, int w, int u, int v, float g) {
        int h = 12, p = 4;
        float x0 = x - g, x1 = x + w + g, y0 = -2 - g, y1 = -2 + h + g, z0 = -2 - g, z1 = 2 + g;
        float[][][] c = {{{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}}, {{x1, y0, z1}, {x0, y0, z1}, {x0, y1, z1}, {x1, y1, z1}}, {{x0, y0, z1}, {x0, y0, z0}, {x0, y1, z0}, {x0, y1, z1}},
                {{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z1}, {x1, y1, z0}}, {{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}}, {{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}}};
        float[][] uv = {{u + p, v + p, u + p + w, v + p + h}, {u + 2 * p + w, v + p, u + 2 * p + 2 * w, v + p + h}, {u, v + p, u + p, v + p + h}, {u + p + w, v + p, u + 2 * p + w, v + p + h},
                {u + p, v, u + p + w, v + p}, {u + p + w, v + p, u + p + 2 * w, v}};
        float[][] nn = {{0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}, {0, -1, 0}, {0, 1, 0}};
        Geo q = new Geo();
        ByteBuffer b = MemoryUtil.memAlloc(24 * 32);
        for (int f = 0; f < 6; f++) {
            for (int k = 0; k < 4; k++) {
                float[] a = c[f][k];
                b.putFloat(a[0]).putFloat(-a[1]).putFloat(-a[2]);
            }
        }
        for (int f = 0; f < 6; f++) {
            for (int k = 0; k < 4; k++) {
                b.putFloat(nn[f][0]).putFloat(-nn[f][1]).putFloat(-nn[f][2]);
            }
        }
        for (int f = 0; f < 6; f++) {
            for (int k = 0; k < 4; k++) {
                b.putFloat(uv[f][k == 0 || k == 3 ? 0 : 2] / 64).putFloat(1 - uv[f][k < 2 ? 1 : 3] / 64);
            }
        }
        b.flip();
        q.dados = b;
        String[] nomes = {"position", "normal", "uv"};
        for (int i = 0; i < 3; i++) {
            Atr t = new Atr();
            t.nome = nomes[i];
            t.tipo = GL11.GL_FLOAT;
            t.size = i == 2 ? 2 : 3;
            t.off = i * 288;
            q.atr.add(t);
        }
        q.n = 36;
        q.indices = MemoryUtil.memAlloc(144);
        for (int f = 0; f < 6; f++) {
            for (int k : new int[] {0, 1, 2, 0, 2, 3}) {
                q.indices.putInt(f * 4 + k);
            }
        }
        q.indices.flip();
        Placa r = placa(q);
        MemoryUtil.memFree(q.dados);
        MemoryUtil.memFree(q.indices);
        return r;
    }

    // ---- shaders

    private Prog programa(Mat m, boolean inst) {
        return programa(d.shaders.get(m.v), d.shaders.get(m.f), m.g3, m.cru, inst);
    }

    private static String limpo(String s) {
        return s.replaceAll("precision\\s+(highp|mediump|lowp)\\s+\\w+\\s*;", "").replaceAll("\\b(highp|mediump|lowp)\\b", "");
    }

    private Prog programa(String v, String f, boolean g3, boolean cru, boolean inst) {
        String chave = v.hashCode() + "|" + v.length() + "|" + f.hashCode() + "|" + f.length() + inst;
        Prog ja = feitos.get(chave);
        if (ja != null) {
            return ja;
        }
        String topo = GL.getCapabilities().OpenGL33 ? "#version 330 core\n" : "#version 150\n";
        String cv = topo + "#define varying out\n#define attribute in\n#define texture2D texture\n" + (cru ? "" : TRES + (inst ? "in mat4 instanceMatrix;\n" : ""));
        String cf = topo + "#define varying in\n#define texture2D texture\n" + (g3 ? "" : "out vec4 pc_fragColor;\n#define gl_FragColor pc_fragColor\n")
                + (cru ? "" : "uniform mat4 viewMatrix; uniform vec3 cameraPosition;\n");
        int a = compila(GL20.GL_VERTEX_SHADER, cv + limpo(v)), b = compila(GL20.GL_FRAGMENT_SHADER, cf + limpo(f)), p = GL20.glCreateProgram();
        GL20.glAttachShader(p, a);
        GL20.glAttachShader(p, b);
        LUGAR.forEach((n, i) -> {
            if (v.contains(n)|| i < 3 || n.equals("instanceMatrix")) {
                GL20.glBindAttribLocation(p, i, n);
            }
        });
        GL20.glLinkProgram(p);
        GL20.glDeleteShader(a);
        GL20.glDeleteShader(b);
        if (GL20.glGetProgrami(p, GL20.GL_LINK_STATUS) == 0) {
            String log = GL20.glGetProgramInfoLog(p);
            GL20.glDeleteProgram(p);
            throw new IllegalStateException("link: " + log);
        }
        List<U> l = new ArrayList<>();
        try (var pilha = org.lwjgl.system.MemoryStack.stackPush()) {
            IntBuffer tam = pilha.mallocInt(1), tipo = pilha.mallocInt(1);
            for (int i = 0, n = GL20.glGetProgrami(p, GL20.GL_ACTIVE_UNIFORMS); i < n; i++) {
                String nome = GL20.glGetActiveUniform(p, i, tam, tipo);
                int onde = GL20.glGetUniformLocation(p, nome);
                if (onde >= 0) {
                    l.add(new U(nome.endsWith("[0]") ? nome.substring(0, nome.length() - 3) : nome, onde, tipo.get(0), tam.get(0)));
                }
            }
        }
        Prog r = new Prog(p, l);
        feitos.put(chave, r);
        return r;
    }

    private static int compila(int tipo, String s) {
        int i = GL20.glCreateShader(tipo);
        GL20.glShaderSource(i, s);
        GL20.glCompileShader(i);
        if (GL20.glGetShaderi(i, GL20.GL_COMPILE_STATUS) == 0) {
            String log = GL20.glGetShaderInfoLog(i);
            GL20.glDeleteShader(i);
            throw new IllegalStateException("shader: " + log);
        }
        return i;
    }

    // ---- pictures

    private int textura(Tex t) {
        return switch (t.tipo) {
            case "motor", "ruido" -> 0;
            case "azulejos" -> {
                int id = GL11.glGenTextures();
                GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, id);
                aperta();
                GL12.glTexImage3D(GL30.GL_TEXTURE_2D_ARRAY, 0, GL11.GL_RGBA8, 16, 16, t.h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, t.dados);
                GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
                GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST_MIPMAP_LINEAR);
                GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
                GL11.glTexParameteri(GL30.GL_TEXTURE_2D_ARRAY, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
                if (GL.getCapabilities().GL_EXT_texture_filter_anisotropic) {
                    GL11.glTexParameterf(GL30.GL_TEXTURE_2D_ARRAY, 0x84FE, 4);
                }
                GL30.glGenerateMipmap(GL30.GL_TEXTURE_2D_ARRAY);
                GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, 0);
                yield id;
            }
            case "alt" -> {
                int id = GL11.glGenTextures();
                GlStateManager._bindTexture(id);
                aperta();
                GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_R32F, t.w, t.h, 0, GL11.GL_RED, GL11.GL_FLOAT, t.dados);
                filtro(false);
                yield id;
            }
            default -> imagem(t);
        };
    }

    private static int imagem(Tex t) {
        int id = GL11.glGenTextures();
        GlStateManager._bindTexture(id);
        aperta();
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, t.w, t.h, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, t.dados);
        filtro(t.lisa);
        return id;
    }

    private static void aperta() {
        for (int p : new int[] {GL11.GL_UNPACK_ROW_LENGTH, GL11.GL_UNPACK_SKIP_PIXELS, GL11.GL_UNPACK_SKIP_ROWS, GL12.GL_UNPACK_SKIP_IMAGES, GL12.GL_UNPACK_IMAGE_HEIGHT}) {
            GlStateManager._pixelStore(p, 0);
        }
        GlStateManager._pixelStore(GL11.GL_UNPACK_ALIGNMENT, 4);
    }

    private static void filtro(boolean lisa) {
        int f = lisa ? GL11.GL_LINEAR : GL11.GL_NEAREST;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, f);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, f);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_MAX_LEVEL, 0);
    }

    // ---- meshes

    private Placa placa(Geo g) {
        int vao = GL30.glGenVertexArrays(), vbo = GL15.glGenBuffers(), ebo = 0;
        GlStateManager._glBindVertexArray(vao);
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, g.dados, GL15.GL_STATIC_DRAW);
        if (g.quads > 0) {
            GL20.glVertexAttribPointer(0, 3, GL11.GL_SHORT, false, 16, 0);
            GL20.glVertexAttribPointer(3, 3, GL11.GL_UNSIGNED_BYTE, false, 16, 8);
            GL20.glVertexAttribPointer(5, 1, GL11.GL_UNSIGNED_BYTE, true, 16, 11);
            GL20.glVertexAttribPointer(4, 3, GL11.GL_BYTE, false, 16, 12);
            for (int i : new int[] {0, 3, 4, 5}) {
                GL20.glEnableVertexAttribArray(i);
            }
            if (indices == 0) {
                int most = 0;
                for (Geo q : d.geos) {
                    most = Math.max(most, q.quads);
                }
                IntBuffer b = MemoryUtil.memAllocInt(most * 6);
                for (int i = 0; i < most; i++) {
                    int k = i * 4;
                    b.put(k).put(k + 1).put(k + 2).put(k).put(k + 2).put(k + 3);
                }
                b.flip();
                indices = GL15.glGenBuffers();
                GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, indices);
                GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, b, GL15.GL_STATIC_DRAW);
                MemoryUtil.memFree(b);
            } else {
                GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, indices);
            }
            return new Placa(vao, vbo, 0, g.quads * 6, g.raio);
        }
        for (Atr t : g.atr) {
            Integer i = LUGAR.get(t.nome);
            if (i == null) {
                throw new IllegalStateException("attribute " + t.nome);
            }
            GL20.glVertexAttribPointer(i, t.size, t.tipo, t.normal, 0, t.off);
            GL20.glEnableVertexAttribArray(i);
            if (t.um) {
                divisor(i);
            }
        }
        if (g.indices != null) {
            ebo = GL15.glGenBuffers();
            GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, ebo);
            GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, g.indices, GL15.GL_STATIC_DRAW);
        }
        return new Placa(vao, vbo, ebo, g.n, null);
    }

    private static void divisor(int i) {
        if (GL.getCapabilities().OpenGL33) {
            GL33.glVertexAttribDivisor(i, 1);
        } else {
            ARBInstancedArrays.glVertexAttribDivisorARB(i, 1);
        }
    }

    // ---- what it draws on

    private static Quadro sombra(int n) {
        Quadro q = new Quadro();
        q.w = q.h = n;
        q.fbo = GL30.glGenFramebuffers();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, q.fbo);
        q.fundo = fundo(n, n);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, q.fundo, 0);
        GL11.glDrawBuffer(GL11.GL_NONE);
        GL11.glReadBuffer(GL11.GL_NONE);
        q.textura = true;
        confere();
        return q;
    }

    private static int fundo(int w, int h) {
        int t = GL11.glGenTextures();
        GlStateManager._bindTexture(t);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL14.GL_DEPTH_COMPONENT24, w, h, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_UNSIGNED_INT, (ByteBuffer) null);
        filtro(false);
        return t;
    }

    private static Quadro tela(int w, int h, boolean fundo) {
        Quadro q = new Quadro();
        q.w = w;
        q.h = h;
        q.textura = true;
        q.fbo = GL30.glGenFramebuffers();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, q.fbo);
        q.cor = GL11.glGenTextures();
        GlStateManager._bindTexture(q.cor);
        GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA16F, w, h, 0, GL11.GL_RGBA, GL11.GL_FLOAT, (ByteBuffer) null);
        filtro(true);
        GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D, q.cor, 0);
        if (fundo) {
            q.fundo = fundo(w, h);
            GL30.glFramebufferTexture2D(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, q.fundo, 0);
        }
        confere();
        return q;
    }

    private static Quadro lisa(int w, int h) {
        Quadro q = new Quadro();
        q.w = w;
        q.h = h;
        int n = Math.min(4, GL11.glGetInteger(GL30.GL_MAX_SAMPLES));
        q.fbo = GL30.glGenFramebuffers();
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, q.fbo);
        q.cor = GL30.glGenRenderbuffers();
        GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, q.cor);
        GL30.glRenderbufferStorageMultisample(GL30.GL_RENDERBUFFER, n, GL30.GL_RGBA16F, w, h);
        GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0, GL30.GL_RENDERBUFFER, q.cor);
        q.fundo = GL30.glGenRenderbuffers();
        GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, q.fundo);
        GL30.glRenderbufferStorageMultisample(GL30.GL_RENDERBUFFER, n, GL14.GL_DEPTH_COMPONENT24, w, h);
        GL30.glFramebufferRenderbuffer(GL30.GL_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL30.GL_RENDERBUFFER, q.fundo);
        GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, 0);
        confere();
        return q;
    }

    private static void confere() {
        int s = GL30.glCheckFramebufferStatus(GL30.GL_FRAMEBUFFER);
        if (s != GL30.GL_FRAMEBUFFER_COMPLETE) {
            throw new IllegalStateException("framebuffer " + s);
        }
    }

    private static void apaga(Quadro q) {
        if (q == null) {
            return;
        }
        GL30.glDeleteFramebuffers(q.fbo);
        if (q.textura) {
            GlStateManager._deleteTexture(q.cor);
            GlStateManager._deleteTexture(q.fundo);
        } else {
            GL30.glDeleteRenderbuffers(q.cor);
            GL30.glDeleteRenderbuffers(q.fundo);
        }
    }

    private void telas(int w, int h) {
        w = Math.max(16, Math.round(w * escala));
        h = Math.max(16, Math.round(h * escala));
        if (cena != null && cena.w == w && cena.h == h) {
            return;
        }
        apagaTelas();
        ms = lisa(w, h);
        cena = tela(w, h, true);
        po = tela(w / 2, h / 2, false);
        for (int i = 0; i < NIVEIS; i++) {
            de[i] = tela(Math.max(2, w >> i + 1), Math.max(2, h >> i + 1), false);
            so[i] = tela(Math.max(2, w >> i + 1), Math.max(2, h >> i + 1), false);
        }
    }

    private void apagaTelas() {
        apaga(ms);
        apaga(cena);
        apaga(po);
        for (int i = 0; i < NIVEIS; i++) {
            apaga(de[i]);
            apaga(so[i]);
            de[i] = so[i] = null;
        }
        ms = cena = po = null;
    }

    // Gives the card back everything it holds.
    public void apaga() {
        if (morto) {
            return;
        }
        morto = true;
        if (d == null) {
            lendo.whenComplete((q, e) -> {
                if (q != null) {
                    q.solta();
                }
            });
            return;
        }
        d.solta();
        apagaTelas();
        apaga(s1);
        apaga(s2);
        feitos.values().forEach(p -> GL20.glDeleteProgram(p.id()));
        for (int t : texturas) {
            if (t != 0) {
                GlStateManager._deleteTexture(t);
            }
        }
        soltas.forEach(GlStateManager::_deleteTexture);
        for (Placa p : placas) {
            some(p);
        }
        extras.forEach(Filme::some);
        GL15.glDeleteBuffers(indices);
        GL15.glDeleteBuffers(vboInst);
        GL15.glDeleteBuffers(triVbo);
        GL30.glDeleteVertexArrays(triVao);
        MemoryUtil.memFree(inst);
        inst = null;
        pronto = false;
    }

    private static void some(Placa p) {
        if (p != null) {
            GL30.glDeleteVertexArrays(p.vao());
            GL15.glDeleteBuffers(p.vbo());
            GL15.glDeleteBuffers(p.ebo());
        }
    }

    // ---------------------------------------------------------------- a frame

    // The whole window, at t seconds of the film. false: something went wrong, there is no film.
    public boolean pinta(float t) {
        if (!pronto || falhou) {
            return false;
        }
        long agora = Util.getMillis();
        if (antes != 0 && agora - antes < 250) {
            media += (agora - antes - media) * .04f;
            // too much for this card: a smaller picture
            if (++quadros > 60 && media > 27 && escala > .5f) {
                escala *= .8f;
                quadros = 0;
                media = 16;
            }
        }
        antes = agora;
        try {
            comeca();
            quadro(Math.max(0, Math.min(d.fim, t)));
        } catch (Exception e) {
            erro("frame", e);
            return false;
        } finally {
            termina();
        }
        return true;
    }

    private final float[] v4 = new float[4];

    private void quadro(float t) {
        var alvo = Minecraft.getInstance().getMainRenderTarget();
        telas(alvo.width, alvo.height);
        float x = Math.min(t * d.hz, d.n - 1);
        amostra = (int) x;
        entre = amostra + 1 < d.n && Arrays.binarySearch(d.cortes, amostra + 1) < 0 ? x - amostra : 0;
        carimbo++;
        // the camera
        d.camP.le(amostra, entre, v4);
        olho.set(v4[0], v4[1], v4[2]);
        d.camQ.le(amostra, entre, v4);
        vista.rotation(new Quaternionf(v4[0], v4[1], v4[2], v4[3]).normalize().conjugate()).translate(-olho.x, -olho.y, -olho.z);
        d.camF.le(amostra, entre, v4);
        float asp = alvo.width / (float) alvo.height;
        lente.setPerspective((float) Math.toRadians(asp < 1.2f ? Math.min(96, v4[0] * 1.3f) : v4[0]), asp, d.perto, d.longe);
        float a = lente.m22(), b = lente.m32();
        meus.put("uLinZ", new float[] {b / (1 - a), 2 / (1 - a)});
        meus.put("uCam", new float[] {olho.x, olho.y, olho.z});
        meus.put("cameraPosition", meus.get("uCam"));
        meus.put("uIP", lente.invert(tmp).get(new float[16]));
        meus.put("uIV", vista.invert(tmp).get(new float[16]));
        meus.put("uPJ", new float[] {1f / po.w, 1f / po.h});
        move();
        // the sun's shadows: the world's only when it changed, the people's always
        GL11.glFrontFace(GL11.GL_CCW);
        int k = 0;
        for (int s : d.sombra) {
            k = s <= amostra ? s : k;
        }
        if (k != sombraDe) {
            sombraDe = k;
            sombra(s1, d.s1P, d.s1Q, d.s1B, 2, m1);
        }
        d.focoP.le(amostra, entre, v4);
        float[] foco = {v4[0], v4[1], v4[2]};
        d.focoL.le(amostra, entre, v4);
        sombra(s2, foco, d.s2Q, new float[] {-v4[0], v4[0], v4[0], -v4[0], d.s2B[0], d.s2B[1]}, 4, m2);
        meus.put("uM1", m1.get(new float[16]));
        meus.put("uM2", m2.get(new float[16]));
        minhas.put("uS1", s1.fundo);
        minhas.put("uS2", s2.fundo);
        minhas.put("uProf", cena.fundo);

        no(ms);
        limpa(0, 0, 0, 1, true);
        desenha(1);
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, ms.fbo);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, cena.fbo);
        GL30.glBlitFramebuffer(0, 0, ms.w, ms.h, 0, 0, ms.w, ms.h, GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
        no(po);
        limpa(0, 0, 0, 0, false);
        desenha(32);

        // the glow, and the lens
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        GlStateManager._disablePolygonOffset();
        GlStateManager._glBindVertexArray(triVao);
        int f = cena.cor;
        for (int i = 0; i < NIVEIS; i++) {
            Quadro q = i == 0 ? cena : de[i - 1];
            passa(pDesce, de[i], Map.of("uPx", new float[] {1f / q.w, 1f / q.h}, "uLim", new float[] {i == 0 ? d.brilho : 0}, "uAz", new float[] {1}), Map.of("uA", f));
            f = de[i].cor;
        }
        for (int i = NIVEIS - 2; i >= 0; i--) {
            passa(pSobe, so[i], Map.of("uPx", new float[] {1f / de[i + 1].w, 1f / de[i + 1].h}, "uK", new float[] {.82f}),
                    Map.of("uA", i == NIVEIS - 2 ? de[NIVEIS - 1].cor : so[i + 1].cor, "uB", de[i].cor));
        }
        Map<String, float[]> v = new HashMap<>();
        for (var e : d.ultimo.entrySet()) {
            float[] q = new float[e.getValue().k];
            e.getValue().le(amostra, entre, q);
            v.put(e.getKey(), q);
        }
        v.put("uAsp", new float[] {asp});
        v.put("uPx", new float[] {1f / cena.w, 1f / cena.h});
        v.put("uLinZ", meus.get("uLinZ"));
        alvo.bindWrite(true);
        usa(pFim, v, Map.of("uA", cena.cor, "uP", po.cor, "uB", so[0].cor, "uZ", cena.fundo), null, null);
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
    }

    private static void no(Quadro q) {
        GlStateManager._glBindFramebuffer(GL30.GL_FRAMEBUFFER, q.fbo);
        GlStateManager._viewport(0, 0, q.w, q.h);
    }

    private static void limpa(float r, float g, float b, float a, boolean fundo) {
        RenderSystem.depthMask(true);
        RenderSystem.colorMask(true, true, true, true);
        GL11.glClearColor(r, g, b, a);
        GL11.glClearDepth(1);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | (fundo ? GL11.GL_DEPTH_BUFFER_BIT : 0));
    }

    private void passa(Prog p, Quadro q, Map<String, float[]> v, Map<String, Integer> t) {
        no(q);
        usa(p, v, t, null, null);
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);
    }

    // Where everything is now.
    private void move() {
        for (No n : d.nos) {
            No pai = n.pai < 0 ? null : d.nos.get(n.pai);
            int q = 0;
            while (q < n.pisca.length && n.pisca[q] <= amostra) {
                q++;
            }
            n.visto = !n.nunca && q % 2 == 1 && (pai == null || !pai.nunca);
            if (n.nunca) {
                continue;
            }
            n.p.le(amostra, entre, v4);
            float x = v4[0], y = v4[1], z = v4[2];
            n.q.le(amostra, entre, v4);
            Quaternionf r = new Quaternionf(v4[0], v4[1], v4[2], v4[3]).normalize();
            n.s.le(amostra, entre, v4);
            n.onde.translationRotateScale(x, y, z, r.x, r.y, r.z, r.w, v4[0], v4[1], v4[2]);
            if (pai != null) {
                pai.onde.mul(n.onde, n.onde);
            }
        }
    }

    private void sombra(Quadro q, float[] p, float[] g, float[] b, int camada, Matrix4f m) {
        no(q);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        RenderSystem.disableCull();
        GlStateManager._disablePolygonOffset();
        GL11.glClearDepth(1);
        GL11.glClear(GL11.GL_DEPTH_BUFFER_BIT);
        Matrix4f v = new Matrix4f().rotation(new Quaternionf(g[0], g[1], g[2], g[3]).conjugate()).translate(-p[0], -p[1], -p[2]), l = new Matrix4f().setOrtho(b[0], b[1], b[3], b[2], b[4], b[5]);
        for (int i = 0; i < d.nos.size(); i++) {
            No n = d.nos.get(i);
            if (!n.visto || n.g < 0 || (n.camadas & camada) == 0 || n.poeira != null) {
                continue;
            }
            int many = instancias(n);
            if (n.n > 0 && many == 0) {
                continue;
            }
            Placa pl = placa(i, n);
            Map<String, float[]> u = Map.of("modelMatrix", n.onde.get(new float[16]), "viewMatrix", v.get(new float[16]), "projectionMatrix", l.get(new float[16]));
            usa(n.n > 0 ? pSombraN : pSombra, u, Map.of(), null, null);
            chama(pl, n.n > 0 ? many : 0);
        }
        m.set(.5f, 0, 0, 0, 0, .5f, 0, 0, 0, 0, .5f, 0, .5f, .5f, .5f, 1).mul(l).mul(v);
    }

    private Placa placa(int i, No n) {
        Integer x = trocaGeo.get(i);
        return x == null ? placas[n.g] : extras.get(x);
    }

    private record Vez(int i, No n, float z) {
    }

    private void desenha(int camada) {
        List<Vez> l = new ArrayList<>();
        Matrix4f vp = new Matrix4f(lente).mul(vista);
        org.joml.FrustumIntersection fr = new org.joml.FrustumIntersection(vp);
        Vector3f q = new Vector3f();
        for (int i = 0; i < d.nos.size(); i++) {
            No n = d.nos.get(i);
            if (!n.visto || n.g < 0 || (n.camadas & camada) == 0) {
                continue;
            }
            float[] r = placas[n.g].raio();
            if (r != null) {
                n.onde.transformAab(r[0], r[1], r[2], r[3], r[4], r[5], q, MAX);
                if (!fr.testAab(q, MAX)) {
                    continue;
                }
            }
            n.onde.getTranslation(q);
            vp.transformProject(q);
            l.add(new Vez(i, n, q.z));
        }
        l.sort((x, y) -> {
            Mat a = d.mats.get(x.n.m), b = d.mats.get(y.n.m);
            if (a.transparente != b.transparente) {
                return a.transparente ? 1 : -1;
            }
            int o = Integer.compare(x.n.ordem, y.n.ordem);
            if (o == 0) {
                o = a.transparente ? Float.compare(y.z, x.z) : Integer.compare(x.n.m, y.n.m);
            }
            return o != 0 ? o : Integer.compare(x.i, y.i);
        });
        for (Vez x : l) {
            No n = x.n;
            Mat m = d.mats.get(n.m);
            int many = n.poeira != null ? poeira(n) : instancias(n);
            if ((n.n > 0 || n.poeira != null) && many == 0) {
                continue;
            }
            estado(m, n.onde.determinant3x3() < 0);
            n.onde.get(n16);
            vista.mul(n.onde, tmp);
            Map<String, float[]> u = new HashMap<>();
            u.put("modelMatrix", n16);
            u.put("modelViewMatrix", tmp.get(new float[16]));
            u.put("viewMatrix", vista.get(new float[16]));
            u.put("projectionMatrix", lente.get(new float[16]));
            u.put("normalMatrix", tmp.normal(new Matrix3f()).get(n9));
            usa(programas[n.m], u, Map.of(), m, trocaPele.get(x.i));
            chama(placa(x.i, n), n.n > 0 || n.poeira != null ? many : 0);
        }
        GL11.glFrontFace(GL11.GL_CCW);
    }

    private static final Vector3f MAX = new Vector3f();

    private static void estado(Mat m, boolean avesso) {
        boolean mistura = m.transparente || m.mistura != 1;
        if (mistura) {
            RenderSystem.enableBlend();
            switch (m.mistura) {
                case 2 -> GlStateManager._blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
                case 5 -> GlStateManager._blendFunc(GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
                default -> GlStateManager._blendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
            }
        } else {
            RenderSystem.disableBlend();
        }
        if (m.testa) {
            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
        } else {
            RenderSystem.disableDepthTest();
        }
        RenderSystem.depthMask(m.escreve);
        if (m.lado == 2) {
            RenderSystem.disableCull();
        } else {
            RenderSystem.enableCull();
            GL11.glFrontFace(m.lado == 1 != avesso ? GL11.GL_CW : GL11.GL_CCW);
        }
        if (m.puxa != null) {
            GlStateManager._enablePolygonOffset();
            GlStateManager._polygonOffset(m.puxa[0], m.puxa[1]);
        } else {
            GlStateManager._disablePolygonOffset();
        }
    }

    private void chama(Placa p, int many) {
        GlStateManager._glBindVertexArray(p.vao());
        if (many > 0) {
            boolean dust = poeirando;
            GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, vboInst);
            int n = dust ? 3 : 4, de = dust ? 12 : 8;
            for (int i = 0; i < n; i++) {
                GL20.glVertexAttribPointer(de + i, 4, GL11.GL_FLOAT, false, n * 16, i * 16L);
                GL20.glEnableVertexAttribArray(de + i);
                divisor(de + i);
            }
            GL31.glDrawElementsInstanced(GL11.GL_TRIANGLES, p.n(), GL11.GL_UNSIGNED_INT, 0, many);
        } else if (p.ebo() != 0 || p.raio() != null) {
            GL11.glDrawElements(GL11.GL_TRIANGLES, p.n(), GL11.GL_UNSIGNED_INT, 0);
        } else {
            GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, p.n());
        }
    }

    // ---- loose blocks and dust

    private boolean poeirando;

    private FloatBuffer lugar(int n) {
        if (inst == null || inst.capacity() < n) {
            MemoryUtil.memFree(inst);
            inst = MemoryUtil.memAllocFloat(n * 5 / 4);
        }
        inst.clear();
        return inst;
    }

    private void sobe(FloatBuffer b) {
        b.flip();
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, vboInst);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, b, GL15.GL_STREAM_DRAW);
    }

    private int instancias(No n) {
        poeirando = false;
        if (n.n == 0) {
            return 0;
        }
        FloatBuffer o = lugar(n.n * 16);
        if (n.soltas != null) {
            o.put(n.soltas);
            sobe(o);
            return n.n;
        }
        float x = (amostra + entre) / (d.hz / d.hi);
        int i = (int) x, many = 0;
        float f = x - i;
        // a cut in between: they are still where they were before it
        int passo = Math.round(d.hz / d.hi);
        for (int c = i * passo + 1; c <= i * passo + passo; c++) {
            if (Arrays.binarySearch(d.cortes, c) >= 0) {
                f = c <= amostra ? 1 : 0;
            }
        }
        if (n.mt != null) {
            n.mt.vai(i);
            for (int k = 0; k < n.n * 16; k++) {
                o.put(n.mt.antes[k] + (n.mt.depois[k] - n.mt.antes[k]) * f);
            }
            sobe(o);
            return n.n;
        }
        if (n.b == null || i + (f > .5f ? 1 : 0) < n.b0) {
            return 0;
        }
        i -= n.b0;
        if (i < 0) {
            i = 0;
            f = 0;
        }
        n.b.vai(i);
        n.bs.vai(i);
        float[] a = n.b.antes, b = n.b.depois, s = n.bs.antes, z = n.bs.depois;
        Matrix4f m = tmp;
        float[] w = n16;
        for (int k = 0; k < n.n; k++) {
            int p = k * 5, q = k * 3;
            if (s[q] < .006f && s[q + 1] < .006f && f < 1) {
                continue;
            }
            // one that is away or shows up from nowhere doesn't fly over here from there
            float g = z[q] < .006f && z[q + 1] < .006f || Math.abs(b[p] - a[p]) + Math.abs(b[p + 1] - a[p + 1]) + Math.abs(b[p + 2] - a[p + 2]) > 14 ? f < 1 ? 0 : 1 : f;
            float r = a[p + 3] + (b[p + 3] - a[p + 3]) * g;
            m.translation(a[p] + (b[p] - a[p]) * g, a[p + 1] + (b[p + 1] - a[p + 1]) * g, a[p + 2] + (b[p + 2] - a[p + 2]) * g).rotateX(r).rotateY(a[p + 4] + (b[p + 4] - a[p + 4]) * g).rotateZ(r * .7f)
                    .scale(s[q] + (z[q] - s[q]) * g, s[q + 1] + (z[q + 1] - s[q + 1]) * g, s[q + 2] + (z[q + 2] - s[q + 2]) * g);
            m.get(w);
            o.put(w);
            many++;
        }
        sobe(o);
        return many;
    }

    // The clouds of dust that are up now, from the farthest to the nearest.
    private int poeira(No n) {
        float t = (amostra + entre) / d.hz;
        float[] l = n.poeira;
        int m = l.length / 12, many = 0;
        long[] ordem = new long[m];
        for (int i = 0; i < m; i++) {
            int o = i * 12;
            float q = t - l[o + 7];
            if (q < 0 || q > l[o + 8]) {
                continue;
            }
            float e = (1 - (float) Math.exp(-q * l[o + 10])) / l[o + 10], x = l[o] + l[o + 4] * e - olho.x, y = l[o + 1] + l[o + 5] * e - olho.y, z = l[o + 2] + l[o + 6] * e - olho.z;
            ordem[many++] = (long) (Integer.MAX_VALUE - Float.floatToIntBits(x * x + y * y + z * z)) << 32 | i;
        }
        poeirando = true;
        if (many == 0) {
            return 0;
        }
        Arrays.sort(ordem, 0, many);
        FloatBuffer b = lugar(many * 12);
        for (int i = 0; i < many; i++) {
            b.put(l, (int) ordem[i] * 12, 12);
        }
        sobe(b);
        return many;
    }

    // ---- numbers for the shaders

    private void usa(Prog p, Map<String, float[]> v, Map<String, Integer> t, Mat m, Integer pele) {
        GlStateManager._glUseProgram(p.id());
        int un = 0;
        for (U u : p.u()) {
            if (u.tipo() == GL20.GL_SAMPLER_2D || u.tipo() == GL20.GL_SAMPLER_3D || u.tipo() == GL30.GL_SAMPLER_2D_ARRAY) {
                int id = 0;
                Integer x = t.get(u.nome());
                if (x == null) {
                    x = minhas.get(u.nome());
                }
                if (x != null) {
                    id = x;
                } else if (m != null && !u.nome().equals("uN3")) {
                    int k = m.nomes.indexOf(u.nome());
                    int q = k < 0 ? -1 : d.unis.get(m.unis.get(k)).textura;
                    id = pele != null && u.nome().equals("uMap") ? pele : q < 0 ? 0 : texturas[q];
                }
                GL20.glUniform1i(u.onde(), un);
                RenderSystem.activeTexture(GL13.GL_TEXTURE0 + un++);
                if (u.tipo() == GL20.GL_SAMPLER_3D) {
                    GL11.glBindTexture(GL12.GL_TEXTURE_3D, noise);
                } else if (u.tipo() == GL30.GL_SAMPLER_2D_ARRAY) {
                    GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, id);
                } else {
                    GlStateManager._bindTexture(id);
                }
                continue;
            }
            float[] w = v.get(u.nome());
            if (w == null && m != null) {
                w = meus.get(u.nome());
                int k = w == null ? m.nomes.indexOf(u.nome()) : -1;
                if (k >= 0) {
                    w = agora(d.unis.get(m.unis.get(k)));
                }
            }
            if (w != null) {
                manda(u, w);
            }
        }
    }

    private float[] agora(Uni u) {
        if (u.v == null) {
            return null;
        }
        if (u.visto != carimbo) {
            u.visto = carimbo;
            u.v.le(amostra, entre, u.agora);
        }
        return u.agora;
    }

    private static void manda(U u, float[] v) {
        switch (u.tipo()) {
            case GL11.GL_INT, GL20.GL_BOOL -> GL20.glUniform1i(u.onde(), Math.round(v[0]));
            case GL20.GL_FLOAT_VEC2 -> GL20.glUniform2fv(u.onde(), v);
            case GL20.GL_FLOAT_VEC3 -> GL20.glUniform3fv(u.onde(), v);
            case GL20.GL_FLOAT_VEC4 -> GL20.glUniform4fv(u.onde(), v);
            case GL20.GL_FLOAT_MAT3 -> GL20.glUniformMatrix3fv(u.onde(), false, v);
            case GL20.GL_FLOAT_MAT4 -> GL20.glUniformMatrix4fv(u.onde(), false, v);
            default -> GL20.glUniform1fv(u.onde(), v);
        }
    }

    // ---- the game's own state

    private static void comeca() {
        RenderSystem.assertOnRenderThread();
        if (GL.getCapabilities().OpenGL33) {
            // the game leaves its own way of reading pictures on some units
            for (int i = 0; i < 16; i++) {
                GL33.glBindSampler(i, 0);
            }
        }
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private static void termina() {
        GL11.glFrontFace(GL11.GL_CCW);
        GlStateManager._glUseProgram(0);
        GlStateManager._glBindVertexArray(0);
        GlStateManager._glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        for (int i = 15; i >= 0; i--) {
            RenderSystem.activeTexture(GL13.GL_TEXTURE0 + i);
            GL11.glBindTexture(GL12.GL_TEXTURE_3D, 0);
            GL11.glBindTexture(GL30.GL_TEXTURE_2D_ARRAY, 0);
            if (i < 12) {
                GlStateManager._bindTexture(0);
            } else {
                GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
            }
        }
        BufferUploader.invalidate();
        var used = RenderSystem.getShader();
        if (used != null) {
            used.clear();
        }
        GlStateManager._disablePolygonOffset();
        RenderSystem.enableCull();
        RenderSystem.colorMask(true, true, true, true);
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.depthFunc(GL11.GL_LEQUAL);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }
}
