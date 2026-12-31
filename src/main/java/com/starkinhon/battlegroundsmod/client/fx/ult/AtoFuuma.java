// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Fuuma;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Leva;
import com.starkinhon.battlegroundsmod.client.fx.ult.NarutoPecas.Uzumaki;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.NarutoNet;

import net.minecraft.world.phys.Vec3;

// The clone thrown as a Fuuma Shuriken (Shift+B): dark steel with a bright edge, lying flat, with a blur of wind round the blades.
// The clone that comes out of it is AtoEmbosca.
final class AtoFuuma extends AtoNaruto {
    private final int id;
    private final Fuuma aco = new Fuuma();
    private final Uzumaki borrao = giro(new Uzumaki(NarutoPecas.VENTO, 1.1f, 12, 0));
    private final Fitas rasto = fitas(NarutoPecas.VENTO, 3, true);
    private final Poeira poeira = poeira(2);
    private final Vector3f p = new Vector3f(), passo = new Vector3f(0, 0, 1), de = new Vector3f();
    private float lanca = -1, acabou = -1, luzAqui = 1;
    private boolean ha;

    AtoFuuma(int dono, Vec3 pos, Vec3 dir, int id, double agora) {
        super(NarutoNet.FUUMA, dono, pos, dir, 81, agora, AZUL);
        this.id = id;
        rasto.joga(r, t, n(9), new Leva(0, .5f, .22f, .8f, .95f, .35f, 0, -3.6f, .3f, .05f, .7f));
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            lanca = t;
            de.set(rel(pos));
            passo.set((float) dir.x, (float) dir.y, (float) dir.z);
            if (dir.horizontalDistanceSqr() > 1.0e-6) {
                rumo(dir.x, dir.z);
            }
        } else if (fase == 2) {
            acabou = t;
        }
    }

    @Override
    float fim() {
        return acabou > 0 ? acabou + .9f : (lanca > 0 ? lanca + 2.6f : INI + 1.2f);
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    void quadro(double agora) {
        luz(pe, .3f, 1, 0);
        ha = acabou < 0 && !cortado() && t > INI + .02f;
        if (!ha) {
            return;
        }
        if (lanca < 0) {
            Vector3f m = palma();
            ha = m != null;
            if (ha) {
                rumoDe(entidade());
                p.set(m);
            }
        } else {
            Vector3f q = fluxo(SubNet.HENGE, id);
            // the first ticks, before the server's stream gets here
            p.set(q != null ? q : new Vector3f(passo).mul(Math.min(3, (t - lanca) * 20)).add(de));
            float y = UltCena.chao(ancora, p.x, p.z, -9000);
            if (p.y - y < 2.2f && p.y > y) {
                for (int i = agora(r, 22); i > 0; i--) {
                    poeira.um(t, perto(new Vector3f(p.x, y + .06f, p.z), (r.d() - .5) * .8, 0, 0), gira((r.d() - .5) * 4, .7 + r.d(), 2), t, .5f + .3f * r.f(), .13f + .13f * r.f(), y + .04f);
                }
            }
        }
        luzAqui = luzDo(p);
    }

    @Override
    void malhas() {
        if (ha) {
            float q = lanca < 0 ? -1 : t - lanca, escala = .9f * (q > 0 ? 1 : .7f + .3f * su((t - INI) * 5));
            aco.desenha(this, new Matrix4f().translation(p).rotateY(angulo()).rotateX(q > 0 ? .10f : .55f).rotateY(q > 0 ? -q * 34 : -.3f).rotateZ(.12f).scale(escala), luzAqui);
        }
    }

    @Override
    void frente() {
        float q = lanca < 0 ? -1 : t - lanca;
        if (ha && q > .02f) {
            borrao.desenha(this, t, p, gira(-.12, 1, .10).normalize(), 1, .01f, 0, -t * 30, .55f * su(q / .06f), .16f);
            rasto.desenha(this, t, p, new Vector3f(passo).normalize(), .8f, 1);
        }
        po();
    }

    @Override
    void livra() {
        super.livra();
        aco.livra();
    }
}
