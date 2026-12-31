// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client;

import com.starkinhon.battlegroundsmod.client.fx.FxConfig;
import com.starkinhon.battlegroundsmod.client.fx.LuffyFx;
import com.starkinhon.battlegroundsmod.client.fx.ult.UltCena;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;

// Luffy's Gear 4 and Gear 5 in third person (Stark 2026-12-28): Boundman's body and the G5's cloud are so big that they
// covered the fight, so while the Gear is on the camera stays much further behind and higher, and glides back when it
// ends. Only the camera's place changes: the look, the aim and the controls are the same. The Gear 3 opens half as much: his body stays the same
// size, only the arm grows in the blow.
//
// The same step back serves every third person he has: the mod's combat camera (ShoulderCam), Shoulder Surfing's
// (ShoulderSurfingUlt) and vanilla's (onDistance). The combat flight's locked camera is Dragon Ball's only.
public final class GearCamera {
    // Added to the camera's own place, in blocks: behind and to the side.
    private static final double BACK = 5.5, SIDE = 1.2;
    // By Gear (0 to 5): how much of that, and how much higher. Over Boundman's steam to see past him; the G5 sits low.
    // The last one is the Gear 5's Giant, five times his size.
    private static final int GIANT = 6;
    private static final double[] ROOM = {0, 0, 0, 0.5, 1, 1, 1.727}, UP = {0, 0, 0, 1.2, 3.1, 2.1, 2.3}, ASIDE = {0, 0, 0, 0.5, 1, 1, 3.67};
    // Seconds to open and to come back.
    private static final double OPEN = 0.9, CLOSE = 0.7;

    // which Gear it glides to, from which room and height, how far along it is, and where that puts it
    private static int gear;
    private static double fromRoom, fromUp, fromAside, progress = 1, up, aside;
    private static long lastNanos;

    private GearCamera() {
    }

    // How far open it is right now, 0 to 1 (further for the Giant). Goes by real time, so it can be asked any number of times in a frame, and in a
    // view that didn't ask for a while (first person, a cutscene) it is already where it should be.
    public static double open() {
        long now = System.nanoTime();
        double dt = (now - lastNanos) / 1.0E9;
        lastNanos = now;
        LocalPlayer player = Minecraft.getInstance().player;
        int is = player != null && player.isAlive() && FxConfig.get(FxConfig.ULT_CAMERA) ? LuffyFx.gear(player.getId()) : 0;
        if (is == 5 && player.getScale() > 3) {
            is = GIANT;
        }
        if (dt > 0.5) {
            gear = is;
            progress = 1;
        }
        progress = Math.min(1, progress + dt / (ROOM[gear] > fromRoom ? OPEN : CLOSE));
        double k = progress * progress * (3 - 2 * progress);
        double room = fromRoom + (ROOM[gear] - fromRoom) * k;
        up = fromUp + (UP[gear] - fromUp) * k;
        aside = fromAside + (ASIDE[gear] - fromAside) * k;
        if (is != gear) {
            gear = is;
            fromRoom = room;
            fromUp = up;
            fromAside = aside;
            progress = 0;
        }
        return room;
    }

    // The Gear's own part of the camera right now (behind, side, up), for a move that measures its camera whole.
    public static double[] share() {
        double k = CutsceneCamera.anyOpen() ? 0 : open();
        return k <= 0.001 ? new double[3] : new double[] {BACK * k, SIDE * aside, up};
    }

    // What the camera adds to its place, (behind, side, up, tilt, orbit, turn round them): the big attack's light
    // camera and the Gear's together. They don't pile up: whichever asks for more room wins. Null = nothing going on.
    // free = how much of the way behind has no wall (0 to 1): against a wall it doesn't go up and aside either, or it
    // would sit over his head.
    static float[] add(float partial, double free) {
        float[] ult = UltCena.ombro(partial);
        double k = CutsceneCamera.anyOpen() ? 0 : open();
        if (k <= 0.001) {
            return ult == null ? null : new float[] {ult[0], ult[1], ult[2], ult[3], ult[4], ult[6]};
        }
        float back = (float) (BACK * k), side = (float) (SIDE * aside * free), high = (float) (up * free);
        if (ult == null) {
            return new float[] {back, side, high, 0, 0, 0};
        }
        if (ult[5] > 0) {
            // an attack of the Gear itself (Luffy's Kaminari): it starts from the Gear's camera and comes back to it
            return new float[] {ult[0] + back, ult[1] + side, ult[2] + high, ult[3], ult[4], ult[6]};
        }
        return new float[] {Math.max(ult[0], back), Math.max(ult[1], side), Math.max(ult[2], high), ult[3], ult[4], ult[6]};
    }

    // A stun or slowness narrows vanilla's field of view to half: that zoomed in on his big body again and pushed it off
    // the bottom of the screen, just when he is being hit. Not while the Gear has the camera open.
    public static void onFovModifier(ComputeFovModifierEvent event) {
        Minecraft mc = Minecraft.getInstance();
        float narrow = event.getNewFovModifier();
        if (narrow < 1 && event.getPlayer() == mc.player && com.starkinhon.battlegroundsmod.client.fx.ItadoriDomainScene.ring() >= 0) {
            // held still while Itadori's ring comes together, or on its canvas: they see the ring
            event.setNewFovModifier(1);
            return;
        }
        if (narrow < 1 && event.getPlayer() == mc.player && !mc.options.getCameraType().isFirstPerson()) {
            event.setNewFovModifier((float) (narrow + (1 - narrow) * Math.min(1, open())));
        }
    }

    // Vanilla's third person (the combat camera turned off, or the F5 front view): only the distance.
    public static void onDistance(CalculateDetachedCameraDistanceEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.getCamera().getEntity() != mc.player
                || !event.isCameraFlipped() && (ShoulderCam.enabled() || ShoulderCam.shoulderSurfingLoaded())) {
            return;
        }
        double k = open();
        if (k > 0.001) {
            event.setDistance((float) (event.getDistance() + BACK * k));
        }
    }
}
