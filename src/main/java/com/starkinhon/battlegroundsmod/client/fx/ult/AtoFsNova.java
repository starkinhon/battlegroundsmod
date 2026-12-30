// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Arcos;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaSubPecas.Astro;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.phys.Vec3;

// Supernova (V): the ball of the anime, embers from red to amber sprinkled with points of light that twinkle. Landing, the sun
// itself opens flat on the ground, grows a crust with its cracks lit and tears from the top down until only embers are left.
// How wide, how high and how long are the server's (Freeza.nova).
final class AtoFsNova extends AtoFreezaSub {
    private static final float RB = 3.48f;

    private final int id;
    private final Astro sol = new Astro(false, 10, .012f), domo = new Astro(true, 13, .055f);
    private final Arcos arcos = new Arcos(), coroa = new Arcos();
    private final Lascas pedras;
    private float lanca = -1, bate = -1, raio, giro, frio, alto;
    private boolean dentro;
    private final Vector3f p = new Vector3f(), c = new Vector3f();

    AtoFsNova(int dono, Vec3 pos, Vec3 dir, int id, double agora) {
        super(GokuNet.FZ_NOVA, FreezaSubPecas.SOL, 51, dono, pos, dir, agora);
        this.id = id;
        v.set("uR", 10.5f);
        p.set(rel(pos)).add(0, 3, 0);
        lote(arcos.l);
        lote(coroa.l);
        pedras = new Lascas(51, pos, n(44), 7.6f, t + .8f, 3, .6f, 4, .12f, .30f);
    }

    @Override
    boolean guarda(int kind, int qual) {
        return kind == SubNet.DEATH_BALL && qual == id || kind == CargaNet.SUPERNOVA && qual == dono;
    }

