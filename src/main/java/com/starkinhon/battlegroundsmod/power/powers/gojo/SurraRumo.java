// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.gojo;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// Where the two of Gojo's B (Surra) are at each moment, from the approved preview's own table (SurraLugares). The server holds
// them by it and every client draws them by it, so what is seen is the preview and what is hit is what is seen.
public final class SurraRumo {
    // one pixel of the body, in blocks; standing hips are 12 of them up
    public static final float PX = .9375f / 16, EM_PE = 12 * PX;
    // how much of the fall after the kick is sent, in half ticks of the preview's clock
    public static final int VOO = 41;

    // the preview's zero (between the two, on the ground), the way he hits (flat, length 1)
    public final Vec3 zero;
    public final Vec3 frente;
    // the farthest the one hit may be pushed before the kick (a wall behind), and how much of the height there is room for
    public final float limite;
    public final float alto;
    // The flight after the kick, worked out by the server over the real ground: z and y for each half tick (null = not yet).
    public float[] voo;

    public SurraRumo(Vec3 zero, Vec3 frente, float limite, float alto) {
        this.zero = zero;
        this.frente = frente;
        this.limite = limite;
        this.alto = alto;
    }

    // ---------- the clock ----------

    // Real ticks since the first punch -> the preview's tick: it stands still for a moment on each blow.
    public static float relogio(float t) {
        float a = t;
        for (int i = 0; i < SurraLugares.HORA.length; i++) {
            float em = SurraLugares.HORA[i];
            if (a <= em) {
                break;
            }
            a = Math.max(em, a - SurraLugares.PARADA[i]);
        }
        return a;
    }

    // The preview's tick -> real ticks since the first punch (the start of the stop, for a blow).
    public static float real(float a) {
        float t = a;
        for (int i = 0; i < SurraLugares.HORA.length && SurraLugares.HORA[i] < a; i++) {
            t += SurraLugares.PARADA[i];
        }
        return t;
    }

    // The blow the clock is standing on at t (its number), or -1.
    public static int parado(float t) {
        for (int i = 0; i < SurraLugares.HORA.length; i++) {
            float r = real(SurraLugares.HORA[i]);
            if (t >= r && t < r + SurraLugares.PARADA[i]) {
                return i;
            }
        }
        return -1;
    }

    // A table of one value every half tick.
    public static float le(float[] v, float a) {
        float x = Mth.clamp(a * 2, 0, v.length - 1);
        int i = Math.min((int) x, v.length - 2);
        return Mth.lerp(x - i, v[i], v[i + 1]);
    }

    // ---------- the places ----------

    // How much of the push did not fit (the wall behind): taken from both, so the blows keep landing.
    private float sobra(float a) {
        return Math.max(0, le(SurraLugares.B_Z, Math.min(a, SurraLugares.CHUTE)) - limite);
    }

    // The same for the effects made for the preview's exact places: how far back, and how far down, his body is from there.
    public float volta(float a) {
        return -sobra(a);
    }

    public float desceBate(float a) {
        return -Math.max(0, le(SurraLugares.A_H, a) - EM_PE) * (1 - alto);
    }

    public float zBate(float a) {
        return le(SurraLugares.A_Z, a) - sobra(a);
    }

    public float yBate(float a) {
        return Math.max(0, le(SurraLugares.A_H, a) - EM_PE) * alto;
    }

    public float zApanha(float a) {
        if (a > SurraLugares.CHUTE && voo != null) {
            return voa(a, 0);
        }
        return le(SurraLugares.B_Z, a) - sobra(a);
    }

    public float yApanha(float a) {
        if (a > SurraLugares.CHUTE && voo != null) {
            return voa(a, 1);
        }
        return Math.max(0, le(SurraLugares.B_H, a) - EM_PE) * alto;
    }

    private float voa(float a, int qual) {
        float x = Mth.clamp((a - SurraLugares.CHUTE) * 2, 0, VOO - 1);
        int i = Math.min((int) x, VOO - 2);
        return Mth.lerp(x - i, voo[i * 2 + qual], voo[i * 2 + 2 + qual]);
    }

    public Vec3 em(float z, float y) {
        return zero.add(frente.x * z, y, frente.z * z);
    }

    public Vec3 bate(float a) {
        return em(zBate(a), yBate(a));
    }

    public Vec3 apanha(float a) {
        return em(zApanha(a), yApanha(a));
    }

    // The middle of each body, for the camera.
    public float quadrilBate(float a) {
        return yBate(a) + Math.min(EM_PE, le(SurraLugares.A_H, a));
    }

    public float quadrilApanha(float a) {
        return yApanha(a) + Math.min(EM_PE, le(SurraLugares.B_H, a));
    }

    public static float giro(Vec3 frente) {
        return (float) (Mth.atan2(frente.z, frente.x) * Mth.RAD_TO_DEG) - 90;
    }
}
