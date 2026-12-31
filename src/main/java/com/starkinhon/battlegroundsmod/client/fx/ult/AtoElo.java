// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.InoPecas.Fios;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.InoNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// C, Elo Mental: threads of thought from her forehead to each head and then from head to head; what one of them takes runs along the
// thread to the others, and one that is pulled too far comes undone and whips.
final class AtoElo extends AtoIno {
    private static final float ENTRE = 8 * TK, SOLTA = .55f, DOR = 9 * TK;

    // toda: it runs on every one of her threads (one enemy alone, tied to her)
    private record Pulso(int de, int para, float t) {
    }

    private final int[] quem;
    private final Vector3f[] onde;
    private final float[] arrebentou, apanhou;
    private final List<Pulso> pulsos = new ArrayList<>();
    private final Fios fios = new Fios();
    private final Vector3f f = new Vector3f();
    private float acabou = -1;

    AtoElo(int dono, Vec3 pos, Vec3 dir, int n, double agora) {
        super(InoNet.ELO, dono, pos, dir, 5, agora);
        n = Math.max(1, Math.min(3, n));
        quem = new int[n];
        onde = new Vector3f[n];
        arrebentou = new float[n];
        apanhou = new float[n];
        java.util.Arrays.fill(quem, -1);
        java.util.Arrays.fill(arrebentou, -1);
        java.util.Arrays.fill(apanhou, -9);
        peca(fios, fios::livra);
    }

    private int qual(int id) {
        for (int i = 0; i < quem.length; i++) {
            if (quem[i] == id) {
                return i;
            }
        }
        return -1;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        switch (fase) {
            case 1 -> {
                int i = (int) c;
                if (i >= 0 && i < quem.length) {
                    quem[i] = (int) b;
                    onde[i] = rel(pos);
                    AtoMentes.acorda();
                }
            }
            case 2 -> {
                int i = (int) b;
                if (i >= 0 && i < quem.length && arrebentou[i] < 0) {
                    arrebentou[i] = t;
                }
            }
            case 3 -> {
                acabou = t;
                for (int i = 0; i < quem.length; i++) {
                    arrebentou[i] = arrebentou[i] < 0 ? t : arrebentou[i];
                }
            }
            case 4 -> {
                pulsos.add(new Pulso(qual((int) b), qual((int) c), t));
                int i = qual((int) b);
                if (i >= 0 && t - apanhou[i] > .1f) {
                    apanhou[i] = t;
                    caco(t, onde[i], 24);
                }
            }
            default -> {
            }
        }
    }

    // The thread between two of them that is still whole, where the light is on it.
    private float pulso(int a, int b) {
        for (int i = pulsos.size() - 1; i >= 0; i--) {
            Pulso p = pulsos.get(i);
            float k = (t - p.t) / DOR;
            if (k < 1.05f && (p.de == a && p.para == b || p.de == b && p.para == a)) {
                return p.de == a ? k : 1 - k;
            }
        }
        return -9;
    }

    @Override
    void quadro(double agora) {
        Entity e = entidade();
        if (e != null) {
            f.set(testa(e));
        }
        for (int i = 0; i < quem.length; i++) {
            Entity x = quem(quem[i]);
            if (x != null) {
                onde[i] = meio(x);
            }
        }
        if (s < .6f) {
            acende(f, .5f * sin(cl(s / .6f, 0, 1) * PI) * corta, .4f);
        }
        for (int i = pulsos.size() - 1; i >= 0; i--) {
            Pulso p = pulsos.get(i);
            if (t - p.t > DOR) {
                // it got there: he feels it too
                pulsos.remove(i);
                if (p.para >= 0 && onde[p.para] != null) {
                    apanhou[p.para] = t;
                    caco(t, onde[p.para], 22);
                    AtoMentes.varre(quem[p.para], 1.4f, .45f);
                }
            }
        }
        for (int i = 0; i < quem.length; i++) {
            float w = t - apanhou[i];
            if (onde[i] != null && w >= 0 && w < .35f) {
                amassa(onde[i], 1.3f, .16f * (1 - w / .35f), 2, w / .35f);
                acende(onde[i], .6f * (1 - w / .35f), .5f);
            }
            float a = t - arrebentou[i];
            int j = (i + 1) % quem.length;
            if (arrebentou[i] >= 0 && a < .3f && onde[i] != null && (onde[j] != null && quem.length > 1)) {
                Vector3f m = new Vector3f(onde[i]).lerp(onde[j], .5f);
                acende(m, .8f * (1 - a / .3f), .5f);
                amassa(m, 1.6f, .15f * (1 - a / .3f), 2, a / .3f);
            }
            if (acabou < 0 && !cortado() && s > .3f && quem[i] >= 0 && preso(i)) {
                AtoMentes.prende(quem[i], .9f * su((s - .3f) / .2f), .22f);
            }
        }
    }

    // Is any thread still on this one?
    private boolean preso(int i) {
        int n = quem.length;
        return n == 1 || n == 2 && arrebentou[0] < 0 || n == 3 && (arrebentou[i] < 0 || arrebentou[(i + 2) % 3] < 0);
    }

    private void fio(int k, Vector3f a, Vector3f b, float cresce, float al, float cai, float grosso, float pulso, float quando) {
        float w = quando < 0 ? 0 : cl((t - quando) / SOLTA, 0, 1);
        if (a != null && b != null && w < 1) {
            fios.poe(k, a, b, cresce, al * corta, cai, grosso, pulso, w);
        }
    }

    @Override
    void frente() {
        int n = quem.length;
        fios.limpa();
        for (int i = 0; i < n; i++) {
            if (n == 1) {
                float p = pulso(-1, i);
                fio(i, f, onde[i], su(s / (6 * TK)), 1, .12f, .019f, p > -5 ? p : 1 - (s * .5f % 1.6f), arrebentou[0]);
            } else if (s < 1.25f) {
                fio(i, f, onde[i], su((s - i * 1.2f * TK) / (6 * TK)), 1 - su((s - 18 * TK) / (6 * TK)), -.25f + .2f * i, .015f, 1 - (s * 1.6f + i * .3f) % 1, -1);
            }
            int j = (i + 1) % n;
            if (n == 1 || n == 2 && i == 1 || onde[i] == null || onde[j] == null) {
                continue;
            }
            // near the end of its reach it is stretched thin and straight
            float puxa = su((onde[i].distance(onde[j]) - 6) / 5.5f);
            fio(3 + i, onde[i], onde[j], su((s - ENTRE - i * TK) / (6 * TK)), 1, .30f - .28f * puxa, .021f * (1 - .35f * puxa), pulso(i, j), arrebentou[i]);
        }
        fios.desenha(this, t);
        for (int i = 0; i < n; i++) {
            if (onde[i] == null || porDentro(quem[i])) {
                continue;
            }
            float w = t - apanhou[i], li = acabou < 0 && preso(i) ? su((s - .3f) / .2f) * corta : 0;
            if (w >= 0 && w < .4f) {
                clarao.desenha(this, onde[i], .5f + sai(w * 5), (1 - w / .4f) * corta);
            } else {
                clarao.desenha(this, onde[i], .42f * li, .22f);
            }
        }
        super.frente();
    }

    @Override
    float fim() {
        return acabou >= 0 ? acabou + 1 : s > 7 ? t : t + 2;
    }
}
