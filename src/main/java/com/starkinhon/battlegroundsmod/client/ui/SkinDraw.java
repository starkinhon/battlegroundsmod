// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.ui;

import net.minecraft.client.Minecraft;

// The Minecraft body in 3D from a 64 x 64 skin, posed (the preview's drawSkin): the challenger on the book's stage, the
// busts on the ladder, the heads on the tabs and the NPC in the mission panel. The real player model of the game with the
// skin of that character, turned by yaw (around itself) and pitch (the camera a little above), arms, legs and head in
// radians with the preview's signs: arm/leg [x, z], x negative = forward, z negative on the right one = outwards;
// head positive = looks down; lift = floats up, in skin pixels. k = grid pixels per skin pixel.
public final class SkinDraw {
    public static final class Pose {
        public float head;
        public float[] rarm = {0, 0}, larm = {0, 0}, rleg = {0, 0}, lleg = {0, 0};

        public Pose() {
        }
    }

    private SkinDraw() {
    }
}
