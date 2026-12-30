// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.DbFx;
import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Corpo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KuririnPecas.Brilho;
import com.starkinhon.battlegroundsmod.client.fx.ult.KuririnPecas.Tonto;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.db.GokuNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// Taiyoken (X): light leaks between the fingers and bursts from the forehead, longer the way he looks. Bodies near him are blue
// silhouettes for an instant, and whoever saw it keeps the sun in the eyes.
final class AtoTaiyoken extends AtoKuririn {
    private static final int CORPOS = 8;
    private static final float SILHUETA = .26f;

    private static final class Cego {
        final int id;
        final float t;
        float fim = -1;

        Cego(int id, float t) {
            this.id = id;
            this.t = t;
        }
    }

    private final Lote raios = lote(KuririnPecas.raios()), vaza = lote(KuririnPecas.raios()), brasas = lote(KuririnPecas.faiscas(1.2f));
    private final Brilho brilho = new Brilho(.90f, .92f, 1.06f);
    private final Tonto tonto = new Tonto();
    private final List<Cego> cegos = new ArrayList<>();
    private final Vector3f testa = new Vector3f();
    private float clarao = -1, dura;

    AtoTaiyoken(int dono, Vec3 pos, Vec3 dir, double agora) {
        super(GokuNet.TAIYOKEN, 13, dono, pos, dir, agora);
        cor(1, .98f, .92f);
        cabeca();
        Vector3f[] e = eixos(dir);
        for (int i = n(40); i > 0; i--) {
            Vector3f d = solto();
            d.z = Math.abs(d.z) * .8f + .1f;
            KuririnPecas.raio(vaza, t, para(e, d.normalize()), .16f + .1f * r.f(), .35f + .75f * r.f(), .008f + .014f * r.f(), INI + .12f + r.f() * .28f, .10f + .10f * r.f());
        }
    }

    private void cabeca() {
        Entity x = entidade();
        if (x != null) {
            testa.set(rel(x.getEyePosition(UltCena.parcial()).add(x.getViewVector(UltCena.parcial()).scale(.29))));
        }
    }

