// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.ArrayList;
import java.util.List;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.starkinhon.battlegroundsmod.client.fx.RoxoRenderer.Irr;
import com.starkinhon.battlegroundsmod.client.fx.WorldBlocks;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

// Gojo's Unlimited Purple (approved preview, forja/gojo-remake/site/golpes/irrestrito.js): the Red goes into the parked Blue,
// the two forces wind into each other until they are one point, the Purple is born of it boiling, and the blast is a wall of
// energy that tears as it opens and turns to dust over the ground. The sky is the Purple's. He is inside it, untouched.
final class AtoIrrestrito extends AtoGojo {
    private static final int PEDRAS = 110;

    private record Pedra(BlockState bloco, Vector3f de, float quando, float dura, float giro, float g0, float g1, float g2, float tam, int luz) {
    }

    private final Irr irr;
    private final Vector3f c;
    // seconds: the Purple is born, is whole, blows up, the front gets to the edge
    private final float nas, big, boom, dura;
    private final List<Pedra> pedras = new ArrayList<>();
    private final Vals vCaco = new Vals(), vEst = new Vals();
    private float k;
    private boolean temCaco, temEst;

    AtoIrrestrito(Irr irr, int dono, double agora) {
        super("irrestrito", dono, irr.center(), agora);
        this.irr = irr;
        cena = nome;
        c = rel(irr.center());
        nas = irr.implode() / 20;
        big = irr.big() / 20;
        boom = irr.boom() / 20;
        dura = irr.blast() / 20;
        bloom = .34f;
        foco = 1;
        passos = 1;
        v.set("uAmb", .3f, .24f, .44f).set("uFogE", .2f, .11f, .33f).set("uFog", 112, 172).set("uQ1", .16f, .02f, .4f).set("uQ2", .5f, .12f, .95f)
                .set("uImp", c.x, c.y, c.z).set("uC", c.x, c.y, c.z).set("uMa", 1).set("uLuz2", 0).set("uAlc2", 1);
        vCaco.set("uNo", .3f, .95f, -.2f).set("uJu", 1).set("uEx", -1).set("uChao", -400);
        vEst.set("uC1", .6f, .16f, 1.1f).set("uC2", 1.3f, 1.1f, 1.4f).set("uModo", 2).set("uNo", 0, 1, 0).set("uQt", 1).set("uAlcF", 30).set("uTamF", .16f);
        arranca();
    }

