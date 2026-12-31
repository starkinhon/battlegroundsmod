// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.combat.clash;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.Mth;

// The rules of the tug of war, with nothing of the world in them (forja/clash-v2/site/regras.js, approved by Stark
// 2026-12-31). x = where the clash is: 0 in the middle, +1 on top of side B, -1 on top of side A. Side 0 = A, 1 = B.
public final class Disputa {
    // the longest it lasts (s); whoever is ahead then wins
    static final double TETO = 7.5;
    static final double EMPATE = 0.02;
    // when each level begins (s)
    static final double[] NIVEL = {0, 1.9, 3.8};
    // more than 12 presses a second count for nothing (a macro gains nothing)
    static final double TETO_APERTO = 12;
    // presses that fill the all or nothing
    static final double CHEIA = 15;
    static final double PREPARO = 0.32;
    static final double EXPLODE = 0.38;
    static final double FORCA = 0.40;
    // two all or nothings this close cancel each other
    static final double ANULA = 0.5;
    static final double CANSA = 1.1;
    // points from which the stronger one swallows the other
    static final int ENGOLE = 12;

    public static final int CHEIO = 1, PREPARA = 2, SOLTOU = 3, ANULOU = 4, SUBIU = 5;

    // what: one of the above; side: who (the level, for SUBIU)
    record Aviso(int what, int side) {
    }

    // One all or nothing under way.
    private static final class Tudo {
        double q;
        final double em;
        boolean bateu;

        Tudo(double em) {
            this.em = em;
        }
    }

    final int[] forcas;
    private final double van;
    // the side that swallows the other, -1 when the presses decide
    final int forte;
    double t;
    double x;
    final double[] ritmo = new double[2];
    final double[] energia = new double[2];
    final int[] apertos = new int[2];
    private final Tudo[] tudo = new Tudo[2];
    private final double[] cansa = new double[2];
    private final double[] balde = new double[2];
    private double segura;
    int nivel;
    boolean fim;
    // 1 A won, -1 B won, 0 a draw
    int quem;
    final List<Aviso> avisos = new ArrayList<>();

    Disputa(int a, int b) {
        forcas = new int[] {a, b};
        int d = a - b;
        van = Math.abs(d) < ENGOLE ? d : 0;
        forte = Math.abs(d) < ENGOLE ? -1 : d > 0 ? 0 : 1;
    }

    private static double su(double u) {
        u = Mth.clamp(u, 0, 1);
        return u * u * (3 - 2 * u);
    }

    void aperta(int l) {
        if (fim || balde[l] >= 2) {
            return;
        }
        balde[l]++;
        ritmo[l] += 1 / 0.6;
        apertos[l]++;
        if (energia[l] < 1 && tudo[l] == null) {
            energia[l] = Math.min(1, energia[l] + 1 / CHEIA);
            if (energia[l] >= 1) {
                avisos.add(new Aviso(CHEIO, l));
            }
        }
    }

    // The Shift: everything at once, only with the bar full.
    boolean solta(int l) {
        if (fim || energia[l] < 1 || tudo[l] != null) {
            return false;
        }
        energia[l] = 0;
        tudo[l] = new Tudo(t);
        avisos.add(new Aviso(PREPARA, l));
        return true;
    }

    // Seconds since this side's all or nothing began, -1 with none.
    double soltando(int l) {
        return tudo[l] == null ? -1 : tudo[l].q;
    }

    private double empurra(int l) {
        double r = ritmo[l] + 0.4 * Math.max(0, l == 1 ? -van : van);
        return (0.30 + 0.70 * (1 - Math.exp(-r / 5))) * (1 - 0.3 * su(cansa[l] / 0.4));
    }

    // How much of the full damage the weaker side takes: holding on is worth it.
    double dano() {
        return forte < 0 ? 1 : 1 - 0.6 * su(t / 5.2);
    }

