// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import org.joml.Vector3f;

import net.minecraft.world.phys.Vec3;

// The ground a fire has burned: for each block round a place, how deep inside the fire it has been (negative = how far from
// it). One small picture the scene reads (cena_madara, torra), so a stream that sweeps round leaves its whole way burned.
final class Torra {
    static final int LADO = 128;
    private static final float NADA = -30;

    private final float[] f = new float[LADO * LADO], alto = new float[LADO * LADO];
    private final Vec3 ancora;
    private final int x0, z0;
    private final float senao;
    private int de = LADO, ate = -1, textura;

    // c: its middle, from the anchor; senao: the floor's height where there is no ground of blocks.
    Torra(Vec3 ancora, Vector3f c, float senao) {
        this.ancora = ancora;
        this.senao = senao;
        x0 = Math.round(c.x) - LADO / 2;
        z0 = Math.round(c.z) - LADO / 2;
        java.util.Arrays.fill(f, NADA);
        java.util.Arrays.fill(alto, Float.NaN);
    }

    private float alto(int i) {
        if (Float.isNaN(alto[i])) {
            alto[i] = UltCena.chao(ancora, x0 + i % LADO + .5, z0 + i / LADO + .5, senao);
        }
        return alto[i];
    }

    private void marca(int i, float v) {
        if (v > f[i]) {
            f[i] = v;
            de = Math.min(de, i / LADO);
            ate = Math.max(ate, i / LADO);
        }
    }

    // A cone of fire from the mouth along d, as far as longe.
    void leque(Vector3f o, Vector3f d, float longe) {
        float r = longe * .55f + 8, cx = o.x + d.x * longe * .5f - x0, cz = o.z + d.z * longe * .5f - z0;
        r = Math.max(r, longe * .5f + 8);
        for (int z = Math.max(0, (int) (cz - r)); z < Math.min(LADO, cz + r); z++) {
            for (int x = Math.max(0, (int) (cx - r)); x < Math.min(LADO, cx + r); x++) {
                int i = z * LADO + x;
                float px = x0 + x + .5f - o.x, py = alto(i) - o.y, pz = z0 + z + .5f - o.z, s = px * d.x + py * d.y + pz * d.z;
                float l = (float) Math.sqrt(Math.max(0, px * px + py * py + pz * pz - s * s));
                marca(i, -Math.max(l - .4f - .5f * Math.max(s, 0), Math.max(s - longe, 1.2f - s)));
            }
        }
    }

    // A round burst of radius r.
    void roda(Vector3f c, float r) {
        for (int z = Math.max(0, (int) (c.z - r - 9 - z0)); z < Math.min(LADO, c.z + r + 9 - z0); z++) {
            for (int x = Math.max(0, (int) (c.x - r - 9 - x0)); x < Math.min(LADO, c.x + r + 9 - x0); x++) {
                int i = z * LADO + x;
                float px = x0 + x + .5f - c.x, pz = z0 + z + .5f - c.z;
                if (Math.abs(alto(i) - c.y) < r) {
                    marca(i, r - (float) Math.sqrt(px * px + pz * pz));
                }
            }
        }
    }

    // A burned spot of the ground, or null when the throw misses it.
    Vector3f ponto(UltGl.Sorte dado, float dentro) {
        for (int k = 0; k < 12; k++) {
            int i = (int) (dado.d() * LADO) * LADO + (int) (dado.d() * LADO);
            if (f[i] > dentro) {
                return new Vector3f(x0 + i % LADO + dado.f(), alto(i), z0 + i / LADO + dado.f());
            }
        }
        return null;
    }

    // Puts it in the scene's numbers. c: where it burns from; viva: how much of the ember is left; forca: all of it.
    void poe(UltAto a, Vector3f c, float viva, float fuligem, float forca) {
        if (textura == 0) {
            textura = UltGl.floats(LADO);
            UltGl.lisa(textura);
            de = 0;
            ate = LADO - 1;
        }
        if (ate >= de) {
            UltGl.rows(textura, LADO, de, ate - de + 1, f);
            de = LADO;
            ate = -1;
        }
        a.v.set("uTorr", textura).set("uTorrR", x0, z0, LADO, c.y).set("uTorrD", c.x, c.z, viva, forca).set("uFuli", fuligem);
    }

    void livra() {
        if (textura != 0) {
            UltGl.apaga(textura);
            textura = 0;
        }
    }
}
