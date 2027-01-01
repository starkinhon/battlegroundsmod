package com.starkinhon.battlegroundsmod.world;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** What every place made from zero for the 3D preview shares: the blocks, noise, signs, plants, rock, people's ways and the file that the page reads.
 *  A place extends this, builds in roda(...) and is run by monta.py. People stand at y 1 where the ground is at y 0; x east, z south. Nothing of the game in here. */
public class Mundo {
    static final String M = "soulsbattlegrounds:";
    static final List<String> PAL = new ArrayList<>(List.of("air")); static final Map<String, Short> ID = new HashMap<>(Map.of("air", (short) 0));
    static short p(String s) { return ID.computeIfAbsent(s, k -> { PAL.add(k); return (short) (PAL.size() - 1); }); }
    static short m(String s) { return p(M + s); }
    static int R, Y0, Y1, N; static short[] vox; static double[][] alt; static byte[][] map; // alt: the ground's top block; map: what the place keeps the plants out of
    static int at(int x, int y, int z) { return ((x + R) * N + z + R) * (Y1 - Y0 + 1) + y - Y0; }
    static boolean ok(int x, int y, int z) { return x >= -R && x <= R && z >= -R && z <= R && y >= Y0 && y <= Y1; }
    static void set(int x, int y, int z, short b) { if (ok(x, y, z)) vox[at(x, y, z)] = b; }
    static void put(int x, int y, int z, short b) { if (ok(x, y, z) && vox[at(x, y, z)] == 0) vox[at(x, y, z)] = b; }
    static short get(int x, int y, int z) { return ok(x, y, z) ? vox[at(x, y, z)] : 0; }
    static void box(int x0, int y0, int z0, int x1, int y1, int z1, short b) { for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) for (int y = y0; y <= y1; y++) set(x, y, z, b); }
    static int hi(int... v) { int h = 0x9E3779B9; for (int a : v) { h ^= a * 0x85EBCA6B; h = Integer.rotateLeft(h, 13) * 0xC2B2AE35; h ^= h >>> 15; } return h & 0x7fffffff; }
    static double hd(int... v) { return hi(v) / 2147483648.0; }
    static final int[] DX = {0, 1, 0, -1}, DZ = {-1, 0, 1, 0}; static final String[] DN = {"north", "east", "south", "west"};
    static double suave(double a, double b, double v) { double t = Math.max(0, Math.min(1, (v - a) / (b - a))); return t * t * (3 - 2 * t); }
    static double ruido(double x, double z, int s) { int i = (int) Math.floor(x), k = (int) Math.floor(z); double a = x - i, b = z - k; a = a * a * (3 - 2 * a); b = b * b * (3 - 2 * b); return ((hd(i, k, s) * (1 - a) + hd(i + 1, k, s) * a) * (1 - b) + (hd(i, k + 1, s) * (1 - a) + hd(i + 1, k + 1, s) * a) * b) * 2 - 1; }
    static double onda(double x, double z, double t, int o, int s) { double v = 0, a = 1, n = 0; for (int i = 0; i < o; i++) { v += a * ruido(x / t, z / t, s + i * 31); n += a; a *= .5; t *= .5; } return v / n; }
    record Sign(int w, int h, int r, int g, int b, char k, String t) {}
    static final List<Sign> SIGNS = new ArrayList<>(); static final List<double[]> PANELS = new ArrayList<>(), CARS = new ArrayList<>(), VOLTAS = new ArrayList<>(), PARADOS = new ArrayList<>(); static final List<int[]> LIGHTS = new ArrayList<>();
    static void light(int x, int y, int z, int r, int g, int b) { LIGHTS.add(new int[] {x, y, z, r, g, b}); }
    static int ux(int d) { return d == 0 ? -1 : d == 2 ? 1 : 0; } static int uz(int d) { return d == 1 ? -1 : d == 3 ? 1 : 0; }
    static void panel(int x, int y, int z, int d, int w, int h, int id) {
        double e = .05, ox = d == 0 ? x + 1 : d == 1 ? x + 1 + e : d == 2 ? x : x - e, oz = d == 0 ? z - e : d == 1 ? z + 1 : d == 2 ? z + 1 + e : z; PANELS.add(new double[] {ox, y, oz, d, w, h, id}); Sign s = SIGNS.get(id); double q = 11. / Math.max(60, Math.max(s.r, Math.max(s.g, s.b)));
        for (int a = 1; a < w; a += 3) for (int k = 1; k <= h; k += 3) light(x + ux(d) * a + DX[d], y + k - 1, z + uz(d) * a + DZ[d], (int) (s.r * q), (int) (s.g * q), (int) (s.b * q));
    }
    static int sign(String t) { for (int i = 0; i < SIGNS.size(); i++) if (SIGNS.get(i).t.equals(t)) return i; throw new IllegalStateException(t); }
    static int sign(char k, int seed) { List<Integer> l = new ArrayList<>(); for (int i = 0; i < SIGNS.size(); i++) if (SIGNS.get(i).k == k) l.add(i); return l.get(hi(seed, 77) % l.size()); }
    static double seg(double x, double z, double[][] l) { double b = 1e9; for (int i = 0; i + 1 < l.length; i++) { double ax = l[i][0], az = l[i][1], dx = l[i + 1][0] - ax, dz = l[i + 1][1] - az, t = Math.max(0, Math.min(1, ((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz))); b = Math.min(b, Math.hypot(x - ax - dx * t, z - az - dz * t)); } return b; }
    static double[][] liso(double[][] p) { for (int k = 0; k < 3; k++) { List<double[]> q = new ArrayList<>(); q.add(p[0]); for (int i = 0; i + 1 < p.length; i++) { double[] a = p[i], b = p[i + 1]; if (i > 0) q.add(new double[] {a[0] * .75 + b[0] * .25, a[1] * .75 + b[1] * .25}); if (i + 2 < p.length) q.add(new double[] {a[0] * .25 + b[0] * .75, a[1] * .25 + b[1] * .75}); } q.add(p[p.length - 1]); p = q.toArray(new double[0][]); } return p; }
    static double frac(double v) { return v - Math.floor(v); }
    static final double G = Math.PI / 180;
    static double ang(double x, double z) { return Math.toDegrees(Math.atan2(z, x)); }
    static double dif(double a, double b) { double d = (a - b) % 360; if (d > 180) d -= 360; if (d < -180) d += 360; return d; }
    static double ruido3(double x, double y, double z, int s) { int i = (int) Math.floor(x), j = (int) Math.floor(y), k = (int) Math.floor(z); double a = x - i, b = y - j, c = z - k; a = a * a * (3 - 2 * a); b = b * b * (3 - 2 * b); c = c * c * (3 - 2 * c); double v = 0; for (int q = 0; q < 8; q++) v += hd(i + (q & 1), j + (q >> 1 & 1), k + (q >> 2), s) * ((q & 1) == 0 ? 1 - a : a) * ((q & 2) == 0 ? 1 - b : b) * ((q & 4) == 0 ? 1 - c : c); return v * 2 - 1; }
    static double h(int x, int z) { return x < -R || z < -R || x > R || z > R ? 0 : alt[x + R][z + R]; }
    static int hy(int x, int z) { return (int) Math.floor(h(x, z)); }
    static byte g(int x, int z) { return x < -R || x > R || z < -R || z > R ? 1 : map[x + R][z + R]; }
    static void guarda(double cx, double cz, double r) { for (int x = (int) (cx - r); x <= cx + r; x++) for (int z = (int) (cz - r); z <= cz + r; z++) if (Math.hypot(x - cx, z - cz) <= r && g(x, z) == 0) map[x + R][z + R] = 1; }
    static short F1, F2, F3, TR, TR2, TC, CO, CO2;
    static boolean livre(int x, int y, int z) { return get(x, y, z) == 0; }
    static void bola(double cx, double cy, double cz, double r, double e, short a, short b, int s) { for (int x = (int) Math.floor(cx - r - 1); x <= cx + r + 1; x++) for (int y = (int) Math.floor(cy - r * e - 1); y <= cy + r * e + 1; y++) for (int z = (int) Math.floor(cz - r - 1); z <= cz + r + 1; z++) { double d = Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy) / (e * e) + (z - cz) * (z - cz)) / r + .16 * (hd(x, y, z, s) - .5); if (d < 1) put(x, y, z, (y - cy) / (r * e) + .5 * (hd(x / 2, y / 2, z / 2, s) - .5) > .18 ? b : a); } }
    static void arvore(int x, int y, int z, int H, double q, int s) { // the round tree of the anime: a short trunk that forks, three to five balls of leaves, lit from above
        int t = hi(s, 1) % 5; short a = t == 0 ? F3 : F1, b = t == 0 ? F1 : F2; for (int j = 0; j < H; j++) set(x, y + j, z, TR); if (H > 5) for (int d = 0; d < 4; d++) if (hd(s, d, 2) < .6) put(x + DX[d], y, z + DZ[d], TR); double w = hd(s, 3) * 6.28; int n = 3 + hi(s, 4) % 3;
        for (int i = 0; i < n; i++) { double an = w + i * 6.283 / n, dd = q * .72, bx = x + Math.cos(an) * dd, bz = z + Math.sin(an) * dd, by = y + H - .5 + hd(s, i, 5) * q * .5; for (double k = 0; k < 1; k += .2) { int px = (int) Math.round(x + (bx - x) * k), pz = (int) Math.round(z + (bz - z) * k), py = (int) Math.round(y + H - 2 + k * 2); if (livre(px, py, pz)) set(px, py, pz, TR); } bola(bx, by, bz, q * (.72 + .2 * hd(s, i, 6)), .78, a, b, s + i); }
        bola(x, y + H + q * .55, z, q * .95, .8, a, b, s + 9);
    }
    static void cipreste(int x, int y, int z, int H, double q, int s) { for (int j = 0; j < 3; j++) set(x, y + j, z, TR2); for (int j = 2; j < H; j++) { double f = (j - 2.) / (H - 2), r = q * Math.pow(Math.sin(Math.min(1, f * 1.7 + .25) * Math.PI / 2), .7) * (1 - Math.pow(f, 2.2)) + .35; for (int a = -4; a <= 4; a++) for (int b = -4; b <= 4; b++) if (Math.hypot(a, b) < r + .35 * (hd(x + a, j, z + b, s) - .5)) put(x + a, y + j, z + b, hd(a, j / 2, b, s) < .4 ? F1 : F3); } }
    static void palma(int x, int y, int z, int H, double way, int s) { // leaning coconut palm, seven drooping fronds
        double l = H * .22; int px = x, pz = z; for (int j = 0; j <= H; j++) { double f = j / (double) H; px = (int) Math.round(x + Math.cos(way) * l * f * f); pz = (int) Math.round(z + Math.sin(way) * l * f * f); set(px, y + j, pz, TC); } int ty = y + H; set(px, ty + 1, pz, CO2);
        for (int i = 0; i < 8; i++) { double a = i * .785 + hd(s, 1); double L = 4.6 + hd(s, i) * 1.6; for (double k = .7; k <= L; k += .5) { double h = 1.7 * Math.sin(k / L * 2.5) - k * k * .11; int fx = (int) Math.round(px + Math.cos(a) * k), fz = (int) Math.round(pz + Math.sin(a) * k), fy = (int) Math.round(ty + h); put(fx, fy, fz, i % 2 == 0 ? CO : CO2); if (k > 1.2 && k < L - .8) { put((int) Math.round(fx + Math.cos(a + 1.57)), fy, (int) Math.round(fz + Math.sin(a + 1.57)), CO); } } }
        for (int d = 0; d < 4; d++) if (hd(s, d, 7) < .6) put(px + DX[d], ty - 1, pz + DZ[d], p("brown_terracotta"));
    }
    static void arbusto(int x, int y, int z, double q, int s) { bola(x, y + .2, z, q, .95, F1, F2, s); }
    static boolean vago(int x, int z, int q) { int y = hy(x, z); for (int a = -q; a <= q; a++) for (int b = -q; b <= q; b++) if (g(x + a, z + b) != 0 || Math.abs(a) + Math.abs(b) < 3 && (get(x + a, y + 1, z + b) != 0 || Math.abs(hy(x + a, z + b) - y) > 2)) return false; return ok(x, y, z); }
    /** A boulder that sits in the ground: uneven ball of the given blocks. */
    static void pedra(double cx, double cy, double cz, double q, int s, short... b) { int r = (int) Math.ceil(q * 1.5); for (int i = -r; i <= r; i++) for (int j = -r; j <= r; j++) for (int k = -r; k <= r; k++) { int x = (int) Math.floor(cx) + i, y = (int) Math.floor(cy) + j, z = (int) Math.floor(cz) + k; if (Math.sqrt(i * i / 1.25 + j * j * 1.35 + k * k) + q * .42 * ruido3(x / (q * .8), y / (q * .8), z / (q * .8), s) < q) set(x, y, z, b[(int) (frac(y * .29 + .35 * ruido(x / 5., z / 5., s + 3) + 9) * b.length)]); } }
    /** A limb between points: each point x y z radius. */
    static void viga(short b, double[]... p) { for (int i = 0; i + 1 < p.length; i++) { double[] a = p[i], c = p[i + 1]; double L = Math.sqrt((c[0] - a[0]) * (c[0] - a[0]) + (c[1] - a[1]) * (c[1] - a[1]) + (c[2] - a[2]) * (c[2] - a[2])); int n = (int) Math.ceil(L * 2) + 1; for (int k = 0; k <= n; k++) { double t = k / (double) n, x = a[0] + (c[0] - a[0]) * t, y = a[1] + (c[1] - a[1]) * t, z = a[2] + (c[2] - a[2]) * t, r = a[3] + (c[3] - a[3]) * t; int q = (int) Math.ceil(r); for (int u = -q; u <= q; u++) for (int v = -q; v <= q; v++) for (int w = -q; w <= q; w++) if (u * u + v * v + w * w <= r * r + .01) set((int) Math.round(x + u), (int) Math.round(y + v), (int) Math.round(z + w), b); } } }
    // ---- pieces written by pecas.py
    static final Map<String, List<int[]>> PEC = new HashMap<>();
    static boolean brilha(String s) { return s.contains("lantern") || s.contains("froglight") || s.contains("glowstone") || s.contains("end_rod") || s.contains("torch") || s.contains("lava") || s.contains("shroomlight") || s.contains("magma") || s.contains("campfire") || s.contains("lit=true"); }
    static void junta(String n, int x, int y, int z) { junta(n, x, y, z, 0); }
    /** giro: quarter turns clockwise seen from above. */
    static void junta(String n, int x, int y, int z, int giro) { for (int[] q : PEC.get(n)) { int a = q[0], b = q[2]; for (int k = 0; k < giro; k++) { int t = a; a = -b; b = t; } String s = gira(PAL.get(q[3]), giro); if (s.startsWith("light[")) { light(x + a, y + q[1], z + b, 14, 13, 11); continue; } set(x + a, y + q[1], z + b, s.equals("air") ? 0 : p(s)); if (brilha(s)) { boolean frio = s.contains("sea_") || s.contains("soul") || s.contains("pearl") || s.contains("verdant"); light(x + a, y + q[1] + (s.contains("hanging=true") ? -1 : 0), z + b, frio ? 13 : 15, frio ? 15 : 13, frio ? 15 : 9); } } }
    static String gira(String s, int g) { if (g % 4 == 0 || !s.contains("[")) return s; String r = s; for (int d = 0; d < 4; d++) r = r.replace("=" + DN[d], "=@" + (d + g) % 4); for (int d = 0; d < 4; d++) r = r.replace("=@" + d, "=" + DN[d]); if (g % 2 == 1) r = r.replace("axis=x", "axis=#").replace("axis=z", "axis=x").replace("axis=#", "axis=z"); return r; }
    // ---- who walks: closed ways over the ground itself; a way is [pace, x, y, z, ...]
    static boolean leve(int x, int y, int z) { short b = get(x, y, z); if (b == 0) return true; String s = PAL.get(b); return s.contains("carpet") || s.contains("grass") && !s.contains("block") && !s.contains("namek") || s.contains("dandelion") || s.contains("tulip") || s.contains("allium") || s.contains("orchid") || s.contains("bluet") || s.contains("daisy") || s.contains("poppy") || s.contains("cornflower") || s.contains("petals") || s.contains("fern") || s.contains("pressure_plate"); }
    static boolean agua(int x, int y, int z) { short b = get(x, y, z); return b != 0 && PAL.get(b).contains("water"); }
    /** Where the feet are at this column, looking from y up and down by q blocks; -99 if nobody fits. */
    static int pe(double x, double y, double z, int q) { int X = (int) Math.floor(x), Z = (int) Math.floor(z); for (int k = 0; k <= q; k++) for (int s = -1; s <= 1; s += 2) { int Y = (int) Math.round(y) + k * s; if (ok(X, Y, Z) && ok(X, Y - 1, Z) && !leve(X, Y - 1, Z) && !agua(X, Y - 1, Z) && leve(X, Y, Z) && leve(X, Y + 1, Z)) return Y; } return -99; }
    static double alto(double x, double y, double z) { double m = -99; for (double a = -.3; a < .4; a += .6) for (double b = -.3; b < .4; b += .6) { int q = pe(x + a, y, z + b, 1); if (q == -99) return -99; m = Math.max(m, q - meio(get((int) Math.floor(x + a), q - 1, (int) Math.floor(z + b)))); } return m; }
    static double meio(short b) { String s = PAL.get(b); return s.contains("slab") && s.contains("type=bottom") ? .5 : s.contains("path") || s.contains("farmland") ? .06 : 0; }
    /** Two lanes along points x z (the height follows the ground from y0), broken where the way closes. */
    static int trilha(double y0, double lar, double passo, double[]... pts) { double[][] c = liso(pts); List<double[]> q = new ArrayList<>(); double y = y0; int feito = 0; for (int i = 0; i + 1 < c.length; i++) { double L = Math.hypot(c[i + 1][0] - c[i][0], c[i + 1][1] - c[i][1]); int n = Math.max(1, (int) Math.round(L / .5)); for (int k = 0; k < n; k++) { double t = k / (double) n, x = c[i][0] + (c[i + 1][0] - c[i][0]) * t, z = c[i][1] + (c[i + 1][1] - c[i][1]) * t, dx = (c[i + 1][0] - c[i][0]) / L, dz = (c[i + 1][1] - c[i][1]) / L; double a = alto(x - dz * lar, y, z + dx * lar), b = alto(x + dz * lar, y, z - dx * lar), m = alto(x, y, z); boolean bom = a > -90 && b > -90 && m > -90; if (bom) { q.add(new double[] {x - dz * lar, a, z + dx * lar, x + dz * lar, b, z - dx * lar}); y = m; } if (!bom || i + 2 == c.length && k == n - 1) { feito += fecha(q, passo); q.clear(); int p2 = pe(x, y, z, 6); if (p2 > -90) y = p2; } } } return feito; }
    static int fecha(List<double[]> q, double passo) { if (q.size() < 16) return 0; List<Double> l = new ArrayList<>(List.of(passo)); for (int k = 0; k < q.size(); k += 2) for (int j = 0; j < 3; j++) l.add(q.get(k)[j]); for (int k = q.size() - 1; k >= 0; k -= 2) for (int j = 3; j < 6; j++) l.add(q.get(k)[j]); VOLTAS.add(l.stream().mapToDouble(d -> d).toArray()); return q.size() / 2; }
    static boolean parado(double x, double y, double z, double tx, double tz) { double a = alto(x, y, z); if (a < -90) return false; for (double[] p : PARADOS) if (Math.hypot(p[0] - x, p[2] - z) < .85 && Math.abs(p[1] - a) < 2) return false; PARADOS.add(new double[] {x, a, z, Math.atan2(tx - x, tz - z)}); return true; }
    // ---- the place for a fight and the marks that the game's code looks for
    static final Map<String, double[]> MARCAS = new LinkedHashMap<>(); static final Map<String, List<double[]>> MAIS = new LinkedHashMap<>();
    static void marca(String n, double x, double y, double z, double giro) { MARCAS.put(n, new double[] {x, y, z, giro}); }
    /** Says how good the fight's floor is: how many columns are flat at y and open to the sky. */
    static void mede(String n, double cx, int y, double cz, double r) { int t = 0, p = 0, c = 0; for (int x = (int) (cx - r); x <= cx + r; x++) for (int z = (int) (cz - r); z <= cz + r; z++) if (Math.hypot(x - cx, z - cz) <= r) { t++; if (get(x, y - 1, z) != 0 && !leve(x, y - 1, z) && leve(x, y, z) && leve(x, y + 1, z)) p++; boolean a = true; for (int k = y + 2; k <= Y1 && a; k++) a = get(x, k, z) == 0; if (a) c++; } System.out.printf(Locale.ROOT, "luta %s: centro %.0f %d %.0f raio %.0f, plano %.1f%%, ceu %.1f%%%n", n, cx, y, cz, r, 100. * p / t, 100. * c / t); }
    interface Obra { void faz() throws Exception; }
    static void roda(String[] a, int half, int y0, int y1, Obra obra) throws Exception {
        for (String l : Files.readAllLines(Path.of(a[0]))) { String[] q = l.split(" "); SIGNS.add(new Sign(Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]), Integer.parseInt(q[4]), Integer.parseInt(q[5]), q[6].charAt(0), q[9])); }
        R = half; Y0 = y0; Y1 = y1; N = 2 * R + 1; vox = new short[N * N * (Y1 - Y0 + 1)]; map = new byte[N][N]; alt = new double[N][N]; long t = System.nanoTime(); List<int[]> cur = null;
        for (String l : Files.readAllLines(Path.of(a[1]))) { String[] q = l.split(" ", 4); if (q[0].equals("P")) PEC.put(q[1], cur = new ArrayList<>()); else cur.add(new int[] {Integer.parseInt(q[0]), Integer.parseInt(q[1]), Integer.parseInt(q[2]), q[3].startsWith("iron_bars") ? m("guarda_corpo_de_metal") : q[3].contains("_fence[") || q[3].endsWith("_fence") ? m("guarda_corpo_de_madeira") : p(q[3])}); }
        F1 = m("folhas_da_folha_cheia"); F2 = m("folhas_da_folha_clara_cheia"); F3 = m("folhas_da_folha_escura_cheia"); TR = p("oak_log[axis=y]"); TR2 = p("spruce_log[axis=y]"); TC = m("tronco_de_coqueiro"); CO = m("folha_de_coqueiro"); CO2 = m("folha_de_coqueiro_clara");
        obra.faz();
        try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[2]), 1 << 20))) { o.writeInt(R); o.writeInt(Y0); o.writeInt(Y1); o.writeInt(PAL.size()); for (String s : PAL) o.writeUTF(s); byte[] b = new byte[vox.length * 2]; for (int i = 0; i < vox.length; i++) { b[i * 2] = (byte) (vox[i] >> 8); b[i * 2 + 1] = (byte) vox[i]; } o.write(b); o.writeInt(LIGHTS.size()); for (int[] l : LIGHTS) for (int v : l) o.writeInt(v); }
        try (DataOutputStream o = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(a[2] + ".alt"), 1 << 20))) { for (double[] l : alt) for (double v : l) o.writeFloat((float) v); }
        StringBuilder j = new StringBuilder("{"); lista(j, "paineis", PANELS); lista(j, "voltas", VOLTAS); lista(j, "parados", PARADOS); for (var e : MAIS.entrySet()) lista(j, e.getKey(), e.getValue()); j.append("\"marcas\":{"); int k = 0; for (var e : MARCAS.entrySet()) { double[] v = e.getValue(); j.append(k++ > 0 ? "," : "").append('"').append(e.getKey()).append("\":[").append(v[0]).append(',').append(v[1]).append(',').append(v[2]).append(',').append(v[3]).append(']'); } j.append("},\"y0\":").append(Y0).append(",\"raio\":").append(R).append("}"); Files.writeString(Path.of(a[2] + ".json"), j.toString());
        System.out.println(PAL.size() + " blocos diferentes, " + PANELS.size() + " placas, " + LIGHTS.size() + " luzes, " + VOLTAS.size() + " voltas, " + PARADOS.size() + " parados, " + (System.nanoTime() - t) / 1000000 + " ms");
    }
    static void lista(StringBuilder j, String n, List<double[]> l) { j.append('"').append(n).append("\":["); for (int i = 0; i < l.size(); i++) { j.append(i > 0 ? ",[" : "["); double[] v = l.get(i); for (int k = 0; k < v.length; k++) { if (k > 0) j.append(','); double q = Math.round(v[k] * 1000) / 1000.; if (q == (long) q) j.append((long) q); else j.append(q); } j.append(']'); } j.append("],"); }
}
