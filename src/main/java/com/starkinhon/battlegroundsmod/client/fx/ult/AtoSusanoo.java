// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.KakashiSusanoo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Fumo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Nucleo;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Sugados;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Veias;
import com.starkinhon.battlegroundsmod.client.fx.ult.KakashiPecas.Vortice;
import com.starkinhon.battlegroundsmod.power.powers.sub.SubNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiNet;
import com.starkinhon.battlegroundsmod.power.powers.sub.nr.KakashiRig;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

// The Perfect Susanoo (V): the giant is the approved model as it is (KakashiSusanoo); round it chakra climbs from the ground in flames.
// The two shurikens bend the air on their way and where they meet the whole place is one great Kamui, the ground torn out block by block
// and turning down into the void. At the end he twists into his own Kamui and comes out behind them, the Raikiri wound in a spiral.
final class AtoSusanoo extends AtoKakashi {
    private static final float ESC = KakashiRig.SUS_SCALE * KakashiRig.BLOCK, SEDE = KakashiRig.SEAT * ESC;

    private record Onde(Vector3f p, Vector3f d, float t) {
    }

    private final int[] sh;
    private final Nucleo mao = nucleo(new Nucleo()), golpe = nucleo(new Nucleo(.10f, .2f, 20)), olho = olho();
    private final Fumo terra = fumo(Fumo.terra(.6f)), sup = fumo(Fumo.terra(.4f));
    private final Cacos pedra, caco = cacos(new Cacos(80, 11, .8f, false, ESCURO));
    private final Vortice vor = new Vortice();
    private final List<Deque<Onde>> rastro = List.of(new ArrayDeque<>(), new ArrayDeque<>());
    private final Map<Integer, Float> sairam = new HashMap<>();
    private Sugados blocos;
    private float lanca = -1, bate = -1, apaga = -1, rk = -1, saiu = -1, fura = -1, volta = -1;
    private int alvo = -1, espiral = -9;
    private Vector3f c = new Vector3f(), eixo = new Vector3f(0, 0, 1), atras = new Vector3f(), meio = new Vector3f();
    private float piso;

    AtoSusanoo(int dono, Vec3 pos, Vec3 dir, int sh0, int sh1, double agora) {
        super("kk_chakra", KakashiNet.SUSANOO, dono, pos, dir, 9, agora);
        sh = new int[] {sh0, sh1};
        parte = 3;
        passos = 18;
        veias = new Veias(5000);
        pedra = cacos(new Cacos(110, 5, 0, false, new float[][] {{.55f, .47f, .37f}, {.45f, .38f, .30f}, {.62f, .55f, .44f}}));
        for (int i = 0, n = n(44); i < n; i++) {
            double a = i * 2.4 + r.d(), q = 3.6 + r.d(), k = 4 + 4 * r.d();
            Vector3f p = mais(pe, cos(a) * q, .1, sin(a) * q);
            float g = chao(p.x, p.z, pe.y, 2);
            p.y = g + .1f;
            terra.um(t, p, KakashiPecas.v3(cos(a) * k, .3 + .8 * r.d(), sin(a) * k), t + .55f + .9f * r.f() * r.f(), .9f + r.f(), .6f + .9f * r.f(), g + .03f);
        }
    }

    @Override
    boolean guarda(int kind, int id) {
        return switch (kind) {
            // (only its mist: the giant stays, KakashiSusanoo)
            case SubNet.KK_SUSANOO, SubNet.EYES -> id == dono;
            // the ids are taken one after the other: the shurikens, the vortex
            case SubNet.KK_VORTEX -> id == sh[1] + 1;
            case SubNet.KAMUI -> id == espiral || id == espiral + 1;
            case SubNet.CHIDORI -> id == espiral - 1;
            case SubNet.KK_SHARDS -> bate >= 0;
            case SubNet.PARALYZE -> fura >= 0 && id == alvo;
            default -> false;
        };
    }

    // ticks until the hole reaches this far
    private static double quando(double d) {
        double g = (d - 1.5) / 3.4;
        return g <= 0 ? 0 : g >= 1 ? 10 : 10 * (1 - Math.cbrt(1 - g));
    }

