// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Cacos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Estalos;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Sopros;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.world.phys.Vec3;

import org.lwjgl.opengl.GL11;

// Shift+Z: Soco Normal. The air of the punch has the shape of the punch: a closed fist carved in steam, dragging a twisted
// tail, 40 blocks a second for 25; the ground opens on both sides when it runs low over it.
final class AtoSocoAr extends AtoSaitama {
    private static final float T0 = INICIO + .25f, VEL = 40, Z0 = 1.2f, Z1 = Z0 + 25, T1 = T0 + 25 / VEL;

    // the fist's own space leans with the punch; the earth's lies on the ground
    private final Palco voo;
    private final Vector3f eixo;
    private final boolean rente;
    private final Mesh caixa = malha(UltGl.cube());
    private final Vals punho = new Vals();
    private final Estalos luzes = peca(new Estalos(this, null, 15));
    private float acertou = 99, onde;

    AtoSocoAr(int id, Vec3 saida, Vec3 dir, double agora) {
        super("sa_normal", "opm.soco_normal", id, saida, agora, T0);
        bloom = .14f;
        v.set("uCorL", 1, .97f, .92f);
        Vec3 d = dir.normalize();
        Palco daqui = Palco.inclinado(this, saida, d);
        voo = Palco.inclinado(this, daqui.mundo(0, -1.65f, -Z0), d);
        eixo = voo.rumo(0, 0, 1);
        double plano = Math.hypot(d.x, d.z);
        Vec3 chao = noChao(saida);
        rente = Math.abs(d.y) < .3 && saida.y - chao.y < 3 && saida.y - chao.y > 0;
        palco = new Palco(this, plano < .01 ? chao : chao.subtract(d.x / plano * Z0, 0, d.z / plano * Z0), d.x, d.z);
        Sorte r = new Sorte(77);
        if (rente) {
            Cacos terra = peca(new Cacos(this, palco, 4));
            for (int i = 0; i < Cacos.quantos(130); i++) {
                float z = 1.5f + 24.5f * r.f(), s = r.f() < .5f ? -1 : 1;
                terra.mais(s * (.3f + r.f()), -.1f, z, palco.rumo(s * (1.5f + 4 * r.f()), 3 + 6 * r.f(), 4 + 9 * r.f()), T0 + (z - Z0) / VEL + .03f * r.f(), 1.3f + .8f * r.f(),
                        .06f + .18f * r.f() * r.f());
            }
        }
        // the air the fist pushes to its sides
        Sopros ar = peca(new Sopros(this, voo, 6, .6f, 18));
        for (int i = 0; i < 34; i++) {
            float z = 2 + 23 * r.f(), a = (float) Math.PI * (rente ? r.f() * 1.1f - .05f : r.f() * 2), q = 1.9f + .5f * r.f(), ca = cos(a), sa = sin(a);
            ar.mais(v3(ca * q, 1.7f + sa * q * .9f, z), v3(ca * (q + .9f), 1.8f + sa * (q + .6f), z + 2.2f), v3(ca * (q + 2.6f + r.f()), 1.8f + sa * (q + 1.6f), z + 1.6f + 2 * r.f()),
                    T0 + (z - Z0) / VEL, .28f + .16f * r.f(), .8f, .1f + .14f * r.f(), 0, 3 * (r.f() - .5f));
        }
    }

    @Override
    float fim() {
        return T1 + 2.3f + ANTES;
    }

    private static float zP(float p) {
        return p < T1 ? Z0 + VEL * (p - T0) : Z1 + 3.2f * (1 - exp(-(p - T1) * 5));
    }

    @Override
    void acerto(int id, Vec3 onde, float quanto) {
        acertou = p();
        this.onde = voo.local(onde).z;
        luzes.mais(rel(onde).sub(eixo.x * .4f, eixo.y * .4f, eixo.z * .4f), acertou, .24f, 2.3f, 34, eixo, .7f);
    }

    @Override
    void quadro(double agora) {
        float p = p(), q = p - T0, h = p - acertou, z = zP(p);
        volLiga = false;
        if (rente && q > 0 && p < T1 + 1.75f) {
            volume(28, 0, 1.5f, 16, 19, -1.6f);
            v.set("uPu", z, 1, 0, q).set("uTe", 1);
        }
        punho.set("uPu", z, .45f + 1.75f * eo(q / .16f, 2) + .5f * su((p - T1) / .7f), su((p - T1 + .06f) / .75f), q);
        luz(voo.no(0, 1.8f, h > 0 && h < .3f ? onde : Math.min(z, Z1)), 1, 4, .22f * (1 - su((p - T1) / .3f)) + (h > 0 ? .7f * exp(-h * 9) : 0));
        v.set("uVento", 1.5f * (1 - su((p - T1) / .8f)));
        if (p < T1 + .1f) {
            dobra(voo.mundo(0, 1.8f, z + 1.6f), 4.2f, .4f * (1 - su((p - T1) / .1f)), q);
        }
    }

    @Override
    void frente() {
        if (p() < T1 + .75f) {
            // only the far side of the box is walked: once per pixel, and from inside it too
            RenderSystem.enableCull();
            GL11.glCullFace(GL11.GL_FRONT);
            solidas = true;
            desenha("sa_punho", caixa, 0, UltGl.ALFA, voo.daqui(punho));
            GL11.glCullFace(GL11.GL_BACK);
            RenderSystem.disableCull();
        }
        super.frente();
    }

    @Override
    Vec3 centro() {
        return voo.mundo(0, 1.6f, Math.min(zP(p()), Z1));
    }

    @Override
    void camera(Lente c, float k) {
        float p = p(), b = su((p - T0) / .08f) * (1 - lento(p - T1 - .2f)) * k;
        c.d = 4 + 1.3f * b;
        c.lado = .95f + .7f * b;
        c.alto = .15f + .7f * b;
        c.fov = 70 + 8 * b;
    }
}
