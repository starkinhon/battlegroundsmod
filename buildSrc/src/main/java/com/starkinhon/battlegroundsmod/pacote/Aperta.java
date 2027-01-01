// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.SortedMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.Deflater;
import java.util.zip.GZIPInputStream;

import org.tukaani.xz.LZMA2Options;
import org.tukaani.xz.LZMAOutputStream;

import com.starkinhon.battlegroundsmod.client.fx.jw.JwClipe;

// Só no build: grava o que o Pacote lê. Cada arquivo tenta o jeito feito pra ele e o LZMA, é lido de volta e comparado, e só
// troca se voltar igual e ficar menor dentro do jar.
final class Aperta {
    // Pedaço de arquivo com números: ver Planos.part.
    private record Part(int length, int form, int together) {
    }

    // {lc, lp, pb}: quanto o LZMA olha do byte de antes e da posição. Texto e números arrumados vão sempre melhor no primeiro;
    // nos outros (malhas de floats, as esculturas) ganha um ou outro, e vale tentar todos.
    private static final int[][] PROPS = {{3, 0, 0}, {3, 0, 2}, {0, 2, 2}, {0, 0, 0}};

    private Aperta() {
    }

    // O arquivo pra pôr no jar no lugar deste. path: onde ele fica, com barras.
    static byte[] pack(String path, byte[] file) throws IOException {
        byte[] best = file;
        int size = zipped(file);
        List<byte[]> tries = new ArrayList<>();
        if (path.endsWith(".jwc")) {
            tries.add(clip(file));
        } else {
            byte[] raw = old(file);
            if ((path.contains("/souls_arenas/") || path.contains("/lugares/")) && ByteBuffer.wrap(raw).getInt() == ArenaCod.MAGIC) {
                tries.add(tagged(Pacote.ARENA, ArenaCod.write(ArenaCod.parse(raw)), -1));
            } else if (path.endsWith(".json")) {
                tries.add(tagged(Pacote.JSON, JsonCod.write(raw), raw.length));
            }
            if (tries.isEmpty() || tries.get(0) == null) {
                List<Part> parts = parts(path, raw);
                if (!parts.isEmpty()) {
                    tries.add(lzma(raw, parts, 1));
                }
                if (parts.isEmpty() || path.endsWith(".nbt")) {
                    tries.add(lzma(raw, List.of(), path.contains("/esc_") ? 2 : PROPS.length));
                }
            }
        }
        for (byte[] t : tries) {
            if (t != null && t.length < size && same(file, t)) {
                best = t;
                size = t.length;
            }
        }
        return best;
    }

    // Muitos arquivos num só: quantos, e de cada um o nome, o tamanho e os bytes.
    static byte[] bundle(SortedMap<String, byte[]> files) throws IOException {
        ByteArrayOutputStream all = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(all);
        out.writeInt(files.size());
        for (var e : files.entrySet()) {
            out.writeUTF(e.getKey());
            out.writeInt(e.getValue().length);
        }
        for (byte[] b : files.values()) {
            out.write(b);
        }
        byte[] raw = all.toByteArray(), packed = lzma(raw, List.of(), 1);
        if (!same(raw, packed)) {
            throw new IOException("O pacote de arquivos juntos não voltou igual");
        }
        return packed;
    }

    // O que o leitor de antes via neste arquivo.
    static byte[] old(byte[] file) throws IOException {
        return file.length > 2 && file[0] == 0x1f && file[1] == (byte) 0x8b ? new GZIPInputStream(new ByteArrayInputStream(file)).readAllBytes() : file;
    }

    // Se o jogo lê a mesma coisa dos dois.
    static boolean same(byte[] file, byte[] packed) throws IOException {
        if (Pacote.kind(packed) == Pacote.SYMBOLS) {
            return Arrays.equals(numbers(file), numbers(packed));
        }
        return Arrays.equals(old(file), Pacote.open(packed));
    }

