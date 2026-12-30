// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Farpas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Pedrinhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Riscos;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.CargaNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Max Power (X): he swells in three pumps, each one throws a wheel of dust, pebbles and white lines, the third tears the shirt; the
// steam comes off his skin. No blue aura (Stark 2026-11-29).
final class AtoForca extends AtoMestre {
    private record Bomba(float t, float forca, Vector3f onde) {
    }

    private final List<Bomba> bombas = new ArrayList<>();
    private final Riscos riscos = new Riscos(.95f, false);
    private final Pedrinhas pedras = new Pedrinhas(this, 22);
    private final Farpas trapos = new Farpas(true, 7);
    private final Espaco e = new Espaco();
    private float larga = -1, vapor;

    AtoForca(int dono, Vec3 pos, double agora) {
        super("kame", GokuNet.FORCA, dono, pos, null, 15 + dono, agora);
        bloom = .16f;
        parte = 2;
        passos = 34;
        lote(riscos.l);
        lote(pedras.l);
        lote(trapos.l);
    }

    // 1 a pump: b how strong; 2 the Kamehameha begins and goes on with the steam
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        if (fase == 1) {
            bomba(rel(pos), b);
        } else if (fase == 2) {
            larga = t;
        }
    }

    private void bomba(Vector3f p, float f) {
        LivingEntity l = vivo();
        boolean cresce = n < 21, terra = temChao(p, .8f);
        bombas.add(new Bomba(t, f, p));
        for (int i = n(cresce ? 24 : 7); i > 0; i--) {
            double a = r.d() * 6.283, q = .75 + r.d(), y = .1 + 1.2 * r.d();
            Vector3f de = new Vector3f(p).add(KamePecas.v3(Math.cos(a) * q, y, Math.sin(a) * q));
            riscos.um(t, de, new Vector3f(p).add(KamePecas.v3(Math.cos(a) * q * 1.12, y + 1.6 + 2.6 * r.d() * f, Math.sin(a) * q * 1.12)), (float) (t + .22 * r.d() * r.d()), .24f + .2f * r.f(), (float) (.012 + .026 * r.d() * r.d()));
        }
        for (int i = terra ? n((int) (26 * f)) : 0; i > 0; i--) {
            double a = r.d() * 6.283, q = .7 + 2.6 * r.d() * f;
            Vector3f de = new Vector3f(p).add(KamePecas.v3(Math.cos(a) * q, 0, Math.sin(a) * q));
            de.y = chao(de.x, de.z, p.y, 1.5f) + .02f;
            pedras.uma(t, de, KamePecas.v3(Math.cos(a) * (.4 + r.d()), 2.2 + 3.4 * r.d() * f, Math.sin(a) * (.4 + r.d())), t + (float) q * .035f, .9f + .4f * r.f(), (float) (.04 + .09 * r.d() * r.d()), de.y - .02f);
        }
        if (cresce && f > .95f) {
            float tam = l == null ? 1.35f : l.getScale();
            for (int i = n(26); i > 0; i--) {
                double a = r.d() * 6.283, v = 2.5 + 4.5 * r.d();
                Vector3f de = new Vector3f(p).add(KamePecas.v3(Math.cos(a) * .32, (.9 + .7 * r.d()) * tam, Math.sin(a) * .24));
                float[] cor = r.f() < .7f ? new float[] {.93f, .47f + .1f * r.f(), .08f} : new float[] {.98f, .88f, .70f};
                trapos.uma(t, de, KamePecas.v3(Math.cos(a) * v, 1.5 + 4 * r.d(), Math.sin(a) * v), t + .02f * r.f(), 1.1f + .7f * r.f(), cor);
            }
            quadros("b", 0xFFFFFF, new Vector3f(p).add(0, 1.3f, 0));
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return kind == CargaNet.KAME_MAX && id == dono;
    }

    @Override
    float fim() {
        return larga < 0 ? falou + 2.4f : larga + 1.4f;
    }

    @Override
    boolean quieto() {
        return n > 6 && vapor < .02f && bombas.isEmpty();
    }

    // His body throbs with each pump, wider than tall.
    @Override
    boolean molda(LivingEntity l, PoseStack pose, float partial) {
        if (l.getId() != dono || cortado()) {
            return false;
        }
        float p = 0;
        for (Bomba b : bombas) {
            float d = t - b.t;
            p += b.forca * .10f * exp(-d * 7) * (float) Math.cos(d * 17);
        }
        if (Math.abs(p) < .002f) {
            return false;
        }
        pose.pushPose();
        pose.scale(1 + p, 1 + p * .4f, 1 + p);
        return true;
    }

    @Override
    void quadro(double agora) {
        bombas.removeIf(b -> t - b.t > 1.3f);
        LivingEntity l = vivo();
        if (l != null) {
            pe.set(pes());
        }
        float tam = l == null ? 1 : l.getScale(), vento = .12f;
        vapor = su((n - 3) / 10) * (1 - .25f * su((n - 25) / 10)) * (larga < 0 ? 1 : 1 - su((t - larga) / .35f)) * corta;
        volLiga = vapor > .02f || !bombas.isEmpty();
        float[] bo = new float[12];
        int k = 0;
        e.poe(pe, rx, rz);
        for (int i = Math.max(0, bombas.size() - 3); i < bombas.size(); i++) {
            Bomba b = bombas.get(i);
            Vector3f o = e.dentro(b.onde);
            bo[k++] = Math.max(.001f, t - b.t);
            bo[k++] = b.forca;
            bo[k++] = o.x;
            bo[k++] = o.z;
            vento = Math.max(vento, 1.5f * b.forca * exp(-(t - b.t) * 4));
            float d = (t - b.t) / .35f;
            if (d > 0 && d < 1 && !cortado()) {
                Tinta.dobra(mundo(new Vector3f(b.onde).add(0, 1.3f, 0)), 3.6f * b.forca, .5f * b.forca * (1 - d), 2, eo(d, 2) * .95f);
            }
        }
        v.set("uCo", tam, 1, vapor, 0).set("uBo", bo).set("uFe", 0, 0, 0, 0).set("uEx", 0, 0, 0, 0).set("uLo", -5.4f, -.05f, -5.4f).set("uHi", 5.4f, 5.6f, 5.4f).set("uPiso", -1).set("uVento", cortado() ? 0 : vento);
        luz(new Vector3f(pe).add(0, 1, 0), 1, 4, 0);
    }

    @Override
    Vals doVolume(Vals own) {
        return e.olha(this, own).set("uVS", 0, 2, 0, 7);
    }

    @Override
    void malhas() {
        solidas = !pedras.l.vazio() || !trapos.l.vazio();
        soltos(pedras.l, trapos.l);
    }

    @Override
    void frente() {
        soltos(riscos.l);
    }
}
