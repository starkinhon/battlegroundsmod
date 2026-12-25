// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;

import net.minecraft.util.RandomSource;

// Camera shake from big impacts. strength 1 is about a degree and a half of jitter, fading out over the ticks.
// Applied by CameraMixin on top of whatever the camera is doing.
public final class ScreenShake {
    private static final RandomSource RANDOM = RandomSource.createThreadSafe();
    private static final float DEGREES_PER_STRENGTH = 1.5f;

    private static float strength;
    private static int ticks;
    private static int remaining;

    private ScreenShake() {
    }

    public static void clear() {
        strength = 0;
        calm = 0;
        remaining = 0;
    }

    // The powers of a soul Jinwoo took are being used: nothing they do shakes the screen (Stark 2026-12-25: a hundred
    // shadows in one fight would never let it rest). The effects don't know whose they are, so whatever comes while they
    // last is held; what is known to be someone else's comes through sure().
    private static int calm;

    public static void calm(int duration) {
        calm = Math.max(calm, duration);
    }

    public static void start(float newStrength, int duration) {
        if (calm <= 0) {
            sure(newStrength, duration);
        }
    }

    public static void sure(float newStrength, int duration) {
        newStrength *= FxConfig.shake();
        if (newStrength <= 0) {
            return;
        }
        if (newStrength >= current()) {
            strength = newStrength;
            ticks = Math.max(1, duration);
            remaining = ticks;
        }
    }

    public static void tick() {
        if (calm > 0) {
            calm--;
        }
        if (remaining > 0) {
            remaining--;
        }
    }

    private static float current() {
        return remaining > 0 ? strength * remaining / ticks : 0;
    }

    // Random yaw and pitch offsets for this frame, or null when nothing shakes.
    public static float[] offsets() {
        float amount = current() * DEGREES_PER_STRENGTH;
        if (amount <= 0) {
            return null;
        }
        return new float[] {(RANDOM.nextFloat() * 2 - 1) * amount, (RANDOM.nextFloat() * 2 - 1) * amount};
    }
}