    // side, up and ahead of the way he looks
    private static Vector3f[] eixos(Vec3 dir) {
        Vector3f z = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z);
        if (z.lengthSquared() < 1.0e-6f) {
            z.set(0, 0, 1);
        }
        z.normalize();
        Vector3f x = new Vector3f(Math.abs(z.y) > .95f ? new Vector3f(1, 0, 0) : CIMA).cross(z).normalize();
        return new Vector3f[] {x, new Vector3f(z).cross(x), z};
    }

    private static Vector3f para(Vector3f[] e, Vector3f d) {
        return new Vector3f(e[0]).mul(d.x).add(new Vector3f(e[1]).mul(d.y)).add(new Vector3f(e[2]).mul(d.z));
    }

    // 1 the flash (dir: where he looks); 2 somebody is blind (valor: who, outro: for how many ticks)
    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float valor, float outro) {
        if (fase == 2) {
            cegos.add(new Cego((int) valor, t));
            dura = Math.max(dura, outro * TK);
            return;
        }
        if (fase != 1 || clarao >= 0) {
            return;
        }
        clarao = t;
        cabeca();
        Vector3f[] e = eixos(dir);
        for (int i = n(150); i > 0; i--) {
            Vector3f d = solto();
            if (r.f() < .45f) {
                d.z = Math.abs(d.z) + .5f;
                d.normalize();
            }
            float g = Math.max(0, d.z), forte = r.f();
            KuririnPecas.raio(raios, t, para(e, d), .42f + .35f * r.f(), 1.6f + 2.6f * r.f() + 7.5f * g * g * g * g * (.35f + .65f * r.f()), .018f + .055f * forte * forte + .03f * g * r.f(), t + .05f * r.f(), .22f + .36f * r.f());
        }
        for (int i = n(46); i > 0; i--) {
            Vector3f d = solto();
            d.z = Math.abs(d.z);
            d = para(e, d);
            KuririnPecas.faisca(brasas, t, new Vector3f(d).mul(.5f + 1.5f * r.f()).add(testa), new Vector3f(d).mul(2 + 5 * r.f()), t + .08f + .2f * r.f(), .5f + .7f * r.f(), .010f + .016f * r.f(), .8f, 3);
        }
        ofusca(pos);
    }

    // Whoever looks at it gets the screen burned white, as always (DbFx, SOLAR); the others only a blink.
    private static void ofusca(Vec3 pos) {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        Vec3 olho = player.getEyePosition();
        double longe = olho.distanceTo(pos), olha = player.getLookAngle().dot(pos.subtract(olho).normalize());
        if (longe > 1 && longe < 24 && olha > .2) {
            ScreenFx.flash(0xFFFDF4, Math.min(1, (.4f + .6f * (float) olha) * (1.4f - (float) longe / 24)), 22);
        } else if (longe < 24) {
            ScreenFx.flash(0xFFFFFF, .30f, 4);
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        if (kind == SubNet.DIZZY) {
            for (Cego c : cegos) {
                if (c.id == id) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    float fim() {
        return clarao < 0 ? falou + 1.2f : clarao + Math.max(1.6f, dura + .4f);
    }

    @Override
    boolean quieto() {
        return clarao >= 0 && t > clarao + 1.5f;
    }

    @Override
    void quadro(double agora) {
        volLiga = false;
        cabeca();
        float s = t - INI, q = clarao < 0 ? -1 : t - clarao;
        float f = q < 0 ? .28f * su(s / .4f) : 1.15f * exp(-q * 3.4f) * su(q / .03f);
        Vector3f p = new Vector3f(testa).add(rx * .35f, .1f, rz * .35f);
        clareia(p, f, .7f, 13);
        raios.u.set("uC", testa.x, testa.y, testa.z);
        vaza.u.set("uC", testa.x, testa.y, testa.z);
    }

    @Override
    void malhas() {
        solidas = true;
        soltos(brasas);
        for (Cego c : cegos) {
            Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(c.id);
            DbFx.Ponto p = DbFx.ponto(SubNet.DIZZY, c.id, UltCena.parcial());
            if (c.fim < 0 && (e == null || p == null || p.fim()) && t > c.t + .1f) {
                c.fim = t;
            }
            if (e != null && !FxAnchor.firstPersonSelf(c.id)) {
                tonto.desenha(this, rel(e.getPosition(UltCena.parcial()).add(0, e.getBbHeight() * 1.09, 0)), su((t - c.t - .15f) / .3f) * (c.fim < 0 ? 1 : 1 - su((t - c.fim) / .25f)));
            }
        }
    }

    // Can the eye see where the light comes from?
    private boolean ve() {
        Minecraft mc = Minecraft.getInstance();
        Entity x = entidade();
        return mc.level != null && x != null && mc.level.clip(new ClipContext(mc.gameRenderer.getMainCamera().getPosition(), mundo(testa), ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, x)).getType() == HitResult.Type.MISS;
    }

    @Override
    void frente() {
        float s = t - INI, q = clarao < 0 ? -1 : t - clarao;
        soltos(vaza, raios);
        // through his own eyes the glare would be the whole screen: there the flash says it
        if (q < 1.2f && !FxAnchor.firstPersonSelf(dono) && ve()) {
            if (q < 0) {
                float ch = su(s / .4f) * corta;
                brilho.desenha(this, testa, .25f + .75f * ch, .55f * ch * (.85f + .15f * sin(s * 70)));
            } else {
                brilho.desenha(this, testa, mx(2.5f, 6.2f, eo(q / .12f, 3)), 1.05f * exp(-q * 4.2f) * su(q / .02f));
            }
        }
        if (q >= 0 && q < SILHUETA) {
            silhuetas(su(q / .03f) * su((SILHUETA - q) / .10f));
        }
    }

    private void silhuetas(float k) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Vec3 c = mundo(testa);
        List<LivingEntity> l = mc.level.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(12), e -> e.isAlive() && !e.isInvisible() && !e.isSpectator() && !FxAnchor.firstPersonSelf(e.getId()));
        l.sort(Comparator.comparingDouble(e -> e.distanceToSqr(c)));
        for (LivingEntity e : l.subList(0, Math.min(CORPOS, l.size()))) {
            Corpo corpo = Corpo.de(e);
            if (corpo != null) {
                corpo.silhueta(this, k * (e.getId() == dono ? 1 : .95f));
                corpo.livra();
            }
        }
    }

    @Override
    void livra() {
        super.livra();
        brilho.livra();
        tonto.livra();
    }
}