    // What is round it when it closes is pulled off the ground and into it.
    private void arranca() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        UltGl.Sorte r = new UltGl.Sorte(12);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < PEDRAS * 8 && pedras.size() < PEDRAS; i++) {
            float y = r.f() * 2 - 1, a = r.f() * 6.283f, l = irr.raio() * (float) Math.cbrt(r.d()), h = (float) Math.sqrt(1 - y * y) * l;
            Vector3f q = new Vector3f(c.x + (float) Math.cos(a) * h, c.y + y * l, c.z + (float) Math.sin(a) * h);
            p.set(ancora.x + q.x, ancora.y + q.y, ancora.z + q.z);
            if (!level.isLoaded(p)) {
                continue;
            }
            BlockState b = level.getBlockState(p);
            if (b.isAir() || !b.getFluidState().isEmpty()) {
                continue;
            }
            // one of the skin: what is buried has nowhere to come out of
            BlockPos cima = p.above();
            if (level.getBlockState(cima).isSolidRender(level, cima)) {
                continue;
            }
            float solta = .05f + .4f * r.f() + .02f * q.distance(c);
            pedras.add(new Pedra(b, q, solta, Math.min(.75f + .55f * r.f(), Math.max(.25f, nas + .25f - solta)), 1.6f + 1.9f * r.f(), r.f() * 9, r.f() * 9, r.f() * 9,
                    .55f + .45f * r.f(), LevelRenderer.getLightColor(level, cima)));
        }
    }

    @Override
    boolean mostra(Object fonte) {
        return fonte == irr;
    }

    @Override
    boolean camada() {
        return false;
    }

    @Override
    boolean naFila() {
        return true;
    }

    @Override
    float vale() {
        return 1;
    }

    @Override
    float peso() {
        return 1 - su((k - boom - 4.4f) / .8f);
    }

    @Override
    boolean cobre(String skill) {
        return skill.equals("gojo.roxo");
    }

    @Override
    float fim() {
        return INI + boom + 5.4f;
    }

    @Override
    boolean ceuFica() {
        return true;
    }

    @Override
    boolean semCamera() {
        return true;
    }

    private float onda() {
        return k < boom ? 0 : irr.reach() * eo((k - boom) / dura, 3);
    }

    @Override
    void quadro(double agora) {
        k = (float) (agora - irr.born() / 20.0);
        float im = cl(k / nas, 0, 1), rr = irr.radiusAt(k * 20), b = onda(), a = k - boom, ra = irr.azulR(), t = k + 4;
        boolean junta = k < nas;
        // the sky: red and blue meeting, one purple when they are one; the blast opens the clouds in a circle
        Entity e = entidade();
        if (rx == 0 && rz == 1 && e != null) {
            Vector3f p = rel(e.getPosition(UltCena.parcial()));
            rumo(c.x - p.x, c.z - p.z);
        }
        v.set("uDark", .86f * su((k + .15f) / .85f) * (1 - su((a - 2) / 3))).set("uJunta", su((k - .1f) / .8f)).set("uLat", rz, 0, -rx)
                .set("uFenda", c.x, c.z, a > 0 ? 1.7f * irr.reach() * eo(a / 2.2f, 2.4f) : 0, 0).set("uClar", a > 0 ? exp(-a * .9f) : 0);
        v.set("uBrasa", a > 0 && !solido(new Vector3f(c.x, c.y - irr.raio() * .5f, c.z)) ? .55f * su(a / .5f) * (1 - su((a - 1.6f) / 3.4f)) : 0).set("uR", irr.reach());

        // the two forces and what comes of them
        float bola = k < .15f ? mx(ra, ra * 1.35f, eo(k / .15f, 3)) : mx(ra * 1.35f, .25f, su((k - .15f) / (nas - .15f)));
        float gi = t * 2.6f + 8.1f * im * im + im * 1.5f + Math.max(0, k - nas) * 4;
        v.set("uO", c.x, c.y, c.z, bola).set("uSo", junta ? 1 : 0).set("uGi", gi).set("uQu", t * 1.9f)
                .set("uIm", Math.max(im, .001f), mx(13, .8f, (float) Math.pow(im, 2.4)), junta ? su(im / .12f) : 0, 1)
                .set("uRx", k < boom ? rr * 1.14f : 0, k < big ? .4f * (1 - su((k - nas) / .4f)) : .3f * su((k - big) / .3f), 1 + .8f * su((k - big) / .3f), 0);
        float li = cl(a / dura, 0, 1), som = a < 0 ? 0 : 1 - su((a - 2) / 2.4f);
        v.set("uBl", a < 0 ? 0 : Math.max(irr.raio(), b), li, som, .03f * (float) Math.pow(1 - li, 1.5) + .0022f * som);
        // he stands in it untouched: the energy runs round him
        if (e != null) {
            Vector3f p = rel(e.getPosition(UltCena.parcial())).add(0, 1, 0);
            float longe = p.distance(c), chega = longe < irr.reach() ? boom + dura * (1 - (float) Math.cbrt(1 - longe / irr.reach())) : 1.0e6f;
            v.set("uGo", p.x, p.y, p.z, su((k - chega + .12f) / .12f) * (1 - su((k - chega - .3f) / .4f)));
        } else {
            v.set("uGo", 0, 1.0e5f, 0, 0);
        }
        volLiga = a < 0 || som > 0;
        v.set("uVS", c.x, c.y, c.z, a >= 0 ? Math.max(irr.raio(), b) + 3 : junta ? 17 : rr * 3);

        // the Blue's rubble is crushed with it
        temCaco = junta;
        vCaco.set("uO", c.x, c.y, c.z, bola).set("uK", t + 3 * im * im).set("uLo", 1 - im);
        temEst = k > nas && k < nas + 1;
        vEst.set("uIda", k - nas).set("uO", c.x, c.y, c.z, .5f);

        // light: from red over blue to purple
        float pul = 1 + .05f * s(t * 17), m = su(im * 1.3f);
        v.set("uBola", c.x, c.y + (a > 0 ? 10 : 0), c.z).set("uCorL", mx(.9f, .52f, m), mx(.12f, .16f, m), mx(.5f, 1, m));
        if (junta) {
            v.set("uLuz", (1.1f + .5f * im) * pul).set("uAlc", mx(18, 30, im)).set("uBr", 1);
        } else if (a < 0) {
            v.set("uLuz", 1.25f * pul).set("uAlc", 14 + rr).set("uBr", rr);
        } else {
            v.set("uLuz", 2.1f * exp(-a * 1.15f)).set("uAlc", 70).set("uBr", 6);
        }

        // the space
        if (junta) {
            dobra(c, mx(9, 15, im), .4f * su(im / .2f), 1, k);
            dobra(c, 5, .7f * im, 2, k);
        } else if (a < 0) {
            dobra(c, rr * 1.7f, .5f, 2, k);
        } else if (b < .26f * irr.reach()) {
            dobra(c, Math.max(rr, b) * 1.35f, .8f, 0, a);
        }
    }

    @Override
    boolean blocos(Vec3 cam) {
        if (pedras.isEmpty() || k < 0 || k > nas + .3f) {
            return false;
        }
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource source = mc.renderBuffers().bufferSource();
        PoseStack pose = new PoseStack();
        boolean fez = false;
        for (Pedra o : pedras) {
            float u = (k - o.quando) / o.dura;
            if (u <= 0 || u >= 1) {
                continue;
            }
            fez = true;
            float q = u * u * (1.6f - .6f * u), s = o.tam * (1 - u * u * u * u);
            Vector3f p = new Vector3f(o.de).sub(c).rotateY(o.giro * q * 1.3f).mul(1 - q).add(c);
            pose.pushPose();
            pose.translate(ancora.x + p.x - cam.x, ancora.y + p.y + 1.4 * Math.sin(u * Math.PI) * (1 - u) - cam.y, ancora.z + p.z - cam.z);
            pose.mulPose(new Quaternionf().rotationXYZ(o.g0 * u, o.g1 * u, o.g2 * u));
            pose.scale(s, s, s);
            pose.translate(-.5, -.5, -.5);
            WorldBlocks.single(mc.getBlockRenderer(), o.bloco, pose, source, o.luz);
            pose.popPose();
        }
        source.endBatch();
        return fez;
    }

    @Override
    void malhas() {
        if (temCaco) {
            solidas = true;
            desenha("gojo_caco", cacos(480, 41), 480, UltGl.SOLIDA, vCaco);
        }
    }

    @Override
    void frente() {
        if (temEst) {
            desenha("gojo_fagulha", fagulhas(90, 27), 90, UltGl.ALFA, vEst);
        }
    }
}