    private static int[] numbers(byte[] clip) {
        var out = java.util.stream.IntStream.builder();
        JwClipe.walk(clip, (lane, v) -> {
            out.add(lane).add(v);
            return 0;
        });
        return out.build().toArray();
    }

    private static byte[] clip(byte[] file) {
        if (!JwClipe.is(file)) {
            return null;
        }
        Simbolos s = Simbolos.writer();
        try {
            int left = JwClipe.walk(file, (lane, v) -> lane == JwClipe.RAW ? s.raw(v) : s.next(lane >> 4, lane & 15, v));
            return left < 0 || left > 4 ? null : tagged(Pacote.SYMBOLS, s.done(), -1);
        } catch (RuntimeException e) {
            return null; // um formato que JwClipe não conhece
        }
    }

    private static int zipped(byte[] b) {
        Deflater d = new Deflater(9, true);
        d.setInput(b);
        d.finish();
        byte[] out = new byte[1 << 16];
        int n = 0;
        while (!d.finished()) {
            n += d.deflate(out);
        }
        d.end();
        return Math.min(n, b.length);
    }

    private static byte[] tagged(int kind, byte[] b, int length) {
        if (b == null) {
            return null;
        }
        ByteBuffer out = ByteBuffer.allocate(b.length + (length < 0 ? 4 : 8)).putInt(Pacote.MAGIC << 8 | kind);
        if (length >= 0) {
            out.putInt(length);
        }
        return out.put(b).array();
    }

    // ---------- LZMA ----------

    private static void size(ByteArrayOutputStream out, int v) {
        while (v > 127) {
            out.write(v & 127 | 128);
            v >>>= 7;
        }
        out.write(v);
    }

