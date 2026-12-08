package com.starkinhon.battlegroundsmod.port;

import net.minecraft.client.Minecraft;

// Port 1.20.1: o DeltaTracker da 1.21; no 1.20.1 o tick parcial é um float.
public final class DeltaTracker {
    private final float partial;

    private DeltaTracker(float partial) {
        this.partial = partial;
    }

    public static DeltaTracker of(float partial) {
        return new DeltaTracker(partial);
    }

    public static final DeltaTracker ONE = new DeltaTracker(1.0f);

    public static DeltaTracker now() {
        return new DeltaTracker(Minecraft.getInstance().getFrameTime());
    }

    public float getGameTimeDeltaPartialTick(boolean ignoreFreeze) {
        return partial;
    }

    public float getRealtimeDeltaTicks() {
        return Minecraft.getInstance().getDeltaFrameTime();
    }

    public float getGameTimeDeltaTicks() {
        return Minecraft.getInstance().getDeltaFrameTime();
    }
}
