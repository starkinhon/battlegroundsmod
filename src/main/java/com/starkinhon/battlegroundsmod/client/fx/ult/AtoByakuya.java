// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.ScreenShake;
import com.starkinhon.battlegroundsmod.client.fx.FxAnchor;
import com.starkinhon.battlegroundsmod.client.fx.HandTrack;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Flor;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Ondas;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Rastros;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Rio;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Riscos;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Soltas;
import com.starkinhon.battlegroundsmod.client.fx.ult.ByakuyaPecas.Talho;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Byakuya (forja/byakuya-remake/site/golpes, approved whole 2026-12-31). As the other souls': the sky is never
// touched. The server's own messages (SubNet.BL_*) say each moment; with the new look off they go on to the old one (client/fx/Bk).
abstract class AtoByakuya extends AtoGoku {
    // which move, for finding it again (only here: nothing of these goes over the net)
    static final int SENBON = 1001, GOKEI = 1002, SENKA = 1003, BYAKURAI = 1004, DANKU = 1005, KAGEYOSHI = 1006, SENKEI = 1007, HAKUTEI = 1008;
    static final float[] ROSA = {.92f, .42f, .86f}, KIDO = {.28f, .50f, 1};
    // a pixel of a player's model
    private static final float PX = .9375f / 16;

    final UltGl.Sorte r;
    final Riscos riscos = new Riscos();
    final Soltas soltas;
    final Ondas ondas = new Ondas();
    final Rastros rastros;
    final List<Rio> rios = new ArrayList<>();
    final List<Flor> flores = new ArrayList<>();
    final List<Talho> talhos = new ArrayList<>();
    // through his own eyes
    boolean olhos;

    AtoByakuya(int golpe, int dono, Vec3 pos, Vec3 dir, int semente, float brilho, float branca, boolean kido, double agora, float... cor) {
        super(golpe, dono, pos, dir, agora);
        r = new UltGl.Sorte(semente * 31 + dono);
        soltas = new Soltas(semente, brilho, branca);
        rastros = new Rastros(kido);
        lote(soltas.l);
        lote(riscos.l);
        lote(ondas.l);
        lote(rastros.l);
        bloom = .26f;
        brilhoSo = true;
        cor(cor);
    }

    // seconds since the key
    float q() {
        return t - INI;
    }

    // The page's x (to the left), y, z (the way he faces).
    Vector3f gira(double x, double y, double z) {
        return GokuPecas.vira(x, y, z, rx, rz);
    }

    Vector3f perto(Vector3f p, double x, double y, double z) {
        return gira(x, y, z).add(p);
    }

    static Vector3f v3(double x, double y, double z) {
        return GokuPecas.v3(x, y, z);
    }

    // The ground under a point near a height, or that height when it is a wall or a hole.
    float piso(float x, float z, float y) {
        return chao(x, z, y, 5);
    }

    static LivingEntity vivo(int id) {
        return Minecraft.getInstance().level != null && Minecraft.getInstance().level.getEntity(id) instanceof LivingEntity e ? e : null;
    }

    Vector3f meio(Entity e) {
        return rel(e.getPosition(UltCena.parcial())).add(0, e.getBbHeight() * .5f, 0);
    }

    // The way he looks, up and down too.
    Vector3f mira() {
        Entity e = entidade();
        Vec3 o = e == null ? new Vec3(rx, 0, rz) : e.getViewVector(UltCena.parcial());
        return v3(o.x, o.y, o.z);
    }

    // The sword hand as the server counts it, when the real blade isn't drawn (his own eyes, out of view).
    private Vector3f mao(boolean esquerda) {
        Entity e = entidade();
        if (e == null) {
            return new Vector3f(pe).add(0, 1.1f, 0);
        }
        Vector3f m = mira();
        float l = Math.max(1.0e-3f, Mth.sqrt(m.x * m.x + m.z * m.z)), lado = esquerda ? .38f : -.38f;
        boolean dentro = FxAnchor.firstPersonSelf(dono);
        // (to the left of the way he faces)
        return pes().add(m.z / l * lado, e.getBbHeight() * (dentro ? .66f : .62f), -m.x / l * lado).add(new Vector3f(m).mul(dentro ? .85f : .45f));
    }

    // Where on his blade the petals leave: k 0 the guard, 1 the point.
    Vector3f lamina(float k) {
        Vec3 p = FxAnchor.firstPersonSelf(dono) ? null : ByakuyaEspada.ponto(dono, k);
        return p == null ? mao(false) : rel(p);
    }

    // His open left hand.
    Vector3f palma() {
        Matrix4f m = entidade() instanceof LivingEntity e && !FxAnchor.firstPersonSelf(dono) ? HandTrack.held(e, false, UltCena.parcial()) : null;
        return m == null ? mao(true) : m.transformPosition(new Vector3f(0, -10.5f * PX, 0)).add(pes());
    }