    @Override
    void fase(int fase, Vec3 pos, Vec3 dir, float b, float o) {
        switch (fase) {
            case 1 -> lanca = t;
            case 2 -> {
                bate = t;
                c = rel(pos);
                eixo = new Vector3f((float) dir.x, (float) dir.y, (float) dir.z);
                if (eixo.lengthSquared() < 1.0e-4f) {
                    eixo.set(0, 1, 0);
                }
                eixo.normalize().negate();
                piso = chao(c.x, c.z, c.y - 1.3f, 5);
                blocos = new Sugados(this, c, 4.9f, n(170), t, AtoSusanoo::quando);
                sup.suga(c);
                for (int i = 0, n = n(46); i < n; i++) {
                    double a = i * 2.4 + r.d(), q = 3 + 6 * r.d();
                    sup.um(t, KakashiPecas.v3(c.x + cos(a) * q, piso + .2 + 1.5 * r.d(), c.z + sin(a) * q), new Vector3f(), t + .05f + 1.5f * r.f(), .6f + .6f * r.f(), .5f + .8f * r.f(), piso - 4);
                }
                for (int i = 0, n = n(26); i < n; i++) {
                    double a = i * 2.4 + r.d(), q = 4.2 + r.d(), k = 3 + 5 * r.d();
                    terra.um(t, KakashiPecas.v3(c.x + cos(a) * q, piso + .2, c.z + sin(a) * q), KakashiPecas.v3(cos(a) * k, .6 + r.d(), sin(a) * k), t + 2.25f + .08f * r.f(), .8f + .9f * r.f(), .5f + .7f * r.f(), piso + .03f);
                }
            }
            case 3 -> {
                sairam.put((int) b, t);
                if (volta < 0) {
                    volta = t;
                }
            }
            case 4 -> apaga = t;
            case 5 -> {
                rk = t;
                alvo = (int) b;
                espiral = (int) o;
            }
            case 6 -> {
                saiu = t;
                atras = rel(pos);
            }
            case 7 -> {
                fura = t;
                meio = rel(pos);
                rumo(dir.x, dir.z);
                float g = chao(meio.x, meio.z, meio.y - 1, 3);
                for (int i = 0; i < n(14); i++) {
                    double a = i * 2.4;
                    terra.um(t, KakashiPecas.v3(meio.x + cos(a) * .5, g + .1, meio.z + sin(a) * .5), KakashiPecas.v3(cos(a) * 2 + rx * 1.5, .5 + r.d(), sin(a) * 2 + rz * 1.5), t + .03f * r.f(), .6f + .6f * r.f(), .3f + .4f * r.f(), g + .03f);
                }
            }
            default -> {
            }
        }
    }

    @Override
    float fim() {
        return apaga >= 0 ? apaga + 1.6f : fura >= 0 ? fura + 2.5f : rk >= 0 ? falou + 3 : bate >= 0 ? bate + 4.2f : lanca >= 0 ? lanca + 4 : INI + 4.6f;
    }

    private float raio(float q) {
        return q < 0 ? 0 : 5.2f * eo(q / 10, 3) * (1 - su((q - 38) / 10));
    }