    private static byte[] lzma(byte[] raw, List<Part> parts, int props) throws IOException {
        byte[] in = raw;
        if (!parts.isEmpty()) {
            in = new byte[raw.length];
            int at = 0;
            for (Part p : parts) {
                Planos.part(raw, in, at, p.length, p.form, p.together, true);
                at += p.length;
            }
            if (at != raw.length) {
                return null;
            }
        }
        byte[] best = null;
        for (int[] p : Arrays.copyOf(PROPS, props)) {
            LZMA2Options o = new LZMA2Options(9);
            o.setDictSize(Math.max(LZMA2Options.DICT_SIZE_MIN, raw.length));
            o.setNiceLen(LZMA2Options.NICE_LEN_MAX);
            o.setLcLp(p[0], p[1]);
            o.setPb(p[2]);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            try (LZMAOutputStream z = new LZMAOutputStream(out, o, raw.length)) {
                z.write(in);
            }
            if (best == null || out.size() < best.length) {
                best = out.toByteArray();
            }
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        size(out, raw.length);
        out.write(best[0]);
        size(out, parts.size());
        for (Part p : parts) {
            size(out, p.length);
            size(out, p.form);
            size(out, p.together);
        }
        out.write(best, 13, best.length - 13); // 13: o começo do .lzma, com o que já foi dito
        return tagged(Pacote.LZMA, out.toByteArray(), -1);
    }

    // ---------- onde estão os números de cada formato ----------

    // Vazio: o arquivo vai como é.
    private static List<Part> parts(String path, byte[] raw) {
        List<Part> out = new ArrayList<>();
        try {
            if (path.contains("/hashirama/")) {
                hashirama(raw, out);
            } else if (path.contains("/shenlong/")) {
                shenlong(raw, out);
            } else if (path.contains("/fx/gg/")) {
                gilgamesh(raw, out);
            } else if (path.contains("/worldmaps/")) {
                ByteBuffer in = ByteBuffer.wrap(raw);
                int n = in.getInt(8) * in.getInt(12);
                out.add(new Part(32, 0, 1));
                out.add(new Part(n * 2, 2 | Planos.STEPS, 1));
                out.add(new Part(raw.length - 32 - n * 2, 0, 1));
            } else if (path.endsWith(".nbt")) {
                // cada bloco de uma construção ocupa mais ou menos o mesmo tanto
                int n = raw.length / 12 * 12;
                out.add(new Part(n, 4, 3));
                out.add(new Part(raw.length - n, 0, 1));
            }
        } catch (RuntimeException e) {
            return List.of();
        }
        int all = 0;
        for (Part p : out) {
            if (p.length < 0) {
                return List.of();
            }
            all += p.length;
        }
        return all == raw.length ? out : List.of();
    }

    // tools/hashirama/bake.js; quem lê: HsAssets
    private static void hashirama(byte[] raw, List<Part> out) {
        ByteBuffer in = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
        int n = in.getInt(4), at = 8;
        out.add(new Part(8, 0, 1));
        for (int i = 0; i < n; i++) {
            int size = in.getInt(at);
            String h = new String(raw, at + 4, size, StandardCharsets.UTF_8);
            out.add(new Part(4 + size, 0, 1));
            at += 4 + size;
            int nv = number(h, "\"nv\":(\\d+)"), ni = number(h, "\"ni\":(\\d+)");
            Matcher m = Pattern.compile("\"has\":\"(\\w*)\"").matcher(h);
            String has = m.find() ? m.group(1) : "";
            // P N, C U B, D O K: quantos números por vértice
            String of = "33" + (has.contains("C") ? "312" : "") + (has.contains("D") ? "3" : "") + (has.contains("O") ? "1" : "") + (has.contains("K") ? "3" : "");
            for (char c : of.toCharArray()) {
                out.add(new Part(nv * 4 * (c - '0'), 4 | Planos.LITTLE | Planos.STEPS, c - '0'));
                at += nv * 4 * (c - '0');
            }
            out.add(new Part(ni * 4, 4 | Planos.LITTLE | Planos.STEPS, 1));
            at += ni * 4;
        }
    }

    private static int number(String s, String pattern) {
        Matcher m = Pattern.compile(pattern).matcher(s);
        if (!m.find()) {
            throw new IllegalStateException(pattern);
        }
        return Integer.parseInt(m.group(1));
    }

    // quem lê: ShenlongMesh
    private static void shenlong(byte[] raw, List<Part> out) {
        ByteBuffer in = ByteBuffer.wrap(raw);
        int n = in.getInt(0), at = 4;
        out.add(new Part(4, 0, 1));
        for (int i = 0; i < n; i++) {
            int verts = in.getInt(at), tris = in.getInt(at + 4);
            out.add(new Part(12, 0, 1));
            out.add(new Part(verts * 6, 2 | Planos.STEPS, 3));
            out.add(new Part(verts * 3, 1 | Planos.STEPS, 3));
            out.add(new Part(tris, 0, 1));
            out.add(new Part(tris * 12, 4 | Planos.STEPS, 1));
            at += 12 + verts * 9 + tris * 13;
        }
    }

    // tools/gilgamesh/port/pack.py; quem lê: GgGl
    private static void gilgamesh(byte[] raw, List<Part> out) {
        ByteBuffer in = ByteBuffer.wrap(raw);
        int n = in.getInt(0), at = 4;
        out.add(new Part(4, 0, 1));
        for (int i = 0; i < n; i++) {
            int head = 1 + (raw[at] & 255) + 28;
            int verts = in.getInt(at + head), bytes = in.getInt(at + head + 8);
            int rest = raw[at + head + 12] != 0 ? 14 : 10;
            head += 13;
            out.add(new Part(head, 0, 1));
            for (int k = 0; k < 3; k++) {
                out.add(new Part(verts * 2, 2 | Planos.LITTLE | Planos.SPLIT | Planos.STEPS, 1));
            }
            out.add(new Part(verts * rest + bytes, 0, 1));
            at += head + verts * (6 + rest) + bytes;
        }
    }
}
