// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.List;

import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;

// Reads one mesh of malhas.bin (malha() in tools/jinwoo/port/leve.js). A new vertex is only its distance from where it was
// expected: across an edge already read. The solid bodies come edge by edge; what blends with what is behind it (flames, smoke,
// wings) keeps the order its triangles had, because the order shows in the colour.
final class JwMesh {
    private static final int NAME = 0, NUM = 220, STEP = 221, BACK = 222, OP = 223, FAR = 224, SEED = 225, EDGE = 226, CORNER = 227, WHICH = 228, COLUMN = 230;
    private static final int PLAIN = 0, PLACE = 1, UNIT = 2;

    // one number of an attribute, over all the vertices: a place in a short list, or steps of 2^-e
    private static final class Column {
        JwGl.Attr of;
        int at, lane, kind, context;
        float[] few;
        int e;
        int[] v;
    }

    private final JwCod d;
    private final int verts;
    private final List<Column> shared = new ArrayList<>(), copies = new ArrayList<>();
    private int made;
    // the edges still open (a to b as a * 2^32 + b), and the vertex behind each
    private final Long2IntOpenHashMap open = new Long2IntOpenHashMap();
    private long[] stack = new long[1024];
    private int top, filled;
    private int[] out, leaves, arrives;

    static JwGl.Geo read(JwCod d) {
        JwGl.Geo g = new JwGl.Geo();
        g.name = d.s(NAME);
        g.verts = d.u(NUM);
        new JwMesh(d, g);
        return g;
    }

    private JwMesh(JwCod d, JwGl.Geo g) {
        this.d = d;
        verts = g.verts;
        open.defaultReturnValue(-1);
        g.attrs = new JwGl.Attr[d.u(NUM)];
        int column = 0;
        for (int k = 0; k < g.attrs.length; k++) {
            JwGl.Attr a = g.attrs[k] = new JwGl.Attr();
            a.name = d.s(NAME);
            a.size = d.u(NUM);
            int f = d.u(NUM);
            a.instance = (f & 1) != 0;
            a.live = (f & 2) != 0;
            if (a.live) {
                continue;
            }
            a.count = d.u(NUM);
            boolean place = a.name.equals("position"), normal = a.name.equals("normal");
            for (int j = 0, n = d.u(NUM); j < n; j++) {
                Column c = new Column();
                c.of = a;
                c.at = j;
                c.e = d.u(STEP);
                if (c.e == 0) {
                    c.few = new float[d.u(NUM)];
                    for (int i = 0; i < c.few.length; i++) {
                        c.few[i] = d.f();
                    }
                }
                c.v = new int[a.count];
                int at = Math.min(column++, 23);
                c.lane = COLUMN + (place ? j : normal ? 3 + j : 6 + at);
                c.kind = place ? PLACE : normal && a.size == 3 ? UNIT : PLAIN;
                (a.instance ? copies : shared).add(c);
            }
        }
        int way = d.u(NUM);
        if (way == 0) {
            loose();
        } else {
            g.lods = new int[d.u(NUM)][];
            leaves = new int[verts];
            arrives = new int[verts];
            for (int l = 0; l < g.lods.length; l++) {
                g.lods[l] = way == 1 ? sheet() : row();
            }
        }
        int most = copies.isEmpty() ? 0 : copies.get(0).v.length;
        for (int v = 0; v < most; v++) {
            put(copies, v, v - 1, v - 1, v - 1);
        }
        for (JwGl.Attr a : g.attrs) {
            if (!a.live) {
                a.data = new float[a.count * a.size];
            }
        }
        for (List<Column> l : List.of(shared, copies)) {
            for (Column c : l) {
                float step = 1f / (1 << c.e);
                for (int i = 0; i < c.v.length; i++) {
                    c.of.data[i * c.of.size + c.at] = c.few != null ? c.few[c.v[i]] : c.v[i] * step;
                }
            }
        }
    }

    // The numbers of a new vertex, expected across the edge a-b from o (a is -1 for the very first one).
    private void put(List<Column> columns, int v, int a, int b, int o) {
        for (int i = 0; i < columns.size(); i++) {
            Column c = columns.get(i);
            int[] y = c.v;
            if (v >= y.length) {
                continue;
            }
            int p = a < 0 ? 0 : y[a];
            if (c.few != null) {
                if (c.few.length > 1) {
                    int z = d.u(c.lane, c.context);
                    c.context = Math.min(z, 2);
                    y[v] = z == 0 ? p : z == 1 ? a < 0 ? 0 : y[b] : z - 2;
                }
                continue;
            }
            if (a >= 0) {
                p = c.kind == PLACE ? p + y[b] - y[o] : p + y[b] >> 1;
                if (c.kind == UNIT && c.at == 2) {
                    // what is missing for the normal to be one long
                    Column x = columns.get(i - 2), w = columns.get(i - 1);
                    if (x.few == null && w.few == null) {
                        double nx = x.v[v] / (double) (1 << x.e), ny = w.v[v] / (double) (1 << w.e);
                        int q = (int) Math.round(Math.sqrt(Math.max(0, 1 - nx * nx - ny * ny)) * (1 << c.e));
                        p = p < 0 ? -q : q;
                    }
                }
            }
            y[v] = p + d.z(c.lane, c.context);
            c.context = Math.min(15, d.bits);
        }
    }

