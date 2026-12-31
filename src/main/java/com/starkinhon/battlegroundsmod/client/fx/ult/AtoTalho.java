// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.SusanooArm;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.SusanooCorte;
import com.starkinhon.battlegroundsmod.skill.SkillSpecs;
import com.starkinhon.battlegroundsmod.skill.SusanooCorteSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Madara's Shift + C as in the approved preview (forja/madara-remake/site/golpes/corte.js): the arm draws the blade, and what
// comes off it is a crescent of chakra with a body, full of light like water, dragging its flame. The stone it opens is born gold.
final class AtoTalho extends AtoMadara {
    private static final float ROL = .35f, MEIA = 20;
    private static final int LA = 24, LR = 8, PISOS = 25, VOAM = 150;
    private static Mesh lua, rasto;

    private final float golpe, alcance, vel, k;
    private final List<Susano.Pancada> pancadas = new ArrayList<>();
    private final Voo voo = new Voo(71, 21);
    private final UltGl.Sorte dado = new UltGl.Sorte(72);
    // its time when the crescent went, when somebody was hit, when something erased it (-1 = not yet)
    private float saiu = -1, bateu = -1, apagou = -1;
    private Vector3f o = new Vector3f(), d = new Vector3f(0, 0, 1), a = new Vector3f(1, 0, 0), n = new Vector3f(0, 1, 0), bateuEm = new Vector3f();
    private final float[] leque = new float[(LA + 1) * (LR + 1) * 3], piso = new float[PISOS * 3];
    private Mesh folha;
    private boolean temPiso;
    private float hd = 1, passo = 6.5f;
    private final float[] caixa = new float[4];

    AtoTalho(int dono, Vec3 pes, double agora) {
        super("talho", dono, pes, agora);
        SusanooCorteSpec s = SkillSpecs.get(SusanooCorte.SKILL, SusanooCorteSpec.class, false);
        golpe = Math.max(1, s.tempo().atrasoTicks());
        alcance = (float) s.corte().alcance();
        vel = (float) Math.max(.5, s.corte().velocidade()) * 20;
        k = (float) s.corte().largura() / (MEIA * 2);
        bloom = .18f;
        passos = 28;
        v.set("uCorL", .10f, .36f, 1).set("uAmb", .40f, .46f, .80f).set("uFogE", .16f, .20f, .42f).set("uDes", .3f).set("uCeu1", .13f, .17f, .42f).set("uCeu2", .03f, .04f, .16f)
                .set("uCeuF", .9f);
    }

    boolean espera() {
        return saiu < 0 && !cortado();
    }

    boolean voa(Vec3 p) {
        return saiu >= 0 && t - saiu < alcance / vel + .5f && centro().distanceToSqr(p) < 260 * 260;
    }

    // ---------- the server ----------

