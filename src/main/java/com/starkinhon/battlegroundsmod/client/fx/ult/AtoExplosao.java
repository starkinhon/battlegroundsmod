// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;
import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.SubFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Cortina;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Domo;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Gotas;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Raios;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Risco;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.Db;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet;

import net.minecraft.world.phys.Vec3;

// Explosão Final (Shift+V), as in the anime: the mod's own aura and blue bolts as he gathers his whole life; then a smooth ball of pale
// light out of his chest up to 35 blocks, tearing the earth out in points all round it, that burns for 3 seconds and comes apart in
// light. The stone he turns into is the server's (SCREEN 48), as it was.
final class AtoExplosao extends AtoVegeta {
    private static final float ACABA = 3;

    private final UltGl.Sorte r = new UltGl.Sorte(121);
    private final Gotas puxa = new Gotas(VegetaPecas.OURO, 0, true), gotas = new Gotas(VegetaPecas.OURO, 5, false);
    private final Fumaca fumo = Fumaca.terra(14);
    private final Domo domo = new Domo();
    private final Cortina longe = new Cortina(2.3f, .16f, new float[] {.98f, .72f, .46f}, new float[] {.42f, .22f, .13f}), perto = new Cortina(8.1f, -.09f, new float[] {.86f, .60f, .38f}, new float[] {.34f, .17f, .11f});
    private final Clarao fora = new Clarao(.70f, true, 1.05f, .80f, .16f), peito = new Clarao();
    private final Raios raios;
    private final Lascas pedras;
    private float bate = -9, raio, apaga, alto, some;
    private final Vector3f p = new Vector3f(), meio = new Vector3f(), piso = new Vector3f();
    private boolean aura;

    AtoExplosao(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(VegetaNet.EXPLOSAO, dono, pos, dir, VegetaPecas.OURO, agora);
        lote(puxa.l);
        lote(gotas.l);
        lote(fumo.l);
        for (int i = 0, n = n(210); i < n; i++) {
            puxa.puxa(t, VegetaPecas.un(r).mul(1.4f + 2.6f * r.f()), 1.6f + 2.6f * r.f(), INI + .1f + 2.2f * (float) Math.pow(i / (float) n, .7), .25f + .3f * r.f(), .018f + .035f * r.f(), .2f);
        }
        List<Risco> l = new ArrayList<>();
        for (int k = 0; k < 46; k++) {
            float e = k / 46f;
            for (int i = r.f() < .25f + .75f * e ? r.f() < e * .6f ? 2 : 1 : 0; i > 0; i--) {
                double a = r.d() * 6.283, q = .7 + .6 * r.d(), x = Math.cos(a), z = Math.sin(a), s = r.f() < .5f ? -1 : 1;
                l.add(new Risco(VegetaPecas.v3(x * q, -.6 + 1.5 * r.d(), z * q), 1, VegetaPecas.v3(-z * .8 * s, r.d() * 1.6 - .5, x * .6).normalize(), (1.1f + 2.2f * r.f()) * (.6f + .8f * e), .028f + .03f * r.f(),
                        INI + .2f + k * .052f, .10f + .10f * r.f()));
            }
        }
        raios = new Raios(r, l, .38f, .9f, new float[] {.35f, .95f, 1.4f}, new float[] {.05f, .55f, 1.25f}, false);
        pedras = new Lascas(121, pos, n(120), 10, INI + .3f, 1.8f, 1.4f, 3, .07f, .2f);
        aura(true);
    }

    // his aura while he gathers it is the mod's own
    private void aura(boolean liga) {
        if (aura != liga) {
            aura = liga;
            SubFx.receive(SubNet.KI_AURA, dono, mundo(pes()), liga ? new Vec3(1, 0, 0) : Vec3.ZERO, liga ? 60 : 0, Db.GOLD, 1.35f);
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == CargaNet.FINAL_EXPLOSION && id == dono;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            bate = t;
        } else if (fase == 2 && est < 0) {
            aura(false);
            p.set(rel(pos));
            onde(p, valor, 12);
            piso.set(c);
            v.set("uImp", c.x, c.y, c.z);
            for (int i = 0, n = n(520); i < n; i++) {
                double a = r.d() * 6.283, x = Math.cos(a), z = Math.sin(a), q = 34 * Math.sqrt(r.d()), f = 20 + 34 * r.d();
                if (i < n * 200 / 520) {
                    gotas.joga(t, VegetaPecas.v3(c.x + x * 3, c.y + 2 + 3 * r.d(), c.z + z * 3), VegetaPecas.v3(x * f, 16 + 26 * r.d(), z * f), est + .02f + .1f * r.f(), 1 + 1.4f * r.f(), .15f + .35f * r.f() * r.f(), .07f);
                } else {
                    gotas.joga(t, VegetaPecas.v3(c.x + x * q, c.y + 1 + 3 * r.d(), c.z + z * q), VegetaPecas.v3(x * 3, 9 + 16 * r.d(), z * 3), est + .5f + 3.1f * r.f(), .8f + 1.4f * r.f(), .08f + .22f * r.f() * r.f(), .09f);
                }
            }
            if (baixo) {
                for (int i = 0, n = n(120); i < n; i++) {
                    double a = i * 2.4 + r.d(), q = 11 + 20 * Math.sqrt(r.d()), x = Math.cos(a), z = Math.sin(a);
                    fumo.um(t, VegetaPecas.v3(c.x + x * q, c.y + (q < 25 ? -7 + 6 * (q / 25) * (q / 25) : .3), c.z + z * q), VegetaPecas.v3(x * 2 * r.d(), .8 + 1.8 * r.d(), z * 2 * r.d()),
                            est + ACABA + .1f + .9f * r.f(), 1.5f + 1.8f * r.f(), 1.8f + 2.2f * r.f() * r.f());
                }
                for (int i = 0, n = n(90); i < n; i++) {
                    double a = i / (double) n * 6.283 + r.d() * .1, x = Math.cos(a), z = Math.sin(a), f = 6 + 7 * r.d();
                    fumo.um(t, VegetaPecas.v3(c.x + x * 31, c.y + .2, c.z + z * 31), VegetaPecas.v3(x * f, .6 + 1.4 * r.d(), z * f), est + .55f + 2.2f * r.f() * r.f(), 1.2f + 1.2f * r.f(), 1.2f + 1.8f * r.f());
                }
            }
        }
    }

