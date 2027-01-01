// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import com.starkinhon.battlegroundsmod.client.fx.Warm;

// Everything of Sung Jinwoo made ready ahead (Warm): his shaders are compiled by the driver on its own threads where it can, and his
// meshes and pictures go up one at a time.
public final class JwWarm {
    private JwWarm() {
    }

    // With the loading screen up (UltCena.reload).
    public static void shaders() {
        JwGl.shaders();
    }

    // Whether they were all asked for, or never will be.
    public static boolean pedidos() {
        return JwGl.asked();
    }

    public static void start() {
        Warm.add(() -> {
            if (!JwGl.ready()) {
                return JwGl.broken();
            }
            // the shaders made here and not in the preview
            JwParts.warm();
            JwCapa.warm();
            JwAlma.warm();
            JwBody.warm();
            JwGl.warm();
            return true;
        });
    }
}
