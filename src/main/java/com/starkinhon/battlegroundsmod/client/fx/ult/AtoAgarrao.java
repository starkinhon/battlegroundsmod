// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ClientHeights;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.skill.AgarraoSpec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Madara's neck grab (B) as in the approved preview (forja/madara-remake/site/golpes/agarrao.js): strength, no chakra. A sleeve of
// wind and the red of his eyes where he went, stones that float while he holds them, and the earth going up at the slam.
final class AtoAgarrao extends AtoMadara {
    private static Mesh manga, risco, coroa;

    private final float vel, raio;
    private final Voo voo = new Voo(83, 21), sobe = new Voo(84, 6);
    private final UltGl.Sorte dado = new UltGl.Sorte(85);
    // its time when he vanished, came back (with or without them), had them by the neck and slammed them; -1 = not yet
    private float foi = -1, voltou = -1, pegou = -1, bateu = -1;
    private Vector3f de = new Vector3f(), chao = new Vector3f();
    private float andou, sobeu;
    private Matrix4f lugar = new Matrix4f();
    // which way he went, from where he started
    private float dx, dz = 1;

    AtoAgarrao(int dono, Vec3 pes, double agora) {
        super("agarrao", dono, pes, agora);
        AgarraoSpec s = AgarraoSpec.get(false);
        vel = (float) Math.max(.1, s.dash().velocidade()) * 20;
        raio = (float) Math.max(1, s.esmagar().raioCratera());
        bloom = .16f;
        v.set("uCorL", 1, .12f, .06f).set("uAmb", .66f, .54f, .54f).set("uFogE", .34f, .26f, .27f).set("uDes", .25f).set("uCeu1", .30f, .20f, .20f).set("uCeu2", .09f, .05f, .08f)
                .set("uCeuF", .8f);
    }

    boolean espera() {
        return bateu < 0 && !cortado();
    }

