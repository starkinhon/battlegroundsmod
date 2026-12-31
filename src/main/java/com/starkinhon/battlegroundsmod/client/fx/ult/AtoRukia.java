// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.KamePecas.Espaco;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Espada;
import com.starkinhon.battlegroundsmod.client.fx.ult.RukiaPecas.Geada;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

// A move of the SubAlma Rukia (forja/rukia-remake/site/golpes/rukia.js, approved whole 2026-12-31). The sky is never touched. The
// server's own effects (SubNet.BL_*) already say each moment, so there are no numbers of its own on the network. Each act draws in
// the page's space (e) with the page's numbers.
abstract class AtoRukia extends AtoShika {
    static final float[] AZUL = {.45f, .80f, 1.15f}, OURO = {1, .80f, .28f}, FOGO = {.30f, .62f, 1.25f};

    final Espaco e = new Espaco();
    final Geada geada = new Geada();
    final Espada espada = new Espada();
    // ice of the attack, snow and frozen air
    final Lote cs, ns, bs;
    private final String pose;

    AtoRukia(int dono, Vec3 pos, Vec3 dir, String pose, int semente, double agora, Lote cs, Lote ns, Lote bs) {
        super(-1, dono, pos, dir, semente, agora);
        this.pose = pose;
        this.cs = lote(cs);
        this.ns = lote(ns);
        this.bs = lote(bs);
        cor(AZUL);
        bloom = .24f;
        e.poe(pe, rx, rz);
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
    }

    @Override
    boolean quieto() {
        return false;
    }

    // ---------- tools ----------

    static float tk(float n) {
        return INI + n * .05f;
    }

    static float eo(float x) {
        return eo(x, 3);
    }

    static float c1(float x) {
        return cl(x, 0, 1);
    }

    static float pow(double x, double p) {
        return (float) Math.pow(x, p);
    }

