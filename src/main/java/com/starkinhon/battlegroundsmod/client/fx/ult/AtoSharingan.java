// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Fagulhas;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Olhar;
import com.starkinhon.battlegroundsmod.client.fx.ult.SasukePecas.Rastro;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.SasukeNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// Sharingan (B): the iris and the three tomoe in his very eyes, that turn when they open and at each blow read. The blow goes through
// the copy he leaves, which tears from there on; whoever threw it gets a thin red line round them; the answer is only a kick: wind
// off the real way of the foot, dust and impact, no light of ki.
final class AtoSharingan extends AtoSasuke {
    private static final float ABRE = INI + .36f, MARCA = 4;
    private static final float[] OLHO_A = {1.7f, .35f, .30f}, OLHO_B = {1.05f, .04f, .05f};

    // what he leaves: where the blow tore it, how far it slid already, how strong, since when, how long
    private record Vulto(Corpo corpo, Vector3f corte, Vector3f desloca, float forte, float t, float dura) {
    }

    private final UltGl.Sorte r = new UltGl.Sorte(19);
    private final Olhar olhar = new Olhar();
    private final List<Vulto> vultos = new ArrayList<>();
    private final List<Corpo> corpos = new ArrayList<>();
    private final Rastro[] rolhos = {new Rastro(.34f, 1, true, OLHO_A, OLHO_B), new Rastro(.34f, 1, true, OLHO_A, OLHO_B)};
    private final Rastro pe2 = new Rastro(.24f, .85f, false, new float[] {1.25f, 1.25f, 1.3f}, new float[] {.62f, .66f, .74f});
    private final Fagulhas fag = new Fagulhas(9, 3.4f, .4f, new float[] {1.4f, 1.35f, 1.25f}, new float[] {.95f, .88f, .76f}, new float[] {.55f, .46f, .36f});
    private final Fumaca fumo = new Fumaca(31, new float[] {.74f, .68f, .58f}, new float[] {.46f, .40f, .32f}, new float[] {.8f, .74f, .64f});
    private float fecha = INI + 6, leu = -9, contra = -1, marcou = -9;
    private int marcado = -1, qual = -1;

    AtoSharingan(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(SasukeNet.SHARINGAN, dono, pos, dir, SANGUE, agora);
        lote(fag.l);
        lote(fumo.l);
        Olhos.quer(dono);
    }

