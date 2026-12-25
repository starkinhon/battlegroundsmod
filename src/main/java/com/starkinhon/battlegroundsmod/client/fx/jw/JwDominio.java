// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;

final class JwDominio {
    private JwDominio() {
    }

    static void receive(int id, Vec3 pos, float[] f) {
    }

    static void receive(int kind, int id, Vec3 pos, float[] f) {
    }

    static void army(int id, Vec3 pos, float[] f) {
    }

    static boolean hidden(int id) {
        return false;
    }

    static float dark() {
        return 0;
    }

    static void acting(JwPlay p) {
    }

    static void tick(ClientLevel level) {
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
    }

    static boolean active() {
        return false;
    }

    static void clear() {
    }

    // Whatever stands inside the purple domain turns purple (Shift+V).
    static void tint(JwGl.Scene s) {
    }

    // The world itself, purple where the domain is.
    static JwGl.Scene scene() {
        return JwGl.WORLD;
    }
}
