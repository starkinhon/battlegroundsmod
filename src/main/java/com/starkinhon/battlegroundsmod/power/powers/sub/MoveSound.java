// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.power.powers.sub;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import com.starkinhon.battlegroundsmod.ModSounds;
import com.starkinhon.battlegroundsmod.combat.SkillStop;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

// A move's own sounds (Pain, Barba Negra, Madara). Their reach is fixed in ModSounds, so volume is only loudness (0 to 1).
public final class MoveSound {
    private static final Map<String, Long> LAST = new HashMap<>();

    private MoveSound() {
    }

    static void resetStatics() {
        LAST.clear();
    }

    // Part of the move: silenced with it when it is interrupted (SkillStop). For charges and what the body is doing.
    public static void own(ServerLevel level, Vec3 at, Supplier<SoundEvent> sound) {
        SubCommon.sound(level, at, sound.get(), 1, 1);
    }

    // Already let go (an explosion, a thing falling): plays to its end whatever happens to the caster.
    public static void loose(ServerLevel level, Vec3 at, Supplier<SoundEvent> sound) {
        loose(level, at, sound, 1, 1);
    }

    public static void loose(ServerLevel level, Vec3 at, Supplier<SoundEvent> sound, float volume, float pitch) {
        level.playSound(null, at.x, at.y, at.z, sound.get(), SoundSource.PLAYERS, volume, pitch);
    }

    // Something that can end early on its own (a charge let go, a meteor shot down): release(level, key) fades it out.
    public static int held(ServerLevel level, Vec3 at, Supplier<SoundEvent> sound, float pitch) {
        int key = SkillStop.newKey();
        SkillStop.sound(level, key, at, sound.get(), 1, pitch);
        return key;
    }

    // Held too, but slower to fade out when released: a disc that flies away, with nothing loud covering its end.
    public static int flying(ServerLevel level, Vec3 at, Supplier<SoundEvent> sound, float pitch) {
        int key = SkillStop.newSlowKey();
        SkillStop.sound(level, key, at, sound.get(), 1, pitch);
        return key;
    }

    public static void release(ServerLevel level, int key) {
        if (key < 0) {    // 0 = it never started
            SkillStop.stopKey(level, key);
        }
    }

    // What can go on longer than its recording (a beam locked in a clash, a ball held for a minute): every some ticks a
    // fresh one starts while the old one is on its last breath (it ends on its own). Gives back the key to keep.
    public static int renew(ServerLevel level, Vec3 at, Supplier<SoundEvent> sound, float pitch, int key, int age, int every) {
        if (age <= 0 || age % every != 0) {
            return key;
        }
        return held(level, at, sound, pitch);
    }

    // A slightly different pitch each time, for what repeats.
    public static float vary() {
        return 0.94f + SubCommon.RANDOM.nextFloat() * 0.12f;
    }

    // At most once every gap ticks for who: many at the same instant are only noise.
    public static boolean paced(ServerLevel level, Entity who, String what, int gap) {
        String key = what + who.getId();
        long now = level.getGameTime();
        Long last = LAST.get(key);
        if (last != null && now >= last && now - last < gap) {
            return false;
        }
        LAST.put(key, now);
        return true;
    }
}