    // q since the blow: the air ripples out of it.
    void dobra(Vector3f c, float raio, float forca, float q, float dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(mundo(c), raio, forca * (1 - q / dura), 2, eo(q / dura, 2));
        }
    }

    // The page's shake, for who is near.
    void treme(Vector3f c, float quanto) {
        float k = cl(1 - ((float) Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(mundo(c)) - 20) / 24, 0, 1);
        if (k > 0) {
            ScreenShake.start(quanto * 1.6f * k, Math.max(4, Math.round(quanto * 60)));
        }
    }

    // One cut of the petals on a body: the marks they leave and the few that are thrown off.
    void corte(Vector3f c) {
        int n = n(2);
        for (int j = 0; j < n; j++) {
            double a = r.d() * 6.2832, y = (r.d() - .5) * 1.3, x = Math.cos(a), z = Math.sin(a);
            riscos.um(t, v3(c.x + x * .30, c.y + y, c.z + z * .30), v3(-z, (r.d() - .5) * 1.6, x), .34f + .34f * r.f(), .030f + .016f * r.f(), t + .05f * r.f(), .16f + .08f * r.f());
            for (int k = n(5); k > 0; k--) {
                Vector3f p = v3(c.x + x * 1.1, c.y + y, c.z + z * 1.1);
                double f = 3 + 3 * r.d(), g = 2.4 * r.d();
                soltas.um(t, p, v3(-z * f + x * g, .6 + 2 * r.d(), x * f + z * g), t + .05f * r.f(), 1.1f + 1.1f * r.f(), .06f + .05f * r.f(), 2.6f, .7f + .7f * r.f(), piso(p.x, p.z, c.y - 1));
            }
        }
    }

    // The sword while this move has it: how much of the blade is there (0 to 1), how much light it is, how white. null = as it is
    float[] espada() {
        return null;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    // This one takes the marks of the petals' cuts now.
    boolean corta() {
        return false;
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        olhos = FxAnchor.firstPersonSelf(dono);
        volLiga = false;
        solidas = true;
    }

    // ---------- the drawing, in the page's order ----------

    // solid things of its own
    void corpos() {
    }

    // see-through things of its own, over the rivers' light and under the flashes
    void veus() {
    }

    @Override
    void malhas() {
        corpos();
        rios.forEach(x -> x.petalas(this));
        soltas.l.desenha(this, t);
    }

    @Override
    void frente() {
        ondas.l.desenha(this, t);
        rios.forEach(x -> x.luz(this));
        veus();
        rastros.l.desenha(this, t);
        talhos.forEach(x -> x.desenha(this, t));
        riscos.l.desenha(this, t);
        flores.forEach(x -> x.desenha(this, t));
    }

    // ---------- from the server ----------

    // One of Byakuya's messages. False = nothing of the new look takes it, it is the old one's.
    static boolean recebe(int kind, int id, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        // the sphere goes by a number of its own; who closes it comes in a
        int dono = kind == SubNet.BL_GOKEI ? (int) a : id;
        int golpe = switch (kind) {
            case SubNet.BL_SENBON -> SENBON;
            case SubNet.BL_GOKEI -> GOKEI;
            case SubNet.BL_SENKA -> SENKA;
            case SubNet.BL_BYAKURAI -> BYAKURAI;
            case SubNet.BL_DANKU -> DANKU;
            case SubNet.BL_KAGEYOSHI -> KAGEYOSHI;
            case SubNet.BL_SENKEI -> SENKEI;
            case SubNet.BL_HAKUTEI -> HAKUTEI;
            case SubNet.BL_CUT -> 0;
            default -> -1;
        };
        if (golpe < 0) {
            return false;
        }
        if (golpe == 0) {
            AtoByakuya x = null;
            for (AtoByakuya y : UltCena.byakuya(dono)) {
                x = y.corta() && (x == null || y.golpe == SENBON) ? y : x;
            }
            if (x == null) {
                return false;
            }
            x.corte(x.rel(pos));
            return true;
        }
        if (c != 0) {
            for (AtoByakuya y : UltCena.byakuya(dono)) {
                if (y.golpe == golpe && y.aceita()) {
                    y.ouve(agora);
                    y.fase((int) c, pos, dir, a, b);
                    return true;
                }
            }
            return false;
        }
        if (!UltCena.freeza()) {
            return false;
        }
        AtoByakuya novo = switch (golpe) {
            case SENBON -> new AtoSenbonzakura(dono, pos, b > .5f, agora);
            case GOKEI -> new AtoGokei(dono, pos, agora);
            case SENKA -> new AtoSenka(dono, pos, (int) a, agora);
            case BYAKURAI -> new AtoByakurai(dono, pos, (int) a, agora);
            case DANKU -> new AtoVidro(dono, pos, dir, agora);
            case KAGEYOSHI -> new AtoKageyoshi(dono, pos, agora);
            case SENKEI -> new AtoSenkei(dono, pos, agora);
            default -> new AtoHakuteiken(dono, pos, (int) a, agora);
        };
        UltCena.novo(novo);
        return true;
    }

    // Does it still listen to the server?
    boolean aceita() {
        return !cortado();
    }
}