    // without indices: one vertex after the other, and the repeated ones only say which
    private void loose() {
        int[] own = new int[verts];
        int n = 0;
        for (int v = 0; v < verts; v++) {
            int back = d.u(BACK);
            if (back > 0) {
                for (Column c : shared) {
                    c.v[v] = c.v[own[n - back]];
                }
            } else {
                int a = n == 0 ? -1 : own[n - 1];
                own[n++] = v;
                put(shared, v, a, a, a);
            }
        }
    }

    // the triangles of one level of detail; the first one brings the vertices, the others only name them
    private int[] sheet() {
        out = new int[d.u(NUM) * 3];
        filled = 0;
        top = 0;
        open.clear();
        java.util.Arrays.fill(leaves, 0);
        java.util.Arrays.fill(arrives, 0);
        int near = 0, op = 0;
        int[] seed = new int[3];
        while (filled < out.length) {
            if (top == 0) {
                int last = -1;
                for (int i = 0; i < 3; i++) {
                    if (d.u(SEED) != 0) {
                        last = near + d.z(FAR, 0);
                    } else {
                        put(shared, made, last, last, last);
                        last = made++;
                    }
                    near = seed[i] = last;
                }
                triangle(seed[0], seed[1], seed[2]);
                continue;
            }
            long edge = stack[--top];
            int behind = open.remove(edge);
            if (behind < 0) {
                continue;
            }
            op = d.u(OP, op);
            if (op == 0) {
                continue;
            }
            int a = (int) (edge >>> 32), b = (int) edge, v;
            if (op == 1) {
                v = made++;
                put(shared, v, a, b, behind);
            } else {
                v = op == 2 ? leaves[b] : op == 3 ? arrives[a] : a + d.z(FAR, 0);
            }
            open.put(edge, behind);
            triangle(a, b, v);
        }
        return out;
    }

    // the last corners named, and the one used last
    private final int[] recent = new int[16];
    private int newest, used, before;

    // The triangles in the order they had: which of the last 32 edges each one uses (0: none), then its corners.
    private int[] row() {
        out = new int[d.u(NUM) * 3];
        int[] ea = new int[32], eb = new int[32], eo = new int[32];
        int e = 0, last = 0;
        newest = 0;
        used = -1;
        before = 0;
        for (int i = 0; i < out.length; i += 3) {
            int k = d.u(EDGE, last), x, y, z;
            last = Math.min(k, 3);
            if (k > 0) {
                int q = e - k & 31;
                x = ea[q];
                y = eb[q];
                z = corner(x, y, eo[q]);
            } else {
                x = corner(used, used, used);
                y = corner(x, x, x);
                z = corner(y, y, y);
                ea[e & 31] = y;
                eb[e & 31] = x;
                eo[e++ & 31] = z;
            }
            ea[e & 31] = z;
            eb[e & 31] = y;
            eo[e++ & 31] = x;
            ea[e & 31] = x;
            eb[e & 31] = z;
            eo[e++ & 31] = y;
            out[i] = x;
            out[i + 1] = y;
            out[i + 2] = z;
        }
        return out;
    }

    // a corner: 0 a new vertex, 1 to 16 one of the last named, 17 any other
    private int corner(int a, int b, int o) {
        int x = d.u(CORNER, (a < 0 || a == b ? 0 : 1) + 2 * before), v;
        before = Math.min(x, 2);
        if (x == 0) {
            v = made++;
            put(shared, v, a, b, o);
        } else {
            v = x < 17 ? recent[newest - x & 15] : used + d.z(WHICH, 0);
        }
        if (x == 0 || x == 17) {
            recent[newest++ & 15] = v;
        }
        return used = v;
    }

    private void triangle(int x, int y, int z) {
        out[filled++] = x;
        out[filled++] = y;
        out[filled++] = z;
        edge(x, y, z);
        edge(y, z, x);
        edge(z, x, y);
    }

    private void edge(int a, int b, int across) {
        if (open.remove((long) a << 32 | b) >= 0) {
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
