// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.ei;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleUnaryOperator;

import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Quaternionf;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

// What the Gear 5 moves share (forja/luffy-g5-kit g5.js): the rubber arm along any path in his own skin, fist and palm, the
// eyes of the fist, the cartoon cloud, the ring of air, the star of a blow, bolts and streaks, words and doodles.
// One of these per move going on. Everything is in the scene's own frame (feet at the start, +z ahead).
final class G5Pecas {
    static final double S = G5Boneco.S;
    static final float[] VERM = {1, .10f, .10f}, OURO = {1, .62f, .10f}, BRANCO = {1, 1, 1};
    static final ResourceLocation PALAVRAS = tex("luffy_g5_palavras"), RABISCOS = tex("luffy_ono_doodles");
    static final int KAPOW = 0, BOING = 1, KABOOM = 2, POOF = 3, WHAP = 4, BOING2 = 5, THWACK = 6, WHAM = 7;
    static final int RAIOS = 0, BRILHO = 1, SUSTO = 2, FUMACA = 3, RISCOS = 4, ESTRELA = 5, ANEL = 6;

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/fx/" + name + ".png");
    }

    // shapes that never change, kept for the next move
    private static final Map<String, Mesh> FORMAS = new HashMap<>();

    final List<Peca> pecas = new ArrayList<>();
    // the camera in the scene's frame, this frame
    final V3 cam = new V3();
    final Quaterniond camQ = new Quaterniond();

    // One thing of the scene.
    class Peca {
        final String shader;
        final Mesh mesh;
        final int modo;
        final double ordem;
        final Vals u = new Vals();
        final boolean propria;
        boolean visible;
        final V3 pos = new V3(), scale = v(1, 1, 1);
        final Quaterniond q = new Quaterniond();
        // hangs from this one
        Peca pai;
        ResourceLocation textura;

        Peca(String shader, Mesh mesh, int modo, double ordem, boolean propria) {
            this.shader = shader;
            this.mesh = mesh;
            this.modo = modo;
            this.ordem = ordem;
            this.propria = propria;
            pecas.add(this);
        }

        Matrix4f matriz() {
            Matrix4f m = pai == null ? new Matrix4f() : pai.matriz();
            return m.translate((float) pos.x, (float) pos.y, (float) pos.z).rotate(new Quaternionf((float) q.x, (float) q.y, (float) q.z, (float) q.w))
                    .scale((float) scale.x, (float) scale.y, (float) scale.z);
        }

        boolean mostra() {
            return visible && (pai == null || pai.mostra());
        }

        void textura() {
            if (textura != null) {
                UltGl.texture("uAtlas", id(textura));
            }
        }

        void desenha(Vals comum) {
            if (mesh == null) {
                return;
            }
            textura();
            u.mat("modelMatrix", matriz());
            UltGl.mesh(shader, mesh, 0, modo, comum, u);
        }

        // what it keeps on the card besides its mesh
        void livra() {
        }

        Peca some() {
            visible = false;
            return this;
        }
    }

    static int id(ResourceLocation t) {
        return Minecraft.getInstance().getTextureManager().getTexture(t).getId();
    }

    // simples: only what is solid and the words, no air nor light (simple effects with a shader pack)
    void desenha(Vals comum, boolean simples) {
        pecas.sort(Comparator.comparingDouble(p -> p.ordem));
        for (Peca p : pecas) {
            if (p.mostra() && (!simples || p.modo == UltGl.SOLIDA || p.modo == UltGl.CONTORNO || p instanceof Carta)) {
                p.desenha(comum);
            }
        }
    }

    void apaga() {
        for (Peca p : pecas) {
            // what hangs from a group goes with it
            p.visible &= p.pai != null;
        }
    }

    void livra() {
        for (Peca p : pecas) {
            p.livra();
            if (p.propria && p.mesh != null) {
                p.mesh.free();
            }
        }
        pecas.clear();
    }

    // ---------- the rubber arm ----------

    private static final int ANEIS = 72;
    private static final int[][] SLIM_R = {{51, 3}, {40, 4}, {44, 3}, {47, 4}}, SLIM_L = {{43, 3}, {32, 4}, {36, 3}, {39, 4}};
    private static final int[][] WIDE_R = {{52, 4}, {40, 4}, {44, 4}, {48, 4}}, WIDE_L = {{44, 4}, {32, 4}, {36, 4}, {40, 4}};
    private static final int[][] CANTOS = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}, LADOS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

    final class Braco extends Peca {
        private final float[] p = new float[ANEIS * 24], n = new float[ANEIS * 24];
        private final double larg;

        Braco(Pele pele, boolean direito, boolean soPele) {
            super("g5_braco", tubo(pele.slim(), direito, soPele), UltGl.SOLIDA, 0, true);
            larg = pele.slim() ? 1.5 : 2;
            textura = pele.tex();
            mesh.data(0, 3, p).data(1, 3, n);
            u.set("uHk", 2);
        }

        // pts = from the shoulder to the wrist; g(u) = how thick along it (1 = a normal arm); hk = from where on it is black
        // with haki (2 = nowhere). Gives back the way it arrives.
        V3 faz(List<V3> pts, DoubleUnaryOperator g, double hk) {
            return faz(pts, g, hk, 0);
        }

        // torce = how much it is wrung by the end, in radians
        V3 faz(List<V3> pts, DoubleUnaryOperator g, double hk, double torce) {
            Curva c = new Curva(pts);
            V3 t = v(1, 0, 0), x = new V3(), d = v(0, 0, 1), ant = null, z = new V3();
            int k = 0;
            for (int i = 0; i < ANEIS; i++) {
                double w = i / (ANEIS - 1.0);
                V3 q = c.em(w);
                d = c.vai(w);
                if (ant != null) {
                    t.gira(new Quaterniond().rotationTo(ant.x, ant.y, ant.z, d.x, d.y, d.z));
                } else if (Math.abs(d.x) > .9) {
                    t.set(0, 1, 0);
                }
                t.mais(d, -t.dot(d)).norm();
                ant = d;
                x.copy(t);
                if (torce != 0) {
                    x.gira(d, torce * w);
                }
                z.copy(x).cross(d);
                double gr = g.applyAsDouble(w), a = larg * S * gr, b = 2 * S * gr;
                for (int f = 0; f < 4; f++) {
                    for (int o = 0; o < 2; o++) {
                        int[] s = CANTOS[(f + o) % 4], l = LADOS[f];
                        p[k] = (float) (q.x + x.x * s[0] * a + z.x * s[1] * b);
                        p[k + 1] = (float) (q.y + x.y * s[0] * a + z.y * s[1] * b);
                        p[k + 2] = (float) (q.z + x.z * s[0] * a + z.z * s[1] * b);
                        n[k] = (float) (x.x * l[0] + z.x * l[1]);
                        n[k + 1] = (float) (x.y * l[0] + z.y * l[1]);
                        n[k + 2] = (float) (x.z * l[0] + z.z * l[1]);
                        k += 3;
                    }
                }
            }
            mesh.change(0, k);
            mesh.change(1, k);
            u.set("uHk", (float) hk);
            visible = true;
            return d;
        }
    }

    // soPele: past the sleeve it is all bare arm (the page's "pele")
    private static Mesh tubo(boolean slim, boolean direito, boolean soPele) {
        float[] uv = new float[ANEIS * 16], us = new float[ANEIS * 8];
        int[] ix = new int[(ANEIS - 1) * 24];
        int[][] faces = slim ? direito ? SLIM_R : SLIM_L : direito ? WIDE_R : WIDE_L;
        int y0 = direito ? 20 : 52, a = 0, b = 0, q = 0;
        for (int i = 0; i < ANEIS; i++) {
            double u = i / (ANEIS - 1.0);
            double w = soPele ? u < .2 ? u / .2 * 7.4 : 9.6 + (u - .2) / .8 * 2.3 : u < .08 ? u / .08 * 4 : u > .92 ? 8 + (u - .92) / .08 * 4 : 4 + (u - .08) / .84 * 4;
            for (int f = 0; f < 4; f++) {
                for (int c = 0; c < 2; c++) {
                    uv[a++] = (float) ((faces[f][0] + .04 + c * (faces[f][1] - .08)) / 64);
                    uv[a++] = (float) ((y0 + cl(w, .04, 11.96)) / 64);
                    us[b++] = (float) u;
                }
            }
        }
        for (int i = 0; i < ANEIS - 1; i++) {
            for (int f = 0; f < 4; f++) {
                int o = i * 8 + f * 2;
                for (int e : new int[] {o, o + 1, o + 8, o + 1, o + 9, o + 8}) {
                    ix[q++] = e;
                }
            }
        }
        return new Mesh(ix).data(2, 2, uv).data(3, 1, us);
    }

    // His skin: the texture and whether its arms are 3 pixels wide.
    record Pele(ResourceLocation tex, boolean slim) {
    }

    // A smooth line through points, walked by length (three.js CatmullRomCurve3, centripetal).
    static final class Curva {
        private final List<V3> p;
        private final double[] len;

        Curva(List<V3> pts) {
            p = pts;
            int n = 160;
            len = new double[n + 1];
            V3 a = ponto(0);
            for (int i = 1; i <= n; i++) {
                V3 b = ponto(i / (double) n);
                len[i] = len[i - 1] + a.dist(b);
                a = b;
            }
        }

        double comprimento() {
            return len[len.length - 1];
        }

        private double t(double u) {
            double alvo = u * comprimento();
            int lo = 0, hi = len.length - 1;
            while (lo < hi - 1) {
                int m = lo + hi >>> 1;
                if (len[m] <= alvo) {
                    lo = m;
                } else {
                    hi = m;
                }
            }
            double seg = len[hi] - len[lo];
            return cl((lo + (seg < 1e-9 ? 0 : cl((alvo - len[lo]) / seg))) / (len.length - 1));
        }

        V3 em(double u) {
            return ponto(t(cl(u)));
        }

        V3 vai(double u) {
            double k = t(cl(u)), a = Math.max(0, k - 1e-4), b = Math.min(1, k + 1e-4);
            V3 d = ponto(b).sub(ponto(a));
            if (d.len2() < 1e-14) {
                d = p.get(p.size() - 1).clone().sub(p.get(0));
            }
            return d.len2() < 1e-14 ? v(0, 0, 1) : d.norm();
        }

        private V3 ponto(double t) {
            int l = p.size();
            double q = (l - 1) * t;
            int i = (int) Math.floor(q);
            double w = q - i;
            if (w == 0 && i == l - 1) {
                i = l - 2;
                w = 1;
            }
            V3 p1 = p.get(i), p2 = p.get(i + 1);
            V3 p0 = i > 0 ? p.get(i - 1) : p.get(0).clone().vezes(2).sub(p.get(1));
            V3 p3 = i + 2 < l ? p.get(i + 2) : p.get(l - 1).clone().vezes(2).sub(p.get(l - 2));
            double d0 = Math.sqrt(p0.dist(p1)), d1 = Math.sqrt(p1.dist(p2)), d2 = Math.sqrt(p2.dist(p3));
            if (d1 < 1e-4) {
                d1 = 1;
            }
            if (d0 < 1e-4) {
                d0 = d1;
            }
            if (d2 < 1e-4) {
                d2 = d1;
            }
            return v(eixo(p0.x, p1.x, p2.x, p3.x, d0, d1, d2, w), eixo(p0.y, p1.y, p2.y, p3.y, d0, d1, d2, w), eixo(p0.z, p1.z, p2.z, p3.z, d0, d1, d2, w));
        }

        private static double eixo(double x0, double x1, double x2, double x3, double d0, double d1, double d2, double t) {
            double t1 = ((x1 - x0) / d0 - (x2 - x0) / (d0 + d1) + (x2 - x1) / d1) * d1, t2 = ((x2 - x1) / d1 - (x3 - x1) / (d1 + d2) + (x3 - x2) / d2) * d1;
            return x1 + t * (t1 + t * (-3 * x1 + 3 * x2 - 2 * t1 - t2 + t * (2 * x1 - 2 * x2 + t1 + t2)));
        }
    }

    // ---------- hands: blocks with rounded edges, one for each finger ----------

    // Vertices and faces being put together.
    static final class Massa {
        private final List<float[]> p = new ArrayList<>(), n = new ArrayList<>();
        private final List<Integer> ix = new ArrayList<>();

        Massa caixa(double w, double h, double d, double r, Matrix4f m) {
            double[] t = {w / 2, h / 2, d / 2};
            for (int e = 0; e < 3; e++) {
                for (int s = -1; s <= 1; s += 2) {
                    int a = (e + 1) % 3, b = (e + 2) % 3, base = p.size();
                    for (int i = 0; i <= 5; i++) {
                        for (int j = 0; j <= 5; j++) {
                            double[] q = new double[3], f = new double[3];
                            q[e] = s * t[e];
                            q[a] = (i / 2.5 - 1) * t[a];
                            q[b] = (j / 2.5 - 1) * t[b];
                            f[e] = s;
                            double l = 0;
                            double[] c = new double[3], o = new double[3];
                            for (int k = 0; k < 3; k++) {
                                c[k] = cl(q[k], -(t[k] - r), t[k] - r);
                                o[k] = q[k] - c[k];
                                l += o[k] * o[k];
                            }
                            if (l > 1e-9) {
                                l = Math.sqrt(l);
                                for (int k = 0; k < 3; k++) {
                                    f[k] = o[k] / l;
                                    q[k] = c[k] + f[k] * r;
                                }
                            }
                            org.joml.Vector3f P = new org.joml.Vector3f((float) q[0], (float) q[1], (float) q[2]), N = new org.joml.Vector3f((float) f[0], (float) f[1], (float) f[2]);
                            if (m != null) {
                                m.transformPosition(P);
                                m.transformDirection(N);
                            }
                            p.add(new float[] {P.x, P.y, P.z});
                            n.add(new float[] {N.x, N.y, N.z});
                            if (i < 5 && j < 5) {
                                int k = base + i * 6 + j;
                                for (int x : new int[] {k, k + 6, k + 1, k + 1, k + 6, k + 7}) {
                                    ix.add(x);
                                }
                            }
                        }
                    }
                }
            }
            return this;
        }

        Mesh pronta() {
            return new Mesh(ix.stream().mapToInt(Integer::intValue).toArray()).data(0, 3, junta(p)).data(1, 3, junta(n));
        }

        static float[] junta(List<float[]> l) {
            int s = l.isEmpty() ? 0 : l.get(0).length, k = 0;
            float[] r = new float[l.size() * s];
            for (float[] a : l) {
                for (float x : a) {
                    r[k++] = x;
                }
            }
            return r;
        }
    }

    static Matrix4f em(double x, double y, double z, double rx, double ry, double rz) {
        return new Matrix4f().translate((float) x, (float) y, (float) z).rotateX((float) rx).rotateY((float) ry).rotateZ((float) rz);
    }

    static Matrix4f em(double x, double y, double z) {
        return em(x, y, z, 0, 0, 0);
    }

    static Mesh forma(String nome, java.util.function.Supplier<Mesh> faz) {
        return FORMAS.computeIfAbsent(nome, k -> faz.get());
    }

    // 1 block wide, punches to +z, the back of the hand up, the wrist at z = -.5
    private static Mesh punhoG() {
        Massa m = new Massa().caixa(.96, .84, .62, .14, em(0, 0, -.16));
        double[] h = {.80, .86, .84, .74}, d = {.40, .46, .44, .38}, o = {.0, .02, .01, -.02};
        for (int i = 0; i < 4; i++) {
            m.caixa(.235, h[i], d[i], .085, em(-.36 + i * .24, o[i], .27 + o[i]));
        }
        return m.caixa(.62, .25, .30, .1, em(.08, -.33, .40, 0, .12, .16)).caixa(.62, .56, .22, .1, em(0, 0, -.52)).pronta();
    }

    // open: fingers to +y, slaps with the +z face, thumb on +x, the wrist at y = -.62
    private static Mesh palmaG() {
        Massa m = new Massa().caixa(.94, .86, .30, .12, em(0, -.06, 0));
        double[] h = {.62, .72, .68, .52}, o = {.29, .34, .32, .24}, g = {.1, .03, -.03, -.1};
        for (int i = 0; i < 4; i++) {
            m.caixa(.205, h[i], .25, .09, em(-.36 + i * .24, .36 + o[i], .02, -.06, 0, g[i]));
        }
        return m.caixa(.24, .58, .27, .1, em(.60, .02, .05, -.1, 0, -.75)).caixa(.50, .26, .26, .1, em(0, -.56, 0)).pronta();
    }

    Peca mao(Pele pele, boolean punho) {
        Peca p = new Peca("g5_mao", punho ? forma("punho", G5Pecas::punhoG) : forma("palma", G5Pecas::palmaG), UltGl.SOLIDA, 0, false);
        // the colour of his own hand
        int c = com.starkinhon.battlegroundsmod.client.fx.SkinTone.of(pele.tex(), 0xF0C09A);
        p.u.set("uHk", 1).set("uBri", 0).set("uAma", 0, 0, 0).set("uPele", Math.min(1, (c >> 16 & 255) / 236f), Math.min(1, (c >> 8 & 255) / 236f), Math.min(1, (c & 255) / 236f));
        return p;
    }

    static Quaterniond base(V3 x, V3 y, V3 z) {
        return G5Boneco.base(x, y, z);
    }

    // +z along d, +y as close to "cima" as it goes
    static Quaterniond rumo(V3 d, V3 cima) {
        V3 z = d.clone().norm(), x = cima.clone().cross(z);
        if (x.len2() < 1e-4) {
            x.set(1, 0, 0);
        }
        x.norm();
        return base(x, z.clone().cross(x), z);
    }

    static Quaterniond rumo(V3 d) {
        return rumo(d, v(0, 1, 0));
    }

    // ---------- flat cartoon pieces ----------

    Peca liso(String nome, java.util.function.Supplier<Mesh> forma, double r, double g, double b) {
        Peca p = new Peca("g5_liso", forma(nome, forma), UltGl.SOLIDA, 0, false);
        p.u.set("uC", (float) r, (float) g, (float) b).set("uBr2", 0);
        p.visible = true;
        return p;
    }

    Peca grupo() {
        return new Peca(null, null, UltGl.SOLIDA, 0, false);
    }

    // The eyes on the fist: two white blocks with a pupil that follows the target.
    final class Olhos {
        final Peca g = grupo();
        private final Peca[] pupila = new Peca[2], testa = new Peca[2];

        Olhos() {
            for (int i = 0; i < 2; i++) {
                int s = i * 2 - 1;
                Peca o = grupo();
                o.pai = g;
                o.visible = true;
                o.pos.set(s * .23, 0, 0);
                Peca b = liso("olho", () -> new Massa().caixa(.36, .56, .20, .10, null).pronta(), 1, 1, 1);
                Peca c = liso("olho_borda", () -> new Massa().caixa(.43, .63, .16, .11, null).pronta(), .03, .02, .05);
                pupila[i] = liso("olho_pupila", () -> new Massa().caixa(.16, .24, .06, .025, null).pronta(), .02, .02, .04);
                testa[i] = liso("olho_testa", () -> new Massa().caixa(.46, .13, .26, .04, null).pronta(), .03, .02, .05);
                c.pos.z = -.045;
                pupila[i].pos.z = .105;
                testa[i].pos.set(0, .3, .04);
                b.pai = c.pai = pupila[i].pai = testa[i].pai = o;
            }
        }

        void olha(double x, double y, double bravo) {
            for (int i = 0; i < 2; i++) {
                pupila[i].pos.x = x * .09;
                pupila[i].pos.y = y * .13;
                testa[i].visible = bravo > .02;
                testa[i].pos.y = .36 - .13 * bravo;
                testa[i].q.rotationZ((i * 2 - 1) * .5 * bravo);
            }
        }
    }

    // A fat star with an ink outline.
    final class Estrela {
        final Peca g = grupo();
        final Peca cor, borda;

        Estrela(double gorda) {
            cor = new Peca("g5_estrela", forma("estrela" + gorda, () -> estrelaG(1, gorda, .34, false)), UltGl.SOLIDA, 0, false);
            borda = new Peca("g5_estrela", forma("estrela_borda" + gorda, () -> estrelaG(1.22, gorda * 1.24, .46, true)), UltGl.CONTORNO, 0, false);
            cor.u.set("uC", 1, .80f, .14f);
            borda.u.set("uC", .10f, .05f, .03f);
            cor.pai = borda.pai = g;
            cor.visible = borda.visible = true;
        }
    }

    private static Mesh estrelaG(double R, double r, double h, boolean dentro) {
        float[] p = new float[20 * 9], n = new float[20 * 9];
        int[] ix = new int[60];
        int k = 0;
        for (int i = 0; i < 10; i++) {
            V3 a = pontaEstrela(i, R, r), b = pontaEstrela(i + 1, R, r);
            V3[][] tri = {{v(0, 0, h), a, b}, {v(0, 0, -h), b, a}};
            for (V3[] t : tri) {
                V3 m = t[1].clone().sub(t[0]).cross(t[2].clone().sub(t[0])).norm();
                for (int j = 0; j < 3; j++) {
                    V3 q = t[dentro ? 2 - j : j];
                    ix[k / 3] = k / 3;
                    p[k] = (float) q.x;
                    p[k + 1] = (float) q.y;
                    p[k + 2] = (float) q.z;
                    n[k] = (float) m.x;
                    n[k + 1] = (float) m.y;
                    n[k + 2] = (float) m.z;
                    k += 3;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p).data(1, 3, n);
    }

    private static V3 pontaEstrela(int i, double R, double r) {
        double a = i / 10.0 * 6.28318 + Math.PI / 2, q = i % 2 == 1 ? r : R;
        return v(Math.cos(a) * q, Math.sin(a) * q, 0);
    }

    // ---------- the cartoon cloud ----------

    final class Nuvem extends Peca {
        Nuvem(double sem) {
            this(sem, new float[] {1, 1, 1}, new float[] {.60f, .66f, .84f});
        }

        Nuvem(double sem, float[] claro, float[] escuro) {
            super("g5_nuvem", forma("nuvem", () -> UltGl.sphere(40, 26)), UltGl.SOLIDA, 0, false);
            u.set("uSem", (float) sem).set("uCl", claro).set("uEs", escuro);
        }

        // id: 0 whole .. 1 gone
        void poe(V3 p, double sx, double sy, double sz, double id) {
            visible = id < 1 && sx > .001;
            if (visible) {
                pos.copy(p);
                scale.set(sx, sy, sz);
                u.set("uId", (float) id);
            }
        }

        void poe(V3 p, double sx, double sy, double sz, double id, Quaterniond r) {
            poe(p, sx, sy, sz, id);
            q.set(r);
        }
    }

    // ---------- the ring of air ----------

    final class Onda extends Peca {
        Onda(double sem) {
            this(sem, new float[] {1.15f, 1.12f, 1.05f}, new float[] {1, .35f, .16f});
        }

        Onda(double sem, float[] c1, float[] c2) {
            super("g5_onda", forma("onda", G5Pecas::ondaG), UltGl.ALFA, 24, false);
            u.set("uSem", (float) sem).set("uC1", c1).set("uC2", c2);
        }

        void poe(V3 p, V3 d, double r, double fundo, double id) {
            visible = id >= 0 && id < 1;
            if (visible) {
                pos.copy(p);
                q.set(rumo(d));
                scale.set(r, r, fundo);
                u.set("uId", (float) id);
            }
        }
    }

    private static Mesh ondaG() {
        int w = 96, h = 6, q = 0;
        float[] p = new float[(w + 1) * (h + 1) * 3];
        int[] ix = new int[w * h * 6];
        for (int j = 0; j <= h; j++) {
            for (int i = 0; i <= w; i++) {
                int o = j * (w + 1) + i;
                double a = i / (double) w * Math.PI * 2, z = 2.0 * j / h - 1, r = 1 - .10 * z * z + .10 * z;
                p[o * 3] = (float) (Math.sin(a) * r);
                p[o * 3 + 1] = (float) (Math.cos(a) * r);
                p[o * 3 + 2] = (float) z;
                if (i < w && j < h) {
                    for (int e : new int[] {o, o + 1, o + w + 1, o + 1, o + w + 2, o + w + 1}) {
                        ix[q++] = e;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- the star of a blow ----------

    final class Clarao extends Peca {
        Clarao(int sem) {
            super("g5_clarao", forma("clarao" + sem, () -> claraoG(sem)), UltGl.ALFA, 25, false);
        }

        void poe(V3 p, double tam, double id) {
            visible = id >= 0 && id < 1;
            if (visible) {
                pos.copy(p);
                double s = tam * (.35 + .65 * eo(id * 3)) * (1 - .55 * ei(id, 3));
                scale.set(s, s, s);
                u.set("uId", (float) id);
            }
        }
    }

    private static Mesh claraoG(int sem) {
        Sorte R = new Sorte(sem);
        double[][] d = new double[21][];
        for (int i = 0; i < 21; i++) {
            double y = R.d() * 2 - 1, a = R.d() * 6.283, s = Math.sqrt(1 - y * y);
            d[i] = new double[] {Math.cos(a) * s, y, Math.sin(a) * s, .9 + R.d() * 1.5};
        }
        return UltGl.ball(7, false).molda(q -> {
            double k = .5;
            for (double[] e : d) {
                k += e[3] * Math.pow(Math.max(0, q[0] * e[0] + q[1] * e[1] + q[2] * e[2]), 90);
            }
            for (int i = 0; i < 3; i++) {
                q[i] *= (float) k;
            }
        });
    }

    // ---------- ribbons: haki bolts and streaks of wind ----------

    final class Fitas extends Peca {
        private static final int MAX = 1400;
        private final float[] p = new float[MAX * 18], l = new float[MAX * 18], c = new float[MAX * 18];
        private int n;

        Fitas() {
            super("g5_fita", new Mesh(java.util.stream.IntStream.range(0, MAX * 6).toArray()), UltGl.ALFA, 26, true);
            mesh.data(0, 3, p).data(3, 3, l).data(4, 3, c);
        }

        void zera() {
            n = 0;
        }

        void manda() {
            visible = n > 0;
            mesh.usa = n * 6;
            for (int i : new int[] {0, 3, 4}) {
                mesh.change(i, n * 18);
            }
        }

        private double px(V3 q, double w) {
            double d = q.dist(cam);
            return w * cl(d / 4, .15, 1) + (w > 0 ? d * .0009 : 0);
        }

        void trecho(V3 a, V3 b, double wa, double wb, double ba, double bb, float[] cor, boolean vento) {
            if (n >= MAX) {
                return;
            }
            V3 w = b.clone().sub(a).cross(cam.clone().sub(a)).norm();
            double x = px(a, wa), y = px(b, wb);
            int k = n * 18;
            k = ponta(k, a, w, -x, -1, ba, cor, vento);
            k = ponta(k, a, w, x, 1, ba, cor, vento);
            k = ponta(k, b, w, y, 1, bb, cor, vento);
            k = ponta(k, a, w, -x, -1, ba, cor, vento);
            k = ponta(k, b, w, y, 1, bb, cor, vento);
            ponta(k, b, w, -y, -1, bb, cor, vento);
            n++;
        }

        private int ponta(int k, V3 q, V3 w, double s, int lado, double br, float[] cor, boolean vento) {
            p[k] = (float) (q.x + w.x * s);
            p[k + 1] = (float) (q.y + w.y * s);
            p[k + 2] = (float) (q.z + w.z * s);
            l[k] = lado;
            l[k + 1] = (float) br;
            l[k + 2] = vento ? 1 : 0;
            c[k] = cor[0];
            c[k + 1] = cor[1];
            c[k + 2] = cor[2];
            return k + 3;
        }

        // a haki bolt: black core, edge in its color
        void raio(V3 a, V3 b, double w, double br, float[] cor, double galho, double torto, int partes, Sorte R) {
            raio(a, b, w, br, cor, galho, torto, partes, .85, R);
        }

        private void raio(V3 a, V3 b, double w, double br, float[] cor, double galho, double torto, int partes, double fina, Sorte R) {
            List<V3> pts = new ArrayList<>(List.of(a.clone(), b.clone()));
            double L = a.dist(b), am = L * torto;
            int vezes = partes > 0 ? partes : (int) cl(Math.round(Math.log(L / .5) / Math.log(2)), 2, 5);
            for (int i = 0; i < vezes; i++) {
                List<V3> q = new ArrayList<>();
                q.add(pts.get(0));
                for (int j = 1; j < pts.size(); j++) {
                    V3 m = pts.get(j - 1).clone().lerp(pts.get(j), .34 + R.d() * .32);
                    m.add((R.d() - .5) * am, (R.d() - .5) * am, (R.d() - .5) * am);
                    q.add(m);
                    q.add(pts.get(j));
                }
                pts = q;
                am *= .55;
            }
            int m = pts.size() - 1;
            for (int j = 0; j < m; j++) {
                V3 x = pts.get(j), y = pts.get(j + 1);
                trecho(x, y, w * (1 - j / (double) m * fina), w * (1 - (j + 1) / (double) m * fina), br, br, cor, false);
                if (galho > 0 && j > 0 && j < m - 1 && R.d() < galho) {
                    V3 d = y.clone().sub(x).norm();
                    V3 e = x.clone().add(v(d.x + (R.d() - .5) * 1.8, d.y + (R.d() - .5) * 1.8, d.z + (R.d() - .5) * 1.8).vezes(L * (.14 + .2 * R.d())));
                    raio(x, e, w * .55, br, cor, 0, torto, 2, 1, R);
                }
            }
        }

        // a streak of speed: thin at both ends
        void risco(V3 a, V3 b, double w, double br, float[] cor) {
            V3 x = a;
            double wa = 0;
            for (int i = 1; i <= 8; i++) {
                double u = i / 8.0, wb = i == 8 ? 0 : w * Math.pow(Math.sin(u * Math.PI), .7);
                V3 y = a.clone().lerp(b, u);
                trecho(x, y, wa, wb, br, br, cor, true);
                x = y;
                wa = wb;
            }
        }

        void risco(V3 a, V3 b, double w, double br) {
            risco(a, b, w, br, BRANCO);
        }
    }

    // ---------- fire ----------

    // One trail of fire bent in an arc: solid at the fist, torn at the tail.
    final class Fogo extends Peca {
        Fogo(double sem) {
            super("g5_fogo", forma("fogo", G5Pecas::fogoG), UltGl.SOLIDA, 3, false);
            u.set("uSem", (float) sem);
        }

        // round c in the plane of x and y: from the angle a0 back over lg radians, w thick; al: 0 burnt out .. 1
        void poe(V3 c, V3 x, V3 y, double raio, double a0, double lg, double w, double al) {
            visible = al > .02 && Math.abs(lg) > .01;
            u.set("uC", (float) c.x, (float) c.y, (float) c.z).set("uX", (float) x.x, (float) x.y, (float) x.z).set("uY", (float) y.x, (float) y.y, (float) y.z)
                    .set("uRa", (float) raio).set("uA0", (float) a0).set("uLg", (float) lg).set("uW", (float) w).set("uAl", (float) al);
        }
    }

    private static Mesh fogoG() {
        int n = 70, m = 20, k = 0, q = 0;
        float[] p = new float[(n + 1) * (m + 1) * 3];
        int[] ix = new int[n * m * 6];
        for (int i = 0; i <= n; i++) {
            for (int j = 0; j <= m; j++, k++) {
                p[k * 3] = i / (float) n;
                p[k * 3 + 1] = j / (float) m * 6.28318f;
                if (i < n && j < m) {
                    for (int e : new int[] {k, k + 1, k + m + 1, k + 1, k + m + 2, k + m + 1}) {
                        ix[q++] = e;
                    }
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- words and doodles ----------

    final class Carta extends Peca {
        private Carta(String forma, double w, double h, ResourceLocation t, int col, int lin, int cols, int lins) {
            super("g5_carta", forma(forma, () -> UltGl.quad().molda(q -> {
                q[0] *= (float) (w / 2);
                q[1] *= (float) (h / 2);
            })), UltGl.ALFA, 30, false);
            textura = t;
            u.set("uQ", col, lin, cols, lins).set("uA", 1);
        }

        // pops up, wobbles and goes; w = seconds since it was born
        void pula(double w, double dur, V3 p, double tam, double gira) {
            visible = w > 0 && w < dur;
            if (!visible) {
                return;
            }
            double k = cl(w / .16) - 1, s = Math.max(.001, tam * (1 + 1.9 * k * k * k + .9 * k * k) * (1 - Math.pow(cl((w - dur + .14) / .14), 2)));
            pos.copy(p);
            q.set(camQ).rotateZ(gira + .06 * Math.sin(w * 26) * Math.exp(-w * 5));
            scale.set(s, s, s);
        }

        void pula(double w, double dur, V3 p, double tam) {
            pula(w, dur, p, tam, 0);
        }
    }

    Carta palavra(int qual) {
        return new Carta("palavra", 2, 1, PALAVRAS, 0, qual, 1, 8);
    }

    Carta rabisco(int qual) {
        return new Carta("rabisco", 1, 1, RABISCOS, qual % 4, qual / 4, 4, 2);
    }
}
