// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;


import com.starkinhon.battlegroundsmod.client.fx.ult.SaitamaPecas.Palco;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;
import com.starkinhon.battlegroundsmod.power.powers.opm.OpmShape;

import net.minecraft.world.phys.Vec3;

// V: Modo Sério. No aura: the clouds close from right over him, the dust runs off along the ground and stops, and the little
// stones hang in the air for a moment. The cracks are the server's own; only where blocks can't break they are drawn.
final class AtoModo extends AtoSerio {
    // when the sky lets go
    private static final float LARGA = 3.5f;

    private final Vec3 pes;
    private final Lascas pedras;
    private final Vals risco = new Vals();
    private Mesh fenda;
    private int fendas = -1;

    AtoModo(int id, Vec3 pes, Vec3 olha, double agora) {
        super("sa_modo", "opm.serio_on", id, pes, agora, INICIO, 1);
        this.pes = pes;
        bloom = .22f;
        v.set("uAmb", .62f, .66f, .74f).set("uDes", .4f).set("uFog", 140, 225);
        Palco p = new Palco(this, noChao(pes), olha.x, olha.z);
        palco = p;
        aponta(noChao(pes), olha);
        pedras = new Lascas(40, pes, 70, 7.7f, INICIO + .15f, .36f, .3f);
    }

    @Override
    float fim() {
        return INICIO + LARGA + 1.6f + ANTES;
    }

    @Override
    void cena() {
        float q = p() - INICIO, sai = su((q - LARGA) / .9f), sil = su(q / .9f) * (1 - sai);
        ceu(su(q / 1.3f) * (1 - sai), 0, 0, 0, 0);
        v.set("uDark", .85f * sil).set("uVento", 1.8f * exp(-q * 1.5f)).set("uLuz", 0);
        if (q > 0 && q < 3.1f && pisa(pes, 2)) {
            volume(26, 0, 1, 0, 23, -1);
            v.set("uMd", 0, q, 0, 0);
        }
        if (fendas < 0 && q > .45f) {
            abre();
        }
    }

    // Did the server's cracks open? If not, they are drawn on the ground.
    private void abre() {
        fendas = 0;
        int x0 = (int) Math.floor(pes.x), z0 = (int) Math.floor(pes.z), R = (int) OpmShape.WAKE_R;
        float y0 = palco.no(0, 0, 0).y;
        for (int x = x0 - R; x <= x0 + R; x++) {
            for (int z = z0 - R; z <= z0 + R; z++) {
                if (OpmShape.wakeCrack(x, z, x + .5 - pes.x, z + .5 - pes.z)
                        && UltCena.chao(ancora, x + .5 - ancora.x, z + .5 - ancora.z, y0) < y0 - .5f) {
                    return;
                }
            }
        }
        Sorte r = new Sorte(40);
        java.util.ArrayList<float[]> l = new java.util.ArrayList<>();
        for (int i = 0; i < 9; i++) {
            float a = i / 9f * VOLTA + (r.f() - .5f) * .45f, x = cos(a) * .9f, z = sin(a) * .9f, L = 5.2f + 2.8f * r.f();
            for (float d = .9f; d < L; d = (float) Math.hypot(x, z)) {
                float p = .34f + .22f * r.f();
                a += (r.f() - .5f) * 1.7f;
                float an = (float) Math.atan2(z, x);
                a += .38f * (float) Math.atan2(Math.sin(an - a), Math.cos(an - a));
                l.add(new float[] {x + cos(a) * p / 2, z + sin(a) * p / 2, a, p * 1.25f, .2f * (1 - d / L) + .05f, d});
                x += cos(a) * p;
                z += sin(a) * p;
            }
        }
        float[] A = new float[l.size() * 4], B = new float[l.size() * 3];
        for (int i = 0; i < l.size(); i++) {
            float[] b = l.get(i);
            A[i * 4] = b[0];
            A[i * 4 + 1] = palco.chao(b[0], b[1]) + .012f;
            A[i * 4 + 2] = b[1];
            A[i * 4 + 3] = b[2];
            System.arraycopy(b, 3, B, i * 3, 3);
        }
        fendas = l.size();
        fenda = malha(new Mesh(new int[] {0, 1, 2, 2, 1, 3}).data(0, 3, -.5f, 0, -.5f, .5f, 0, -.5f, -.5f, 0, .5f, .5f, 0, .5f).each(6, 4, A).each(8, 3, B));
    }

    @Override
    void malhas() {
        super.malhas();
        float q = p() - INICIO;
        if (fenda != null) {
            solidas = true;
            // they open from him outwards and close again with the sky
            desenha("sa_fenda", fenda, fendas, UltGl.PUXA, palco.daqui(risco.set("uAb", 9 * eo((q - .4f) / .5f, 2) * (1 - su((q - LARGA) / 1.2f)))));
        }
    }

    @Override
    boolean blocos(Vec3 cam) {
        float q = p() - INICIO, cai = q - LARGA;
        pedras.desenha(cam, p(), cai > 0 ? INICIO + LARGA : p(), cai > 0 ? cai : -1);
        return true;
    }

    @Override
    Vec3 centro() {
        return pes;
    }

    @Override
    void camera(Lente c, float k) {
        float q = p() - INICIO, a = lento(q / 1.1f) * (1 - lento((q - LARGA) / .9f)) * k;
        c.d = 4 + 1.6f * a;
        c.lado = .95f + .3f * a;
        c.alto = .15f + 1.6f * a;
        c.sobe = 2 * a;
        c.fov = 70 - 4 * a;
    }
}
