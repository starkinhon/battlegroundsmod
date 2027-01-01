// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

// The combat flight's poses (the free flight is FlightMotion), baked from the approved preview (forja/voo-poses, Stark 2026-11-21: "perfeito, pode tar portando"),
// worked out fist first and foot first (estudo-animacao section 11, issue #480). Each pose is 37 numbers: body, head,
// right arm, left arm, right leg, left leg as [x, y, z pivot in skin pixels, xRot, yRot, zRot in degrees] in the model's
// own frame, then one spare number. Generated: change the preview
// and bake again rather than editing the numbers by hand.
final class FlightPoseData {
    private FlightPoseData() {
    }

    // the boost: the right fist ahead of the head
    static final float[] BOOST = {0f, 0f, 0f, 0f, -6f, 0f, 0f, 0f, 0f, -74f, 0f, 0f, -3.169f, 1.388f, -0.659f, -174f, 0f, 10f, 5f, 2f, 0f, 30f, 0f, -6f, -1.9f, 12f, 0f, 3f, 0f, 1f, 1.9f, 12f, 0f, 9f, 0f, -1f, 0f};

    // the combat stance, one pose for each way it moves
    static final float[] C_GUARD = {0f, 0.117f, -1.67f, 8f, 18f, 0f, 0f, 0.117f, -1.67f, 12f, 0f, 0f, -4.918f, 8.228f, -5.599f, -168f, 0f, 17f, 3.519f, 6.136f, -7.009f, -156f, 0f, -14f, -1.9f, 12f, 0f, -20f, 0f, 5f, 1.9f, 12f, 0f, 12f, 0f, -4f, 0f};
    static final float[] C_FWD = {0f, 0.262f, -2.495f, 12f, 6f, 0f, 0f, 0.262f, -2.495f, -6f, 0f, 0f, -4.283f, 1.075f, -3.432f, -100f, 0f, 3f, 3.833f, 0.932f, -3.362f, -104f, 0f, -6f, -1.9f, 12f, 0f, 18f, 0f, 3f, 1.9f, 12f, 0f, 34f, 0f, -3f, 0f};
    static final float[] C_BACK = {0f, 0.029f, 0.837f, -4f, 10f, 0f, 0f, 0.029f, 0.837f, 18f, 0f, 0f, -4.295f, 6.072f, -3.51f, -172f, 0f, 16f, 3.342f, 5.344f, -3.786f, -166f, 0f, -14f, -1.9f, 12f, 0f, -64f, 0f, 6f, 1.9f, 12f, 0f, -42f, 0f, -6f, 0f};
    static final float[] C_RIGHT = {0f, 0.066f, -1.254f, 6f, -22f, 0f, 0f, 0.066f, -1.254f, 10f, 14f, 0f, -5.042f, 7.498f, -3.754f, -150f, 0f, 12f, 3.906f, 6.192f, -5.283f, -158f, 0f, -30f, -1.9f, 12f, 0f, -30f, 0f, -12f, 1.9f, 12f, 0f, 10f, 0f, -22f, 0f};
    static final float[] C_LEFT = {0f, 0.066f, -1.254f, 6f, 22f, 0f, 0f, 0.066f, -1.254f, 10f, -14f, 0f, -3.906f, 6.192f, -5.283f, -158f, 0f, 30f, 5.042f, 7.498f, -3.754f, -150f, 0f, -12f, -1.9f, 12f, 0f, 10f, 0f, 22f, 1.9f, 12f, 0f, -30f, 0f, 12f, 0f};
    static final float[] C_UP = {0f, 0.117f, -1.67f, 8f, 18f, 0f, 0f, 0.117f, -1.67f, 4f, 0f, 0f, -4.918f, 8.228f, -5.599f, -168f, 0f, 17f, 3.519f, 6.136f, -7.009f, -156f, 0f, -14f, -1.9f, 12f, 0f, 6f, 0f, 3f, 1.9f, 12f, 0f, 3f, 0f, -3f, 0f};
    static final float[] C_DOWN = {0f, 0.117f, -1.67f, 8f, 18f, 0f, 0f, 0.117f, -1.67f, 16f, 0f, 0f, -4.918f, 8.228f, -5.599f, -168f, 0f, 17f, 3.519f, 6.136f, -7.009f, -156f, 0f, -14f, -1.9f, 12f, 0f, -76f, 0f, 6f, 1.9f, 12f, 0f, -58f, 0f, -6f, 0f};
    static final float[] C_BLOCK = {0f, 0.029f, -0.837f, 4f, 0f, 0f, 0f, 0.029f, -0.837f, 14f, 0f, 0f, -2.644f, 1.243f, -2.737f, -150f, 0f, 40f, 2.54f, 2.119f, -3.068f, -148f, 0f, -40f, -1.9f, 12f, 0f, -46f, 0f, 6f, 1.9f, 12f, 0f, -24f, 0f, -6f, 0f};
}