    @Override
    boolean recebe(int kind, int id, Vec3 pos, float b, float c) {
        return seusOlhos(kind, id, b) || kind == SubNet.AFTERIMAGE && id == dono && (t - leu < .3f || contra >= 0 && t - contra < .3f);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        Vector3f p = rel(pos), d = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z);
        if (fase == 1 || fase == 2) {
            marcado = (int) valor;
            marcou = t;
            Olhos.querCorpo(marcado);
            LivingEntity rival = vivo(marcado);
            Vector3f la = rival == null ? new Vector3f(p).add(rx, 0, rz) : onde(rival);
            Vector3f frente = new Vector3f(la).sub(p).setComponent(1, 0);
            frente = frente.lengthSquared() < 1.0e-4f ? new Vector3f(rx, 0, rz) : frente.normalize();
            rumo(frente.x, frente.z);
            // where the hand of the blow goes through him
            Vector3f corte = perto(p, (fase == 1 ? -1 : 1) * (.05 + .2 * r.d()), 1.1 + .35 * r.d(), .05);
            if (entidade() instanceof LivingEntity eu && !eu.isInvisible()) {
                Corpo b = Corpo.de(eu);
                if (b != null) {
                    corpos.add(b);
                    vultos.add(new Vulto(b, corte, new Vector3f(), 1, t, .62f));
                    for (int i = 0; i < 3 && fase == 1; i++) {
                        vultos.add(new Vulto(b, corte, new Vector3f(d).mul(eo(new float[] {.18f, .42f, .68f}[i] * .8f, 3)), .50f + .12f * i, t + .02f + .02f * i, .20f + .06f * i));
                    }
                }
            }
            poeira(p, fase == 1 ? 9 : 0, 1.6f, .15f, 0);
            if (fase == 1) {
                leu = t;
                Matrix4f rosto = olhos() ? null : Olhos.rosto(this, dono);
                for (int s = 0; s < 2 && rosto != null; s++) {
                    Vector3f a = rosto.transformPosition(new Vector3f(s == 0 ? 1.5f : -1.5f, 1.5f, 4.1f)), b = rosto.transformPosition(new Vector3f(s == 0 ? 1.5f : -1.5f, 2.5f, 4.1f));
                    for (int i = 0; i <= 14; i++) {
                        Vector3f q = new Vector3f(d).mul(eo(.16f * i / 14 / .12f, 3));
                        rolhos[s].mais(new Vector3f(a).add(q), new Vector3f(b).add(q), t + .16f * i / 14, i == 0);
                    }
                }
                poeira(new Vector3f(p).add(d), 8, 1.8f, .15f, .096f);
            } else {
                contra = t;
                fecha = Math.min(fecha, t + 1.5f);
                salta(entidade(), pos.add(dir), yaw(-dir.x, -dir.z));
                poeira(new Vector3f(p).add(d), 7, 1.5f, .14f, .01f);
            }
        } else if (fase == 3) {
            chuta(p, d.normalize());
        }
    }

    // little puffs at the feet
    private void poeira(Vector3f p, int n, float f0, float tam, float espera) {
        for (int i = 0; i < n && temChao(p, 1.2f); i++) {
            double a = i / (double) n * 6.283 + r.d() * .5, f = f0 * (.5 + r.d()), x = Math.cos(a), z = Math.sin(a);
            fumo.um(t, SasukePecas.v3(p.x + x * .25, p.y + .05, p.z + z * .25), SasukePecas.v3(x * f, .3 + .5 * r.d(), z * f), t + espera + .03f * r.f(), .28f + .4f * r.f(), tam * (.5f + .8f * r.f()));
        }
    }

    // d: the way it throws
    private void chuta(Vector3f p, Vector3f d) {
        est = t;
        c.set(p);
        v.set("uImp", p.x, p.y, p.z);
        for (int i = n(34); i > 0; i--) {
            fag.um(t, new Vector3f(p).fma(-.2f, d), new Vector3f(d).mul(3 + 9 * r.f()).add(VegetaPecas.un(r).mul(3.4f)), t + .01f * r.f(), .14f + .26f * r.f(), .010f + .016f * r.f());
        }
        for (int i = 0; i < 12; i++) {
            Vector3f u = VegetaPecas.un(r);
            fumo.um(t, new Vector3f(p).fma(.15f, u), new Vector3f(d).mul(2.5f * r.f()).add(new Vector3f(u).mul(2.2f)), t + .01f, .22f + .28f * r.f(), .10f + .16f * r.f());
        }
    }

    @Override
    float fim() {
        return Math.max(fecha + .3f, Math.max(marcou + MARCA + .1f, est + 1.5f));
    }

    // Between one blow and the next there are only his eyes and the red line: nothing to light the place with.
    @Override
    boolean quieto() {
        return brilho() < .08f && t > ABRE + .3f && t - marcou > .7f && (est < 0 || t - est > 1.2f);
    }

    @Override
    Vec3 centro() {
        return mundo(pes());
    }

    private float brilho() {
        return Math.max(t > ABRE ? exp(-Math.max(0, t - ABRE - .06f) * 5) : 0, Math.max(t >= leu ? exp(-(t - leu) * 6) : 0, contra >= 0 ? exp(-(t - contra) * 5) : 0));
    }

    private float aberto() {
        return su((t - ABRE) / .12f) * (1 - su((t - fecha) / .15f)) * corta;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        Olhos.querCorpo(dono);
        // the wind comes off the foot that is up
        if (contra >= 0 && t > contra + .2f && t < contra + .54f && !olhos()) {
            Vector3f a = Olhos.membro(this, dono, Olhos.PE_D, 0, 12, 0), b = Olhos.membro(this, dono, Olhos.PE_E, 0, 12, 0);
            if (a != null && b != null) {
                int k = a.y > b.y ? Olhos.PE_D : Olhos.PE_E;
                pe2.mais(Olhos.membro(this, dono, k, 0, 6.5f, 0), Olhos.membro(this, dono, k, 0, 13.5f, 0), t, k != qual);
                qual = k;
            }
        }
        float u = est < 0 ? -1 : t - est;
        if (u > .25f && u < 1.2f && vivo(marcado) != null) {
            // dragged along the ground
            Vector3f p = onde(vivo(marcado));
            for (int i = temChao(p, .35f) ? agora(r, 28) : 0; i > 0; i--) {
                fumo.um(t, new Vector3f(p).add((r.f() - .5f) * .5f, .08f, (r.f() - .5f) * .5f), SasukePecas.v3(r.d() - .5, .5 + .5 * r.d(), r.d() - .5), t, .4f + .4f * r.f(), .12f + .20f * r.f());
            }
        }
        if (u > 0) {
            onda(c, 2.4f, u, .16f);
        }
        Matrix4f rosto = Olhos.rosto(this, dono);
        clareia(rosto == null || olhos() ? pes().add(0, 1.6f, 0) : rosto.transformPosition(new Vector3f(0, 2, 7)), .16f * brilho() * aberto(), 1, .1f);
        v.set("uVento", u > 0 ? .8f * exp(-u * 4) : .12f);
    }

    @Override
    void malhas() {
        solidas = !quieto();
        soltos(fumo.l, fag.l);
        olhar.desenha(this, aberto(), 7 * eo((t - ABRE) / .7f, 3) + 5 * eo((t - leu) / .45f, 3) + (contra < 0 ? 0 : 5 * eo((t - contra) / .45f, 3)), brilho());
    }

    @Override
    void frente() {
        Vec3 olho = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        for (Vulto x : vultos) {
            // not with his own eyes still inside it
            if (!olhos() || rel(olho).distance(new Vector3f(x.corte).add(x.desloca).add(0, .3f, 0)) > .9f) {
                x.corpo.vulto(this, (t - x.t) / x.dura, x.forte, x.corte, x.desloca);
            }
        }
        float k = .85f * su((t - marcou - .03f) / .12f) * (1 - su((t - marcou - MARCA + .4f) / .4f));
        LivingEntity e = k > .01f && !FxAnchor.firstPersonSelf(marcado) ? vivo(marcado) : null;
        if (e != null && !e.isInvisible()) {
            Corpo b = Corpo.de(e);
            if (b != null) {
                b.marca(this, t, k);
                b.livra();
            }
        }
        rolhos[0].desenha(this, t);
        rolhos[1].desenha(this, t);
        pe2.desenha(this, t);
    }

    @Override
    void livra() {
        super.livra();
        olhar.livra();
        rolhos[0].livra();
        rolhos[1].livra();
        pe2.livra();
        corpos.forEach(Corpo::livra);
    }
}