    static Vector3f v(double x, double y, double z) {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    static Vector3f mais(Vector3f p, Vector3f d, double s) {
        return new Vector3f(d).mul((float) s).add(p);
    }

    // How it dies once t passes that moment.
    static float cauda(float t, float quando, float forca, float morre) {
        return t > quando ? forca * exp(-(t - quando) * morre) : 0;
    }

    // Did this moment just come?
    boolean passou(float quando) {
        return t >= quando && t - dt < quando;
    }

    void treme(Vector3f p, float k, float solta) {
        Tinta.treme(mundo(e.fora(p.x, p.y, p.z)), k, solta);
    }

    void luzEm(Vector3f p, float quanto, float alcance) {
        luz(e.fora(p.x, p.y, p.z), .3f, alcance, quanto);
    }

    // The height of the ground at a point of the page: it walks there from the middle, a block at a time.
    float solo(float x, float z) {
        int n = Math.max(1, (int) Math.ceil(Math.hypot(x, z)));
        float h = 0;
        for (int i = 1; i <= n; i++) {
            h = degrau(x * i / n, z * i / n, h);
        }
        return h;
    }

    float degrau(float x, float z, float de) {
        Vector3f w = e.fora(x, de, z);
        float h = (float) (ShikaPecas.piso(ancora.x + w.x, ancora.y + w.y + 1, ancora.z + w.z) - ancora.y - w.y) + de;
        return Math.abs(h - de) > 3 ? de : h;
    }

    // ---------- loose pieces ----------

    // ice: g its size, e how long it is
    void caco(Lote l, Vector3f p, Vector3f v, float t, double dura, double g, double e) {
        float h = solo(p.x, p.z);
        l.mais(this.t, t, (float) dura, p.x, p.y + h, p.z, KamePecas.ha(l.quantos() * 1.73 + 5), v.x, v.y, v.z, t, (float) g, h, (float) dura, (float) e);
    }

    // snow: s how much the wind takes it
    void floco(Lote l, Vector3f p, Vector3f v, float t, double dura, double g, double s) {
        float h = solo(p.x, p.z);
        l.mais(this.t, t, (float) dura, p.x, p.y + h, p.z, KamePecas.ha(l.quantos() * 2.17 + 5), v.x, v.y, v.z, t, (float) dura, (float) g, (float) s, h);
    }

    void rolo(Vector3f p, Vector3f v, float t, double dura, double g) {
        float h = solo(p.x, p.z);
        bs.mais(this.t, t, (float) dura, p.x, p.y + h, p.z, KamePecas.ha(bs.quantos() * 1.91 + 3), v.x, v.y, v.z, t, (float) dura, (float) g, h);
    }

    static Vector3f esfera(Sorte r) {
        return KamePecas.esfera(r);
    }

    // A handful thrown out of p along d (the page's punhado). e over 0: ice, else snow.
    void punhado(Lote l, int n, Vector3f p, Vector3f d, float t, double f, double ab, double g, double dura, double e) {
        for (int i = 0; i < n; i++) {
            Vector3f q = esfera(r), onde = mais(p, q, .1 * r.d()), vai = mais(d, q, ab).mul((float) (f * (.35 + .9 * r.d())));
            double du = dura * (.7 + .6 * r.d()), ga = g * (.5 + 1.1 * r.d() * r.d());
            if (e > 0) {
                caco(l, onde, vai, t, du, ga, e);
            } else {
                floco(l, onde, vai, t, du, ga, 1);
            }
        }
    }

    record Nuvem(double raio, double f, double g, double dura, double sobe, double y, double dy, double dt) {
        Nuvem(double raio, double f, double g, double dura) {
            this(raio, f, g, dura, .10, .12, .1, .05);
        }
    }

    void nuvem(int n, Vector3f p, float t, Nuvem o) {
        for (int i = 0; i < n; i++) {
            double a = (i + .7 * r.d()) / n * 6.283, q = o.raio * (.5 + .6 * r.d());
            rolo(v(p.x + Math.cos(a) * q, p.y + o.y + o.dy * r.d(), p.z + Math.sin(a) * q), v(Math.cos(a), o.sobe * (.4 + r.d()), Math.sin(a)).mul((float) (o.f * (.5 + .8 * r.d()))),
                    (float) (t + o.dt * r.d()), o.dura * (.7 + .6 * r.d()), o.g * (.6 + .8 * r.d()));
        }
    }

    // The glints that run to one point (her blade gathering the cold): p on the page
    void junta(Vector3f p, float t, int n) {
        for (int i = 0; i < n; i++) {
            double a = r.d() * 6.283, b = r.d() * Math.PI, q = .5 + .8 * r.d();
            Vector3f d = v(Math.cos(a) * Math.sin(b), Math.cos(b), Math.sin(a) * Math.sin(b));
            floco(ns, mais(p, d, q), new Vector3f(d).mul((float) (-q * 3.4)), (float) (t + .16 * r.d()), .26 + .16 * r.d(), .028 * (.6 + r.d()), .2);
        }
    }

    // ---------- frame ----------

    // How lit the place is, day and lamps together: her ice shines by the day, and a cave has none.
    float claridade(Vector3f p) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return 1;
        }
        BlockPos b = BlockPos.containing(ancora.x + p.x, ancora.y + p.y + 1.2, ancora.z + p.z);
        return Math.max(c1(level.getBrightness(LightLayer.SKY, b) / 12f) * UltCena.dia(level), .9f * c1(level.getBrightness(LightLayer.BLOCK, b) / 13f - .1f));
    }

    Vector3f claro() {
        return pe;
    }

    @Override
    final void malhas() {
        float dia = v.get("uDia"), aqui = claridade(claro());
        v.set("uDia", UltCena.coberto() ? dia : aqui);
        geada.desenha(this);
        pecas();
        v.set("uDia", dia);
    }

    abstract void pecas();

    // Everything loose, in the page's space: what is solid, then the frozen air over it.
    void desenha(Lote l) {
        if (l.vivo(t)) {
            e.olha(this, l.u);
            l.desenha(this, t);
        }
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(pose);
    }

    // Until then the attack can still be broken: nothing of it comes out.
    float solta() {
        return -1;
    }

    @Override
    void poseCortou(double agora) {
        if (t < solta() - .02f) {
            corta(agora);
        }
    }
}
