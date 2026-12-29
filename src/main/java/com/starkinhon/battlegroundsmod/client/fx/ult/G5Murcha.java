// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.INOUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.K;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.OUT;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.parado;
import static com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.rumo;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.mx;
import static com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3.v;

import java.util.List;

import com.starkinhon.battlegroundsmod.client.fx.ult.G5Boneco.Chave;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Carta;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Fitas;
import com.starkinhon.battlegroundsmod.client.fx.ult.G5Pecas.Nuvem;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltAto.Lente;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.Subida;
import com.starkinhon.battlegroundsmod.power.powers.luffy.g5.V3;

import net.minecraft.world.phys.Vec3;

// The Giant's time is up (the end of golpes/gigante.js): he goes round like a balloon let go and lands sitting, his own size.
final class G5Murcha extends G5Golpe {
    private static final double CAI = Subida.VOA, FIM = CAI + Subida.SENTA;
    private static final List<Chave> POSE = G5Boneco.fill(parado(-1),
            K(tq(0) + 2).hip(0, 12, 0).fr(-4, 6, -8).fl(4, 8, -7).lean(50).R(-1, .4, .2).L(1, .2, -.2).hp(20).ease(OUT),
            K(tq(0) + 14).hip(0, 12, 0).fr(-4, 8, -7).fl(4, 6, -8).lean(40).R(-1, -.1, .4).L(1, .5, .2).hp(10).ease(INOUT),
            K(tq(CAI) - 1).hip(0, 12, 0).fr(-4, 6, -8).fl(4, 8, -7).lean(60).R(-1, .3, .2).L(1, .1, .2).hp(0).ease(INOUT),
            K(tq(CAI) + 2).hip(0, 2.6, -2).fr(-3.8, 0, 9).fl(3.8, 0, 9.6).lean(22).R(-.35, -.9, .3).L(.35, -.9, .3).hp(-30).ease(OUT),
            K(tq(CAI) + 12).hip(0, 3, -2).fr(-3.8, 0, 9).fl(3.8, 0, 9.6).lean(12).R(-.35, -.9, .3).L(.35, -.9, .3).hp(-14).ease(INOUT),
            new Tomba(tq(FIM)).hip(0, 2.6, -2).fr(-3.8, 0, 9).fl(3.8, 0, 9.6).lean(24).ease(INOUT));

    private final double teto;
    private final Fitas fi = P.new Fitas();
    private final Nuvem[] puf = new Nuvem[9];
    private final Carta poof = P.palavra(G5Pecas.POOF);

    G5Murcha(int dono, Vec3 pes, Vec3 dir, double teto, double now) {
        super(dono, -1, pes, dir, 0, now);
        this.teto = teto;
        for (int i = 0; i < 9; i++) {
            puf[i] = P.new Nuvem(20.3 + i * 1.7);
        }
    }

    private static double tq(double t) {
        return t * 20;
    }

    private V3 voo(double u) {
        return Subida.voo(u, teto);
    }

    @Override
    void quadro(double t) {
        fi.zera();
        luffy.pose(POSE, tq(t));
        double k = Subida.tam(t, 0, CAI);
        if (t < CAI) {
            double u = Subida.anda(t);
            V3 p = voo(u), d = voo(u + .01).sub(voo(Math.max(0, u - .01)));
            luffy.scale.set(k, k, k);
            luffy.pos.copy(p);
            // turns about his middle, his back to where he goes
            luffy.q.set(rumo(d.vezes(-1))).rotateZ(t * 9);
            V3 m = v(0, .95 * k, 0);
            luffy.pos.add(m.clone().sub(m.clone().gira(luffy.q)));
            luffy.pos.y = Math.max(0, luffy.pos.y);
            V3 a = p.clone().add(0, k, 0);
            for (int i = 1; i <= 16; i++) {
                V3 b = voo(Math.max(0, u - i * .014)).add(0, k, 0);
                fi.trecho(b, a, .25 * k * (1 - i / 17.0), .25 * k * (1 - (i - 1) / 17.0), .7, .7, G5Pecas.BRANCO, true);
                a = b;
            }
        } else {
            luffy.poe(0, 0, 0, 0);
            luffy.amassa(1 - .3 * Math.exp(-(t - CAI) * 8) * Math.cos((t - CAI) * 28));
        }
        // in his own eyes each puff is let go behind him, never in his face
        boolean meu = G5Cena.nosOlhos(dono);
        for (int i = 0; i < 9; i++) {
            double t0 = .06 + i * .15, sai = meu ? t0 + .2 : t0;
            G5Ceu.fuma(puf[i], voo(Subida.anda(t0)).add(0, meu ? 0 : 2.2, 0), t - sai, mx(2.0, .6, i / 8.0) * (meu ? .5 : 1), .9, .45);
        }
        poof.pula(t, .6, v(-5, 9, 2), 4, .1);
        fi.manda();
    }

    @Override
    boolean haki() {
        return false;
    }

    @Override
    double fim() {
        return FIM;
    }

    @Override
    double livre() {
        return CAI + 1;
    }

    @Override
    V3 leva(double tk) {
        return v(0, 0, 0);
    }

    @Override
    void camera(Lente c, double t) {
        // stays back while he flies about
        double k = 1 - com.starkinhon.battlegroundsmod.power.powers.luffy.g5.G5Conta.su((t - CAI + .5) / .5);
        c.d = (float) (4 + 5 * k);
        c.alto = (float) (.15 + 1.5 * k);
    }
}
