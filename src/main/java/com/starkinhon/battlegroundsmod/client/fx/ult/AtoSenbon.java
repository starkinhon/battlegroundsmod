// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Agulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Fagulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Fio;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Miolo;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Relampago;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SasukeNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Chidori Senbon (C): nine cut crystals of light open like a fan in the hand, fly leaving a broken line, stay in whoever they hit
// until they come apart, and the paralysis is current running over the skin with small bolts to the ground.
final class AtoSenbon extends AtoSasuke {
    private static final float VEL = 58;

    // p: where it stops, from the anchor or (stuck) from the feet of who it is in; k how far that is
    private record Agulha(Vector3f p, Vector3f d, float k, int preso, float l, float g, float s, float bate, float vive) {
    }

    // somebody it hurt: when it lets go
    private static final class Preso {
        final int id;
        final float t;
        float ate;

        Preso(int id, float t, float ate) {
            this.id = id;
            this.t = t;
            this.ate = ate;
        }
    }

    private final int mao;
    private final UltGl.Sorte r = new UltGl.Sorte(33);
    private final Relampago rel = new Relampago(16000);
    private final Miolo miolo = new Miolo();
    private final Agulhas agulhas = new Agulhas();
    private final Fagulhas fag = new Fagulhas(8, 3, .45f);
    private final List<Agulha> voam = new ArrayList<>();
    private final List<Preso> presos = new ArrayList<>();
    private final Vector3f m = new Vector3f(), m0 = new Vector3f(), mira = new Vector3f(0, 0, 1);
    private float lanca = -1, brilho;

    AtoSenbon(int dono, Vec3 pos, Vec3 dir, int mao, double agora) {
        super(SasukeNet.SENBON, dono, pos, dir, AZUL, agora);
        this.mao = mao;
        lote(fag.l);
        m.set(pe).add(0, .9f, 0);
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, float b, float c) {
        if (kind == SubNet.CHIDORI && id == mao) {
            falou = t;
            return true;
        }
        return kind == SubNet.PARALYZE && presos.stream().anyMatch(p -> p.id == id && t - p.t < .3f);
    }

