// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Fita;
import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Graos;
import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Lencol;
import com.starkinhon.battlegroundsmod.client.fx.ult.GaaraPecas.Pele;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Gaara (forja/gaara-remake/site/golpes, approved whole 2026-12-31). His sand already comes from the server
// tick by tick (SubNet.GA_*): each stream is an act of its own, born with its first word and gone a while after its last, so there is
// no moment to announce. It asks nothing of the scene (quieto) and is drawn straight on the game's picture: the dust rings of the page are
// loose puffs here, since a ring of volume alone would bring the whole scene with it.
abstract class AtoGaara extends AtoNaruto {
    // the page's unit
    static final float PU = .9f;
    private static final float[] LUZ = {1, .8f, .5f};

    final int fluxo, id;
    final Graos gr = new Graos();
    final Poeira po;
    final Lencol le;
    private final List<Pele> duras = new ArrayList<>(), veus = new ArrayList<>();
    // what the server said last and the time before, and when
    private Vec3 pos0, pos1, dir0, dir1;
    private float a0, a1, b0, b1;
    private double veio;
    // between the two, now
    Vec3 pos, dir;
    float a, b, c;
    // how long since it ended (< 0: it goes on), and whether it was already on its way when it was first seen
    private double cala = -1;
    float acaba = -1;
    float lugar;

    AtoGaara(int fluxo, int id, int dono, Vec3 pos, Vec3 rumo, int na, float al, double agora) {
        super(1000 + fluxo, dono, pos, rumo, id * 31 + fluxo, agora, LUZ);
        this.fluxo = fluxo;
        this.id = id;
        le = new Lencol(na);
        lote(le.folha);
        lote(le.veu);
        lote(gr.l);
        po = poeira(fluxo == SubNet.GA_WAVE ? new Poeira(fluxo % 7, 36, 24) : new Poeira(fluxo % 7));
        po.l.u.set("uCl", .95f, .80f, .55f).set("uEs", .60f, .43f, .25f).set("uAl", al);
        lugar = luzDo(pe);
    }

    static AtoGaara novo(int fluxo, int id, Vec3 pos, Vec3 dir, float a, float b, float c, double agora) {
        return switch (fluxo) {
            case SubNet.GA_HAND -> new AtoMao(id, pos, a, -c - 1, agora);
            case SubNet.GA_COFFIN -> new AtoCaixao(id, pos, dir, a, agora);
            case SubNet.GA_STREAM -> dir.lengthSqr() < .1 ? null : new AtoCorre(id, pos, dir, a, c < .34f, agora);
            case SubNet.GA_PLAT -> new AtoPlataforma(id, pos, a, agora);
            case SubNet.GA_QUICK -> new AtoMovedica(id, pos, (float) dir.x, a, agora);
            case SubNet.GA_WAVE -> new AtoFuneral(id, pos, (float) dir.x * PU, a, (float) dir.z, agora);
            case SubNet.SAND_WALL -> new AtoEscudo(id, pos, dir, agora);
            default -> null;
        };
    }

    // Does this word belong to it?
    boolean ouve(int fluxo, int id, Vec3 dir) {
        return this.fluxo == fluxo && this.id == id && acaba < 0;
    }

    void recebe(Vec3 pos, Vec3 dir, float a, float b, float c) {
        double agora = ScreenFx.now() / 20.0;
        boolean fim = c == 1;
        boolean primeiro = pos1 == null;
        pos0 = primeiro ? pos : pos1;
        dir0 = primeiro ? dir : dir1;
        a0 = primeiro ? a : a1;
        b0 = primeiro ? b : b1;
        pos1 = pos;
        dir1 = dir;
        a1 = a;
        b1 = b;
        this.c = c;
        veio = agora;
        cala = agora;
        if (primeiro) {
            this.pos = pos;
            this.dir = dir;
            this.a = a;
            this.b = b;
        }
        if (fim && acaba < 0) {
            termina();
            acaba = t;
            ultima(dir, a, b);
        }
    }

    // The end keeps what was there and lets each move take it away its own way.
    private void termina() {
        pos0 = pos1 = pos;
        dir0 = dir1 = dir;
        a0 = a1 = a;
        b0 = b1 = b;
    }

    // Its last word.
    void ultima(Vec3 dir, float a, float b) {
    }

    // This frame, with pos, dir, a and b where they are now.
    abstract void anda();

    // How long it stays after it ends.
    float resta() {
        return 2;
    }

    // ---------- tools ----------

