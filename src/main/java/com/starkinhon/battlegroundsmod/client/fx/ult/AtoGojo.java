// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.ult;

import java.util.HashMap;
import java.util.Map;

import org.joml.Vector3f;

import com.starkinhon.battlegroundsmod.client.fx.ScreenFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Mesh;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Sorte;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltGl.Vals;

import net.minecraft.world.phys.Vec3;

// What Gojo's new Blue and Red share (the approved preview, forja/gojo-remake): no sky, the ball paints what it lights in its
// own color, and the pieces both are made of. Several can be out at once, so the shapes are made once and kept.
abstract class AtoGojo extends UltAto {
    private static final Map<String, Mesh> FORMAS = new HashMap<>();

    AtoGojo(String nome, int dono, Vec3 onde, double agora) {
        super(nome, dono, onde, agora);
        cena = "gojo";
        v.set("uDes", .25f).set("uFog", 100, 158);
    }

    // Is this act drawing that ball or shot, as its old renderer keeps it?
    abstract boolean mostra(Object fonte);

    @Override
    boolean camada() {
        return true;
    }

    @Override
    float peso() {
        return 1;
    }

    @Override
    float vale() {
        // any big attack near keeps its sky and its light
        return .15f;
    }

    @Override
    float fim() {
        return 1.0e6f;
    }

    @Override
    boolean minha(String skill) {
        return true;
    }

    @Override
    void camera(Lente c, float nivel) {
    }

    Vec3 mundo(Vector3f p) {
        return new Vec3(ancora.x + p.x, ancora.y + p.y, ancora.z + p.z);
    }

    // The space bends round a point: 0 a wave running out, 2 a lens.
    void dobra(Vector3f p, float raio, float forca, int modo, float idade) {
        ScreenFx.holdWarp(mundo(p), raio, forca, modo, new Vec3(0, 1, 0), idade);
    }

    static float s(float x) {
        return (float) Math.sin(x);
    }

    static float c(float x) {
        return (float) Math.cos(x);
    }

    // ---------- the pieces ----------

    static Mesh cartao() {
        return FORMAS.computeIfAbsent("cartao", k -> UltGl.quad());
    }

    static Mesh fagulhas(int n, int semente) {
        return FORMAS.computeIfAbsent("fagulha" + n + "/" + semente, k -> AtoSurra.fagulhas(n, semente));
    }

    // A strip of n steps along x with y from -1 to 1.
    private static Mesh fita(int n) {
        float[] p = new float[(n + 1) * 6];
        int[] ix = new int[n * 6];
        for (int i = 0; i <= n; i++) {
            p[i * 6] = p[i * 6 + 3] = i / (float) n;
            p[i * 6 + 1] = -1;
            p[i * 6 + 4] = 1;
            if (i < n) {
                int o = i * 6, b = i * 2;
                ix[o] = b;
                ix[o + 1] = b + 1;
                ix[o + 2] = ix[o + 3] = b + 2;
                ix[o + 4] = b + 1;
                ix[o + 5] = b + 3;
            }
        }
        return new Mesh(ix).data(0, 3, p);
    }

    // The Red's jets: two strips each, the jet and a thread beside it (draw n * 2).
    static Mesh lacos(int n, int semente) {
        return FORMAS.computeIfAbsent("laco" + n + "/" + semente, k -> {
            Sorte r = new Sorte(semente);
            float[] a = new float[n * 8], b = new float[n * 8];
            for (int i = 0; i < n; i++) {
                float an = (i + .6f * r.f()) / n, z = r.f(), b0 = r.f(), b1 = r.f(), b2 = r.f();
                for (int j = 0; j < 2; j++) {
                    int o = i * 8 + j * 4;
                    a[o] = an;
                    a[o + 1] = i * 3 % n / (float) n;
                    a[o + 2] = z;
                    a[o + 3] = i % 2 == 0 ? .1f : .9f;
                }
                int o = i * 8;
                b[o + 1] = b0;
                b[o + 2] = b1;
                b[o + 3] = b2;
                b[o + 4] = 1;
                b[o + 5] = b0 + .25f * (r.f() - .5f);
                b[o + 6] = b1;
                b[o + 7] = r.f();
            }
            return fita(96).each(3, 4, a).each(5, 4, b);
        });
    }

    // Threads of wind.
    static Mesh ventos(int n, int semente) {
        return FORMAS.computeIfAbsent("vento" + n + "/" + semente, k -> {
            Sorte r = new Sorte(semente);
            float[] a = new float[n * 4], b = new float[n * 4];
            for (int i = 0; i < n; i++) {
                a[i * 4] = r.f();
                a[i * 4 + 1] = r.f();
                a[i * 4 + 2] = (i * .618f + .3f) % 1;
                a[i * 4 + 3] = r.f();
                b[i * 4] = (i * .382f + .2f) % 1;
                b[i * 4 + 1] = r.f();
                b[i * 4 + 2] = r.f();
                b[i * 4 + 3] = (i + .5f) / n;
            }
            return fita(120).each(3, 4, a).each(5, 4, b);
        });
    }

    // Broken slabs spread evenly round a ball.
    static Mesh cacos(int n, int semente) {
        return FORMAS.computeIfAbsent("caco" + n + "/" + semente, k -> {
            float[] p = new float[14 * 3];
            int[] ix = new int[24 * 3];
            int q = 0;
            for (int s = 0; s < 2; s++) {
                int o = s * 7;
                p[o * 3 + 1] = 1 - 2 * s;
                for (int i = 0; i < 6; i++) {
                    p[(o + 1 + i) * 3] = i;
                    p[(o + 1 + i) * 3 + 1] = 1 - 2 * s;
                    p[(o + 1 + i) * 3 + 2] = 1;
                    ix[q++] = o;
                    ix[q++] = o + 1 + i;
                    ix[q++] = o + 1 + (i + 1) % 6;
                }
            }
            for (int i = 0; i < 6; i++) {
                int j = (i + 1) % 6;
                for (int x : new int[] {1 + i, 8 + i, 1 + j, 1 + j, 8 + i, 8 + j}) {
                    ix[q++] = x;
                }
            }
            Sorte r = new Sorte(semente);
            float[] a = new float[n * 4], b = new float[n * 4], d = new float[n * 3];
            for (int i = 0; i < n; i++) {
                double y = 1 - 2 * (i + .5) / n, f = i * 2.39996 + r.d() * .5, l = Math.sqrt(1 - y * y);
                for (int e = 0; e < 4; e++) {
                    a[i * 4 + e] = r.f();
                }
                for (int e = 0; e < 4; e++) {
                    b[i * 4 + e] = r.f();
                }
                d[i * 3] = (float) (Math.cos(f) * l);
                d[i * 3 + 1] = (float) y;
                d[i * 3 + 2] = (float) (Math.sin(f) * l);
            }
            return new Mesh(ix).data(0, 3, p).each(3, 4, a).each(5, 4, b).each(4, 3, d);
        });
    }

    void aura(Vector3f p, float raio, float forca, float bola, float[] fora, float[] dentro) {
        if (raio > .01f && forca > .003f) {
            desenha("gojo_aura", cartao(), 0, UltGl.ALFA, new Vals().set("uO", p.x, p.y, p.z, raio).set("uF", forca).set("uR", bola).set("uC1", fora).set("uC2", dentro));
        }
    }
}
