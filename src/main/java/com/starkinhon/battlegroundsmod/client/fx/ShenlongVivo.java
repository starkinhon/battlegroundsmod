// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import java.util.List;

import com.starkinhon.battlegroundsmod.universe.shenlong.Shen;

// Shenlong while he waits for the wish (Stark 2026-12-31: "o dragão poderia se mexer um pouco né, com o céu de fundo"). The
// scene's own time stops at the menu; this one never does. It carries what the approved preview (dragao.js) adds then: the
// wide wave of the body, the breath, the head that looks at the wish under the mouse, the mouth that talks, the sky that
// turns and the bolts far behind. m goes from 0 (the cutscene as it was) to 1 as the menu opens.
public final class ShenlongVivo {
    static double life, m, yaw, pit, forca, boca = .08, tranco, ceu;
    static double[] bob = {0, 0, 0};
    static double raio = -1e9;
    static List<double[]> segs = List.of();
    private static double fala = -1e9, dura, nega = -1e9, ruge = -1e9, prox;
    private static double paraX, paraY, paraForca;
    private static int vez;

    private ShenlongVivo() {
    }

    static void zera() {
        life = m = yaw = pit = forca = tranco = paraX = paraY = paraForca = 0;
        boca = .08;
        ceu = 0;
        bob = new double[] {0, 0, 0};
        raio = fala = nega = ruge = -1e9;
        prox = Shen.T_MENU + 3.2;
        segs = List.of();
    }

    // ---- what the menu tells him (client/x1/ShenlongWishScreen)

    // Where the wish is: x -1 left, 1 right; y 1 top, -1 bottom. f = how much of it was already held.
    public static void olha(double x, double y, double f) {
        paraX = x;
        paraY = y;
        paraForca = f;
    }

    public static void diz(String s) {
        fala = life;
        dura = Math.min(2.6, .35 + s.length() * .035);
    }

    public static void nega() {
        nega = life;
    }

    static void ruge() {
        ruge = life;
        paraX = paraY = paraForca = 0;
        cai();
    }

    // true when a bolt has just fallen
    static boolean trovao(double antes, double agora) {
        return raio > antes && raio <= agora;
    }

    private static void cai() {
        raio = life;
        vez++;
        prox = life + 5.2 + Shen.hash(vez) * 5.2;
        segs = Shen.boltFar(911 + vez * 137);
    }

    // Once a frame. agora = seconds since he was called; t = the scene's time.
    static void passo(double agora, double t, boolean espera) {
        double s = Math.min(.1, Math.max(0, agora - life));
        life = agora;
        m = Shen.sm(Shen.T_MENU, Shen.T_MENU + 1.5, espera ? agora : Math.max(agora, t));
        if (m <= 0) {
            return;
        }
        double k = Math.min(1, s * 3.2);
        ceu += s * 1.35 * (1 + forca * 5);
        yaw += (paraX * (paraX < 0 ? .2 : .28) - yaw) * k;
        pit += ((paraY < 0 ? paraY * .05 : paraY * .1) - pit) * k;
        forca += (paraForca - forca) * Math.min(1, s * 6);
        double b = .09 + .035 * Math.sin(life * 1.7), r = life - ruge;
        if (life - fala < dura) {
            b = .08 + .18 * Math.abs(Math.sin(life * 8.3 + Math.sin(life * 2.9) * 2)) * (.6 + .4 * Math.sin(life * 1.7));
        }
        tranco = r < 1.7 ? Math.sin(Math.min(1, r / 1.7) * Math.PI) * .8 : 0;
        if (r < 1.7) {
            b = .1 + .24 * Math.sin(r / 1.7 * Math.PI);
        } else if (!espera) {
            b = Shen.jaw(t);
        }
        boca += (b - boca) * Math.min(1, s * 16);
        if (espera && life > prox) {
            cai();
        }
    }

    // How much of the bolt behind him is still lit.
    static double clarao() {
        return Shen.boltLife(life, raio) * .8;
    }

    static double balanco(double a, double b) {
        return a + (b - a) * m;
    }

    // Turns the head (x side, up, f forward) and says where it goes.
    static double[][] cabeca(double[] x, double[] up, double[] f, double[] bobAntes) {
        double n = life - nega, neg = n < 1.5 ? Math.sin(n * 11) * .2 * (1 - n / 1.5) : 0;
        double yw = (yaw + neg + Math.sin(life * .55) * .055) * m, pt = (pit + Math.sin(life * .73 + 1) * .045 - tranco * .03) * m,
                rl = (Math.sin(life * .47 + 2) * .05 - yaw * .22) * m;
        double lado = balanco(bobAntes[0], Math.sin(life * .62) * .45 + yaw * .7 + .5), alto = balanco(bobAntes[1], Math.sin(life * .95 + 1) * .38),
                frente = m * (forca * 1.1 + Math.sin(life * .5) * .3 + tranco * .9);
        double[] ir = Shen.add(Shen.add(Shen.mul(x, lado), Shen.mul(up, alto)), Shen.mul(f, frente));
        bob = Shen.mul(ir, m);
        double[][] a = gira(f, x, yw);
        f = a[0];
        x = a[1];
        a = gira(f, up, pt);
        f = a[0];
        up = a[1];
        a = gira(x, up, rl);
        return new double[][] {a[0], a[1], f, ir};
    }

    static double[][] gira(double[] a, double[] b, double g) {
        double c = Math.cos(g), s = Math.sin(g);
        return new double[][] {Shen.add(Shen.mul(a, c), Shen.mul(b, s)), Shen.add(Shen.mul(b, c), Shen.mul(a, -s))};
    }

    // The middle of the body at the arc a, d behind the head.
    static double[] centro(Shen.Frame f, double a, double d, double settle) {
        double[] s = Shen.sway(a, d, life, settle);
        if (m > 0) {
            double[] w = Shen.swayLive(a, d, life);
            s = new double[] {balanco(s[0], w[0]), balanco(s[1], w[1])};
        }
        double[] c = Shen.add(f.p(), Shen.add(Shen.mul(f.b(), s[0]), Shen.mul(f.n(), s[1])));
        return m > 0 && d < 16 ? Shen.add(c, Shen.mul(bob, 1 - Shen.sm(0, 16, d))) : c;
    }

    static double respira(double d, double r) {
        return m <= 0 ? r : r + Math.sin(d * .16 - life * 1.7) * .045 * r * Shen.sm(3, 12, d) * m;
    }
}