    void momento(String qual, Vec3 p, double agora) {
        tempo(agora);
        switch (qual) {
            case "dash" -> {
                foi = t;
                de = pes();
                ScreenFx.radialBlur(p, .3f, 4);
            }
            case "reaparecer" -> voltou = voltou < 0 ? t : voltou;
            case "agarrar" -> {
                anda();
                voltou = voltou < 0 ? t : voltou;
                pegou = t;
                chao = rel(p);
                chao.y = pes().y;
                flutua();
            }
            case "esmagar" -> {
                bateu = t;
                chao = rel(p);
                ScreenFx.radialBlur(p, .5f, 7);
                Tinta.depois(.15, () -> {
                    if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p) < 40 * 40) {
                        ScreenFx.flash(0xFFF2E0, .16f, 4);
                    }
                });
            }
            default -> {
            }
        }
    }

    // The weight of him lifts small stones of the ground; they are all back on it when he slams.
    private void flutua() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || UltCena.coberto()) {
            return;
        }
        for (int i = 0; i < 26; i++) {
            float a = dado.f() * 6.283f, l = 1.7f + 3.6f * (float) Math.sqrt(dado.f()), x = chao.x + (float) Math.cos(a) * l, z = chao.z + (float) Math.sin(a) * l, dura = .85f + .7f * dado.f();
            int bx = Mth.floor(ancora.x + x), bz = Mth.floor(ancora.z + z), y = ClientHeights.noLeaves(level, bx, bz);
            float alto = (float) (y - ancora.y), tam = .10f + .24f * dado.f() * dado.f();
            if (Math.abs(alto - chao.y) < 4) {
                sobe.poe(ancora, level.getBlockState(new BlockPos(bx, y - 1, bz)), new Vector3f(x, alto + tam / 2, z), new Vector3f((dado.f() - .5f) * .3f, 3 * dura, (dado.f() - .5f) * .3f),
                        t + 1.66f - dura, tam);
            }
        }
    }

    // A block of the world went away: some of the crater's fly.
    void bloco(BlockPos p, BlockState era) {
        if (bateu < 0 || t - bateu > .4f || voo.quantas() >= 78 || !era.canOcclude() || dado.f() > .7f) {
            return;
        }
        Vector3f r = rel(Vec3.atCenterOf(p)), q = new Vector3f(r).sub(chao);
        if (q.length() > raio * 1.3f) {
            return;
        }
        q.add(0, 3, 0);
        q.y = Math.abs(q.y) + .8f;
        float cima = dado.f();
        voo.poe(ancora, era, r, q.normalize().mul(6 + 8 * dado.f()).add(0, 3 + 7 * cima * cima, 0), t, dado.f() < .16f ? 1 : .22f + .5f * dado.f());
    }

    // ---------- the frame ----------

    private void anda() {
        if (foi < 0) {
            return;
        }
        Vector3f p = pes(), r = new Vector3f(p).sub(de);
        float l = (float) Math.hypot(r.x, r.z);
        if (l > .3f) {
            andou = l;
            dx = r.x / l;
            dz = r.z / l;
            sobeu = r.y;
        } else {
            dx = rx;
            dz = rz;
        }
        // the page's own place: from where he started, +z the way he went
        lugar = new Matrix4f(dz, 0, -dx, 0, 0, 1, 0, 0, dx, 0, dz, 0, p.x - dx * andou, p.y, p.z - dz * andou, 1);
    }

    @Override
    void poseCortou(double agora) {
        tempo(agora);
        if (foi < 0) {
            corta(agora);
        } else if (pegou < 0 && voltou < 0) {
            voltou = t;
        }
    }

    @Override
    float fim() {
        return bateu >= 0 ? bateu + 3.4f : pegou >= 0 ? pegou + 4 : voltou >= 0 ? voltou + 1.4f : t + 5;
    }

    @Override
    boolean minha(String skill) {
        return skill.equals(AgarraoSpec.ANIM_DASH) || skill.equals(AgarraoSpec.ANIM_GRAB);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(AgarraoSpec.SKILL);
    }

    @Override
    Vec3 centro() {
        return mundo(bateu >= 0 ? chao : pe);
    }

    // since he came back (negative while he runs)
    private float h() {
        return voltou < 0 ? -1 : t - voltou;
    }

    @Override
    void quadro(double agora) {
        pe = pes();
        if (voltou < 0) {
            rumoDe(entidade());
            anda();
            if (foi < 0 && t > 1.2f || foi >= 0 && t > foi + 2.5f) {
                corta(agora);
            }
        }
        // the server sets him down beside them a moment later: the wake goes on to where he is
        if (voltou >= 0 && t - voltou < .3f && bateu < 0) {
            anda();
        }
        float d = foi < 0 ? -1 : t - foi, h = h(), g = pegou < 0 ? -1 : t - pegou, q = bateu < 0 ? -1 : t - bateu;
        voo.anda(ancora, t, dt);
        sobe.anda(ancora, t, dt);
        float pressao = g > 0 ? su(g / 1.3f) * (1 - su(q / .8f)) : 0;
        v.set("uDark", Math.max(.42f * pressao, d > 0 ? .3f * (1 - su(h / .4f)) : 0) * corta);
        v.set("uBola", pe.x + rx * .5f, pe.y + 1.75f, pe.z + rz * .5f).set("uBr", .1f).set("uAlc", 1.5f)
                .set("uLuz", (d > 0 ? .22f : .15f * su(t / .1f)) * (1 - su(((pegou < 0 ? h : q) - .2f) / .5f)) * corta);
        volLiga = false;
        if (d > .02f && q < 0 && d < 1.5f && andou > .5f) {
            volLiga = true;
            passos = 14;
            v.set("uPm", 0).set("uPo", andou + .4f, d, corta, 0).set("uOg", de.x, de.y, de.z).set("uRumo", dx, dz).set("uPl", sobeu / andou, 1)
                    .set("uVS", de.x + dx * andou / 2, de.y + sobeu / 2 + 1, de.z + dz * andou / 2, (float) Math.hypot(andou, sobeu) / 2 + 5).set("uPiso", de.y + Math.min(0, sobeu) - .2f);
        }
        if (q > .01f && q < 2.2f) {
            float k = raio / 5;
            volLiga = true;
            passos = 22;
            v.set("uPm", 1).set("uPo", 0, q, 1, 0).set("uOg", chao.x, chao.y, chao.z).set("uPl", 0, k).set("uVS", chao.x, chao.y + 1, chao.z, 13 * k).set("uPiso", chao.y - 3 * k);
        }
        Vec3 eu = mundo(pe);
        if (d > 0 && d < .25f) {
            Tinta.dobra(mundo(de).add(0, 1.2, 0), 5, .5 * (1 - d / .25), 2, eo(d / .25f, 2));
        }
        if (d > 0 && voltou < 0) {
            Tinta.dobra(eu.add(dx * .6, 1.3, dz * .6), 3.4, .32, 1, 0);
        }
        if (g > 0 && g < .22f) {
            Tinta.dobra(mundo(chao).add(0, 1.7, 0), 5, .45 * (1 - g / .22), 2, eo(g / .22f, 2));
        }
        if (q > 0 && q < .4f) {
            Tinta.dobra(mundo(chao).add(0, .3, 0), 14, .8 * (1 - q / .4), 2, eo(q / .4f, 2));
        }
    }

    @Override
    boolean blocos(Vec3 cam) {
        voo.desenha(ancora, cam, t);
        sobe.desenha(ancora, cam, t);
        return voo.quantas() + sobe.quantas() > 0;
    }

    @Override
    void malhas() {
        solidas = true;
        if (manga == null) {
            manga = Susano.grade(56, 32, 1, 6.2831855f);
            risco = Susano.grade(80, 8, 1, 6.2831855f);
            coroa = Susano.grade(96, 14, 6.2831855f, 1);
        }
        float d = foi < 0 ? -1 : t - foi, h = h(), q = bateu < 0 ? -1 : t - bateu;
        if (q > 0 && q < .55f) {
            float k = raio / 5;
            desenha("madara_coroa", coroa, 0, UltGl.FUNDO, new Vals().set("uC", chao.x, chao.y, chao.z)
                    .set("uCo", (1.6f + 4.6f * eo(q / .4f, 2.4f)) * k, (4 * eo(q / .2f, 2) - 4 * q * q) * k, su((q - .06f) / .46f), 2.7f + q * .6f));
        }
        if (d > .01f && h < .75f && andou > .5f) {
            for (int s = -1; s <= 1; s += 2) {
                desenha("madara_risco", risco, 0, UltGl.SOLIDA, new Vals().mat("uLo", lugar)
                        .set("uOr", andou + .26f, Math.max(.1f, andou - 19) + (h > 0 ? Math.min(12, andou * .63f) * su(h / .7f) : 0), su((h - .05f) / .6f), s));
            }
        }
        if (d > 0 && h < .40f) {
            desenha("madara_vento", manga, 0, UltGl.ALFA, new Vals().mat("uLo", lugar).set("uVe", andou, Math.min(andou + 1.4f, 13), Math.max(1 - su(d / .06f), su((h + .02f) / .36f)), d));
        }
    }

    @Override
    void camera(Lente c, float n) {
        c.fov = foi < 0 ? 70 : 70 + 14 * n * su((t - foi) / .1f) * (1 - su((h() + .04f) / .22f));
    }
}
