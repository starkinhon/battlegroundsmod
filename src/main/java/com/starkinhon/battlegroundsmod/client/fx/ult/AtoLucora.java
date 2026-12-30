// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;
import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Estouro;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Forma;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Fumaca;
import com.starkinhon.battlegroundsmod.client.fx.ult.VegetaPecas.Gotas;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.VegetaNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Lucora Gun (Z): each shot a small full light with a point behind; where it lands it opens in short petals, and the smoke of every
// blow stays round whoever takes them until he is covered.
final class AtoLucora extends AtoVegeta {
    private static final class Tiro {
        int id;
        Vector3f de, vai;
        float nasce, voo, g, s, bate = 1e9f;
    }

    private final UltGl.Sorte r = new UltGl.Sorte(66);
    private final List<Tiro> tiros = new ArrayList<>();
    private final Lote bolas = new Lote("vg_semente", UltGl.VEU, VegetaPecas.OURO, () -> Fogo.tubo(16, 14), 9, 4, 10, 4);
    private final Estouro petalas = new Estouro(Forma.PETALA, VegetaPecas.OURO);
    private final Gotas gotas = new Gotas(VegetaPecas.OURO, 12, false);
    private final Fumaca fumo = new Fumaca(21, new float[] {.80f, .77f, .73f}, new float[] {.42f, .38f, .36f}, new float[] {1, .62f, .12f});
    private final java.util.Map<Integer, Integer> cobre = new java.util.HashMap<>();
    private float parou = -1, ultima;
    private final Vector3f luz = new Vector3f();
    private float quando = -9;
    private boolean mao;

    AtoLucora(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(VegetaNet.LUCORA, dono, pos, dir, VegetaPecas.OURO, agora);
        ultima = t;
        lote(bolas);
        lote(petalas.l);
        lote(gotas.l);
        lote(fumo.l);
    }

    @Override
    boolean guarda(int kind, int id) {
        if (kind == SubNet.SMOKE_COVER) {
            return cobre.containsKey(id);
        }
        return kind == SubNet.SHOT && tiros.stream().anyMatch(x -> x.id == id);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float id) {
        ultima = t;
        if (fase == 1) {
            Tiro x = new Tiro();
            x.id = (int) id;
            x.de = rel(pos);
            x.vai = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z);
            x.nasce = t;
            x.voo = Math.max(1, valor) / 20;
            x.g = .19f + .08f * r.f();
            x.s = r.f();
            tiros.removeIf(o -> t - o.nasce > 4);
            tiros.add(x);
            luz.set(x.de);
            quando = t;
            mao = true;
        } else if (fase == 2) {
            int alvo = (int) valor;
            for (Tiro x : tiros) {
                if (x.id == (int) id) {
                    x.bate = t;
                }
            }
            acerta(rel(pos), alvo);
        } else if (fase == 3) {
            parou = t;
        }
    }

    private void acerta(Vector3f p, int quem) {
        boolean erra = quem < 0;
        luz.set(p);
        quando = t;
        mao = false;
        petalas.um(t, p, t, .85f + .5f * r.f(), .20f + .10f * r.f(), .1f);
        for (int k = n(7); k > 0; k--) {
            Vector3f d = VegetaPecas.un(r);
            gotas.joga(t, p, new Vector3f(d.x * (3 + 4 * r.f()), 1.5f + 4 * r.f(), d.z * 3).add(vai(0, 0, erra ? -1 : -3)), t + .02f * r.f(), .25f + .35f * r.f(), .025f + .05f * r.f(), .12f);
        }
        Entity e = erra ? null : Minecraft.getInstance().level.getEntity(quem);
        Vector3f pe = e == null ? new Vector3f(p).sub(0, erra ? 0 : 1, 0) : rel(e.getPosition(UltCena.parcial()));
        int ja = erra ? 0 : cobre.merge(quem, 1, Integer::sum);
        float c = Math.min(1, ja / 13f);
        for (int k = erra ? 2 : n(4); k > 0; k--) {
            double a = r.d() * 6.283, q = erra ? .3 : .35 + .75 * r.d(), x = Math.cos(a), z = Math.sin(a);
            // the more he takes the longer it hangs round him
            fumo.um(t, VegetaPecas.v3(pe.x + x * q, pe.y + (erra ? .15 : .25 + 1.5 * r.d()), pe.z + z * q), VegetaPecas.v3(x * .8 * r.d(), .25 + .5 * r.d(), z * .8 * r.d()), t + .03f + .05f * r.f(),
                    erra ? .9f + .5f * r.f() : 1 + .6f * c + 1.1f * r.f(), (erra ? .3f : .42f + .30f * c) + .32f * r.f());
        }
    }

    @Override
    void ouve(double agora) {
        super.ouve(agora);
        ultima = t;
    }

    @Override
    float fim() {
        return (parou < 0 ? ultima + 1 : Math.max(parou, ultima)) + 2.9f;
    }

    @Override
    boolean acabou() {
        // cut short, what is in the air and the smoke still end as they would
        return cortado() ? th > 3 : t > fim();
    }

    @Override
    float peso() {
        return 1;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        float q = t - quando;
        clareia(luz, (mao ? .55f * exp(-q * 16) : exp(-q * 13)) * .85f, 3.2f, .3f);
        v.set("uVento", .2f);
        bolas.zera();
        for (Tiro x : tiros) {
            float k = (t - x.nasce) / x.voo;
            if (k >= 0 && k < 1 && t < x.bate) {
                Vector3f d = new Vector3f(x.vai).normalize(), p = new Vector3f(x.vai).mul(k).add(x.de);
                bolas.mais(t, x.nasce, x.voo, p.x, p.y, p.z, x.g * su((t - x.nasce) / .05f + .3f) * (1 - su((k - .9f) / .1f)), d.x, d.y, d.z, x.s);
            }
        }
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(fumo.l, petalas.l, gotas.l);
    }

    @Override
    void frente() {
        if (!bolas.vazio()) {
            bolas.desenha(this, t, bolas.u.set("uHa", 0), UltGl.VEU);
            bolas.desenha(this, t, bolas.u.set("uHa", 1), UltGl.ALFA);
        }
    }
}
