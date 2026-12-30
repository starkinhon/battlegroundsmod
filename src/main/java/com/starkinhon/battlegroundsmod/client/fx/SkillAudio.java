// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx;

import com.starkinhon.battlegroundsmod.combat.SkillStop;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleSupplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

// The sounds of the moves, played here so they can be cut off: each one is kept under its owner (the fighter whose move
// it is, or any other key such as a Domain's) until it ends, and stop(owner) silences all of them at once. The pause
// menu pauses them like every vanilla sound.
public final class SkillAudio {
    private record Playing(SoundInstance sound, long born) {
    }

    private static final Map<Object, List<Playing>> PLAYING = new HashMap<>();

    private SkillAudio() {
    }

    // A sound from the server (ModPayloads.OwnedSound). screen: for our ears only, wherever we are.
    public static void play(int owner, ResourceLocation id, Vec3 pos, float volume, float pitch, boolean screen, long seed) {
        if (screen) {
            // Held on the listener, with no distance: a cutscene takes us (and the camera) far from where it started, and a
            // sound left on that spot faded away mid-scene (Stark 2026-11-29, Bills' Shift+C).
            play(owner, new Fading(id, volume, pitch, seed, null));
            return;
        }
        play(owner, new Fading(id, volume, pitch, seed, pos));
    }

    // A sound the client itself times (a scene's own clock), for our ears only, kept under key so stop(key) fades it out.
    // loop: it plays again from the start until stopped (the file must loop clean).
    public static void screen(Object key, ResourceLocation id, float volume, boolean loop) {
        Fading sound = new Fading(id, volume, 1, RandomSource.create().nextLong(), null);
        sound.loop(loop);
        play(key, sound);
    }

    // A loop that lies under a scene, its loudness (0 to 1) read every tick, until stop(key).
    public static void bed(Object key, ResourceLocation id, DoubleSupplier volume) {
        // never quite 0: the game does not start a silent sound
        Fading sound = new Fading(id, .01f, 1, RandomSource.create().nextLong(), null);
        sound.loop(true);
        sound.live = volume;
        play(key, sound);
    }

    // How long a cut-off sound takes to fade away: short enough to read as a cut, long enough not to click (Stark
    // 2026-12-02: the domain's sounds had to stop clean when it is closed or broken).
    private static final int FADE_TICKS = 4;
    // One that goes away by itself (SkillStop.newSlowKey): no cut to be heard.
    private static final int SLOW_FADE_TICKS = 14;

    // A move's sound that can fade out instead of stopping dead.
    private static final class Fading extends AbstractTickableSoundInstance {
        private float full;
        private DoubleSupplier live;
        private int fade = -1;
        private int fadeTicks = FADE_TICKS;

        Fading(ResourceLocation id, float volume, float pitch, long seed, Vec3 pos) {
            super(SoundEvent.createVariableRangeEvent(id), SoundSource.PLAYERS, RandomSource.create(seed));
            this.volume = volume;
            this.full = volume;
            this.pitch = pitch;
            if (pos == null) {
                this.attenuation = SoundInstance.Attenuation.NONE;
                this.relative = true;
            } else {
                this.x = pos.x;
                this.y = pos.y;
                this.z = pos.z;
            }
        }

        void loop(boolean on) {
            this.looping = on;
        }

        void fadeOut(int ticks) {
            if (fade < 0) {
                fade = 0;
                fadeTicks = ticks;
            }
        }

        @Override
        public void tick() {
            if (fade < 0) {
                if (live != null) {
                    volume = full = Math.max(.01f, (float) live.getAsDouble());
                }
                return;
            }
            fade++;
            if (fade >= fadeTicks) {
                volume = 0;
                stop();
            } else {
                volume = full * (1 - fade / (float) fadeTicks);
            }
        }
    }

    public static void play(Object owner, SoundInstance sound) {
        Minecraft.getInstance().getSoundManager().play(sound);
        PLAYING.computeIfAbsent(owner, k -> new ArrayList<>()).add(new Playing(sound, ScreenFx.now()));
    }

    public static void stop(Object owner) {
        List<Playing> list = PLAYING.remove(owner);
        if (list == null) {
            return;
        }
        var manager = Minecraft.getInstance().getSoundManager();
        for (Playing p : list) {
            if (p.sound() instanceof Fading fading && manager.isActive(fading)) {
                fading.fadeOut(owner instanceof Integer key && SkillStop.slow(key) ? SLOW_FADE_TICKS : FADE_TICKS);
            } else {
                manager.stop(p.sound());
            }
        }
    }

    // Forgets the ones that ended on their own (given a couple of ticks to start).
    public static void tick() {
        if (PLAYING.isEmpty()) {
            return;
        }
        var manager = Minecraft.getInstance().getSoundManager();
        long now = ScreenFx.now();
        PLAYING.values().forEach(list -> list.removeIf(p -> now - p.born() > 2 && !manager.isActive(p.sound())));
        PLAYING.values().removeIf(List::isEmpty);
    }

    public static void clear() {
        PLAYING.clear();
    }
}
