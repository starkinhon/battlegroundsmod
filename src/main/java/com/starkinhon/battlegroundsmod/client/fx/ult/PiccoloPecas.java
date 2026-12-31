// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.compat.CpmCompat;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.Entity;

// What Piccolo's moves are made of (forja/piccolo-remake/site/golpes/ki.js, approved 2026-12-30): balls that boil, the fat beam
// with its crown of light, the shell of twenty petals, the drill, lightning, dust, the stretched arm and the heavy clothes.
final class PiccoloPecas {
    static final int MASENKO = 0, HELLZONE = 1, MIOLO = 2, ESPIRAL = 3, AR = 4, AZUL = 5;
    // a pixel of a player's model
    private static final float S = .9375f / 16;

    private PiccoloPecas() {
    }

    static float ha(double n) {
        return FreezaPecas.ha(n);
    }

    static Vector3f v3(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    static void livra(Mesh m) {
        if (m != null) {
            m.free();
        }
    }

    // The page's sheet: how far along (0 to 1) and how far round (a turn, or 0 to 1). longe: the strips farthest from the start of
    // the turn come last, so a see-through ring that starts away from the eye covers itself in the right order.
    static Mesh grade(int a, int b, boolean volta, boolean longe) {
        float[] p = new float[(a + 1) * (b + 1) * 3];
        int[] ix = new int[a * b * 6];
        int o = 0, q = 0;
        for (int i = 0; i <= a; i++) {
            for (int j = 0; j <= b; j++) {
                p[o++] = i / (float) a;
                p[o++] = (float) (j / (double) b * (volta ? Math.PI * 2 : 1));
                p[o++] = 0;
            }
        }
        for (int h = 0; h < a; h++) {
            int i = !longe ? h : h % 2 == 1 ? a - 1 - (h >> 1) : h >> 1;
            for (int j = 0; j < b; j++) {
                int k = i * (b + 1) + j;
                for (int x : new int[] {k, k + b + 1, k + 1, k + 1, k + b + 1, k + b + 2}) {
                    ix[q++] = x;
                }
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // ---------- balls ----------

    static final class Bolas {
        private final int n, det;
        private final float[] o, d, s;
        private Mesh m, h;
        private final Vals u = new Vals();

        Bolas(int pal, int n, int det, float halo, float forca) {
            this.n = n;
            this.det = det;
            o = new float[n * 4];
            d = new float[n * 4];
            s = new float[n * 4];
            u.set("uPal", pal).set("uAb", halo).set("uFo", forca);
        }

        // rumo, escorre: the way it flies and how far its body runs behind it (null: it stands)
        void em(int i, Vector3f p, float r, Vector3f rumo, float escorre, float sem, float gira, float calor, float espinho) {
            int k = i * 4;
            o[k] = p.x;
            o[k + 1] = p.y;
            o[k + 2] = p.z;
            o[k + 3] = r;
            d[k] = rumo == null ? 0 : rumo.x;
            d[k + 1] = rumo == null ? 1 : rumo.y;
            d[k + 2] = rumo == null ? 0 : rumo.z;
            d[k + 3] = rumo == null ? 0 : escorre;
            s[k] = sem;
            s[k + 1] = gira;
            s[k + 2] = calor;
            s[k + 3] = espinho;
        }

        void em(int i, Vector3f p, float r, float gira, float calor, float espinho) {
            em(i, p, r, null, 0, ha(i + .5), gira, calor, espinho);
        }

        void some(int i) {
            o[i * 4 + 3] = 0;
        }

        boolean vazio() {
            for (int i = 0; i < n; i++) {
                if (o[i * 4 + 3] >= .002f) {
                    return false;
                }
            }
            return true;
        }

        void corpo(UltAto a) {
            if (vazio()) {
                return;
            }
            if (m == null) {
                m = UltGl.ball(det, false).each(6, 4, o).each(7, 4, d).each(8, 4, s);
            }
            m.change(6, n * 4);
            m.change(7, n * 4);
            m.change(8, n * 4);
            a.desenha("pc_bola", m, n, UltGl.SOLIDA, u);
        }

        void halo(UltAto a) {
            if (vazio()) {
                return;
            }
            if (h == null) {
                h = UltGl.ball(3, false).each(6, 4, o).each(8, 4, s);
            }
            h.change(6, n * 4);
            h.change(8, n * 4);
            a.desenha("pc_halo", h, n, UltGl.ALFA, u);
        }

        void livra() {
            PiccoloPecas.livra(m);
            PiccoloPecas.livra(h);
            m = h = null;
        }
    }

    // ---------- the Masenko's beam: the body and the torn skin round it ----------

    static final class Feixe {
        private Mesh m;
        private final Vals u = new Vals().set("uPal", MASENKO);

        // so: how far it has come apart; pe: 1 = pressed on something
        void desenha(UltAto a, Vector3f de, Vector3f ate, float r, float q, float so, float pe) {
            if (r <= .01f || so >= 1 || de.distanceSquared(ate) < 1.0e-3f) {
                return;
            }
            if (m == null) {
                m = grade(110, 26, true, false);
            }
            u.set("uA", de.x, de.y, de.z).set("uB", ate.x, ate.y, ate.z).set("uRa", r).set("uQ", q).set("uSo", so).set("uPe", pe);
            a.desenha("pc_feixe", m, 0, UltGl.SOLIDA, u.set("uFora", 1));
            a.desenha("pc_feixe", m, 0, UltGl.SOLIDA, u.set("uFora", 1.32f));
        }

        void livra() {
            PiccoloPecas.livra(m);
            m = null;
        }
    }

    // ---------- the crown of light ----------

    static final class Coroa {
        private Mesh m;
        private final int n;
        private final Vals u = new Vals().set("uPal", MASENKO);

        Coroa(float r, float alto, int n, float sem, boolean fica) {
            this.n = n;
            u.set("uRo", r).set("uAl", alto).set("uN", n).set("uSe", sem).set("uSolta", fica ? 0 : 1).set("uIn", 0, 0, 0);
            eixo(new Vector3f(0, 1, 0));
        }

        void eixo(Vector3f e) {
            Vector3f y = new Vector3f(e).normalize(), x = (Math.abs(y.y) > .9f ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(y).normalize(), z = new Vector3f(x).cross(y);
            u.set("uX", x.x, x.y, x.z).set("uY", y.x, y.y, y.z).set("uZ", z.x, z.y, z.z);
        }

        void pende(Vector3f p) {
            u.set("uIn", p.x, p.y, p.z);
        }

        void semente(float s) {
            u.set("uSe", s);
        }

        void desenha(UltAto a, Vector3f c, float k) {
            if (k <= 0 || k >= 1) {
                return;
            }
            if (m == null) {
                m = grade(Math.max(208, n * 16), 9, false, false);
            }
            a.desenha("pc_coroa", m, 0, UltGl.SOLIDA, u.set("uC", c.x, c.y, c.z).set("uK", k));
        }

        void livra() {
            PiccoloPecas.livra(m);
            m = null;
        }
    }

    // ---------- things that happen once, one mesh for all of a kind ----------

    private record Vez(float t, float dura, Vals u) {
    }

    // Rings of dust that roll out.
    static final class Saias {
        private Mesh m;
        private final List<Vez> l = new ArrayList<>();
        private final String shader;

        Saias() {
            this("pc_saia");
        }

        Saias(String shader) {
            this.shader = shader;
        }

        void mais(Vector3f c, float t, float abre, float g, float dura, float sem) {
            l.add(new Vez(t, dura, new Vals().set("uPal", 0).set("uC", c.x, c.y, c.z).set("uAb", abre).set("uEs", g).set("uDu", dura).set("uSe", sem)));
        }

        void desenha(UltAto a, float t) {
            l.removeIf(v -> t > v.t + v.dura);
            for (Vez v : l) {
                if (t > v.t) {
                    if (m == null) {
                        m = grade(150, 12, true, true);
                    }
                    a.desenha(shader, m, 0, UltGl.ALFA, v.u.set("uQ", t - v.t));
                }
            }
        }

        void livra() {
            PiccoloPecas.livra(m);
            m = null;
        }
    }

    // Hollow cones of air out of somebody's back.
    static final class Funis {
        private Mesh m;
        private final List<Vez> l = new ArrayList<>();

        void mais(int pal, Vector3f c, Vector3f d, float comp, float r0, float r1, float t, float dura, float sem) {
            Vector3f e = new Vector3f(d).normalize();
            l.add(new Vez(t, dura, new Vals().set("uPal", pal).set("uC", c.x, c.y, c.z).set("uD", e.x, e.y, e.z).set("uL", comp).set("uR0", r0).set("uR1", r1).set("uSe", sem)));
        }

        void desenha(UltAto a, float t) {
            l.removeIf(v -> t > v.t + v.dura);
            for (Vez v : l) {
                if (t > v.t) {
                    if (m == null) {
                        m = grade(18, 90, true, false);
                    }
                    a.desenha("pc_funil", m, 0, UltGl.SOLIDA, v.u.set("uK", (t - v.t) / v.dura));
                }
            }
        }

        void livra() {
            PiccoloPecas.livra(m);
            m = null;
        }
    }

    // ---------- clods of dust ----------

    static final class Torroes {
        final Lote l;
        private int k;

        Torroes(float sobe) {
            this("pc_torrao", sobe);
        }

        Torroes(String shader, float sobe) {
            l = new Lote(shader, UltGl.ALFA, 0, () -> UltGl.ball(6, false), 3, 4, 5, 4, 4, 3);
            l.u.set("uSobe", sobe);
        }

        void um(float agora, Vector3f p, Vector3f v, float t, float dura, float r, float piso) {
            l.mais(agora, t, dura, p.x, p.y, p.z, t, v.x, v.y, v.z, dura, r, ha(k++ * 1.93 + .7), piso);
        }

        // leque < 0: all round; else a fan of that many radians round the angle rumo (0 = +z)
        void leva(Sorte r, float agora, int n, Vector3f c, float t, float espalha, float raio, float forca, float vy, float dura, float tam, float leque, float rumo) {
            for (int i = 0; i < n; i++) {
                double a = leque >= 0 ? rumo + (r.d() - .5) * leque : i * 2.39996 + r.d(), q = raio * Math.sqrt(r.d()), f = forca * (.4 + .8 * r.d()), s = Math.sin(a), o = Math.cos(a);
                um(agora, v3(c.x + s * q, c.y + .1 + .25 * r.d(), c.z + o * q), v3(s * f, vy * r.d(), o * f), t + espalha * r.f(), dura * (.6f + .7f * r.f()), tam * (.5f + .9f * r.f()), c.y);
            }
        }
    }

    // ---------- the Hellzone's shell ----------

    static final class Mamona {
        private Mesh m;
        private final Vals u = new Vals().set("uPal", HELLZONE);

        // dirs: the way out of each ball that went in (at most twenty)
        Mamona(List<Vector3f> dirs, float r) {
            float[] d = new float[80];
            for (int i = 0; i < 20 && i < dirs.size(); i++) {
                Vector3f e = dirs.get(i);
                d[i * 4] = e.x;
                d[i * 4 + 1] = e.y;
                d[i * 4 + 2] = e.z;
                d[i * 4 + 3] = .55f + .45f * ha(i * 3.7 + 2);
            }
            u.set("uDi", d).set("uRo", r);
        }

        void desenha(UltAto a, Vector3f c, float k) {
            if (k <= 0 || k >= 1) {
                return;
            }
            if (m == null) {
                m = UltGl.ball(26, false);
            }
            a.desenha("pc_mamona", m, 0, UltGl.VEU, u.set("uC", c.x, c.y, c.z).set("uK", k));
        }

        void livra() {
            PiccoloPecas.livra(m);
            m = null;
        }
    }

    // ---------- the drill ----------

    static final class Broca {
        private Mesh m1, m2;
        private final int n1, n2;
        private final Vals miolo = new Vals().set("uPal", MIOLO), fora = new Vals().set("uPal", ESPIRAL);

        // n1, n2: how many pieces along the heart and along the blade
        Broca(float miolo, float raio, float lamina, float passo, float giro, float ponta, int n1, int n2) {
            this.n1 = n1;
            this.n2 = n2;
            this.miolo.set("uRa", miolo);
            fora.set("uRa", raio).set("uPa", passo).set("uLa", lamina).set("uGi", giro).set("uPo", ponta);
        }

        void desenha(UltAto a, Vector3f de, Vector3f d, float ate, float q, float so) {
            if (ate <= .02f || so >= 1) {
                return;
            }
            if (m1 == null) {
                m1 = grade(n1, 12, true, false);
                m2 = grade(n2, 8, true, false);
            }
            for (Vals u : new Vals[] {miolo, fora}) {
                u.set("uA", de.x, de.y, de.z).set("uD", d.x, d.y, d.z).set("uZa", 0).set("uZb", ate).set("uQ", q).set("uSo", so);
            }
            a.desenha("pc_broca", m1, 0, UltGl.SOLIDA, miolo);
            a.desenha("pc_espiral", m2, 0, UltGl.SOLIDA, fora);
        }

        void livra() {
            PiccoloPecas.livra(m1);
            PiccoloPecas.livra(m2);
            m1 = m2 = null;
        }
    }

    // ---------- lightning ----------

    static final class Raios {
        private static final int NR = 11;
        final Lote l;
        private int k;

        Raios(int pal) {
            l = new Lote("pc_raio", UltGl.SOLIDA, pal, Raios::fio, 3, 4, 5, 4, 4, 3);
            l.u.set("uGr", 1).set("uVai", 0, 0, 0);
        }

        private static Mesh fio() {
            float[] p = new float[(NR + 1) * 9];
            int[] ix = new int[NR * 18];
            for (int i = 0, o = 0; i <= NR; i++) {
                for (int j = 0; j < 3; j++) {
                    p[o++] = i;
                    p[o++] = j * 2.0944f;
                    p[o++] = 0;
                }
            }
            for (int i = 0, q = 0; i < NR; i++) {
                for (int j = 0; j < 3; j++) {
                    int a = i * 3 + j, b = i * 3 + (j + 1) % 3;
                    for (int x : new int[] {a, a + 3, b, b, a + 3, b + 3}) {
                        ix[q++] = x;
                    }
                }
            }
            return new Mesh(ix).data(0, 3, p);
        }

        void um(float agora, Vector3f a, Vector3f b, float t, float dura, float g, float torto) {
            l.mais(agora, t, dura, a.x, a.y, a.z, ha(k++ * 1.37), b.x, b.y, b.z, g, t, dura, torto);
        }
    }

    // ---------- slivers ----------

    static final class Agulhas {
        final Lote l;
        private int k;

        Agulhas(int pal) {
            l = new Lote("pc_agulha", UltGl.SOLIDA, pal, Agulhas::lasca, 3, 4, 5, 4, 4, 4, 7, 2);
            l.u.set("uViva", 0).set("uForca", 1).set("uC", 0, 0, 0);
        }

        private static Mesh lasca() {
            float y = -.62f;
            return new Mesh(new int[] {0, 2, 4, 0, 4, 3, 0, 3, 5, 0, 5, 2, 1, 2, 5, 1, 5, 3, 1, 3, 4, 1, 4, 2}).data(0, 3, 1, y, 0, -1, y, 0, 0, 1, 0, 0, -1, 0, 0, y, 1, 0, y, -1);
        }

        void uma(float agora, Vector3f p, Vector3f d, float t, float dura, float comp, float g, float r0, float vai) {
            l.mais(agora, t, dura, p.x, p.y, p.z, ha(k++ * 2.71), d.x, d.y, d.z, t, dura, comp, g, r0, vai, 4);
        }

        // A burst. d: the way it leans (null: none), abre how much of its own way each keeps; meio: only the upper half
        void leva(Sorte r, float agora, int n, Vector3f p, Vector3f d, float abre, boolean meio, float t, float esp, float dura, float comp, float g, float r0, float vai) {
            for (int i = 0; i < n; i++) {
                Vector3f e = FreezaPecas.solto(r);
                if (meio) {
                    e.y = Math.abs(e.y);
                }
                if (d != null) {
                    e.mul(abre).add(d).normalize();
                }
                double q = r.d();
                uma(agora, p, e, t + esp * r.f(), dura * (.6f + .7f * r.f()), comp * (float) (.35 + .9 * q * r.d()), g * (.5f + .8f * r.f()), r0, vai * (.4f + .9f * r.f()));
            }
        }

        // One pulled into c, from so far out, there when it dies.
        void puxa(Sorte r, float agora, Vector3f c, float raio, float g) {
            Vector3f d = FreezaPecas.solto(r);
            d.y = d.y * .7f + .15f;
            d.normalize();
            float q = raio * (.6f + .6f * r.f());
            uma(agora, new Vector3f(d).mul(q).add(c), d.negate(), agora, .26f + .2f * r.f(), .16f + .3f * r.f(), g * (.5f + .7f * r.f()), 0, q * .92f);
        }
    }

    // Slivers that never stop being born round a point that moves.
    static final class Estrela {
        private final Agulhas a;

        Estrela(Sorte r, int pal, int n, float comp, float mais, float g, float maior, float r0, float ritmo, float acelera) {
            a = new Agulhas(pal);
            for (int i = 0; i < n; i++) {
                Vector3f d = FreezaPecas.solto(r);
                a.l.mais(0, 0, 1.0e6f, 0, 0, 0, ha(i * 2.71), d.x, d.y, d.z, 0, 1, comp + mais * r.f(), g + maior * r.f(), r0, 0, ritmo + acelera * r.f());
            }
            a.l.u.set("uViva", 1);
        }

        void desenha(UltAto ato, float t, Vector3f c, float forca) {
            if (forca > .01f) {
                a.l.desenha(ato, t, a.l.u.set("uC", c.x, c.y, c.z).set("uForca", forca), UltGl.SOLIDA);
            }
        }

        void livra() {
            a.l.livra();
        }
    }

    // ---------- the ground going up in a twist ----------

    static final class Rolha {
        private Mesh m;
        private final Vals u = new Vals().set("uPal", MIOLO);

        void desenha(UltAto a, Vector3f c, float alto, float r, float k, float voltas, float sem) {
            if (k <= 0 || k >= 1) {
                return;
            }
            if (m == null) {
                m = grade(150, 10, true, false);
            }
            a.desenha("pc_rolha", m, 0, UltGl.SOLIDA, u.set("uC", c.x, c.y, c.z).set("uK", k).set("uAl", alto).set("uRo", r).set("uVo", voltas).set("uSe", sem));
        }

        void livra() {
            PiccoloPecas.livra(m);
            m = null;
        }
    }

    // ---------- shapes worked out every frame: the arm ----------

    // The arm in the skin of whoever uses it, growing in a straight line: the muscle runs along it in waves and the hand has fingers
    // that close.
    static final class Braco {
        private static final int AN = 84, DEDOS = 5, QUADS = (AN - 1) * 4 * 2 + (1 + DEDOS * 2) * 6;
        private Mesh m;
        private final float[] p = new float[QUADS * 12], q = new float[QUADS * 12], t = new float[QUADS * 8];
        private int n;

        // where: the shoulder and the palm; lado: to his left; onda: the clock of the waves; aperta: 1 = it pulls; abre: the hand
        void desenha(UltAto a, Entity dono, Vector3f om, Vector3f ate, Vector3f lado, float onda, float aperta, float abre, float luz) {
            Vector3f d = new Vector3f(ate).sub(om);
            float comp = d.length();
            if (dono == null || comp < .05f) {
                return;
            }
            d.div(comp);
            Vector3f x = new Vector3f(lado).sub(new Vector3f(d).mul(lado.dot(d))).normalize(), z = new Vector3f(x).cross(d);
            int pele, w = 64, h = 64, larg = 4;
            if (dono instanceof AbstractClientPlayer jogador) {
                PlayerSkin skin = jogador.getSkin();
                CpmCompat.Skin cpm = CpmCompat.skin(jogador);
                pele = Minecraft.getInstance().getTextureManager().getTexture(cpm != null ? cpm.texture() : skin.texture()).getId();
                larg = skin.model() == PlayerSkin.Model.SLIM ? 3 : 4;
                if (cpm != null) {
                    w = cpm.width();
                    h = cpm.height();
                }
            } else {
                pele = Olhos.pele(dono);
            }
            n = 0;
            float[] g = new float[AN], linha = new float[AN];
            for (int i = 0; i < AN; i++) {
                float u = i / (AN - 1f), raiz = UltAto.su((.05f - u) / .05f), mus = (float) Math.pow(.5 + .5 * Math.sin(u * comp * .95 - onda), 2.2);
                g[i] = 2 * S * UltAto.mx(.86f + .24f * mus * (1 - .4f * aperta), 1, raiz) * UltAto.mx(1, 1.05f, UltAto.su((u - .95f) / .05f));
                // the shoulder and the fist keep their own skin; the forearm goes slowly over the lines of the muscle
                float meio = UltAto.su((u - .8f) / .13f);
                linha[i] = UltAto.cl(u < .07f ? u / .07f * 4.2f : u > .93f ? 6.2f + (u - .93f) / .07f * 5.8f
                        : (float) (6.4 - 2.2 * Math.cos((u - .07) / .86 * Math.PI * 7) * (1 - meio) - .2 * meio), .04f, 11.96f);
            }
            // back, his outside, front, his inside: where each starts on the skin
            int[] faces = {48 + larg, 40, 44, 44 + larg}, tam = {larg, 4, larg, 4};
            float[][] canto = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}, para = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
            for (int manga = 0; manga < 2; manga++) {
                float mais = manga * .022f;
                for (int i = 0; i < AN - 1; i++) {
                    for (int f = 0; f < 4; f++) {
                        for (int c = 0; c < 4; c++) {
                            int k = i + (c == 1 || c == 2 ? 1 : 0), l = c >= 2 ? 1 : 0;
                            float[] e = canto[(f + l) % 4];
                            float sx = e[0] * (g[k] * larg / 4 + mais), sz = e[1] * (g[k] + mais), s = comp * k / (AN - 1);
                            ponto(om.x + d.x * s + x.x * sx + z.x * sz, om.y + d.y * s + x.y * sx + z.y * sz, om.z + d.z * s + x.z * sx + z.z * sz,
                                    x.x * para[f][0] + z.x * para[f][1], x.y * para[f][0] + z.y * para[f][1], x.z * para[f][0] + z.z * para[f][1],
                                    (faces[f] + .04f + l * (tam[f] - .08f)) / w, (20 + 16 * manga + linha[k]) / h);
                        }
                    }
                }
            }
            Vector3f y = new Vector3f(d).cross(x);
            Matrix4f mao = new Matrix4f(x.x, x.y, x.z, 0, y.x, y.y, y.z, 0, d.x, d.y, d.z, 0, ate.x, ate.y, ate.z, 1).scale(1.55f * S);
            caixa(mao, 4.4f, 4.6f, 2.6f, w, h);
            for (int i = 0; i < DEDOS; i++) {
                double an = i == 4 ? -1.571 : UltAto.mx(.35f, 2.79f, i / 3f);
                Matrix4f b = new Matrix4f(mao).translate((float) Math.cos(an) * 1.9f, (float) Math.sin(an) * 1.8f, 2.3f).rotateZ((float) an).rotateY(UltAto.mx(-.75f, .55f, abre));
                caixa(b, 1.25f, 1.3f, 2.3f, w, h);
                caixa(b.translate(0, 0, 2.2f).rotateY(UltAto.mx(-1.15f, -.12f, abre)), 1.1f, 1.1f, 2.4f, w, h);
            }
            if (m == null) {
                int[] ix = new int[QUADS * 6];
                for (int i = 0; i < QUADS; i++) {
                    System.arraycopy(new int[] {i * 4, i * 4 + 1, i * 4 + 2, i * 4, i * 4 + 2, i * 4 + 3}, 0, ix, i * 6, 6);
                }
                m = new Mesh(ix).data(0, 3, p).data(1, 3, q).data(2, 2, t);
            }
            m.change(0, p.length);
            m.change(1, q.length);
            m.change(2, t.length);
            UltGl.texture("uSkin", pele);
            a.desenha("pc_braco", m, 0, UltGl.SOLIDA, new Vals().set("uLm", luz));
        }

        private void ponto(float x, float y, float z, float nx, float ny, float nz, float u, float v) {
            p[n * 3] = x;
            p[n * 3 + 1] = y;
            p[n * 3 + 2] = z;
            q[n * 3] = nx;
            q[n * 3 + 1] = ny;
            q[n * 3 + 2] = nz;
            t[n * 2] = u;
            t[n * 2 + 1] = v;
            n++;
        }

        // A box that grows forward from its place, in the skin of the back of the hand.
        private void caixa(Matrix4f onde, float w, float h, float d, int tw, int th) {
            for (int f = 0; f < 6; f++) {
                Vector3f no = onde.transformDirection(new Vector3f(f == 0 ? 1 : f == 1 ? -1 : 0, f == 2 ? 1 : f == 3 ? -1 : 0, f == 4 ? 1 : f == 5 ? -1 : 0));
                for (int c = 0; c < 4; c++) {
                    float a = c == 1 || c == 2 ? 1 : 0, b = c >= 2 ? 1 : 0;
                    Vector3f v = onde.transformPosition(f < 2 ? new Vector3f((.5f - f) * w, (a - .5f) * h, b * d) : f < 4 ? new Vector3f((a - .5f) * w, (2.5f - f) * h, b * d)
                            : new Vector3f((a - .5f) * w, (b - .5f) * h, f == 4 ? d : 0));
                    ponto(v.x, v.y, v.z, no.x, no.y, no.z, (44.2f + 2.6f * a) / tw, (30.2f + 1.6f * b) / th);
                }
            }
        }

        void livra() {
            PiccoloPecas.livra(m);
            m = null;
        }
    }

    // ---------- the heavy clothes ----------

    // Solid, with the folds of cloth; they fly off, fall and stay there.
    static final class Roupa {
        static final int CAPA = 0, OMBREIRA = 1, TURBANTE = 2;
        private static final float[] BRANCO = {.93f, .93f, .97f}, ROXO = {.40f, .24f, .58f};
        private static final float[][][] CAIXAS = {{{.62f, 1.05f, .05f, 0, -.525f, 0, 0}},
                {{.60f, .13f, .42f, -.36f, 0, 0, 0}, {.60f, .13f, .42f, .36f, 0, 0, 0}, {.44f, .10f, .10f, -.46f, -.08f, .14f, 0}, {.44f, .10f, .10f, .46f, -.08f, .14f, 0}},
                {{.58f, .13f, .58f, 0, 0, 0, 0}, {.54f, .12f, .54f, 0, .12f, 0, 0}, {.42f, .10f, .42f, 0, .22f, 0, 1}, {.22f, .06f, .22f, 0, .29f, 0, 1}}};
        private final Mesh[] m = new Mesh[3];

        private static Mesh faz(int qual) {
            int sx = qual == CAPA ? 14 : 1, sy = qual == CAPA ? 12 : 1;
            List<float[]> l = new ArrayList<>();
            for (float[] c : CAIXAS[qual]) {
                for (int f = 0; f < 6; f++) {
                    int na = f < 2 ? 1 : sx, nb = f == 2 || f == 3 ? 1 : sy;
                    for (int i = 0; i < na; i++) {
                        for (int j = 0; j < nb; j++) {
                            for (int k = 0; k < 4; k++) {
                                float a = (i + (k == 1 || k == 2 ? 1 : 0)) / (float) na - .5f, b = (j + (k >= 2 ? 1 : 0)) / (float) nb - .5f;
                                float[] q = f < 2 ? new float[] {.5f - f, b, a} : f < 4 ? new float[] {a, 2.5f - f, b} : new float[] {a, b, 4.5f - f};
                                float[] cor = c[6] > 0 ? ROXO : BRANCO;
                                l.add(new float[] {q[0] * c[0] + c[3], q[1] * c[1] + c[4], q[2] * c[2] + c[5], f == 0 ? 1 : f == 1 ? -1 : 0, f == 2 ? 1 : f == 3 ? -1 : 0, f == 4 ? 1 : f == 5 ? -1 : 0,
                                        cor[0], cor[1], cor[2]});
                            }
                        }
                    }
                }
            }
            int n = l.size();
            float[] p = new float[n * 3], q = new float[n * 3], c = new float[n * 3];
            int[] ix = new int[n / 4 * 6];
            for (int i = 0; i < n; i++) {
                System.arraycopy(l.get(i), 0, p, i * 3, 3);
                System.arraycopy(l.get(i), 3, q, i * 3, 3);
                System.arraycopy(l.get(i), 6, c, i * 3, 3);
            }
            for (int i = 0; i < n / 4; i++) {
                System.arraycopy(new int[] {i * 4, i * 4 + 1, i * 4 + 2, i * 4, i * 4 + 2, i * 4 + 3}, 0, ix, i * 6, 6);
            }
            return new Mesh(ix).data(0, 3, p).data(1, 3, q).data(6, 3, c);
        }

        void desenha(UltAto a, int qual, Matrix4f onde, float dobra, float luz) {
            if (m[qual] == null) {
                m[qual] = faz(qual);
            }
            a.desenha("pc_roupa", m[qual], 0, UltGl.SOLIDA, new Vals().set("uDobra", dobra).set("uCapa", qual == CAPA ? 1 : 0).set("uLm", luz).mat("modelMatrix", onde));
        }

        void livra() {
            for (int i = 0; i < 3; i++) {
                PiccoloPecas.livra(m[i]);
                m[i] = null;
            }
        }
    }

    // A point on the skin of somebody who stands, from the feet: x to the left, z ahead.
    private static final float[][] CX = {{0, 1.64f, 0, .25f, .25f, .25f, 1.2f}, {0, 1.05f, 0, .24f, .36f, .13f, 2}, {-.35f, 1.05f, 0, .11f, .36f, .12f, 1}, {.35f, 1.05f, 0, .11f, .36f, .12f, 1},
            {-.12f, .35f, 0, .12f, .35f, .12f, 1.1f}, {.12f, .35f, 0, .12f, .35f, .12f, 1.1f}};

    static Vector3f pele(Sorte r) {
        double k = r.d() * 7.4;
        int i = 0;
        while (i < 5 && (k -= CX[i][6]) > 0) {
            i++;
        }
        float[] c = CX[i], q = {r.f() * 2 - 1, r.f() * 2 - 1, r.f() * 2 - 1};
        int f = (int) (r.d() * 6);
        q[f % 3] = f > 2 ? 1.15f : -1.15f;
        return new Vector3f(c[0] + q[0] * c[3], c[1] + q[1] * c[4], c[2] + q[2] * c[5]);
    }
}