    @Override
    void quadro(double agora) {
        veias.zera();
        boolean viv = !cortado();
        float a = (tc - INI) * 20, q = ticks(bate), rr = rk < 0 ? -1 : (t - rk) * 20, rf = ticks(fura), sk = (viv ? 1 : 1 - su(th * 20 / 16)) * (apaga >= 0 ? 1 - su((t - apaga) * 20 / 16) : 1), sobe = 1.15f * su((a - 11) / 32);
        if (rr > 26) {
            // the end is seen from near him
            KakashiSusanoo.devolveCamera(dono);
        }
        // ---- the chakra that climbs round the giant ----
        float fo = su((a - 9) / 10) * (rr < 0 ? 1 - .45f * su((a - 57) / 20) : 1 - su(rr / 20)) * sk, cr = su((a - 9) / 5) * (1 - su((a - 25) / 7)) * sk;
        volLiga = Math.max(fo, cr) > .02f && saiu < 0;
        if (volLiga) {
            float topo = cr > .02f ? sobe * 20 + 6 : 8;
            v.set("uCh", sobe * 16.5f * ESC * .95f, fo * .95f, cr, 0).set("uVS", pe.x, pe.y + topo / 2, pe.z, (float) Math.hypot(topo / 2, 5.6)).set("uPiso", pe.y);
        }
        // ---- the great Kamui ----
        float R = viv || bate >= 0 ? raio(q) : 0, kR = R / 5.2f, qs = q / 20;
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vector3f olha = rel(cam).sub(c);
        vor.em(c, new Vector3f(eixo).lerp(olha.lengthSquared() < .01f ? eixo : olha.normalize(), .6f).normalize(), R * 1.7f, Math.min(1, kR * 1.6f), qs * 5 + Math.max(qs, 0) * qs * 2);
        if (R > .05f) {
            dobra(c, 4 + R * 2, Math.min(1, kR * 1.2f), -qs * 7, -(.02 + .16 * su(q / 38)));
        }
        if (q > 44 && q < 60) {
            onda(c, 9, (q - 44) / 20, .8f);
        }
        // ---- the shurikens' way ----
        for (int i = 0; i < 2; i++) {
            Deque<Onde> l = rastro.get(i);
            int s = i == 0 ? 1 : -1;
            Vec3 p = lanca >= 0 && bate < 0 ? KakashiSusanoo.shuriken(sh[i], UltCena.parcial()) : null;
            if (p != null) {
                Vector3f x = rel(p), d = l.isEmpty() ? new Vector3f() : new Vector3f(x).sub(l.peekLast().p());
                if (l.isEmpty() || d.length() > .45f) {
                    l.addLast(new Onde(x, d.lengthSquared() > 1.0e-6f ? d.normalize() : new Vector3f(0, 0, 1), t));
                }
                dobra(x, 2.6f, .55f, t * 20, .05);
            }
            while (!l.isEmpty() && t - l.peekFirst().t() > .42f) {
                l.removeFirst();
            }
            float fa = 1 - su((q - 1) / 7);
            if (l.size() > 2 && fa > .01f) {
                List<Vector3f> pts = new ArrayList<>();
                Onde antes = null;
                // three points for each step of its way, so the turn is round
                for (Onde o : l) {
                    for (int k = 1; antes != null && k <= 3; k++) {
                        float u = k / 3f, g = mx(antes.t(), o.t(), u) * 30 * s;
                        Vector3f f = o.d(), lado = new Vector3f(f.z, 0, -f.x);
                        lado = lado.lengthSquared() < 1.0e-4f ? new Vector3f(1, 0, 0) : lado.normalize();
                        pts.add(new Vector3f(antes.p()).lerp(o.p(), u).add(lado.mul(cos(g) * 1.15f)).add(0, sin(g) * .4f, 0).add(new Vector3f(f).mul(sin(g) * 1.15f)));
                    }
                    antes = o;
                }
                veias.linha(pts, pts.size(), (w, z) -> .09f * w * fa, (w, z) -> w * fa);
            }
        }
        // ---- the Raikiri of the end ----
        LivingEntity e = eu();
        Vector3f m = mao(-11.5f);
        if (rr > 21 && rr < 34 && viv) {
            dobra(mais(pes(), 0, 1, 0), 3.4f, su((rr - 22) / 6) * (1 - su((rr - 32) / 2)), t * 14, .05 + .9 * su((rr - 25) / 8));
        }
        float rs = ticks(saiu);
        if (saiu >= 0 && rs < 7 && viv) {
            dobra(mais(pes(), 0, 1.1, 0), 2.9f, su((rs + .5f) / 2.5f) * (1 - su((rs - 3.5f) / 3)), -t * 16, -.03);
        }
        float tam = 0;
        if (viv && rr > 0 && saiu < 0 && rr < 34) {
            tam = Math.max(.25f, (float) Math.ceil(Math.min(1, rr / 14) * 4) / 4) * (1 - su((rr - 28) / 5));
        } else if (viv && saiu >= 0) {
            tam = 1.1f * (1 - su((rs - 7) / 6));
        }
        if (tam > .02f && e != null) {
            boolean ar = saiu < 0;
            float g = ar ? 0 : chao(m.x, m.z, pes().y, 2), fino = olhos() ? .55f : 1;
            for (int i = 0; i < 9; i++) {
                double ep = piso(t * 10 + h(i) * 2), an = h(i, ep) * 6.283, b = ar ? h(i, ep, 3) * 2.6 - 1.5 : 0, L = tam * (ar ? .7 + 1.3 * h(i, ep, 4) : .6 + 1.4 * h(i, ep, 4));
                veias.raio(t, m, ar ? mais(m, cos(an) * cos(b) * L, sin(b) * L, sin(an) * cos(b) * L) : KakashiPecas.v3(m.x + cos(an) * L, g + .03, m.z + sin(an) * L), j(400 + i, .034 * tam * fino).per(2.6));
            }
        }
        // out of the front of them, wound round the way it goes
        if (fura >= 0 && rf < 14) {
            float f = 1 - su((rf - 3) / 10), ex = eo(rf / 3, 3), g0 = chao(meio.x, meio.z, meio.y - 1, 3);
            for (int i = 0; i < 7; i++) {
                List<Vector3f> pts = new ArrayList<>(23);
                double s0 = i * 2.399, L = (3.4 + 3 * h(i, 61)) * ex, vz = 3.6 + 2 * h(i, 62), ep = piso(t * 9 + h(i));
                for (int k = 0; k <= 22; k++) {
                    double u = k / 22.0, g = s0 + u * vz + rf * .10, l = (.12 + 1.35 * u * (1 - .35 * u)) * (.7 + .6 * h(i, 63)) * ex;
                    Vector3f p = perto(meio, cos(g) * l + (h(i, k, ep) - .5) * .28 * u, sin(g) * l * .8 + (h(k, i, ep) - .5) * .28 * u + .1 * u, .2 + L * u);
                    p.y = Math.max(g0 + .05f, p.y);
                    pts.add(p);
                }
                float w0 = (.11f + .05f * h(i, 64)) * f;
                veias.linha(pts, 23, (w, z) -> w0 * (1 - .85f * w), (w, z) -> f);
                for (int k = 0; k < 2; k++) {
                    Vector3f p = pts.get(6 + (int) (h(i, k, ep) * 14));
                    veias.raio(t, p, perto(p, (h(i, k, 5) - .5) * 2, (h(i, k, 6) - .3) * 2, (.7 - h(i, k, 7)) * 2), j(440 + i * 2 + k, .035 * f).abre(.25).galhos(1).per(2.4).chao(g0));
                }
            }
        }
        LivingEntity dele = vivo(alvo);
        if (fura >= 0 && rf < 40 && dele != null) {
            choque(dele, 460, 6, rf < 28 ? 1 : 1 - (rf - 28) / 12, .024f);
        }
        mao.em(m, (.5f + .75f * tam) * (olhos() ? .42f : 1), tam > .02f ? 1 : 0);
        if (fura >= 0) {
            golpe.em(perto(meio, 0, 0, .4), (olhos() ? 1.7f : 3.4f) * eo(rf / 2.4f, 3), exp(-rf * .4f));
        } else {
            golpe.em(c, 7 * eo(q / 3, 3), q > 0 && q < 14 ? exp(-q * .42f) : 0);
        }
        poeOlho(olho, .34f, viv && apaga < 0 && rr < 22 ? su(a / 4) : 0);
        // ---- loose things ----
        pedra.em(t, (i, o) -> {
            float t0 = INI + .6f + 1.3f * h(i, 51), u = (t - t0) / (.8f + .9f * h(i, 52));
            if (u < 0 || u > 1 || !viv) {
                return false;
            }
            float an = i * 2.4f + u, l = 3.6f + 2.6f * h(i, 53) + u;
            o[0] = pe.x + cos(an) * l;
            o[1] = pe.y + .05f + (2 + 6 * h(i, 54)) * (u - .85f * u * u);
            o[2] = pe.z + sin(an) * l;
            o[3] = (.05f + .16f * h(i, 55) * h(i, 55)) * (1 - su((u - .8f) / .2f));
            return true;
        });
        caco.em(t, (i, o) -> {
            float u = t - volta - .08f * h(i, 21), vi = .9f + h(i, 22);
            if (volta < 0 || u < 0 || u > vi) {
                return false;
            }
            float an = h(i, 23) * 6.283f, l = h(i, 24) * 1.25f, f = (1 - exp(-u * 3)) / 3 * (4 + 10 * h(i, 25)), k = u / vi;
            o[0] = c.x + cos(an) * cos(l) * f;
            o[1] = Math.max(piso + .05f, c.y + sin(l) * f - 4.5f * u * u);
            o[2] = c.z + sin(an) * cos(l) * f;
            o[3] = (.05f + .16f * h(i, 26) * h(i, 26)) * (1 - k * k * k);
            return true;
        });
        if (fura >= 0) {
            clareia(meio, 1.4f * exp(-rf * .16f), 6);
        } else if (saiu >= 0) {
            clareia(mais(pes(), 0, 1.2, 0), .6f, 6);
        } else if (R > .1f) {
            clareia(new Vector3f(c.x, piso + 2, c.z), .55f * kR + (q < 10 ? .9f * exp(-q * .35f) : 0), 9);
        } else {
            clareia(perto(pe, 0, 2.5, 3), .85f * fo, 11);
        }
        brasa(c, 4.9f, .3f, bate < 0 ? -1 : t - bate, 1.3f);
        v.set("uVento", 0);
    }

