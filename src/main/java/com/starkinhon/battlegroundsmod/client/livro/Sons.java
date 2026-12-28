// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.livro;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.mojang.blaze3d.audio.Channel;
import com.starkinhon.battlegroundsmod.BattlegroundsMod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

// The sounds of the Livro das Almas (sounds/livro, made by tools/sounds/livro_sounds.py; approved by Stark 2026-12-27) and of
// the Livro dos Desafios (sounds/desafios, desafios_sounds.py; approved 2026-12-28): livro = which of the two. The book has its own clock for the late ones and the fades: in singleplayer the game is paused under it, and Minecraft's
// delayed and ticking sounds stand still while paused.
public final class Sons {
    private static final Random SORTE = new Random();

    // A sound playing, or still to play.
    public final class Som {
        private final SimpleSoundInstance s;
        private float volume;
        private float espera, some = -1, resta;

        private Som(SimpleSoundInstance s, float volume, float espera) {
            this.s = s;
            this.volume = volume;
            this.espera = espera;
        }

        public void volume(float v) {
            if (some < 0 && Math.abs(v - volume) > .0005f) {
                volume = v;
                Sons.volume(this, v);
            }
        }

        // Fades out in this many ms.
        public void corta(float ms) {
            if (some < 0) {
                some = resta = ms;
                if (!vivos.contains(this)) {
                    vivos.add(this);
                }
            }
        }
    }

    private final String livro;
    private final List<Som> vivos = new ArrayList<>();
    private final Map<String, Float> ultimo = new HashMap<>();
    private float t;

    public Sons(String livro) {
        this.livro = livro;
    }

    private static ResourceLocation id(String livro, String nome) {
        return ResourceLocation.fromNamespaceAndPath(BattlegroundsMod.MODID, livro + "_" + nome);
    }

    private static SoundManager mesa() {
        return Minecraft.getInstance().getSoundManager();
    }

    // db = loudness in the preview, tom = speed, solto = how much the speed varies by itself, espera = ms to wait.
    public Som toca(String nome, float db, float tom, float solto, float espera) {
        SoundEvent e = SoundEvent.createVariableRangeEvent(id(livro, nome));
        float v = Math.min(1, 1.4f * (float) Math.pow(10, db / 20));
        Som s = new Som(SimpleSoundInstance.forUI(e, tom * (1 + (SORTE.nextFloat() * 2 - 1) * solto), v), v, espera);
        if (espera > 0) {
            vivos.add(s);
        } else {
            mesa().play(s.s);
        }
        return s;
    }

    // A sound that goes around until it is cut, almost silent: volume() raises it.
    public Som volta(String nome) {
        Som s = new Som(new SimpleSoundInstance(id(livro, nome), SoundSource.MASTER, .001f, 1, SoundInstance.createUnseededRandom(), true, 0,
                SoundInstance.Attenuation.NONE, 0, 0, 0, true), .001f, 0);
        mesa().play(s.s);
        return s;
    }

    private static void volume(Som s, float v) {
        ChannelAccess.ChannelHandle c = mesa().soundEngine.instanceToChannel.get(s.s);
        if (c != null) {
            c.execute((Channel q) -> q.setVolume(v));
        }
    }

    public Som toca(String nome, float db, float tom) {
        return toca(nome, db, tom, 0, 0);
    }

    public Som toca(String nome, float db) {
        return toca(nome, db, 1);
    }

    // The same sound again only after this many ms.
    public void junto(String nome, float db, float tom, float solto, float ms) {
        Float u = ultimo.get(nome);
        if (u == null || t - u >= ms) {
            ultimo.put(nome, t);
            toca(nome, db, tom, solto, 0);
        }
    }

    public void folha(float db) {
        toca("folha", db - 7, 1, .09f, 0);
    }

    public void passo(float d) {
        t += d;
        for (Iterator<Som> i = vivos.iterator(); i.hasNext();) {
            Som s = i.next();
            if (s.some >= 0) {
                s.resta -= d;
                if (s.resta <= 0 || s.espera > 0) {
                    mesa().stop(s.s);
                    i.remove();
                } else {
                    volume(s, s.volume * (s.resta / s.some));
                }
            } else if ((s.espera -= d) <= 0) {
                mesa().play(s.s);
                i.remove();
            }
        }
    }

    // The book is gone: what was fading stops now, the rest rings out.
    public void fecha() {
        vivos.stream().filter(s -> s.some >= 0).forEach(s -> mesa().stop(s.s));
        vivos.clear();
    }
}
