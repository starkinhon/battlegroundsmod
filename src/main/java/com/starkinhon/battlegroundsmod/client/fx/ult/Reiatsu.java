// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.function.IntFunction;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.Warm;
import com.starkinhon.battlegroundsmod.client.fx.ult.AtoAizen.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.AtoAizen.Peca;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

// The one skin of Aizen's whole kit, as in the approved preview (forja/aizen-remake/site/golpes/reiatsu.js): threads, embers,
// lightning with a body, balls of painted light and glass that breaks into true shards. The palettes (uPal): 0 reiatsu,
// 1 blue (Sokatsui), 2 gold (Raikoho), 3 amber (Fragor), 4 magenta edged in blue (Hado 99), 5 pearl (Hogyoku), 6 blue light (Danku).
// Same dice, same order and same numbers as the page, so every piece falls where it falls there.
final class Reiatsu {
    private Reiatsu() {
    }

    // the page's hash of a number
    static float ha(double n) {
        double s = Math.sin(n * 127.1 + 311.7) * 43758.5453;
        return (float) (s - Math.floor(s));
    }

    // one way out of eight thousand, even all round
    static Vector3f un(Sorte r) {
        double a = r.d() * 6.283, y = r.d() * 2 - 1, q = Math.sqrt(1 - y * y);
        return new Vector3f((float) (Math.cos(a) * q), (float) y, (float) (Math.sin(a) * q));
    }

    // medium quality: every other one is left out
    static boolean leve() {
        return FxConfig.effectQuality() < 2;
    }

    // ---------- threads ----------

    // a to b, turning giro on the way; t = when it leaves, dura = how long it lives, comp = how long it is, g = how thick
    record Fio(Vector3f a, Vector3f b, float giro, float t, float dura, float comp, float g) {
    }

    static final class Fios {
        final Peca m;
        private final float ini, fim;

        Fios(AtoAizen ato, Espaco e, List<Fio> l, int voltas, float sem, boolean presa, float frio, int pal) {
            int ns = leve() ? voltas * 2 / 3 : voltas, passo = leve() ? 2 : 1, n = (l.size() + passo - 1) / passo, o = 0;
            float[] a = new float[n * 4], b = new float[n * 4], c = new float[n * 4];
            float de = 1e9f, ate = -1e9f;
            for (int i = 0; i < l.size(); i += passo, o += 4) {
                Fio f = l.get(i);
                quatro(a, o, f.a.x, f.a.y, f.a.z, ha(i * 1.37 + sem + 2));
                quatro(b, o, f.b.x, f.b.y, f.b.z, f.giro);
                quatro(c, o, f.t, f.dura, f.comp, f.g);
                de = Math.min(de, f.t);
                ate = Math.max(ate, f.t + f.dura);
            }
            ini = de;
            fim = ate;
            m = ato.bota("aizen_fio", tubo(ns, 6).each(3, 4, a).each(5, 4, b).each(4, 4, c), n, UltGl.SOLIDA, 7, e);
            m.u.set("uPresa", presa ? 1 : 0).set("uFrio", frio).set("uPal", pal).set("uAlvo", 0, 0, 0);
        }

        void em(float t) {
            m.ve = t > ini && t < fim;
            m.u.set("uK", t);
        }

        void em(float t, Vector3f alvo) {
            em(t);
            m.u.set("uAlvo", alvo.x, alvo.y, alvo.z);
        }
    }

    // ---------- embers ----------

    // p, going v; vai = how much it wanders
    record Brasa(Vector3f p, Vector3f v, float t, float dura, float g, float vai) {
    }

    static final class Brasas {
        final Peca m;
        private final float ini, fim;

