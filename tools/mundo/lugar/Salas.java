package com.starkinhon.battlegroundsmod.world;

import java.util.*;

/** Buildings drawn as floor plans, so that no wall, door or step can be missing: every cell of a plan says what stands there, and stairs clear their own way. Used by the mission places of Jujutsu. */
public class Salas extends Antigo {
    /** What a storey is made of. fora: outer wall, dentro: inner wall, piso, teto, rodape: lowest row of the walls, janela: the window's block. */
    record Mat(short fora, short dentro, short piso, short teto, short rodape, short janela, short moldura) {}
    interface Sujo { short de(short b, int x, int y, int z); } static Sujo sujo = (b, x, y, z) -> b;
    static void ps(int x, int y, int z, short b) { set(x, y, z, b == 0 ? b : sujo.de(b, x, y, z)); }
    /** A storey from its plan: rows go south, letters go east. '#' outer wall, '+' inner wall, 'o' window, 'O' tall window, 'D' way through (3 high), 'P' pillar, '.' room, ' ' nothing, '~' room without ceiling, '_' room without floor. y: the floor's block; h: how many blocks of air. */
    static void planta(int x0, int y, int z0, int h, Mat t, String... r) { for (int k = 0; k < r.length; k++) for (int i = 0; i < r[k].length(); i++) { char c = r[k].charAt(i); if (c == ' ') continue; int x = x0 + i, z = z0 + k; boolean par = "#+oODP".indexOf(c) >= 0; if (c != '_') ps(x, y, z, par && c != 'D' ? t.fora : t.piso); if (c != '~') ps(x, y + h + 1, z, t.teto);
            for (int j = 1; j <= h; j++) { short w = switch (c) { case '#' -> j == 1 ? t.rodape : t.fora; case '+' -> j == 1 ? t.rodape : t.dentro; case 'P' -> t.moldura; case 'o' -> j == 2 || j == 3 ? t.janela : j == 1 ? t.rodape : t.fora; case 'O' -> j < h ? t.janela : t.fora; case 'D' -> j > 3 ? t.dentro : 0; default -> 0; }; if (w == t.janela && w != 0) set(x, y + j, z, w); else ps(x, y + j, z, w); } map(x, z, 4); } }
    static void map(int x, int z, int v) { if (x >= -R && x <= R && z >= -R && z <= R) map[x + R][z + R] = (byte) v; }
    /** A flight of n steps that climbs towards d, w wide (to the right of d): the first step stands on y + 1. What is over it is cleared, what is under it is filled. */
    static void lance(int x, int y, int z, int d, int n, int w, String degrau, short cheio) { int rx = -DZ[d], rz = DX[d]; for (int i = 0; i < n; i++) for (int a = 0; a < w; a++) { int X = x + DX[d] * i + rx * a, Z = z + DZ[d] * i + rz * a, Y = y + 1 + i; for (int k = Y + 1; k <= Y + 4; k++) set(X, k, Z, (short) 0); set(X, Y, Z, deg(degrau, d)); if (i > 0) set(X, Y - 1, Z, cheio); } }
    static String face(int d) { return "[facing=" + DN[d] + "]"; }
    static void bau(int x, int y, int z, int d) { set(x, y, z, p("chest[facing=" + DN[d] + ",type=single,waterlogged=false]")); }
    /** A real bed: x z is the pillow, d where the pillow points to. */
    static void cama(int x, int y, int z, int d, String cor) { set(x, y, z, p(cam(cor, d, true))); set(x - DX[d], y, z - DZ[d], p(cam(cor, d, false))); }
    static void porta(int x, int y, int z, int d, String tipo, boolean aberta) { for (int i = 0; i < 2; i++) set(x, y + i, z, p(tipo + "_door[facing=" + DN[d] + ",half=" + (i == 0 ? "lower" : "upper") + ",hinge=left,open=" + aberta + ",powered=false]")); }
    static void lamp(int x, int y, int z, short b, int r, int g, int bl) { set(x, y, z, b); light(x, y - 1, z, r, g, bl); }
    /** Even light in the air of a box, as the invisible light blocks of the mod give. */
    static void clareia(int x0, int y0, int z0, int x1, int y1, int z1, int passo, int r, int g, int b) { for (int x = x0; x <= x1; x += passo) for (int z = z0; z <= z1; z += passo) for (int y = y0; y <= y1; y += passo) if (get(x, y, z) == 0) light(x, y, z, r, g, b); }
    static void sala(double x, double y, double z) { MAIS.computeIfAbsent("salas", k -> new ArrayList<>()).add(new double[] {x + .5, y, z + .5}); }
    /** Land from a height: grass over dirt over stone, and the top as t says (0 = grass). */
    interface Alt { double h(int x, int z); } interface Topo { short t(int x, int z, int h, int degrau); }
    static void terra(Alt f, Topo t, short rocha) { short di = p("dirt"), gr = p("grass_block[snowy=false]"); for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) alt[x + R][z + R] = Math.floor(f.h(x, z)); for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { int h = hy(x, z), d = 0; for (int k = 0; k < 4; k++) d = Math.max(d, h - hy(Math.max(-R, Math.min(R, x + DX[k])), Math.max(-R, Math.min(R, z + DZ[k])))); short w = t.t(x, z, h, d); for (int y = Y0; y <= h; y++) set(x, y, z, y == h ? w != 0 ? w : d > 2 ? rocha : gr : y > h - 3 && d < 3 ? di : rocha); } }
    /** Takes away what touches nothing that stands on the ground. */
    static void limpa() { boolean[] v = new boolean[vox.length]; int[] q = new int[1 << 16]; int a = 0, b = 0, H = Y1 - Y0 + 1, n = 0; for (int x = 0; x < N; x++) for (int z = 0; z < N; z++) { int i = (x * N + z) * H; if (vox[i] != 0) { v[i] = true; if (b == q.length) q = Arrays.copyOf(q, b * 2); q[b++] = i; } } while (a < b) { int i = q[a++], y = i % H, z = i / H % N, x = i / H / N; for (int p = -1; p <= 1; p++) for (int r = -1; r <= 1; r++) for (int s = -1; s <= 1; s++) { int X = x + p, Y = y + r, Z = z + s; if (X < 0 || Z < 0 || Y < 0 || X >= N || Z >= N || Y >= H) continue; int j = (X * N + Z) * H + Y; if (v[j] || vox[j] == 0) continue; v[j] = true; if (b == q.length) q = Arrays.copyOf(q, b * 2); q[b++] = j; } } for (int i = 0; i < vox.length; i++) if (vox[i] != 0 && !v[i]) { vox[i] = 0; n++; } System.out.println(n + " blocos soltos tirados"); }
}