    // 1 thrown; 2 it lands (pos on the ground)
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float o) {
        if (fase == 1) {
            lanca = t;
        } else if (fase == 2 && bate < 0) {
            bate = t;
            lanca = lanca < 0 ? t : lanca;
            c.set(rel(pos));
            estoura();
        }
    }

    // The dome's radius q seconds after it lands: the server's own (Freeza.novaRadius).
    private static float aberto(float q) {
        return 1 + 33.5f * eo(q / 1.5f, 4) + 1.5f * cl((q - 1.5f) / 6, 0, 1);
    }

    private void estoura() {
        ce.salta(r, t, n(150), new Vector3f(c).add(0, 3, 0), 26, SOBE, 20, t, .02f, 2.4f, .20f, .7f, 12, c.y - 4);
        for (int i = n(200); i > 0; i--) {
            double a = r.d() * 6.28, q = 34 * Math.sqrt(r.d());
            ce.uma(t, FreezaPecas.v3(c.x + Math.cos(a) * q, c.y + .3, c.z + Math.sin(a) * q), FreezaPecas.v3((r.d() - .5) * 2, 1 + 3 * r.d(), (r.d() - .5) * 2), t + 5.4f + 4 * r.f(), 1.2f + 1.2f * r.f(), .06f + .10f * r.f(), .4f, -1.2f, FreezaSubPecas.SEM_CHAO);
        }
        int m = n(64);
        for (int i = 0; i < m; i++) {
            float s = .15f + 1.1f * i / m, q = aberto(s) * (.96f + .08f * r.f());
            double a = i * 2.39996 + r.d(), x = Math.cos(a), z = Math.sin(a), f = 6 + 9 * r.d();
            float h = chao((float) (c.x + x * q), (float) (c.z + z * q), c.y, 6);
            terra.um(t, FreezaPecas.v3(c.x + x * q, h + .5, c.z + z * q), FreezaPecas.v3(x * f, 2 + 5 * r.d(), z * f), t + s, 1.8f + 1.8f * r.f(), 1.7f + 2.2f * r.f(), .9f, h + .1f);
        }
        for (int i = n(54); i > 0; i--) {
            double a = r.d() * 6.28, q = 30 * Math.sqrt(r.d()), h = 13 * Math.sqrt(Math.max(0, 1 - q * q / 1100));
            roxa.um(t, FreezaPecas.v3(c.x + Math.cos(a) * q, c.y + h * (.3 + .5 * r.d()), c.z + Math.sin(a) * q), FreezaPecas.v3(Math.cos(a) * 1.5, 1 + 2 * r.d(), Math.sin(a) * 1.5), t + 5 + 3 * r.f() + (float) q * .02f, 2 + 1.6f * r.f(), 1.8f + 2.5f * r.f(), .7f, FreezaSubPecas.SEM_CHAO);
        }
        for (int i = 0; i < 22; i++) {
            coroa.um(r, t, .30f + .45f * r.f(), true, .12f + .30f * r.f() * r.f(), .016f + .022f * r.f(), t + .25f + 4.6f * (float) Math.pow(i / 22.0, 1.3), 1.5f + 1.5f * r.f());
        }
        estala(c, 0xFFEDD1, .55f, 7, .4f, 8);
        quadros(c, 0xFF8033, 4, 3, 4);
    }

    @Override
    float fim() {
        return bate < 0 ? falou + 1 : bate + 10.4f;
    }

    @Override
    boolean quieto() {
        return bate >= 0 && t - bate > 9.3f;
    }

    @Override
    Vec3 centro() {
        return mundo(bate < 0 ? p : c);
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = lanca < 0 ? cortado() ? th : -1 : t - lanca;
        if (q > 1.3f) {
            return false;
        }
        pedras.desenha(cam, t, lanca < 0 ? tc : lanca, q);
        return true;
    }

    @Override
    void depois(Vec3 cam) {
        if (bate >= 0 && alto > 0) {
            Vector3f o = rel(cam).sub(c);
            float k = 1.12f;
            dentro = (o.x * o.x + o.z * o.z) / (raio * raio * k * k) + o.y * o.y / (alto * alto * k * k) < 1;
        } else {
            dentro = false;
        }
    }

    @Override
    void quadro(double agora) {
        float s = t - INI, g = su((s - .2f) / 5), q = bate < 0 ? -1 : t - bate;
        volLiga = false;
        giro += dt * (lanca < 0 ? .35f : bate < 0 ? 1.5f : .05f);
        if (q < 0) {
            DbFx.Ponto o = DbFx.ponto(SubNet.DEATH_BALL, id, UltCena.parcial());
            if (o != null && !o.fim()) {
                falou = t;
                p.set(rel(o.pos()));
                raio = o.raio();
            } else if (o == null || lanca >= 0) {
                raio *= Math.max(0, 1 - dt * 10);
            }
            float pulsa = s > 4.8f ? .03f * sin(s * 9) : 0;
            float rr = raio * su(s / .1f) * (1 + pulsa) * corta;
            alto = 0;
            tam = rr;
            if (!cortado()) {
                if (lanca < 0) {
                    for (int i = s > .8f && s < 5.4f ? agora(r, 33) : 0; i > 0; i--) {
                        double a = r.d() * 6.28, l = 1.5 + 8 * Math.sqrt(r.d()), x = Math.cos(a) * l, z = Math.sin(a) * l;
                        float h = chao(pe.x + (float) x, pe.z + (float) z, pe.y, 4);
                        ce.uma(t, FreezaPecas.v3(pe.x + x, h + .05, pe.z + z), FreezaPecas.v3(-x * .25, .5 + 1.2 * r.d(), -z * .25), t, 1.1f + .9f * r.f(), .03f + .04f * r.f(), .3f, -2.2f - 2 * r.f(), FreezaSubPecas.SEM_CHAO);
                    }
                }
                for (int i = s > 1 ? agora(r, 6) : 0; i > 0; i--) {
                    arcos.um(r, t, .45f + .5f * r.f(), false, .07f + .16f * r.f() * r.f(), .018f + .02f * r.f(), t, 1.1f + .9f * r.f());
                }
            }
            brilha(p, su(s) * (.35f + .60f * g), 5 + 15 * g, Math.max(raio, .2f));
            v.set("uVento", 1.2f * g);
            return;
        }
        raio = aberto(q);
        frio = su((q - 2.6f) / 4);
        alto = raio * .5f * (1 - .42f * su((q - 5) / 4));
        brilha(new Vector3f(c).add(0, 9, 0), 2.6f * (exp(-q * .7f) * .6f + .55f * (1 - su((q - 3) / 6))), 34, 8);
        poe("uImp", c);
        v.set("uBrasa", 1.3f * exp(-q * .16f)).set("uOnda", q * 26).set("uOndaF", 1.1f * exp(-q * 1.2f)).set("uVento", 3 * exp(-q * .8f));
        dobra(new Vector3f(c).add(0, 3, 0), 44, 1.2f, q, .8f);
        anel(c, q, 3.2f, 56, 3, 10);
    }

    private float tam;

    @Override
    void malhas() {
        solidas = true;
        float g = su((t - INI - .2f) / 5), q = t - bate;
        if (bate < 0) {
            sol.desenha(this, p, tam, tam, giro, .25f * (1 - g), 0, 0, false);
            arcos.desenha(this, t, p, tam, tam, 0);
        } else if (q < 9.2f) {
            domo.desenha(this, c, raio, alto, giro, .5f * exp(-q * 2.2f) - .10f * frio, frio, su((q - 4.2f) / 4.8f), dentro);
            coroa.desenha(this, t, c, raio, alto, frio);
        }
        soltos(ce.l);
    }

    @Override
    void frente() {
        soltos(terra.l, roxa.l);
    }

    @Override
    void livra() {
        super.livra();
        sol.livra();
        domo.livra();
    }
}