    void passo(double dt) {
        if (fim) {
            return;
        }
        t += dt;
        for (int l = 0; l < 2; l++) {
            balde[l] = Math.max(0, balde[l] - dt * TETO_APERTO);
            ritmo[l] *= Math.exp(-dt / 0.6);
            cansa[l] = Math.max(0, cansa[l] - dt);
            boolean antes = energia[l] >= 1;
            energia[l] = tudo[l] != null ? 0 : Math.min(1, energia[l] + dt / 14);
            if (!antes && energia[l] >= 1) {
                avisos.add(new Aviso(CHEIO, l));
            }
        }
        int n = t < NIVEL[1] ? 0 : t < NIVEL[2] ? 1 : 2;
        if (n > nivel) {
            nivel = n;
            avisos.add(new Aviso(SUBIU, n));
        }
        double v;
        if (forte < 0) {
            double a = empurra(0), b = empurra(1);
            v = 2.7 * (0.35 + t / 3) * (a - b) / (a + b);
        } else {
            double dura = 2 + 3.6 * (1 - Math.exp(-ritmo[1 - forte] / 4.5)) - 0.5 * (1 - Math.exp(-ritmo[forte] / 5));
            v = (forte == 1 ? -1 : 1) / dura;
            if (segura > 0) {
                segura -= dt;
                v *= 0.05;
            }
        }
        for (int l = 0; l < 2; l++) {
            Tudo s = tudo[l], o = tudo[1 - l];
            if (s == null) {
                continue;
            }
            s.q += dt;
            if (o != null && !s.bateu && !o.bateu && s.q > PREPARO && o.q > 0.06 && Math.abs(s.em - o.em) < ANULA) {
                tudo[0] = tudo[1] = null;
                cansa[0] = cansa[1] = 0.5;
                avisos.add(new Aviso(ANULOU, -1));
                break;
            }
            if (s.q > PREPARO) {
                if (!s.bateu) {
                    s.bateu = true;
                    avisos.add(new Aviso(SOLTOU, l));
                    if (forte == 1 - l) {
                        // the weaker one can't turn it, only hold it still for a moment
                        segura = 1;
                    }
                }
                double k = (s.q - PREPARO) / EXPLODE, f = forte < 0 ? FORCA : forte == l ? 0.22 : 0;
                v += (l == 1 ? -1 : 1) * f / EXPLODE * 2 * (1 - Mth.clamp(k, 0, 1));
                if (k >= 1) {
                    tudo[l] = null;
                    cansa[l] = CANSA;
                }
            }
        }
        x = Mth.clamp(x + v * dt, -1, 1);
        if (Math.abs(x) >= 1) {
            acaba(x > 0 ? 1 : -1);
        } else if (t >= TETO) {
            acaba(forte >= 0 ? forte == 1 ? -1 : 1 : Math.abs(x) < EMPATE ? 0 : x > 0 ? 1 : -1);
        }
    }

    // Over, and who won (also when one side falls out: died, was knocked out of the move).
    void acaba(int quem) {
        fim = true;
        this.quem = quem;
    }

    // How a bot presses: r presses a second, contra the chance of answering the other's all or nothing in time.
    static final class Rival {
        private final Disputa d;
        private final int l;
        private final double r;
        private final double contra;
        private final net.minecraft.util.RandomSource rnd;
        private double prox = 0.1;
        private double usa = -1;
        private Tudo viu;

        // nivel: 0 weak, 1 middling, 2 strong
        Rival(Disputa d, int l, int nivel, net.minecraft.util.RandomSource rnd) {
            this.d = d;
            this.l = l;
            this.r = new double[] {3, 5, 7.5}[nivel];
            this.contra = new double[] {0.2, 0.45, 0.7}[nivel];
            this.rnd = rnd;
        }

        void passo(double dt) {
            prox -= dt;
            while (prox <= 0) {
                d.aperta(l);
                prox += 1 / (r * (1 + 0.12 * Math.sin(d.t * 1.7 + 2))) * (0.75 + 0.5 * rnd.nextDouble());
            }
            Tudo o = d.tudo[1 - l];
            if (o != null && viu != o) {
                viu = o;
                if (d.energia[l] >= 1 && rnd.nextDouble() < contra) {
                    usa = 0.10 + 0.2 * rnd.nextDouble();
                }
            }
            if (usa < 0 && d.energia[l] >= 1) {
                usa = 0.3 + 1.6 * rnd.nextDouble();
            }
            if (usa >= 0) {
                usa -= dt;
                if (usa <= 0) {
                    d.solta(l);
                    usa = -1;
                }
            }
        }
    }
}
