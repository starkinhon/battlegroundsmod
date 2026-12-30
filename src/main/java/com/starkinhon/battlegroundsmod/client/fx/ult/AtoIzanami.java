// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.boss.SoulBoss;
import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// Madara's Izanami (Shift+X), as in the approved preview (forja/madara-remake/site/golpes/izanami.js). While it records only his eye
// stays lit (nothing of the world is repainted: it lasts 30 seconds). Then the world stops and loses its colour, ink comes out of
// the eye and closes round the place, and everybody goes back along the ribbon of where they went, through the shapes they left.
final class AtoIzanami extends AtoMadara {
    static final String SKILL = "madara.izanami";
    private static final int GENTE = 5, ECOS = 6;

    private static final class Rasto {
        final LivingEntity quem;
        final List<Vec3> onde = new ArrayList<>();
        final List<Olhos.Eco> ecos = new ArrayList<>();
        final Olhos.Fita fita;
        final int desde;
        int cada = 16;
        Vec3 ultimo;
        double andou;

        Rasto(LivingEntity quem, int desde, float sem) {
            this.quem = quem;
            this.desde = desde;
            fita = new Olhos.Fita(sem);
        }

        void anda(int tick) {
            Vec3 p = quem.position();
            if (!onde.isEmpty()) {
                andou += p.distanceTo(onde.get(onde.size() - 1));
            }
            onde.add(p);
            if ((ultimo == null || ultimo.distanceToSqr(p) > 5) && (ecos.isEmpty() || tick - ecos.get(ecos.size() - 1).tick >= cada)) {
                ultimo = p;
                ecos.add(Olhos.eco(quem.getId(), tick, p));
                if (ecos.size() > ECOS) {
                    // a long fight: fewer of them, further apart
                    for (int i = ecos.size() - 2; i > 0; i -= 2) {
                        ecos.remove(i).livra();
                    }
                    cada *= 2;
                }
            }
        }

        Vec3 em(float tick) {
            float i = cl(tick - desde, 0, onde.size() - 1);
            Vec3 a = onde.get((int) i), b = onde.get(Math.min(onde.size() - 1, (int) i + 1));
            return a.lerp(b, i - (int) i);
        }
    }

    // A piece of a block on its way back to where it was.
    private record Volta(BlockState bloco, BlockPos p, float chega, Vector3f v, float s, float g, int luz) {
    }

    private final List<Rasto> rastos = new ArrayList<>();
    private final List<Volta> voam = new ArrayList<>();
    private final Olhos.Fita anel = new Olhos.Fita(2.7f);
    private final UltGl.Sorte dado = new UltGl.Sorte(37);
    private final Vec3 meio;
    private int tick, vieram;
    private float dura = 32, para = -1, volta = -1, acabou = -1, leva = 3;
    private Vector3f olho = new Vector3f();

    AtoIzanami(int dono, Vec3 pes, double agora) {
        super("izanami", dono, pes, agora);
        meio = pes;
        bloom = .15f;
        v.set("uCorL", 1, .12f, .07f).set("uAmb", .62f, .42f, .44f).set("uFogE", .42f, .34f, .36f).set("uDes", .3f).set("uCeu1", .16f, .05f, .07f).set("uCeu2", .16f, .05f, .07f).set("uCeuF", .45f);
    }

    boolean espera() {
        return !cortado() && acabou < 0;
    }

    void grava(int ticks) {
        dura = t + ticks / 20f + 3;
    }

    // The world stops: the camera goes to his eyes.
    void para() {
        if (para >= 0) {
            return;
        }
        para = t;
        cameraSolta = -1;
        dura = t + 12;
        Vec3 o = mundo(olho());
        ScreenFx.radialBlur(o, .3f, 5);
        Tinta.treme(o, .10, 8);
    }

    void volta(int ticks) {
        para();
        volta = t;
        leva = Math.max(1, ticks) / 20f;
        dura = t + leva + 3;
    }

    // Its own way back starts now, or it is over (the server dropped it).
    boolean poupa() {
        if (para < 0 || volta >= 0) {
            return false;
        }
        dura = t + .4f;
        return true;
    }

    void acaba() {
        if (acabou < 0 && para >= 0) {
            acabou = t;
            Vec3 o = mundo(olho());
            ScreenFx.radialBlur(o, .4f, 6);
            Tinta.treme(o, .16, 7);
        }
    }

