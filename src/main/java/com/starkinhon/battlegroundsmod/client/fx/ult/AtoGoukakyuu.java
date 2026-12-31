// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.BolaFogo;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Clarao;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Fagulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Labaredas;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SasukeNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Katon: Goukakyuu no Jutsu (Z): he blows, the ball swells at his mouth with a white heart and a tail torn into tongues, it leaves loose
// flames on its way and bursts in tongues that cool from white to dark red. It lights his face, his chest and the ground.
final class AtoGoukakyuu extends AtoSasuke {
    private static final float SOPRA = INI + .6f, R = 1.3f;

    private final int bola;
    private final UltGl.Sorte r = new UltGl.Sorte(71);
    private final BolaFogo fogo = new BolaFogo();
    private final Clarao ar = new Clarao(1.25f, .46f, .09f);
    private final Labaredas jato = new Labaredas(3, 6, 2.2f), estouro = new Labaredas(11, 9, 2.6f), chama = new Labaredas(29, 6, 2.2f);
    private final Fagulhas brasas = new Fagulhas(6, 1.9f, .35f, SasukePecas.BRASA_A, SasukePecas.BRASA_B, SasukePecas.BRASA_D);
    private final Fagulhas puxa = new Fagulhas(0, .01f, .8f, SasukePecas.BRASA_A, SasukePecas.BRASA_B, SasukePecas.BRASA_D);
    private final Fumaca fumo = new Fumaca(13, new float[] {.40f, .37f, .36f}, new float[] {.15f, .13f, .135f}, new float[] {1, .30f, .03f});
    private final List<Integer> queimam = new ArrayList<>();
    // since it left his mouth; gone with no blast; the last two places the server had it at, and since when
    private float sai = -1, some = -1, visto;
    private final Vector3f antes = new Vector3f(), agoraEm = new Vector3f(), p = new Vector3f(), d = new Vector3f(0, 0, 1), b = new Vector3f();
    private float raio;
    private boolean baixo;