    // how far the ball has got: fast out of him, then steady ahead of what it digs
    private static float cresce(float q) {
        if (q <= 0) {
            return 0;
        }
        float x = 10 * (1 - exp(-q * 18)) + 14.3f * Math.max(0, q - .1f);
        return 35 - (float) Math.log(1 + Math.exp((35 - x) * .45)) / .45f;
    }

    @Override
    void corta(double agora) {
        super.corta(agora);
        aura(false);
    }

    @Override
    float fim() {
        return est < 0 ? falou + 1.5f : est + ACABA + 3.6f;
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = est < 0 ? cortado() ? th : -1 : t - est;
        if (q > 1.3f) {
            return false;
        }
        pedras.desenha(cam, t, est < 0 ? tc : est, q);
        return true;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float k = su((t - INI) / 2.6f), b = exp(-(t - bate) * 9);
        brasa(25.2f, 2.6f + ACABA);
        if (est < 0) {
            p.set(pes());
            puxa.alvo(new Vector3f(p).add(0, 1.05f, 0));
            clareia(new Vector3f(p).add(0, 1.1f, 0), (.2f + .45f * k + .3f * b) * corta, 3 + 4 * k, .7f);
            v.set("uVento", .5f * k);
            return;
        }
        float q = t - est;
        apaga = cl((q - ACABA + .25f) / 1.25f, 0, 1);
        meio.set(c.x, mx(p.y, baixo ? c.y - 2 : p.y, su(q / 1.2f)), c.z);
        raio = cresce(q);
        alto = baixo ? su((q - .12f) / 1.5f) : 0;
        some = cl((q - ACABA - .1f) / 1.5f, 0, 1);
        clareia(new Vector3f(c).add(0, 9, 0), (.95f + .5f * exp(-q * 3)) * (1 - su((q - ACABA + .1f) / .9f)), 30, 8);
        v.set("uVento", 2.2f * exp(-q * .8f));
        onda(new Vector3f(c).add(0, 3, 0), 44, q, .5f);
        if (baixo) {
            anel(c, q - .25f, 2.6f, 44, 3.4f, 18);
        }
    }

    @Override
    void malhas() {
        solidas = true;
        if (est < 0) {
            if (!cortado() && !olhos()) {
                soltos(puxa.l);
            }
            return;
        }
        soltos(fumo.l, gotas.l);
        // the ring where the ball meets the ground
        float dy = meio.y - piso.y, rc = (float) Math.sqrt(Math.max(raio * raio - dy * dy, 0));
        longe.desenha(this, t, piso, rc * .985f, 15 * alto, some);
        perto.desenha(this, t, piso, rc * 1.05f + .5f, 8.5f * alto, some);
    }

    @Override
    void frente() {
        if (est < 0) {
            float k = su((t - INI) / 2.6f), b = exp(-(t - bate) * 9);
            Vector3f m = new Vector3f(p).add(0, 1.1f, 0);
            if (!cortado()) {
                raios.desenha(this, t, new Vector3f(p).add(0, 1, 0), m);
            }
            peito.desenha(this, m, 1.6f + 3.6f * k * k, (.12f + .5f * k * k + .15f * b) * corta * (olhos() ? .3f : 1), pe.y);
            return;
        }
        domo.desenha(this, t, meio, raio * (1 + .06f * apaga), apaga);
        fora.desenha(this, meio, Math.max(raio, .01f) / .70f, .62f * (1 - su(apaga / .8f)), piso.y);
    }

    @Override
    void livra() {
        super.livra();
        domo.livra();
        longe.livra();
        perto.livra();
        fora.livra();
        peito.livra();
        raios.livra();
    }
}