    Pele dura(Pele p) {
        duras.add(p);
        return p;
    }

    Pele veu(Pele p) {
        veus.add(p);
        return p;
    }

    Fita fita(float larg, float fluxo, float chato, float al) {
        Fita f = new Fita(larg, fluxo, chato, al);
        veu(f.p);
        return f;
    }

    static float e3(float k) {
        return 1 - (float) Math.pow(1 - cl(k, 0, 1), 3);
    }

    static float cos(double x) {
        return (float) Math.cos(x);
    }

    static Vector3f v3(double x, double y, double z) {
        return FreezaPecas.v3(x, y, z);
    }

    float tam() {
        return GaaraPecas.tam(r);
    }

    // The ground a grain that leaves p like this comes down on.
    float piso(Vector3f p, Vector3f v, float senao) {
        float w = Math.max(.2f, (v.y + (float) Math.sqrt(Math.max(0, v.y * v.y + 28 * Math.max(0, p.y - senao)))) / 14), f = (1 - exp(-w * 1.3f)) / 1.3f;
        return chao(p.x + v.x * f, p.z + v.z * f, senao, 3) + .02f;
    }

    void grao(Vector3f p, Vector3f v, float em, float dura, float s, float peso, float senao) {
        gr.um(t, p, v, em, dura, s, peso, piso(p, v, senao));
    }

    // A few at a time, however many frames there are: so many a second.
    int tantos(float porSegundo) {
        return agora(r, porSegundo);
    }

    // The one standing in it, near this place.
    LivingEntity preso(Vector3f p, float raio, LivingEntity antes) {
        ClientLevel level = Minecraft.getInstance().level;
        Vec3 c = mundo(p);
        if (antes != null && antes.isAlive() && antes.distanceToSqr(c) < (raio + 1) * (raio + 1) || level == null) {
            return antes;
        }
        LivingEntity perto = null;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(c, c).inflate(raio, 2, raio), Entity::isAlive)) {
            if (!e.isSpectator() && (perto == null || e.distanceToSqr(c) < perto.distanceToSqr(c))) {
                perto = e;
            }
        }
        return perto;
    }

    // How thin the sand squeezes this body (1 = as it is).
    float aperta(Entity e) {
        return 1;
    }

    // ---------- what the engine asks ----------

    @Override
    void quadro(double agora) {
        double q = ScreenFx.now() / 20.0 + UltCena.parcial() / 20.0;
        float k = cl((float) (q - veio) * 20, 0, 1);
        pos = pos0.lerp(pos1, k);
        dir = dir0.lerp(dir1, k);
        a = mx(a0, a1, k);
        b = mx(b0, b1, k);
        if (acaba < 0 && continua() && q - cala > .6) {
            // the server went quiet (he left, the world changed): it ends by itself
            termina();
            acaba = t;
            ultima(dir, a, b);
        }
        v.set("uBola", pe.x, pe.y, pe.z).set("uLuz", 0).set("uLuz2", 0);
        float l = lugarLuz();
        lugar += (l - lugar) * Math.min(1, dt * 5);
        v.set("uLm", lugar);
        po.l.u.set("uCl", .95f * lugar, .80f * lugar, .55f * lugar).set("uEs", .60f * lugar, .43f * lugar, .25f * lugar);
        anda();
    }

    // Does the server keep talking about it while it lasts?
    boolean continua() {
        return true;
    }

    // How lit the place is by its lamps and its open sky; the hour of the day is the sand's own business.
    private float lugarLuz() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return 1;
        }
        BlockPos p = BlockPos.containing(centro().add(0, 1.2, 0));
        return .3f + .7f * Math.max(level.getBrightness(LightLayer.SKY, p), level.getBrightness(LightLayer.BLOCK, p)) / 15f;
    }

    @Override
    final void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    @Override
    boolean guarda(int kind, int id) {
        // (the sculpted hand itself is still NrFx's to draw)
        return fluxo == kind && kind != SubNet.GA_HAND && this.id == id;
    }

    @Override
    boolean quieto() {
        return true;
    }

    @Override
    float peso() {
        return 1;
    }

    @Override
    float fim() {
        return acaba < 0 ? 1.0e6f : acaba + resta();
    }

    @Override
    void malhas() {
        for (Pele p : duras) {
            p.desenha(this);
        }
        soltos(le.folha, gr.l);
    }

    @Override
    void frente() {
        for (Pele p : veus) {
            p.desenha(this);
        }
        soltos(le.veu);
        po();
    }
}
