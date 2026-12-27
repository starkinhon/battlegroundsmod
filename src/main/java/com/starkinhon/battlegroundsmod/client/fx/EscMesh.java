// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Reads the packed sculptures (ESC2, written by tools/escultura/leve.py; the format is explained there). Every triangle
// comes in through an edge of one already read, so a new vertex is only its distance from where it was expected. No GL and
// no game classes: it can run on any thread.
final class EscMesh {
    record Joint(String name, int parent, float x, float y, float z) {
    }

    // pos: 3 floats a vertex; normal: 3 of -127..127; masks: light, crevice, edge, ink, weight (0..255); tris: indices.
    record Part(int mat, int a, int b, float cx, float cy, float cz, float[] pos, byte[] normal, byte[] masks, int[] tris) {
    }

    private static final int OPS = 0, INDEX = 1, POS = 2, FAR = 5, NORMAL = 6, MASK = 9;

    final List<Joint> joints = new ArrayList<>();
    final List<Part> parts = new ArrayList<>();

    private final byte[] all;
    private final int[] at;
    private final float step;

    // The part being read: what is on the grid, and the edges still open (an edge a to b as a * 2^32 + b).
    private int[] p;
    private byte[] n;
    private byte[] c;
    private int[] tris;
    private int made;
    private int filled;
    private int[] leaves;
    private int[] arrives;
    private final Map<Long, Integer> open = new HashMap<>();
    private long[] stack = new long[1024];
    private int top;

    EscMesh(byte[] all) throws IOException {
        this.all = all;
        DataInputStream in = new DataInputStream(new ByteArrayInputStream(all));
        if (in.readInt() != 0x45534332) {
            throw new IOException("not an ESC2 file");
        }
        step = in.readFloat();
        for (int i = in.readInt(); i > 0; i--) {
            joints.add(new Joint(in.readUTF(), in.readInt(), in.readFloat(), in.readFloat(), in.readFloat()));
        }
        int count = in.readInt();
        int[][] head = new int[count][];
        float[][] center = new float[count][];
        for (int i = 0; i < count; i++) {
            in.readUTF();
            int mat = in.readInt(), a = in.readInt(), b = in.readInt();
            center[i] = new float[] {in.readFloat(), in.readFloat(), in.readFloat()};
            head[i] = new int[] {mat, a, b, in.readInt(), in.readInt()};
        }
        at = new int[in.readInt()];
        int[] size = new int[at.length];
        int total = 0;
        for (int i = 0; i < size.length; i++) {
            size[i] = in.readInt();
            total += size[i];
        }
        int from = all.length - total;
        for (int i = 0; i < size.length; i++) {
            at[i] = from;
            from += size[i];
        }
        for (int i = 0; i < count; i++) {
            int[] h = head[i];
            read(h[3], h[4]);
            float[] pos = new float[p.length];
            for (int k = 0; k < pos.length; k++) {
                pos[k] = p[k] * step;
            }
            byte[] normal = new byte[n.length];
            for (int k = 0; k < normal.length; k++) {
                normal[k] = (byte) Math.max(-127, Math.min(127, n[k] * 2));
            }
            byte[] masks = new byte[c.length];
            for (int k = 0; k < masks.length; k++) {
                masks[k] = (byte) Math.min(255, (c[k] & 255) * 2);
            }
            parts.add(new Part(h[0], h[1], h[2], center[i][0], center[i][1], center[i][2], pos, normal, masks, tris));
        }
    }

    private int next(int stream) {
        return all[at[stream]++] & 255;
    }

    private int nextInt(int stream) {
        int v = ByteBuffer.wrap(all, at[stream], 4).getInt();
        at[stream] += 4;
        return v;
    }

    private void read(int vertices, int triangles) {
        p = new int[vertices * 3];
        n = new byte[vertices * 3];
        c = new byte[vertices * 5];
        tris = new int[triangles * 3];
        leaves = new int[vertices];
        arrives = new int[vertices];
        made = 0;
        filled = 0;
        open.clear();
        top = 0;
        while (filled < tris.length) {
            if (top == 0) {
                next(OPS);
                int[] seed = new int[3];
                for (int i = 0, last = -1; i < 3; i++) {
                    seed[i] = next(OPS) == 1 ? vertex(last, last, last) : nextInt(INDEX);
                    last = seed[i];
                }
                triangle(seed[0], seed[1], seed[2]);
                continue;
            }
            long edge = stack[--top];
            Integer behind = open.get(edge);
            if (behind == null) {
                continue;
            }
            int a = (int) (edge >>> 32), b = (int) edge;
            int v = switch (next(OPS)) {
                case 1 -> vertex(a, b, behind);
                case 2 -> leaves[b];
                case 3 -> arrives[a];
                case 4 -> nextInt(INDEX);
                default -> -1;
            };
            if (v < 0) {
                open.remove(edge);
            } else {
                triangle(a, b, v);
            }
        }
        // edges with nothing on the other side that were still waiting: their marks belong to this part
        while (top > 0) {
            if (open.remove(stack[--top]) != null) {
                next(OPS);
            }
        }
    }

    // A new vertex, expected across the edge a-b from o (all -1 for the very first one).
    private int vertex(int a, int b, int o) {
        int v = made++;
        for (int k = 0; k < 3; k++) {
            int z = next(POS + k);
            int d = z == 255 ? nextInt(FAR) : (z & 1) == 0 ? z / 2 : -(z + 1) / 2;
            p[v * 3 + k] = d + (a < 0 ? 0 : p[a * 3 + k] + p[b * 3 + k] - p[o * 3 + k]);
            n[v * 3 + k] = (byte) (next(NORMAL + k) + (a < 0 ? 0 : (n[a * 3 + k] + n[b * 3 + k]) >> 1));
        }
        for (int k = 0; k < 5; k++) {
            c[v * 5 + k] = (byte) (next(MASK + k) + (a < 0 ? 0 : ((c[a * 5 + k] & 255) + (c[b * 5 + k] & 255)) >> 1));
        }
        return v;
    }

    private void triangle(int x, int y, int z) {
        tris[filled++] = x;
        tris[filled++] = y;
        tris[filled++] = z;
        edge(x, y, z);
        edge(y, z, x);
        edge(z, x, y);
    }

    private void edge(int a, int b, int across) {
        if (open.remove((long) a << 32 | b) != null) {
            return;
        }
        long back = (long) b << 32 | a;
        open.put(back, across);
        leaves[b] = a;
        arrives[a] = b;
        if (top == stack.length) {
            stack = java.util.Arrays.copyOf(stack, top * 2);
        }
        stack[top++] = back;
    }
}