        Brasas(AtoAizen ato, Espaco e, List<Brasa> l, float sobe, float sem, float fica, int pal) {
            int passo = leve() ? 2 : 1, n = (l.size() + passo - 1) / passo, o = 0;
            float[] a = new float[n * 4], b = new float[n * 4], c = new float[n * 3];
            float de = 1e9f, ate = -1e9f;
            for (int i = 0; i < l.size(); i += passo, o++) {
                Brasa f = l.get(i);
                quatro(a, o * 4, f.p.x, f.p.y, f.p.z, ha(i * 2.11 + sem + 5));
                quatro(b, o * 4, f.v.x, f.v.y, f.v.z, f.t);
                c[o * 3] = f.dura;
                c[o * 3 + 1] = f.g;
                c[o * 3 + 2] = f.vai;
                de = Math.min(de, f.t);
                ate = Math.max(ate, f.t + f.dura);
            }
            ini = de;
            fim = ate;
            Mesh g = new Mesh(new int[] {0, 2, 4, 0, 4, 3, 0, 3, 5, 0, 5, 2, 1, 2, 5, 1, 5, 3, 1, 3, 4, 1, 4, 2}).data(0, 3, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1, 0, 0, 0, 1, 0, 0, -1);
            m = ato.bota("aizen_brasa", g.each(3, 4, a).each(5, 4, b).each(4, 3, c), n, UltGl.SOLIDA, 8, e);
            m.u.set("uSobe", sobe).set("uFica", fica).set("uPal", pal);
        }

        void em(float t) {
            m.ve = t > ini && t < fim;
            m.u.set("uK", t);
        }
    }

    private static void quatro(float[] a, int o, float x, float y, float z, float w) {
        a[o] = x;
        a[o + 1] = y;
        a[o + 2] = z;
        a[o + 3] = w;
    }

    // ---------- lightning ----------

    // gal > 0: a branch off the main one, as faint as it says
    record Galho(List<Vector3f> pts, float w, boolean ponta, float gal) {
    }

    // Every crack draws a new one, that thickens, splits and breaks to pieces.
    static final class Raio {
        final Peca m;
        private final int max;
        private final float[] p, d, k;
        private int ep = Integer.MIN_VALUE;

        Raio(AtoAizen ato, Espaco e, int pontos, int pal, int ordem) {
            max = pontos;
            p = new float[max * 12];
            d = new float[max * 12];
            k = new float[max * 16];
            int[] ix = new int[(max - 1) * 24];
            int o = 0;
            for (int i = 0; i < max - 1; i++) {
                for (int j = 0; j < 4; j++) {
                    int a = i * 4 + j, b = i * 4 + (j + 1) % 4;
                    ix[o++] = a;
                    ix[o++] = a + 4;
                    ix[o++] = b;
                    ix[o++] = b;
                    ix[o++] = a + 4;
                    ix[o++] = b + 4;
                }
            }
            m = ato.bota("aizen_raio", new Mesh(ix).data(0, 3, p).data(4, 3, d).data(6, 4, k), 0, UltGl.SOLIDA, ordem, e);
            m.u.set("uPal", pal).set("uW", 1).set("uMor", 0).set("uH", 0);
        }

        // ep = which crack it is, faz = who draws its branches
        void em(int ep, IntFunction<List<Galho>> faz, float w, float mor, float h) {
            m.ve = w > 0 && mor < 1;
            if (!m.ve) {
                return;
            }
            m.u.set("uW", w).set("uMor", mor).set("uH", h);
            if (this.ep == ep) {
                return;
            }
            this.ep = ep;
            int v = 0, vp = 0;
            Vector3f t = new Vector3f(), x = new Vector3f(), y = new Vector3f(), q = new Vector3f();
            for (Galho b : faz.apply(ep)) {
                int n = b.pts.size();
                if (v + n + 1 > max) {
                    break;
                }
                float l = 0, cor = vp % 97 / 97f;
                // one strip of points for all of them: from the end of one to the start of the next it has no width
                poe(v++, b.pts.get(0), null, null, 0, 0, cor, b.gal);
                for (int i = 0; i < n; i++) {
                    Vector3f a = b.pts.get(i);
                    t.set(b.pts.get(Math.min(n - 1, i + 1))).sub(b.pts.get(Math.max(0, i - 1))).normalize();
                    q.set(Math.abs(t.y) > .93f ? 1 : 0, Math.abs(t.y) > .93f ? 0 : 1, 0).cross(t, x).normalize();
                    t.cross(x, y);
                    if (i > 0) {
                        l += a.distance(b.pts.get(i - 1));
                    }
                    float s = i / (float) (n - 1);
                    float g = b.w * (b.gal > 0 ? (float) Math.pow(1 - s, .7) : b.ponta ? 1 - .8f * s : 1) * (.62f + .75f * ha(i * 3.1 + vp * .37 + ep));
                    poe(v++, a, x, y, i == 0 && b.gal > 0 ? g * .5f : i == n - 1 ? 0 : g, l, cor, b.gal);
                }
                vp += n * 4;
            }
            m.m.usa = Math.max(0, v - 1) * 24;
            m.m.change(0, Math.max(1, v) * 12);
            m.m.change(4, Math.max(1, v) * 12);
            m.m.change(6, Math.max(1, v) * 16);
            m.ve = v > 1;
        }

