// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.FreezaPecas.Lote;
import com.starkinhon.battlegroundsmod.client.fx.ult.GokuPecas.Poeira;
import com.starkinhon.battlegroundsmod.client.fx.ult.ShikaPecas.Bombas;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.ShikaNet;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

// Paper bombs (C and Shift + C): every kunai of his, flying and planted, with the paper loose in the wind; a wire between the ones
// that go off together, and the ember that runs along it from one to the next. They stay as long as he lives, so this act does too.
final class AtoPapeis extends AtoShika {
    // two of them this near go off together (Shikamaru.CHAIN)
    private static final float CADEIA = 4.6f;

    private static final class Papel {
        int id;
        // where it lands, which way it is stuck, which way it came, from where
        final Vector3f ate = new Vector3f(), dir = new Vector3f(), vem = new Vector3f(), de = new Vector3f();
        float t0, voo, face, acende = -1, bum = 1.0e9f, foi = -1, visto, luz, raio, giro;
        boolean caiu;
    }

    private final List<Papel> papeis = new ArrayList<>();
    private final Bombas bombas = new Bombas();
    private final Lote selo = lote(ShikaPecas.selos()), fio = lote(ShikaPecas.fios()), pio = lote(ShikaPecas.gotas(ShikaPecas.FOGO));
    private final Poeira poeira = poeira(2);
    private float vazio;

    AtoPapeis(int dono, Vec3 pos, Vec3 dir, float id, float voo, double agora) {
        super(ShikaNet.PAPEIS, dono, pos, dir, 37, agora);
        fase(2, pos, dir, id, voo);
    }

    @Override
    boolean junta() {
        return true;
    }

    private Papel de(int id) {
        for (Papel p : papeis) {
            if (p.id == id && p.foi < 0) {
                return p;
            }
        }
        return null;
    }

    boolean tem(int id, Vec3 pos) {
        for (Papel p : papeis) {
            if (p.id == id && mundo(p.ate).distanceToSqr(pos) < 1) {
                return true;
            }
        }
        return false;
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float c) {
        Papel p = de((int) b);
        if (fase == 2) {
            if (p == null) {
                poe(pos, dir, (int) b, c / 20);
            } else {
                p.visto = t;
            }
        } else if (p != null && fase == 3) {
            p.acende = t;
            p.bum = t + (c + 1) / 20;
            float dura = p.bum - t;
            for (int i = 0; i < 10; i++) {
                double a = r.d() * 6.283;
                ShikaPecas.gota(pio, r, t, gira2(p, 0, .2 + .05 * i, -.12).add(p.ate), NarutoPecas.v3(Math.cos(a) * (.8 + 1.6 * r.d()), 1 + 2.4 * r.d(), Math.sin(a) * (.8 + 1.6 * r.d())), t + dura * i / 10, .16f + .2f * r.f(), .010f + .014f * r.f(), 9);
            }
        } else if (p != null && fase == 4) {
            p.foi = t;
            p.bum = Math.min(p.bum, t);
        }
    }

    // The page's axes, with the way it was thrown for +z.
    private static Vector3f gira2(Papel p, double x, double y, double z) {
        float l = (float) Math.hypot(p.vem.x, p.vem.z);
        return l < .01f ? NarutoPecas.v3(x, y, z) : GokuPecas.vira(x, y, z, p.vem.x / l, p.vem.z / l);
    }

    private void poe(Vec3 pos, Vec3 dir, int id, float voo) {
        Papel p = new Papel();
        p.id = id;
        p.visto = p.t0 = t;
        p.ate.set(rel(pos));
        double i = id % 997;
        if (dir.lengthSqr() > .01) {
            p.voo = Math.max(.05f, voo);
            p.de.set(rel(pos.add(dir)));
            p.vem.set(p.ate).sub(p.de).normalize();
        } else {
            // it was here before whoever looks came
            p.t0 = t - 9;
            p.voo = .3f;
            p.vem.set(sin(i), -.4f, cos(i)).normalize();
            p.de.set(p.ate).sub(new Vector3f(p.vem).mul(8));
            p.caiu = true;
        }
        p.dir.set(gira2(p, .8 * (ha(i * 7.7 + 1) - .5) * .5 + .3 * (ha(i * 7.7 + 2) - .5), -1, .55 + .2 * (ha(i * 7.7 + 3) - .5))).normalize();
        p.face = (float) (Math.atan2(-p.vem.x, -p.vem.z) + (ha(i * 7.7 + 4) - .5) * 1.1);
        p.raio = 1.5f + .35f * ha(i);
        p.giro = p.face + ha(i * 2.1) * 2;
        papeis.add(p);
    }

    // the ring at the end of its handle
    private static Vector3f argola(Papel p) {
        return new Vector3f(p.dir).mul(-.74f).add(p.ate.x, p.ate.y - .16f, p.ate.z);
    }

