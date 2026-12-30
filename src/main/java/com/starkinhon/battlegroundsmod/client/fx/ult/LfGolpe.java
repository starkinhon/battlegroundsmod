// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.cl;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.eo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.List;

import org.joml.Matrix4d;
import org.joml.Vector3d;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.LfPecas.It;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

// One of Luffy's moves before the Gear 5 going on (LuffyPele). The page's own scene: his feet at the start, +z where he
// aims, his right arm on -x, Zt = how far the target is; s = seconds since the key, B = when it lands.
//
// The aim can go up or down and the target can move before it lands, so the scene is not rebuilt: its frame leans about his
// chest and stretches along z until the page's point of impact sits on the real target, and stays put after the last blow.
// What stands on the ground (dust) has a frame of its own, level, at the ground that is really there.
abstract class LfGolpe {
    static final V3 Z = v(0, 0, 1);
    static final double PEITO = 1.35;

    final LfPecas P = new LfPecas();
    final int dono;
    final double t0, Zt;
    // where the page's blow lands
    final V3 alvo;
    final Sorte r;
    // what decides the frame: when the last blow lands, how the scene ends at the least
    final double B, fim;
    Vec3 origem;
    double yaw;
    private double sobe, estica = 1;
    private double[][] treme = {};
    private double antes = -9;
    // this frame: his shoulders in the scene, which arms the scene draws itself
    final V3[] ombros = {v(-.36, PEITO, 0), v(.36, PEITO, 0)};
    boolean semDireito, semEsquerdo;
    // the light on the place
    V3 luzEm;
    double luz, alcance;
    float[] cor = {1, .93f, .80f};
    final G5Pecas.Pele pele;
    // his feet right now; another move of his has begun; LuffyFx already moved this frame
    Vec3 pes;
    boolean solto, visto;
    // what his body does: how far up it is drawn, gone, how far through the flip (-1 = not), how much of a balloon he is
    double pulo, giro = -1, incha;
    boolean some;
    // in his own eyes: what is nearer than this thins out (the giant fists need more room)
    float perto = 1.6f;
    // how much the move has darkened the sky
    double escuro;

    // it has a sky of its own (AtoTarde), which takes the light on the place too
    boolean ceu;

    // level: the scene goes along the ground to the target's feet (a blow from above), which slopes up or down
    // to where the target really is
    final boolean plano;
    private double ladeira;

    LfGolpe(LuffyPele.Pedido p, int semente, double B, double fim) {
        this(p, semente, B, fim, false);
    }

    LfGolpe(LuffyPele.Pedido p, int semente, double B, double fim, boolean plano) {
        this.plano = plano;
        dono = p.dono();
        pele = p.pele();
        t0 = p.t0();
        origem = p.pes();
        this.B = B;
        this.fim = fim;
        Vec3 d = p.alvo().subtract(origem.add(0, PEITO, 0));
        Zt = plano ? Math.max(2, Math.hypot(p.base().x - origem.x, p.base().z - origem.z)) : Math.max(2.4, Math.sqrt(Math.max(0, d.lengthSqr() - .09)) + .28);
        alvo = plano ? v(0, 1.05, Zt) : v(0, 1.05, Zt - .28);
        r = new Sorte(semente);
        yaw = Math.atan2(d.x, d.z);
        mira(p.alvo(), p.base());
    }

    abstract void arma();

    abstract void anda(double s);

    // The light camera, where the move has one, on top of his Gear's.
    void camera(Lente c, double s) {
    }

    // What its sky does (only with ceu).
    void ceu(AtoTarde a, double s) {
    }

    static void soma(Lente c, double d, double lado, double alto, double fov) {
        c.d += (float) d;
        c.lado += (float) lado;
        c.alto += (float) alto;
        c.fov += (float) fov;
    }

    // seconds of the shakes: when, how strong, how fast it settles
    void treme(double[]... quais) {
        treme = quais;
    }

    // Turns the frame so that the page's point of impact is at p (level: so that its target stands at base).
    void mira(Vec3 p, Vec3 base) {
        if (plano) {
            double x = base.x - origem.x, z = base.z - origem.z, h = Math.hypot(x, z);
            if (h > .3) {
                yaw = Math.atan2(x, z);
                estica = cl(h / Zt, .35, 2.2);
            }
            ladeira = cl((base.y - origem.y) / Zt, -2, 2);
            return;
        }
        Vec3 d = p.subtract(origem.add(0, PEITO, 0));
        double h = Math.hypot(d.x, d.z), L = d.length();
        if (L < .3) {
            return;
        }
        if (h > .3) {
            yaw = Math.atan2(d.x, d.z);
        }
        double y = alvo.y - PEITO, z = alvo.z;
        estica = cl(Math.sqrt(Math.max(.04, L * L - y * y)) / z, .35, 2.2);
        sobe = Math.atan2(d.y, h) - Math.atan2(y, z * estica);
    }

