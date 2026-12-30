// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;

// The dragon of Hado 99 (EscModel "dragao_aizen", the same file) in one mesh, for its new look (ult/AtoHado99): the points that
// are closer together than one can tell from afar become one, as the approved preview had it (forja/aizen-remake/dragao.py),
// so five of them cost less than two did. Worked out once, away from the frame.
public final class AizenDragao {
    // pos and nor: 3 a point; mascara: crevice, ink, edge, weight (0 to 1); osso: its two bones, material, which horn (1 to 5) or
    // mane (6 to 8) it is; ossos: name, parent and where each one turns
    public record Malha(float[] pos, float[] nor, float[] mascara, float[] osso, int[] ix, List<Osso> ossos) {
    }

    public record Osso(String nome, int pai, float x, float y, float z) {
    }

    private static final float GRADE = .066f;
    private static CompletableFuture<Malha> pronta;

    private AizenDragao() {
    }

    public static synchronized void aquece() {
        if (pronta == null) {
            pronta = CompletableFuture.supplyAsync(() -> {
                try {
                    return junta(EscModel.read("dragao_aizen"), FxConfig.effectQuality() < 2 ? GRADE * 1.5f : GRADE);
                } catch (IOException | RuntimeException e) {
                    BattlegroundsMod.LOGGER.error("The dragon of Hado 99 could not be read", e);
                    return null;
                }
            });
        }
    }

    // Null while it is being worked out.
    public static Malha pega() {
        aquece();
        return pronta.getNow(null);
    }

    private static Malha junta(EscMesh m, float grade) {
        List<float[]> soma = new ArrayList<>();
        List<int[]> tris = new ArrayList<>();
        for (EscMesh.Part p : m.parts) {
            int peca = p.a() >= 22 && p.a() <= 26 ? p.a() - 21 : p.a() >= 27 ? p.a() - 21 : 0, mat = p.mat();
            float g = grade * (mat == 3 || mat == 5 ? .45f : mat == 6 || peca > 0 ? .75f : 1);
            int n = p.pos().length / 3;
            int[] vai = new int[n];
            Map<Long, Integer> celula = new HashMap<>();
            for (int i = 0; i < n; i++) {
                long k = 0;
                for (int j = 0; j < 3; j++) {
                    k = k << 21 | (int) Math.floor(p.pos()[i * 3 + j] / g) & 0x1FFFFF;
                }
                Integer c = celula.get(k);
                if (c == null) {
                    celula.put(k, c = soma.size());
                    soma.add(new float[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, p.a(), p.b(), mat, peca});
                }
                vai[i] = c;
                float[] s = soma.get(c);
                byte[] mk = p.masks();
                for (int j = 0; j < 3; j++) {
                    s[j] += p.pos()[i * 3 + j];
                    s[3 + j] += p.normal()[i * 3 + j];
                }
                s[6] += mk[i * 5] & 255;
                s[7] += mk[i * 5 + 2] & 255;
                s[8] += mk[i * 5 + 1] & 255;
                s[9] += mk[i * 5 + 4] & 255;
                s[10]++;
            }
            java.util.Set<Long> ja = new java.util.HashSet<>();
            for (int i = 0; i < p.tris().length; i += 3) {
                int a = vai[p.tris()[i]], b = vai[p.tris()[i + 1]], c = vai[p.tris()[i + 2]];
                if (a == b || b == c || a == c) {
                    continue;
                }
                while (a > b || a > c) {
                    int x = a;
                    a = b;
                    b = c;
                    c = x;
                }
                if (ja.add((long) a << 42 | (long) b << 21 | c)) {
                    tris.add(new int[] {a, b, c});
                }
            }
        }
        int n = soma.size();
        float[] pos = new float[n * 3], nor = new float[n * 3], ma = new float[n * 4], os = new float[n * 4];
        for (int i = 0; i < n; i++) {
            float[] s = soma.get(i);
            float l = Math.max(1e-6f, (float) Math.sqrt(s[3] * s[3] + s[4] * s[4] + s[5] * s[5]));
            for (int j = 0; j < 3; j++) {
                pos[i * 3 + j] = s[j] / s[10];
                nor[i * 3 + j] = s[3 + j] / l;
            }
            for (int j = 0; j < 4; j++) {
                ma[i * 4 + j] = s[6 + j] / s[10] / 255;
                os[i * 4 + j] = s[11 + j];
            }
        }
        int[] ix = new int[tris.size() * 3];
        for (int i = 0; i < tris.size(); i++) {
            System.arraycopy(tris.get(i), 0, ix, i * 3, 3);
        }
        List<Osso> ossos = new ArrayList<>();
        for (EscMesh.Joint j : m.joints) {
            ossos.add(new Osso(j.name(), j.parent(), j.x(), j.y(), j.z()));
        }
        BattlegroundsMod.LOGGER.debug("Dragon of Hado 99: {} points, {} triangles", n, tris.size());
        return new Malha(pos, nor, ma, os, ix, ossos);
    }
}
