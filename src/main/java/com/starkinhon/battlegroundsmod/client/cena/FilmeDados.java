// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.cena;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.GZIPInputStream;

import org.joml.Matrix4f;
import org.lwjgl.system.MemoryUtil;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

// A cutscene of the Gauntlet as it was recorded from its approved page (tools/cenas/exporta.js): the meshes, the shaders and, 60
// times a second, where each thing is and what each shader is told. Read away from the game's thread; Filme plays it.
final class FilmeDados {
    // Numbers over time: always the same ones, or k of them in each sample.
    static final class Trilha {
        final float[] fixo, v;
        final int k;

        private Trilha(float[] fixo, float[] v, int k) {
            this.fixo = fixo;
            this.v = v;
            this.k = k;
        }

        void le(int i, float f, float[] out) {
            if (fixo != null) {
                System.arraycopy(fixo, 0, out, 0, Math.min(k, out.length));
                return;
            }
            int a = i * k, b = f > 0 ? a + k : a;
            for (int j = 0; j < k; j++) {
                out[j] = v[a + j] + (v[b + j] - v[a + j]) * f;
            }
        }
    }

    // The same for the thousands of loose blocks, unpacked as the film goes: all of it at once would take over 100 MB.
    final class Corrente {
        private final ByteBuffer de;
        private final int ini, k, n;
        private final float passo;
        private final long[] a, c;
        float[] antes, depois;
        private int em = -1;

        private Corrente(JsonObject o, int n) {
            JsonArray q = o.getAsJsonArray("o");
            k = o.get("k").getAsInt();
            this.n = n;
            passo = o.get("s").getAsFloat();
            de = cru.duplicate();
            ini = base + q.get(0).getAsInt();
            a = new long[k];
            c = new long[k];
            antes = new float[k];
            depois = new float[k];
        }

        // antes = sample i, depois = the next one
        void vai(int i) {
            i = Math.max(0, Math.min(n - 1, i));
            if (i < em) {
                em = -1;
            }
            if (em < 0) {
                de.position(ini);
                um(0);
                System.arraycopy(depois, 0, antes, 0, k);
                if (n > 1) {
                    um(1);
                }
                em = 0;
            }
            while (em < i) {
                float[] t = antes;
                antes = depois;
                depois = t;
                em++;
                if (em + 1 < n) {
                    um(em + 1);
                } else {
                    System.arraycopy(antes, 0, depois, 0, k);
                }
            }
        }

        private void um(int i) {
            if (i == 0) {
                java.util.Arrays.fill(a, 0);
                java.util.Arrays.fill(c, 0);
            }
            for (int j = 0; j < k; j++) {
                long q = numero(de) + 2 * a[j] - c[j];
                c[j] = i == 0 ? q : a[j];
                a[j] = q;
                depois[j] = q * passo;
            }
        }
    }

    static final class No {
        int pai, g = -1, m = -1, ordem, camadas, n, b0, bn;
        int[] pisca;
        boolean nunca, visto;
        Trilha p, q, s;
        String gente;
        float[] poeira, soltas;
        Corrente b, bs, mt;
        final Matrix4f onde = new Matrix4f();
        // the person this part belongs to, and which part it is (0 head, 1 body, 2 and 3 arms, 4 and 5 legs)
        int dono = -1, parte = -1;
    }

    static final class Uni {
        String nome;
        int k, textura = -2;
        Trilha v;
        float[] agora;
        int visto = -1;
    }

    static final class Mat {
        int v, f, lado, mistura, de, para;
        boolean g3, cru, transparente, testa, escreve, cor;
        float[] puxa;
        final List<String> nomes = new ArrayList<>();
        final List<Integer> unis = new ArrayList<>();
    }

    static final class Atr {
        String nome;
        int tipo, size, off, len;
        boolean normal, um;
    }

    static final class Geo {
        // the vertices as the card takes them, in memory of its own: freed once they are up there
        ByteBuffer dados, indices;
        int passo, n, quads;
        List<Atr> atr = new ArrayList<>();
        float[] raio;
        // the picture's own arms, to make them again at another width
        int[] braco;
    }

    static final class Tex {
        String tipo = "";
        int w, h;
        boolean lisa, vira;
        ByteBuffer dados;
        String img = "";
    }