        private void poe(int v, Vector3f a, Vector3f x, Vector3f y, float w, float l, float cor, float gal) {
            for (int j = 0; j < 4; j++) {
                int o = (v * 4 + j) * 3;
                p[o] = a.x;
                p[o + 1] = a.y;
                p[o + 2] = a.z;
                Vector3f e = x == null ? null : (j & 1) == 0 ? x : y;
                float s = j < 2 ? 1 : -1;
                d[o] = e == null ? 0 : e.x * s;
                d[o + 1] = e == null ? 1 : e.y * s;
                d[o + 2] = e == null ? 0 : e.z * s;
                quatro(k, (v * 4 + j) * 4, w, l, cor, gal);
            }
        }
    }

    // How a broken way is drawn: chato = flattened, gal = how long the branches are, piso = they never go under it
    record Quebra(boolean ponta, float chato, float gal, float piso) {
        static final Quebra SO = new Quebra(false, 1, 1, Float.NaN);
    }

    // The broken way from a to b: each fold bends its own way, the branches go forward.
    static List<Galho> quebra(Sorte r, Vector3f a, Vector3f b, double tor, double passo, int galhos, double w, Quebra o) {
        double l = a.distance(b);
        int n = (int) Math.max(3, Math.floor(l / passo + .5));
        Vector3f dir = new Vector3f(b).sub(a).normalize(), x = new Vector3f(0, 1, 0).cross(dir);
        if (x.lengthSquared() < .01f) {
            x.set(1, 0, 0);
        }
        x.normalize();
        Vector3f y = new Vector3f(dir).cross(x);
        List<Vector3f> p = new ArrayList<>();
        double ox = 0, oy = 0;
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n, k = Math.pow(Math.max(0, Math.sin(Math.PI * s)), .5);
            if (i % 3 == 0 || r.d() < .4) {
                ox = (r.d() - .5) * 2;
                oy = (r.d() - .5) * 2;
            } else {
                ox += (r.d() - .5) * .9;
                oy += (r.d() - .5) * .9;
            }
            p.add(new Vector3f(a).lerp(b, (float) s).fma((float) (ox * tor * k), x).fma((float) (oy * tor * k * o.chato), y));
        }
        List<Galho> fora = new ArrayList<>();
        fora.add(new Galho(p, (float) w, o.ponta, 0));
        for (int g = 0; g < galhos; g++) {
            Vector3f de = p.get(1 + (int) Math.floor(r.d() * (n - 2)));
            double c = l * (.10 + .20 * r.d()) * o.gal;
            Vector3f d = new Vector3f(dir).mul(.7f).fma((float) ((r.d() - .5) * 2.4), x).fma((float) ((r.d() - .5) * 2.4), y).normalize(), q = new Vector3f(de).fma((float) c, d);
            if (!Float.isNaN(o.piso)) {
                q.y = Math.max(q.y, o.piso);
            }
            Galho f = quebra(r, new Vector3f(de), q, c * .16, passo * .8, 0, w * (.30 + .3 * r.d()), Quebra.SO).get(0);
            fora.add(new Galho(f.pts, f.w, false, (float) (.6 + .4 * r.d())));
        }
        return fora;
    }

    // ---------- balls ----------

    static final class Nucleo {
        final Peca m;

        Nucleo(AtoAizen ato, Espaco e, float vel, float sem, int pal) {
            m = ato.bota("aizen_nucleo", UltGl.ball(leve() ? 8 : 12, false), 0, UltGl.SOLIDA, 7, e);
            m.u.set("uQ", vel, sem).set("uPal", pal);
        }

        void em(Vector3f p, float r, float h) {
            m.ve = r > .002f;
            m.u.set("uO", p.x, p.y, p.z, r).set("uH", h);
        }
    }

    // ---------- glass ----------

    // A mesh of shards that is the same in every attack: made once, away from the render thread, and kept. Made on the spot, it
    // froze the game for an instant each time. Its Peca must have fica on. como = the dice and whether the quality is medium.
    static final class Pronta {
        private record Feita(Mesh malha, Sorte depois) {
        }

        private final int semente;
        private final BiFunction<Sorte, Boolean, Mesh> como;
        private CompletableFuture<Feita> feita;
        private boolean leve;

        Pronta(int semente, BiFunction<Sorte, Boolean, Mesh> como) {
            this.semente = semente;
            this.como = como;
        }

        private CompletableFuture<Feita> pede() {
            boolean agora = leve();
            if (feita == null || leve != agora) {
                leve = agora;
                feita = CompletableFuture.supplyAsync(() -> {
                    Sorte r = new Sorte(semente);
                    return new Feita(como.apply(r, agora), r);
                });
            }
            return feita;
        }

        // Somebody with this soul is around (Warm).
        void aquece() {
            pede();
            Warm.add(() -> {
                Feita f = pede().getNow(null);
                if (f == null) {
                    return false;
                }
                f.malha.sobe();
                return true;
            });
        }

        Mesh malha() {
            return pede().join().malha;
        }

        // The dice as they were after the mesh, for what comes next in the attack.
        Sorte dado() {
            return pede().join().depois.igual();
        }
    }

    // A plate broken into true shards (Voronoi): c = the middle of each one, s = its dice, which part of it (0 middle, 1 rim, 2 side)
    // and its number, n = its face.
    static final class Cacos {
        final List<Float> p = new ArrayList<>(), c = new ArrayList<>(), s = new ArrayList<>(), n = new ArrayList<>();
        final List<Integer> ix = new ArrayList<>();
        // each shard's middle and dice
        final List<double[]> lista = new ArrayList<>();

        private int bota(double x, double y, double z, double nx, double ny, double nz, double cx, double cy, double se, double bd, int k0) {
            tres(p, x, y, z);
            tres(c, cx, cy, 0);
            tres(s, se, bd, k0);
            tres(n, nx, ny, nz);
            return p.size() / 3 - 1;
        }

        Mesh malha() {
            return new Mesh(inteiros(ix)).data(0, 3, soltos(p)).data(4, 3, soltos(c)).data(3, 3, soltos(s)).data(6, 3, soltos(n));
        }
    }

    static void tres(List<Float> l, double x, double y, double z) {
        l.add((float) x);
        l.add((float) y);
        l.add((float) z);
    }

    static float[] soltos(List<Float> l) {
        float[] f = new float[l.size()];
        for (int i = 0; i < f.length; i++) {
            f[i] = l.get(i);
        }
        return f;
    }

    static int[] inteiros(List<Integer> l) {
        return l.stream().mapToInt(Integer::intValue).toArray();
    }

    static Cacos cacos(Sorte r, double w, double h, int n, double fx, double fy, double esp) {
        double[][] g = new double[n][];
        for (int i = 0; i < n; i++) {
            boolean f = i < n * .62;
            double a = r.d() * 6.283, d = Math.pow(r.d(), 1.5) * .5;
            g[i] = f ? new double[] {fx + Math.cos(a) * d * w * 1.1, fy + Math.sin(a) * d * h} : new double[] {(r.d() - .5) * w, (r.d() - .5) * h};
        }
        Cacos m = new Cacos();
        for (int i = 0; i < n; i++) {
            List<double[]> q = new ArrayList<>(List.of(new double[] {-w / 2, -h / 2}, new double[] {w / 2, -h / 2}, new double[] {w / 2, h / 2}, new double[] {-w / 2, h / 2}));
            for (int j = 0; j < n && !q.isEmpty(); j++) {
                if (j == i) {
                    continue;
                }
                double mx = (g[i][0] + g[j][0]) / 2, my = (g[i][1] + g[j][1]) / 2, nx = g[j][0] - g[i][0], ny = g[j][1] - g[i][1];
                List<double[]> o = new ArrayList<>();
                for (int k = 0; k < q.size(); k++) {
                    double[] a = q.get(k), b = q.get((k + 1) % q.size());
                    double fa = (a[0] - mx) * nx + (a[1] - my) * ny, fb = (b[0] - mx) * nx + (b[1] - my) * ny;
                    if (fa <= 0) {
                        o.add(a);
                    }
                    if (fa * fb < 0) {
                        double u = fa / (fa - fb);
                        o.add(new double[] {a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u});
                    }
                }
                q = o;
            }
            if (q.size() < 3) {
                continue;
            }
            double cx = 0, cy = 0;
            for (double[] v : q) {
                cx += v[0] / q.size();
                cy += v[1] / q.size();
            }
            double se = r.d();
            int k0 = m.lista.size();
            m.lista.add(new double[] {cx, cy, se});
            for (double z : new double[] {esp, -esp}) {
                double s = Math.signum(z);
                int c0 = m.bota(cx, cy, z, 0, 0, s, cx, cy, se, 0, k0), v0 = c0 + 1;
                for (double[] a : q) {
                    m.bota(a[0], a[1], z, 0, 0, s, cx, cy, se, 1, k0);
                }
                for (int k = 0; k < q.size(); k++) {
                    m.ix.addAll(List.of(c0, v0 + k, v0 + (k + 1) % q.size()));
                }
            }
            for (int k = 0; k < q.size(); k++) {
                double[] a = q.get(k), b = q.get((k + 1) % q.size());
                double nx = b[1] - a[1], ny = a[0] - b[0], l = Math.hypot(nx, ny);
                l = l == 0 ? 1 : l;
                int v = m.bota(a[0], a[1], esp, nx / l, ny / l, 0, cx, cy, se, 2, k0);
                m.bota(b[0], b[1], esp, nx / l, ny / l, 0, cx, cy, se, 2, k0);
                m.bota(b[0], b[1], -esp, nx / l, ny / l, 0, cx, cy, se, 2, k0);
                m.bota(a[0], a[1], -esp, nx / l, ny / l, 0, cx, cy, se, 2, k0);
                m.ix.addAll(List.of(v, v + 1, v + 2, v, v + 2, v + 3));
            }
        }
        return m;
    }

    // ---------- plain shapes, bent by their shaders ----------

    // u along (0 to 1), y = the angle round it
    static Mesh tubo(int ns, int nc) {
        return grade(ns, nc, Math.PI * 2);
    }

    static Mesh chapa(int ns, int nc) {
        return grade(ns, nc, 1);
    }

    // Several sheets in one mesh, each as fine as it needs: z = which one it is.
    static Mesh folhas(int[] ns, int[] nc, float[] qual) {
        int v = 0, k = 0, o = 0, q = 0;
        for (int f = 0; f < ns.length; f++) {
            v += (ns[f] + 1) * (nc[f] + 1);
            k += ns[f] * nc[f];
        }
        float[] p = new float[v * 3];
        int[] ix = new int[k * 6];
        for (int f = 0; f < ns.length; f++) {
            int v0 = o / 3;
            for (int i = 0; i <= ns[f]; i++) {
                for (int j = 0; j <= nc[f]; j++) {
                    p[o++] = i / (float) ns[f];
                    p[o++] = j / (float) nc[f];
                    p[o++] = qual[f];
                    if (i < ns[f] && j < nc[f]) {
                        int a = v0 + i * (nc[f] + 1) + j;
                        ix[q++] = a;
                        ix[q++] = a + nc[f] + 1;
                        ix[q++] = a + 1;
                        ix[q++] = a + 1;
                        ix[q++] = a + nc[f] + 1;
                        ix[q++] = a + nc[f] + 2;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    private static Mesh grade(int ns, int nc, double volta) {
        float[] p = new float[(ns + 1) * (nc + 1) * 3];
        int[] ix = new int[ns * nc * 6];
        int o = 0, q = 0;
        for (int i = 0; i <= ns; i++) {
            for (int j = 0; j <= nc; j++) {
                p[o++] = i / (float) ns;
                p[o++] = (float) (j / (double) nc * volta);
                p[o++] = 0;
                if (i < ns && j < nc) {
                    int a = i * (nc + 1) + j;
                    ix[q++] = a;
                    ix[q++] = a + nc + 1;
                    ix[q++] = a + 1;
                    ix[q++] = a + 1;
                    ix[q++] = a + nc + 1;
                    ix[q++] = a + nc + 2;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }
}
