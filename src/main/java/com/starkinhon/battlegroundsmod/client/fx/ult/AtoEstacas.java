// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Folhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Lascas;
import com.starkinhon.battlegroundsmod.client.fx.ult.HashiramaPecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.hashirama.HsNet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

// Mar de Estacas (X): the palm hits the ground, rows of stakes run after the target under a heavy grey sky, and end in a flower of
// eleven that close on one point. The stakes themselves are HsMata's (they stay).
final class AtoEstacas extends AtoHashirama {
    private static final float BATE = INICIO + .35f;
    private final Sorte r = new Sorte(914);
    private final Lascas terra, casca;
    private final Folhas folhas;
    private final List<Fileira> fileiras = new ArrayList<>();
    private Vector3f flor;
    private float abriu = -1;
    private boolean bateu;

    private record Fileira(Vector3f p, float w, float t, int k) {
    }

    AtoEstacas(int dono, Vec3 onde, Vec3 dir, double agora) {
        super(HsNet.S_STAKES, dono, onde, dir, agora, INICIO);
        bloom = .16f;
        v.set("uAmb", .70f, .72f, .76f).set("uFogE", .44f, .46f, .48f).set("uDes", .2f).set("uRim", .2f).set("uEsc", .25f).set("uCorL", 1, .95f, .66f);
        ceu(new float[] {.60f, .57f, .50f}, new float[] {.27f, .31f, .37f}, new float[] {.19f, .215f, .26f}, new float[] {.58f, .575f, .54f}, .75f);
        v.set("uMc", pe.x + rx * 40, pe.z + rz * 40);
        terra = peca(new Lascas(this, pal, 51, HashiramaPecas.TERRA, 22));
        casca = peca(new Lascas(this, pal, 52, HashiramaPecas.LENHA, 22));
        folhas = peca(new Folhas(this, pal, 53));
    }

    @Override
    void evento(int kind, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        switch ((int) a % 10) {
            case 1 -> {
                marco(agora, BATE);
                bateu = true;
            }
            case 2 -> fileira(pal.local(pos), pal.local(pos.add(dir)), b, (int) c, agora(agora));
            case 3 -> flor(pal.local(pos), agora(agora));
            default -> {
            }
        }
    }

    private void fileira(Vector3f p, Vector3f ate, float w, int k, float t) {
        fileiras.add(new Fileira(p, w, t, k));
        Vector3f d = ate.sub(p);
        d.y = 0;
        d.normalize();
        int n = Math.max(3, Math.round(w / 3.4f));
        for (int j = 0; j < n; j++) {
            float off = (j / (float) (n - 1) - .5f) * w, x = p.x - d.z * off, z = p.z + d.x * off, tt = t + .05f * r.f(), g = 1.6f;
            for (int i = 0; i < n(9); i++) {
                float a = r.f() * 6.28f;
                terra.mais(x + cos(a) * g, p.y + .2f, z + sin(a) * g, cos(a) * (2 + 8 * r.f()) + d.x * 4, 7 + 14 * r.f(), sin(a) * (2 + 8 * r.f()) + d.z * 4, tt + .04f * r.f(), 2.4f + r.f(), .14f + .65f * r.f() * r.f(), p.y);
            }
            for (int i = 0; i < 4; i++) {
                casca.mais(x, p.y + 2 + 6 * r.f(), z, (r.f() - .5f) * 12, 3 + 7 * r.f(), (r.f() - .3f) * 12, tt + .06f, 2.6f, .12f + .3f * r.f(), p.y);
            }
        }
        for (int i = 0; i < 6; i++) {
            float off = (r.f() - .5f) * w;
            folhas.mais(p.x - d.z * off, p.y + 1 + 5 * r.f(), p.z + d.x * off, (r.f() - .5f) * 7, 6 + 8 * r.f(), 2 + 5 * r.f(), t + .1f * r.f(), 3.4f + 1.5f * r.f(), .13f + .12f * r.f(), p.y, false);
        }
    }

    private void flor(Vector3f c, float t) {
        flor = c;
        abriu = t;
        for (int i = 0; i < n(260); i++) {
            float a = r.f() * 6.28f, q = 4 + 6 * r.f();
            terra.mais(c.x + cos(a) * q, c.y + .2f, c.z + sin(a) * q, cos(a) * (4 + 20 * r.f()), 9 + 24 * r.f(), sin(a) * (4 + 20 * r.f()), t + .04f * r.f(), 3 + r.f(), .2f + 1.2f * r.f() * r.f(), c.y);
        }
        for (int i = 0; i < n(90); i++) {
            float a = r.f() * 6.28f;
            casca.mais(c.x + cos(a) * 2, c.y + 12 + 8 * r.f(), c.z + sin(a) * 2, cos(a) * (5 + 14 * r.f()), 4 + 12 * r.f(), sin(a) * (5 + 14 * r.f()), t + .22f + .05f * r.f(), 3.2f, .14f + .4f * r.f(), c.y);
        }
    }

    @Override
    void quadro(double agora) {
        float q = bateu ? t - BATE : -1, b = abriu < 0 ? -1 : t - abriu;
        List<Nuvem> l = new ArrayList<>();
        if (b > 0) {
            l.add(new Nuvem(flor, b, 3.6f, 5 + 16 * (1 - exp(-b * 2)), 5 + 5 * (1 - exp(-b * 1.8f)), 7 + 9 * (1 - exp(-b * 1.8f)), false, 1.05f, .8f, 71));
        }
        // the newest rows first: four clouds at most
        for (int i = fileiras.size() - 1; i >= 0; i--) {
            Fileira f = fileiras.get(i);
            float x = t - f.t;
            if (f.k % 3 == 1) {
                l.add(new Nuvem(f.p, x, 2.1f, f.w * .30f + 2.5f * (1 - exp(-x * 3)), 2.6f + 2 * (1 - exp(-x * 2)), 3.4f + 4.5f * (1 - exp(-x * 3)), false, .8f, .7f, f.k * 7));
            }
        }
        HashiramaPecas.poeira(this, l, 36);
        float f = su((tc - INICIO) / .6f) * (1 - su((t - fim() + 1.2f) / 1.1f));
        fecha(f, t, 0, .75f);
        escuro(.48f * f);
        if (b > 0) {
            luz(flor.x, flor.y + 18, flor.z, .5f, 14, .9f * exp(-b * 5));
        } else {
            luz(0, .8f, .5f, .5f, 4.5f, .7f * su((t - INICIO) / .3f) * (q < 0 ? 1 : exp(-q * 4)));
        }
        v.set("uVento", q > 0 ? 1.4f * exp(-q) + (b > 0 ? 1.6f * exp(-b * 1.4f) : 0) : 0);
    }

    @Override
    boolean grande() {
        return true;
    }

    @Override
    float[] cor() {
        return new float[] {.66f, .68f, .70f};
    }

    @Override
    float fim() {
        return abriu >= 0 ? abriu + 4.2f : falou + 2.4f;
    }
}