    // the Chidori went through this one
    void solta(int id) {
        for (Preso p : presos) {
            if (p.id == id) {
                p.ate = Math.min(p.ate, t);
            }
        }
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 1) {
            lanca = t;
            m0.set(olhos() ? m : rel(pos));
            rumo(dir.x, dir.z);
            for (int i = n(34); i > 0; i--) {
                Vector3f d = vai((r.d() - .5) * 1.3, (r.d() - .5) * .7 + .2, .4 + r.d()).normalize();
                fag.um(t, m0, d.mul(4 + 7 * r.f()), t + .02f * r.f(), .14f + .22f * r.f(), .010f + .012f * r.f());
            }
        } else if (fase == 2 && voam.size() < 9) {
            voa(pos, dir);
        } else if (fase == 3) {
            presos.add(new Preso((int) valor, t, t + (outro > 0 ? outro / 20 : .7f)));
            if (est < 0) {
                est = t;
                c.set(rel(pos));
            }
        }
    }

    // where this one stops: in the first body it meets (as wide as the server takes it), or at the end of its way
    private void voa(Vec3 de, Vec3 dir) {
        Vec3 fim = de.add(dir), onde = fim;
        LivingEntity quem = null;
        double perto = dir.length();
        for (LivingEntity e : Minecraft.getInstance().level.getEntitiesOfClass(LivingEntity.class, new AABB(de, fim).inflate(1), e -> e.getId() != dono && e.isAlive() && !e.isInvisible())) {
            Optional<Vec3> q = e.getBoundingBox().inflate(.3).clip(de, fim);
            if (q.isPresent() && q.get().distanceTo(de) < perto) {
                perto = q.get().distanceTo(de);
                quem = e;
            }
        }
        // from the hand as it is drawn to the same place
        Vector3f p, d;
        if (quem != null) {
            Vec3 k = quem.position();
            onde = de.add(dir.normalize().scale(perto));
            // into the body, not into the air round it
            double lx = (onde.x - k.x) * .5, lz = (onde.z - k.z) * .5;
            onde = new Vec3(k.x + lx, Math.max(k.y + .3, Math.min(k.y + quem.getBbHeight() - .1, onde.y)), k.z + lz);
        }
        p = rel(onde);
        d = new Vector3f(p).sub(m0);
        float k = d.length();
        d.normalize();
        float bate = t + k / VEL;
        voam.add(new Agulha(quem != null ? new Vector3f(p).sub(rel(quem.position())) : p, d, k, quem == null ? -1 : quem.getId(), .55f + .45f * r.f(), .026f + .018f * r.f(), r.f(), bate, quem != null ? .55f + .9f * r.f() : .22f + .2f * r.f()));
        for (int i = quem != null ? 16 : 8; i > 0; i--) {
            fag.um(t, p, VegetaPecas.un(r).mul(2.5f).add(new Vector3f(d).mul(quem != null ? -3.5f : 4)), bate + .02f * r.f(), .18f + .3f * r.f(), .009f + .013f * r.f());
        }
    }

    @Override
    float fim() {
        float f = lanca < 0 ? falou + 1.2f : lanca + 1.4f;
        for (Preso p : presos) {
            f = Math.max(f, p.ate + .6f);
        }
        return f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        boolean foi = lanca < 0 && cortado();
        if (lanca < 0) {
            m.set(mao(11));
            Vec3 o = entidade() == null ? new Vec3(rx, 0, rz) : entidade().getViewVector(UltCena.parcial());
            mira.set((float) o.x, (float) o.y, (float) o.z);
        }
        float morto = foi ? su(th / .15f) : 0, k = su((t - INI - .05f) / .35f), sai = lanca < 0 ? 1 : 1 - cl((t - lanca) / .06f, 0, 1), on = k * (1 - morto) * sai;
        brilho = .18f * on * (olhos() ? .6f : 1);
        rel.comeca();
        agulhas.comeca();
        if (on > .02f) {
            SasukePecas.vivos(t, 5, 61, (i, s, a) -> {
                Vector3f d = vai(SasukePecas.ha(s) * 2 - 1, SasukePecas.ha(s + 1) * 2 - 1, SasukePecas.ha(s + 2) * 2 - .6).normalize();
                rel.risca(m, d.mul((.25f + .5f * SasukePecas.ha(s + 3)) * (olhos() ? .5f : 1)).add(m), new Fio(s, .010 + .008 * SasukePecas.ha(s + 4)).jeito(.26, 1, SasukePecas.apaga(a) * on).cresce(a * 5, 4));
            });
        }
        // before they go the fan can be seen forming in the hand
        if (lanca < 0 && !foi) {
            float yaw = (float) Math.atan2(mira.x, mira.z);
            for (int i = 0; i < 9; i++) {
                float nas = su((t - INI - .28f - .012f * i) / .16f), l = .55f + .45f * SasukePecas.ha(i * 3.7 + 2), a = yaw - (i - 4) / 4f * .52f, h = (float) Math.sqrt(Math.max(0, 1 - mira.y * mira.y));
                Vector3f d = new Vector3f(sin(a) * h, mira.y, (float) Math.cos(a) * h);
                agulhas.uma(new Vector3f(d).mul((.12f + l * .8f * nas) * (olhos() ? .6f : 1)).add(m), d, l * (.3f + .7f * nas) * (olhos() ? .6f : 1), (.026f + .018f * SasukePecas.ha(i * 5.1)) * nas * (olhos() ? .6f : 1), SasukePecas.ha(i * 1.9 + 4), 0);
            }
        }
        for (int i = 0; i < voam.size(); i++) {
            agulha(voam.get(i), i);
        }
        float pi = .7f + .4f * SasukePecas.pisca(t), forte = 0;
        Preso claro = null;
        for (Preso p : presos) {
            float w = Math.min(1 - su((t - p.ate) / .25f), su((t - p.t + .05f) / .05f));
            LivingEntity e = w > 0 ? vivo(p.id) : null;
            if (e != null) {
                chia(e, w);
                if (w > forte) {
                    forte = w;
                    claro = p;
                }
            }
        }
        if (claro != null && t > lanca + .12f) {
            LivingEntity e = vivo(claro.id);
            clareia(onde(e).add(-rx * .35f, e.getBbHeight() * .55f, -rz * .35f), forte * (.24f + .8f * exp(-(t - claro.t) * 9)) * pi, 2.6f, .2f);
        } else {
            clareia(m, foi || lanca >= 0 ? .3f * pi * (foi ? 0 : 1 - su((t - lanca) / .2f)) : .5f * k * pi, 2.2f, .2f);
        }
        v.set("uVento", .15f);
    }

    private void agulha(Agulha b, int i) {
        float q = t - lanca;
        boolean preso = t >= b.bate;
        LivingEntity e = b.preso < 0 ? null : vivo(b.preso);
        if (preso && b.preso >= 0 && e == null) {
            return;
        }
        Vector3f p = !preso ? new Vector3f(b.d).mul(Math.min(b.k, q * VEL + b.l * .8f)).add(m0) : new Vector3f(b.p);
        if (preso && e != null) {
            p.add(onde(e)).fma(.10f, b.d);
        }
        float mo = preso ? cl((t - b.bate - (b.preso >= 0 ? .25f : 0)) / b.vive, 0, 1) : 0;
        agulhas.uma(p, b.d, b.l, b.g, b.s, mo);
        // the broken line behind it
        float v1 = 1 - su((t - b.bate) / .24f), fre = Math.min(b.k, q * VEL);
        for (int j = 0; j < 3 && v1 > 0; j++) {
            double s = 300 + i * 31 + j * 7 + Math.floor(t * 20) * 3.3;
            float z1 = fre * (.10f + .86f * SasukePecas.ha(s)), z0 = Math.max(0, z1 - (.8f + 2.4f * SasukePecas.ha(s + 1)));
            rel.risca(new Vector3f(b.d).mul(z0).add(m0), new Vector3f(b.d).mul(z1).add(m0), new Fio(s, .013 * (.6 + .8 * SasukePecas.ha(s + 2))).jeito(.055, SasukePecas.ha(s + 3) < .4 ? 1 : 0, v1 * (.5 + .5 * SasukePecas.ha(s + 4))).fim(.8));
        }
    }

    // current jumping from one side of the body to another and down to the ground
    private void chia(LivingEntity e, float w) {
        Vector3f p = onde(e);
        float h = e.getBbHeight() / 1.8f, l = Math.max(.6f, e.getBbWidth()) / .6f;
        SasukePecas.Chao piso = piso(p.y, 2);
        SasukePecas.vivos(t, 5, 71 + e.getId() % 50, (i, s, a) -> {
            double an = SasukePecas.ha(s) * 6.283;
            Vector3f de = SasukePecas.v3(p.x + Math.cos(an) * .30 * l, p.y + (.15 + 1.5 * SasukePecas.ha(s + 1)) * h, p.z + Math.sin(an) * .28 * l);
            if (SasukePecas.ha(s + 2) < .45) {
                double a2 = an + (SasukePecas.ha(s + 5) - .5) * 1.2, q = (.6 + .5 * SasukePecas.ha(s + 6)) * l;
                Vector3f ate = SasukePecas.v3(p.x + Math.cos(a2) * q, 0, p.z + Math.sin(a2) * q);
                ate.y = piso.em(ate.x, ate.z) + .02f;
                de.y = p.y + (.2f + .7f * SasukePecas.ha(s + 3)) * h;
                rel.risca(de, ate, new Fio(s, .015).jeito(.24, 2, SasukePecas.apaga(a) * w).cresce(a * 4, 4));
            } else {
                double a2 = an + 1 + SasukePecas.ha(s + 5), c = (an + a2) / 2;
                rel.risca(de, SasukePecas.v3(p.x + Math.cos(a2) * .30 * l, p.y + (.2 + 1.45 * SasukePecas.ha(s + 3)) * h, p.z + Math.sin(a2) * .28 * l),
                        new Fio(s, .013).jeito(.24, 1, SasukePecas.apaga(a) * w).arco(Math.cos(c) * .30, .05, Math.sin(c) * .30).cresce(a * 4, 4));
            }
        });
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(fag.l);
        agulhas.desenha(this, t);
    }

    @Override
    void frente() {
        for (Preso p : presos) {
            corrente(vivo(p.id), Math.min(1 - su((t - p.ate) / .25f), su((t - p.t + .05f) / .05f)), .012f);
        }
        rel.desenha(this);
        miolo.desenha(this, t, m, brilho, .8f);
    }

    @Override
    void livra() {
        super.livra();
        rel.livra();
        miolo.livra();
        agulhas.livra();
    }
}
