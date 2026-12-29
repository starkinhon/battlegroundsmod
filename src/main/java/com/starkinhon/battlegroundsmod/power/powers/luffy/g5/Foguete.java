// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;

import java.util.ArrayList;
import java.util.List;

// The way of the Dawn Rocket (golpes/dawn_rocket.js): pulled back by his own arms, shot at the target, and down again. The
// server flies it a step of 1/120 s at a time, the scene is told the points; where he is at a moment is the same sum for
// both. Times in ticks since the key.
public final class Foguete {
    public static final int PEGA = 4, OCULOS = 10, LANCA = 18, PASSOS = 6;
    public static final double NUNCA = 1e6, DT = 1 / 120.0, TRAS = 6.2, MEIO = 1.15;
    private static final double VEL = 66, VIRA = 5;

    // one step: the middle of him and the way he goes
    public record No(V3 p, V3 d) {
    }

    public final List<No> trilha = new ArrayList<>();
    private final V3 pes, frente;
    // how far back his arms pull him (less with a wall behind)
    public final double tras;
    public double bate = NUNCA, perde = NUNCA, larga = NUNCA, chao = NUNCA;
    // where the target stood, where he comes down, and the way he went (flat)
    public V3 alvo, pouso, rumo;
    public double comp;

    public Foguete(V3 pes, V3 frente, double tras) {
        this.pes = pes.clone();
        this.frente = frente.clone();
        this.tras = tras;
        rumo = frente.clone();
    }

    public V3 inicio() {
        return pes.clone().mais(frente, -tras).add(0, MEIO, 0);
    }

    public int passos() {
        return trilha.size() - 1;
    }

    public No ultimo() {
        return trilha.get(trilha.size() - 1);
    }

    // One step towards "mira" (null: straight on). apressa = how much faster than usual it may turn.
    public No passo(V3 mira, double apressa) {
        No a = ultimo();
        V3 p = a.p.clone(), d = a.d.clone();
        double v = VEL * mx(.45, 1, cl(trilha.size() / 10.0));
        if (mira != null) {
            V3 q = mira.clone().sub(p);
            double dist = q.len(), an = Math.acos(cl(d.dot(q.norm()), -1, 1));
            V3 e = d.clone().cross(q);
            if (an > 1e-4 && e.len2() > 1e-9) {
                d.gira(e.norm(), Math.min(an, VIRA * apressa * (dist < 7 ? 2 : 1) * DT)).norm();
            }
        }
        p.mais(d, v * DT);
        comp += v * DT;
        No n = new No(p, d);
        trilha.add(n);
        return n;
    }

    // The scene's own trail: from the last point to this one.
    public void anda(V3 p, V3 d, int passos) {
        if (trilha.isEmpty()) {
            trilha.add(new No(p, d));
            return;
        }
        No a = ultimo();
        double l = a.p.dist(p);
        for (int i = 1; i <= passos; i++) {
            double k = i / (double) passos, k2 = k * k, k3 = k2 * k;
            V3 q = a.p.clone().vezes(2 * k3 - 3 * k2 + 1).mais(a.d, (k3 - 2 * k2 + k) * l).mais(p, 3 * k2 - 2 * k3).mais(d, (k3 - k2) * l);
            trilha.add(new No(i == passos ? p : q, a.d.clone().lerp(d, k).norm()));
        }
    }

    // in the air at a moment
    public No em(double tk) {
        int n = trilha.size();
        if (n < 2) {
            return n == 0 ? new No(inicio(), frente.clone()) : trilha.get(0);
        }
        double x = cl((tk - LANCA) * PASSOS, 0, n - 1.001);
        int i = (int) x;
        No a = trilha.get(i), b = trilha.get(i + 1);
        return new No(a.p.clone().lerp(b.p, x - i), a.d.clone().lerp(b.d, x - i).norm());
    }

    public static double puxa(double tk) {
        return su((tk - PEGA) / (LANCA - PEGA - 1.6));
    }

    // Seen from the target: along the blow, and up.
    public V3 noAlvo(double y, double z) {
        return alvo.clone().mais(rumo, z).add(0, y, 0);
    }

    // It hit: when, where the target's feet were, and the ground under them.
    public void bateu(double tk, V3 alvo, double solo, V3 d) {
        bate = tk;
        larga = tk + 6.4;
        this.alvo = alvo.clone();
        rumo = plano(d);
        pouso = alvo.clone().mais(rumo, -1).y(solo);
        chao = larga + 20 * Math.max(.42, Math.sqrt(Math.max(0, alvo.y - solo) / 20));
    }

    // Nobody there: he rolls down to "pouso".
    public void perdeu(double tk, V3 pouso, V3 d) {
        perde = tk;
        this.pouso = pouso.clone();
        rumo = plano(d);
        chao = tk + 20 * Math.max(.5, Math.sqrt(Math.max(0, em(tk).p.y - MEIO - pouso.y) / 20));
    }

    private V3 plano(V3 d) {
        V3 r = new V3(d.x, 0, d.z);
        return r.len2() < 1e-4 ? frente.clone() : r.norm();
    }

    // His feet.
    public V3 pes(double tk) {
        if (tk < LANCA) {
            return pes.clone().mais(frente, -tras * puxa(tk));
        }
        if (tk < Math.min(bate, perde)) {
            return em(tk).p.clone().add(0, -1 - .15 * (1 - su((tk - LANCA) / 2)), 0);
        }
        if (perde < NUNCA) {
            double k = cl((tk - perde) / (chao - perde));
            V3 a = em(perde).p.clone().add(0, -1, 0);
            return a.clone().lerp(pouso, 1 - (1 - k) * (1 - k)).y(mx(a.y, pouso.y, k * k) + 3.4 * k * (1 - k));
        }
        double w = (tk - bate) / 20, k = cl((tk - larga) / (chao - larga));
        V3 b = noAlvo(.15 * (1 - su((tk - larga) / 6)) + 5.2 * k * (1 - k), -1.35 + .35 * su(w / .06));
        b.y -= (alvo.y - pouso.y) * k * k;
        return em(bate).p.clone().add(0, -1, 0).lerp(b, su(w / .06));
    }
}
