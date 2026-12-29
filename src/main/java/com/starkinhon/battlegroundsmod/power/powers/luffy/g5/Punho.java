// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.luffy.g5;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;

import java.util.List;

// The fist of the Dawn Pistol (golpes/moldavel.js): nobody drew its curve. It leaves the way he aims and turns, up to so much a
// second, to where the target is now; with a wall in between it goes round it. A dash right at the end and it flies past.
public final class Punho {
    public static final double VEL = 40, VIRA = 15, COMP = 46, DT = 1 / 120.0, ALTO = .75;
    public static final int PASSOS = 6;
    public final V3 p, d;
    public double comp;
    private final Caminho c;
    private int i;
    private List<V3> via;
    private int prox;
    // step it lost the target, step it landed, or -1
    public int perde = -1, bate = -1;
    public boolean acabou;

    public Punho(Caminho c, V3 p, V3 d) {
        this.c = c;
        this.p = p.clone();
        this.d = d.clone().norm();
    }

    // how many steps so far
    public int passos() {
        return i;
    }

    // One step. alvo = the middle of the target, or null: straight ahead, up to "reto" blocks.
    public void passo(V3 alvo, double reto) {
        i++;
        double v = VEL * mx(.75, 1, cl(i / 8.0));
        if (perde < 0 && alvo != null) {
            double dist = p.dist(alvo);
            V3 mira = alvo;
            if (i >= prox) {
                prox = i + 2 * PASSOS;
                via = c.ve(p, alvo) ? null : c.rota(p, alvo);
            }
            if (via != null) {
                mira = c.mira(p, via);
            }
            V3 q = mira.clone().sub(p).norm();
            double an = Math.acos(cl(d.dot(q), -1, 1));
            v *= 1 - .5 * cl(an / 1.8);
            double g = Math.min(an, VIRA * (via != null ? 1.6 : 1) * (dist < 4 ? 1.7 : 1) * DT);
            if (an > 1e-4) {
                V3 e = d.clone().cross(q);
                if (e.len2() < 1e-5) {
                    e.set(0, 1, 0);
                }
                d.gira(e.norm(), g).norm();
            }
        } else if (perde >= 0) {
            v *= Math.max(0, 1 - (i - perde) * DT / .26);
        }
        V3 w = d.clone().vezes(v * DT), n = p.clone().add(w);
        if (c.duro(n)) {
            if (!c.duro(p.x + w.x, p.y, p.z)) {
                p.x += w.x;
            }
            if (!c.duro(p.x, p.y + w.y, p.z)) {
                p.y += w.y;
            }
            if (!c.duro(p.x, p.y, p.z + w.z)) {
                p.z += w.z;
            }
            if (alvo == null && perde < 0) {
                perde = i;
            }
        } else {
            p.copy(n);
        }
        if (c.duro(p.x, p.y - ALTO, p.z)) {
            double y = Math.floor(p.y - ALTO) + 1 + ALTO;
            if (!c.duro(p.x, y, p.z)) {
                p.y = y;
            }
        }
        comp += v * DT;
        if (perde >= 0) {
            acabou = (i - perde) * DT > .27;
        } else if (alvo != null && p.dist(alvo) < .85) {
            bate = i;
            acabou = true;
        } else if (comp > (alvo == null ? reto : COMP)) {
            perde = i;
        }
    }
}
