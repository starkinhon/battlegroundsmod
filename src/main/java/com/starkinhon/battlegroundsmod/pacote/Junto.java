// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.pacote;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

// Muitos arquivos pequenos e parecidos guardados num só, que se lê inteiro.
public final class Junto {
    private Junto() {
    }

    // Os arquivos, pelo caminho deles dentro de assets/soulsbattlegrounds. Fecha in.
    public static Map<String, byte[]> read(InputStream in) throws IOException {
        byte[] all = Pacote.bytes(in);
        DataInputStream head = new DataInputStream(new java.io.ByteArrayInputStream(all));
        String[] names = new String[head.readInt()];
        int[] sizes = new int[names.length];
        int at = all.length;
        for (int i = 0; i < names.length; i++) {
            names[i] = head.readUTF();
            sizes[i] = head.readInt();
            at -= sizes[i];
        }
        Map<String, byte[]> out = new HashMap<>(names.length * 2);
        for (int i = 0; i < names.length; i++) {
            out.put(names[i], Arrays.copyOfRange(all, at, at += sizes[i]));
        }
        return out;
    }
}