    // A client tick of the recording.
    void grava() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || para >= 0 || cortado()) {
            return;
        }
        if (tick % 10 == 0 && rastos.size() < GENTE) {
            List<LivingEntity> l = level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(meio, 90, 90, 90), e -> !e.isSpectator() && e.isAlive());
            // him, the people and the bosses first
            l.sort((x, y) -> Double.compare(ordem(x), ordem(y)));
            for (LivingEntity e : l) {
                if (rastos.size() < GENTE && rastos.stream().noneMatch(r -> r.quem == e)) {
                    rastos.add(new Rasto(e, tick, 5.1f + 2.8f * rastos.size()));
                }
            }
        }
        for (Rasto r : rastos) {
            r.anda(tick);
        }
        tick++;
    }

    private double ordem(LivingEntity e) {
        return (e.getId() == dono ? -2.0e6 : e instanceof Player || e instanceof SoulBoss ? -1.0e6 : 0) + e.distanceToSqr(meio);
    }

    // A block changed here (LevelRendererMixin): one that came back brings a piece flying in.
    void bloco(BlockPos p, BlockState era, BlockState vira) {
        ClientLevel level = Minecraft.getInstance().level;
        if (volta < 0 || acabou >= 0 || level == null || !era.getCollisionShape(level, p).isEmpty() || vira.getCollisionShape(level, p).isEmpty() || voam.size() >= 110
                || dado.f() > 14f / (14 + vieram++)) {
            return;
        }
        float a = dado.f() * 6.283f, h = 2 + 5 * dado.f();
        voam.add(new Volta(vira, p.immutable(), t + .3f + .35f * dado.f(), new Vector3f((float) Math.cos(a) * h, 9 + 7 * dado.f(), (float) Math.sin(a) * h), .3f + .45f * dado.f(), dado.f() * 6 - 3,
                LevelRenderer.getLightColor(level, p.above())));
    }

    @Override
    void poseCortou(double agora) {
        // what he does with his body meanwhile is nothing to it
    }

    @Override
    boolean quieto() {
        return t > 2.2f && para < 0;
    }

    @Override
    float fim() {
        return acabou >= 0 ? acabou + 1.5f : dura;
    }

    @Override
    boolean minha(String skill) {
        return skill.startsWith("madara.izanami");
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals(SKILL);
    }

    private Vector3f olho() {
        org.joml.Matrix4f m = Olhos.rosto(this, dono);
        if (m != null) {
            olho = m.transformPosition(new Vector3f(0, 2, 4.6f));
        } else if (entidade() != null) {
            olho = rel(entidade().getEyePosition(UltCena.parcial())).add(rx * .28f, 0, rz * .28f);
        }
        return olho;
    }

    private float parado() {
        return para < 0 ? 0 : su((t - para) / .3f) * (acabou < 0 ? 1 : 1 - su((t - acabou) / .3f));
    }

    // The tick of the recording the world is at (Izanami.stop runs them back on this same curve).
    private float agora() {
        if (volta < 0) {
            return tick - 1;
        }
        return acabou >= 0 ? 0 : (tick - 1) * (1 - su((t - volta) / leva));
    }

    @Override
    void quadro(double agora) {
        Vector3f o = olho();
        float c = para < 0 ? -1 : t - para, par = parado(), f = acabou < 0 ? -1 : t - acabou, w = volta < 0 ? -1 : t - volta;
        v.set("uCinza", .93f * par).set("uDark", .28f * su((t - .3f) / .6f) * (1 - su((t - 1.2f) / .6f)) + .55f * par);
        v.set("uBola", o.x, o.y, o.z).set("uBr", .2f).set("uAlc", 3.2f).set("uLuz", quieto() ? 0 : .34f * aceso() * (c < 0 ? 1 : 1.3f));
        v.set("uVento", w > 0 && f < 0 ? -.55f * su(w / .4f) : 0);
        if (c > 0 && c < .6f) {
            Tinta.dobra(mundo(o), 22, .55 * (1 - c / .6), 2, eo(c / .6f, 2));
        }
        if (f > 0 && f < .5f) {
            Tinta.dobra(mundo(o), 20, .6 * (1 - f / .5), 2, eo(f / .5f, 2));
        }
        if (w > 0) {
            voam.removeIf(x -> t > x.chega);
        }
    }

    private float aceso() {
        return su((t - .35f) / .2f) * (.45f + .55f * Math.max(1 - su((t - 1.3f) / .4f), parado())) * (acabou < 0 ? 1 - su((t - dura + .5f) / .4f) : 1 - su((t - acabou - .35f) / .5f));
    }

    @Override
    void malhas() {
        solidas = !quieto();
        float c = para < 0 ? -1 : t - para, w = volta < 0 ? 0 : Math.max(0, t - volta), f = acabou < 0 ? -1 : t - acabou, k = (c - .72f) / .07f;
        float giro = c < 0 ? 2 * eo((t - .35f) / .8f, 3) : 2 - 9 * eo((c - .95f) / 1.3f, 2.4f) * su((c - .9f) / .1f) - 6 * su(w / leva) * cl(w / leva, 0, 1);
        float abre = (t < .35f ? mx(1, .08f, su((t - .15f) / .15f)) : mx(.08f, .78f, eo((t - .35f) / .14f, 3))) * (1 - .92f * exp(-k * k)) * (f < 0 ? 1 : 1 - .9f * su((f - .15f) / .15f) * (1 - su((f - .75f) / .2f)));
        Olhos.desenha(this, dono, Math.max(.003f, aceso()), giro, abre);
        if (c < 1.5f) {
            return;
        }
        // the noose: out of the eye, round the place, and back into it at the end
        float l = su((c - 1.55f) / .9f), rec = f < -.35f || acabou < 0 && w < leva - .35f ? 0 : eo((acabou < 0 ? w - leva + .35f : f + .35f) / .5f, 2), gi = -w * 1.5f;
        if (rec < 1) {
            Vector3f o = olho, p0 = pes();
            anel.desenha(this, i -> {
                float u = Olhos.Fita.u(i), a = -1.5708f + gi + u * l * 6.45f, r = mx(11.5f, .1f, rec) * (1 + .05f * (float) Math.sin(a * 3 + 1));
                Vector3f p = new Vector3f(p0.x + (float) Math.cos(a) * r, 0, p0.z + (float) Math.sin(a) * r);
                p.y = Math.max(p0.y, Math.min(p0.y + 6, UltCena.chao(ancora, p.x, p.z, p0.y))) + 1.1f + .9f * (float) Math.sin(a * 2 + w) + 1.4f * u;
                return p.lerp(o, rec * rec);
            }, u -> .34 * Math.pow(Math.sin(Math.PI * (.03 + .94 * u)), .5) * (1 - .6 * rec), .75f, 0);
        }
        Vec3 ver = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        float s = agora(), ap = eo((c - 1.5f) / .8f, 2);
        for (Rasto r : rastos) {
            if (r.andou > 3 && s > r.desde + 2) {
                float de = Math.max(r.desde, s - Math.min(s - r.desde, 170) * ap);
                fita(r, de, s);
            }
            for (int i = 0; i < r.ecos.size(); i++) {
                Olhos.Eco e = r.ecos.get(i);
                if (e.perto(r.quem.position(), 1.3) || e.perto(ver, 2)) {
                    continue;
                }
                // eaten in a third of a second as time gets to it, whatever the pace
                float vai = volta < 0 ? 0 : su((e.tick - s) / Math.max(3, tick * .11f) + .1f);
                e.desenha(this, su((c - 1.7f - .07f * (r.ecos.size() - i)) / .35f), vai);
            }
        }
    }

    private void fita(Rasto r, float de, float s) {
        r.fita.desenha(this, i -> rel(r.em(mx(de, s, Olhos.Fita.u(i)))).add(0, r.quem.getBbHeight() * .6f, 0), u -> .15 * Math.pow(Math.sin(Math.PI * (.05 + .9 * u)), .6), .9f, 0);
    }

    @Override
    boolean blocos(Vec3 cam) {
        if (voam.isEmpty()) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        for (Volta o : voam) {
            float q = o.chega - t;
            pose.pushPose();
            pose.translate(o.p.getX() + .5 + o.v.x * q - cam.x, o.p.getY() + .5 + o.v.y * q - 10 * q * q - cam.y, o.p.getZ() + .5 + o.v.z * q - cam.z);
            pose.mulPose(new Quaternionf().rotationXYZ(q * o.g * 2, q * o.g, q * 2));
            pose.scale(o.s, o.s, o.s);
            pose.translate(-.5, -.5, -.5);
            WorldBlocks.single(mc.getBlockRenderer(), o.bloco, pose, source, o.luz);
            pose.popPose();
        }
        source.endBatch();
        return true;
    }

    @Override
    void livra() {
        super.livra();
        anel.livra();
        for (Rasto r : rastos) {
            r.fita.livra();
            r.ecos.forEach(Olhos.Eco::livra);
        }
    }

    @Override
    void camera(Lente l, float n) {
        if (para < 0) {
            return;
        }
        float a = n * lento((t - para - 1.75f) / .8f) * (acabou < 0 ? 1 : 1 - lento((t - acabou) / 1.2f));
        l.d = 4 + 3 * a;
        l.lado = .95f + 1.6f * a;
        l.alto = .15f + 1.5f * a;
    }
}
