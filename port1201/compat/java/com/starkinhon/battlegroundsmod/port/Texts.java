package com.starkinhon.battlegroundsmod.port;

import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

// Port 1.20.1: MutableComponent.withColor(int) veio depois.
public final class Texts {
    private Texts() {
    }

    public static MutableComponent withColor(MutableComponent c, int rgb) {
        return c.withStyle(s -> s.withColor(rgb));
    }

    public static Style withColor(Style s, net.minecraft.ChatFormatting f) {
        return s.withColor(f);
    }

    public static Style withColor(Style s, net.minecraft.network.chat.TextColor c) {
        return s.withColor(c);
    }

    public static Style withColor(Style s, int rgb) {
        return s.withColor(rgb);
    }
}
