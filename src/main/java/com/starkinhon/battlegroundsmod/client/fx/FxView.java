// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.phys.AABB;

// What the screen can show, for the biomes' air: thousands of small see-through pieces a frame, most of them out of view.
final class FxView {
    private FxView() {
    }

    // A piece of the radius given (one block over it: the walk's bob and the tremors move the picture, not the frustum).
    static boolean sees(Frustum view, double x, double y, double z, double r) {
        double k = r + 1;
        return view.isVisible(new AABB(x - k, y - k, z - k, x + k, y + k, z + k));
    }

    // The same for a piece of the box given (y0 and y1 in any order).
    static boolean sees(Frustum view, double x0, double y0, double z0, double x1, double y1, double z1) {
        return view.isVisible(new AABB(x0, y0, z0, x1, y1, z1).inflate(1));
    }
}
