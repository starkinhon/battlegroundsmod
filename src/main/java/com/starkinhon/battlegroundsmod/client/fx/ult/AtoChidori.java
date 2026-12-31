// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Fagulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Fio;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Miolo;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Relampago;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SasukeNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Chidori (X): the hand is a handful of white light; every bolt is picked on the spot and lives two or three frames. On the run the
// hand rips the ground, which stays lit in blue and cools; through somebody, a fan of bolts comes out of their back.
final class AtoChidori extends AtoSasuke {
    // somebody he went through: who, where, since when, how much stronger
    private record Furado(int id, Vector3f c, float t, float g) {
    }

    private final int mao;
    private final UltGl.Sorte r = new UltGl.Sorte(81);
    private final Relampago rel = new Relampago(26000);
    private final Miolo miolo = new Miolo();
    private final Clarao clarao = new Clarao(.25f, .62f, 1.35f);
    private final Fagulhas fag = new Fagulhas(11, 2.2f, .5f);
    private final Fumaca fumo = new Fumaca(5, new float[] {.72f, .66f, .56f}, new float[] {.42f, .36f, .29f}, new float[] {.55f, .8f, 1.1f});
    private final Lascas pedras;
    private final List<Furado> furados = new ArrayList<>();
    private float solta = -1, para = -1, dura = .4f, longe;
    private final Vector3f de = new Vector3f(), m = new Vector3f(), ultimo = new Vector3f();
    private float base, r0, k0;