    @Override
    void passa(double agora) {
        super.passa(agora);
        // (told every 2 s that it is still there)
        papeis.removeIf(p -> p.foi >= 0 && t > p.foi + 1.2f || t > p.visto + 6);
        if (!papeis.isEmpty()) {
            vazio = t;
        }
    }

    @Override
    float fim() {
        return vazio + .6f;
    }

    @Override
    float peso() {
        return 1;
    }

    // the nearest one speaks for all of them
    @Override
    Vec3 centro() {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), m = super.centro();
        double d = 1.0e12;
        for (Papel p : papeis) {
            Vec3 q = mundo(p.ate);
            if (q.distanceToSqr(cam) < d) {
                d = q.distanceToSqr(cam);
                m = q;
            }
        }
        return m;
    }

    private Papel aceso() {
        Papel m = null;
        for (Papel p : papeis) {
            m = p.acende >= 0 && p.foi < 0 && (m == null || p.bum < m.bum) ? p : m;
        }
        return m;
    }

    @Override
    boolean quieto() {
        return aceso() == null;
    }

    @Override
    void quadro(double agora) {
        Papel p = aceso();
        if (p == null) {
            super.quadro(agora);
        } else {
            luz(new Vector3f(p.ate).add(0, .7f, 0), .3f, 3.6f, .7f * su((t - p.acende) / .1f));
        }
        for (Papel q : papeis) {
            if (!q.caiu && t >= q.t0 + q.voo) {
                q.caiu = true;
                poeira.leva(r, t, n(4), q.ate, t, .05f, .1f, false, 1.4f, 1.4f, .5f, .07f, -1, 0, .05f);
            }
        }
    }

    @Override
    void malhas() {
        bombas.zera();
        fio.zera();
        selo.zera();
        for (Papel p : papeis) {
            if (p.foi < 0) {
                um(p);
            }
        }
        for (int i = 0; i < papeis.size(); i++) {
            for (int j = i + 1; j < papeis.size(); j++) {
                liga(papeis.get(i), papeis.get(j));
            }
        }
        bombas.desenha(this, t);
        fio.desenha(this, t);
        pio.desenha(this, t);
        selo.desenha(this, t);
    }

    private void um(Papel p) {
        float k = (t - p.t0) / p.voo, sem = ha(p.id % 997 * 1.7 + 2);
        p.luz = luzDo(new Vector3f(p.ate).add(0, .6f, 0));
        if (k < 1) {
            Vector3f o = new Vector3f(p.de).lerp(p.ate, k), d = new Vector3f(p.ate).sub(p.de);
            o.y += .54f * sin(k * Math.PI);
            d.y += .54f * Math.PI * cos(k * Math.PI);
            d.normalize();
            bombas.mais(t, new Vector3f(d).mul(.3f).add(o), d, new Vector3f(d).negate().add(0, -.12f, 0).normalize(), p.face, 1, 0, sem, 0, 1.4f, p.luz);
            return;
        }
        float w = (k - 1) * p.voo, f = su(w / .22f), tr = .16f * exp(-w * 14) * sin(w * 90), ac = p.acende < 0 ? 0 : cl((t - p.acende) / (p.bum - p.acende), 0, 1);
        double i = p.id % 997;
        Vector3f d = new Vector3f(p.dir).add(tr, 0, tr * .6f).normalize(), cai = new Vector3f(p.vem).negate().lerp(gira2(p, .16 * (ha(i * 3.3) - .5), -1, -.55).normalize(), f).normalize();
        bombas.mais(t, new Vector3f(p.ate).sub(0, .16f, 0), d, cai, p.face, 1, .92f * ac, sem, ac > 0 ? .5f + .5f * ac : .16f + .14f * sin(t * 4 + i), .35f + .9f * exp(-w * 4), p.luz);
        if (ac > 0) {
            ShikaPecas.selo(selo, t, p.ate, p.raio, p.giro, su(ac * 3), eo(ac * 1.1f, 2));
        }
    }

    private void liga(Papel a, Papel b) {
        float n = Math.max(a.t0 + a.voo, b.t0 + b.voo) + .06f;
        if (t < n || a.ate.distance(b.ate) >= CADEIA || a.foi >= 0 && b.foi >= 0) {
            return;
        }
        Papel x = b.bum < a.bum ? b : a, y = x == a ? b : a;
        float brasa = 0;
        if (x.foi >= 0) {
            // the other one is not going off: the wire just drops
            if (y.acende < 0) {
                return;
            }
            brasa = cl((t - x.foi) / Math.max(y.bum - x.foi, .01f), 0, 1) + .002f;
        }
        ShikaPecas.fio(fio, t, argola(x), argola(y), brasa, eo((t - n) / .16f, 3));
    }

    @Override
    void frente() {
        po();
    }

    @Override
    void livra() {
        super.livra();
        bombas.livra();
    }
}