    // A move that is only about himself: no slope, no stretch.
    void nivela() {
        ladeira = 0;
        estica = 1;
    }

    // the scene to the world, less the origin
    Matrix4d ar() {
        if (plano) {
            return new Matrix4d().rotateY(yaw).mul(new Matrix4d().m21(ladeira)).scale(1, 1, estica);
        }
        return new Matrix4d().rotateY(yaw).translate(0, PEITO, 0).rotateX(-sobe).scale(1, 1, estica).translate(0, -PEITO, 0);
    }

    Matrix4d chao() {
        return new Matrix4d().rotateY(yaw).scale(1, 1, estica * Math.max(.2, Math.cos(sobe)));
    }

    Vec3 fora(V3 p) {
        return fora(ar(), p);
    }

    Vec3 fora(Matrix4d m, V3 p) {
        Vector3d q = m.transformPosition(new Vector3d(p.x, p.y, p.z));
        return origem.add(q.x, q.y, q.z);
    }

    V3 dentro(Vec3 p) {
        return dentro(ar(), p);
    }

    V3 dentro(Matrix4d m, Vec3 p) {
        Vector3d q = m.invert(new Matrix4d()).transformPosition(new Vector3d(p.x - origem.x, p.y - origem.y, p.z - origem.z));
        return v(q.x, q.y, q.z);
    }

    // Puts what stands on the ground at the ground that is there; what has none under it doesn't show.
    List<It> assenta(List<It> l) {
        Matrix4d m = chao();
        double ultimo = 0;
        Vec3 onde = null;
        for (It i : l) {
            Vec3 p = fora(m, v(i.p.x, 0, i.p.z));
            if (onde == null || p.distanceToSqr(onde) > 1) {
                double y = Tinta.piso(p, 1.6, 4);
                ultimo = y < -998 ? Double.NaN : y - origem.y;
                onde = p;
            }
            if (Double.isNaN(ultimo)) {
                i.R = 0;
            } else {
                i.p.y += ultimo;
                i.piso = i.piso < -90 ? i.piso : i.piso + ultimo;
            }
        }
        return l;
    }

    V3 ombro(int lado) {
        return ombros[lado < 0 ? 0 : 1].clone();
    }

    void tira(boolean direito, boolean esquerdo) {
        semDireito |= direito;
        semEsquerdo |= esquerdo;
    }

    void ilumina(V3 p, double f, double longe) {
        luzEm = p;
        luz = f * .5;
        alcance = longe;
    }

    // the moment passed between the last frame and this one
    boolean em(double q, double s) {
        return antes < q && s >= q && s < q + .4;
    }

    private static boolean perto(Vec3 p, double d) {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p) < d * d;
    }

    // a breath of light over the screen
    void clarao(V3 p, float[] c, double f, int vida) {
        Vec3 q = fora(p);
        if (perto(q, 48)) {
            ScreenFx.flash((int) (Math.min(1, c[0]) * 255) << 16 | (int) (Math.min(1, c[1]) * 255) << 8 | (int) (Math.min(1, c[2]) * 255), (float) f, vida);
        }
    }

    void borra(V3 p, double f, int vida) {
        Vec3 q = fora(p);
        if (perto(q, 60)) {
            ScreenFx.radialBlur(q, (float) f, vida);
        }
    }

    // the air bent by a blow: q seconds after it, for dura seconds
    void dobra(V3 p, double raio, double forca, double q, double dura) {
        if (q > 0 && q < dura) {
            Tinta.dobra(fora(p), raio, forca * (1 - q / dura), 2, eo(q / dura, 2) * .95);
        }
    }

    // a ring of dust round p, on the ground
    void poeira(V3 p, double dura, double abre, double E) {
        if (!LfPecas.media()) {
            Tinta.anel(fora(chao(), v(p.x, 0, p.z)).add(0, .5, 0), dura, abre, E);
        }
    }

    void quadro(double s) {
        semDireito = semEsquerdo = false;
        luz = 0;
        for (double[] q : treme) {
            if (em(q[0], s)) {
                Tinta.treme(fora(alvo), q[1], q[2]);
            }
        }
        P.em(s);
        anda(s);
        if (solto) {
            P.pecas.forEach(p -> p.visible &= p instanceof LfPecas.Leva);
        }
        antes = s;
    }

    // the snap of a rubber band: it comes in fast, goes past and settles
    static double volta(double q) {
        return q <= 0 ? 1 : Math.max(0, 1 - 1.06 * eo(q / .45, 2.2) + .06 * su(q / .45));
    }
}