    final String id;
    float fim, hz, hi;
    int n;
    int[] cortes, sombra;
    Trilha camP, camQ, camF, focoP, focoL;
    float perto, longe;
    float[] s1P, s1Q, s1B, s2Q, s2B;
    final java.util.Map<String, Trilha> ultimo = new java.util.LinkedHashMap<>();
    String ultimoF, telaV, desce, sobe;
    float brilho = .93f;
    final List<No> nos = new ArrayList<>();
    final List<Uni> unis = new ArrayList<>();
    final List<Mat> mats = new ArrayList<>();
    final List<Geo> geos = new ArrayList<>();
    final List<Tex> texs = new ArrayList<>();
    final List<String> shaders = new ArrayList<>();
    final List<float[]> falas = new ArrayList<>();
    final List<Filme.Som> sons = new ArrayList<>();

    private ByteBuffer cru;
    private int base;

    FilmeDados(String id) throws IOException {
        this.id = id;
        byte[] tudo;
        try (InputStream in = new GZIPInputStream(Minecraft.getInstance().getResourceManager()
                .open(ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "cenas/gauntlet/" + id + ".bin")), 1 << 16)) {
            tudo = in.readAllBytes();
        }
        cru = ByteBuffer.wrap(tudo).order(ByteOrder.LITTLE_ENDIAN);
        int h = cru.getInt(4);
        base = 8 + h;
        JsonObject j = JsonParser.parseString(new String(tudo, 8, h, StandardCharsets.UTF_8)).getAsJsonObject();
        fim = j.get("fim").getAsFloat();
        hz = j.get("hz").getAsFloat();
        hi = j.get("hi").getAsFloat();
        n = j.get("n").getAsInt();
        cortes = ints(j.get("cortes"));
        JsonObject c = j.getAsJsonObject("cam");
        camP = trilha(c, "p", 3);
        camQ = trilha(c, "q", 4);
        camF = trilha(c, "f", 1);
        perto = c.get("perto").getAsFloat();
        longe = c.get("longe").getAsFloat();
        JsonObject s1 = j.getAsJsonObject("s1"), s2 = j.getAsJsonObject("s2");
        s1P = floats(s1.get("p"));
        s1Q = floats(s1.get("q"));
        s1B = floats(s1.get("b"));
        sombra = ints(s1.get("k"));
        focoP = trilha(s2, "p", 3);
        focoL = trilha(s2, "l", 1);
        s2Q = floats(s2.get("q"));
        s2B = floats(s2.get("b"));
        JsonObject u = j.getAsJsonObject("final");
        ultimoF = u.get("f").getAsString();
        telaV = u.get("v").getAsString();
        desce = u.get("desce").getAsString();
        sobe = u.get("sobe").getAsString();
        for (var e : u.getAsJsonObject("u").entrySet()) {
            ultimo.put(e.getKey(), trilha(e.getValue().getAsJsonObject(), 0));
        }
        j.getAsJsonArray("sh").forEach(e -> shaders.add(e.getAsString()));
        for (JsonElement e : j.getAsJsonArray("u")) {
            JsonObject o = e.getAsJsonObject();
            Uni q = new Uni();
            q.nome = o.get("n").getAsString();
            if (o.has("t")) {
                q.textura = o.get("t").getAsInt();
            } else {
                q.k = o.get("k").getAsInt();
                q.v = trilha(o, q.k);
                q.agora = new float[q.k];
            }
            unis.add(q);
        }
        for (JsonElement e : j.getAsJsonArray("m")) {
            JsonObject o = e.getAsJsonObject();
            Mat m = new Mat();
            m.v = o.get("v").getAsInt();
            m.f = o.get("f").getAsInt();
            m.lado = o.get("lado").getAsInt();
            m.mistura = o.get("mi").getAsInt();
            m.g3 = o.get("g3").getAsInt() == 1;
            m.cru = o.get("cru").getAsInt() == 1;
            m.transparente = o.get("tr").getAsInt() == 1;
            m.testa = o.get("dt").getAsInt() == 1;
            m.escreve = o.get("dw").getAsInt() == 1;
            m.cor = o.get("cw").getAsInt() == 1;
            m.puxa = o.get("po").isJsonArray() ? floats(o.get("po")) : null;
            for (var x : o.getAsJsonObject("u").entrySet()) {
                m.nomes.add(x.getKey());
                m.unis.add(x.getValue().getAsInt());
            }
            mats.add(m);
        }
        for (JsonElement e : j.getAsJsonArray("g")) {
            geos.add(geo(e.getAsJsonObject()));
        }
        for (JsonElement e : j.getAsJsonArray("nos")) {
            nos.add(no(e.getAsJsonObject()));
        }
        int[] filhos = new int[nos.size()];
        for (No o : nos) {
            if (o.pai < 0) {
                continue;
            }
            No pai = nos.get(o.pai);
            if (pai.gente != null) {
                o.dono = o.pai;
                o.parte = filhos[o.pai]++;
            } else if (pai.dono >= 0 && o.g >= 0) {
                o.dono = pai.dono;
                o.parte = pai.parte;
            }
        }
        for (JsonElement e : j.getAsJsonArray("t")) {
            texs.add(tex(e.getAsJsonObject()));
        }
        if (j.get("falas").isJsonArray()) {
            for (JsonElement e : j.getAsJsonArray("falas")) {
                falas.add(new float[] {e.getAsJsonArray().get(0).getAsFloat(), e.getAsJsonArray().get(1).getAsFloat()});
            }
        }
        if (j.get("sons").isJsonArray()) {
            for (JsonElement e : j.getAsJsonArray("sons")) {
                JsonArray a = e.getAsJsonArray();
                sons.add(new Filme.Som(a.get(0).getAsString(), a.get(1).getAsFloat(), a.get(2).getAsFloat(),
                        a.size() > 3 && !a.get(3).isJsonNull() ? a.get(3).getAsFloat() : 0));
            }
        }
    }

    // Everything that is still in memory of its own.
    void solta() {
        for (Geo g : geos) {
            MemoryUtil.memFree(g.dados);
            MemoryUtil.memFree(g.indices);
            g.dados = g.indices = null;
        }
        for (Tex t : texs) {
            MemoryUtil.memFree(t.dados);
            t.dados = null;
        }
    }

    // ---- reading

    private static long numero(ByteBuffer b) {
        long x = 0;
        int s = 0;
        while (true) {
            int c = b.get();
            x |= (long) (c & 127) << s;
            if (c >= 0) {
                break;
            }
            s += 7;
        }
        return (x & 1) != 0 ? -(x + 1 >> 1) : x >> 1;
    }

    private Trilha trilha(JsonObject o, String k, int n) {
        return trilha(o.getAsJsonObject(k), n);
    }

    private Trilha trilha(JsonObject o, int k) {
        if (o.has("f")) {
            float[] f = floats(o.get("f"));
            return new Trilha(f, null, f.length);
        }
        k = o.get("k").getAsInt();
        float passo = o.get("s").getAsFloat();
        ByteBuffer b = cru.duplicate();
        b.position(base + o.getAsJsonArray("o").get(0).getAsInt());
        float[] v = new float[n * k];
        for (int j = 0; j < k; j++) {
            long a = 0, c = 0;
            for (int i = 0; i < n; i++) {
                long q = numero(b) + 2 * a - c;
                c = i == 0 ? q : a;
                a = q;
                v[i * k + j] = q * passo;
            }
        }
        return new Trilha(null, v, k);
    }

    private static float[] floats(JsonElement e) {
        JsonArray a = e.getAsJsonArray();
        float[] f = new float[a.size()];
        for (int i = 0; i < f.length; i++) {
            f[i] = a.get(i).getAsFloat();
        }
        return f;
    }

    private static int[] ints(JsonElement e) {
        JsonArray a = e.getAsJsonArray();
        int[] f = new int[a.size()];
        for (int i = 0; i < f.length; i++) {
            f[i] = a.get(i).getAsInt();
        }
        return f;
    }

    private ByteBuffer pedaco(JsonArray o) {
        ByteBuffer b = cru.duplicate().order(ByteOrder.LITTLE_ENDIAN);
        b.position(base + o.get(0).getAsInt()).limit(base + o.get(0).getAsInt() + o.get(1).getAsInt());
        return b.slice().order(ByteOrder.LITTLE_ENDIAN);
    }

    private float[] pedacoF(JsonArray o) {
        float[] f = new float[o.get(1).getAsInt() / 4];
        pedaco(o).asFloatBuffer().get(f);
        return f;
    }

    private No no(JsonObject o) {
        No q = new No();
        q.pai = o.get("pai").getAsInt();
        q.pisca = ints(o.get("v"));
        q.nunca = o.has("nunca");
        q.gente = o.has("gente") ? o.get("gente").getAsString() : null;
        if (!q.nunca) {
            q.p = trilha(o, "p", 3);
            q.q = trilha(o, "q", 4);
            q.s = trilha(o, "s", 3);
        }
        if (o.has("g")) {
            q.g = o.get("g").getAsInt();
            q.m = o.get("m").getAsInt();
            q.ordem = o.get("ro").getAsInt();
            q.camadas = o.get("ca").getAsInt();
        }
        if (o.has("L")) {
            q.poeira = pedacoF(o.getAsJsonArray("L").get(1).getAsJsonArray());
        }
        if (o.has("n")) {
            q.n = o.get("n").getAsInt();
            if (o.has("b")) {
                q.b0 = o.get("b0").getAsInt();
                q.bn = o.get("bn").getAsInt();
                q.b = corrente(o.getAsJsonObject("b"), q.bn);
                q.bs = corrente(o.getAsJsonObject("bs"), q.bn);
            } else if (o.has("mt")) {
                q.mt = corrente(o.getAsJsonObject("mt"), (int) ((n - 1) / (hz / hi)) + 1);
            } else if (o.has("im")) {
                q.soltas = pedacoF(o.getAsJsonArray("im"));
            }
        }
        return q;
    }

    // One that never changes comes as its only sample.
    private Corrente corrente(JsonObject o, int n) {
        if (!o.has("f")) {
            return new Corrente(o, n);
        }
        JsonObject q = new JsonObject();
        float[] f = floats(o.get("f"));
        q.addProperty("k", f.length);
        q.addProperty("s", 1);
        JsonArray z = new JsonArray();
        z.add(0);
        q.add("o", z);
        Corrente c = new Corrente(q, 1);
        c.antes = c.depois = f;
        c.em = 0;
        return c;
    }

    private Geo geo(JsonObject o) {
        Geo g = new Geo();
        if (o.has("quads")) {
            quads(g, o);
            return g;
        }
        g.n = o.get("n").getAsInt();
        List<byte[]> partes = new ArrayList<>();
        int off = 0;
        for (var e : o.getAsJsonObject("a").entrySet()) {
            JsonArray a = e.getValue().getAsJsonArray();
            Atr t = new Atr();
            t.nome = e.getKey();
            t.size = a.get(1).getAsInt();
            t.normal = a.get(2).getAsInt() == 1;
            t.um = a.get(3).getAsInt() == 1;
            ByteBuffer b = pedaco(a.get(4).getAsJsonArray());
            byte[] d;
            if (a.get(0).getAsString().equals("Q16")) {
                float[] mi = floats(a.get(5)), ma = floats(a.get(6));
                ByteBuffer w = ByteBuffer.allocate(g.n * 12).order(ByteOrder.nativeOrder());
                int[] u = new int[3];
                for (int i = 0; i < g.n * 3; i++) {
                    int c = i % 3;
                    u[c] = u[c] + b.getShort() & 0xFFFF;
                    w.putFloat(mi[c] + u[c] / 65535f * (ma[c] - mi[c]));
                }
                d = w.array();
                t.tipo = 5126;
            } else {
                d = new byte[b.remaining()];
                b.get(d);
                t.tipo = switch (a.get(0).getAsString()) {
                    case "Int8Array" -> 5120;
                    case "Uint8Array" -> 5121;
                    case "Int16Array" -> 5122;
                    case "Uint16Array" -> 5123;
                    default -> 5126;
                };
            }
            t.off = off;
            t.len = d.length;
            off += d.length + 3 & ~3;
            partes.add(d);
            g.atr.add(t);
        }
        g.dados = MemoryUtil.memAlloc(Math.max(4, off));
        for (int i = 0; i < partes.size(); i++) {
            g.dados.position(g.atr.get(i).off).put(partes.get(i));
        }
        g.dados.position(0).limit(off);
        if (o.has("i")) {
            JsonArray a = o.getAsJsonArray("i");
            g.n = a.get(0).getAsInt();
            boolean curto = a.get(2).getAsInt() == 2;
            ByteBuffer b = pedaco(a.get(1).getAsJsonArray());
            g.indices = MemoryUtil.memAlloc(g.n * 4);
            int x = 0;
            for (int i = 0; i < g.n; i++) {
                x += curto ? b.getShort() : b.getInt();
                g.indices.putInt(x);
            }
            g.indices.flip();
        }
        return g;
    }

    private static final int[][][] CANTO = {{{1, 0, 1}, {1, 0, 0}, {1, 1, 0}, {1, 1, 1}}, {{0, 0, 0}, {0, 0, 1}, {0, 1, 1}, {0, 1, 0}}, {{0, 1, 1}, {1, 1, 1}, {1, 1, 0}, {0, 1, 0}},
            {{0, 0, 0}, {1, 0, 0}, {1, 0, 1}, {0, 0, 1}}, {{0, 0, 1}, {1, 0, 1}, {1, 1, 1}, {0, 1, 1}}, {{1, 0, 0}, {0, 0, 0}, {0, 1, 0}, {1, 1, 0}}};
    private static final int[][] CU = {{0, 0}, {1, 0}, {1, 1}, {0, 1}}, NORMAL = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    // The faces of the blocks: a corner, a side, a picture and how dark each corner is.
    private void quads(Geo g, JsonObject o) {
        JsonArray p = o.getAsJsonArray("o");
        ByteBuffer[] b = new ByteBuffer[6];
        for (int i = 0; i < 6; i++) {
            b[i] = pedaco(p.get(i).getAsJsonArray());
        }
        g.quads = o.get("quads").getAsInt();
        g.passo = 16;
        ByteBuffer d = g.dados = MemoryUtil.memAlloc(g.quads * 64);
        int x = 0, y = 0, z = 0;
        float[] r = {1e9f, 1e9f, 1e9f, -1e9f, -1e9f, -1e9f};
        for (int i = 0; i < g.quads; i++) {
            x += b[0].getShort();
            y += b[1].getShort();
            z += b[2].getShort();
            int f = b[3].get(), l = b[4].get(), ao = b[5].get();
            int[][] c = CANTO[f & 7];
            int[] nn = NORMAL[f & 7];
            r[0] = Math.min(r[0], x);
            r[1] = Math.min(r[1], y);
            r[2] = Math.min(r[2], z);
            r[3] = Math.max(r[3], x + 1);
            r[4] = Math.max(r[4], y + 1);
            r[5] = Math.max(r[5], z + 1);
            // what is kept is the face's lowest corner, and a face to the + side is already one block over
            int bx = x - Math.max(0, nn[0]), by = y - Math.max(0, nn[1]), bz = z - Math.max(0, nn[2]);
            for (int k = 0; k < 4; k++) {
                int v = (f & 8) != 0 ? k + 1 & 3 : k;
                d.putShort((short) (bx + c[v][0])).putShort((short) (by + c[v][1])).putShort((short) (bz + c[v][2])).putShort((short) 0);
                d.put((byte) CU[v][0]).put((byte) CU[v][1]).put((byte) l).put((byte) Math.round((1 - (ao >> v * 2 & 3) * .15f) * 255));
                d.put((byte) nn[0]).put((byte) nn[1]).put((byte) nn[2]).put((byte) 0);
            }
        }
        d.flip();
        g.raio = r;
    }

    private Tex tex(JsonObject o) {
        Tex t = new Tex();
        if (o.has("motor")) {
            t.tipo = "motor";
            return t;
        }
        if (o.has("ruido")) {
            t.tipo = "ruido";
            return t;
        }
        ByteBuffer b = pedaco(o.getAsJsonArray("o"));
        if (o.has("azulejos")) {
            t.tipo = "azulejos";
            t.w = 16;
            t.h = o.get("azulejos").getAsInt();
        } else if (o.has("alt")) {
            t.tipo = "alt";
            int[] a = ints(o.get("alt"));
            t.w = a[0];
            t.h = a[1];
            t.dados = MemoryUtil.memAlloc(t.w * t.h * 4);
            for (int i = 0; i < t.w * t.h; i++) {
                t.dados.putFloat(b.getShort());
            }
            t.dados.flip();
            return t;
        } else {
            t.w = o.get("w").getAsInt();
            t.h = o.get("h").getAsInt();
            t.lisa = o.get("l").getAsInt() == 1;
            t.vira = o.has("vira");
            t.img = o.has("img") ? o.get("img").getAsString() : "";
        }
        t.dados = MemoryUtil.memAlloc(b.remaining());
        if (t.vira) {
            // the page has its pictures standing on their last line
            int l = t.w * 4;
            byte[] q = new byte[l];
            for (int y = t.h - 1; y >= 0; y--) {
                b.position(y * l);
                b.get(q);
                t.dados.put(q);
            }
        } else {
            t.dados.put(b);
        }
        t.dados.flip();
        return t;
    }
}
