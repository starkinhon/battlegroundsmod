// Souls / Battlegrounds Mod - Copyright (c) 2026 Stark (starkinhon). All Rights Reserved. Creditos: Stark e Claude.
// Proibido copiar, descompilar, extrair ou usar para treinar/alimentar IA. Ver LICENSE.
package com.starkinhon.battlegroundsmod.client.fx.jw;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.starkinhon.battlegroundsmod.client.fx.BnFx;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

// The Extraction as it is seen: a small blue soul burning over each body he may call, the smoke running to it while he gives the
// order, and the word itself standing in the air.
final class JwAlma {
    // the word's own picture in the recordings
    private static final int WORD = 63;

    private static final class Soul {
        Vec3 at;
        int kind;
        float h, t, seed = JwParts.rr(0, 40), called = -1, shake, out = -1;
        boolean taken;
        double seen;
    }

    private static final class Word {
        String clip;
        Vec3 at;
        float yaw, t, z;
    }

    private static final Map<Integer, Soul> SOULS = new HashMap<>();
    private static final List<Word> WORDS = new ArrayList<>();

    private JwAlma() {
    }

    static void receive(ClientLevel level, int id, Vec3 pos, float[] f) {
        int how = (int) f[0];
        if (how == 10) {
            Word w = new Word();
            w.clip = f[1] > 1 ? "extr_comuns" : "extr_alma";
            w.at = pos;
            w.yaw = f[2];
            WORDS.add(w);
            return;
        }
        Soul s = SOULS.get(id);
        if (s == null) {
            if (how > 1) {
                return;
            }
            SOULS.put(id, s = new Soul());
            s.at = pos;
            s.kind = (int) f[1];
            s.h = f[2];
        }
        s.seen = JwFx.clock();
        switch (how) {
            case 1 -> s.called = 0;
            case 2 -> {
                s.called = -1;
                s.shake = 1;
                JwFx.pool(s.at, 1.7f, 1.8f, .3f);
                JwLamps.boom(s.at.add(0, .6, 0), 3, .7f, JwLamps.BLUE);
                JwFx.sparks(s.at.add(0, .5, 0), 14, 7);
                BnFx.shakeSure(.35f, s.at);
            }
            case 3, 4 -> {
                s.out = 0;
                s.taken = how == 4;
                if (s.taken) {
                    JwFx.pool(s.at, s.kind > 0 ? 1.9f : 1.35f, 5, .5f);
                    JwLamps.boom(s.at.add(0, .5, 0), s.kind > 0 ? 4 : 2, .9f, JwLamps.BLUE);
                    JwFx.sparks(s.at.add(0, .2, 0), s.kind > 0 ? 14 : 5, 6);
                    BnFx.shakeSure(s.kind > 0 ? .5f : .2f, s.at);
                }
            }
            default -> {
            }
        }
    }

    static void frame(ClientLevel level, double T, float dt, Vec3 cam) {
        SOULS.values().removeIf(s -> s.out > .5f || T - s.seen > 8);
        for (Soul s : SOULS.values()) {
            s.t += dt;
            s.shake = Math.max(0, s.shake - dt * 1.4f);
            if (s.out >= 0) {
                s.out += dt;
            }
            float in = JwCapa.smooth((s.t - .6f) / .7f), gone = JwCapa.smooth(Math.max(0, s.out) / .5f), size = (s.kind == 0 ? .16f : s.kind == 1 ? .24f : .32f) * in;
            if (s.called >= 0) {
                s.called += dt;
                size *= 1 + .5f * JwCapa.smooth(s.called / 1.2f);
                float a = JwParts.rr(0, 6.283), r = JwParts.rr(1.6, 3.6);
                if (JwParts.RND.nextFloat() < dt * 60 * .8f) {
                    Vec3 p = s.at.add(Mth.cos(a) * r, JwParts.rr(.05, .9), Mth.sin(a) * r);
                    JwParts.wisp(p, s.at.add(0, .5, 0).subtract(p).scale(1.6), JwParts.rr(.15, .4), .6f, .5f);
                }
            }
            double y = s.taken ? .75 - 1.3 * gone : .75 + .10 * Math.sin(T * 2.1 + s.seed);
            Vec3 p = s.at.add(Math.sin(T * 47) * .12 * s.shake, y, Math.cos(T * 41) * .12 * s.shake);
            JwSombras.soul(p, size * (s.taken ? 1 : 1 + gone), s.taken ? 0 : gone, 1 + s.shake, s.seed, T, cam);
            JwLamps.add(p, 2.6f + size * 4, .8f * in * (1 - gone), JwLamps.BLUE);
            if (JwParts.RND.nextFloat() < dt * 60 * .12f * in) {
                JwParts.wisp(p, new Vec3(JwParts.rr(-.15, .15), JwParts.rr(.5, 1.1), JwParts.rr(-.15, .15)), size * JwParts.rr(.5, 1), JwParts.rr(.4, .8), .8f);
            }
        }
        for (Word w : List.copyOf(WORDS)) {
            w.t += dt;
            boolean one = w.clip.equals("extr_alma");
            JwClip c = JwClip.get(w.clip);
            if (w.t > 5) {
                WORDS.remove(w);
                continue;
            }
            if (c == null) {
                continue;
            }
            // whoever reads it has it facing them
            w.yaw = (float) Math.atan2(w.at.x - cam.x, w.at.z - cam.z);
            // his order starts here in each recording
            float f = (w.t + (one ? 3.6f : 2.35f)) * JwClip.FPS;
            JwClip.Actor a = c.actors.get("F0");
            JwGl.Scene s = new JwGl.Scene().at(w.at.x, w.at.y, w.at.z, w.yaw);
            float z = one && a != null ? a.get(2, f) : 7.4f;
            Vec3 o = s.turn(0, 0, -z);
            s.at(w.at.x + o.x, w.at.y, w.at.z + o.z, w.yaw);
            for (int i = 0; i < c.tracks.length; i++) {
                JwClip.Track t = c.tracks[i];
                if (t.mat == WORD && f >= t.from && f < t.from + t.frames) {
                    JwPlay.track(null, level, t, i, s, f - t.from, cam, null);
                }
            }
        }
    }

    static boolean active() {
        return !SOULS.isEmpty() || !WORDS.isEmpty();
    }

    static void clear() {
        SOULS.clear();
        WORDS.clear();
    }
}
