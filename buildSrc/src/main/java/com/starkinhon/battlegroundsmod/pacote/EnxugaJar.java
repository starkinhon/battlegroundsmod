package com.starkinhon.battlegroundsmod.pacote;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

// Ultimo passo do jar: os mesmos arquivos, com o zip no maximo, os json sem espaco e quebra de linha entre os valores, e sem
// as entradas de pasta (o NeoForge acha as pastas pelos arquivos). O que nao encolhe (ogg, png) entra sem compressao.
public final class EnxugaJar {
    private EnxugaJar() {
    }

    public static void enxuga(File jar) throws IOException {
        Path saida = jar.toPath().resolveSibling(jar.getName() + ".tmp");
        try (ZipFile z = new ZipFile(jar);
             OutputStream arquivo = new BufferedOutputStream(Files.newOutputStream(saida), 1 << 16);
             ZipOutputStream out = new ZipOutputStream(arquivo)) {
            Deflater teste = new Deflater(Deflater.BEST_COMPRESSION, true);
            out.setLevel(Deflater.BEST_COMPRESSION);
            byte[] lixo = new byte[1 << 16];
            for (Enumeration<? extends ZipEntry> e = z.entries(); e.hasMoreElements(); ) {
                ZipEntry de = e.nextElement();
                if (de.isDirectory()) {
                    continue;
                }
                byte[] b;
                try (InputStream in = z.getInputStream(de)) {
                    b = in.readAllBytes();
                }
                if (de.getName().endsWith(".json")) {
                    b = semEspaco(b);
                }
                teste.reset();
                teste.setInput(b);
                teste.finish();
                while (!teste.finished()) {
                    teste.deflate(lixo);
                }
                ZipEntry para = new ZipEntry(de.getName());
                para.setTime(de.getTime());
                // o jar de dentro (META-INF/jarjar) tem que ficar guardado como veio
                if (de.getMethod() == ZipEntry.STORED || teste.getBytesWritten() >= b.length) {
                    CRC32 crc = new CRC32();
                    crc.update(b);
                    para.setMethod(ZipEntry.STORED);
                    para.setSize(b.length);
                    para.setCompressedSize(b.length);
                    para.setCrc(crc.getValue());
                }
                out.putNextEntry(para);
                out.write(b);
                out.closeEntry();
            }
            teste.end();
        }
        Files.move(saida, jar.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    // Tira os espacos de fora dos textos. Json com comentario fica como esta, e tambem as animacoes que o ApertaRecursos ja
    // apertou: continuam com o nome .json, mas por dentro sao bytes que nao podem mudar.
    static byte[] semEspaco(byte[] b) {
        for (byte c : b) {
            if (c >= 0 && c < ' ' && c != '\n' && c != '\r' && c != '\t') {
                return b;
            }
        }
        if (b.length == 0 || b[0] != '{' && b[0] != '[') {
            return b;
        }
        byte[] r = new byte[b.length];
        int n = 0;
        boolean texto = false;
        for (int i = 0; i < b.length; i++) {
            byte c = b[i];
            if (texto) {
                r[n++] = c;
                if (c == '\\' && i + 1 < b.length) {
                    r[n++] = b[++i];
                } else if (c == '"') {
                    texto = false;
                }
            } else if (c == '/' || c == '#') {
                return b;
            } else if (c != ' ' && c != '\n' && c != '\r' && c != '\t') {
                r[n++] = c;
                texto = c == '"';
            }
        }
        return Arrays.copyOf(r, n);
    }
}
