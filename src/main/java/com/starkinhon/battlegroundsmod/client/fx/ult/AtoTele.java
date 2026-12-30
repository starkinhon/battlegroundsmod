// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.Vanish;
import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Bola;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Crista;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Farpas;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Instant Transmission (X): the body comes apart in thin strips that slide away and is whole again behind the target; the punch is
// a short, hard snap of blue ki that goes through.
final class AtoTele extends AtoGoku {
    // the hold of the blow before the target flies
    private static final float VOA = .22f;

    private final UltGl.Sorte r = new UltGl.Sorte(23);
    private final int faisca;
    private final Vector3f lado;
    private Corpo saiu, chega;
    private boolean pediu;
    private final Farpas farpas = new Farpas(GokuPecas.AZUL);
    private final Gotas gotas = new Gotas(GokuPecas.AZUL);
    private final Poeira poeira = new Poeira(4);
    private final Bola clarao = new Bola(GokuPecas.AZUL, 3.4f, 0);
    private final Crista crista = new Crista(GokuPecas.AZUL);
    private float soco = -1;
    private final Vector3f c = new Vector3f(), piso = new Vector3f(), e = new Vector3f(0, 0, 1);

    // dir: from where he was to where he is; yaw: how he turns up there
    AtoTele(int dono, Vec3 pos, Vec3 dir, float yaw, int faisca, double agora) {
        super(GokuNet.TELE, dono, pos, dir, agora);
        this.faisca = faisca;
        bloom = .28f;
        lote(farpas.l);
        lote(gotas.l);
        lote(poeira.l);
        lado = new Vector3f(rz, 0, -rx);
        if (entidade() instanceof LivingEntity l && !l.isInvisible()) {
            if (!FxAnchor.firstPersonSelf(dono)) {
                saiu = Corpo.de(l);
                // for an instant he is only the strips
                Vanish.hide(dono, 2);
                pediu = true;
            }
            salta(l, pos.add(dir), yaw);
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == SubNet.SPARKS && id == faisca;
    }

    // The punch: pos the target's middle, dir the way it goes.
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase != 1 || soco >= 0) {
            return;
        }
        soco = t;
        c.set(rel(pos));
        rumo(dir.x, dir.z);
        e.set(rx, 0, rz);
        piso.set(c.x, chao(c.x, c.z, c.y - 1, 2.2f), c.z);
        farpas.mais(r, t, n(15), c, e, t, 2.1f, .12f, .8f, .15f, .24f, 0, 6.283f);
        farpas.mais(r, t, n(9), c, e, t + .02f, 3.4f, .075f, .75f, 1.5f, .30f, 1, 6.283f);
        farpas.mais(r, t, n(11), new Vector3f(e).mul(.3f).add(c), e, t + VOA, 1.6f, .06f, .7f, .9f, .22f, 0, 6.283f);
        for (int i = n(46); i > 0; i--) {
            double a = r.d() * 6.283, q = 2 + 4 * r.d();
            gotas.um(t, new Vector3f(c), GokuPecas.vira(Math.cos(a) * q, Math.sin(a) * q + 1.5, 4 + 9 * r.d(), rx, rz), t + .02f * r.f(), .3f + .4f * r.f(), .025f + .05f * r.f() * r.f(), 12);
        }
        if (temChao(piso, .6f)) {
            float an = (float) Math.atan2(rx, rz);
            poeira.roda(r, t, n(14), pesNoChao(), t, .05f, .5f, 3.4f, .6f, .8f, .24f);
            poeira.leva(r, t, n(16), piso, t + .03f, .05f, .4f, false, 8, .8f, .9f, .30f, 1.5f, an, .05f);
            for (int i = n(26); i > 0; i--) {
                float z = 10 * r.f();
                Vector3f p = GokuPecas.vira((r.d() - .5) * .8, 0, z, rx, rz).add(piso);
                p.y = chao(p.x, p.z, piso.y, 4) + .1f;
                poeira.um(t, p, GokuPecas.vira((r.d() - .5) * 3, 1.2 * r.d(), 2 * r.d(), rx, rz), t + VOA + .02f + z / 26, .8f + .5f * r.f(), .22f + .24f * r.f(), p.y);
            }
        }
        estala(c, 0xD9F5FF, .12f, 2, .3f, 3);
    }

    private Vector3f pesNoChao() {
        Vector3f p = pes();
        p.y = chao(p.x, p.z, p.y, 2);
        return p;
    }

    @Override
    float fim() {
        return soco < 0 ? INI + 1 : soco + 1.9f;
    }

    // the last of the dust asks for nothing of the scene
    @Override
    boolean quieto() {
        return soco >= 0 && t > soco + .74f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        if (pediu && chega == null && entidade() instanceof LivingEntity l) {
            pediu = false;
            // already as he stands behind the target
            Vanish.mostra = true;
            try {
                chega = Corpo.de(l);
            } finally {
                Vanish.mostra = false;
            }
        }
        float s = soco < 0 ? -1 : t - soco;
        luz(new Vector3f(c).add(0, .05f, 0), .3f, 5, s > 0 ? 1.1f * exp(-s * 7) : 0);
        v.set("uVento", s > 0 ? 1.2f * exp(-s * 4) : 0);
        anel(piso, s, .7f, 3.2f, .55f, 12);
        onda(c, 4.5f, s, .3f);
    }

    @Override
    void malhas() {
        solidas = true;
        float q = t - INI, s = soco < 0 ? -1 : t - soco;
        if (saiu != null) {
            saiu.tiras(this, Math.max(.002f, q / .24f), lado, 1.1f);
        }
        if (chega != null && q < .1f) {
            chega.tiras(this, 1 - cl(.25f + q / .1f * .75f, 0, .998f), lado, .8f);
        }
        soltos(farpas.l, gotas.l);
        if (s > .02f && s < .44f) {
            crista.desenha(this, t * 1.6f, new Vector3f(e).mul(.5f + 6.5f * eo((s - .02f) / .42f, 2)).add(c), e, .42f + eo(s / .4f, 3), .12f + .88f * su((s - .06f) / .36f));
        }
    }

    @Override
    void frente() {
        float s = soco < 0 ? -1 : t - soco;
        if (s > 0 && s < .16f) {
            clarao.desenha(this, t * 3, c, .72f * eo(s / .04f, 2) * (1 - su((s - .05f) / .11f)), 0);
        }
        soltos(poeira.l);
    }

    @Override
    void livra() {
        super.livra();
        clarao.livra();
        crista.livra();
        if (saiu != null) {
            saiu.livra();
        }
        if (chega != null) {
            chega.livra();
        }
    }
}