    void solta(Vec3 origem, Vec3 dir, double agora) {
        tempo(agora);
        saiu = t;
        o = rel(origem);
        // the server's own axes (SusanooCorte.fly)
        Vec3 lado = dir.cross(new Vec3(0, 1, 0));
        lado = lado.lengthSqr() < 1.0e-4 ? new Vec3(1, 0, 0) : lado.normalize();
        Vec3 cima = lado.cross(dir).normalize(), eixo = lado.scale(Math.cos(ROL)).add(cima.scale(Math.sin(ROL))).normalize();
        d = dir.toVector3f();
        a = eixo.toVector3f();
        n = eixo.cross(dir).normalize().toVector3f();
        rumo(dir.x, dir.z);
        hd = (float) Math.hypot(dir.x, dir.z);
        pancadas.add(new Susano.Pancada(t, new Vector3f(o).add(new Vector3f(d).mul(1.5f)), 4.4f, .24f, a, .5f, 5.1f));
        Tinta.ouro(origem, dir, eixo, MEIA * k, vel, alcance, dono);
        chao();
        ScreenFx.radialBlur(origem, .6f, 8);
        Tinta.depois(.1, () -> {
            if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(origem) < 48 * 48) {
                ScreenFx.flash(0x99D6FF, .14f, 4);
            }
        });
    }

    // Where the crescent goes into the ground along the way, for the dust: how far to the side, how high, how much.
    private void chao() {
        temPiso = false;
        if (hd < .25f) {
            return;
        }
        passo = Math.min(6.5f, alcance * hd / (PISOS - 2));
        float sobe = d.y / hd, tg = (float) Math.tan(ROL);
        caixa[0] = caixa[2] = 1.0e6f;
        caixa[1] = caixa[3] = -1.0e6f;
        for (int i = 0; i < PISOS; i++) {
            float z = Math.max(3, i * passo), y = o.y + sobe * z, h = y;
            int de = 99, ate = -99;
            for (int x = -18; x <= 18; x++) {
                float yb = y - x * k * tg, g = UltCena.chao(ancora, o.x + x * k * rz + z * rx, o.z - x * k * rx + z * rz, pe.y), b = (float) Math.sqrt(1 - x * x / 400f);
                if (yb - 1.6f * (.35f + .65f * b) < g && yb > g - 14) {
                    de = Math.min(de, x);
                    ate = x;
                }
            }
            float cx = (de + (ate - de) * .7f) * k, quanto = ate < de ? 0 : Math.min(1, (ate - de) / 8f);
            if (quanto > 0) {
                h = UltCena.chao(ancora, o.x + cx * rz + z * rx, o.z - cx * rx + z * rz, pe.y);
                temPiso = true;
                caixa[0] = Math.min(caixa[0], h);
                caixa[1] = Math.max(caixa[1], h);
                caixa[2] = Math.min(caixa[2], cx);
                caixa[3] = Math.max(caixa[3], cx);
            } else {
                // it joins the next one that has dust instead of diving to nowhere
                cx = i == 0 ? 12 * k : piso[i * 3 - 3];
                h = i == 0 ? pe.y : piso[i * 3 - 2];
            }
            piso[i * 3] = cx;
            piso[i * 3 + 1] = h;
            piso[i * 3 + 2] = quanto;
        }
    }

    void acerta(Vec3 p, double agora) {
        tempo(agora);
        bateu = t;
        bateuEm = rel(p);
        if (pancadas.size() < 9) {
            pancadas.add(new Susano.Pancada(t, bateuEm, 4.6f, .42f, d, .5f, 2.2f + pancadas.size()));
        }
    }

    // Something wiped it out in flight.
    void apaga(double agora) {
        tempo(agora);
        if (saiu >= 0 && apagou < 0) {
            apagou = t;
            float z = vel * hd * (t - saiu);
            for (int i = 0; i < PISOS; i++) {
                if (i * passo > z) {
                    piso[i * 3 + 2] = 0;
                }
            }
        }
    }

    // A block of the world went away: was it the crescent? Then some of them fly.
    void bloco(BlockPos p, BlockState era) {
        if (saiu < 0 || t - saiu > alcance / vel + .3f || voo.quantas() >= VOAM || !era.canOcclude() || dado.f() > .16f) {
            return;
        }
        Vector3f r = rel(Vec3.atCenterOf(p)), q = new Vector3f(r).sub(o);
        float z = q.dot(d);
        if (z < -10 || z > 118 || Math.abs(q.dot(n)) > 3 || Math.abs(q.dot(a)) > MEIA * k + 1) {
            return;
        }
        float lado = q.x * rz - q.z * rx, s = (lado > 10 * k ? 1 : -1) * (1 + 6 * dado.f()), f = 6 + 16 * dado.f(), cima = dado.f();
        voo.poe(ancora, era, r, new Vector3f(s * rz + f * rx, 7 + 12 * cima * cima, -s * rx + f * rz), t + .03f * dado.f(), dado.f() < .45f ? 1 : .35f + .45f * dado.f());
    }

    // ---------- the frame ----------

    @Override
    void poseCortou(double agora) {
        if (saiu < 0) {
            corta(agora);
        }
    }

    @Override
    float fim() {
        return saiu < 0 ? t + 5 : saiu + Math.max(alcance / vel + .4f, temPiso ? 4.3f : 3);
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(SusanooCorte.SKILL);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SusanooCorte.SKILL);
    }

    @Override
    Vec3 centro() {
        return saiu < 0 ? mundo(pe) : ancora.add(o.x + d.x * 20, o.y + d.y * 20, o.z + d.z * 20);
    }

    private float forma() {
        float g = t * 20;
        return su(g / 5) * (1 - su((g - golpe - 17) / 11)) * corta;
    }

    private Vector3f olhar() {
        Entity e = entidade();
        return e == null ? new Vector3f(rx, 0, rz) : e.getViewVector(UltCena.parcial()).toVector3f();
    }

    private float some() {
        float q = t - saiu;
        return Math.max(su((q - alcance / vel + .25f) / .3f), apagou < 0 ? 0 : su((t - apagou) / .22f));
    }

    @Override
    void quadro(double agora) {
        pe = saiu < 0 || t * 20 < golpe + 28 ? pes() : pe;
        if (saiu < 0) {
            rumoDe(entidade());
            if (t * 20 > golpe + 16) {
                corta(agora);
            }
        }
        float form = forma(), q = saiu < 0 ? -1 : t - saiu, z = vel * Math.max(0, q);
        voo.anda(ancora, t, dt);
        v.set("uDark", .62f * form);
        volLiga = false;
        if (q < 0) {
            poe("uBola", SusanooArm.swordPose(pe, olhar(), t * 20, golpe, 1).wrist());
            v.set("uBr", 1.4f).set("uLuz", .7f * form).set("uAlc", 6).set("uLuz2", 0);
            return;
        }
        float ate = Math.min(z, 120), perto = Math.min(z * .8f, 44);
        v.set("uBola", o.x + d.x * ate, o.y + 1 + d.y * ate, o.z + d.z * ate).set("uBr", 9).set("uLuz", 1.15f * (1 - su((q - .9f) / .7f)) * (apagou < 0 ? 1 : 1 - some())).set("uAlc", 15);
        v.set("uBola2", o.x + d.x * perto + rz * 12 * k, o.y - .4f + d.y * perto, o.z + d.z * perto - rx * 12 * k).set("uCorL2", 1, .60f, .18f).set("uAlc2", 13).set("uLuz2", temPiso ? .7f * exp(-q * 1.6f) : 0);
        float resta = 1 - su((q - 2.6f) / 1.6f);
        if (temPiso && q > .03f && resta > .01f) {
            volLiga = true;
            float zh = z * hd, zz = Math.min(zh, passo * 23), mx = (caixa[2] + caixa[3]) / 2, m = (3 + zz) / 2;
            v.set("uOg", o.x, 0, o.z).set("uPi", piso).set("uPy", caixa).set("uPs", passo, vel * hd).set("uPo", zh, q, resta, 3)
                    .set("uVS", o.x + mx * rz + m * rx, (caixa[0] + caixa[1]) / 2 + 2, o.z - mx * rx + m * rz, zz / 2 + 18 + (caixa[3] - caixa[2]) / 2 + (caixa[1] - caixa[0]) / 2)
                    .set("uPiso", caixa[0] - 6);
        }
        if (q < .4f) {
            Tinta.dobra(mundo(o), 18, .8 * (1 - q / .4), 2, eo(q / .4f, 2));
        }
        if (q > .03f && some() < 1) {
            Tinta.dobra(ancora.add(o.x + d.x * z, o.y + d.y * z, o.z + d.z * z), 24 * k, .30 * (1 - some()), 2, .92);
        }
        if (bateu >= 0 && t - bateu < .35f) {
            float s = (t - bateu) / .35f;
            Tinta.dobra(mundo(bateuEm), 10, .6 * (1 - s), 2, eo(s, 2));
        }
    }

    @Override
    boolean blocos(Vec3 cam) {
        voo.desenha(ancora, cam, t);
        return voo.quantas() > 0;
    }

    @Override
    void malhas() {
        solidas = true;
        pancadas.forEach(p -> p.desenha(this));
        float q = saiu < 0 ? -1 : t - saiu, some = some(), form = forma();
        if (q > 0 && some < 1) {
            crescente(q, some);
        }
        boolean eu = primeiraPessoa();
        if (form > .001f) {
            float g = saiu < 0 ? Math.min(t * 20, golpe) : golpe + q * 20;
            SusanooArm.Pose p = SusanooArm.swordPose(pe, olhar(), g, golpe, 1);
            Susano.desenha(this, p, null, true, form * 17, eu ? .35f : 1, q > 0 ? exp(-q * 6) : .25f * su(t * 20 / golpe), form * (eu ? .35f : 1));
        }
        if (q > 0 && q < .55f) {
            leque(q, eu ? .3f : 0);
        }
    }

    private void crescente(float q, float some) {
        if (lua == null) {
            int ns = 116, nc = 20, o = 0;
            float[] p = new float[(ns + 1) * (nc + 1) * 3];
            for (int i = 0; i <= ns; i++) {
                for (int j = 0; j <= nc; j++) {
                    float s = i * 2f / ns - 1;
                    p[o++] = s * (1.25f - .25f * Math.abs(s));
                    p[o++] = j * 6.2831855f / nc;
                    o++;
                }
            }
            lua = new Mesh(Susano.malha(ns, nc, 1)).data(0, 3, p);
            int rs = 84, rv = 28;
            float[] r = new float[(rs + 1) * (rv + 1) * 6];
            o = 0;
            for (int l = -1; l <= 1; l += 2) {
                for (int i = 0; i <= rs; i++) {
                    for (int j = 0; j <= rv; j++) {
                        r[o++] = i * 2f / rs - 1;
                        r[o++] = j / (float) rv;
                        r[o++] = l;
                    }
                }
            }
            rasto = new Mesh(Susano.malha(rs, rv, 2)).data(0, 3, r);
        }
        float z = Math.min(vel * q, alcance), ta = mx(.42f, 1, eo(q / .16f, 2.4f)) * k;
        Vals w = new Vals().set("uM", o.x + d.x * z, o.y + d.y * z, o.z + d.z * z).set("uA", a.x, a.y, a.z).set("uD", d.x, d.y, d.z).set("uNn", n.x, n.y, n.z)
                .set("uLen", Math.min(26, 2 + z * .7f)).set("uLu", ta, some, .17f + .0016f * z, q);
        desenha("madara_lua", lua, 0, UltGl.FUNDO, w);
        w.set("uLu", ta, some, 0, q);
        desenha("madara_lua", lua, 0, UltGl.SOLIDA, w);
        desenha("madara_rasto", rasto, 0, UltGl.ALFA, w);
    }

    // All the blade went over, from where it is back to where it was.
    private void leque(float q, float menos) {
        Vector3f olha = olhar();
        float g = golpe + q * 20;
        int at = 0;
        for (int i = 0; i <= LA; i++) {
            float u = i / (float) LA;
            SusanooArm.Pose p = q > .2f ? SusanooArm.swordAt(pe, olha, mx(1.4f, -2.1f, (float) Math.pow(u, 1.1)), 1)
                    : SusanooArm.swordPose(pe, olha, Math.max(golpe, g - (g - golpe) * u), golpe, 1);
            for (int j = 0; j <= LR; j++) {
                Vector3f c = new Vector3f(p.bladeBase()).lerp(p.tip(), j / (float) LR);
                leque[at++] = c.x;
                leque[at++] = c.y;
                leque[at++] = c.z;
            }
        }
        if (folha == null) {
            float[] uv = new float[(LA + 1) * (LR + 1) * 2];
            for (int i = 0; i < uv.length / 2; i++) {
                uv[i * 2] = i / (LR + 1) / (float) LA;
                uv[i * 2 + 1] = i % (LR + 1) / (float) LR;
            }
            folha = new Mesh(Susano.malha(LA, LR, 1)).data(0, 3, leque).data(2, 2, uv);
        }
        folha.change(0, leque.length);
        desenha("madara_leque", folha, 0, UltGl.ALFA, new Vals().set("uLe", Math.max(menos, su((q - .10f) / .45f)), 0));
    }

    @Override
    void livra() {
        super.livra();
        if (folha != null) {
            folha.free();
        }
    }

    @Override
    void camera(Lente c, float n) {
        float q = saiu < 0 ? -1 : t - saiu, a = n * lento(t / .6f) * (q < 0 ? 1 : 1 - lento((q - 1.6f) / 1.4f));
        c.d = 4 + 6.5f * a;
        c.lado = .95f + 3.4f * a;
        c.alto = .15f + 5.4f * a;
        c.fov = 70 + (q < 0 ? 0 : 12 * n * su(q / .08f) * (1 - su((q - .35f) / 1.1f)));
    }
}
