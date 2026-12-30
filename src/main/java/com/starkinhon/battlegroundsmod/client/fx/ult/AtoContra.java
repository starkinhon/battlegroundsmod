// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.SusanooArm;
import com.starkinhon.battlegroundsmod.power.powers.uchiha.Susanoo;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// Madara's counter (C) as in the approved preview (forja/madara-remake/site/golpes/contra.js). The server says when he guards,
// grabs, squeezes and throws (SusanooArm.update); where the arm is every frame is SusanooArm's own business, as it always was.
final class AtoContra extends AtoMadara {
    private final List<Susano.Pancada> pancadas = new ArrayList<>();
    // this scene's time of each, -1 until then
    private float pegou = -1, joga = -1, fim = -1, caiu = -1, bate = -9;
    private int apertos, alvo = -1;
    private Vector3f onde = new Vector3f();
    private float raioBate, forcaBate;
    private SusanooArm.Quadro braco;

    AtoContra(int dono, Vec3 pes, double agora) {
        super("contra", dono, pes, agora);
        bloom = .17f;
        v.set("uCorL", .10f, .36f, 1).set("uAmb", .42f, .48f, .80f).set("uFogE", .16f, .20f, .42f).set("uDes", .3f).set("uCeu1", .13f, .17f, .42f).set("uCeu2", .03f, .04f, .16f)
                .set("uCeuF", .9f);
        Tinta.anel(pes, 1.1, 3.4, .7);
    }

    boolean espera() {
        return fim < 0 && joga < 0 && !cortado();
    }

    void fase(int qual, int target, double agora) {
        tempo(agora);
        pe = pes();
        rumoDe(entidade());
        switch (qual) {
            case SusanooArm.GRAB -> {
                alvo = target;
                pegou = t;
                pancada(la(0, 2, 3.2f), 3, .42f, new Vector3f(rx, 0, rz), -.55f, 9, .7f);
                clarao();
                ScreenFx.radialBlur(mundo(onde), .3f, 5);
            }
            case SusanooArm.HIT -> {
                pancada(meioDoAlvo(), 1.7f + .1f * Math.min(4, apertos), .30f, new Vector3f(rx * .2f, 1, rz * .2f).normalize(), 0, 4.5f + .15f * apertos, .37f);
                if (++apertos == golpes()) {
                    ScreenFx.impactFrame(new int[] {23}, 1, 0xFFFFFF, mundo(onde), 0);
                }
            }
            case SusanooArm.THROW -> {
                joga = t;
                pancada(meioDoAlvo(), 2.7f, .30f, new Vector3f(rx, -.08f, rz).normalize(), .6f, 9, .75f);
                clarao();
                ScreenFx.radialBlur(mundo(onde), .4f, 6);
            }
            case SusanooArm.END -> fim = fim < 0 ? t : fim;
            default -> {
            }
        }
    }

    private static int golpes() {
        return com.starkinhon.battlegroundsmod.skill.SkillSpecs.get(Susanoo.SKILL, com.starkinhon.battlegroundsmod.skill.SusanooSpec.class, false).esmagar().golpes();
    }

    private Vector3f meioDoAlvo() {
        Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(alvo);
        return e == null ? la(0, 3.6f, 3.4f) : rel(e.getPosition(UltCena.parcial()).add(0, e.getBbHeight() / 2, 0));
    }

    private void pancada(Vector3f c, float raio, float dura, Vector3f eixo, float puxa, float dobra, float forca) {
        pancadas.add(new Susano.Pancada(t, c, raio, dura, eixo, puxa, .8f + 1.37f * pancadas.size()));
        onde = c;
        bate = t;
        raioBate = dobra;
        forcaBate = forca;
    }

    // Once the black and white is over.
    private void clarao() {
        Vec3 p = mundo(onde);
        Tinta.depois(.1, () -> {
            if (Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p) < 40 * 40) {
                ScreenFx.flash(0x8CCCFF, .16f, 4);
            }
        });
    }

    @Override
    float fim() {
        return joga >= 0 ? Math.max(joga + 1.9f, caiu >= 0 ? caiu + .7f : Math.min(t + 1, joga + 3.2f)) : fim >= 0 ? fim + .8f : t + 5;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("madara.susanoo_guarda") || skill.startsWith("madara.susanoo_agarra");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(Susanoo.SKILL);
    }

    @Override
    Vec3 centro() {
        return mundo(pe);
    }

    @Override
    void quadro(double agora) {
        pe = pes();
        rumoDe(entidade());
        braco = SusanooArm.quadro(dono, ancora);
        if (braco == null && espera() && t > .2f) {
            corta(agora);
        }
        if (joga >= 0 && caiu < 0 && t > joga + .25f) {
            Entity e = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(alvo);
            if (e != null && (e.onGround() || e.horizontalCollision) && t < joga + 3) {
                caiu = t;
                Vec3 p = e.position();
                onde = rel(p).add(0, 1, 0);
                bate = t;
                raioBate = 10;
                forcaBate = .6f;
                if (e.onGround()) {
                    Tinta.anel(p, 1.8, 7, 1.4);
                }
                Tinta.treme(p, .22, 7);
            }
        }
        float form = forma(), s = t - bate, pc = pc();
        v.set("uDark", .55f * form);
        if (braco != null) {
            Vector3f c = new Vector3f(braco.pose().shoulder()).lerp(braco.pose().wrist(), .7f);
            poe("uBola", c);
        }
        v.set("uBr", 1.2f).set("uLuz", form * (.50f + .9f * pc + .04f * (float) Math.sin(t * 19))).set("uAlc", 5.5f);
        if (s >= 0 && s < .32f) {
            Tinta.dobra(mundo(onde), raioBate, forcaBate * (1 - s / .32), 2, eo(s / .32f, 2));
        }
    }

    private float forma() {
        return braco == null ? 0 : braco.form() * corta;
    }

    private float pc() {
        float ultimo = pegou < 0 ? 0 : exp(-(t - bate) * (joga >= 0 ? 9 : 10.5f));
        return joga >= 0 ? .7f * ultimo : ultimo;
    }

    @Override
    void malhas() {
        solidas = true;
        pancadas.forEach(p -> p.desenha(this));
        if (braco != null) {
            float form = forma(), eu = primeiraPessoa() ? .35f : 1;
            Susano.desenha(this, braco.pose(), braco.shield().m(), false, form * 9, eu, pc() * .9f, form * eu);
        }
    }

    @Override
    void camera(Lente c, float n) {
        float volta = joga < 0 ? 0 : lento((t - joga - 1.3f) / 1.1f), z = pegou < 0 ? 0 : lento((t - pegou - .2f) / .4f) * (joga < 0 ? 1 : 1 - lento((t - joga + .1f) / .35f));
        float a = n * lento(t / .7f) * (1 - volta) * (fim < 0 ? 1 : 1 - lento((t - fim) / .6f));
        c.d = 4 + (3.6f - .8f * z) * a;
        c.lado = .95f - 3.5f * a;
        c.alto = .15f + .7f * a;
        c.fov = 70 + (joga < 0 ? 0 : 8 * n * su((t - joga) / .1f) * (1 - su((t - joga - .3f) / .9f)));
    }
}
