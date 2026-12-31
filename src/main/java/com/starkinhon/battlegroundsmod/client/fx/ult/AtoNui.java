// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Faixa;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Garras;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Tira;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.ShikaNet;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Kage Nui (X): seven taut threads of shadow come off the ground round each target, go through arm, leg and chest, and some of them
// go back into the ground: it sews them there, no two the same way.
final class AtoNui extends AtoShika {
    private static final int NA = 7;
    // which part of the body, and where in it (pixels)
    private static final float[][] OSSO = {{4, 0, -4}, {4, 1.5f, -9}, {0, -.5f, -5}, {1, .5f, -7}, {2, 0, -5}, {3, 0, -8}, {4, -2, -2}};
    private static final float[] JEITO = {1, -1, .6f, -.5f};

    private static final class Alvo {
        int id, i;
        final Vector3f pe = new Vector3f();
        boolean preso;
    }

    private final List<Alvo> alvos = new ArrayList<>();
    private final Faixa[] faixas = {faixa(2.2f, 0), faixa(5.3f, 1), faixa(8.4f, 2), faixa(11.5f, 3)};
    private final Garras agulha = garras(4 * NA, 22, .011f);
    private final Lote gota = lote(ShikaPecas.gotas(ShikaPecas.CINZA));
    private final Poeira poeira = poeira(8);
    private final float leva;
    private float bate = -1, sol = -1;