    AtoGoukakyuu(int dono, Vec3 pos, Vec3 dir, int bola, double agora) {
        super(SasukeNet.KATON, dono, pos, dir, FOGO, agora);
        this.bola = bola;
        lote(jato.l);
        lote(estouro.l);
        lote(chama.l);
        lote(brasas.l);
        lote(puxa.l);
        lote(fumo.l);
        v.set("uQ1", .75f, .14f, .01f).set("uQ2", 1.1f, .62f, .14f);
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, float valor, float fim) {
        if (kind != SubNet.KATON || id != bola) {
            return false;
        }
        if (sai >= 0 && est < 0 && fim == 0) {
            falou = t;
            antes.set(p);
            agoraEm.set(rel(pos));
            visto = t;
        }
        return true;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            sai = visto = t;
            d.set((float) dir.x, (float) dir.y, (float) dir.z);
            agoraEm.set(rel(pos));
            antes.set(raio > 0 ? p : agoraEm);
        } else if (fase == 2 && est < 0) {
            explode(rel(pos), valor - (float) ancora.y, outro > .5f);
        } else if (fase == 3) {
            some = t;
        }
    }

    private void explode(Vector3f onde, float chao, boolean perto) {
        est = t;
        baixo = perto;
        c.set(onde.x, perto ? chao : onde.y - .8f, onde.z);
        v.set("uImp", c.x, c.y, c.z);
        for (int i = 0; i < 15; i++) {
            Vector3f u = VegetaPecas.un(r);
            u.y = Math.abs(u.y) * .9f + .05f;
            estouro.um(t, new Vector3f(u).mul(.4f).add(c).add(0, .7f, 0), u.mul(5 + 5 * r.f()), t + .03f * r.f(), .48f + .34f * r.f(), 1.15f + .85f * r.f(), .45f + .5f * r.f(), 1.18f, 1.4f, true);
        }
        for (int i = 0, n = n(24); i < n; i++) {
            double a = i / (double) n * 6.283 + (r.d() - .5) * .34, f = 8 + 6.5 * r.d(), x = Math.cos(a), z = Math.sin(a);
            estouro.um(t, SasukePecas.v3(c.x + x * .6, c.y + .3, c.z + z * .6), SasukePecas.v3(x * f, .7 + 1.5 * r.d(), z * f), t + .04f * r.f(), .50f + .42f * r.f(), .65f + .60f * r.f(), .9f + r.f(), 1.02f, 2.2f + 2 * r.f(), true);
        }
        for (int i = 0, n = n(13); i < n; i++) {
            double a = i * 2.4 + r.d(), f = .8 + 2.6 * r.d(), x = Math.cos(a), z = Math.sin(a);
            estouro.um(t, SasukePecas.v3(c.x + x * .7, c.y + .4, c.z + z * .7), SasukePecas.v3(x * f, 6 + 6.5 * r.d(), z * f), t + .02f + .10f * r.f(), .55f + .5f * r.f(), .60f + .55f * r.f(), 1.7f + 1.5f * r.f(), 1, 1.2f, true);
        }
        for (int i = n(95); i > 0; i--) {
            double a = r.d() * 6.283, k = r.d(), x = Math.cos(a), z = Math.sin(a);
            brasas.um(t, SasukePecas.v3(c.x + x * .5, c.y + .5, c.z + z * .5), SasukePecas.v3(x * (3 + 9 * k), 3 + 11 * r.d(), z * (3 + 9 * k)), t + .05f * r.f(), .7f + 1.5f * r.f(), .02f + .045f * r.f() * r.f());
        }
        for (int i = 0, n = n(34); i < n; i++) {
            double a = i * 2.4 + r.d(), q = 3.2 * Math.sqrt(r.d()), x = Math.cos(a), z = Math.sin(a);
            fumo.um(t, SasukePecas.v3(c.x + x * q, c.y + .4 + 1.6 * r.d(), c.z + z * q), SasukePecas.v3(x * 1.2, 1.6 + 2.6 * r.d(), z * 1.2), t + .28f + .40f * r.f(), 1.1f + 1.3f * r.f(), .55f + .85f * r.f());
        }
        if (Minecraft.getInstance().level != null) {
            Vec3 m = mundo(onde);
            for (LivingEntity e : Minecraft.getInstance().level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(m, 9, 9, 9), e -> e.getId() != dono && e.isAlive())) {
                if (queimam.size() < 4) {
                    queimam.add(e.getId());
                }
            }
        }
    }

    // the ground fire waits for the hole to be there
    private void rasteiro() {
        for (int i = 0, n = n(34); i < n; i++) {
            double a = i * 2.4 + r.d() * .8, q = 4.3 * Math.sqrt(r.d());
            float x = c.x + (float) (Math.cos(a) * q), z = c.z + (float) (Math.sin(a) * q);
            chama.um(t, new Vector3f(x, chao(x, z, c.y, 3) + .08f, z), new Vector3f(0, .05f, 0), t + .35f * r.f(), 1 + 2.4f * r.f(), .20f + .32f * r.f() * r.f(), 1.5f + 1.2f * r.f(), .80f, .02f, false);
        }
    }

    @Override
    float fim() {
        return est >= 0 ? est + 4.4f : some >= 0 ? some + .9f : falou + 1.6f;
    }

    private boolean viva() {
        return est < 0 && some < 0 && !cortado() && t > SOPRA;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float u = est < 0 ? -1 : t - est, tr = .9f + .12f * sin(t * 31) + .08f * sin(t * 47);
        Vector3f o = new Vector3f(0, 0, 1);
        b.set(boca(o));
        boolean eu = olhos();
        if (sai < 0 && !cortado()) {
            d.set(o);
        }
        // the ball: at the mouth while he blows, then where the server has it, one tick behind so that it never jumps
        if (viva()) {
            raio = sai < 0 ? mx(.18f, R, eo((t - SOPRA) / .3f, 3)) : R;
            if (sai < 0) {
                p.set(d).mul(.15f + raio * 1.05f).add(b);
                if (eu) {
                    // it would be all he sees
                    raio *= .6f;
                    p.fma(1.1f, d).add(0, -.75f, 0);
                }
            } else {
                p.set(antes).lerp(agoraEm, cl((t - visto) / .05f, 0, 1.6f));
                if (eu) {
                    // out from under his eyes, not through them
                    float q = 1 - su((t - sai) / .3f);
                    raio *= 1 - .4f * q;
                    p.add(0, -.75f * q, 0);
                }
            }
        }
        if (!cortado() && t > INI + .3f && t < INI + .55f) {
            for (int i = agora(r, 80); i > 0; i--) {
                Vector3f w = perto(new Vector3f(), (r.d() - .5) * 1.5, (r.d() - .5) * 1.1, .5 + r.d()).normalize();
                float q = 1 + .8f * r.f(), du = .16f + .12f * r.f();
                puxa.um(t, new Vector3f(w).mul(q).add(b), w.mul(-q / du), t, du, .009f + .010f * r.f());
            }
        }
        if (viva() && t < SOPRA + .36f) {
            for (int i = agora(r, 83); i > 0; i--) {
                Vector3f w = VegetaPecas.un(r).mul(.13f).add(d);
                jato.um(t, new Vector3f(d).mul(eu ? .7f : .02f).add(b).add(0, eu ? -.4f : 0, 0), w.mul(7 + 5 * r.f()), t, .17f + .10f * r.f(), .13f + .20f * r.f() * (.5f + (t - SOPRA) / .36f), 1.5f + r.f(), 1.05f, .2f, true);
            }
        }
        if (viva() && sai >= 0) {
            Vector3f x = new Vector3f(Math.abs(d.y) > .93f ? 1 : 0, Math.abs(d.y) > .93f ? 0 : 1, 0).cross(d).normalize(), y = new Vector3f(d).cross(x);
            for (int i = eu && p.distance(b) < 4.5f ? 0 : agora(r, 72); i > 0; i--) {
                float a = r.f() * 6.283f, k = .25f + .75f * r.f(), ca = (float) Math.cos(a), sa = sin(a);
                Vector3f l = new Vector3f(x).mul(ca).add(new Vector3f(y).mul(sa));
                jato.um(t, new Vector3f(d).mul(-R * (.7f + .6f * r.f())).add(p).add(new Vector3f(l).mul(k * .95f)), new Vector3f(d).mul(3.5f * r.f()).add(new Vector3f(l).mul(1.6f)).add(0, .8f, 0), t, .32f + .42f * r.f() * r.f(),
                        .28f + .52f * r.f() * r.f(), .9f + 1.1f * r.f(), .72f + .25f * r.f(), 1.6f, false);
                if (r.f() < .5f) {
                    brasas.um(t, new Vector3f(l).mul(.9f).add(p).add(new Vector3f(d).mul(-.8f)), new Vector3f(l).mul(2).add(new Vector3f(d).mul(3 * r.f())), t, .5f + .8f * r.f(), .018f + .025f * r.f());
                }
            }
        }
        if (baixo && u > .10f && chama.l.vazio()) {
            rasteiro();
        }
        if (u > .12f && u < 2.6f) {
            for (int id : queimam) {
                LivingEntity e = vivo(id);
                for (int i = e == null || id == Minecraft.getInstance().player.getId() && Minecraft.getInstance().options.getCameraType().isFirstPerson() ? 0 : agora(r, 16); i > 0; i--) {
                    chama.um(t, onde(e).add((r.f() - .5f) * .6f, .25f + e.getBbHeight() * .66f * r.f(), (r.f() - .5f) * .6f), new Vector3f(0, .5f, 0), t, .30f + .30f * r.f(), .16f + .18f * r.f(), 1.6f + r.f(), .78f, 1.2f, false);
                }
            }
        }
        if (u > 0) {
            clareia(new Vector3f(c).add(0, 1.5f, 0), (1.9f * exp(-u * 2.6f) + .5f * (1 - su((u - .8f) / 2.2f))) * tr, 10, 1.6f);
            onda(new Vector3f(c).add(0, 1, 0), 7, u, .28f);
            if (baixo) {
                anel(c, u - .03f, 1.1f, 6, 1, 14);
                v.set("uQuei", c.x, c.z, 4.6f * eo(u / .4f, 3), 1 - su((t - fim() + 1.2f) / 1.1f)).set("uQueiD", 0, 1, 1.1f * exp(-u * .8f), 1);
                v.set("uR", 3).set("uBrasa", .9f * su(u / .06f) * (1 - su(u / 1.6f)));
            }
        } else if (viva()) {
            clareia(p, .92f * tr * su(raio / R + .15f), 8.5f, raio);
        } else {
            clareia(b, .55f * su((t - INI - .4f) / .2f) * (t < SOPRA ? corta : 0), 1.8f, .1f);
        }
        // the second light, at his mouth: his face, his chest and his hands while the fire comes out, and a little after
        float so = su((t - INI - .45f) / .15f) * (.35f + .65f * su((t - SOPRA) / .08f)) * (sai < 0 ? corta : 1 - su((t - sai - .12f) / .55f));
        luz2(new Vector3f(d).mul(.75f).add(b).add(0, .12f, 0), 2.2f, .48f * so * tr);
        v.set("uPele", 1.7f);
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(puxa.l, brasas.l, fumo.l);
    }

    @Override
    void frente() {
        soltos(chama.l);
        if (est < 0 && raio > 0) {
            float m = cortado() ? su(th / .25f) : some >= 0 ? su((t - some) / .25f) : 0, tr = .9f + .12f * sin(t * 31) + .08f * sin(t * 47);
            fogo.desenha(this, p, d, raio * (1 - m), sai < 0 ? mx(.5f, 1.5f, su((t - SOPRA) / .3f)) : mx(1.5f, 2.5f, su((t - sai) / .25f)), 9 * (t - SOPRA), m);
            ar.desenha(this, p, 3.2f + raio * 2.6f, .12f * tr * su(raio / R) * (1 - m));
        }
        soltos(jato.l, estouro.l);
    }

    @Override
    void livra() {
        super.livra();
        fogo.livra();
        ar.livra();
    }
}
