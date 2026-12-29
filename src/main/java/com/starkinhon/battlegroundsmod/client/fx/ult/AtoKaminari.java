// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import static com.starkinhon.battlegroundsmod.client.fx.KaminariFx.MIRA;
import static com.starkinhon.battlegroundsmod.client.fx.KaminariFx.PEGA;
import static com.starkinhon.battlegroundsmod.client.fx.KaminariFx.PULA;
import static com.starkinhon.battlegroundsmod.client.fx.KaminariFx.SOLTA;
import static com.starkinhon.battlegroundsmod.client.fx.KaminariFx.TOPO;

import java.util.ArrayList;
import java.util.List;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.BattlegroundsMod;
import com.starkinhon.battlegroundsmod.client.fx.KaminariFx;
import com.starkinhon.battlegroundsmod.client.fx.KaminariFx.Voo;
import com.starkinhon.battlegroundsmod.client.fx.LuffyFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.luffy.Kaminari;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Luffy's V in Gear 5 (forja/luffy-kaminari/site/golpes/kaminari.js, approved 2026-12-28; the burst with more lightning and
// less smoke he asked for right after): a ring of thunder clouds turns round him 46 blocks up, he grabs the lightning and
// tears it off, it turns to rubber in his hand, he aims it down at the yellow ring and throws; it sticks in the ground, shakes
// like a spring and bursts in huge rubber bolts, and the storm opens. s = seconds from the key, as KaminariFx counts them.
final class AtoKaminari extends UltAto {
    // where the clouds and the reach of the preview were, over the ground he left
    private static final float ALT = 46, NUV = 55, RC = (float) Kaminari.CRATER;
    private static final float[] AMARELO = {1, .72f, .2f}, LILAS = {.55f, .42f, 1};
    private static final ResourceLocation PALAVRAS = ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, "textures/fx/kaminari_palavras.png");

    private final Voo voo;
    // how much lower than the preview's everything up there is (a low roof, or used in the air)
    private final float desce0;
    private float s;
    private Vector3f imp;
    // three flashes inside the cloud, each in its own place
    private final float[] clarao = new float[3], angulo = new float[3];
    private Terra terra;
    private int qualTerra;

    AtoKaminari(Voo voo, Vec3 frente, double agora) {
        super("kaminari", voo.id, voo.foot, agora);
        this.voo = voo;
        pe = rel(voo.foot);
        desce0 = pe.y + voo.high - ALT;
        Entity e = entidade();
        if (frente.horizontalDistanceSqr() > 4) {
            rumo(frente.x, frente.z);
        } else {
            rumoDe(e);
        }
        imp = la(0, 0, frente.horizontalDistanceSqr() > 4 ? (float) Math.min(60, frente.horizontalDistance()) : 40);
        imp.y = chao(imp.x, imp.z);
        bloom = .34f;
        vol2 = "vol_kaminari2";
        v.set("uAmb", .5f, .46f, .74f).set("uDes", .3f).set("uCorL", 1, .84f, .42f).set("uCorL2", .7f, .62f, 1).set("uOndaC", 1, .85f, .4f)
                .set("uFog", 150, 250).set("uEsc", .8f).set("uR", RC).set("uNuvem0", pe.x, desce0, pe.z);
    }

    @Override
    float fim() {
        return voo.bum > 1.0e5f ? 1.0e6f : INI + voo.bum + 6.6f;
    }

    @Override
    boolean ceuFica() {
        return true;
    }

    @Override
    boolean semAnel() {
        return true;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("luffy.v5");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(KaminariFx.SKILL);
    }

    @Override
    Vec3 centro() {
        return ancora;
    }

    // The ground there now: the crater too, once it is open, and never an arena's invisible roof.
    private float chao(float x, float z) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return pe.y;
        }
        float de = imp == null ? pe.y : imp.y;
        return (float) (Kaminari.floor(level, new Vec3(ancora.x + x, ancora.y + de + 24, ancora.z + z), ancora.y + de).y - ancora.y);
    }

    // A point of the preview round the place it hits (x to the side, z away from him).
    private Vector3f li(float x, float y, float z) {
        return new Vector3f(imp.x + x * rz + z * rx, imp.y + y, imp.z - x * rx + z * rz);
    }

    private Vector3f alto(float x, float y, float z) {
        Vector3f p = la(x, 0, z);
        p.y = desce0 + y;
        return p;
    }

    private static float onda(float x) {
        return (float) Math.sin(x);
    }

    @Override
    void quadro(double agora) {
        KaminariFx.quadro(agora * 20, UltCena.parcial());
        s = t - INI;
        if (!voo.vivo() && !cortado()) {
            corta(agora);
            tempo(agora);
        }
        if (voo.ring != null) {
            imp = rel(voo.ring);
            if (s > MIRA - .3f && Math.hypot(imp.x - pe.x, imp.z - pe.z) > 2) {
                rumo(imp.x - pe.x, imp.z - pe.z);
            }
        }
        boolean vivo = !cortado();
        float q = s - voo.bum, cort = vivo ? 1 : 1 - su(th / .5f);
        boolean bum = vivo && q > 0;
        float temp = su((s - .1f) / 1.15f) * cort, some = bum ? su(q / 1.5f) : 0;
        float gira = Math.max(0, s) * .5f + 1.1f * su((s - PEGA) / .8f) + (s > PEGA ? .25f * (s - PEGA) : 0);
        v.set("uDark", .93f * temp * (1 - .96f * (bum ? su((q - .5f) / 2.6f) : 0)));
        v.set("uTem", temp, bum ? 8 + 760 * (float) Math.pow(cl((q - .02f) / 3.6f, 0, 1), 1.35) : 0, gira, bum ? exp(-Math.max(0, q - .4f) * .55f) : 0);
        float forte = 0;
        for (int i = 0; i < 3; i++) {
            float pe_ = .37f + i * .13f, w = (s + 1 + i * 1.7f) / pe_, f = w - (float) Math.floor(w);
            Sorte h = new Sorte((int) Math.floor(w) * 131 + i * 17 + 5);
            angulo[i] = h.f() * 6.283f;
            clarao[i] = h.d() < .62 ? exp(-f * 9) + .7f * exp(-(float) Math.pow((f - .34f) * 14, 2)) : 0;
            forte = Math.max(forte, clarao[i]);
        }
        boolean segura = vivo && s >= PEGA && s < voo.joga;
        float olho = temp * (s < PEGA ? su((s - TOPO + .55f) / .7f) : s < SOLTA ? 1 : 1 - .75f * su((s - SOLTA) / .5f)) * (1 - some);
        v.set("uOlho", olho * (.75f + .35f * onda(s * 31) * onda(s * 17)), temp * (1 - some) * forte + (vivo && s > PEGA ? 1.6f * exp(-(s - PEGA) * 6) : 0));
        v.set("uFl", (float) Math.cos(angulo[0]) * 150, onda(angulo[0]) * 150);

        raio(vivo);

        // the light: the lightning in his hand is the lamp, the cloud blinks lilac
        float mao = segura ? 1 : vivo && s >= voo.joga && s < voo.bum ? 1.2f : 0;
        Vector3f b = bum ? new Vector3f(imp).add(0, 9, 0) : s < PEGA ? alto(0, NUV + 12, 0) : meio;
        poe("uBola", b);
        v.set("uBr", 1.4f).set("uAlc", bum ? 40 : s >= voo.bate ? 26 : 34);
        v.set("uLuz", (bum ? 1.7f * exp(-q * 1.5f) : mao * (.55f + .12f * onda(s * 47)) + olho * .35f * (s < PEGA ? 1 : 0)
                + (vivo && s > PEGA ? 1.1f * exp(-(s - PEGA) * 6) : 0) + (vivo && s > voo.bate ? .6f : 0)) * cort);
        poe("uBola2", alto((float) Math.cos(angulo[0]) * 24, NUV, onda(angulo[0]) * 24));
        v.set("uLuz2", temp * (1 - some) * clarao[0] * .6f).set("uAlc2", 34);
        poe("uImp", s > 0 && s < PULA + .9f ? pe : imp);
        v.set("uOnda", bum ? 5 + 72 * eo(q / 1.1f, 2) : -1).set("uOndaF", bum ? 1.1f * (1 - su(q / 1.1f)) : 0);
        float d = mx(1, .4f, noite);
        v.set("uFogE", .36f * d, .3f * d, .5f * d);

        // the ring of clouds: it closes in round him, jumps when the lightning is torn off and opens with the burst
        float foi = bum ? eo(q / 1.3f, 2) : 0;
        volLiga = temp > .02f && foi < .995f;
        passos = 84;
        ganhoVol = mx(1, .6f, noite);
        if (volLiga) {
            v.set("uAn", mx(52, 24, su((s - .2f) / 1)) + 9 * su((s - SOLTA) / .5f) - (s > SOLTA ? 3.2f * exp(-(s - SOLTA) * 5) * su((s - SOLTA) / .07f) : 0) + 46 * foi,
                    temp * cort, gira, mx(.9f, 0, su(s - .1f)) + 1.4f * foi);
            // (the volume counts from the ring's own middle: uNuvem0)
            v.set("uLz", mostra ? punho.x - pe.x : 0, s < PEGA ? NUV + 9 : Math.min(meio.y - desce0, NUV + 4), mostra ? punho.z - pe.z : 0,
                    (s < PEGA ? olho * .9f : s < SOLTA ? 1.35f + 1.5f * exp(-(s - PEGA) * 6) : s < voo.joga ? .7f : .7f * (1 - su((s - voo.joga) / .2f))) * temp);
            float[] rl = new float[12];
            for (int i = 0; i < 3; i++) {
                rl[i * 4] = (float) Math.cos(angulo[i]) * 24;
                rl[i * 4 + 1] = NUV - 2 + 2 * i;
                rl[i * 4 + 2] = onda(angulo[i]) * 24;
                rl[i * 4 + 3] = clarao[i] * temp * (1 - some);
            }
            v.set("uRl", rl).set("uVS", pe.x, desce0 + NUV, pe.z, 44 + 40 * foi).set("uPiso", desce0 - 30);
        }
        vol2Liga = bum && q < 2.2f;
        if (vol2Liga) {
            passos2 = 76;
            v2.set("uTb", q).set("uVS", imp.x, imp.y + 4, imp.z, 62).set("uPiso", imp.y - 14).set("uImp0", imp.x, imp.y - 3, imp.z);
        }
    }

    // ---------- the ground of rubber: it ripples at the jump, when the lightning sticks in it and at the burst ----------

    @Override
    boolean terra() {
        int qual = cortado() || s < PULA ? 0 : s < PULA + .9f ? 1 : s < voo.bate - .3f ? 0 : s < voo.bum ? 2 : s < voo.bum + 2 ? 3 : 0;
        if (qual != qualTerra) {
            qualTerra = qual;
            if (terra != null) {
                terra.livra();
                terra = null;
            }
            if (qual != 0) {
                terra = new Terra(ancora, new Vector3f(qual == 1 ? pe : imp), qual == 3 ? (int) RC - 2 : 0, qual == 1 ? 26 : qual == 2 ? 20 : 80);
            }
        }
        if (terra == null) {
            return false;
        }
        float w, r, h, l;
        if (qual == 1) {
            w = s - PULA;
            r = 1 + w * 24;
            h = .75f * (float) Math.cos(w * 15) * exp(-w * 3.4f);
            l = 3.4f;
        } else if (qual == 2) {
            w = s - voo.bate;
            r = 2 + Math.max(0, w) * 24;
            h = w <= 0 ? 0 : 1.2f * (float) Math.cos(w * 20) * exp(-w * 2.4f);
            l = 5;
        } else {
            w = s - voo.bum;
            r = RC + w * 30;
            h = 2.6f * (float) Math.cos(w * 9) * exp(-w * 1.7f);
            l = 7;
        }
        terra.anda(r);
        terra.desenha(v, r, Math.max(0, h), l, false);
        return h > .03f;
    }

    // ---------- the rubber lightning: a solid zigzag with an outline of ink (the manga's drawing) ----------

    private static final int NR = 9;
    // each corner has its own length and offset, the short legs going back: a comic's lightning
    private static final float[] SX = {0, .235f, .175f, .455f, .395f, .68f, .615f, .845f, 1}, SY = {0, .74f, -.5f, .9f, -.78f, .82f, -.74f, .5f, 0},
            SW = {.02f, .55f, .74f, .95f, 1, .86f, .72f, .5f, .02f};
    private static final int[] LADO = {0, 1, 0, 1};
    private static final float[] QUANTO = {1, .62f, -1, -.62f};
    private final Vector3f[] quinas = new Vector3f[NR];
    private final float[] rp = new float[NR * 12], rn = new float[NR * 12];
    private Mesh raio;
    private boolean mostra;
    private float brilho, liso;
    // the fist, the middle of what shines, and which way it is thrown
    private Vector3f punho = new Vector3f(), meio = new Vector3f(), cai = new Vector3f(0, -1, 0), ombro = new Vector3f();

    private Vector3f olho() {
        float[] c = v.all("uCam");
        return c == null ? new Vector3f() : new Vector3f(c[0], c[1], c[2]);
    }

    private static Vector3f mais(Vector3f a, Vector3f d, float k) {
        return new Vector3f(d).mul(k).add(a);
    }

    private static int[] anel4(int pecas, int gomos) {
        int[] ix = new int[pecas * (gomos - 1) * 24];
        int o = 0;
        for (int p = 0; p < pecas; p++) {
            for (int i = 0; i < gomos - 1; i++) {
                for (int j = 0; j < 4; j++) {
                    int a = p * gomos * 4 + i * 4 + j, b = p * gomos * 4 + i * 4 + (j + 1) % 4;
                    ix[o++] = a;
                    ix[o++] = b;
                    ix[o++] = a + 4;
                    ix[o++] = b;
                    ix[o++] = b + 4;
                    ix[o++] = a + 4;
                }
            }
        }
        return ix;
    }

    // a = the handle, b = the tip, larg = half its width, on = how it sways like rubber, vira = how it bends.
    private void zigue(Vector3f a, Vector3f b, float larg, float zig, float on, float fase, float vira) {
        Vector3f d = new Vector3f(b).sub(a);
        float l = Math.max(.01f, d.length());
        d.div(l);
        Vector3f x = new Vector3f(d).cross(0, 1, 0);
        if (x.lengthSquared() < .02f) {
            x.set(1, 0, 0);
        }
        x.normalize();
        Vector3f y = new Vector3f(x).cross(d).normalize();
        for (int i = 0; i < NR; i++) {
            float u = SX[i], env = onda(u * (float) Math.PI), o1 = on * onda(u * 5.2f + fase) * env * larg * 2.4f + vira * env * l * .16f,
                    o2 = on * onda(u * 4.1f + fase * 1.31f + 1) * env * larg * 1.7f;
            quinas[i] = new Vector3f(a).add(new Vector3f(d).mul(u * l)).add(new Vector3f(x).mul(SY[i] * zig * larg + o2)).add(new Vector3f(y).mul(o1 + .25f * SY[i] * zig * larg));
        }
        Vector3f d0 = new Vector3f(), d1 = new Vector3f(), z = new Vector3f();
        for (int i = 0; i < NR; i++) {
            d0.set(quinas[Math.max(1, i)]).sub(quinas[Math.max(1, i) - 1]).normalize();
            d1.set(quinas[Math.min(NR - 1, i + 1)]).sub(quinas[Math.min(NR - 2, i)]).normalize();
            Vector3f lado = new Vector3f(d0).add(d1);
            if (lado.lengthSquared() < .05f) {
                lado.set(d);
            }
            lado.normalize().cross(y).normalize();
            z.set(lado).cross(d).normalize();
            float w = larg * SW[i];
            for (int j = 0; j < 4; j++) {
                Vector3f e = LADO[j] == 0 ? lado : z;
                int k = (i * 4 + j) * 3;
                float q = QUANTO[j], g = Math.signum(q);
                rp[k] = quinas[i].x + e.x * q * w;
                rp[k + 1] = quinas[i].y + e.y * q * w;
                rp[k + 2] = quinas[i].z + e.z * q * w;
                // at both ends the ink goes a little past the tip
                float po = i == 0 ? -1.6f : i == NR - 1 ? 1.6f : 0, m = po == 0 ? 1 : .5f;
                rn[k] = e.x * g * m + d.x * po;
                rn[k + 1] = e.y * g * m + d.y * po;
                rn[k + 2] = e.z * g * m + d.z * po;
            }
        }
    }

    // Where the lightning is this frame and how it is bent.
    private void raio(boolean vivo) {
        Vector3f pes = pes();
        Vec3 o = LuffyFx.ombro(dono), m = LuffyFx.mao(dono);
        Entity e = entidade();
        if (o == null || m == null || e == null) {
            // his body isn't drawn (his own first person): from where the shoulder would be
            float yaw = (float) Math.toRadians(e == null ? 0 : e.getViewYRot(UltCena.parcial()));
            Vector3f p = new Vector3f(pes).add(-(float) Math.cos(yaw) * .35f, 1.3f, -onda(yaw) * .35f);
            Vector3f vai = s > voo.joga ? new Vector3f(imp).sub(p).normalize() : new Vector3f(0, 1, 0);
            ombro = p;
            o = new Vec3(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z);
            m = o.add(vai.x * .55, vai.y * .55, vai.z * .55);
        } else {
            ombro = rel(o);
        }
        KaminariFx.Braco b = voo.braco(s, ancora.add(pes.x, pes.y, pes.z), o, m);
        punho = rel(b.mao());
        cai = new Vector3f(imp).sub(pe.x, desce0 + ALT + 2, pe.z).normalize();
        mostra = vivo && s >= PEGA && s < voo.bum;
        liso = 0;
        brilho = 0;
        meio = alto(0, NUV, 0);
        if (!mostra) {
            return;
        }
        Vector3f A = cai;
        if (s < SOLTA) {
            // still the cloud's: from his fist up into the storm, wild, then thick
            float w = s - PEGA, gr = su(w / .4f);
            Vector3f topo = alto(3 * onda(s * 9), mx(104, 80, su((s - SOLTA + .25f) / .25f)), 2 * (float) Math.cos(s * 7));
            zigue(new Vector3f(punho).add(0, -2.6f * gr - .6f, 0), topo, mx(.5f, 1.75f, gr) + .2f * onda(s * 60) * (1 - gr), mx(3.4f, 1.9f, gr), .5f * gr, s * 34, 0);
            brilho = 1.6f - gr;
            liso = gr;
            meio = punho;
        } else if (s < voo.joga) {
            // out of the cloud: it shrinks, sways like rubber and lies down over his head like a spear
            float w = s - SOLTA, k = su(w / .34f), ar = su((s - MIRA + .25f) / .3f), lg = mx(30, 13, k), arma = su((s - voo.joga + .2f) / .18f);
            Vector3f lado = la(-.96f, .1f, .3f).sub(pe), dl = new Vector3f(0, 1, 0).lerp(lado, ar).lerp(new Vector3f(A).negate(), arma * .55f).normalize();
            float gp = mx(.92f, .62f, ar);
            zigue(mais(punho, dl, lg * gp), mais(punho, dl, -lg * (1 - gp)), .95f + .07f * onda(s * 23) + .2f * arma, 1.75f, mx(1.5f, .32f, su(w)), s * mx(26, 15, su(w / .8f)),
                    .1f * onda(w * 13) * exp(-w * 1.6f));
            brilho = .35f + .4f * arma + .25f * onda(s * 37);
            liso = 1;
            meio = punho;
        } else if (s < voo.bate) {
            float k = (s - voo.joga) / (voo.bate - voo.joga), lg = mx(15, 27, onda(k * 3.14f));
            Vector3f pt = mais(ombro, A, 4).lerp(new Vector3f(imp).add(0, -2.4f, 0), (float) Math.pow(k, .85));
            zigue(mais(pt, A, -lg), pt, 1.6f, mx(1.75f, 1.1f, onda(k * 3.14f)), .5f, s * 60, 0);
            brilho = 1.2f;
            liso = 1;
            meio = pt;
        } else {
            // stuck in the ground: it shakes like a spring and swells
            float w = s - voo.bate, inc = su((w - .26f) / .18f), lg = 17 + 5 * inc, vb = exp(-w * 3);
            Vector3f ba = li(onda(w * 44) * 3.4f * vb, 0, (float) Math.cos(w * 44) * 1.2f * vb).sub(imp);
            zigue(mais(imp, A, -lg).add(ba), new Vector3f(imp).add(0, -2.6f, 0), 1.7f + 1.5f * inc + .25f * onda(w * 70), 1.7f, 1.25f * vb + .3f, w * 52, .5f * onda(w * 44) * vb);
            brilho = .6f + 1.6f * inc;
            liso = 1;
            meio = new Vector3f(imp).add(0, 6, 0);
        }
    }

    // ---------- the bolts of the burst: each one draws its own corners, length, arc and moment ----------

    private static final int NB = 40, NQ = 10;
    private Mesh feixe;
    private final float[] fp = new float[NB * NQ * 12], fn = new float[NB * NQ * 12], fl = new float[NB * NQ * 12];
    private int nb;

    // The whole burst, drawn once from a seed. a = where it jumps from (null: the lightning that was stuck there), from the
    // place it hit: x to the side, z away from him.
    private record Salto(boolean ceu, float[] a, float[] b, float alto, float w, float t0, float voa, float fica, int seed) {
    }

    private static final List<Salto> PLANO = new ArrayList<>();
    static {
        Sorte h = new Sorte(4107);
        int n = 11;
        for (int i = 0; i < n; i++) {
            float a = (i + (h.f() - .5f) * .7f) / n * 6.283f, r = 26 + h.f() * 17, t0 = .03f + h.f() * .2f;
            float[] p = {(float) Math.cos(a) * r, 0, onda(a) * r};
            float sobe = 9 + h.f() * 22;
            PLANO.add(new Salto(false, null, p, sobe, 1.25f + h.f() * 1.35f, t0, .13f + h.f() * .07f, .22f + h.f() * .24f, i * 71 + 3));
            if (h.f() < .85f) {
                float a2 = a + (h.f() - .5f) * 1.3f, r2 = 9 + h.f() * 12, tq = t0 + .15f + h.f() * .1f;
                float[] p2 = {p[0] + (float) Math.cos(a2) * r2, 0, p[2] + onda(a2) * r2};
                PLANO.add(new Salto(false, p, p2, 3 + h.f() * 8, .6f + h.f() * .55f, tq, .12f, .16f + h.f() * .14f, i * 71 + 40));
                if (h.f() < .7f) {
                    float a3 = a2 + (h.f() - .5f) * 2, r3 = 6 + h.f() * 8;
                    float[] p3 = {p2[0] + (float) Math.cos(a3) * r3, 0, p2[2] + onda(a3) * r3};
                    PLANO.add(new Salto(false, p2, p3, 2 + h.f() * 5, .35f + h.f() * .3f, tq + .2f + h.f() * .1f, .1f, .1f + h.f() * .1f, i * 71 + 60));
                }
            }
        }
        for (int i = 0; i < 8; i++) {
            float a = i * 2.4f + h.f(), r = 7 + h.f() * 24, x = (float) Math.cos(a) * r, z = onda(a) * r;
            PLANO.add(new Salto(true, new float[] {x * .8f + (h.f() - .5f) * 20, 96, z * .8f + (h.f() - .5f) * 20}, new float[] {x, 0, z}, 0, .9f + h.f() * 1.1f,
                    .3f + i * .15f + h.f() * .08f, .06f, .12f + h.f() * .08f, i * 53 + 900));
        }
    }

    // An arc from a to b over alto; de..ate = the piece of it there is now (it runs ahead and goes out by its tail).
    private void solto(Vector3f a, Vector3f b, float alto, float larg, float de, float ate, Sorte h, float wob, float bri, float zig) {
        if (nb >= NB || ate - de < .015f) {
            return;
        }
        Vector3f D = new Vector3f(b).sub(a);
        float L = D.length() + alto * .8f;
        Vector3f x = new Vector3f(-D.z, 0, D.x);
        if (x.lengthSquared() < 4) {
            x.set(1, 0, .3f);
        }
        x.normalize();
        float[][] q = new float[NQ][4];
        for (int i = 0; i < NQ; i++) {
            q[i][0] = (i + (h.f() - .5f) * .75f) / (NQ - 1);
            q[i][1] = (i % 2 == 1 ? 1 : -1) * (.45f + h.f() * .75f);
            q[i][2] = (h.f() - .5f) * 1.1f;
            q[i][3] = .7f + h.f() * .5f;
        }
        q[0][0] = 0;
        q[NQ - 1][0] = 1;
        Vector3f[] Q = new Vector3f[NQ];
        float[] W = new float[NQ];
        float fase = h.f() * 9;
        for (int i = 0; i < NQ; i++) {
            float u = de + (ate - de) * q[i][0], e = onda(Math.min(1, q[i][0] * 1.02f) * (float) Math.PI), y = 4 * alto * u * (1 - u), g = wob * onda(s * 38 + fase + u * 6) * e,
                    z = Math.min(L * .055f, 3.4f) * zig * (float) Math.sqrt(ate - de);
            Q[i] = new Vector3f(a).lerp(b, u).add(0, y + q[i][2] * z * e + g * .7f, 0).add(new Vector3f(x).mul(q[i][1] * z * e + g));
            W[i] = larg * q[i][3] * (i == 0 ? .25f : i == NQ - 1 ? .03f : 1 - .55f * q[i][0]);
        }
        Vector3f d0 = new Vector3f(), d1 = new Vector3f(), la = new Vector3f(), z = new Vector3f(), dir = new Vector3f(D).normalize();
        int b0 = nb * NQ * 4;
        for (int i = 0; i < NQ; i++) {
            d0.set(Q[Math.max(1, i)]).sub(Q[Math.max(1, i) - 1]).normalize();
            d1.set(Q[Math.min(NQ - 1, i + 1)]).sub(Q[Math.min(NQ - 2, i)]).normalize();
            d0.add(d1);
            if (d0.lengthSquared() < .05f) {
                d0.set(dir);
            }
            d0.normalize();
            la.set(d0).cross(Math.abs(d0.y) > .8f ? x : new Vector3f(0, 1, 0)).normalize();
            z.set(la).cross(d0).normalize();
            float po = i == 0 ? -1.4f : i == NQ - 1 ? 1.4f : 0;
            for (int j = 0; j < 4; j++) {
                Vector3f e = LADO[j] == 0 ? la : z;
                int k = (b0 + i * 4 + j) * 3;
                float w = W[i] * QUANTO[j], g = Math.signum(QUANTO[j]);
                fp[k] = Q[i].x + e.x * w;
                fp[k + 1] = Q[i].y + e.y * w;
                fp[k + 2] = Q[i].z + e.z * w;
                fn[k] = e.x * g + d0.x * po;
                fn[k + 1] = e.y * g + d0.y * po;
                fn[k + 2] = e.z * g + d0.z * po;
                fl[k] = i * .9f + nb * 3.1f;
                fl[k + 1] = j % 2 == 1 ? 0 : 1;
                fl[k + 2] = bri;
            }
        }
        nb++;
    }

    // ---------- thin lightning: crooked ribbons with branches, drawn again 16 times a second ----------

    private static final int NF = 2600;
    private Mesh fitas;
    private float[] tp, tl, tc_;
    private int nf;
    private Vector3f cam = new Vector3f();

    private record Jeito(float w, float br, float[] cor, float galho, float torto, float fina, int n, float chato, float piso) {
        static final float SEM = -1.0e6f;

        Jeito(float w, float br, float[] cor, float galho, float torto) {
            this(w, br, cor, galho, torto, .5f, 0, 1, SEM);
        }

        Jeito rente(float chato, float piso) {
            return new Jeito(w, br, cor, galho, torto, fina, n, chato, piso);
        }

        Jeito fina(float fina, int n) {
            return new Jeito(w, br, cor, galho, torto, fina, n, chato, piso);
        }
    }

    private void trecho(Vector3f a, Vector3f b, float wa, float wb, float br, float[] cor) {
        if (nf >= NF) {
            return;
        }
        Vector3f w = new Vector3f(b).sub(a).cross(new Vector3f(cam).sub(a));
        float l = w.length();
        w.mul(l < 1.0e-6f ? 0 : 1 / l);
        float da = a.distance(cam), db = b.distance(cam);
        wa = wa * cl(da / 5, .15f, 1) + da * .0011f;
        wb = wb * cl(db / 5, .15f, 1) + db * .0011f;
        int k = nf * 12;
        for (int c = 0; c < 4; c++, k += 3) {
            Vector3f p = c < 2 ? a : b;
            float lado = c == 0 || c == 3 ? -1 : 1, x = lado * (c < 2 ? wa : wb);
            tp[k] = p.x + w.x * x;
            tp[k + 1] = p.y + w.y * x;
            tp[k + 2] = p.z + w.z * x;
            tl[k] = lado;
            tl[k + 1] = br;
            tl[k + 2] = 0;
            tc_[k] = cor[0];
            tc_[k + 1] = cor[1];
            tc_[k + 2] = cor[2];
        }
        nf++;
    }

    // Real lightning: the line is broken in the middle again and again; branches leave from its corners.
    private void faisca(Vector3f a, Vector3f b, Jeito o, Sorte R) {
        List<Vector3f> pts = List.of(new Vector3f(a), new Vector3f(b));
        float L = a.distance(b), am = L * o.torto;
        int n = o.n > 0 ? o.n : Math.min(6, Math.max(3, Math.round((float) (Math.log(Math.max(.01, L / 1.1)) / Math.log(2)))));
        for (int i = 0; i < n; i++) {
            List<Vector3f> q = new ArrayList<>(pts.size() * 2);
            q.add(pts.get(0));
            for (int j = 1; j < pts.size(); j++) {
                Vector3f m = new Vector3f(pts.get(j - 1)).lerp(pts.get(j), .36f + R.f() * .28f);
                m.x += (R.f() - .5f) * am;
                m.y += (R.f() - .5f) * am * o.chato;
                m.z += (R.f() - .5f) * am;
                m.y = Math.max(m.y, o.piso + .15f);
                q.add(m);
                q.add(pts.get(j));
            }
            pts = q;
            am *= .54f;
        }
        int N = pts.size() - 1;
        for (int j = 0; j < N; j++) {
            float u = j / (float) N;
            Vector3f p = pts.get(j), r = pts.get(j + 1);
            trecho(p, r, o.w * (1 - u * o.fina), o.w * (1 - (j + 1f) / N * o.fina), o.br, o.cor);
            if (o.galho > 0 && j > 1 && j < N - 1 && R.f() < o.galho) {
                Vector3f d = new Vector3f(r).sub(p).normalize();
                Vector3f g = new Vector3f(d.x + (R.f() - .5f) * 1.7f, d.y + (R.f() - .5f) * 1.5f * o.chato, d.z + (R.f() - .5f) * 1.7f).mul(L * (.1f + .16f * R.f())).add(p);
                g.y = Math.max(g.y, o.piso + .15f);
                faisca(p, g, new Jeito(o.w * .5f, o.br * .8f, o.cor, 0, o.torto, .95f, 3, o.chato, o.piso), R);
            }
        }
    }

    private void fios(Sorte R, boolean bum, float q) {
        float brl = 1 - (s * 16 % 1) * .55f, temp = v.all("uTem")[0], some = bum ? su(q / 1.5f) : 0;
        int k16 = (int) Math.floor(s * 16);
        if (s > .7f && !(bum && q > 1.3f)) {
            for (int i = 0; i < 3; i++) {
                if (clarao[i] < .35f) {
                    continue;
                }
                Sorte h = new Sorte(k16 * 7 + i * 91);
                float a = angulo[i], a2 = a + .5f + h.f() * 1.1f, r0 = 17 + 8 * h.f(), r1 = 17 + 9 * h.f();
                faisca(alto((float) Math.cos(a) * r0, NUV - 5 + 6 * h.f(), onda(a) * r0), alto((float) Math.cos(a2) * r1, NUV - 6 + 7 * h.f(), onda(a2) * r1),
                        new Jeito(.2f, clarao[i] * (1 - some), LILAS, .18f, .3f), R);
            }
        }
        // the eye of the storm gathers before it strikes
        float car = s < PEGA ? su((s - TOPO + .3f) / .6f) : 0;
        if (car > .05f) {
            for (int i = 0; i < 4; i++) {
                float a = R.f() * 6.283f, r = 15 + R.f() * 7;
                if (R.f() < .4f + .6f * car) {
                    faisca(alto((float) Math.cos(a) * r, NUV - 2 + R.f() * 6, onda(a) * r), alto((R.f() - .5f) * 3, NUV + 10 + R.f() * 8, (R.f() - .5f) * 3),
                            new Jeito(.13f + .16f * car, brl * car, AMARELO, .15f, .22f), R);
                }
            }
        }
        if (s > PEGA - .14f && s < PEGA + .32f) {
            float w = s - PEGA, br = w < 0 ? .8f : 1.25f * (1 - su((w - .08f) / .24f));
            Vector3f fim = w < 0 ? new Vector3f(punho).lerp(alto(0, 108, 0), 1 - su((w + .14f) / .12f)) : punho;
            faisca(alto(4, 112, -5), fim, new Jeito(w < 0 ? .5f : .85f, br, AMARELO, .32f, .13f).fina(.1f, 6), R);
            for (int i = 0; w > 0 && i < 5; i++) {
                float a = R.f() * 6.283f, l = 2.5f + R.f() * 5;
                faisca(punho, new Vector3f((float) Math.cos(a) * l, (R.f() - .5f) * l, onda(a) * l).add(punho), new Jeito(.13f, br, AMARELO, .2f, .34f), R);
            }
        }
        if (s > PEGA + .1f && s < SOLTA) {
            Vector3f pes = pes();
            for (int i = 0; i < 2; i++) {
                faisca(punho, new Vector3f(pes).add((R.f() - .5f) * .7f, .3f + R.f() * 1.3f, (R.f() - .5f) * .5f), new Jeito(.1f, brl, AMARELO, .1f, .26f), R);
            }
        }
        if (mostra && s > SOLTA) {
            for (int i = 0; i < (s < voo.joga ? 2 : 4); i++) {
                int j = 1 + (int) (R.f() * (NR - 3));
                Vector3f b = new Vector3f(quinas[Math.min(NR - 1, j + 2 + (int) (R.f() * 2))]).add((R.f() - .5f) * 3, (R.f() - .5f) * 3, (R.f() - .5f) * 3);
                faisca(quinas[j], b, new Jeito(.075f, brl * .9f, AMARELO, .1f, .4f), R);
            }
        }
        // the way it went stays lit and comes apart
        if (s > voo.joga && s < voo.bate + .3f) {
            Vector3f de = alto(0, ALT + 2, 0), ate = s < voo.bate ? mais(meio, cai, -14) : mais(imp, cai, -18);
            float br = s < voo.bate ? .9f : .9f * (1 - (s - voo.bate) / .3f);
            if (new Vector3f(ate).sub(de).dot(cai) > 4) {
                faisca(de, ate, new Jeito(.26f, br * brl, AMARELO, .12f, .05f).fina(.5f, 5), R);
            }
        }
        // stuck: it runs over the ground and over whoever is there
        if (s > voo.bate && s < voo.bum) {
            for (int i = 0; i < 6; i++) {
                float a = R.f() * 6.283f, l = 4 + R.f() * 9;
                faisca(li(0, .5f, 0), li((float) Math.cos(a) * l, .3f, onda(a) * l), new Jeito(.15f, brl, AMARELO, .22f, .24f).rente(.15f, imp.y), R);
            }
            for (Entity e : pegos()) {
                Vector3f p = rel(e.getPosition(UltCena.parcial()));
                float h = e.getBbHeight();
                for (int i = 0; i < 2; i++) {
                    Vector3f a = new Vector3f(p).add((R.f() - .5f) * 1.2f, R.f() * h, (R.f() - .5f) * 1.2f), b = new Vector3f(p).add((R.f() - .5f) * 1.2f, R.f() * h, (R.f() - .5f) * 1.2f);
                    faisca(a, b, new Jeito(.07f, brl * 1.1f, i == 0 ? AMARELO : LILAS, .2f, .5f), R);
                }
            }
        }
        if (bum && q < 3.4f) {
            estouro(R, q, brl, k16);
        }
    }

    private List<Entity> pegos() {
        List<Entity> l = new ArrayList<>();
        var level = Minecraft.getInstance().level;
        if (level != null) {
            for (Entity e : level.entitiesForRendering()) {
                if (e.getId() != dono && e instanceof net.minecraft.world.entity.LivingEntity && Math.hypot(e.getX() - ancora.x - imp.x, e.getZ() - ancora.z - imp.z) < 7
                        && Math.abs(e.getY() - ancora.y - imp.y) < 14 && l.size() < 6) {
                    l.add(e);
                }
            }
        }
        return l;
    }

    private void estouro(Sorte R, float q, float brl, int k16) {
        float f = 1 - su(q - .7f);
        // the trunk comes down again three times, each by another way
        float[][] tronco = {{0, .3f, 3.4f}, {.36f, .2f, 1.3f}, {.78f, .22f, 1.6f}};
        for (float[] o : tronco) {
            float a0 = o[0], u = (q - a0) / o[1];
            if (u < 0 || u > 1) {
                continue;
            }
            float g = 1 - su((u - .3f) / .7f);
            Vector3f de = li(5 + a0 * 24, 112, -8 - a0 * 20);
            faisca(de, li(a0 * 5, -7, -a0 * 4), new Jeito(o[2] * g + .1f, 1.3f * Math.min(1, g * 2), AMARELO, .34f, .085f).fina(-.3f, 6),
                    new Sorte((int) Math.floor(a0 * 100) * 31 + 7 + (int) Math.floor(u * 3)));
        }
        // currents over the ground, up and down with it
        for (int i = 0; i < 12; i++) {
            if (R.f() > f) {
                continue;
            }
            float a = i * .5236f + R.f() * .5f + k16, r0 = RC * .35f + R.f() * 9, r1 = Math.min(58, 14 + 62 * eo(q / .9f, 2)) * (.7f + R.f() * .4f), a2 = a + (R.f() - .5f) * .6f;
            Vector3f p0 = noChao((float) Math.cos(a) * r0, onda(a) * r0, .5f), p1 = noChao((float) Math.cos(a2) * r1, onda(a2) * r1, .5f);
            if (Math.abs(p0.y - p1.y) < 14) {
                faisca(p0, p1, new Jeito(.34f, brl * f, i % 3 != 0 ? AMARELO : LILAS, .3f, .2f).rente(.3f, Math.min(p0.y, p1.y)), R);
            }
        }
        // what is left in the crater: it jumps from wall to wall, less and less
        float e2 = q > .5f ? 1 - su((q - 1.2f) / 2.1f) : 0;
        for (int i = 0; i < 9; i++) {
            if (R.f() > e2) {
                continue;
            }
            float a = R.f() * 6.283f, a2 = a + 1 + R.f() * 2.4f, r0 = 6 + R.f() * 20, r1 = 6 + R.f() * 20;
            Vector3f p0 = noChao((float) Math.cos(a) * r0, onda(a) * r0, .3f), p1 = noChao((float) Math.cos(a2) * r1, onda(a2) * r1, .3f);
            p1.y += R.f() < .4f ? 5 + R.f() * 9 : 0;
            faisca(p0, p1, new Jeito(.17f, brl * (.5f + .5f * e2), i % 2 == 1 ? AMARELO : LILAS, .22f, .22f), R);
        }
        // the rubber bolts
        if (q >= 2.2f) {
            return;
        }
        for (Salto r : PLANO) {
            float w = q - r.t0;
            if (w < 0) {
                continue;
            }
            float ate = eo(w / r.voa, 1.6f), de = su((w - r.voa - r.fica) / .16f);
            if (de >= .985f) {
                continue;
            }
            Vector3f b = noChao(r.b[0], r.b[2], -.8f), a = r.ceu ? li(r.a[0], r.a[1], r.a[2]) : r.a == null ? li(0, -2, 0) : noChao(r.a[0], r.a[2], -.8f);
            solto(a, b, r.alto, r.w * (1 - .35f * de), de, ate, new Sorte(r.seed + (r.ceu ? (int) Math.floor(w * 18) * 7 : 0)),
                    r.ceu ? .1f : 1.5f * exp(-Math.max(0, w - r.voa) * 7), .5f + 1.3f * exp(-w * 7), r.ceu ? .8f : 1.15f);
            // where the tip goes into the ground it splashes
            for (int i = 0; w > r.voa * .8f && w < r.voa + r.fica + .12f && i < 3; i++) {
                float an = R.f() * 6.283f, l = 2 + R.f() * 5 * r.w;
                faisca(new Vector3f(b).add(0, 1, 0), new Vector3f(b).add((float) Math.cos(an) * l, 1 + R.f() * l * .7f, onda(an) * l), new Jeito(.15f, brl, AMARELO, .15f, .28f), R);
            }
        }
    }

    private Vector3f noChao(float x, float z, float mais) {
        Vector3f p = li(x, 0, z);
        p.y = chao(p.x, p.z) + mais;
        return p;
    }

    // ---------- the pieces ----------

    private Mesh marca, teia, letra;

    private void monta() {
        float[] l = new float[NR * 12];
        for (int i = 0; i < NR * 4; i++) {
            l[i * 3] = i / 4;
            l[i * 3 + 1] = i % 2 == 1 ? 0 : 1;
        }
        raio = new Mesh(anel4(1, NR)).data(0, 3, rp).data(1, 3, rn).data(3, 3, l);
        feixe = new Mesh(anel4(NB, NQ)).data(0, 3, fp).data(1, 3, fn).data(3, 3, fl);
        tp = new float[NF * 12];
        tl = new float[NF * 12];
        tc_ = new float[NF * 12];
        int[] ix = new int[NF * 6];
        for (int i = 0, o = 0; i < NF * 4; i += 4) {
            ix[o++] = i;
            ix[o++] = i + 1;
            ix[o++] = i + 2;
            ix[o++] = i;
            ix[o++] = i + 2;
            ix[o++] = i + 3;
        }
        fitas = new Mesh(ix).data(0, 3, tp).data(3, 3, tl).data(4, 3, tc_);
        int[] quad = {0, 1, 2, 0, 2, 3};
        float m = 1.05f;
        marca = new Mesh(quad).data(0, 3, -m, 0, -m, m, 0, -m, m, 0, m, -m, 0, m);
        letra = new Mesh(quad).data(0, 3, -1, -.5f, 0, 1, -.5f, 0, 1, .5f, 0, -1, .5f, 0).data(2, 2, 0, 0, 1, 0, 1, 1, 0, 1);
        int U = 72, V = 40;
        float[] p = new float[(U + 1) * (V + 1) * 3];
        int[] tx = new int[U * V * 6];
        for (int j = 0, o = 0, k = 0; j <= V; j++) {
            for (int i = 0; i <= U; i++) {
                double a = i * 2 * Math.PI / U, b = j * Math.PI / V;
                p[o++] = (float) (Math.cos(a) * Math.sin(b));
                p[o++] = (float) Math.cos(b);
                p[o++] = (float) (Math.sin(a) * Math.sin(b));
                if (i < U && j < V) {
                    int c = j * (U + 1) + i;
                    for (int x : new int[] {c, c + 1, c + U + 1, c + 1, c + U + 2, c + U + 1}) {
                        tx[k++] = x;
                    }
                }
            }
        }
        teia = new Mesh(tx).data(0, 3, p);
    }

    private void anel(int modo, float a) {
        Vector3f p = new Vector3f(imp).add(0, .09f, 0);
        desenha("kaminari_marca", marca, 0, modo, new Vals().mat("modelMatrix", lugar(p, (float) Kaminari.RING)).set("uA", a).set("uP", voo.fecha(s)));
    }

    @Override
    void malhas() {
        if (cortado() || s < 0) {
            return;
        }
        // he aims from over the trees: what the leaves hide of his own ring shows through, faint
        float a = su((s - MIRA + .1f) / .25f) * (1 - su((s - voo.bate) / .12f));
        boolean minha = Minecraft.getInstance().player != null && Minecraft.getInstance().player.getId() == dono;
        if (minha && a > .01f && voo.ring != null) {
            anel(UltGl.ATRAS, a * .45f);
        }
        if (raio == null) {
            monta();
        }
        cam = olho();
        float q = s - voo.bum;
        boolean bum = q > 0;
        nf = 0;
        nb = 0;
        if (v.all("uTem")[0] > .1f) {
            fios(new Sorte((int) Math.floor(s * 16) * 977 + 13), bum, q);
        }
        if (mostra) {
            solidas = true;
            raio.change(0, rp.length);
            raio.change(1, rn.length);
            desenha("kaminari_raio", raio, 0, UltGl.SOLIDA, new Vals().set("uInk", 0).set("uInfla", 0).set("uBri", brilho));
            desenha("kaminari_raio", raio, 0, UltGl.CONTORNO, new Vals().set("uInk", 1).set("uInfla", .1f + .13f * liso).set("uBri", Math.min(1, brilho)));
        }
        if (nb > 0) {
            solidas = true;
            int n = nb * NQ * 12;
            feixe.change(0, n);
            feixe.change(1, n);
            feixe.change(3, n);
            feixe.usa = nb * (NQ - 1) * 24;
            desenha("kaminari_raio", feixe, 0, UltGl.SOLIDA, new Vals().set("uInk", 0).set("uInfla", 0).set("uBri", 0));
            desenha("kaminari_raio", feixe, 0, UltGl.CONTORNO, new Vals().set("uInk", 1).set("uInfla", .24f).set("uBri", 1));
        }
        // the warning: it shows as he aims and closes until he throws
        if (a > .01f && voo.ring != null) {
            anel(UltGl.ALFA, a);
        }
        if (bum && q < 1.25f) {
            Vector3f p = new Vector3f(imp).add(0, -1, 0);
            desenha("kaminari_teia", teia, 0, UltGl.ALFA, new Vals().mat("modelMatrix", lugar(p, 3 + 25 * eo(q / .34f, 2.6f) + 5 * q)).set("uTb", q)
                    .set("uCheio", 1 - su((q - .05f) / .17f)).set("uRasga", mx(.1f, 1.05f, su((q - .3f) / .95f))));
        }
        if (nf > 0) {
            fitas.change(0, nf * 12);
            fitas.change(3, nf * 12);
            fitas.change(4, nf * 12);
            fitas.usa = nf * 6;
            desenha("kaminari_fita", fitas, 0, UltGl.ALFA, null);
        }
        palavra(0, PULA + .03f, .75f, la(2.6f, 2.6f, .5f), 1.5f, .14f);
        palavra(1, PEGA + .05f, .5f, alto(6.5f, ALT + 9, 0), 3.4f, .1f);
        palavra(2, voo.bum + .2f, 1.5f, new Vector3f(imp).add(0, 40, 0), 19, .06f);
    }

    // The Gear 5's written sounds: BOING at the jump, ZAP in his hand, KABOOM at the burst.
    private void palavra(int qual, float a, float dura, Vector3f p, float tam, float gira) {
        float w = s - a;
        if (w <= 0 || w >= dura) {
            return;
        }
        float k = cl(w / .16f, 0, 1), cresce = (1 + 1.9f * (float) Math.pow(k - 1, 3) + .9f * (k - 1) * (k - 1)) * (1 - (float) Math.pow(cl((w - dura + .16f) / .16f, 0, 1), 2));
        UltGl.texture("uAtlas", Minecraft.getInstance().getTextureManager().getTexture(PALAVRAS).getId());
        Matrix4f vira = new Matrix4f().set(v.all("viewMatrix")).invert().setTranslation(p.x, p.y + w * tam * .06f, p.z)
                .rotateZ(gira + .05f * onda(w * 26) * exp(-w * 5)).scale(Math.max(.001f, tam * cresce));
        desenha("kaminari_letra", letra, 0, UltGl.ALFA, new Vals().mat("modelMatrix", vira).set("uI", qual));
    }

    @Override
    void livra() {
        if (terra != null) {
            terra.livra();
            terra = null;
        }
        for (Mesh m : new Mesh[] {raio, feixe, fitas, marca, teia, letra}) {
            if (m != null) {
                m.free();
            }
        }
        raio = null;
    }

    // ---------- the light camera ----------

    // On top of the Gear 5's own camera (GearCamera), from nothing back to nothing, so there is no jump going in or out: it
    // looks up as he climbs, opens at the clouds, goes over his other shoulder while he aims and kicks at the throw.
    @Override
    void camera(Lente l, float n) {
        float s = t - INI, sobe = su((s - PULA + .05f) / .5f), topo = su((s - TOPO + .35f) / .6f), mi = lento((s - SOLTA - .05f) / .6f), vai = lento((s - voo.joga) / .5f),
                fim = lento((s - voo.desce - .5f) / 2.3f);
        float chute = s > PEGA ? exp(-(s - PEGA) * 5) : 0, solta = s > voo.joga ? exp(-(s - voo.joga) * 4) * su((s - voo.joga) / .05f) : 0,
                bum = s > voo.bum ? exp(-(s - voo.bum) * 2) * su((s - voo.bum) / .06f) : 0;
        l.soma = true;
        l.d = 4 + n * ((2.5f * sobe + 2.6f * topo) * (1 - mi) + 1.6f * vai * (1 - fim));
        l.lado = .95f - n * 5.65f * mi * (1 - fim);
        l.alto = .15f - n * 3.2f * topo * (1 - mi);
        l.sobe = n * ((46 + voo.olhava) * sobe * (1 - mi) + 4 * vai * (1 - fim));
        l.orb = 1;
        l.fov = 70 + n * (10 * sobe * (1 - fim) + 7 * chute - 8 * mi * (1 - vai) + 14 * solta + 9 * bum);
    }
}