    AtoChidori(int dono, Vec3 pos, Vec3 dir, int mao, double agora) {
        super(SasukeNet.CHIDORI, dono, pos, dir, AZUL, agora);
        this.mao = mao;
        lote(fag.l);
        lote(fumo.l);
        base = pe.y;
        pedras = new Lascas(81, mundo(perto(pe, -.45, 0, .7)), n(16), 2.1f, INI + .25f, 1.6f, .4f, .7f, .07f, .2f);
        m.set(pe).add(0, .7f, 0);
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, float b, float c) {
        if (kind == SubNet.CHIDORI && id == mao) {
            falou = t;
            return true;
        }
        return false;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            solta = t;
            de.set(rel(pos));
            longe = (float) dir.horizontalDistance();
            dura = Math.max(.1f, valor / 20);
            rumo(dir.x, dir.z);
            base = de.y;
            for (int i = 0; i < 12 && temChao(de, 1.5f); i++) {
                double a = i / 12.0 * 6.283 + r.d() * .4, x = Math.cos(a), z = Math.sin(a);
                fumo.um(t, perto(de, x * .4, .05, z * .4), vai(x * 2.4, .35, z * 2 - 1.2), t + .02f * r.f(), .3f + .3f * r.f(), .09f + .14f * r.f());
            }
        } else if (fase == 2) {
            Vector3f q = rel(pos);
            float g = valor > .5f ? 1.45f : 1;
            furados.add(new Furado((int) outro, q, t, g));
            if (est < 0) {
                est = t;
                c.set(q);
            }
            for (int i = n((int) (80 * g)); i > 0; i--) {
                double a = r.d() * 6.283, k = .15 + .85 * r.d();
                fag.um(t, perto(q, 0, .1, .1), vai(Math.cos(a) * 6 * k, 2.5 + Math.sin(a) * 5 * k, 8 + 13 * r.d()), t + .015f * r.f(), .25f + .55f * r.f(), .014f + .026f * r.f());
            }
            UltCena.solta((int) outro);
        } else if (fase == 3 && para < 0) {
            para = t;
        }
    }

    @Override
    float fim() {
        return para < 0 ? falou + 1.4f : Math.max(para + 1.4f, est + 2);
    }

    // when he stopped, or was stopped
    private float ate() {
        return para >= 0 ? para : cortado() ? tc : 1.0e9f;
    }

    @Override
    boolean blocos(Vec3 cam) {
        float s = solta >= 0 ? solta : cortado() ? tc : -1, q = s < 0 ? -1 : t - s;
        if (q > 1.3f) {
            return false;
        }
        pedras.desenha(cam, t, s < 0 ? t : s, q);
        return true;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float fim = su((t - ate()) / .16f);
        boolean corre = solta >= 0;
        k0 = su((t - INI) / 1);
        if (t < ate() + .2f) {
            m.set(mao(11.4f));
        }
        Furado f = furados.isEmpty() ? null : furados.get(0);
        r0 = t < INI + .1f ? 0 : (.28f + .10f * su((t - INI) / 2)) * Math.max(.3f, k0) * (1 - fim) * (f == null ? 1 : 1 + .5f * (f.g > 1 ? 1 : .4f) * exp(-(t - f.t) * 8));
        Vector3f eu = pes();
        SasukePecas.Chao piso = piso(corre ? eu.y : base, 2.5f);
        if (t < ate()) {
            if (!corre && t > INI + .3f && !olhos()) {
                for (int i = agora(r, 34); i > 0; i--) {
                    double a = r.d() * 6.283, h = 3.5 * r.d();
                    Vector3f q = new Vector3f(m.x + (r.f() - .5f) * .9f, 0, m.z + (r.f() - .5f) * .9f);
                    q.y = piso.em(q.x, q.z) + .06f;
                    fag.um(t, q, SasukePecas.v3(Math.cos(a) * h, 2 + 3.5 * r.d(), Math.sin(a) * h), t, .2f + .3f * r.f(), .010f + .012f * r.f());
                }
            } else if (corre) {
                for (int i = agora(r, 90 / dura); i > 0; i--) {
                    fag.um(t, new Vector3f(m.x, piso.em(m.x, m.z) + .12f, m.z), vai((r.d() - .5) * 6.4, 2.5 + 4 * r.d(), -2 - 4 * r.d()), t, .28f + .5f * r.f(), .012f + .018f * r.f());
                }
                for (int i = agora(r, 44 / dura); i > 0; i--) {
                    fumo.um(t, perto(new Vector3f(m.x, piso.em(m.x, m.z) + .1f, m.z), (r.d() - .5) * .5, 0, -.2), vai((r.d() - .5) * 2.4, .5 + .9 * r.d(), 1.5 * r.d()), t, .25f + .45f * r.f(), .10f + .22f * r.f() * r.f());
                }
                ultimo.set(m.x, eu.y, m.z);
            }
        }
        rel.comeca();
        raios(eu, piso, corre, 1 - fim);
        // the furrow stays lit and cools
        float quente = !corre ? 0 : .8f * su((t - solta) / .08f) * (1 - su((t - ate() - .1f) / .9f));
        v.set("uVala", de.x - rz * .45f + rx, de.z + rx * .45f + rz, ultimo.x, ultimo.z).set("uValaQ", quente, .85f, eu.y - .3f);
        float pi = .72f + .4f * SasukePecas.pisca(t), u = f == null ? -1 : t - f.t;
        if (u >= 0 && u < .5f) {
            clareia(f.c, (1.25f * exp(-u * 6) + .2f) * pi * f.g, 5, .3f);
            onda(f.c, 3.4f, u, .2f);
        } else {
            clareia(new Vector3f(m).add(0, .1f, 0), .62f * k0 * pi * (1 - fim) + (para < 0 ? 0 : .18f * pi * (1 - su((t - para) / .8f))), 3.4f, .3f);
        }
    }

    private void raios(Vector3f eu, SasukePecas.Chao piso, boolean corre, float forca) {
        float k = k0, g = furados.isEmpty() ? 1 : furados.get(0).g;
        boolean perto = olhos();
        if (forca > .02f && t > INI + .1f && t < ate() + .2f) {
            SasukePecas.vivos(t, corre ? 7 : 6, 3, (i, s, a) -> {
                Vector3f d = SasukePecas.sorteado(s);
                if (corre) {
                    float z = d.x * rx + d.z * rz, x = d.x * rz - d.z * rx;
                    d.set(vai(x, d.y, -Math.abs(z) - .4f)).normalize();
                }
                rel.risca(m, d.mul((.5f + 1.25f * SasukePecas.ha(s + 3)) * (.4f + .6f * k) * g * (perto ? .5f : 1)).add(m), new Fio(s, (.018 + .020 * SasukePecas.ha(s + 4)) * g).jeito(.25, 2, SasukePecas.apaga(a) * forca).cresce(a * 5, 4));
            });
            if (!corre) {
                SasukePecas.vivos(t, 5, 7, (i, s, a) -> {
                    double an = SasukePecas.ha(s) * 6.283, q = .35 + SasukePecas.ha(s + 1) * k;
                    Vector3f b = perto(m, Math.cos(an) * q, 0, .35 + Math.sin(an) * q);
                    b.y = piso.em(b.x, b.z) + .03f;
                    rel.risca(m, b, new Fio(s, .022 + .022 * SasukePecas.ha(s + 2)).jeito(.20, 2, SasukePecas.apaga(a) * k * forca).cresce(a * 5, 5));
                    rel.risca(b, new Vector3f(b).add(vai(Math.cos(an) * .7, 0, Math.sin(an) * .7)), new Fio(s + 3, .014).jeito(.3, 2, SasukePecas.apaga(a) * k * forca).cresce(a * 3, 4).chao(piso, .03, 0));
                });
            } else if (est < 0 || t < est + .06f) {
                float h = piso.em(m.x, m.z);
                SasukePecas.vivos(t, 8, 9, (i, s, a) -> {
                    Vector3f b = perto(m, (SasukePecas.ha(s + 1) - .5) * 2.6, 0, -1.2 - 3.6 * SasukePecas.ha(s));
                    rel.risca(new Vector3f(m.x, h + .1f, m.z), b, new Fio(s, .030).jeito(.17, 3, SasukePecas.apaga(a)).cresce(a * 4, 5).chao(piso, .06, .18));
                    if (i < 3) {
                        rel.risca(m, perto(new Vector3f(m.x, h + .04f, m.z), (SasukePecas.ha(s + 5) - .5) * .5, 0, -.3 * SasukePecas.ha(s + 6)), new Fio(s + 9, .03).jeito(.2, 1, SasukePecas.apaga(a)));
                    }
                });
            }
        }
        // the trail of current in the furrow, dying off
        if (corre && t > solta + .1f) {
            float q = su((t - ate()) / .75f), z = Math.max(0, (ultimo.x - de.x) * rx + (ultimo.z - de.z) * rz);
            SasukePecas.vivos(t, Math.round(11 * (1 - q)), 21, 3, (i, s, a) -> {
                double z0 = SasukePecas.ha(s) * z, l = 1.4 + 2.6 * SasukePecas.ha(s + 1), x = -.45 + (SasukePecas.ha(s + 2) - .5) * .5;
                rel.risca(perto(de, x, 0, z0), perto(de, x + (SasukePecas.ha(s + 3) - .5) * 1.1, 0, Math.min(z0 + l, Math.max(z0 + .3, z))), new Fio(s, .022 * (1 - .5 * q)).jeito(.16, 2, SasukePecas.apaga(a) * (1 - .6f * q)).cresce(a * 3, 4)
                        .chao(piso, .07, .22).fim(.6));
            });
        }
        for (Furado f : furados) {
            float u = t - f.t, abre = 1 - su((u - .10f) / .30f), w = 1 - su((u - 1) / .45f);
            if (abre > 0) {
                // the fan out of their back
                Vector3f o = new Vector3f(f == furados.get(0) && t < ate() ? m : f.c).lerp(f.c, .4f);
                SasukePecas.vivos(u, f.g > 1 ? 15 : 10, 41, (i, s, a) -> {
                    double an = SasukePecas.ha(s) * 6.283, q = Math.sqrt(SasukePecas.ha(s + 1)) * .75;
                    float l = (1.6f + 3.2f * SasukePecas.ha(s + 2)) * f.g * (.35f + .65f * eo(u / .12f, 3));
                    rel.risca(o, vai(Math.cos(an) * q, Math.sin(an) * q * .8 + .1, 1).normalize().mul(l).add(o), new Fio(s, .046 * f.g * (.5 + .8 * SasukePecas.ha(s + 3))).jeito(.20, 3, SasukePecas.apaga(a) * abre).cresce(a * 4 + .3, 5));
                });
            }
            LivingEntity e = w > 0 ? vivo(f.id) : null;
            if (e != null) {
                choque(rel, e, onde(e), piso, f.g > 1 ? 5 : 3, 55, w);
            }
        }
    }

    // Small bolts jumping about somebody's body and to the ground.
    private void choque(Relampago rel, LivingEntity e, Vector3f p, SasukePecas.Chao piso, int n, double sem, float w) {
        float h = e.getBbHeight() / 1.8f;
        SasukePecas.vivos(t, n, sem, (i, s, a) -> {
            double an = SasukePecas.ha(s + 1) * 6.283, ca = Math.cos(an), sa = Math.sin(an);
            Vector3f de = SasukePecas.v3(p.x + ca * .28 * h, p.y + (.3 + 1.3 * SasukePecas.ha(s)) * h, p.z + sa * .28 * h), ate;
            if (SasukePecas.ha(s + 2) < .5) {
                ate = SasukePecas.v3(p.x + ca * .75 * h, 0, p.z + sa * .75 * h);
                ate.y = piso.em(ate.x, ate.z) + .02f;
            } else {
                ate = SasukePecas.v3(p.x + Math.cos(an + 1.6) * .32 * h, p.y + (.3 + 1.3 * SasukePecas.ha(s + 3)) * h, p.z + Math.sin(an + 1.6) * .32 * h);
            }
            rel.risca(de, ate, new Fio(s, .012).jeito(.26, 1, SasukePecas.apaga(a) * w).arco(ca * .22, .1, sa * .22));
        });
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(fumo.l, fag.l);
    }

    @Override
    void frente() {
        float fim = su((t - ate()) / .16f);
        if (r0 > .01f) {
            corrente(entidade() instanceof LivingEntity l ? l : null, .55f * k0 * (1 - fim), .008f, m.x, m.y, m.z, .8f);
        }
        for (Furado f : furados) {
            corrente(vivo(f.id), 1 - su((t - f.t - 1) / .45f), .012f);
        }
        rel.desenha(this);
        miolo.desenha(this, t, m, r0 * .92f * (olhos() ? .5f : 1), 1);
        if (est >= 0) {
            float g = furados.get(0).g;
            clarao.desenha(this, c, 3.4f * g, .95f * exp(-(t - est) * 11));
        }
    }

    @Override
    void livra() {
        super.livra();
        rel.livra();
        miolo.livra();
        clarao.livra();
    }
}