    AtoNui(int dono, Vec3 pos, Vec3 dir, int ticks, double agora) {
        super(ShikaNet.NUI, dono, pos, dir, 29, agora);
        leva = ticks / 20f;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1 && alvos.size() < 4) {
            Alvo a = new Alvo();
            a.id = (int) b;
            a.i = alvos.size();
            a.pe.set(rel(pos));
            alvos.add(a);
        } else if (fase == 2) {
            bate = bate < 0 ? t : bate;
            for (Alvo a : alvos) {
                if (a.id == (int) b) {
                    a.preso = true;
                    a.pe.set(rel(pos));
                    Vector3f chao = new Vector3f(a.pe.x, ShikaPecas.chao(this, a.pe), a.pe.z);
                    poeira.leva(r, t, n(9), chao, t, .05f, 1, true, 2.6f, 1.4f, .8f, .15f, -1, 0, .04f);
                    for (int i = n(12); i > 0; i--) {
                        double w = r.d() * 6.283;
                        ShikaPecas.gota(gota, r, t, new Vector3f(a.pe).add(0, .7f + .7f * r.f(), 0), NarutoPecas.v3(Math.cos(w) * (2 + 3 * r.d()), 2.5 + 3.5 * r.d(), Math.sin(w) * (2 + 3 * r.d())), t + .05f * r.f(), .3f + .35f * r.f(),
                                .02f + .03f * r.f() * r.f(), 13);
                    }
                }
            }
        } else if (fase == 3) {
            sol = t;
        }
    }

    @Override
    float fim() {
        return sol > 0 ? sol + 1 : falou + 6;
    }

    @Override
    Vec3 centro() {
        return alvos.isEmpty() ? super.centro() : mundo(alvos.get(0).pe);
    }

    private float preso(Entity e) {
        for (Alvo a : alvos) {
            if (a.preso && a.id == e.getId() && a.id != dono) {
                return eo((t - bate) / .12f, 3) * (sol < 0 ? 1 : 1 - su((t - sol - .1f) / .5f));
            }
        }
        return 0;
    }

    // each one hangs from the threads in a way of its own
    @Override
    Quaternionf corpo(Entity e, float parcial) {
        float k = preso(e);
        if (k < .01f) {
            return null;
        }
        float z = 0;
        for (Alvo a : alvos) {
            z = a.id == e.getId() ? JEITO[a.i] : z;
        }
        return inclina(e, parcial, (10 + 5 * z) * k + k * sin(t * 53 + e.getId()) * (.4f + 1.2f * exp(-Math.max(t - bate, 0) * 3)), 6 * z * k);
    }

    @Override
    void quadro(double agora) {
        super.quadro(agora);
        if (bate > 0) {
            for (Alvo a : alvos) {
                if (a.preso) {
                    dobra(new Vector3f(a.pe).add(0, 1, 0), 3, .3f, t - bate, .22f);
                }
            }
        } else {
            for (Alvo a : alvos) {
                Entity e = quem(a.id);
                if (e != null) {
                    a.pe.set(rel(e.getPosition(UltCena.parcial())));
                }
            }
        }
    }

    @Override
    void malhas() {
        Vector3f de = pes();
        float q = t - INI, w = bate < 0 ? -1 : t - bate, s = sol < 0 ? -1 : t - sol, x = cl(q / leva, 0, 1), some = s < 0 ? 1 : 1 - su((s - .3f) / .4f);
        List<Tira> l = new ArrayList<>();
        for (Alvo a : alvos) {
            float d = (float) Math.hypot(a.pe.x - de.x, a.pe.z - de.z), f = d * (s < 0 ? w < 0 ? ShikaPecas.botes(x) : 1 : 1 - eo(s / .5f, 2)), g = a.preso ? eo((w + .05f) / .18f, 3) * (s < 0 ? 1 : 1 - su(s / .3f)) : 0;
            faixas[a.i].desenha(this, de, a.pe, .22f, f, s < 0 ? 1 : 1 - su((s - .45f) / .3f), d * x * .7f + t * .3f, g, a.i > 0 ? .01f : .95f * su(q / .12f) * some, 1.9f, 1 + (w < 0 ? 0 : 1.3f * exp(-w * 6)));
            if (a.preso && s < .32f && quem(a.id) instanceof LivingEntity e) {
                costura(l, a, e, w, s);
            }
        }
        agulha.desenha(this, l, 1 + 1.6f * exp(-Math.max(w, 0) * 5));
        gota.desenha(this, t);
    }

    private void costura(List<Tira> l, Alvo alvo, LivingEntity e, float w, float s) {
        Matrix4f[] m = new Matrix4f[5];
        float grande = corpulento(e);
        for (int k = 0; k < NA; k++) {
            float[] o = OSSO[k];
            int i = alvo.i;
            double h = i * 17.3 + k * 5.1;
            float ang = k * 2.4f + ha(h + 1.7) * 1.1f + i, raio = (.75f + 1.5f * ha(h + 3.4)) * grande, alto = 1 + 1.9f * ha(h + 5.1), atraso = .11f * ha(h + 6.8), fio = .034f + .022f * ha(h + 8.5), vira = .5f + .8f * ha(h + 10.2);
            boolean volta = k % 3 == 2;
            float q = w - atraso + .1f, cresce = q <= 0 ? 0 : eo(q / .16f, 2.6f) * (s < 0 ? 1 : 1 - su(s / .30f));
            int p = (int) o[0];
            if (m[p] == null) {
                m[p] = parte(e, p);
            }
            Vector3f a = new Vector3f(alvo.pe).add(sin(ang) * raio, 0, cos(ang) * raio), c = m[p].transformPosition(new Vector3f(o[1], o[2], 0).mul(.9375f / 16)), f;
            a.y = ShikaPecas.chao(this, a) - .02f;
            Vector3f d = new Vector3f(c).sub(a);
            if (volta) {
                f = new Vector3f(c.x + d.x * vira * 1.6f, a.y, c.z + d.z * vira * 1.6f);
                f.y = ShikaPecas.chao(this, f) - .02f;
            } else {
                f = new Vector3f(d).normalize().mul(alto + .5f).add(c);
            }
            float ll = d.length() + f.distance(c), um = d.length() / ll, tr = .05f * exp(-Math.max(q - .1f, 0) * 7) * sin(t * 90 + i * 7 + k);
            Vector3f lado = new Vector3f(d.z, 0, -d.x).normalize();
            Tira r = new Tira() {
                @Override
                void ponto(float u, Vector3f v) {
                    if (u < um) {
                        a.lerp(c, u / um, v);
                    } else {
                        c.lerp(f, (u - um) / (1 - um), v);
                    }
                    float e = tr * sin(Math.min(1, u) * Math.PI);
                    v.add(lado.x * e, 0, lado.z * e);
                }

                @Override
                void fora(float u, Vector3f v) {
                    v.set(lado.x, .2f, lado.z);
                }

                @Override
                float largo(float u) {
                    return fio * (volta ? 1 : 1.25f - .55f * u) * (.55f + .45f * su(u * 12));
                }

                @Override
                float grosso(float u) {
                    return fio * .75f;
                }
            };
            r.g = cresce;
            r.comp = ll;
            r.cel = .55f;
            r.sem = (i * 7 + k) * 1.3f;
            r.ponta = volta ? .10f : .34f;
            r.dente = .30f;
            l.add(r);
        }
    }

    @Override
    void frente() {
        po();
    }
}