    @Override
    boolean blocos(Vec3 cam) {
        if (blocos == null || ticks(bate) > 50) {
            return false;
        }
        blocos.desenha(this, cam, t);
        return true;
    }

    @Override
    void frente() {
        vor.desenha(this);
        super.frente();
    }

    @Override
    boolean molda(LivingEntity e, PoseStack pose, float partial) {
        float alto = e.getBbHeight() * .5f;
        if (e.getId() == dono) {
            float rr = rk < 0 ? -1 : (t - rk) * 20, w = saiu >= 0 ? 0 : su((rr - 23) / 9), s = saiu >= 0 ? mx(.2f, 1, eo(ticks(saiu) / 3, 3)) : 1 - .96f * w;
            if (cortado() || s > .995f) {
                return false;
            }
            pose.pushPose();
            pose.translate(0, alto + (saiu >= 0 ? 0 : w), 0);
            pose.mulPose(new Quaternionf().rotateY(w * w * 9));
            pose.scale(s, s, s);
            pose.translate(0, -alto, 0);
            return true;
        }
        Float foi = sairam.get(e.getId());
        float q = ticks(bate), d = bate < 0 ? 99 : meio(e).distance(c), s, vo = 0;
        if (foi != null) {
            s = mx(.15f, 1, eo((t - foi) * 20 / 3.5f, 3));
        } else if (q > 0 && q < 38 && d < 9) {
            vo = su(q / 7) * su((9 - d) / 4);
            s = 1 - .9f * su((3.6f - d) / 1.8f) * su((q - 6) / 6);
        } else {
            return false;
        }
        if (s > .995f && vo < .01f) {
            return false;
        }
        pose.pushPose();
        pose.translate(0, alto, 0);
        pose.mulPose(new Quaternionf().rotateX(vo * ((e.getId() & 1) == 0 ? 1.2f : -.96f)));
        pose.scale(s, s, s);
        pose.translate(0, -alto, 0);
        return true;
    }

    @Override
    Vec3 centro() {
        return fura >= 0 ? mundo(meio) : bate >= 0 && saiu < 0 ? mundo(c) : saiu >= 0 ? mundo(atras) : ancora;
    }

    @Override
    void livra() {
        super.livra();
        vor.livra();
    }
}
