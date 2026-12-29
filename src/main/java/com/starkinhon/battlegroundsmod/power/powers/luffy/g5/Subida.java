// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;

import java.util.List;

import net.minecraft.world.phys.Vec3;

// The way of the Giant's transformation (golpes/gigante.js), the same for the server and for his own client: up over the
// clouds and a little back, where he hangs choosing who to step on, and straight down with the foot in front.
// Seconds are the page's: the key is at INI.
public final class Subida {
    public static final double INI = .7, EST = INI + .4, ENTRA = EST + .42, R1 = 3.1, R2 = 4.2, R3 = 5.3, SAI = 6.25, VAI = SAI + .42, PISA = SAI + .95, LEV = PISA + 1.5;
    // the end: he deflates like a balloon let go
    public static final double VOA = 1.5, SENTA = 1.7;
    // the ticks (from the key) when he chooses, when the foot lands and when he walks
    public static final int TRAVA = 104, PISOU = 130, ANDA = 167;
    public static final double GIGA = 5, OLHO = 1.62 * GIGA;
    // how high his feet go, how far back, and how far ahead of the scene's start the foot lands and he ends up standing
    public static final double ALTO = 121, RECUA = 40, ALVO = 13, FICA = 8;

    public final Vec3 pes, frente;
    // how much of ALTO there is room for
    public final double alto;
    // where the foot goes, the way he is facing there, and the ground he ends up on
    public Vec3 alvo, rumo;
    public double solo;

    public Subida(Vec3 pes, Vec3 frente, double alto) {
        this.pes = pes;
        this.frente = frente;
        this.alto = alto;
        alvo = pes.add(frente.scale(ALVO));
        rumo = frente;
        solo = pes.y;
    }

    public void mira(Vec3 onde, Vec3 dir, double chao) {
        alvo = onde;
        rumo = dir;
        solo = chao;
    }

    // where he hangs
    public Vec3 poleiro() {
        return pes.add(frente.scale(-RECUA * alto / ALTO)).add(0, alto, 0);
    }

    // the scene's start once he has chosen
    public Vec3 base() {
        return alvo.add(rumo.scale(-ALVO));
    }

    public Vec3 fica() {
        Vec3 p = base().add(rumo.scale(FICA));
        return new Vec3(p.x, solo, p.z);
    }

    public Vec3 onde(double t) {
        double s = su((t - EST) / .75), g = su((t - SAI + .1) / .4), d = su((t - VAI - .04) / .52);
        Vec3 p = pes.lerp(poleiro(), s);
        if (g > 0) {
            Vec3 b = base().add(rumo.scale(-8));
            p = p.lerp(new Vec3(b.x, Math.min(p.y, alvo.y + Math.max(20, 72 * alto / ALTO)), b.z), g);
        }
        if (d <= 0) {
            return p;
        }
        // the ground is still there when he lands: he goes down with it as it opens
        Vec3 f = fica();
        return p.lerp(new Vec3(f.x, mx(Math.max(solo, alvo.y), solo, su((t - PISA - .35) / .5)), f.z), d);
    }

    // ---------- the balloon let go ----------

    private static final double[][] VOO = {{0, 0, 0}, {2, 7, 3}, {-5, 12, 8}, {3, 15, 13}, {7, 9, 7}, {-3, 13, 1}, {-5, 6, 7}, {1, 8, 7}, {0, 0, 0}};
    private static final List<V3> PONTOS = java.util.Arrays.stream(VOO).map(p -> new V3(p[0], p[1], p[2])).toList();

    // u = 0 to 1; teto = how high there is room for
    public static V3 voo(double u, double teto) {
        double q = G5Conta.cl(u) * (PONTOS.size() - 1);
        int i = Math.min(PONTOS.size() - 2, (int) q);
        double w = q - i;
        V3 b = PONTOS.get(i), c = PONTOS.get(i + 1), a = i > 0 ? PONTOS.get(i - 1) : b.clone().vezes(2).sub(c),
                d = i + 2 < PONTOS.size() ? PONTOS.get(i + 2) : c.clone().vezes(2).sub(b);
        V3 p = new V3(eixo(a.x, b.x, c.x, d.x, w), eixo(a.y, b.y, c.y, d.y, w), eixo(a.z, b.z, c.z, d.z, w));
        double k = Math.min(1, teto / 15);
        p.x *= k;
        p.y = Math.max(0, p.y * k);
        p.z *= k;
        return p;
    }

    // seconds since he let go -> how far along
    public static double anda(double q) {
        return su(q / VOA) * .35 + .65 * G5Conta.cl(q / VOA);
    }

    private static double eixo(double a, double b, double c, double d, double t) {
        return .5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - 3 * c + d - a) * t * t * t);
    }

    public static double tam(double t, double fura, double cai) {
        return mx(GIGA, 1, su((t - fura) / (cai - fura - .15)));
    }
}
