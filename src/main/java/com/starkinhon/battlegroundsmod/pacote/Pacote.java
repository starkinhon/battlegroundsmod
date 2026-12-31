// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

// Onde se abre todo arquivo pesado do mod. No build o Gradle guarda eles bem mais apertados (buildSrc, tarefa apertaRecursos);
// no repositório eles continuam como as ferramentas de tools/ gravam. Os primeiros bytes dizem qual é: "SBP" + o jeito, um gzip,
// ou o arquivo puro, então um arquivo do jeito antigo (o jogo aberto pela IDE, um resource pack) abre igual.
// Sem classe do jogo aqui: o build usa este mesmo código pra conferir, byte por byte, tudo o que grava.
public final class Pacote {
    static final int MAGIC = 'S' << 16 | 'B' << 8 | 'P';
    static final int LZMA = 1, ARENA = 2, JSON = 3, SYMBOLS = 4;

    private Pacote() {
    }

    // O jeito do arquivo, ou 0 quando ele não foi apertado.
    static int kind(byte[] b) {
        return b.length > 4 && ((b[0] & 255) << 16 | (b[1] & 255) << 8 | b[2] & 255) == MAGIC ? b[3] : 0;
    }

    // O que o arquivo tem dentro, fora do pacote (ou do gzip). Fecha in.
    public static byte[] bytes(InputStream in) throws IOException {
        byte[] b;
        try (in) {
            b = in.readAllBytes();
        }
        return open(b);
    }

    public static InputStream stream(InputStream in) throws IOException {
        return new ByteArrayInputStream(bytes(in));
    }

    public static Reader reader(InputStream in) throws IOException {
        return new InputStreamReader(stream(in), StandardCharsets.UTF_8);
    }

    static byte[] open(byte[] b) throws IOException {
        try {
            return switch (kind(b)) {
                case LZMA -> new Planos(b).read();
                case ARENA -> ArenaCod.bytes(ArenaCod.read(b, 4));
                case JSON -> JsonCod.read(b, 8, (b[4] & 255) << 24 | (b[5] & 255) << 16 | (b[6] & 255) << 8 | b[7] & 255);
                case 0 -> b.length > 2 && b[0] == 0x1f && b[1] == (byte) 0x8b ? new GZIPInputStream(new ByteArrayInputStream(b), 1 << 16).readAllBytes() : b;
                default -> throw new IOException("Pacote " + b[3]);
            };
        } catch (RuntimeException e) {
            throw new IOException("Pacote estragado", e);
        }
    }

    // Uma arena, sem passar pelos bytes do arquivo antigo. Null quando não é uma. Fecha in.
    public static ArenaCod.Blocks arena(InputStream in) throws IOException {
        byte[] b;
        try (in) {
            b = in.readAllBytes();
        }
        try {
            return kind(b) == ARENA ? ArenaCod.read(b, 4) : ArenaCod.parse(open(b));
        } catch (RuntimeException e) {
            throw new IOException("Arena estragada", e);
        }
    }
}
